package com.vexo.studio.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vexo.studio.R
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
        bg = Color(0xFFEDF3F1), panel = Color(0xFFFAFCFB), panelElevated = Color(0xFFD7E9E5),
        border = Color(0xFFB7CBC6), textPrimary = Color(0xFF142421), textSecondary = Color(0xFF45605A),
        accent = Color(0xFF006254), accentOn = Color.White, danger = Color(0xFFA32938),
    ) else VexoPalette(
        bg = Color(0xFF101716), panel = Color(0xFF172320), panelElevated = Color(0xFF243E37),
        border = Color(0xFF3B554E), textPrimary = Color(0xFFF1F9F5), textSecondary = Color(0xFFB1CCC5),
        accent = Color(0xFF77E2C6), accentOn = Color(0xFF033B2E), danger = Color(0xFFFFA8AC),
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
    val poppins = FontFamily(
        Font(R.font.poppins_regular, FontWeight.Normal),
        Font(R.font.poppins_medium, FontWeight.Medium),
        Font(R.font.poppins_semibold, FontWeight.SemiBold),
        Font(R.font.poppins_bold, FontWeight.Bold),
    )
    val system = Typography()
    fun apply(base: TextStyle, size: Int, line: Int, weight: FontWeight = FontWeight.Normal) =
        base.copy(fontFamily = poppins, fontSize = (size * scale).sp,
            lineHeight = (line * scale).sp, fontWeight = weight)
    val type = Typography(
        displayLarge = apply(system.displayLarge, 50, 59, FontWeight.Bold),
        displayMedium = apply(system.displayMedium, 42, 51, FontWeight.Bold),
        displaySmall = apply(system.displaySmall, 36, 45, FontWeight.Bold),
        headlineLarge = apply(system.headlineLarge, 30, 40, FontWeight.SemiBold),
        headlineMedium = apply(system.headlineMedium, 26, 35, FontWeight.SemiBold),
        headlineSmall = apply(system.headlineSmall, 23, 31, FontWeight.SemiBold),
        titleLarge = apply(system.titleLarge, 20, 27, FontWeight.SemiBold),
        titleMedium = apply(system.titleMedium, 16, 23, FontWeight.SemiBold),
        titleSmall = apply(system.titleSmall, 14, 20, FontWeight.Medium),
        bodyLarge = apply(system.bodyLarge, 16, 23),
        bodyMedium = apply(system.bodyMedium, 14, 21),
        bodySmall = apply(system.bodySmall, 12, 18),
        labelLarge = apply(system.labelLarge, 13, 19, FontWeight.Medium),
        labelMedium = apply(system.labelMedium, 11, 17, FontWeight.Medium),
        labelSmall = apply(system.labelSmall, 10, 15, FontWeight.Medium).copy(fontFeatureSettings = "tnum"),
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
