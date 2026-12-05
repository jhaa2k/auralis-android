package com.vexo.studio.ui.screens

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.util.UnstableApi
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
    ADJUST("Adjust", Icons.Outlined.Tune),
    LOOKS("Looks", Icons.Outlined.AutoAwesome),
    SOUND("Sound", Icons.Outlined.GraphicEq)
}

private val deskTypography = Typography(
    headlineSmall = TextStyle(fontSize = 25.sp, lineHeight = 30.sp, letterSpacing = (-.8).sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 17.sp, lineHeight = 23.sp, fontWeight = FontWeight.SemiBold),
    titleSmall = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
    labelMedium = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
)

@OptIn(ExperimentalMaterial3Api::class)
@UnstableApi
@Composable
internal fun AuralisCanvasDesk(
    vm: StudioViewModel, state: StudioUiState, playback: PlaybackUiState,
    scene: StateFlow<RenderSceneSnapshot?>, settings: AppSettings, export: ExportProgress,
    pickAudio: () -> Unit, pickImage: () -> Unit, importLook: () -> Unit, exportLook: () -> Unit,
    pickProject: () -> Unit, exportProject: (String, String) -> Unit,
    pickOutput: () -> Unit, rename: () -> Unit, classic: () -> Unit,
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
    MaterialTheme(typography = deskTypography, colorScheme = MaterialTheme.colorScheme) {
        BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding().testTag("auralis_canvas_desk")) {
            val layered = landscape && maxWidth >= 600.dp
            Column(Modifier.fillMaxSize().padding(horizontal = if (layered) 12.dp else 16.dp)
                .then(if (sheet.isNotEmpty()) Modifier.clearAndSetSemantics {} else Modifier)) {
                Row(Modifier.fillMaxWidth().heightIn(min = 54.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Auralis", style = MaterialTheme.typography.headlineSmall, color = colors.textPrimary)
                        Text(state.project.name + if (state.unsaved) " · Draft" else "", style = MaterialTheme.typography.labelMedium,
                            color = colors.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.clickable(onClickLabel = "Rename project", onClick = rename))
                    }
                    DeskIcon(Icons.Default.MoreHoriz, "Studio menu") { sheet = "Studio menu" }
                    FilledTonalButton(onClick = { sheet = "Output" }, modifier = Modifier.testTag("auralis_output"),
                        colors = ButtonDefaults.filledTonalButtonColors(containerColor = colors.accent, contentColor = colors.accentOn)) {
                        Text(if (export.isRunning) "Rendering" else "Export", maxLines = 1)
                    }
                }
                // Reserve a row rather than layering transient messages over the header.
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
                val stage: @Composable (Modifier) -> Unit = { m -> DeskStage(vm, state, playback, scene, settings, landscape, pickAudio, { sheet = "Canvas" }, m) }
                val workbench: @Composable (Modifier) -> Unit = { m ->
                    Column(m) {
                        DeskDock(active, chooseTool)
                        Spacer(Modifier.height(7.dp))
                        Box(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(14.dp))) {
                            AnimatedContent(active, label = "workspace", modifier = Modifier.fillMaxSize()) { current ->
                                when (current) {
                                    DeskTool.LAYERS -> DeskLayers(vm, state, comp, layer, onAdjust = { chooseTool(DeskTool.ADJUST) }, onAdd = { sheet = "Add layer" })
                                    DeskTool.ADJUST -> DeskInspector(vm, state, layer, pickImage, { sheet = "All controls" },
                                        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 10.dp))
                                    DeskTool.LOOKS -> DeskLooks(vm, importLook, exportLook)
                                    DeskTool.SOUND -> DeskSound(vm, playback, pickAudio, { sheet = "Audio FX" }, { sheet = "Audio routing" })
                                }
                            }
                        }
                    }
                }
                if (layered) {
                    Row(Modifier.weight(1f).fillMaxWidth().testTag("auralis_split"), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        stage(Modifier.weight(1.18f).fillMaxHeight())
                        workbench(Modifier.weight(1f).fillMaxHeight())
                    }
                } else {
                    stage(Modifier.weight(1f))
                    Spacer(Modifier.height(6.dp))
                    workbench(Modifier.weight(1.38f))
                }
            }
            if (sheet.isNotEmpty()) {
                DeskSheet(sheet, onDismiss = { sheet = "" }) {
                    val close: () -> Unit = { sheet = "" }
                    Column(Modifier.fillMaxWidth().heightIn(max = 510.dp).padding(start = 16.dp, end = 16.dp, bottom = 14.dp)) {
                        Row(Modifier.fillMaxWidth().padding(bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(sheet, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
                            DeskIcon(Icons.Default.Close, "Close panel", onClick = close)
                        }
                        when (sheet) {
                            "Studio menu" -> Column(Modifier.verticalScroll(rememberScrollState())) {
                                DeskLine("Save project", null, Icons.Outlined.Save) { vm.saveCurrentProject(); close() }
                                DeskLine("Project library", null, Icons.Outlined.FolderOpen) { sheet = "Projects" }
                                DeskLine("Session settings", null, Icons.Outlined.Settings) { sheet = "Session" }
                                DeskLine("Classic Auralis player", null, Icons.Outlined.MusicNote) { close(); classic() }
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
                            "Add layer" -> Column(Modifier.verticalScroll(rememberScrollState())) {
                                LayerType.entries.forEach { type ->
                                    DeskLine(type.label, "Layer", Icons.Outlined.Add) {
                                        vm.addLayer(type); chooseTool(DeskTool.ADJUST); close()
                                    }
                                }
                                if (layer != null && !layer.common.locked && layer.common.visible) {
                                    Text("Creative effects", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(vertical = 8.dp))
                                    CreativeLayerEffect.entries.forEach { effect ->
                                        DeskLine(effect.label, effect.hint, Icons.Outlined.AutoAwesome) {
                                            if (vm.addCreativeLayerEffect(effect)) { chooseTool(DeskTool.ADJUST); close() }
                                        }
                                    }
                                    DeskLine("Glow", null, Icons.Outlined.Flare) { vm.addGlowLayer(); chooseTool(DeskTool.ADJUST); close() }
                                }
                            }
                            "All controls" -> AuralisAdvancedInspector(vm, state, settings, Modifier.height(390.dp))
                            "Audio routing" -> AuralisAdvancedInspector(vm, state, settings, Modifier.height(390.dp), true)
                            "Audio FX" -> Box(Modifier.height(380.dp)) { SoundEffectsPanel(vm, close) }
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
                            "Session" -> Column(Modifier.verticalScroll(rememberScrollState())) {
                                DeskLine("Safe area guides", if (state.project.canvas.showSafeAreaGuides) "On" else "Off", Icons.Outlined.GridOn) {
                                    vm.toggleSafeAreaGuides()
                                }
                                Text("Preview speed", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(15, 24, 30, 60).forEach { fps ->
                                        FilterChip(settings.previewFps == fps, { vm.updateSettings { it.copy(previewFps = fps) } }, { Text("$fps") })
                                    }
                                }
                                DeskLine("Appearance and device settings", null, Icons.Outlined.Settings) { close(); vm.navigateTo(NavDestination.SETTINGS) }
                            }
                            "Output" -> Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("MP4 · ${state.project.canvas.aspectRatio.label}", color = colors.textSecondary)
                                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                    VideoResolution.entries.forEach { res ->
                                        FilterChip(selected = state.project.exportSettings.resolution == res,
                                            onClick = { vm.updateExportSettings { it.copy(resolution = res) } },
                                            label = { Text(res.label) })
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                    listOf(24, 30, 60).forEach { fps ->
                                        FilterChip(state.project.exportSettings.fps == fps, { vm.updateExportSettings { it.copy(fps = fps) } }, { Text("$fps fps") })
                                    }
                                }
                                DeskLine("Choose destination", if (state.project.exportSettings.customOutputUri == null) "Movies/Auralis" else "Custom file", Icons.Outlined.FolderOpen, pickOutput)
                                if (export.isRunning) {
                                    LinearProgressIndicator(progress = { export.progress.coerceIn(0f,1f) }, modifier = Modifier.fillMaxWidth())
                                    Text(export.statusText)
                                    OutlinedButton(vm::cancelVideoExport) { Text("Cancel render") }
                                } else {
                                    export.errorMessage?.let { Text(it, color = colors.danger) }
                                    if (export.publishedUri != null) Text("Video saved", color = colors.accent)
                                    if (playback.queue.isEmpty()) Text("Add a track in Sound to export video.")
                                    Button(onClick = { vm.startVideoExport() }, enabled = playback.queue.isNotEmpty(), modifier = Modifier.fillMaxWidth()) { Text("Render MP4") }
                                }
                                TextButton(onClick = { close(); vm.navigateTo(NavDestination.EXPORT) }) { Text("Advanced export settings") }
                            }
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
    Box(Modifier.fillMaxSize()) {
        Box(Modifier.matchParentSize().background(Color.Black.copy(alpha = .62f))
            .pointerInput(Unit) { detectTapGestures { dismiss() } })
        Surface(Modifier.align(Alignment.BottomCenter).widthIn(max = 620.dp).fillMaxWidth()
            .semantics { paneTitle = title }
            .pointerInput(Unit) { awaitPointerEventScope { while (true) awaitPointerEvent() } },
            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp), color = p.panel,
            border = BorderStroke(1.dp, p.border.copy(alpha = .65f)), content = content)
    }
}

@UnstableApi
@Composable
private fun DeskStage(
    vm: StudioViewModel, state: StudioUiState, playback: PlaybackUiState,
    scene: StateFlow<RenderSceneSnapshot?>, settings: AppSettings, landscape: Boolean,
    pickAudio: () -> Unit, canvasOptions: () -> Unit, modifier: Modifier,
) {
    val p = LocalVexoPalette.current
    val duration = playback.durationMs.coerceAtLeast(1L)
    var scrub by remember(playback.currentIndex) { mutableStateOf<Float?>(null) }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color(0xFF080F12)).testTag("auralis_stage")) {
            DeskRender(vm, state.project.canvas.aspectRatio, scene, settings, playback.isPlaying)
            Row(Modifier.align(Alignment.TopStart).padding(6.dp).background(Color(0xEA101B20), CircleShape),
                verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = canvasOptions, contentPadding = PaddingValues(horizontal = 9.dp)) {
                    Text(state.project.canvas.aspectRatio.label, color = Color(0xFFD7E6E3), style = MaterialTheme.typography.labelMedium)
                }
            }
            Box(Modifier.align(Alignment.TopEnd).padding(6.dp).background(Color(0xEA101B20), CircleShape)) {
                IconButton(vm::toggleFullscreenPreview, modifier = Modifier.size(44.dp)) {
                    Icon(Icons.Outlined.Fullscreen, "Fullscreen", tint = Color(0xFFD7E6E3))
                }
            }
        }
        Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
            FilledIconButton(onClick = { if (playback.queue.isEmpty()) pickAudio() else vm.toggleStudioPlayback(landscape) },
                modifier = Modifier.size(44.dp), colors = IconButtonDefaults.filledIconButtonColors(containerColor = p.accent, contentColor = p.accentOn)) {
                Icon(if (playback.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    if (playback.queue.isEmpty()) "Add audio to play" else if (playback.isPlaying) "Pause" else "Play")
            }
            Column(Modifier.weight(1f).padding(horizontal = 9.dp)) {
                Text(if (playback.queue.isEmpty()) "No track" else playback.trackMeta.title, style = MaterialTheme.typography.titleSmall,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                Slider(value = (scrub ?: playback.positionMs.toFloat()).coerceIn(0f, duration.toFloat()),
                    onValueChange = { scrub = it }, onValueChangeFinished = { scrub?.let { vm.playbackController.seekTo(it.toLong()) }; scrub = null },
                    valueRange = 0f..duration.toFloat(), enabled = playback.durationMs > 0, modifier = Modifier.fillMaxWidth().height(24.dp))
            }
            Text(deskTime(playback.positionMs), color = p.textSecondary, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@UnstableApi
@Composable
private fun DeskRender(vm: StudioViewModel, ratio: AspectRatioPreset, scene: StateFlow<RenderSceneSnapshot?>,
                       settings: AppSettings, playing: Boolean) {
    val frame by scene.collectAsState()
    VexoPreviewSurface(ratio, frame, vm::updatePreviewTransform, Modifier.fillMaxSize(),
        targetFps = settings.previewFps, renderScale = settings.previewScale, showDiagnostics = settings.showPreviewDiagnostics,
        adaptiveQuality = settings.adaptivePreview, continuousRendering = playing || settings.pauseBehavior != PauseBehavior.FREEZE)
}

@Composable
private fun DeskDock(active: DeskTool, select: (DeskTool) -> Unit) {
    val p = LocalVexoPalette.current
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(p.panel).padding(3.dp).selectableGroup()) {
        DeskTool.entries.forEach { tab ->
            val selected = tab == active
            Column(Modifier.weight(1f).clip(RoundedCornerShape(17.dp)).background(if (selected) p.panelElevated else Color.Transparent)
                .selectable(selected, role = Role.Tab) { select(tab) }.testTag("auralis_tool_${tab.name.lowercase()}")
                .heightIn(min = 47.dp).padding(vertical = 4.dp),
                verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(tab.icon, null, tint = if (selected) p.accent else p.textSecondary, modifier = Modifier.size(18.dp))
                Text(tab.title, color = if (selected) p.accent else p.textSecondary, style = MaterialTheme.typography.labelMedium, maxLines = 1)
            }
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
        items(comp?.layers.orEmpty().asReversed(), key = { it.common.id }) { item ->
            val focus = selected?.common?.id == item.common.id
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(if (focus) p.panelElevated else Color.Transparent)
                .clickable(role = Role.Button, onClickLabel = "Select and adjust") { vm.selectLayer(item.common.id); onAdjust() }
                .padding(start = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Layers, null, tint = if (focus) p.accent else p.textSecondary, modifier = Modifier.size(16.dp))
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
        Icon(Icons.Default.ChevronRight, null, tint = p.textSecondary, modifier = Modifier.size(16.dp))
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
    var collection by rememberSaveable { mutableStateOf("Studio") }
    var preview by remember { mutableStateOf<VexoProject?>(null) }
    val saved by vm.savedPresets.collectAsState()
    val legacy = remember(vm) { vm.availableTemplates() }
    val looks = if (collection == "Legacy") legacy else ModernDefaultPresets.designs
    preview?.let { look ->
        BackHandler { preview = null }
        ElevatedCard(Modifier.fillMaxWidth().testTag("auralis_looks")) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(look.name, style = MaterialTheme.typography.titleMedium)
                Text("Apply this editable look. Your song and canvas ratio stay the same.",
                    style = MaterialTheme.typography.bodySmall, color = p.textSecondary)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton({ preview = null }) { Text("Cancel") }
                    FilledTonalButton({ vm.applyPreset(look); preview = null }) { Text("Apply look") }
                }
            }
        }
        return
    }
    LazyColumn(Modifier.fillMaxSize().testTag("auralis_looks"), verticalArrangement = Arrangement.spacedBy(4.dp),
        contentPadding = PaddingValues(bottom = 10.dp)) {
        item {
            Text("Looks", style = MaterialTheme.typography.titleMedium)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Studio", "My Looks", "Legacy").forEach { c ->
                    FilterChip(collection == c, { collection = c }, { Text(c) })
                }
            }
        }
        if (collection == "My Looks") {
            item { DeskLine("Save this look", null, Icons.Outlined.BookmarkAdd) { vm.savePresetToLibrary() } }
            item { DeskLine("Import .vex", null, Icons.Outlined.FileOpen, importLook) }
            item { DeskLine("Export current look", ".vex", Icons.Outlined.Share, exportLook) }
            items(saved, key = { it.id }) { look -> DeskLine(look.name, "Saved", Icons.Outlined.Bookmark) { vm.applySavedPreset(look.id) } }
        } else {
            items(looks, key = { it.id }) { look ->
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(p.panel).clickable { preview = look }.padding(7.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(Modifier.size(width = 58.dp, height = 34.dp).clip(RoundedCornerShape(7.dp))
                        .background(Color(look.canvas.backgroundColorArgb)), contentAlignment = Alignment.Center) {
                        val tint = look.compositions.flatMap { it.layers }.firstNotNullOfOrNull { (it.config as? LayerConfig.Bars)?.colorToArgb } ?: -1
                        Icon(Icons.Outlined.GraphicEq, null, tint = Color(tint), modifier = Modifier.size(20.dp))
                    }
                    Text(look.name, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleSmall,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Icon(Icons.Default.ChevronRight, null, tint = p.textSecondary, modifier = Modifier.size(16.dp))
                }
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
            DeskLine("Add tracks", if (playback.importTotal > 0) "Importing…" else null, Icons.Outlined.LibraryMusic, pickAudio)
            DeskLine("FX and EQ", "Reverb, bass and tone", Icons.Outlined.Tune, effects)
            DeskLine("Audio routing", "Providers and spectrum response", Icons.Outlined.Route, route)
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

private fun deskTime(ms: Long): String {
    val seconds = ms.coerceAtLeast(0) / 1000
    return "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"
}
