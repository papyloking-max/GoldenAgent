package com.goldenagent.app.domain.model

enum class AiProviderType {
    OLLAMA, OPENAI, ANTHROPIC, GEMINI, LM_STUDIO, LLAMA_CPP, CUSTOM_REST
}

data class AiProviderConfig(
    val id: String,
    val type: AiProviderType,
    val name: String,
    val baseUrl: String,
    val apiKey: String = "",
    val model: String,
    val enabled: Boolean = true
)

data class AiChatRequest(
    val messages: List<ChatMessage>,
    val tools: List<AiTool> = emptyList(),
    val stream: Boolean = true,
    val temperature: Float = 0.3f
)

data class AiTool(
    val name: String,
    val description: String,
    val parametersSchemaJson: String
)

data class AiToolCall(
    val id: String,
    val name: String,
    val argumentsJson: String
)

sealed class AiStreamEvent {
    data class Delta(val text: String) : AiStreamEvent()
    data class ToolCall(val toolCall: AiToolCall) : AiStreamEvent()
    data class Done(val fullText: String) : AiStreamEvent()
    data class Error(val message: String) : AiStreamEvent()
}
