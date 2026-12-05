package com.vexo.studio.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CropFree
import androidx.compose.material.icons.outlined.FullscreenExit
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.media3.common.util.UnstableApi
import com.vexo.studio.engine.gl.RenderSceneSnapshot
import com.vexo.studio.engine.gl.VexoPreviewSurface
import com.vexo.studio.model.AppSettings
import com.vexo.studio.model.AspectRatioPreset
import com.vexo.studio.model.PauseBehavior
import com.vexo.studio.playback.PlaybackUiState
import com.vexo.studio.ui.StudioUiState
import com.vexo.studio.ui.StudioViewModel
import com.vexo.studio.ui.components.FullscreenOverlayHolds
import com.vexo.studio.ui.components.LocalFullscreenOverlayHolds
import com.vexo.studio.ui.components.StudioIcons
import com.vexo.studio.ui.theme.LocalVexoPalette
import com.vexo.studio.ui.theme.StudioText as Text
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow

internal const val FULLSCREEN_OVERLAY_TIMEOUT_MS = 2_000L

@UnstableApi
@Composable
internal fun FullscreenPlayback(
    vm: StudioViewModel,
    uiState: StudioUiState,
    playback: PlaybackUiState,
    sceneSnapshot: StateFlow<RenderSceneSnapshot?>,
    settings: AppSettings,
    onPickAudio: () -> Unit,
    properties: @Composable () -> Unit
) {
    val palette = LocalVexoPalette.current
    val ratio = uiState.project.canvas.aspectRatio
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    var landscapeRequested by rememberSaveable {
        mutableStateOf(isLandscape || ratio.widthRatio > ratio.heightRatio)
    }
    var propertiesEnabled by rememberSaveable { mutableStateOf(true) }
    var overlaysShown by remember { mutableStateOf(true) }
    var touchInProgress by remember { mutableStateOf(false) }
    var interactionRevision by remember { mutableIntStateOf(0) }
    // Android/vendor system hints and transient navigation windows may report no
    // focus throughout playback. Hold the timer only for interaction we own.
    val overlayHolds = remember { FullscreenOverlayHolds() }
    val editorOpen = overlayHolds.active || WindowInsets.ime.getBottom(LocalDensity.current) > 0
    val view = LocalView.current
    if (playback.isPlaying) {
        DisposableEffect(view) {
            val previous = view.keepScreenOn
            view.keepScreenOn = true
            onDispose { view.keepScreenOn = previous }
        }
    }
    val autoHide = isLandscape && playback.isPlaying
    fun reveal() {
        overlaysShown = true
        interactionRevision++
    }

    FullscreenPreviewOrientation(landscapeRequested, vm::toggleFullscreenPreview)
    LaunchedEffect(autoHide, interactionRevision, touchInProgress, editorOpen) {
        if (!autoHide) {
            overlaysShown = true
        } else if (overlaysShown && !touchInProgress && !editorOpen) {
            delay(FULLSCREEN_OVERLAY_TIMEOUT_MS)
            overlaysShown = false
        }
    }

    Box(
        Modifier.fillMaxSize().background(Color.Black)
            .pointerInput(Unit) {
                // Observe but never consume touches; sliders, text and the preview keep their gestures.
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    touchInProgress = true
                    try {
                        do {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                        } while (event.changes.any { it.pressed })
                    } finally {
                        // Also reset after ACTION_CANCEL, e.g. when an inspector opens a dialog.
                        touchInProgress = false
                        interactionRevision++
                    }
                }
            }
    ) {
        FullscreenCanvas(
            ratio = ratio,
            sceneSnapshot = sceneSnapshot,
            onTransform = vm::updatePreviewTransform,
            settings = settings,
            playing = playback.isPlaying,
            modifier = Modifier.matchParentSize().testTag("fullscreen_playback_canvas")
        )

        if (!overlaysShown) {
            val transform by rememberUpdatedState(vm::updatePreviewTransform)
            // Take the tap above the native GLSurfaceView, instead of relying on
            // the video view to pass a click back to its Compose wrapper.
            Box(
                Modifier.matchParentSize()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ -> transform(zoom, pan.x, pan.y) }
                    }
                    .testTag("fullscreen_playback_reveal")
                    .semantics { contentDescription = "Show fullscreen controls" }
                    .clickable(
                        interactionSource = null,
                        indication = null,
                        onClickLabel = "Show fullscreen controls",
                        onClick = ::reveal
                    )
            )
        }

        if (overlaysShown) {
            Column(
                Modifier.matchParentSize().windowInsetsPadding(WindowInsets.displayCutout).padding(6.dp)
                    .testTag("fullscreen_playback_overlays")
            ) {
                Row(
                    Modifier.fillMaxWidth().clip(palette.playerShape)
                        .background(palette.panel.copy(alpha = .93f))
                        .border(1.dp, palette.border, palette.playerShape)
                        .testTag("fullscreen_playback_top_bar"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        ratio.label,
                        modifier = Modifier.weight(1f).padding(start = 12.dp),
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        color = palette.textPrimary
                    )
                    if (isLandscape) {
                        IconButton(
                            onClick = { propertiesEnabled = !propertiesEnabled; reveal() },
                            modifier = Modifier.semantics { selected = propertiesEnabled }
                        ) {
                            Icon(StudioIcons.Sliders, if (propertiesEnabled) "Hide properties" else "Show properties",
                                tint = if (propertiesEnabled) palette.accent else palette.textSecondary)
                        }
                    }
                    IconButton(onClick = { vm.resetPreviewCamera(); reveal() }) {
                        Icon(Icons.Outlined.CropFree, "Reset camera", tint = palette.textPrimary)
                    }
                    IconButton(onClick = { vm.toggleSafeAreaGuides(); reveal() }) {
                        Icon(Icons.Outlined.GridOn, "Safe area",
                            tint = if (uiState.project.canvas.showSafeAreaGuides) palette.accent else palette.textSecondary)
                    }
                    IconButton(onClick = { landscapeRequested = !landscapeRequested; reveal() }) {
                        Icon(Icons.Outlined.Refresh, "Rotate fullscreen manually", tint = palette.textPrimary)
                    }
                    IconButton(onClick = vm::toggleFullscreenPreview) {
                        Icon(Icons.Outlined.FullscreenExit, "Exit fullscreen", tint = palette.accent)
                    }
                }

                Box(Modifier.weight(1f).fillMaxWidth()) {
                    if (isLandscape && propertiesEnabled) {
                        Box(
                            Modifier.align(Alignment.CenterEnd).fillMaxHeight().fillMaxWidth(.42f)
                                .padding(vertical = 5.dp).clip(palette.shape)
                                .background(palette.panel.copy(alpha = .94f))
                                .border(1.dp, palette.border, palette.shape)
                                .testTag("fullscreen_playback_properties")
                        ) {
                            CompositionLocalProvider(LocalFullscreenOverlayHolds provides overlayHolds) {
                                properties()
                            }
                        }
                    }
                }

                Box(
                    Modifier.fillMaxWidth().clip(palette.playerShape)
                        .background(palette.panel.copy(alpha = .93f))
                        .border(1.dp, palette.border, palette.playerShape)
                        .testTag("fullscreen_playback_transport")
                ) {
                    CompactTransportBar(
                        playback = playback,
                        onTogglePlay = { vm.playbackController.togglePlayPause(); reveal() },
                        onPrev = { vm.playbackController.previous(); reveal() },
                        onNext = { vm.playbackController.next(); reveal() },
                        onSeek = { vm.playbackController.seekTo(it); reveal() },
                        onPickAudio = { reveal(); onPickAudio() },
                        modifier = Modifier.fillMaxWidth(),
                        glassBacked = true,
                        landscapeSingleRow = isLandscape
                    )
                }
            }
        }
    }
}


@Composable
private fun FullscreenCanvas(
    ratio: AspectRatioPreset,
    sceneSnapshot: StateFlow<RenderSceneSnapshot?>,
    onTransform: (Float, Float, Float) -> Unit,
    settings: AppSettings,
    playing: Boolean,
    modifier: Modifier
) {
    // Scene frames should invalidate the native preview, not the Properties/transport overlays.
    val snapshot by sceneSnapshot.collectAsState()
    VexoPreviewSurface(
        aspectRatio = ratio,
        sceneSnapshot = snapshot,
        onTransformGesture = onTransform,
        modifier = modifier,
        fillBounds = false,
        targetFps = settings.previewFps,
        renderScale = settings.previewScale,
        showDiagnostics = settings.showPreviewDiagnostics,
        adaptiveQuality = settings.adaptivePreview,
        continuousRendering = playing || settings.pauseBehavior != PauseBehavior.FREEZE
    )
}
