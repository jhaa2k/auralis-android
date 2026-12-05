package com.vexo.studio.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp

/** Enter a new pane without holding the old pane or its renderer in composition. */
@Composable
internal fun Modifier.studioPaneEnter(destination: Any, enabled: Boolean = true): Modifier {
    if (!enabled) return this
    val progress = remember(destination) { Animatable(0f) }
    val distance = with(LocalDensity.current) { 8.dp.toPx() }
    LaunchedEffect(progress) {
        progress.animateTo(1f, tween(190, easing = FastOutSlowInEasing))
    }
    return graphicsLayer {
        alpha = .72f + .28f * progress.value
        translationY = distance * (1f - progress.value)
    }
}
