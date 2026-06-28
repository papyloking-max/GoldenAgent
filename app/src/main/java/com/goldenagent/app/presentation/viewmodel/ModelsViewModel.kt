package com.goldenagent.app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.goldenagent.app.ai.providers.ProviderRegistry
import com.goldenagent.app.data.local.SettingsRepository
import com.goldenagent.app.domain.model.AiProviderConfig
import com.goldenagent.app.domain.model.AiProviderType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ModelsViewModel @Inject constructor(
    private val registry: ProviderRegistry,
    private val settings: SettingsRepository
) : ViewModel() {
    private val _providers = MutableStateFlow<List<AiProviderConfig>>(emptyList())
    val providers: StateFlow<List<AiProviderConfig>> = _providers
    val activeId = settings.activeProviderId.stateIn(viewModelScope, SharingStarted.Eagerly, "")

    init {
        // seed with common local providers if empty
        if (registry.list().isEmpty()) {
            registry.register(AiProviderConfig("ollama-local", AiProviderType.OLLAMA, "Ollama Local", "http://10.0.2.2:11434", "", "llama3.2"))
            registry.register(AiProviderConfig("lmstudio", AiProviderType.LM_STUDIO, "LM Studio", "http://10.0.2.2:1234", "", "local-model"))
            registry.register(AiProviderConfig("openai", AiProviderType.OPENAI, "OpenAI", "https://api.openai.com", "", "gpt-4o-mini"))
            registry.register(AiProviderConfig("anthropic", AiProviderType.ANTHROPIC, "Anthropic", "https://api.anthropic.com", "", "claude-3-5-sonnet"))
            registry.register(AiProviderConfig("gemini", AiProviderType.GEMINI, "Gemini", "https://generativelanguage.googleapis.com", "", "gemini-1.5-flash"))
        }
        _providers.value = registry.list()
    }

    fun setActive(id: String) = viewModelScope.launch { settings.setActiveProvider(id) }
}
