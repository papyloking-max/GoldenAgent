package com.goldenagent.app

import org.junit.Test
import kotlin.math.sqrt

class MemoryStoreTest {
    @Test fun cosine_similarity() {
        fun cos(a: FloatArray, b: FloatArray): Float {
            var d=0f; var na=0f; var nb=0f
            for(i in a.indices){ d+=a[i]*b[i]; na+=a[i]*a[i]; nb+=b[i]*b[i] }
            return d / sqrt(na*nb)
        }
        val v = floatArrayOf(1f,0f)
        assert(cos(v,v) > 0.99f)
    }
}
