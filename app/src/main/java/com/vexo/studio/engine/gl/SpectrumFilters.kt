package com.vexo.studio.engine.gl

import kotlin.math.PI
import kotlin.math.cos

object SpectrumFilters {
    fun smooth(values: FloatArray, radius: Int): FloatArray {
        val r = radius.coerceIn(0, 20)
        if (r == 0 || values.isEmpty()) return values

        // Avee's softness uses a wrapped Hamming window with a gain divisor.
        val taps = 2 * r + 1
        val weights = FloatArray(taps) { tap ->
            val phase = 2.0 * PI * (tap + 1) / (taps + 1)
            (0.54f - 0.46f * cos(phase).toFloat() - 0.05f).coerceAtLeast(0f)
        }
        val divisor = maxOf(1f, taps * 0.05f)
        return FloatArray(values.size) { index ->
            var sum = 0f
            for (tap in weights.indices) {
                val neighbor = Math.floorMod(index + tap - r, values.size)
                sum += values[neighbor] * weights[tap]
            }
            sum / divisor
        }
    }
}
