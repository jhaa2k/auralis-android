package com.vexo.studio.engine.scene

import com.vexo.studio.model.ParticleShape
import kotlin.math.PI

/** Sprite choice uses the existing per-particle spawn phase: no extra RNG
 * calls, no per-frame flicker, and legacy seeded motion is unchanged. */
object ParticleShapeSelection {
    val shapes = ParticleShape.entries.filter { it !in setOf(ParticleShape.TEXTURE, ParticleShape.RANDOM, ParticleShape.RANDOM_ALL) }
    private const val ORIGINAL_SHAPES = 16
    private val fullTurn = (2 * PI).toFloat()
    const val COLUMNS=4
    const val CELL=128
    const val WIDTH = COLUMNS * CELL
    const val HEIGHT = 8 * CELL
    fun index(shape:ParticleShape,phase:Float):Int {
        if (shape == ParticleShape.RANDOM || shape == ParticleShape.RANDOM_ALL) {
            val count = if (shape == ParticleShape.RANDOM) ORIGINAL_SHAPES else shapes.size
            val unit = (phase.takeIf { it.isFinite() } ?: 0f) / fullTurn
            return (unit * count).toInt().coerceIn(0, count - 1)
        }
        return shapes.indexOf(shape)
    }
    // Half-texel inset plus transparent gutters in the atlas avoid cross-cell bleed.
    fun uv(index:Int):FloatArray {
        require(index in shapes.indices)
        val u0=(index%COLUMNS*CELL+.5f)/WIDTH
        val v0=(index/COLUMNS*CELL+.5f)/HEIGHT
        val u1=(index%COLUMNS*CELL+CELL-.5f)/WIDTH
        val v1=(index/COLUMNS*CELL+CELL-.5f)/HEIGHT
        return floatArrayOf(u0,v0,u1,v0,u0,v1,u0,v1,u1,v0,u1,v1)
    }
    fun sizeMultiplier(phase: Float, variation: Float): Float {
        val amount = variation.takeIf { it.isFinite() }?.coerceIn(0f, 0.9f) ?: 0f
        return 1f + amount * signedPhase(phase)
    }

    fun rotation(phase: Float, age: Float, random: Boolean, spin: Float, initial: Float = 0f, spinVariation: Float = 0f): Float {
        val p = if (random) phase.takeIf { it.isFinite() } ?: 0f else 0f
        val t = age.takeIf { it.isFinite() }?.coerceAtLeast(0f) ?: 0f
        val base = spin.takeIf { it.isFinite() }?.coerceIn(-720f, 720f) ?: 0f
        val variation = spinVariation.takeIf { it.isFinite() }?.coerceIn(0f, 720f) ?: 0f
        val rate = base + variation * signedPhase(phase + PI.toFloat())
        val offset = initial.takeIf { it.isFinite() }?.rem(360f) ?: 0f
        return p + (offset + ((t.toDouble() * rate) % 360.0).toFloat()) * PI.toFloat() / 180f
    }

    private fun signedPhase(phase: Float): Float {
        if (!phase.isFinite()) return 0f
        val unit = phase.rem(fullTurn) / fullTurn
        return (if (unit < 0f) unit + 1f else unit) * 2f - 1f
    }
}
