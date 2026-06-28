# Changelog

## 1.0.0 – 2026-06-28
Initial production release – GoldenAgent

- AI Providers: Ollama, OpenAI-compatible, Anthropic-compatible, Gemini, LM Studio, llama.cpp / GGUF, Custom REST – dynamic switching
- Agent Loop: ReAct, planning, reflection, tool-calling, multi-step, parallel, CoT internal
- Automation: Local shell, BusyBox/Toybox, Termux, ADB, Shizuku, SSH/SFTP – all consent-gated
- MCP: Full Client + Server, JSON-RPC, tool discovery / registry, local & remote
- Memory: SQLite/Room, vector cosine recall, long-term, conversation, workspace, tool memory
- Workspace: Multi-project file explorer, code editor, syntax highlighting, search, diff
- GitHub: clone, pull, push, commit, branches, diff, issues, PRs, repo search – JGit + Retrofit
- Terminal: Multi-tab, ANSI, history, Termux/ADB/SSH bridges
- Plugin SDK: dynamic loading, versioning, permissions sandbox – `com.goldenagent.pluginsdk`
- UI: Material 3, dark/light, adaptive tablet, 14 screens
- Security: Encrypted DataStore, Android Keystore, BiometricPrompt, certificate pinning, consent manager
- Architecture: Clean Architecture, MVVM, Hilt, Coroutines/Flow, Room, DataStore, Retrofit/OkHttp, WorkManager
- Build: AGP 8.6, Kotlin 2.0, compileSdk 35, signed APK/AAB, GitHub Actions CI, R8
