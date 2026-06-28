package com.goldenagent.app.agent.tools

import com.goldenagent.app.agent.AgentTool
import com.goldenagent.app.agent.ToolResult
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FileWriteTool @Inject constructor() : AgentTool {
    override val name = "file_write"
    override val description = "Write text to a file (creates dirs). Requires user consent via tool gate."
    override val parametersSchema = """{"type":"object","properties":{"path":{"type":"string"},"content":{"type":"string"}},"required":["path","content"]}"""
    override suspend fun invoke(args: JsonObject): ToolResult {
        val path = args["path"]?.jsonPrimitive?.content ?: return ToolResult(false, "missing path")
        val content = args["content"]?.jsonPrimitive?.content ?: ""
        return try {
            val f = File(path)
            f.parentFile?.mkdirs()
            f.writeText(content)
            ToolResult(true, "Wrote ${content.length} bytes to $path")
        } catch (e: Exception) {
            ToolResult(false, e.message ?: "write error")
        }
    }
}
