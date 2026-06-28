package com.goldenagent.app.data.repository

import com.goldenagent.app.automation.ExecResult
import com.goldenagent.app.automation.LocalShellExecutor
import com.goldenagent.app.automation.SshExecutor
import com.goldenagent.app.domain.repository.AutomationRepository
import com.goldenagent.app.security.ConsentManager
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AutomationRepositoryImpl @Inject constructor(
    private val consent: ConsentManager
) : AutomationRepository {
    private val local = LocalShellExecutor()
    private val ssh = SshExecutor()

    override suspend fun execShell(command: String, cwd: String?): ExecResult {
        val granted = consent.requireConsent("shell:$command")
        if (!granted) return ExecResult(-1, "", "user denied")
        return local.exec(command, cwd)
    }

    override suspend fun execSsh(host: String, user: String, password: String, command: String): ExecResult {
        val granted = consent.requireConsent("ssh:$user@$host $command")
        if (!granted) return ExecResult(-1, "", "user denied")
        return ssh.exec(SshExecutor.SshTarget(host, 22, user, password), command)
    }

    override suspend fun requireConsent(action: String): Boolean = consent.requireConsent(action)
}
