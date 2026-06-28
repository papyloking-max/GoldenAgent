package com.goldenagent.app.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore("golden_settings")

@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    object Keys {
        val activeProviderId = stringPreferencesKey("active_provider_id")
        val githubToken = stringPreferencesKey("github_token")
        val themeMode = stringPreferencesKey("theme_mode")
    }

    fun getStringFlow(key: androidx.datastore.preferences.core.Preferences.Key<String>, default: String = ""): Flow<String> =
        context.dataStore.data.map { it[key] ?: default }

    suspend fun setString(key: androidx.datastore.preferences.core.Preferences.Key<String>, value: String) {
        context.dataStore.edit { it[key] = value }
    }

    val activeProviderId: Flow<String> = getStringFlow(Keys.activeProviderId)
    suspend fun setActiveProvider(id: String) = setString(Keys.activeProviderId, id)
}
