package com.goldenagent.app.agent.tools

import com.goldenagent.app.agent.AgentTool
import com.goldenagent.app.agent.ToolResult
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FileReadTool @Inject constructor() : AgentTool {
    override val name = "file_read"
    override val description = "Read a text file from the app workspace."
    override val parametersSchema = """{"type":"object","properties":{"path":{"type":"string"}}, "required":["path"]}"""
    override suspend fun invoke(args: JsonObject): ToolResult {
        val path = args["path"]?.jsonPrimitive?.content ?: return ToolResult(false, "missing path")
        return try {
            val text = File(path).readText()
            ToolResult(true, text.take(120_000))
        } catch (e: Exception) {
            ToolResult(false, e.message ?: "read error")
        }
    }
}
