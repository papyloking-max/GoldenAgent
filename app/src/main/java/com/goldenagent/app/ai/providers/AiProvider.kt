package com.goldenagent.app.ai.providers

import com.goldenagent.app.domain.model.AiChatRequest
import com.goldenagent.app.domain.model.AiStreamEvent
import kotlinx.coroutines.flow.Flow

interface AiProvider {
    val id: String
    suspend fun chatStream(request: AiChatRequest): Flow<AiStreamEvent>
}
