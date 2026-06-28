package com.goldenagent.app.security

import android.content.SharedPreferences
import androidx.core.content.edit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SecureStorage @Inject constructor(
    private val prefs: SharedPreferences
) {
    fun put(key: String, value: String) = prefs.edit { putString(key, value) }
    fun get(key: String): String? = prefs.getString(key, null)
    fun remove(key: String) = prefs.edit { remove(key) }
}
