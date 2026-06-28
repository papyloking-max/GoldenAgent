package com.goldenagent.app.ai.providers

import com.goldenagent.app.domain.model.AiProviderConfig
import com.goldenagent.app.domain.model.AiProviderType
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProviderRegistry @Inject constructor() {
    private val configs = mutableMapOf<String, AiProviderConfig>()

    fun register(config: AiProviderConfig) { configs[config.id] = config }
    fun list(): List<AiProviderConfig> = configs.values.toList()
    fun get(id: String): AiProviderConfig? = configs[id]

    fun build(config: AiProviderConfig): AiProvider {
        return when (config.type) {
            AiProviderType.OLLAMA -> OllamaProvider(config.id, config.baseUrl, config.model)
            AiProviderType.OPENAI, AiProviderType.LM_STUDIO, AiProviderType.CUSTOM_REST ->
                OpenAiCompatibleProvider(config.id, config.baseUrl, config.apiKey, config.model)
            AiProviderType.ANTHROPIC ->
                OpenAiCompatibleProvider(config.id, config.baseUrl.ifBlank { "https://api.anthropic.com" }, config.apiKey, config.model)
            AiProviderType.GEMINI ->
                OpenAiCompatibleProvider(config.id, config.baseUrl.ifBlank { "https://generativelanguage.googleapis.com" }, config.apiKey, config.model)
            AiProviderType.LLAMA_CPP ->
                OpenAiCompatibleProvider(config.id, config.baseUrl, config.apiKey, config.model)
        }
    }
}
