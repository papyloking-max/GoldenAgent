package com.goldenagent.app.memory

import com.goldenagent.app.data.local.MemoryDao
import com.goldenagent.app.data.local.MemoryVectorEntity
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.sqrt

@Singleton
class MemoryStore @Inject constructor(
    private val dao: MemoryDao
) {
    // Simple bag-of-words embedding for offline use. Replace with real model if available.
    private fun embed(text: String): FloatArray {
        val v = FloatArray(128)
        text.lowercase().split(Regex("\\W+")).forEach {
            if (it.isBlank()) return@forEach
            val h = (it.hashCode() and 0x7fffffff) % v.size
            v[h] += 1f
        }
        val norm = sqrt(v.sumOf { (it*it).toDouble() }.toFloat())
        if (norm > 0) for (i in v.indices) v[i] /= norm
        return v
    }

    suspend fun remember(text: String, namespace: String = "default") {
        val e = embed(text)
        dao.insert(MemoryVectorEntity(text = text, embedding = Json.encodeToString(e.toList()), namespace = namespace))
    }

    suspend fun recall(query: String, namespace: String = "default", k: Int = 5): List<String> {
        val q = embed(query)
        val all = dao.all().filter { it.namespace == namespace }
        return all.map { e ->
            val vec = Json.decodeFromString<List<Float>>(e.embedding).toFloatArray()
            val score = cosine(q, vec)
            e.text to score
        }.sortedByDescending { it.second }.take(k).map { it.first }
    }

    private fun cosine(a: FloatArray, b: FloatArray): Float {
        var dot = 0f; var na = 0f; var nb = 0f
        val n = minOf(a.size, b.size)
        for (i in 0 until n) { dot += a[i]*b[i]; na += a[i]*a[i]; nb += b[i]*b[i] }
        return if (na == 0f || nb == 0f) 0f else dot / kotlin.math.sqrt(na*nb)
    }
}
