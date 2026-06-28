package com.goldenagent.app.mcp

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class McpRpcRequest(
    val jsonrpc: String = "2.0",
    val id: String,
    val method: String,
    val params: JsonElement? = null
)

@Serializable
data class McpRpcResponse(
    val jsonrpc: String = "2.0",
    val id: String,
    val result: JsonElement? = null,
    val error: McpError? = null
)

@Serializable
data class McpError(val code: Int, val message: String)

@Serializable
data class McpToolDescriptor(
    val name: String,
    val description: String,
    val inputSchema: JsonElement
)
