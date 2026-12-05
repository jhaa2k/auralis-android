package com.vexo.studio

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import com.vexo.studio.model.AppSettings
import com.vexo.studio.model.GridGradientDirection
import com.vexo.studio.ui.theme.VexoPalette
import com.vexo.studio.ui.theme.contrastTint
import com.vexo.studio.ui.theme.gridTileBorder
import com.vexo.studio.ui.theme.gridTileBrush
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GridTileThemeTest {
    private val palette = VexoPalette(
        Color(0xFF111110), Color(0xFF1C1B19), Color(0xFF2B2926), Color(0xFF393632),
        Color(0xFFF9F6F2), Color(0xFFB6AFA7), Color(0xFFFF7900), Color.Black, Color.Red,
        glassEnabled = false
    )

    @Test fun gridStrengthRejectsNonFiniteAndClampsPersistedValues() {
        assertEquals(.18f, AppSettings.safeGridGradient(Float.NaN), 0f)
        assertEquals(.18f, AppSettings.safeGridGradient(null), 0f)
        assertEquals(0f, AppSettings.safeGridGradient(-.4f), 0f)
        assertEquals(.55f, AppSettings.safeGridGradient(.9f), 0f)
    }

    @Test fun disabledAndZeroGradientUseThemeSurfaces() {
        assertEquals(SolidColor(palette.panel), gridTileBrush(palette.copy(gridGradientEnabled = false)))
        assertEquals(SolidColor(palette.panelElevated), gridTileBrush(palette.copy(gridGradientStrength = 0f), featured = true))
    }

    @Test fun gradientsRespectDirectionAndThemeAccent() {
        val normal = gridTileBrush(palette)
        assertNotEquals(normal, gridTileBrush(palette.copy(gridGradientDirection = GridGradientDirection.VERTICAL)))
        assertNotEquals(normal, gridTileBrush(palette.copy(accent = Color(0xFFC5F84A))))
        assertNotEquals(gridTileBorder(palette), gridTileBorder(palette, selected = true))
    }

    @Test fun brightAccentsCannotWashOutMutedTextInDarkTheme() {
        val shaded = contrastTint(palette.panel, Color.White, palette.textSecondary, .55f, 4.5f)
        val contrast = (palette.textSecondary.luminance() + .05f) / (shaded.luminance() + .05f)
        assertTrue(contrast >= 4.5f)
        assertNotEquals(palette.panel, shaded)
    }
}
