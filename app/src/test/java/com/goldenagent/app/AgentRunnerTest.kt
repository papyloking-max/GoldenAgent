package com.goldenagent.app

import com.goldenagent.app.agent.AgentRunner
import com.goldenagent.app.agent.ToolRegistry
import com.goldenagent.app.agent.tools.FileReadTool
import com.goldenagent.app.agent.tools.FileWriteTool
import com.goldenagent.app.agent.tools.ShellTool
import org.junit.Assert.assertTrue
import org.junit.Test

class AgentRunnerTest {
    @Test fun toolRegistry_hasShell() {
        val reg = ToolRegistry()
        reg.register(ShellTool())
        reg.register(FileReadTool())
        reg.register(FileWriteTool())
        assertTrue(reg.list().any { it.name == "shell_exec" })
    }
}
