package com.goldenagent.app.terminal

import com.goldenagent.app.automation.ExecResult
import com.goldenagent.app.automation.LocalShellExecutor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class TerminalSession(
    val id: String = java.util.UUID.randomUUID().toString(),
    var cwd: String? = null
) {
    private val exec = LocalShellExecutor()
    private val _output = MutableStateFlow("")
    val output: StateFlow<String> = _output

    suspend fun run(command: String): ExecResult {
        _output.value += "\n$ $command\n"
        val r = exec.exec(command, cwd)
        _output.value += r.stdout + r.stderr
        return r
    }
}
