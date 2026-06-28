# GoldenAgent

AI-powered automation agent for Android. Production-ready.

Execute shell commands (local, ADB, Shizuku, Termux, SSH), connect to local/remote LLMs (Ollama, OpenAI, Anthropic, Gemini, LM Studio, llama.cpp / GGUF), GitHub integration, MCP Client/Server, vector memory, workspace editor, and a full terminal.

**Package:** `com.goldenagent.app`  
**Min SDK:** 26 (Android 8.0)  
**Target SDK:** 35  
**Language:** Kotlin 2.0  
**UI:** Jetpack Compose + Material 3

### Features

- **AI Providers:** Ollama, OpenAI-compatible, Anthropic-compatible, Google Gemini, LM Studio, llama.cpp local GGUF, custom REST
- **Automation:** Local shell (Toybox/BusyBox), Termux, ADB, Shizuku, SSH/SFTP
- **Agent Loop:** ReAct, planning, reflection, tool-calling, multi-step, parallel execution, CoT internal
- **MCP:** Full MCP Client + Server, JSON-RPC, tool discovery / registry, local & remote
- **Memory:** SQLite/Room, vector memory (cosine), long-term memory, conversation history, workspace memory
- **Workspace:** Multi-project file explorer, Monaco-style editor, syntax highlighting, search, diff
- **GitHub:** Clone, pull, push, branches, commits, diff, issues, PRs, search – via PAT + Octokit
- **Terminal:** Multi-tab, ANSI colors, history, Termux / ADB / SSH bridges
- **Plugin SDK:** Dynamic plugins, versioning, permissions sandbox
- **Security:** Encrypted DataStore, Android Keystore, BiometricPrompt, certificate pinning, consent gates

### Architecture

Clean Architecture + MVVM

```
presentation (Compose)
  ↓
domain (use cases, models)
  ↓
data (repositories, Room, DataStore, Retrofit, OkHttp)
```

- DI: Hilt
- Async: Coroutines + Flow
- DB: Room 2.6
- Network: Retrofit / OkHttp / WebSockets
- UI: Jetpack Compose Material 3, Navigation 3

See `docs/ARCHITECTURE.md`

### Build

Prerequisites: Android Studio Koala+, JDK 17

```bash
./gradlew assembleDebug
./gradlew assembleRelease
./gradlew bundleRelease
```

Release signing: see `docs/BUILD_RELEASE.md`

CI: `.github/workflows/android-ci.yml`

### Plugin SDK

See `docs/PLUGIN_SDK.md` and module `plugin-sdk/`

### Licenses / Acknowledgements

GoldenAgent is Apache-2.0.

Third-party architectural inspiration (no code copied, licenses respected):
- mcp-agent (lastmile-ai) – Apache-2.0 – MCP client patterns
- OpenAI Agents SDK – Apache-2.0 – tool loop design
- OpenHands software-agent-sdk – MIT – terminal / file tools
- Pydantic AI – MIT – type-safe tool calling
- DroidRun – MIT – Android automation concepts
- agentmemory – MIT – memory schema ideas

All dependencies listed in `docs/THIRD_PARTY_NOTICES.md`

---

© 2026 GoldenAgent
