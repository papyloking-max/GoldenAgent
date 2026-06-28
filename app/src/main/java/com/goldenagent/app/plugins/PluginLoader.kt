package com.goldenagent.app.plugins

import android.content.Context
import com.goldenagent.app.agent.ToolRegistry
import com.goldenagent.app.agent.AgentTool
import com.goldenagent.app.agent.ToolResult
import com.goldenagent.app.pluginsdk.*
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.serialization.json.JsonObject
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PluginLoader @Inject constructor(
    @ApplicationContext private val context: Context,
    private val toolRegistry: ToolRegistry
) {
    private val loaded = mutableMapOf<String, GoldenPlugin>()

    suspend fun loadFromDex(dexPath: String, manifest: PluginManifest): Boolean {
        return try {
            val optimizedDir = File(context.codeCacheDir, "plugins")
            optimizedDir.mkdirs()
            val classLoader = dalvik.system.DexClassLoader(dexPath, optimizedDir.absolutePath, null, context.classLoader)
            val clazz = classLoader.loadClass(manifest.mainClass)
            val plugin = clazz.getDeclaredConstructor().newInstance() as GoldenPlugin
            val pluginContext = object : PluginContext {
                override fun registerTool(tool: PluginTool) {
                    // Bridge PluginTool -> AgentTool with permission check
                    toolRegistry.register(object : AgentTool {
                        override val name = "plugin_${plugin.id}_${tool.name}"
                        override val description = tool.description
                        override val parametersSchema = tool.jsonSchema
                        override suspend fun invoke(args: JsonObject): ToolResult {
                            val r = tool.invoke(args.toString())
                            return ToolResult(r.success, r.output)
                        }
                    })
                }
                override fun log(msg: String) { android.util.Log.i("GoldenPlugin", "[$${plugin.id}] $msg") }
                override fun getConfig(key: String): String? = null
            }
            plugin.onLoad(pluginContext)
            loaded[plugin.id] = plugin
            true
        } catch (e: Exception) {
            android.util.Log.e("PluginLoader", "Load failed", e)
            false
        }
    }

    suspend fun unload(id: String) {
        loaded[id]?.onUnload()
        loaded.remove(id)
    }

    fun list(): List<GoldenPlugin> = loaded.values.toList()
}
