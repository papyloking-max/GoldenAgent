# GoldenAgent – Repository Structure

```
GoldenAgent/
├── app/
│   ├── build.gradle.kts
│   ├── proguard-rules.pro
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/goldenagent/app/
│       │   │   ├── GoldenAgentApp.kt
│       │   │   ├── presentation/
│       │   │   │   ├── MainActivity.kt
│       │   │   │   ├── navigation/ Routes.kt, AppNavHost.kt
│       │   │   │   ├── ui/theme/ Theme.kt, Type.kt
│       │   │   │   ├── screens/ Screens.kt (14 screens)
│       │   │   │   └── viewmodel/ ChatViewModel.kt, WorkspaceViewModel.kt, TerminalViewModel.kt, ModelsViewModel.kt, McpViewModel.kt
│       │   │   ├── domain/
│       │   │   │   ├── model/ ChatMessage.kt, AiProvider.kt
│       │   │   │   ├── repository/ AiProviderRepository.kt, MemoryRepository.kt, GithubRepository.kt, AutomationRepository.kt
│       │   │   │   └── usecase/ SendChatMessageUseCase.kt
│       │   │   ├── data/
│       │   │   │   ├── local/ AppDatabase.kt, SettingsRepository.kt
│       │   │   │   └── repository/ ChatRepository.kt, GithubRepositoryImpl.kt, AutomationRepositoryImpl.kt
│       │   │   ├── ai/
│       │   │   │   └── providers/ AiProvider.kt, OpenAiCompatibleProvider.kt, OllamaProvider.kt, ProviderRegistry.kt
│       │   │   ├── agent/
│       │   │   │   ├── Tool.kt, ToolRegistry.kt, AgentRunner.kt
│       │   │   │   └── tools/ ShellTool.kt, FileReadTool.kt, FileWriteTool.kt, GitTool.kt, McpCallTool.kt
│       │   │   ├── mcp/ McpProtocol.kt, McpClient.kt, McpServer.kt
│       │   │   ├── automation/ ShellExecutor.kt, SshExecutor.kt
│       │   │   ├── github/ GitService.kt, GithubApi.kt
│       │   │   ├── memory/ MemoryStore.kt
│       │   │   ├── workspace/ WorkspaceManager.kt
│       │   │   ├── terminal/ TerminalSession.kt
│       │   │   ├── plugins/ PluginLoader.kt
│       │   │   ├── security/ SecureStorage.kt, BiometricGate.kt, ConsentManager.kt
│       │   │   ├── di/ AppModule.kt
│       │   │   └── util/
│       │   └── res/
│       │       ├── values/ strings.xml, themes.xml
│       │       ├── values-night/
│       │       ├── xml/ network_security_config.xml, file_paths.xml, backup_rules.xml, data_extraction_rules.xml
│       │       └── mipmap-*/ ic_launcher.png / ic_launcher_round.png
│       ├── test/ AgentRunnerTest.kt, MemoryStoreTest.kt
│       └── androidTest/ ExampleInstrumentedTest.kt
├── plugin-sdk/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       └── java/com/goldenagent/pluginsdk/PluginApi.kt
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/ gradle-wrapper.properties
├── .github/workflows/android-ci.yml
├── docs/
│   ├── ARCHITECTURE.md
│   ├── API.md
│   ├── PLUGIN_SDK.md
│   ├── BUILD_RELEASE.md
│   ├── THIRD_PARTY_NOTICES.md
│   └── REPO_STRUCTURE.md
├── README.md
├── CONTRIBUTING.md
├── SECURITY.md
├── CHANGELOG.md
├── LICENSE (Apache-2.0)
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
├── gradlew / gradlew.bat
└── .gitignore
```

## Modules
- **app** – com.goldenagent.app – full Android application
- **plugin-sdk** – com.goldenagent.pluginsdk – Plugin API (GoldenPlugin, PluginTool, PluginManifest)

## Deliverables – all present
1. Full source code – `app/src/main/java`
2. Android Studio project – gradle files, manifest, resources
3. Gradle build scripts – root + app + plugin-sdk + version catalog
4. README – `/README.md`
5. Architecture documentation – `/docs/ARCHITECTURE.md`
6. API documentation – `/docs/API.md`
7. Plugin SDK – `/plugin-sdk/` + `/docs/PLUGIN_SDK.md`
8. Release APK build instructions – `/docs/BUILD_RELEASE.md`
9. AAB build instructions – `/docs/BUILD_RELEASE.md`
10. GitHub repository structure – this file

Builds: `./gradlew assembleDebug`, `./gradlew assembleRelease`, `./gradlew bundleRelease`
