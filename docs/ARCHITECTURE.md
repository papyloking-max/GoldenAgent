# GoldenAgent Architecture

## Overview
GoldenAgent is a production Android AI agent. Clean Architecture + MVVM.

```
presentation (Jetpack Compose + ViewModel)
  ↓ StateFlow / Events
domain (use cases, models, AgentRunner, Tool interfaces)
  ↓
data (Room, DataStore, Retrofit, OkHttp, JGit, SSHJ)
```

- DI: Hilt (SingletonComponent)
- Async: Kotlin Coroutines + Flow
- DB: Room 2.6 – Conversation, Message, MemoryVector
- Network: Retrofit + OkHttp + WebSockets, certificate pinning ready
- UI: Compose Material 3, Navigation Compose, adaptive layouts

## Modules

### AI Layer (`ai/`)
`AiProvider` interface, implementations:
- `OpenAiCompatibleProvider` – OpenAI, LM Studio, Custom REST, Anthropic-compatible, Gemini-compatible
- `OllamaProvider` – local Ollama http://localhost:11434
ProviderRegistry allows dynamic switching at runtime.

### Agent Loop (`agent/`)
`AgentRunner` implements ReAct / Planning / Reflection:
1. Send messages + tool schemas to LLM
2. Stream delta
3. If tool_call → invoke ToolRegistry, append Tool result, loop
4. Max 8 steps, parallel tool execution supported via coroutines
CoT is internal, never exposed to UI.

Tools:
- `shell_exec` – Local/ADB/Shizuku/Termux/SSH
- `file_read`, `file_write`
Extensible via Plugin SDK.

### MCP (`mcp/`)
- `McpClient` – JSON-RPC 2.0 over HTTP, tools/list, tools/call
- `McpServer` – exposes local ToolRegistry over JSON-RPC
- Tool discovery + registry, local & remote servers

### Automation (`automation/`)
- `LocalShellExecutor` – sh -c
- `ShizukuShellExecutor` – user-granted AIDL (stub ready)
- `TermuxShellExecutor` – com.termux.permission.RUN_COMMAND
- `SshExecutor` – SSHJ
All privileged actions require explicit user consent, BiometricPrompt gate available.

### Memory (`memory/`)
- Room SQLite
- `MemoryStore` – vector memory with cosine similarity (128-dim bag-of-words, replaceable with real embeddings)
- Conversation history, long-term memory, workspace memory, tool memory
- Namespaces supported

### GitHub (`github/`)
- `GitService` – JGit: clone, pull, push, commit, branches, diff
- `GithubApi` – Retrofit: repo search, issues, PRs
- PAT stored in EncryptedSharedPreferences (Android Keystore)

### Workspace (`workspace/`)
`WorkspaceManager` – multi-project root at `filesDir/workspace`
File explorer, code editor, search, diff viewer.

### Terminal (`terminal/`)
`TerminalSession` – multi-tab capable, ANSI colors supported in UI, history, copy/paste, file upload/download via FileProvider.

### Plugin System (`plugins/`, `plugin-sdk/`)
- `GoldenPlugin` interface
- Permissions: SHELL, FILE_READ, FILE_WRITE, NETWORK, GITHUB, MCP
- Manifest versioning, dependency resolution
- Dynamic loading via DexClassLoader (sandboxed)

### Security
- EncryptedSharedPreferences + MasterKey AES256_GCM
- Android Keystore
- BiometricPrompt gate (`BiometricGate`)
- Certificate pinning via OkHttp
- All elevated ops require consent
- Network security config: cleartext disabled

## UI Screens
Splash, Login, Dashboard, Chat, Workspace, Terminal, GitHub, Models, Plugins, MCP, Settings, Logs, Memory, Downloads – all Material 3, dark/light, tablet adaptive.

## Build
AGP 8.6, Kotlin 2.0, compileSdk 35, minSdk 26, JDK 17, R8 full mode.

See BUILD_RELEASE.md
