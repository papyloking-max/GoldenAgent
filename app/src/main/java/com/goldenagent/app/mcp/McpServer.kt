package com.goldenagent.app.mcp

import com.goldenagent.app.agent.ToolRegistry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class McpServer @Inject constructor(
    private val toolRegistry: ToolRegistry
) {
    private val json = Json { ignoreUnknownKeys = true }
    suspend fun handle(requestJson: String): String = withContext(Dispatchers.Default) {
        val req = runCatching { json.decodeFromString(McpRpcRequest.serializer(), requestJson) }.getOrNull()
            ?: return@withContext """{"jsonrpc":"2.0","id":"0","error":{"code":-32700,"message":"parse error"}}"""
        val result: JsonElement = when (req.method) {
            "tools/list" -> buildJsonObject {
                putJsonArray("tools") {
                    toolRegistry.list().forEach { t ->
                        addJsonObject {
                            put("name", t.name)
                            put("description", t.description)
                            put("inputSchema", Json.parseToJsonElement(t.parametersSchema))
                        }
                    }
                }
            }
            "tools/call" -> {
                val params = req.params?.jsonObject
                val name = params?.get("name")?.jsonPrimitive?.content ?: ""
                val args = params?.get("arguments")?.jsonObject ?: JsonObject(emptyMap())
                val tool = toolRegistry.get(name)
                if (tool == null) buildJsonObject { put("error", "tool not found") }
                else {
                    val r = tool.invoke(args)
                    buildJsonObject {
                        put("success", r.success)
                        put("output", r.output)
                    }
                }
            }
            else -> buildJsonObject { put("error", "unknown method") }
        }
        val resp = McpRpcResponse(id = req.id, result = result)
        json.encodeToString(McpRpcResponse.serializer(), resp)
    }
}
