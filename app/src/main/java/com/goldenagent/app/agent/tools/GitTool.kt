package com.goldenagent.app.agent.tools

import com.goldenagent.app.agent.AgentTool
import com.goldenagent.app.agent.ToolResult
import com.goldenagent.app.github.GitService
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GitTool @Inject constructor(
    private val git: GitService
) : AgentTool {
    override val name = "git_op"
    override val description = "Git operations: clone, pull, push, commit, status, diff, branches. Params: op, repo_path, url?, message?, token?"
    override val parametersSchema = """{"type":"object","properties":{"op":{"type":"string"},"repo_path":{"type":"string"},"url":{"type":"string"},"message":{"type":"string"},"token":{"type":"string"}},"required":["op","repo_path"]}"""

    override suspend fun invoke(args: JsonObject): ToolResult {
        val op = args["op"]?.jsonPrimitive?.content ?: return ToolResult(false, "missing op")
        val path = args["repo_path"]?.jsonPrimitive?.content ?: return ToolResult(false, "missing repo_path")
        val repoDir = File(path)
        return try {
            val out = when (op) {
                "status" -> git.status(repoDir)
                "diff" -> git.diff(repoDir)
                "branches" -> git.branches(repoDir).joinToString("\n")
                "pull" -> git.pull(repoDir, args["token"]?.jsonPrimitive?.content).getOrThrow()
                "commit" -> git.commit(repoDir, args["message"]?.jsonPrimitive?.content ?: "auto commit").getOrThrow()
                "push" -> {
                    val token = args["token"]?.jsonPrimitive?.content ?: return ToolResult(false, "token required")
                    git.push(repoDir, token).getOrThrow()
                }
                "clone" -> {
                    val url = args["url"]?.jsonPrimitive?.content ?: return ToolResult(false, "url required")
                    git.clone(url, repoDir, args["token"]?.jsonPrimitive?.content).getOrThrow()
                }
                else -> return ToolResult(false, "unknown op")
            }
            ToolResult(true, out)
        } catch (e: Exception) {
            ToolResult(false, e.message ?: "git error")
        }
    }
}
