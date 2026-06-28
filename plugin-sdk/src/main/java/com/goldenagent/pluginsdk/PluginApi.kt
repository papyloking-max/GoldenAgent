package com.goldenagent.pluginsdk

/**
 * GoldenAgent Plugin SDK
 * Apache-2.0
 */
interface GoldenPlugin {
    val id: String
    val version: String
    val name: String
    val permissions: Set<PluginPermission>
    suspend fun onLoad(context: PluginContext)
    suspend fun onUnload()
}

interface PluginContext {
    fun registerTool(tool: PluginTool)
    fun log(msg: String)
    fun getConfig(key: String): String?
}

interface PluginTool {
    val name: String
    val description: String
    val jsonSchema: String
    suspend fun invoke(args: String): ToolResult
}

data class ToolResult(val success: Boolean, val output: String)

enum class PluginPermission {
    SHELL, FILE_READ, FILE_WRITE, NETWORK, GITHUB, MCP
}

data class PluginManifest(
    val id: String,
    val version: String,
    val name: String,
    val mainClass: String,
    val permissions: List<PluginPermission>,
    val dependencies: List<String> = emptyList()
)
