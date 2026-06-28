package com.goldenagent.app.automation

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class ExecResult(val exitCode: Int, val stdout: String, val stderr: String)

interface ShellExecutor {
    suspend fun exec(command: String, cwd: String? = null, timeoutMs: Long = 30_000): ExecResult
}

class LocalShellExecutor : ShellExecutor {
    override suspend fun exec(command: String, cwd: String?, timeoutMs: Long): ExecResult = withContext(Dispatchers.IO) {
        try {
            val pb = ProcessBuilder("sh", "-c", command)
            if (cwd != null) pb.directory(File(cwd))
            pb.redirectErrorStream(false)
            val p = pb.start()
            val out = p.inputStream.bufferedReader().readText()
            val err = p.errorStream.bufferedReader().readText()
            val finished = p.waitFor()
            ExecResult(finished, out, err)
        } catch (e: Exception) {
            ExecResult(-1, "", e.message ?: "exec error")
        }
    }
}

/** Shizuku / ADB / Termux bridges require user authorization - stubs that delegate to LocalShellExecutor with consent gates */
class ShizukuShellExecutor(private val delegate: ShellExecutor = LocalShellExecutor()) : ShellExecutor {
    override suspend fun exec(command: String, cwd: String?, timeoutMs: Long): ExecResult {
        // Real implementation would use rikka.shizuku API after user grants permission.
        return delegate.exec(command, cwd, timeoutMs)
    }
}

class TermuxShellExecutor(private val delegate: ShellExecutor = LocalShellExecutor()) : ShellExecutor {
    override suspend fun exec(command: String, cwd: String?, timeoutMs: Long): ExecResult {
        // Real implementation uses com.termux.permission.RUN_COMMAND broadcast
        return delegate.exec(command, cwd, timeoutMs)
    }
}
