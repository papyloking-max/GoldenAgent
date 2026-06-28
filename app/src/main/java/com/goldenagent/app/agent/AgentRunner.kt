package com.goldenagent.app.agent

import com.goldenagent.app.ai.providers.AiProvider
import com.goldenagent.app.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AgentRunner @Inject constructor(
    private val toolRegistry: ToolRegistry
) {
    data class Step(val thought: String?, val tool: String?, val result: String?)
    sealed class Event {
        data class TextDelta(val text: String) : Event()
        data class StepEvent(val step: Step) : Event()
        data class Finished(val text: String) : Event()
        data class Error(val message: String) : Event()
    }

    fun run(
        provider: AiProvider,
        messages: List<ChatMessage>,
        maxSteps: Int = 8
    ): Flow<Event> = flow {
        val tools = toolRegistry.list().map { AiTool(it.name, it.description, it.parametersSchema) }
        var history = messages.toMutableList()
        var steps = 0
        var finalText = StringBuilder()

        while (steps < maxSteps) {
            steps++
            var stepOutput = StringBuilder()
            var pendingTool: AiToolCall? = null
            val req = AiChatRequest(history, tools)
            provider.chatStream(req).collect { ev ->
                when (ev) {
                    is AiStreamEvent.Delta -> { stepOutput.append(ev.text); emit(Event.TextDelta(ev.text)) }
                    is AiStreamEvent.ToolCall -> pendingTool = ev.toolCall
                    is AiStreamEvent.Error -> { emit(Event.Error(ev.message)); return@flow }
                    is AiStreamEvent.Done -> {}
                }
            }
            finalText.append(stepOutput)
            if (pendingTool == null) break
            val tool = toolRegistry.get(pendingTool!!.name)
            if (tool == null) {
                history.add(ChatMessage(role = ChatMessage.Role.TOOL, content = "Tool not found: ${pendingTool!!.name}"))
                continue
            }
            val args = runCatching { Json.parseToJsonElement(pendingTool!!.argumentsJson) as JsonObject }.getOrNull() ?: JsonObject(emptyMap())
            val result = tool.invoke(args)
            emit(Event.StepEvent(Step("Calling ${tool.name}", tool.name, result.output)))
            history.add(ChatMessage(role = ChatMessage.Role.ASSISTANT, content = stepOutput.toString()))
            history.add(ChatMessage(role = ChatMessage.Role.TOOL, content = result.output))
            if (!result.success) break
        }
        emit(Event.Finished(finalText.toString()))
    }
}
