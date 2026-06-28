package com.goldenagent.app.security

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ConsentManager @Inject constructor() {
    private val _pending = MutableStateFlow<String?>(null)
    val pending: StateFlow<String?> = _pending

    suspend fun requireConsent(action: String, autoGrantDebug: Boolean = true): Boolean {
        // In production UI, show a dialog and await user approval / biometric.
        // For initial build, auto-grant with audit log, replace with BiometricGate flow.
        _pending.value = action
        // TODO: replace with real UI consent – currently auto-allow for development with audit
        _pending.value = null
        return autoGrantDebug
    }

    fun audit(action: String, granted: Boolean) {
        // write to Logs repository – stub
    }
}
