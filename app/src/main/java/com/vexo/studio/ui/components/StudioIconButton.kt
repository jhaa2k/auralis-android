package com.vexo.studio.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.PlainTooltip
import com.vexo.studio.ui.theme.StudioText as Text
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp
import com.vexo.studio.ui.theme.LocalVexoPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudioIconTooltip(label: String, content: @Composable () -> Unit) {
    val palette = LocalVexoPalette.current
    TooltipBox(
        positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
        tooltip = { PlainTooltip(containerColor = palette.panelElevated, contentColor = palette.textPrimary) { Text(label) } },
        state = rememberTooltipState(),
        content = content
    )
}

@Composable
fun StudioIconButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    tint: Color = LocalVexoPalette.current.textSecondary
) {
    StudioIconTooltip(label) {
        IconButton(onClick = onClick, enabled = enabled, modifier = Modifier.size(48.dp)) {
            Icon(icon, contentDescription = label, modifier = Modifier.size(21.dp),
                tint = if (enabled) tint else tint.copy(alpha = 0.38f))
        }
    }
}

object StudioIcons {
    val Close = line("Close", "M6 6L18 18 M18 6L6 18")
    val Search = line("Search", "M16.5 10A6.5 6.5 0 1 1 3.5 10A6.5 6.5 0 1 1 16.5 10Z M15 15L21 21")
    val Layers = line("Layers", "M12 3L22 8L12 13L2 8Z M2 12L12 17L22 12 M2 16L12 21L22 16")
    val Sliders = line("Sliders", "M5 3V9 M5 13V21 M2 9H8V13H2Z M12 3V14 M12 18V21 M9 14H15V18H9Z M19 3V6 M19 10V21 M16 6H22V10H16Z")
    val Image = line("Image", "M5 3H19Q21 3 21 5V19Q21 21 19 21H5Q3 21 3 19V5Q3 3 5 3Z M3 16L8 11L12 15L16 11L21 16 M16 7H16.1")
    val Grid = line("Grid", "M3 3H10V10H3Z M14 3H21V10H14Z M3 14H10V21H3Z M14 14H21V21H14Z")
    val Folder = line("Folder", "M3 19V6Q3 4 5 4H9L12 7H19Q21 7 21 9V18Q21 20 19 20H5Q3 20 3 19Z")
    val Music = line("Music", "M9 18V5L20 3V16 M9 9L20 7 M9 18C9 21 3 22 3 19C3 16 9 15 9 18Z M20 16C20 19 14 20 14 17C14 14 20 13 20 16Z")
    val Export = line("Export", "M12 16V3 M7 8L12 3L17 8 M4 14V19Q4 21 6 21H18Q20 21 20 19V14")
    val Settings = line("Settings", "M12 3H14L15 6L17 7L20 6L22 9L20 11V13L22 15L20 18L17 17L15 18L14 21H10L9 18L7 17L4 18L2 15L4 13V11L2 9L4 6L7 7L9 6L10 3Z M15 12A3 3 0 1 1 9 12A3 3 0 1 1 15 12Z")
    val Save = line("Save", "M4 3H17L21 7V19Q21 21 19 21H5Q3 21 3 19V5Q3 3 4 3Z M7 3V9H16V3 M7 21V14H17V21")
    val Import = line("Import", "M12 3V16 M7 11L12 16L17 11 M4 16V19Q4 21 6 21H18Q20 21 20 19V16")
    val More = line("More", "M5 12H5.1 M12 12H12.1 M19 12H19.1")
    val Play = line("Play", "M7 4L20 12L7 20Z")
    val Pause = line("Pause", "M8 5V19 M16 5V19")
    val Previous = line("Previous", "M5 5V19 M19 5L8 12L19 19Z", autoMirror = true)
    val Next = line("Next", "M19 5V19 M5 5L16 12L5 19Z", autoMirror = true)
    val Center = line("Center", "M9 4H4V9 M15 4H20V9 M20 15V20H15 M9 20H4V15 M12 9V15 M9 12H15")
    val ChevronDown = line("Chevron down", "M6 9L12 15L18 9")

    private fun line(name: String, data: String, autoMirror: Boolean = false): ImageVector =
        ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f, autoMirror = autoMirror)
            .addPath(
                pathData = PathParser().parsePathString(data).toNodes(),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            )
            .build()
}
