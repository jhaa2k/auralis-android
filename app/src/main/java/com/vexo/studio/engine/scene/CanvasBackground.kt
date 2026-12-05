package com.vexo.studio.engine.scene

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

object CanvasBackground {
    data class GradientAxis(val dx: Float, val dy: Float, val halfLength: Float) {
        fun fraction(centeredX: Float, centeredY: Float): Float =
            (.5f + (centeredX * dx + centeredY * dy) / (2f * halfLength)).coerceIn(0f, 1f)
    }

    fun axis(angleDegrees: Float, width: Int, height: Int): GradientAxis {
        val angle = Math.toRadians((angleDegrees.takeIf { it.isFinite() } ?: 90f).toDouble())
        val dx = cos(angle).toFloat()
        val dy = sin(angle).toFloat()
        return GradientAxis(dx, dy, (abs(dx) * width + abs(dy) * height) * .5f)
    }

    fun withOpacity(argb: Int, opacity: Float): Int {
        val safe = (opacity.takeIf { it.isFinite() } ?: 1f).coerceIn(0f, 1f)
        return (((argb ushr 24) * safe).roundToInt() shl 24) or (argb and 0xFFFFFF)
    }
}
