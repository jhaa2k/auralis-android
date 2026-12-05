package com.vexo.studio.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.staticCompositionLocalOf

/** Explicitly tracks dialogs owned by the fullscreen inspector, not OS window focus. */
internal class FullscreenOverlayHolds {
    private val count = mutableIntStateOf(0)
    val active: Boolean get() = count.intValue > 0
    fun acquire() { count.intValue++ }
    fun release() { if (count.intValue > 0) count.intValue-- }
}

internal val LocalFullscreenOverlayHolds = staticCompositionLocalOf<FullscreenOverlayHolds?> { null }

@Composable
internal fun HoldFullscreenOverlay(active: Boolean) {
    val holds = LocalFullscreenOverlayHolds.current
    if (active && holds != null) {
        DisposableEffect(holds) {
            holds.acquire()
            onDispose { holds.release() }
        }
    }
}
