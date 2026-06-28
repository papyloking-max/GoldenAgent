package com.goldenagent.app.agent

class ToolRegistry {
    private val tools = mutableMapOf<String, AgentTool>()
    fun register(tool: AgentTool) { tools[tool.name] = tool }
    fun get(name: String) = tools[name]
    fun list(): List<AgentTool> = tools.values.toList()
}
