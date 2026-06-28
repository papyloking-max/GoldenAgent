package com.goldenagent.app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.goldenagent.app.agent.AgentRunner
import com.goldenagent.app.ai.providers.OpenAiCompatibleProvider
import com.goldenagent.app.ai.providers.ProviderRegistry
import com.goldenagent.app.domain.model.ChatMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val agentRunner: AgentRunner,
    private val providers: ProviderRegistry
) : ViewModel() {
    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages
    private val _input = MutableStateFlow("")
    val input: StateFlow<String> = _input

    fun setInput(s: String) { _input.value = s }

    fun send() {
        val text = _input.value.trim()
        if (text.isEmpty()) return
        _input.value = ""
        val userMsg = ChatMessage(role = ChatMessage.Role.USER, content = text)
        _messages.value = _messages.value + userMsg
        viewModelScope.launch {
            // Use first registered provider or a fallback local stub
            val cfg = providers.list().firstOrNull()
            val provider = cfg?.let { providers.build(it) } ?: OpenAiCompatibleProvider("fallback", "http://localhost:1234", "", "local")
            val history = _messages.value
            var assistantText = ""
            agentRunner.run(provider, history).collect { ev ->
                when (ev) {
                    is AgentRunner.Event.TextDelta -> {
                        assistantText += ev.text
                        val msgs = _messages.value.toMutableList()
                        if (msgs.lastOrNull()?.role == ChatMessage.Role.ASSISTANT) msgs.removeLast()
                        msgs.add(ChatMessage(role = ChatMessage.Role.ASSISTANT, content = assistantText))
                        _messages.value = msgs
                    }
                    is AgentRunner.Event.Finished -> {}
                    is AgentRunner.Event.Error -> {
                        _messages.value = _messages.value + ChatMessage(role = ChatMessage.Role.ASSISTANT, content = "Error: ${ev.message}")
                    }
                    else -> {}
                }
            }
        }
    }
}
