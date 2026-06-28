package com.goldenagent.app.domain.usecase

import com.goldenagent.app.agent.AgentRunner
import com.goldenagent.app.ai.providers.AiProvider
import com.goldenagent.app.domain.model.ChatMessage
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SendChatMessageUseCase @Inject constructor(
    private val runner: AgentRunner
) {
    operator fun invoke(provider: AiProvider, history: List<ChatMessage>): Flow<AgentRunner.Event> =
        runner.run(provider, history)
}
