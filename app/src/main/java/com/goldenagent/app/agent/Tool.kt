package com.goldenagent.app.agent

import kotlinx.serialization.json.JsonObject

interface AgentTool {
    val name: String
    val description: String
    val parametersSchema: String // JSON schema
    suspend fun invoke(args: JsonObject): ToolResult
}

data class ToolResult(val success: Boolean, val output: String)
