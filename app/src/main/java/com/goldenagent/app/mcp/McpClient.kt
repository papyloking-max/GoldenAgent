package com.goldenagent.app.mcp

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.*
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.UUID
import java.util.concurrent.TimeUnit

class McpClient(
    private val endpoint: String,
    private val client: OkHttpClient = OkHttpClient.Builder().readTimeout(60, TimeUnit.SECONDS).build()
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun listTools(): List<McpToolDescriptor> = withContext(Dispatchers.IO) {
        val req = McpRpcRequest(id = UUID.randomUUID().toString(), method = "tools/list")
        val resp = call(req)
        val tools = resp?.get("tools")?.jsonArray ?: return@withContext emptyList()
        tools.map {
            McpToolDescriptor(
                name = it.jsonObject["name"]?.jsonPrimitive?.content ?: "",
                description = it.jsonObject["description"]?.jsonPrimitive?.content ?: "",
                inputSchema = it.jsonObject["inputSchema"] ?: JsonObject(emptyMap())
            )
        }
    }

    suspend fun callTool(name: String, arguments: JsonObject): JsonElement? = withContext(Dispatchers.IO) {
        val params = buildJsonObject {
            put("name", name)
            put("arguments", arguments)
        }
        val req = McpRpcRequest(id = UUID.randomUUID().toString(), method = "tools/call", params = params)
        call(req)
    }

    private fun call(rpc: McpRpcRequest): JsonObject? {
        val body = json.encodeToString(McpRpcRequest.serializer(), rpc)
            .toRequestBody("application/json".toMediaType())
        val httpReq = Request.Builder().url(endpoint).post(body).build()
        client.newCall(httpReq).execute().use { resp ->
            if (!resp.isSuccessful) return null
            val txt = resp.body?.string() ?: return null
            val parsed = json.decodeFromString(McpRpcResponse.serializer(), txt)
            return parsed.result?.jsonObject
        }
    }
}
