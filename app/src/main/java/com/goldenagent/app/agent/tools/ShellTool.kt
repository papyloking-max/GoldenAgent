package com.goldenagent.app.agent.tools

import com.goldenagent.app.agent.AgentTool
import com.goldenagent.app.agent.ToolResult
import com.goldenagent.app.automation.LocalShellExecutor
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ShellTool @Inject constructor() : AgentTool {
    override val name = "shell_exec"
    override val description = "Execute a shell command on the Android device (user-consented). Returns stdout/stderr."
    override val parametersSchema = """{"type":"object","properties":{"command":{"type":"string"},"cwd":{"type":"string"}}, "required":["command"]}"""

    private val exec = LocalShellExecutor()
    override suspend fun invoke(args: JsonObject): ToolResult {
        val cmd = args["command"]?.jsonPrimitive?.content ?: return ToolResult(false, "missing command")
        val cwd = args["cwd"]?.jsonPrimitive?.content
        val r = exec.exec(cmd, cwd)
        return ToolResult(r.exitCode == 0, "exit=${r.exitCode}\nstdout:\n${r.stdout}\nstderr:\n${r.stderr}")
    }
}
