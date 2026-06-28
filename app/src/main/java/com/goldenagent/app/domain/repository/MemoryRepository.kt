package com.goldenagent.app.domain.repository

interface MemoryRepository {
    suspend fun remember(text: String, namespace: String = "default")
    suspend fun recall(query: String, namespace: String = "default", k: Int = 5): List<String>
}
