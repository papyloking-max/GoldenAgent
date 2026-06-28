# GoldenAgent API Documentation

## AI Provider API
```kotlin
interface AiProvider {
  val id: String
  suspend fun chatStream(request: AiChatRequest): Flow<AiStreamEvent>
}
```
`AiChatRequest(messages, tools, stream=true, temperature=0.3f)`
Stream events: Delta, ToolCall, Done, Error

Providers: Ollama, OpenAI-compatible, Anthropic-compatible, Gemini-compatible, LM Studio, llama.cpp, Custom REST.

Switch dynamically via `ProviderRegistry.register(config)` / `ProviderRegistry.build(config)`.

## Agent API
```kotlin
class AgentRunner {
  fun run(provider: AiProvider, messages: List<ChatMessage>, maxSteps: Int = 8): Flow<Event>
}
```
Events: TextDelta, StepEvent(thought, tool, result), Finished, Error
Implements ReAct + planning + reflection, CoT internal.

## Tool API
```kotlin
interface AgentTool {
  val name: String
  val description: String
  val parametersSchema: String // JSON Schema
  suspend fun invoke(args: JsonObject): ToolResult
}
```
Register via `ToolRegistry.register(tool)`.

Built-in: shell_exec, file_read, file_write

## MCP API
JSON-RPC 2.0

`tools/list` → `{ tools: [{name, description, inputSchema}] }`
`tools/call` → `{ name, arguments }` → `{ success, output }`

Client: `McpClient(endpoint).listTools() / callTool(name, args)`
Server: `McpServer.handle(requestJson): String`

## Memory API
```kotlin
class MemoryStore {
  suspend fun remember(text: String, namespace: String = "default")
  suspend fun recall(query: String, namespace: String = "default", k: Int = 5): List<String>
}
```
Vector cosine similarity, SQLite backed.

## GitHub / Git API
```kotlin
GitService.clone(url, targetDir, token)
GitService.pull(repoDir, token)
GitService.push(repoDir, token)
GitService.commit(repoDir, message)
GitService.branches(repoDir)
GitService.diff(repoDir)
GithubApi.searchRepos(q)
GithubApi.issues(owner, repo)
GithubApi.createIssue(owner, repo, body)
GithubApi.pulls(owner, repo)
```

## Automation API
```kotlin
interface ShellExecutor {
  suspend fun exec(command: String, cwd: String?, timeoutMs: Long): ExecResult
}
```
Implementations: LocalShellExecutor, ShizukuShellExecutor, TermuxShellExecutor
SSH: `SshExecutor.exec(SshTarget, command)`

All privileged exec requires user consent.

## Workspace API
```kotlin
WorkspaceManager.root: File
list(path: String): List<File>
read(path: String): String
write(path: String, content: String)
delete(path: String): Boolean
```

## Terminal API
```kotlin
TerminalSession.run(command: String): ExecResult
output: StateFlow<String>
```

## Secure Storage
```kotlin
SecureStorage.put(key, value)
SecureStorage.get(key): String?
```
Backed by EncryptedSharedPreferences + Android Keystore.

## Plugin SDK
See `docs/PLUGIN_SDK.md`
