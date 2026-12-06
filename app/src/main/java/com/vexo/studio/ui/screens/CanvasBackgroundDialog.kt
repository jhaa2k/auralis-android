package com.vexo.studio.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.vexo.studio.ui.components.AuralisAlertDialog as AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vexo.studio.model.CanvasConfig
import com.vexo.studio.ui.components.StudioChipSelector
import com.vexo.studio.ui.components.StudioColorPickerRow
import com.vexo.studio.ui.components.StudioSlider
import com.vexo.studio.ui.theme.StudioText as Text

@Composable
internal fun CanvasBackgroundDialog(
    projectId: String,
    canvas: CanvasConfig,
    onDismiss: () -> Unit,
    onApply: (CanvasConfig) -> Unit
) {
    var gradient by rememberSaveable(projectId) { mutableStateOf(canvas.backgroundGradientEnabled) }
    var startColor by rememberSaveable(projectId) { mutableStateOf(canvas.backgroundColorArgb) }
    var endColor by rememberSaveable(projectId) { mutableStateOf(canvas.backgroundEndColorArgb) }
    var angle by rememberSaveable(projectId) { mutableStateOf(canvas.backgroundAngleDeg) }
    var opacity by rememberSaveable(projectId) { mutableStateOf(canvas.backgroundOpacity * 100f) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Canvas background") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                StudioChipSelector("Fill", listOf(false, true), gradient, { if (it) "Gradient" else "Solid" }) {
                    gradient = it
                }
                StudioColorPickerRow(if (gradient) "Start color" else "Color", startColor, { startColor = it })
                if (gradient) {
                    StudioColorPickerRow("End color", endColor, { endColor = it })
                    StudioSlider("Angle", angle, 0f, 360f, 90f, "°", .1f, onValueChange = { angle = it })
                    TextButton(onClick = {
                        val originalStart = startColor
                        startColor = endColor
                        endColor = originalStart
                    }) { Text("Swap colors") }
                }
                StudioSlider("Opacity", opacity, 0f, 100f, 100f, "%", .1f, onValueChange = { opacity = it })
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onApply(canvas.copy(
                    backgroundColorArgb = startColor,
                    backgroundGradientEnabled = gradient,
                    backgroundEndColorArgb = endColor,
                    backgroundAngleDeg = angle,
                    backgroundOpacity = opacity / 100f
                ))
            }) { Text("Apply") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
