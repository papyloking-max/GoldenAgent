package com.goldenagent.app.ai.providers

import com.goldenagent.app.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.json.*
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

class OpenAiCompatibleProvider(
    override val id: String,
    private val baseUrl: String,
    private val apiKey: String,
    private val model: String,
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .build()
) : AiProvider {
    override suspend fun chatStream(request: AiChatRequest): Flow<AiStreamEvent> = flow {
        val messagesJson = buildJsonArray {
            request.messages.forEach {
                addJsonObject {
                    put("role", it.role.name.lowercase())
                    put("content", it.content)
                }
            }
        }
        val bodyJson = buildJsonObject {
            put("model", model)
            put("stream", true)
            put("temperature", request.temperature)
            putJsonArray("messages") { messagesJson.forEach { add(it) } }
            if (request.tools.isNotEmpty()) {
                putJsonArray("tools") {
                    request.tools.forEach { t ->
                        addJsonObject {
                            put("type", "function")
                            putJsonObject("function") {
                                put("name", t.name)
                                put("description", t.description)
                                put("parameters", Json.parseToJsonElement(t.parametersSchemaJson))
                            }
                        }
                    }
                }
            }
        }
        val req = Request.Builder()
            .url(baseUrl.trimEnd('/') + "/v1/chat/completions")
            .addHeader("Content-Type", "application/json")
            .apply { if (apiKey.isNotBlank()) addHeader("Authorization", "Bearer $apiKey") }
            .post(bodyJson.toString().toRequestBody("application/json".toMediaType()))
            .build()

        try {
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    emit(AiStreamEvent.Error("HTTP ${resp.code}"))
                    return@flow
                }
                val source = resp.body?.source() ?: return@flow
                val full = StringBuilder()
                while (!source.exhausted()) {
                    val line = source.readUtf8Line() ?: continue
                    if (!line.startsWith("data:")) continue
                    val data = line.removePrefix("data:").trim()
                    if (data == "[DONE]") break
                    val json = runCatching { Json.parseToJsonElement(data).jsonObject }.getOrNull() ?: continue
                    val delta = json["choices"]?.jsonArray?.firstOrNull()?.jsonObject?.get("delta")?.jsonObject
                    delta?.get("content")?.jsonPrimitive?.contentOrNull?.let {
                        full.append(it)
                        emit(AiStreamEvent.Delta(it))
                    }
                    delta?.get("tool_calls")?.jsonArray?.firstOrNull()?.jsonObject?.let { tc ->
                        val fn = tc["function"]?.jsonObject
                        if (fn != null) {
                            emit(AiStreamEvent.ToolCall(
                                AiToolCall(
                                    id = tc["id"]?.jsonPrimitive?.contentOrNull ?: "tc-${System.currentTimeMillis()}",
                                    name = fn["name"]?.jsonPrimitive?.content ?: "",
                                    argumentsJson = fn["arguments"]?.jsonPrimitive?.contentOrNull ?: "{}"
                                )
                            ))
                        }
                    }
                }
                emit(AiStreamEvent.Done(full.toString()))
            }
        } catch (e: Exception) {
            emit(AiStreamEvent.Error(e.message ?: "network error"))
        }
    }
}
