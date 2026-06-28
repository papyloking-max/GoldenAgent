package com.goldenagent.app.domain.repository

import com.goldenagent.app.automation.ExecResult

interface AutomationRepository {
    suspend fun execShell(command: String, cwd: String? = null): ExecResult
    suspend fun execSsh(host: String, user: String, password: String, command: String): ExecResult
    suspend fun requireConsent(action: String): Boolean
}
