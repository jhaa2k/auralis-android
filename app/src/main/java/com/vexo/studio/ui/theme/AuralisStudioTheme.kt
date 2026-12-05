package com.vexo.studio.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vexo.studio.model.AppSettings
import com.vexo.studio.ui.components.LocalAuralisControlChrome
import com.vexo.studio.model.ThemePreset

internal fun AppSettings.usesPaper() = themePreset !in setOf(
    ThemePreset.MONOCHROME_DARK, ThemePreset.CITRUS_DARK, ThemePreset.AMBER_CONSOLE,
)

@Composable
internal fun AuralisStudioTheme(settings: AppSettings, content: @Composable () -> Unit) {
    val paper = settings.usesPaper()
    val base = if (paper) VexoPalette(
        bg = Color(0xFFF5F1EA), panel = Color(0xFFFFFBF5), panelElevated = Color(0xFFE8E6FD),
        border = Color(0xFFC8C1B3), textPrimary = Color(0xFF252321), textSecondary = Color(0xFF5D564E),
        accent = Color(0xFF3932B5), accentOn = Color.White, danger = Color(0xFF9D2925),
    ) else VexoPalette(
        bg = Color(0xFF1F1D23), panel = Color(0xFF28252D), panelElevated = Color(0xFF3A334D),
        border = Color(0xFF514858), textPrimary = Color(0xFFFFF7E9), textSecondary = Color(0xFFC9BDC9),
        accent = Color(0xFFC4BDFF), accentOn = Color(0xFF252050), danger = Color(0xFFFFACA1),
    )
    val p = if (settings.customAccentAllThemes) {
        val tint = Color(settings.customAccentArgb)
        base.copy(accent = tint, accentOn = if (tint.luminance() >= .179f) Color.Black else Color.White)
    } else base
    val scheme = (if (paper) lightColorScheme() else darkColorScheme()).copy(
        primary = p.accent, onPrimary = p.accentOn,
        primaryContainer = p.panelElevated, onPrimaryContainer = p.textPrimary,
        secondary = p.accent, onSecondary = p.accentOn,
        secondaryContainer = p.panelElevated, onSecondaryContainer = p.textPrimary,
        tertiary = p.accent, onTertiary = p.accentOn,
        background = p.bg, onBackground = p.textPrimary, surface = p.panel, onSurface = p.textPrimary,
        surfaceVariant = p.panelElevated, onSurfaceVariant = p.textSecondary, surfaceTint = Color.Transparent,
        surfaceContainer = p.panel, surfaceContainerLow = p.panel, surfaceContainerHigh = p.panelElevated,
        outline = p.border, outlineVariant = p.border, error = p.danger,
    )
    val scale = settings.uiTextScale.coerceIn(.9f, 1.2f)
    val type = Typography(
        headlineSmall = TextStyle(fontFamily = FontFamily.Serif, fontSize = (27 * scale).sp, lineHeight = (32 * scale).sp),
        titleLarge = TextStyle(fontFamily = FontFamily.Serif, fontSize = (23 * scale).sp, lineHeight = (29 * scale).sp),
        titleMedium = TextStyle(fontSize = (17 * scale).sp, fontWeight = FontWeight.SemiBold),
        titleSmall = TextStyle(fontSize = (14 * scale).sp, fontWeight = FontWeight.Medium),
        bodyMedium = TextStyle(fontSize = (14 * scale).sp, lineHeight = (20 * scale).sp),
        bodySmall = TextStyle(fontSize = (12 * scale).sp, lineHeight = (17 * scale).sp),
        labelMedium = TextStyle(fontSize = (12 * scale).sp, lineHeight = (16 * scale).sp, fontWeight = FontWeight.Medium),
        labelSmall = TextStyle(fontFamily = FontFamily.Monospace, fontSize = (10 * scale).sp, lineHeight = (15 * scale).sp),
    )
    val shapes = Shapes(
        extraSmall = RoundedCornerShape(3.dp), small = RoundedCornerShape(5.dp),
        medium = RoundedCornerShape(7.dp), large = RoundedCornerShape(10.dp), extraLarge = RoundedCornerShape(14.dp),
    )
    CompositionLocalProvider(
        LocalVexoPalette provides p.copy(glassEnabled = false, gridGradientEnabled = false, radiusDp = 6f),
        LocalUppercaseInterfaceText provides false,
        LocalAuralisControlChrome provides true,
    ) {
        MaterialTheme(colorScheme = scheme, typography = type, shapes = shapes) {
            CompositionLocalProvider(LocalContentColor provides p.textPrimary, content = content)
        }
    }
}
