# GoldenAgent Plugin SDK

Version: 1.0
Package: `com.goldenagent.pluginsdk`

## Manifest
```json
{
  "id": "com.example.myplugin",
  "version": "1.0.0",
  "name": "My Plugin",
  "mainClass": "com.example.MyPlugin",
  "permissions": ["FILE_READ","NETWORK"],
  "dependencies": []
}
```

## Implementing a Plugin
```kotlin
class MyPlugin : GoldenPlugin {
  override val id = "com.example.myplugin"
  override val version = "1.0.0"
  override val name = "My Plugin"
  override val permissions = setOf(PluginPermission.FILE_READ, PluginPermission.NETWORK)

  override suspend fun onLoad(context: PluginContext) {
    context.registerTool(object : PluginTool {
      override val name = "hello"
      override val description = "Say hello"
      override val jsonSchema = """{"type":"object","properties":{}}"""
      override suspend fun invoke(args: String) = ToolResult(true, "Hello from plugin")
    })
  }
  override suspend fun onUnload() {}
}
```

## Permissions
SHELL, FILE_READ, FILE_WRITE, NETWORK, GITHUB, MCP

User must grant each permission explicitly. Plugins run sandboxed via DexClassLoader with restricted ClassLoader.

## Distribution
- Package as .gap (zip with manifest.json + classes.dex + assets)
- Install via Plugins screen → Install from file / URL
- Versioning + update checks built-in
- Dependency resolution via Maven coordinates (offline cache supported)

## Tool Registration
`PluginContext.registerTool(PluginTool)` – tools become available to the AgentRunner immediately, and are exposed via MCP Server.

See `plugin-sdk/src/main/java/com/goldenagent/pluginsdk/PluginApi.kt`
