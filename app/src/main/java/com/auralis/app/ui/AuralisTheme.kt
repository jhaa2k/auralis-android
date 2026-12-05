package com.auralis.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

internal val DeepTide = Color(0xFF0B1519)
internal val Slate = Color(0xFF14242A)
internal val Raised = Color(0xFF1B3037)
internal val SeaGlass = Color(0xFFA1E9D5)
internal val Clay = Color(0xFFFFB398)
internal val Paper = Color(0xFFF3F7F0)
internal val Mist = Color(0xFFB2C7C7)
internal val Hairline = Color(0xFF344D51)

private val colors = darkColorScheme(
    primary = SeaGlass, onPrimary = DeepTide, primaryContainer = Color(0xFF224B42),
    onPrimaryContainer = SeaGlass, secondary = Clay, onSecondary = DeepTide,
    background = DeepTide, onBackground = Paper, surface = Slate, onSurface = Paper,
    surfaceVariant = Raised, onSurfaceVariant = Mist, outline = Hairline,
    outlineVariant = Hairline, surfaceTint = SeaGlass,
)

private val typography = Typography(
    headlineMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 27.sp, lineHeight = 32.sp, letterSpacing = (-.8).sp),
    titleLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 27.sp, letterSpacing = (-.4).sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = .35.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 15.sp, letterSpacing = .45.sp),
    bodySmall = TextStyle(fontSize = 13.sp, lineHeight = 18.sp)
)

@Composable
internal fun AuralisTheme(content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = colors, typography = typography, content = content)
