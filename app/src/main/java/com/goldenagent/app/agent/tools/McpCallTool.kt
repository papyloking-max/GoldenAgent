package com.goldenagent.app.agent.tools

import com.goldenagent.app.agent.AgentTool
import com.goldenagent.app.agent.ToolResult
import com.goldenagent.app.mcp.McpClient
import kotlinx.serialization.json.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class McpCallTool @Inject constructor() : AgentTool {
    override val name = "mcp_call"
    override val description = "Call a tool on a remote MCP server. Params: endpoint, tool_name, arguments_json"
    override val parametersSchema = """{"type":"object","properties":{"endpoint":{"type":"string"},"tool_name":{"type":"string"},"arguments_json":{"type":"string"}}, "required":["endpoint","tool_name"]}"""

    override suspend fun invoke(args: JsonObject): ToolResult {
        val endpoint = args["endpoint"]?.jsonPrimitive?.content ?: return ToolResult(false, "missing endpoint")
        val toolName = args["tool_name"]?.jsonPrimitive?.content ?: return ToolResult(false, "missing tool_name")
        val argumentsJson = args["arguments_json"]?.jsonPrimitive?.content ?: "{}"
        return try {
            val client = McpClient(endpoint)
            val argObj = Json.parseToJsonElement(argumentsJson).jsonObject
            val result = client.callTool(toolName, argObj)
            ToolResult(true, result.toString())
        } catch (e: Exception) {
            ToolResult(false, e.message ?: "mcp error")
        }
    }
}
