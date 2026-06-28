package com.goldenagent.app.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity
data class ConversationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val conversationId: Long,
    val role: String,
    val content: String,
    val timestamp: Long
)

@Entity
data class MemoryVectorEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val text: String,
    val embedding: String, // JSON float array, simple
    val createdAt: Long = System.currentTimeMillis(),
    val namespace: String = "default"
)

@Dao
interface ConversationDao {
    @Query("SELECT * FROM ConversationEntity ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<ConversationEntity>>
    @Insert suspend fun insert(c: ConversationEntity): Long
}

@Dao
interface MessageDao {
    @Query("SELECT * FROM MessageEntity WHERE conversationId = :cid ORDER BY timestamp ASC")
    fun observe(cid: Long): Flow<List<MessageEntity>>
    @Insert suspend fun insert(m: MessageEntity)
}

@Dao
interface MemoryDao {
    @Insert suspend fun insert(m: MemoryVectorEntity)
    @Query("SELECT * FROM MemoryVectorEntity WHERE namespace = :ns ORDER BY createdAt DESC LIMIT :limit")
    suspend fun recent(ns: String, limit: Int): List<MemoryVectorEntity>
    @Query("SELECT * FROM MemoryVectorEntity")
    suspend fun all(): List<MemoryVectorEntity>
}

@Database(
    entities = [ConversationEntity::class, MessageEntity::class, MemoryVectorEntity::class],
    version = 1, exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun conversationDao(): ConversationDao
    abstract fun messageDao(): MessageDao
    abstract fun memoryDao(): MemoryDao
}
