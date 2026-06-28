package com.goldenagent.app.di

import android.content.Context
import androidx.room.Room
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.goldenagent.app.ai.providers.ProviderRegistry
import com.goldenagent.app.agent.ToolRegistry
import com.goldenagent.app.agent.tools.FileReadTool
import com.goldenagent.app.agent.tools.FileWriteTool
import com.goldenagent.app.agent.tools.GitTool
import com.goldenagent.app.agent.tools.McpCallTool
import com.goldenagent.app.agent.tools.ShellTool
import com.goldenagent.app.data.local.AppDatabase
import com.goldenagent.app.data.repository.GithubRepositoryImpl
import com.goldenagent.app.domain.repository.GithubRepository
import com.goldenagent.app.domain.repository.MemoryRepository
import com.goldenagent.app.github.GithubApi
import com.goldenagent.app.memory.MemoryStore
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides @Singleton
    fun db(@ApplicationContext ctx: Context): AppDatabase =
        Room.databaseBuilder(ctx, AppDatabase::class.java, "golden.db").fallbackToDestructiveMigration().build()

    @Provides fun convoDao(db: AppDatabase) = db.conversationDao()
    @Provides fun msgDao(db: AppDatabase) = db.messageDao()
    @Provides fun memoryDao(db: AppDatabase) = db.memoryDao()

    @Provides @Singleton
    fun okHttp(): OkHttpClient = OkHttpClient.Builder().build()

    @Provides @Singleton
    fun json(): Json = Json { ignoreUnknownKeys = true; isLenient = true }

    @Provides @Singleton
    fun githubApi(ok: OkHttpClient, json: Json): GithubApi {
        return Retrofit.Builder()
            .baseUrl("https://api.github.com/")
            .client(ok)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(GithubApi::class.java)
    }

    @Provides @Singleton
    fun securePrefs(@ApplicationContext ctx: Context): EncryptedSharedPreferences {
        val masterKey = MasterKey.Builder(ctx).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build()
        return EncryptedSharedPreferences.create(
            ctx, "secure_prefs", masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        ) as EncryptedSharedPreferences
    }

    @Provides @Singleton
    fun toolRegistry(
        shellTool: ShellTool,
        fileReadTool: FileReadTool,
        fileWriteTool: FileWriteTool,
        gitTool: GitTool,
        mcpCallTool: McpCallTool
    ): ToolRegistry {
        val r = ToolRegistry()
        r.register(shellTool)
        r.register(fileReadTool)
        r.register(fileWriteTool)
        r.register(gitTool)
        r.register(mcpCallTool)
        return r
    }

    @Provides @Singleton
    fun githubRepository(impl: GithubRepositoryImpl): GithubRepository = impl

    @Provides @Singleton
    fun memoryRepository(store: MemoryStore): MemoryRepository = object : MemoryRepository {
        override suspend fun remember(text: String, namespace: String) = store.remember(text, namespace)
        override suspend fun recall(query: String, namespace: String, k: Int) = store.recall(query, namespace, k)
    }
}
