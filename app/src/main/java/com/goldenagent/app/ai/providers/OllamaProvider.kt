package com.goldenagent.app.ai.providers

import com.goldenagent.app.domain.model.AiChatRequest
import com.goldenagent.app.domain.model.AiStreamEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.json.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

class OllamaProvider(
    override val id: String,
    private val baseUrl: String = "http://localhost:11434",
    private val model: String,
    private val client: OkHttpClient = OkHttpClient.Builder()
        .readTimeout(300, TimeUnit.SECONDS).build()
) : AiProvider {
    override suspend fun chatStream(request: AiChatRequest): Flow<AiStreamEvent> = flow {
        val prompt = request.messages.joinToString("\n") { "${it.role}: ${it.content}" }
        val body = buildJsonObject {
            put("model", model)
            put("prompt", prompt)
            put("stream", true)
        }.toString().toRequestBody("application/json".toMediaType())
        val req = Request.Builder().url(baseUrl.trimEnd('/') + "/api/generate").post(body).build()
        try {
            client.newCall(req).execute().use { resp ->
                val source = resp.body?.source() ?: return@flow
                val full = StringBuilder()
                while (!source.exhausted()) {
                    val line = source.readUtf8Line() ?: continue
                    val jo = runCatching { Json.parseToJsonElement(line).jsonObject }.getOrNull() ?: continue
                    jo["response"]?.jsonPrimitive?.contentOrNull?.let {
                        full.append(it)
                        emit(AiStreamEvent.Delta(it))
                    }
                    if (jo["done"]?.jsonPrimitive?.booleanOrNull == true) break
                }
                emit(AiStreamEvent.Done(full.toString()))
            }
        } catch (e: Exception) {
            emit(AiStreamEvent.Error(e.message ?: "ollama error"))
        }
    }
}
