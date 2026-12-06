package com.vexo.studio.ui.screens

import com.vexo.studio.ui.components.AuralisAlertDialog as AlertDialog
import com.vexo.studio.ui.components.AuralisFloatingOverlay
import com.vexo.studio.ui.components.AuralisSeekBar
import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.util.UnstableApi
import com.vexo.studio.data.AveeJsonCodec
import com.vexo.studio.engine.gl.RenderSceneSnapshot
import com.vexo.studio.engine.gl.VexoPreviewSurface
import com.vexo.studio.export.ExportProgress
import com.vexo.studio.model.*
import com.vexo.studio.playback.PlaybackUiState
import com.vexo.studio.ui.StudioUiState
import com.vexo.studio.ui.StudioViewModel
import com.vexo.studio.ui.components.StudioColorPickerRow
import com.vexo.studio.ui.components.StudioSlider
import com.vexo.studio.ui.theme.LocalVexoPalette
import kotlinx.coroutines.flow.StateFlow

private enum class DeskTool(val title: String, val icon: ImageVector) {
    LAYERS("Layers", Icons.Outlined.Layers),
    ADJUST("Controls", Icons.Outlined.Tune),
    LOOKS("Presets", Icons.Outlined.Dashboard),
    SOUND("Audio", Icons.Outlined.GraphicEq),
}

@OptIn(ExperimentalMaterial3Api::class)
@UnstableApi
@Composable
internal fun AuralisCanvasDesk(
    vm: StudioViewModel, state: StudioUiState, playback: PlaybackUiState,
    scene: StateFlow<RenderSceneSnapshot?>, settings: AppSettings, export: ExportProgress,
    pickAudio: () -> Unit, pickImage: () -> Unit, importLook: () -> Unit, exportLook: () -> Unit,
    pickProject: () -> Unit, exportProject: (String, String) -> Unit,
    pickOutput: () -> Unit, rename: () -> Unit,
) {
    val colors = LocalVexoPalette.current
    var toolName by rememberSaveable { mutableStateOf(DeskTool.LAYERS.name) }
    var sheet by rememberSaveable { mutableStateOf("") }
    val chooseTool: (DeskTool) -> Unit = { toolName = it.name }
    val active = DeskTool.valueOf(toolName)
    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val comp = state.project.compositions.firstOrNull { it.index == state.selectedCompositionIndex }
    val layer = comp?.layers?.firstOrNull { it.common.id == state.selectedLayerId }
    if (state.isFullscreenPreview) {
        FullscreenPlayback(vm, state, playback, scene, settings, pickAudio) {
            DeskInspector(vm, state, layer, pickImage, null, Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(10.dp))
        }
        return
    }
    Box {
        BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding().testTag("auralis_canvas_desk")) {
            val layered = landscape && maxWidth >= 600.dp
            Column(Modifier.fillMaxSize().padding(horizontal = if (layered) 12.dp else 14.dp)
                .then(if (sheet.isNotEmpty()) Modifier.clearAndSetSemantics {} else Modifier)) {
                DeskMasthead(state.project.name, state.unsaved, export.isRunning, rename,
                    openMenu = { sheet = "Studio menu" }, openExport = { sheet = "Output" })
                val stage: @Composable (Modifier) -> Unit = { m -> DeskStage(vm, state, playback, scene, settings, landscape, pickAudio, { sheet = "Canvas" }, m) }
                val workbench: @Composable (Modifier) -> Unit = { m ->
                    Column(m) {
                        // Feedback can reduce tool space, never the canvas size.
                        (playback.errorMessage ?: state.statusBanner)?.let { message ->
                            val error = playback.errorMessage != null ||
                                message.contains("failed", ignoreCase = true) || message.contains("error", ignoreCase = true)
                            val tint = if (error) colors.danger else colors.accent
                            Surface(Modifier.fillMaxWidth().padding(bottom = 5.dp).testTag("auralis_status"),
                                color = colors.panel, shape = RoundedCornerShape(9.dp),
                                border = BorderStroke(1.dp, tint.copy(alpha = .38f))) {
                                Row(Modifier.fillMaxWidth().padding(start = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Outlined.Info, null, tint = tint, modifier = Modifier.size(16.dp))
                                    Text(message, color = colors.textPrimary, style = MaterialTheme.typography.labelMedium,
                                        maxLines = 2, overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f).padding(start = 7.dp))
                                    DeskIcon(Icons.Default.Close, "Dismiss message") {
                                        vm.clearBanner(); vm.playbackController.clearError()
                                    }
                                }
                            }
                        }
                        Box(Modifier.weight(1f).fillMaxWidth()) {
                            AnimatedContent(
                                targetState = active,
                                modifier = Modifier.fillMaxSize(),
                                transitionSpec = { (fadeIn(tween(160)) togetherWith fadeOut(tween(110))).using(null) },
                                label = "workspace",
                            ) { current ->
                                when (current) {
                                    DeskTool.LAYERS -> DeskLayers(vm, state, comp, layer, onAdjust = { chooseTool(DeskTool.ADJUST) }, onAdd = { sheet = "Add layer" })
                                    DeskTool.ADJUST -> DeskInspector(vm, state, layer, pickImage, { sheet = "All controls" },
                                        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 10.dp))
                                    DeskTool.LOOKS -> DeskLooks(vm, importLook, exportLook)
                                    DeskTool.SOUND -> DeskSound(vm, playback, pickAudio, { sheet = "Audio FX" }, { sheet = "Audio routing" })
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        DeskDock(active, chooseTool)
                    }
                }
                // Both slots fill an exact weighted allocation; active tool content cannot
                // remeasure the stage or change the live surface's project aspect ratio.
                if (layered) {
                    Row(Modifier.weight(1f).fillMaxWidth().padding(bottom = 6.dp).testTag("auralis_split"),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(Modifier.weight(1.27f).fillMaxHeight()) { stage(Modifier.fillMaxSize()) }
                        Box(Modifier.weight(1f).fillMaxHeight()) { workbench(Modifier.fillMaxSize()) }
                    }
                } else {
                    Box(Modifier.weight(1.03f).fillMaxWidth()) { stage(Modifier.fillMaxSize()) }
                    Spacer(Modifier.height(10.dp))
                    Box(Modifier.weight(1f).fillMaxWidth().padding(bottom = 6.dp)) { workbench(Modifier.fillMaxSize()) }
                }
            }
            if (sheet.isNotEmpty()) {
                DeskSheet(sheet, onDismiss = { sheet = "" }) {
                    val close: () -> Unit = { sheet = "" }
                    Column(Modifier.fillMaxWidth().heightIn(max = 520.dp).padding(start = 18.dp, end = 18.dp, bottom = 18.dp)) {
                        Row(Modifier.fillMaxWidth().padding(bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f).padding(top = 8.dp)) {
                                DeskKicker("WORKSPACE / AURALIS")
                                Text(sheet, style = MaterialTheme.typography.headlineSmall, maxLines = 1)
                            }
                            DeskIcon(Icons.Default.Close, "Close panel", onClick = close)
                        }
                        when (sheet) {
                            "Studio menu" -> Column(Modifier.verticalScroll(rememberScrollState())) {
                                DeskLine("Save project", null, Icons.Outlined.Save) { vm.saveCurrentProject(); close() }
                                DeskLine("Project library", null, Icons.Outlined.FolderOpen) { sheet = "Projects" }
                                DeskLine("Session settings", null, Icons.Outlined.Settings) { sheet = "Session" }
                            }
                            "Canvas" -> Column(Modifier.verticalScroll(rememberScrollState())) {
                                AspectRatioPreset.entries.forEach { ratio ->
                                    DeskLine(ratio.label, if (ratio == state.project.canvas.aspectRatio) "Selected" else null, Icons.Outlined.AspectRatio) {
                                        vm.setAspectRatio(ratio); close()
                                    }
                                }
                                DeskLine("Reset view", null, Icons.Outlined.CenterFocusStrong) { vm.resetPreviewCamera(); close() }
                                DeskLine("Safe area", if (state.project.canvas.showSafeAreaGuides) "On" else "Off", Icons.Outlined.GridOn) { vm.toggleSafeAreaGuides() }
                            }
                            "Add layer" -> SignalLayerPicker(
                                canDecorate = layer?.let { !it.common.locked && it.common.visible } == true,
                                add = { type -> if (vm.addCatalogLayer(type)) chooseTool(DeskTool.ADJUST); close() },
                                applyEffect = { effect ->
                                    if (vm.addCreativeLayerEffect(effect)) { chooseTool(DeskTool.ADJUST); close() }
                                },
                                addGlow = { vm.addGlowLayer(); chooseTool(DeskTool.ADJUST); close() },
                            )
                            "All controls" -> AuralisAdvancedInspector(vm, state, settings, Modifier.height(390.dp))
                            "Audio routing" -> AuralisAdvancedInspector(vm, state, settings, Modifier.height(390.dp), true)
                            "Audio FX" -> DeskSoundRoom(vm)
                            "Projects" -> Column(Modifier.verticalScroll(rememberScrollState())) {
                                DeskLine("Save current project", if (state.unsaved) "Unsaved changes" else "Saved", Icons.Outlined.Save) { vm.saveCurrentProject() }
                                DeskLine("New project", null, Icons.Outlined.Add) { vm.createNewProject("Untitled"); close() }
                                DeskLine("Import project", ".vexo", Icons.Outlined.FolderOpen) { close(); pickProject() }
                                state.projects.forEach { p ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(Modifier.weight(1f)) { DeskLine(p.name, null, Icons.Outlined.Folder) { vm.openProject(p.id); close() } }
                                        DeskIcon(Icons.Outlined.Share, "Back up ${p.name}") { close(); exportProject(p.id, p.name) }
                                    }
                                }
                            }
                            "Session" -> DeskPreferences(vm, state, settings)
                            "Output" -> DeskOutput(vm, state, playback, export, pickOutput)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DeskSheet(title: String, onDismiss: () -> Unit, content: @Composable () -> Unit) {
    val p = LocalVexoPalette.current
    val dismiss by rememberUpdatedState(onDismiss)
    BackHandler(onBack = onDismiss)
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val compactInspector = (title == "All controls" || title == "Audio routing") && maxHeight > maxWidth
        val panelHeight = maxHeight * if (compactInspector) .58f else .94f
        // Empty space intercepts taps without painting over the GL surface.
        Box(Modifier.matchParentSize().pointerInput(Unit) { detectTapGestures { dismiss() } })
        Surface(Modifier.align(Alignment.BottomCenter).widthIn(max = 620.dp).fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 8.dp).heightIn(max = panelHeight)
            .testTag("auralis_floating_panel").semantics { paneTitle = title }
            .pointerInput(Unit) { awaitPointerEventScope { while (true) awaitPointerEvent() } },
            shape = RoundedCornerShape(20.dp), color = p.panel,
            shadowElevation = 6.dp, border = BorderStroke(1.dp, p.border), content = content)
    }
}

@Composable
private fun DeskMasthead(name: String, dirty: Boolean, rendering: Boolean,
                         rename: () -> Unit, openMenu: () -> Unit, openExport: () -> Unit) {
    val p = LocalVexoPalette.current
    Row(Modifier.fillMaxWidth().heightIn(min = 60.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(38.dp).background(p.panelElevated, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center) {
            Icon(Icons.Outlined.GraphicEq, null, tint = p.accent, modifier = Modifier.size(23.dp))
        }
        Column(Modifier.weight(1f).padding(start = 9.dp, end = 2.dp)) {
            Text(name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.clickable(onClickLabel = "Rename project", onClick = rename))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(Modifier.size(5.dp).background(if (dirty) p.accent else p.border, CircleShape))
                Text(if (dirty) "Unsaved draft" else "Auralis Studio",
                    style = MaterialTheme.typography.labelSmall, color = p.textSecondary, maxLines = 1)
            }
        }
        DeskIcon(Icons.Default.MoreHoriz, "Studio menu", onClick = openMenu)
        Button(onClick = openExport, modifier = Modifier.testTag("auralis_output"),
            shape = RoundedCornerShape(13.dp), contentPadding = PaddingValues(horizontal = 11.dp)) {
            Icon(Icons.Outlined.FileUpload, null, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(4.dp))
            Text(if (rendering) "Rendering" else "Export", maxLines = 1)
        }
    }
}

@Composable
internal fun DeskKicker(label: String, modifier: Modifier = Modifier) {
    Text(label, modifier, color = LocalVexoPalette.current.textSecondary,
        style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
}

@UnstableApi
@Composable
private fun DeskStage(
    vm: StudioViewModel, state: StudioUiState, playback: PlaybackUiState,
    scene: StateFlow<RenderSceneSnapshot?>, settings: AppSettings, landscape: Boolean,
    pickAudio: () -> Unit, canvasOptions: () -> Unit, modifier: Modifier,
) {
    val p = LocalVexoPalette.current
    val frame = RoundedCornerShape(17.dp)
    Column(modifier.clip(frame).background(p.panel).border(1.dp, p.border, frame).padding(horizontal = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(Modifier.fillMaxWidth().height(42.dp), verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f).padding(start = 4.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Outlined.Adjust, null, tint = p.accent, modifier = Modifier.size(17.dp))
                Text("Canvas", style = MaterialTheme.typography.titleSmall, maxLines = 1)
            }
            TextButton(onClick = canvasOptions, contentPadding = PaddingValues(horizontal = 8.dp)) {
                Text(state.project.canvas.aspectRatio.label, style = MaterialTheme.typography.labelSmall)
            }
            DeskIcon(Icons.Outlined.Fullscreen, "Fullscreen", onClick = vm::toggleFullscreenPreview)
        }
        Box(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF111916)).testTag("auralis_stage")) {
            DeskRender(vm, state.project.canvas.aspectRatio, scene, settings, playback.isPlaying)
        }
        Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
            FilledIconButton(onClick = { if (playback.queue.isEmpty()) pickAudio() else vm.toggleStudioPlayback(landscape) },
                modifier = Modifier.size(42.dp), shape = RoundedCornerShape(13.dp),
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = p.accent, contentColor = p.accentOn)) {
                Icon(if (playback.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    if (playback.queue.isEmpty()) "Add audio to play" else if (playback.isPlaying) "Pause" else "Play")
            }
            Column(Modifier.weight(1f).padding(horizontal = 9.dp)) {
                Text(if (playback.queue.isEmpty()) "Add a track to begin" else playback.trackMeta.title, style = MaterialTheme.typography.titleSmall,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                AuralisSeekBar(positionMs = playback.positionMs, durationMs = playback.durationMs,
                    onSeek = vm.playbackController::seekTo, modifier = Modifier.fillMaxWidth(),
                    mediaKey = playback.currentIndex)
            }
            Text(deskTime(playback.positionMs), color = p.textSecondary, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@UnstableApi
@Composable
private fun DeskRender(vm: StudioViewModel, ratio: AspectRatioPreset, scene: StateFlow<RenderSceneSnapshot?>,
                       settings: AppSettings, playing: Boolean) {
    VexoPreviewSurface(ratio, null, vm::updatePreviewTransform, Modifier.fillMaxSize(),
        targetFps = settings.previewFps, renderScale = settings.previewScale, showDiagnostics = settings.showPreviewDiagnostics,
        adaptiveQuality = settings.adaptivePreview, continuousRendering = playing || settings.pauseBehavior != PauseBehavior.FREEZE,
        sceneFrames = scene)
}

@Composable
private fun DeskDock(active: DeskTool, select: (DeskTool) -> Unit) {
    val p = LocalVexoPalette.current
    val frame = RoundedCornerShape(18.dp)
    Row(Modifier.fillMaxWidth().background(p.panel, frame).border(1.dp, p.border, frame)
        .padding(4.dp).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        DeskTool.entries.forEach { tab ->
            val selected = tab == active
            Column(Modifier.weight(1f).clip(RoundedCornerShape(14.dp))
                .background(if (selected) p.panelElevated else Color.Transparent)
                .selectable(selected, role = Role.Tab) { select(tab) }
                .testTag("auralis_tool_${tab.name.lowercase()}").heightIn(min = 48.dp).padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Icon(tab.icon, null, tint = if (selected) p.accent else p.textSecondary, modifier = Modifier.size(19.dp))
                Text(tab.title, color = if (selected) p.accent else p.textPrimary,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

private fun LayerType.signalIcon(): ImageVector = when (this) {
    LayerType.BARS -> Icons.Outlined.GraphicEq
    LayerType.IMAGE -> Icons.Outlined.Image
    LayerType.TEXT -> Icons.Outlined.Title
    LayerType.PARTICLES -> Icons.Outlined.BubbleChart
    LayerType.SHAPE -> Icons.Outlined.Category
    LayerType.BLUR_EFFECT -> Icons.Outlined.BlurOn
    LayerType.RGB_SPLIT_EFFECT -> Icons.Outlined.ColorLens
    LayerType.MOTION_BLUR_EFFECT -> Icons.Outlined.Speed
    LayerType.MIRROR_EFFECT -> Icons.Outlined.Flip
}

@Composable
private fun SignalLayerPicker(
    canDecorate: Boolean, add: (LayerType) -> Unit,
    applyEffect: (CreativeLayerEffect) -> Unit, addGlow: () -> Unit,
) {
    val p = LocalVexoPalette.current
    val source = listOf(LayerType.BARS, LayerType.IMAGE, LayerType.TEXT, LayerType.PARTICLES, LayerType.SHAPE)
    val fx = listOf(LayerType.BLUR_EFFECT, LayerType.RGB_SPLIT_EFFECT, LayerType.MOTION_BLUR_EFFECT, LayerType.MIRROR_EFFECT)
    LazyVerticalGrid(columns = GridCells.Adaptive(126.dp), modifier = Modifier.heightIn(max = 374.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf("Sources and objects" to source, "Composition effects" to fx).forEach { (section, types) ->
            item(span = { GridItemSpan(maxLineSpan) }) { DeskKicker(section, Modifier.padding(top = 3.dp)) }
            gridItems(types, key = { it.name }) { type ->
                Surface(onClick = { add(type) }, color = p.bg, shape = RoundedCornerShape(11.dp),
                    border = BorderStroke(1.dp, p.border.copy(alpha = .7f))) {
                    Row(Modifier.heightIn(min = 50.dp).padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(type.signalIcon(), null, tint = p.accent, modifier = Modifier.size(19.dp))
                        Text(type.label, style = MaterialTheme.typography.labelMedium, maxLines = 2,
                            overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
        if (canDecorate) {
            item(span = { GridItemSpan(maxLineSpan) }) { DeskKicker("Creative effects", Modifier.padding(top = 5.dp)) }
            gridItems(CreativeLayerEffect.entries, key = { "effect_${it.name}" }) { effect ->
                DeskLine(effect.label, null, Icons.Outlined.AutoAwesome) { applyEffect(effect) }
            }
            item { DeskLine("Glow", null, Icons.Outlined.Flare, addGlow) }
        }
    }
}

@UnstableApi
@Composable
private fun DeskLayers(vm: StudioViewModel, state: StudioUiState, comp: CompositionNode?, selected: LayerNode?,
                       onAdjust: () -> Unit, onAdd: () -> Unit) {
    val p = LocalVexoPalette.current
    LazyColumn(Modifier.fillMaxSize().testTag("auralis_layers"), contentPadding = PaddingValues(bottom = 12.dp)) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(comp?.name ?: "Layer stack", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f),
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                DeskIcon(Icons.Outlined.Undo,"Undo", state.canUndo, vm::undo)
                DeskIcon(Icons.Outlined.Redo,"Redo", state.canRedo, vm::redo)
                DeskIcon(Icons.Default.Add, "Add layer", onClick = onAdd)
            }
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                state.project.compositions.forEach { c ->
                    FilterChip(state.selectedCompositionIndex == c.index, { vm.selectComposition(c.index) },
                        { Text(if (c.index == 0) "Final" else "C${c.index}") })
                }
                AssistChip(onClick = vm::addComposition, label = { Text("+ Composition") })
            }
        }
        itemsIndexed(comp?.layers.orEmpty().asReversed(), key = { _, it -> it.common.id }) { _, item ->
            val focus = selected?.common?.id == item.common.id
            Row(Modifier.fillMaxWidth().background(if (focus) p.panelElevated else Color.Transparent)
                .clickable(role = Role.Button, onClickLabel = "Select and adjust") { vm.selectLayer(item.common.id); onAdjust() }
                .padding(start = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(32.dp).background(p.panelElevated, RoundedCornerShape(9.dp)),
                    contentAlignment = Alignment.Center) {
                    Icon(item.type.signalIcon(), null, tint = p.accent, modifier = Modifier.size(18.dp))
                }
                Column(Modifier.weight(1f).padding(horizontal = 8.dp)) {
                    Text(item.common.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(item.type.label, color = p.textSecondary, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                }
                DeskIcon(if (item.common.visible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                    if (item.common.visible) "Hide layer" else "Show layer", !item.common.locked) {
                    vm.updateLayer(item.common.id) { it.copy(common = it.common.copy(visible = !it.common.visible)) }
                }
                DeskIcon(if (item.common.locked) Icons.Default.Lock else Icons.Default.LockOpen,
                    if (item.common.locked) "Unlock layer" else "Lock layer") {
                    vm.updateLayer(item.common.id) { it.copy(common = it.common.copy(locked = !it.common.locked)) }
                }
            }
            HorizontalDivider(color = p.border.copy(alpha = .45f))
        }
    }
}

@Composable
private fun DeskIcon(icon: ImageVector, name: String, enabled: Boolean = true, onClick: () -> Unit) {
    IconButton(onClick = onClick, enabled = enabled, modifier = Modifier.size(44.dp)) { Icon(icon, name, modifier = Modifier.size(19.dp)) }
}

@Composable
private fun DeskLine(title: String, subtitle: String?, icon: ImageVector, onClick: () -> Unit) {
    val p = LocalVexoPalette.current
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(RoundedCornerShape(9.dp)).clickable(role = Role.Button, onClick = onClick).padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(icon, null, tint = p.accent, modifier = Modifier.size(19.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            subtitle?.let { Text(it, style = MaterialTheme.typography.labelMedium, color = p.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis) }
        }
        Icon(Icons.Outlined.ArrowOutward, null, tint = p.textSecondary, modifier = Modifier.size(15.dp))
    }
}

@UnstableApi
@Composable
private fun DeskInspector(
    vm: StudioViewModel, state: StudioUiState, layer: LayerNode?, pickImage: () -> Unit,
    advanced: (() -> Unit)?, modifier: Modifier,
) {
    val p = LocalVexoPalette.current
    var transform by rememberSaveable(layer?.common?.id) { mutableStateOf(false) }
    var delete by remember(layer?.common?.id) { mutableStateOf(false) }
    var caption by remember(layer?.common?.id) { mutableStateOf<String?>(null) }
    val baseline = remember(state.project.id, layer?.common?.id) { mutableStateOf<VexoProject?>(null) }
    fun finishChange() {
        val original = baseline.value
        baseline.value = null
        original?.let(vm::commitUndoSnapshot)
    }
    DisposableEffect(baseline) { onDispose { finishChange() } }
    fun property(name: String, value: Float, min: Float, max: Float, step: Float, unit: String = "", edit: (LayerNode, Float) -> LayerNode): DeskProperty =
        DeskProperty(name, value, min, max, step, unit) { v ->
            layer?.let {
                if (!it.common.locked) {
                    if (baseline.value == null) baseline.value = vm.uiState.value.project
                    vm.updateLayer(it.common.id, recordUndo = false) { current -> edit(current, v) }
                }
            }
        }
    Column(modifier.testTag("auralis_inspector"), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(layer?.common?.name ?: "Adjust", style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (layer == null) {
            Text("Select a layer to see the controls that apply to it.", color = p.textSecondary)
        } else if (layer.common.locked) {
            Text("This layer is locked.", color = p.textSecondary)
            TextButton(onClick = { vm.updateLayer(layer.common.id) { it.copy(common = it.common.copy(locked = false)) } }) { Text("Unlock layer") }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(!transform, { transform = false }, { Text("Appearance") })
                FilterChip(transform, { transform = true }, { Text("Transform") })
            }
            val common = layer.common
            val props = mutableListOf<DeskProperty>()
            if (transform) {
                val ratio = state.project.canvas.aspectRatio
                val short = state.project.exportSettings.resolution.shortSide.toFloat()
                val width = if (ratio.widthRatio >= ratio.heightRatio) short * ratio.widthRatio / ratio.heightRatio else short
                val height = if (ratio.heightRatio >= ratio.widthRatio) short * ratio.heightRatio / ratio.widthRatio else short
                props += property("X", common.posX * width, -width, 2 * width, 1f, "px") { l, v -> l.copy(common = l.common.copy(posX = v / width)) }
                props += property("Y", common.posY * height, -height, 2 * height, 1f, "px") { l, v -> l.copy(common = l.common.copy(posY = v / height)) }
                props += property("Rotation", common.rotationDeg, -360f, 360f, 1f, "°") { l, v -> l.copy(common = l.common.copy(rotationDeg = v)) }
                props += property("Scale", common.scaleX * 100, 1f, 400f, 1f, "%") { l, v ->
                    val scale = v / 100f
                    l.copy(common = l.common.copy(scaleX = scale, scaleY = if (l.common.scaleIsUniform) scale else l.common.scaleY * scale / l.common.scaleX.coerceAtLeast(.01f)))
                }
                TextButton(onClick = { vm.resetLayerTransform(common.id) }) { Text("Reset transform") }
            } else {
                props += property("Opacity", common.opacity * 100, 0f, 100f, 1f, "%") { l, v -> l.copy(common = l.common.copy(opacity = v / 100)) }
                when (val cfg = layer.config) {
                    is LayerConfig.Bars -> {
                        props += property("Bars", cfg.barCount.toFloat(), 0f, 256f, 1f) { l, v -> l.copy(config = (l.config as LayerConfig.Bars).copy(barCount = v.toInt())) }
                        props += property("Height", cfg.heightScale, 0f, 8f, .1f) { l, v -> l.copy(config = (l.config as LayerConfig.Bars).copy(heightScale = v)) }
                        StudioColorPickerRow("First color", cfg.colorFromArgb) { v -> vm.updateLayer(common.id) { it.copy(config = (it.config as LayerConfig.Bars).copy(colorFromArgb = v)) } }
                    }
                    is LayerConfig.Image -> {
                        if (cfg.sourceType == ImageSourceType.COMPOSITION && cfg.creative.distortion != CreativeDistortion.NONE) {
                            props += property("Effect amount", cfg.creative.amount * 100, 0f, 100f, 1f, "%") { l, v ->
                                val image = l.config as LayerConfig.Image
                                l.copy(config = image.copy(creative = image.creative.copy(amount = v / 100)))
                            }
                        } else {
                            DeskLine("Change image or video", null, Icons.Outlined.Image, pickImage)
                            props += property("Saturation", cfg.saturation, 0f, 2f, .05f) { l, v -> l.copy(config = (l.config as LayerConfig.Image).copy(saturation = v)) }
                        }
                    }
                    is LayerConfig.Text -> {
                        DeskLine("Edit text", cfg.text, Icons.Outlined.TextFields) { caption = cfg.text }
                        props += property("Font size", cfg.fontSize.toFloat(), 8f, 240f, 1f, "px") { l, v -> l.copy(config = (l.config as LayerConfig.Text).copy(fontSize = v.toInt())) }
                        StudioColorPickerRow("Text color", cfg.colorArgb) { v -> vm.updateLayer(common.id) { it.copy(config = (it.config as LayerConfig.Text).copy(colorArgb = v)) } }
                    }
                    is LayerConfig.Shape -> {
                        props += property("Radius", cfg.radius * 100, 1f, 100f, 1f, "%") { l, v -> l.copy(config = (l.config as LayerConfig.Shape).copy(radius = v / 100)) }
                        StudioColorPickerRow("Fill", cfg.fillColorArgb) { v -> vm.updateLayer(common.id) { it.copy(config = (it.config as LayerConfig.Shape).copy(fillColorArgb = v)) } }
                    }
                    is LayerConfig.Particles -> {
                        props += property("Particle limit", cfg.countLimit.toFloat(), 1f, 1600f, 1f) { l, v -> l.copy(config = (l.config as LayerConfig.Particles).copy(countLimit = v.toInt())) }
                    }
                    is LayerConfig.BlurEffect -> {
                        props += property("Blur", cfg.blurRadius, 0f, 24f, .1f) { l, v -> l.copy(config = (l.config as LayerConfig.BlurEffect).copy(blurRadius = v)) }
                    }
                    else -> Unit
                }
            }
            props.forEach { value ->
                Surface(shape = RoundedCornerShape(12.dp), color = p.panel, border = BorderStroke(1.dp, p.border.copy(alpha = .55f))) {
                    Box(Modifier.padding(horizontal = 9.dp)) {
                        val default = when (value.name) {
                            "Opacity", "Scale", "Effect amount" -> 100f
                            "Rotation", "Bars" -> 0f
                            "X", "Y" -> -value.min / 2f
                            else -> value.value
                        }
                        StudioSlider(value.name, value.value, value.min, value.max, default,
                            units = value.unit, step = value.step, onValueChange = value.edit, onCommit = { finishChange() })
                    }
                }
            }
            if (advanced != null) {
                DeskLine("All controls", "Keyframes, blend, masks, surface and more", Icons.Outlined.Tune, advanced)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    DeskIcon(Icons.Outlined.KeyboardArrowUp,"Raise layer") { vm.moveLayer(common.id, 1) }
                    DeskIcon(Icons.Outlined.KeyboardArrowDown,"Lower layer") { vm.moveLayer(common.id, -1) }
                    DeskIcon(Icons.Outlined.ContentCopy,"Duplicate layer") { vm.duplicateLayer(common.id) }
                    DeskIcon(Icons.Outlined.Delete,"Delete layer") { delete = true }
                }
            }
        }
    }
    if (delete && layer != null) AlertDialog(onDismissRequest = { delete = false }, title = { Text("Delete layer?") },
        text = { Text(layer.common.name) }, confirmButton = { TextButton({ vm.deleteLayer(layer.common.id); delete = false }) { Text("Delete") } },
        dismissButton = { TextButton({ delete = false }) { Text("Cancel") } })
    val body = caption
    if (body != null && layer != null) AlertDialog(onDismissRequest = { caption = null }, title = { Text("Layer text") },
        text = { OutlinedTextField(body, { caption = it.take(300) }, modifier = Modifier.fillMaxWidth()) },
        confirmButton = { TextButton({ vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Text).copy(text = body)) }; caption = null }) { Text("Apply") } },
        dismissButton = { TextButton({ caption = null }) { Text("Cancel") } })
}

private data class DeskProperty(val name: String, val value: Float, val min: Float, val max: Float, val step: Float,
                                val unit: String, val edit: (Float) -> Unit)

@UnstableApi
@Composable
private fun DeskLooks(vm: StudioViewModel, importLook: () -> Unit, exportLook: () -> Unit) {
    val p = LocalVexoPalette.current
    var collection by rememberSaveable { mutableStateOf("Editions") }
    var preview by remember { mutableStateOf<VexoProject?>(null) }
    val saved by vm.savedPresets.collectAsState()
    val archive = remember(vm) { (ModernDefaultPresets.designs + vm.availableTemplates()).distinctBy { it.id } }
    preview?.let { look ->
        AuralisFloatingOverlay(onDismissRequest = { preview = null },
            modifier = Modifier.testTag("auralis_preset_overlay")) {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DeskKicker("PRESET PREVIEW")
                Text(look.name, style = MaterialTheme.typography.headlineSmall)
                AuralisLookbook.editions.firstOrNull { it.name == look.name }?.let {
                    EditionPrint(it, Modifier.fillMaxWidth().height(95.dp).clip(RoundedCornerShape(10.dp)))
                }
                Text("Your track and canvas shape stay the same.", color = p.textSecondary,
                    style = MaterialTheme.typography.bodySmall)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { preview = null }) { Text("Cancel") }
                    Button(onClick = { preview = null; vm.applyPreset(look) }) { Text("Apply look") }
                }
            }
        }
    }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(137.dp),
        modifier = Modifier.fillMaxSize().testTag("auralis_looks"),
        contentPadding = PaddingValues(bottom = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                listOf("Editions", "Reference", "Saved", "Archive").forEach { choice ->
                    FilterChip(selected = collection == choice, onClick = { collection = choice },
                        label = { Text(choice, maxLines = 1, style = MaterialTheme.typography.labelMedium) })
                }
            }
        }
        when (collection) {
            "Editions" -> gridItems(AuralisLookbook.editions, key = { it.project.id }) { edition ->
                Surface(onClick = { preview = edition.project }, shape = RoundedCornerShape(13.dp),
                    color = p.panel, border = BorderStroke(1.dp, p.border)) {
                    Column(Modifier.padding(7.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        EditionPrint(edition, Modifier.fillMaxWidth().height(65.dp).clip(RoundedCornerShape(8.dp)))
                        Text(edition.name, style = MaterialTheme.typography.titleSmall,
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(edition.note, color = p.textSecondary, style = MaterialTheme.typography.labelSmall,
                            maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            "Reference" -> item(span = { GridItemSpan(maxLineSpan) }) {
                val context = LocalContext.current
                val reference = remember(context) {
                    runCatching { context.assets.open("reference/signal-room.json").use { input ->
                        AveeJsonCodec.importAuto(input, "Signal Room Reference")
                    } }.getOrNull()
                }
                if (reference != null) {
                    DeskLine("Signal Room Reference", "Nine editable control groups", Icons.Outlined.Tune) {
                        preview = reference
                    }
                    Text("Compare the supplied values on a separate scene. Your current audio stays loaded.",
                        style = MaterialTheme.typography.bodySmall, color = p.textSecondary,
                        modifier = Modifier.padding(start = 8.dp, end = 8.dp))
                } else Text("The reference scene could not be loaded.", color = p.danger)
            }
            "Saved" -> {
                item(span = { GridItemSpan(maxLineSpan) }) { DeskLine("Save this look", null, Icons.Outlined.BookmarkAdd) { vm.savePresetToLibrary() } }
                item { DeskLine("Import .vex", null, Icons.Outlined.FileOpen, importLook) }
                item(span = { GridItemSpan(maxLineSpan) }) { DeskLine("Export current look", ".vex", Icons.Outlined.Share, exportLook) }
                gridItems(saved, key = { it.id }, span = { GridItemSpan(maxLineSpan) }) { look -> DeskLine(look.name, null, Icons.Outlined.Bookmark) { vm.applySavedPreset(look.id) } }
            }
            else -> {
                item(span = { GridItemSpan(maxLineSpan) }) { Text("Previous and compatible presets", style = MaterialTheme.typography.bodySmall,
                    color = p.textSecondary, modifier = Modifier.padding(bottom = 6.dp)) }
                gridItems(archive, key = { it.id }, span = { GridItemSpan(maxLineSpan) }) { look ->
                    DeskLine(look.name, null, Icons.Outlined.History) { preview = look }
                }
            }
        }
    }
}

@Composable
private fun EditionPrint(edition: AuralisLookbook.Edition, modifier: Modifier) {
    val paper = Color(edition.paper)
    val ink = Color(edition.ink)
    val accent = Color(edition.accent)
    Canvas(modifier.clip(RoundedCornerShape(3.dp)).background(ink)) {
        val mark = size.minDimension
        val c = center
        val width = (mark * .032f).coerceAtLeast(1.5f)
        fun point(x: Float, y: Float) = Offset(c.x + x * mark, c.y + y * mark)
        fun trace(vararg points: Pair<Float, Float>) {
            val path = Path().apply {
                points.forEachIndexed { index, (x, y) ->
                    val pt = point(x, y)
                    if (index == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                }
            }
            drawPath(path, accent, style = Stroke(width))
        }
        when (edition.mark) {
            AuralisLookbook.Mark.DIAL -> {
                drawCircle(accent, mark * .31f, c, style = Stroke(width))
                drawCircle(paper.copy(alpha = .75f), mark * .23f, c, style = Stroke(width / 2))
                drawLine(paper, point(-.4f, .19f), point(.37f, -.19f), width)
            }
            AuralisLookbook.Mark.OFFSET -> {
                trace(-.52f to .17f, -.14f to -.23f, .18f to .03f, .48f to -.20f)
                trace(-.39f to .25f, -.08f to -.08f, .25f to .13f, .54f to -.08f)
            }
            AuralisLookbook.Mark.FOLD -> {
                trace(-.4f to .30f, -.10f to -.28f, .24f to .30f, -.4f to .30f)
                trace(-.12f to .30f, .17f to -.28f, .5f to .30f, -.12f to .30f)
            }
            AuralisLookbook.Mark.INDEX -> repeat(17) { i ->
                val x = -.58f + .07f * i
                drawLine(if (i % 4 == 0) paper else accent, point(x, -.10f - (i % 4) * .05f), point(x, .13f), width / 1.6f)
            }
            AuralisLookbook.Mark.CROSS -> repeat(2) { i ->
                val sign = if (i == 0) 1f else -1f
                val path = Path().apply {
                    val start = point(-.57f, sign * .18f)
                    val a = point(-.24f, sign * .50f)
                    val b = point(.23f, sign * -.50f)
                    val end = point(.57f, sign * -.18f)
                    moveTo(start.x, start.y); cubicTo(a.x, a.y, b.x, b.y, end.x, end.y)
                }
                drawPath(path, if (i == 0) accent else paper, style = Stroke(width))
            }
        }
    }
}

@UnstableApi
@Composable
private fun DeskSound(vm: StudioViewModel, playback: PlaybackUiState, pickAudio: () -> Unit, effects: () -> Unit, route: () -> Unit) {
    val p = LocalVexoPalette.current
    LazyColumn(Modifier.fillMaxSize().testTag("auralis_sound"), contentPadding = PaddingValues(bottom = 10.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Sound", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                DeskIcon(Icons.Default.SkipPrevious, "Previous track", playback.queue.isNotEmpty()) { vm.playbackController.previous() }
                DeskIcon(Icons.Default.SkipNext, "Next track", playback.queue.isNotEmpty()) { vm.playbackController.next() }
            }
            Surface(color = p.panel, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, p.border)) {
                DeskLine("Add tracks", if (playback.importTotal > 0) "Importing…" else "Local audio files",
                    Icons.Outlined.LibraryMusic, pickAudio)
            }
            Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.weight(1f)) { DeskAudioTile("Audio routing", "FFT and beat", Icons.Outlined.Route, route) }
                Box(Modifier.weight(1f)) { DeskAudioTile("FX and EQ", "Playback tone", Icons.Outlined.Tune, effects) }
            }
            if (playback.queue.isNotEmpty()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.VolumeUp, "Volume")
                    Slider(playback.volume, vm.playbackController::setVolume, modifier = Modifier.weight(1f).padding(horizontal = 8.dp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(playback.shuffleEnabled, { vm.playbackController.toggleShuffle() }, { Text("Shuffle") })
                    FilterChip(playback.repeatMode != com.vexo.studio.playback.RepeatModeState.OFF,
                        { vm.playbackController.cycleRepeatMode() }, { Text("Repeat · ${playback.repeatMode.name.lowercase()}") })
                }
            }
        }
        items(playback.queue, key = { it.id }) { track ->
            val index = playback.queue.indexOf(track)
            DeskLine(track.title, if (index == playback.currentIndex) "Current track" else track.artist, Icons.Outlined.MusicNote) {
                vm.playbackController.playIndex(index)
            }
            HorizontalDivider(color = p.border.copy(alpha = .4f))
        }
    }
}

@Composable
private fun DeskAudioTile(title: String, subtitle: String, icon: ImageVector, action: () -> Unit) {
    val p = LocalVexoPalette.current
    Surface(onClick = action, color = p.panelElevated, shape = RoundedCornerShape(12.dp)) {
        Column(Modifier.fillMaxWidth().heightIn(min = 66.dp).padding(horizontal = 10.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.Center) {
            Icon(icon, null, tint = p.accent, modifier = Modifier.size(16.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = p.textSecondary, maxLines = 1)
        }
    }
}

private fun deskTime(ms: Long): String {
    val seconds = ms.coerceAtLeast(0) / 1000
    return "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"
}
