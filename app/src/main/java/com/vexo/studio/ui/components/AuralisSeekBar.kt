package com.vexo.studio.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.vexo.studio.ui.theme.LocalVexoPalette
import kotlin.math.roundToLong

/** Keeps Material's drag, tap, keyboard and adjustable semantics, but draws only a thin track. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AuralisSeekBar(
    positionMs: Long,
    durationMs: Long,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier,
    mediaKey: Any? = null,
) {
    val palette = LocalVexoPalette.current
    val enabled = durationMs > 0L
    val position = if (enabled) {
        (positionMs.coerceIn(0L, durationMs).toDouble() / durationMs).toFloat()
    } else {
        0f
    }
    var scrubbing by remember(mediaKey, enabled) { mutableStateOf<Float?>(null) }
    val interactions = remember(mediaKey) { MutableInteractionSource() }
    val dragged by interactions.collectIsDraggedAsState()
    val pressed by interactions.collectIsPressedAsState()
    val focused by interactions.collectIsFocusedAsState()

    Slider(
        value = scrubbing ?: position,
        enabled = enabled,
        modifier = modifier.height(48.dp).semantics { contentDescription = "Seek position" },
        interactionSource = interactions,
        onValueChange = { scrubbing = it },
        onValueChangeFinished = {
            val target = scrubbing
            scrubbing = null
            if (enabled && target != null) {
                onSeek((durationMs.toDouble() * target).roundToLong().coerceIn(0L, durationMs))
            }
        },
        thumb = {
            // Material lays out the input and accessibility bounds from its tallest slot.
            // Keep the measured thumb 48dp high, but draw only its compact center.
            Box(Modifier.width(14.dp).height(48.dp), contentAlignment = Alignment.Center) {
                if (enabled && (dragged || focused || pressed)) {
                    Box(Modifier.size(14.dp).background(palette.accent.copy(alpha = .25f), CircleShape))
                }
                Box(Modifier.size(if (enabled) 9.dp else 6.dp)
                    .background(if (enabled) palette.accent else palette.textSecondary, CircleShape))
            }
        },
        track = { slider ->
            Canvas(Modifier.fillMaxWidth().height(2.5.dp)) {
                val rtl = layoutDirection == LayoutDirection.Rtl
                val start = if (rtl) size.width else 0f
                val end = if (rtl) 0f else size.width
                val thumb = start + (end - start) * slider.value.coerceIn(0f, 1f)
                val y = center.y
                val stroke = 2.5.dp.toPx()
                drawLine(palette.textSecondary.copy(alpha = .34f),
                    Offset(start, y), Offset(end, y), stroke, StrokeCap.Round)
                if (enabled && slider.value > 0f) {
                    drawLine(palette.accent, Offset(start, y), Offset(thumb, y), stroke, StrokeCap.Round)
                }
            }
        },
    )
}
