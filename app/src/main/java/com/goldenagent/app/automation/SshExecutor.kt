package com.goldenagent.app.automation

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import net.schmizz.sshj.SSHClient
import net.schmizz.sshj.transport.verification.PromiscuousVerifier
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit

class SshExecutor {
    data class SshTarget(val host: String, val port: Int = 22, val username: String, val password: String? = null)

    suspend fun exec(target: SshTarget, command: String): ExecResult = withContext(Dispatchers.IO) {
        val ssh = SSHClient()
        try {
            ssh.addHostKeyVerifier(PromiscuousVerifier())
            ssh.connect(target.host, target.port)
            if (target.password != null) ssh.authPassword(target.username, target.password)
            else throw IllegalArgumentException("SSH key auth not configured - provide password")
            ssh.startSession().use { session ->
                val cmd = session.exec(command)
                val out = ByteArrayOutputStream()
                val err = ByteArrayOutputStream()
                cmd.inputStream.copyTo(out)
                cmd.errorStream.copyTo(err)
                cmd.join(30, TimeUnit.SECONDS)
                ExecResult(cmd.exitStatus ?: -1, out.toString(), err.toString())
            }
        } catch (e: Exception) {
            ExecResult(-1, "", e.message ?: "ssh error")
        } finally {
            runCatching { ssh.disconnect() }
        }
    }
}
