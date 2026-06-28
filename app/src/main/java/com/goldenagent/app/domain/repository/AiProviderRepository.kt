package com.goldenagent.app.domain.repository

import com.goldenagent.app.domain.model.AiProviderConfig
import kotlinx.coroutines.flow.Flow

interface AiProviderRepository {
    fun observeProviders(): Flow<List<AiProviderConfig>>
    suspend fun save(config: AiProviderConfig)
    suspend fun delete(id: String)
    suspend fun getActiveId(): String?
    suspend fun setActiveId(id: String)
}
