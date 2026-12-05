package com.vexo.studio.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.media3.common.util.UnstableApi
import com.vexo.studio.model.AppSettings
import com.vexo.studio.model.GridGradientDirection
import com.vexo.studio.model.ThemePreset
import com.vexo.studio.ui.StudioViewModel
import com.vexo.studio.ui.components.StudioChipSelector
import com.vexo.studio.ui.components.StudioColorPickerRow
import com.vexo.studio.ui.components.StudioSlider
import com.vexo.studio.ui.components.StudioToggleRow
import com.vexo.studio.ui.theme.LocalVexoPalette
import com.vexo.studio.ui.theme.gridTileBorder
import com.vexo.studio.ui.theme.gridTileBrush
import com.vexo.studio.ui.theme.StudioText as Text
import kotlin.math.roundToInt

private enum class AppearanceSection(val title: String, val summary: String) {
    THEME("Theme & accent", "Colors across the studio"),
    GRADIENT("Grid gradient", "Blend, strength and direction"),
    CORNERS("Corner shapes", "Global and individual radii"),
    INTERFACE("Text & controls", "Labels and touch controls")
}

@UnstableApi
@Composable
internal fun AppearanceSettings(vm: StudioViewModel, settings: AppSettings) {
    val palette = LocalVexoPalette.current
    var sectionName by rememberSaveable { mutableStateOf(AppearanceSection.THEME.name) }
    val section = AppearanceSection.entries.firstOrNull { it.name == sectionName } ?: AppearanceSection.THEME
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        InspectorTileGrid(AppearanceSection.entries, featured = { it == AppearanceSection.THEME }) { entry, modifier ->
            InspectorTile(
                title = entry.title,
                active = section == entry,
                onClick = { sectionName = entry.name },
                modifier = if (entry == AppearanceSection.GRADIENT) {
                    modifier.testTag("appearance_grid_gradient")
                } else modifier,
                subtitle = if (entry == AppearanceSection.GRADIENT) {
                    if (settings.gridGradientEnabled) {
                        "${settings.gridGradientDirection.label} · ${(AppSettings.safeGridGradient(settings.gridGradientStrength) * 100f).roundToInt()}%"
                    } else "Solid theme surfaces"
                } else entry.summary,
                featured = entry == AppearanceSection.THEME
            )
        }
        Column(
            Modifier.fillMaxWidth().clip(palette.shape).background(palette.panel)
                .border(1.dp, gridTileBorder(palette, selected = true), palette.shape).padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(section.title, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
            when (section) {
                AppearanceSection.THEME -> ThemeControls(vm, settings)
                AppearanceSection.GRADIENT -> GridGradientControls(vm, settings)
                AppearanceSection.CORNERS -> CornerControls(vm, settings)
                AppearanceSection.INTERFACE -> InterfaceControls(vm, settings)
            }
        }
    }
}

@UnstableApi
@Composable
private fun ThemeControls(vm: StudioViewModel, settings: AppSettings) {
    StudioChipSelector("Theme Preset", ThemePreset.entries, settings.themePreset, { it.label }) { theme ->
        vm.updateSettings { it.copy(themePreset = theme) }
    }
    StudioToggleRow("Apply accent to every theme", settings.customAccentAllThemes) { value ->
        vm.updateSettings { it.copy(customAccentAllThemes = value) }
    }
    StudioColorPickerRow("Custom Accent", settings.customAccentArgb) { value ->
        vm.updateSettings { it.copy(customAccentArgb = value) }
    }
}

@UnstableApi
@Composable
private fun GridGradientControls(vm: StudioViewModel, settings: AppSettings) {
    val palette = LocalVexoPalette.current
    Box(
        Modifier.fillMaxWidth().heightIn(min = 58.dp).clip(palette.shape)
            .background(gridTileBrush(palette, featured = true))
            .border(1.dp, gridTileBorder(palette, featured = true), palette.shape)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text("LIVE TILE PREVIEW", style = MaterialTheme.typography.labelMedium, color = palette.textPrimary)
    }
    Text(
        "The blend follows your active theme. It only changes the interface, not your exported designs.",
        style = MaterialTheme.typography.bodySmall,
        color = palette.textSecondary
    )
    StudioToggleRow("Tile gradient", settings.gridGradientEnabled) { enabled ->
        vm.updateSettings { it.copy(gridGradientEnabled = enabled) }
    }
    if (settings.gridGradientEnabled) {
        StudioSlider(
            label = "Gradient strength",
            value = (AppSettings.safeGridGradient(settings.gridGradientStrength) * 100f).roundToInt().toFloat(),
            min = 0f,
            max = AppSettings.MAX_GRID_GRADIENT * 100f,
            defaultValue = AppSettings.DEFAULT_GRID_GRADIENT * 100f,
            units = "%",
            step = 1f,
            onValueChange = { percent -> vm.updateSettings { it.copy(gridGradientStrength = percent / 100f) } }
        )
        StudioChipSelector(
            "Gradient direction",
            GridGradientDirection.entries,
            settings.gridGradientDirection,
            { it.label }
        ) { direction -> vm.updateSettings { it.copy(gridGradientDirection = direction) } }
    }
    TextButton(onClick = {
        vm.updateSettings {
            it.copy(
                gridGradientEnabled = true,
                gridGradientStrength = AppSettings.DEFAULT_GRID_GRADIENT,
                gridGradientDirection = GridGradientDirection.DIAGONAL
            )
        }
    }) { Text("RESET GRID GRADIENT") }
}

@UnstableApi
@Composable
private fun CornerControls(vm: StudioViewModel, settings: AppSettings) {
    StudioToggleRow("Separate corner controls", settings.separateCornerRadii) { value ->
        vm.updateSettings { it.copy(separateCornerRadii = value) }
    }
    if (!settings.separateCornerRadii) {
        StudioSlider("Global corner radius", settings.cornerRadiusDp, 0f, 28f, 12f, "dp", 1f,
            onValueChange = { v -> vm.updateSettings { it.copy(cornerRadiusDp = v) } })
    } else {
        StudioSlider("Cards & lists", settings.cardRadiusDp, 0f, 40f, 12f, "dp", 1f,
            onValueChange = { v -> vm.updateSettings { it.copy(cardRadiusDp = v) } })
        StudioSlider("Buttons & chips", settings.buttonRadiusDp, 0f, 40f, 12f, "dp", 1f,
            onValueChange = { v -> vm.updateSettings { it.copy(buttonRadiusDp = v) } })
        StudioSlider("Dialogs", settings.dialogRadiusDp, 0f, 40f, 20f, "dp", 1f,
            onValueChange = { v -> vm.updateSettings { it.copy(dialogRadiusDp = v) } })
        StudioSlider("Navigation", settings.navigationRadiusDp, 0f, 40f, 32f, "dp", 1f,
            onValueChange = { v -> vm.updateSettings { it.copy(navigationRadiusDp = v) } })
        StudioSlider("Music player", settings.playerRadiusDp, 0f, 40f, 16f, "dp", 1f,
            onValueChange = { v -> vm.updateSettings { it.copy(playerRadiusDp = v) } })
    }
}

@UnstableApi
@Composable
private fun InterfaceControls(vm: StudioViewModel, settings: AppSettings) {
    StudioSlider("Slider control size", settings.controlScale, 0.85f, 1.25f, 1f, "x", 0.05f,
        onValueChange = { v -> vm.updateSettings { it.copy(controlScale = v) } })
    StudioSlider("Interface text size", settings.uiTextScale, 0.9f, 1.25f, 1f, "x", 0.05f,
        onValueChange = { v -> vm.updateSettings { it.copy(uiTextScale = v) } })
    StudioToggleRow("Uppercase interface text", settings.uppercaseInterfaceText) { enabled ->
        vm.updateSettings { it.copy(uppercaseInterfaceText = enabled) }
    }
}
