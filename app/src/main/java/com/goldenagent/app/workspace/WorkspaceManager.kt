package com.goldenagent.app.workspace

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WorkspaceManager @Inject constructor(
    @ApplicationContext private val ctx: Context
) {
    val root: File get() = File(ctx.filesDir, "workspace").apply { mkdirs() }

    fun list(path: String = ""): List<File> {
        val dir = File(root, path)
        return dir.listFiles()?.sortedWith(compareBy({ !it.isDirectory }, { it.name.lowercase() })) ?: emptyList()
    }

    fun read(path: String): String = File(root, path).readText()
    fun write(path: String, content: String) {
        val f = File(root, path)
        f.parentFile?.mkdirs()
        f.writeText(content)
    }
    fun delete(path: String): Boolean = File(root, path).deleteRecursively()
}
