package com.vexo.studio.ui.components

/** Shared travel range for the projection sliders and the corner pad. */
internal object SurfaceCornerPadPolicy {
    const val min = -.25f
    const val max = 1.25f
    private const val span = max - min

    fun fraction(coordinate: Float): Float =
        ((coordinate.takeIf(Float::isFinite) ?: 0f).coerceIn(min, max) - min) / span

    fun coordinate(fraction: Float): Float =
        min + (fraction.takeIf(Float::isFinite) ?: 0f).coerceIn(0f, 1f) * span
}
