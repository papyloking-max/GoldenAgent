package com.goldenagent.app.data.repository

import com.goldenagent.app.data.local.ConversationDao
import com.goldenagent.app.data.local.ConversationEntity
import com.goldenagent.app.data.local.MessageDao
import com.goldenagent.app.data.local.MessageEntity
import com.goldenagent.app.domain.model.ChatMessage
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatRepository @Inject constructor(
    private val convoDao: ConversationDao,
    private val msgDao: MessageDao
) {
    fun conversations(): Flow<List<ConversationEntity>> = convoDao.observeAll()
    fun messages(conversationId: Long): Flow<List<MessageEntity>> = msgDao.observe(conversationId)

    suspend fun newConversation(title: String): Long = convoDao.insert(ConversationEntity(title = title))
    suspend fun saveMessage(conversationId: Long, msg: ChatMessage) {
        msgDao.insert(MessageEntity(
            conversationId = conversationId,
            role = msg.role.name,
            content = msg.content,
            timestamp = msg.timestamp
        ))
    }
}
