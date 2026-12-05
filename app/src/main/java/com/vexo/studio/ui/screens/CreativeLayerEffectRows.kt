package com.vexo.studio.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vexo.studio.model.CreativeLayerEffect
import com.vexo.studio.ui.theme.LocalVexoPalette
import com.vexo.studio.ui.theme.StudioText as Text

@Composable
internal fun CreativeLayerEffectRows(onApply: (CreativeLayerEffect) -> Unit) {
    val palette = LocalVexoPalette.current
    CreativeLayerEffect.entries.chunked(2).forEach { effects ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            effects.forEach { effect ->
                Surface(
                    onClick = { onApply(effect) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    shape = palette.shape,
                    color = palette.panelElevated,
                    border = BorderStroke(1.dp, palette.border),
                ) {
                    Column(Modifier.padding(horizontal = 9.dp, vertical = 6.dp)) {
                        Text(
                            effect.label, style = MaterialTheme.typography.labelMedium,
                            color = palette.accent, maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                        Text(effect.hint, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                    }
                }
            }
        }
    }
}
