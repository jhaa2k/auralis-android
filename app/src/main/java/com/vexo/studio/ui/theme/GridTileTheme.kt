package com.vexo.studio.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import com.vexo.studio.model.AppSettings
import com.vexo.studio.model.GridGradientDirection

/** All grid chrome is derived from the current palette, never from individual tools' colors. */
internal fun gridTileBrush(palette: VexoPalette, featured: Boolean = false, selected: Boolean = false): Brush {
    val base = if (featured || selected) palette.glassElevated else palette.glassPanel
    val blend = AppSettings.safeGridGradient(palette.gridGradientStrength) *
        if (featured || selected) 1f else .72f
    if (!palette.gridGradientEnabled || blend <= 0f) return SolidColor(base)
    val start = contrastTint(base, palette.accent, palette.textSecondary, blend, 4.5f)
    val tones = listOf(start, base)
    return when (palette.gridGradientDirection) {
        GridGradientDirection.DIAGONAL -> Brush.linearGradient(tones)
        GridGradientDirection.HORIZONTAL -> Brush.horizontalGradient(tones)
        GridGradientDirection.VERTICAL -> Brush.verticalGradient(tones)
    }
}

internal fun gridTileBorder(palette: VexoPalette, featured: Boolean = false, selected: Boolean = false): Color =
    lerp(palette.border, palette.accent.copy(alpha = 1f), when {
        selected -> .70f
        featured -> .34f
        else -> .16f
    })

internal fun gridTileInk(palette: VexoPalette): Color =
    contrastTint(palette.textPrimary, palette.accent, palette.panelElevated, 1f, 4.5f)

internal fun contrastTint(base: Color, tint: Color, against: Color, amount: Float, target: Float): Color {
    fun blended(fraction: Float) = lerp(base, tint.copy(alpha = base.alpha), fraction)
    fun contrast(color: Color): Float {
        val a = color.luminance()
        val b = against.luminance()
        return (maxOf(a, b) + .05f) / (minOf(a, b) + .05f)
    }
    var low = 0f
    var high = amount.coerceIn(0f, 1f)
    if (contrast(blended(high)) >= target) return blended(high)
    if (contrast(base) < target) return base
    repeat(8) {
        val mid = (low + high) / 2f
        if (contrast(blended(mid)) >= target) low = mid else high = mid
    }
    return blended(low)
}
