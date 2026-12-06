package com.vexo.studio.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import com.vexo.studio.ui.components.AuralisAlertDialog as AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import com.vexo.studio.ui.theme.StudioText as Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.key
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.util.UnstableApi
import com.vexo.studio.data.ProjectSummary
import com.vexo.studio.export.ExportProgress
import com.vexo.studio.model.AppSettings
import com.vexo.studio.model.AspectRatioPreset
import com.vexo.studio.model.GridGradientDirection
import com.vexo.studio.model.PauseBehavior
import com.vexo.studio.model.ThemePreset
import com.vexo.studio.model.VideoResolution
import com.vexo.studio.playback.PlaybackUiState
import com.vexo.studio.playback.RepeatModeState
import com.vexo.studio.ui.StudioUiState
import com.vexo.studio.ui.StudioViewModel
import com.vexo.studio.ui.components.StudioChipSelector
import com.vexo.studio.ui.components.StudioIcons
import com.vexo.studio.ui.components.StudioSlider
import com.vexo.studio.ui.components.StudioToggleRow
import com.vexo.studio.ui.theme.LocalVexoPalette
import com.vexo.studio.ui.theme.gridTileBorder
import com.vexo.studio.ui.theme.gridTileBrush
import com.vexo.studio.ui.theme.gridTileInk
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@UnstableApi
@Composable
fun ProjectsScreen(
    vm: StudioViewModel,
    uiState: StudioUiState,
    onImportProject:()->Unit={},
    onExportProject:(String,String)->Unit={_,_->}
) {
    val palette = LocalVexoPalette.current
    var showNewDialog by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<ProjectSummary?>(null) }
    val fmt = remember { SimpleDateFormat("MMM dd · HH:mm", Locale.getDefault()) }

    WorkspaceGrid {
        wideTile("file-heading") {
            WorkspaceHeading("PROJECTS", "${uiState.projects.size} saved projects · .VEXO")
        }
        wideTile("file-save") {
            val hasSavedCopy = uiState.projects.any { it.id == uiState.project.id }
            val needsSave = uiState.unsaved || !hasSavedCopy
            WorkspacePanel(
                modifier = Modifier.testTag("projects_save_current"),
                featured = needsSave,
                onClick = { vm.saveCurrentProject() }
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
                    WorkspaceGlyph(StudioIcons.Save)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("SAVE PROJECT", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                        Text(uiState.project.name, style = MaterialTheme.typography.labelMedium,
                            color = palette.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Text(if (needsSave) "DRAFT" else "SAVED", style = MaterialTheme.typography.labelSmall,
                        color = if (needsSave) palette.accent else palette.textSecondary,
                        modifier = Modifier.clip(palette.buttonShape)
                            .background(palette.panelElevated).padding(horizontal = 7.dp, vertical = 4.dp))
                }
            }
        }
        item("file-new") {
            CompactWorkspaceAction("NEW PROJECT", "Blank scene", Icons.Default.Add) { showNewDialog = true }
        }
        item("file-import") {
            CompactWorkspaceAction("IMPORT .VEXO", "From device", StudioIcons.Import, onClick = onImportProject)
        }
        item("file-export") {
            CompactWorkspaceAction("EXPORT .VEXO", "Back up project", StudioIcons.Export) {
                onExportProject(uiState.project.id, uiState.project.name)
            }
        }
        wideTile("file-library-heading") {
            WorkspaceHeading("SAVED PROJECTS", "Open a project or use its file actions")
        }
        if (uiState.projects.isEmpty()) wideTile("empty-projects") {
            WorkspacePanel {
                Text("No saved projects yet. Create a project or import an existing .VEXO file.",
                    style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
            }
        }
        items(uiState.projects, key = { "project-${it.id}" }) { proj ->
            val current = proj.id == uiState.project.id
            var menuOpen by remember(proj.id) { mutableStateOf(false) }
            WorkspacePanel(selected = current, onClick = { vm.openProject(proj.id) }) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    WorkspaceGlyph(StudioIcons.Folder)
                    Box(Modifier.weight(1f).padding(start = 7.dp)) {
                        if (current) Text("OPEN", style = MaterialTheme.typography.labelSmall, color = palette.accent)
                    }
                    Box {
                        IconButton(onClick = { menuOpen = true }) {
                            Icon(Icons.Default.MoreVert, "Project actions", tint = palette.textSecondary,
                                modifier = Modifier.size(18.dp))
                        }
                        androidx.compose.material3.DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            androidx.compose.material3.DropdownMenuItem(text = { Text("Export .VEXO") }, onClick = {
                                menuOpen = false; onExportProject(proj.id, proj.name)
                            })
                            androidx.compose.material3.DropdownMenuItem(text = { Text("Recover previous") }, onClick = {
                                menuOpen = false; vm.restorePreviousProject(proj.id)
                            })
                            androidx.compose.material3.DropdownMenuItem(text = { Text("Duplicate") }, onClick = {
                                menuOpen = false; vm.duplicateProject(proj.id)
                            })
                            androidx.compose.material3.DropdownMenuItem(text = { Text("Delete", color = palette.danger) }, onClick = {
                                menuOpen = false; deleteTarget = proj
                            })
                        }
                    }
                }
                Text(proj.name, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary,
                    maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text("${proj.aspectRatio.label} · ${proj.layerCount} layers",
                    style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                Text(fmt.format(Date(proj.updatedAtMs)), style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }

    if (showNewDialog) {
        var name by remember { mutableStateOf("Studio Scene") }
        AlertDialog(
            onDismissRequest = { showNewDialog = false },
            title = { Text("NEW STUDIO PROJECT") },
            text = {
                OutlinedTextField(value = name, onValueChange = { name = it }, singleLine = true, label = { Text("Project Name") })
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.createNewProject(name)
                    showNewDialog = false
                }) { Text("CREATE") }
            },
            dismissButton = {
                TextButton(onClick = { showNewDialog = false }) { Text("CANCEL") }
            }
        )
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("DELETE PROJECT?") },
            text = { Text("Delete \"${target.name}\"? This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.deleteProject(target.id)
                    deleteTarget = null
                }) { Text("DELETE", color = palette.danger) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("CANCEL") }
            }
        )
    }
}

@UnstableApi
@Composable
fun AudioLibraryScreen(
    vm: StudioViewModel,
    playback: PlaybackUiState,
    onImportAudio: () -> Unit
) {
    val palette = LocalVexoPalette.current
    var showLibrary by rememberSaveable { mutableStateOf(false) }
    var showEffects by rememberSaveable { mutableStateOf(false) }
    if(showEffects){SoundEffectsPanel(vm){showEffects=false};return}
    if (showLibrary) {
        DeviceLibraryPanel(vm, onBack={showLibrary=false})
        return
    }
    var clearQueue by rememberSaveable { mutableStateOf(false) }
    var showPlaybackOptions by rememberSaveable { mutableStateOf(false) }
    if (clearQueue) AlertDialog(
        onDismissRequest = { clearQueue = false },
        title = { Text("CLEAR AUDIO QUEUE?") },
        text = { Text("Removes tracks from this project, not from your device.") },
        confirmButton = { TextButton(onClick = { vm.clearProjectAudioQueue(); clearQueue = false }) { Text("CLEAR") } },
        dismissButton = { TextButton(onClick = { clearQueue = false }) { Text("CANCEL") } }
    )
    WorkspaceGrid(Modifier.testTag("audio_workspace_grid")) {
        wideTile("audio-heading") {
            WorkspaceHeading("AUDIO LIBRARY", "${playback.queue.size} tracks in project queue")
        }
        item("audio-import", span = { GridItemSpan(minOf(2, maxLineSpan)) }) {
            CompactWorkspaceAction("IMPORT AUDIO", "Add music to this project", StudioIcons.Import,
                modifier = Modifier.testTag("audio_import"), featured = true, onClick = onImportAudio)
        }
        item("audio-library") { CompactWorkspaceAction("DEVICE LIBRARY", "Local music", StudioIcons.Music) { showLibrary = true } }
        item("audio-effects") {
            CompactWorkspaceAction("EQ / FX", "Tone & space", StudioIcons.Sliders,
                modifier = Modifier.testTag("audio_eq_fx")) { showEffects = true }
        }
        item("audio-palette") { CompactWorkspaceAction("ARTWORK COLORS", "Auto palette", StudioIcons.Image, onClick = vm::applyArtworkPalette) }
        item("audio-options") {
            CompactWorkspaceAction("PLAY OPTIONS", "Timer & fade", StudioIcons.Settings,
                modifier = Modifier.testTag("audio_play_options"), selected = showPlaybackOptions) {
                showPlaybackOptions = !showPlaybackOptions
            }
        }
        if (showPlaybackOptions) wideTile("audio-options-panel") {
            WorkspacePanel(Modifier.testTag("audio_play_options_panel")) {
                val sleep by vm.sleepRemaining.collectAsState()
                StudioChipSelector("Sleep timer" + if (sleep > 0) " · " + formatDuration(sleep * 1000) else "",
                    listOf(0, 15, 30, 60, 120), if (sleep == 0L) 0 else ((sleep + 59) / 60).toInt(),
                    { if (it == 0) "Off" else "$it min" }) { vm.setSleepTimer(it) }
                StudioChipSelector("Track transition (fade, no overlap)", listOf(0, 1000, 2000, 3000, 5000),
                    playback.transitionFadeMs, { if (it == 0) "Off" else "${it / 1000}s" }, vm.playbackController::setTransitionFade)
            }
        }
        if (playback.importTotal > 0) wideTile("audio-import-progress") {
            WorkspacePanel {
                Text("Importing audio: ${playback.importCompleted}/${playback.importTotal}",
                    style = MaterialTheme.typography.labelMedium, color = palette.accent)
                TextButton(onClick = { vm.playbackController.cancelAudioImport() }) { Text("CANCEL IMPORT") }
            }
        }
        playback.errorMessage?.let { message ->
            wideTile("audio-error") { Text(message, color = palette.danger, style = MaterialTheme.typography.bodySmall) }
        }
        wideTile("audio-volume") {
            val track = playback.queue.getOrNull(playback.currentIndex)
            WorkspacePanel(Modifier.testTag("audio_playback_card"), featured = track != null) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    WorkspaceGlyph(StudioIcons.Music)
                    Column(Modifier.weight(1f)) {
                        Text(if (playback.isPlaying) "NOW PLAYING" else "PLAYBACK",
                            color = if (playback.isPlaying) palette.accent else palette.textSecondary,
                            style = MaterialTheme.typography.labelSmall)
                        Text(track?.title ?: "No track selected", color = palette.textPrimary,
                            style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    IconButton(onClick = vm.playbackController::toggleShuffle,
                        modifier = Modifier.semantics { selected = playback.shuffleEnabled }) {
                        Icon(Icons.Default.Shuffle, "Shuffle",
                            tint = if (playback.shuffleEnabled) palette.accent else palette.textSecondary)
                    }
                    IconButton(onClick = vm.playbackController::cycleRepeatMode,
                        modifier = Modifier.semantics { selected = playback.repeatMode != RepeatModeState.OFF }) {
                        Icon(if (playback.repeatMode == RepeatModeState.ONE) Icons.Default.RepeatOne else Icons.Default.Repeat,
                            "Repeat", tint = if (playback.repeatMode != RepeatModeState.OFF) palette.accent else palette.textSecondary)
                    }
                }
                StudioSlider("Volume", playback.volume, 0f, 1f, 1f, step = .05f, showHelpIcon = false,
                    onValueChange = { vm.playbackController.setVolume(it) })
            }
        }
        wideTile("audio-queue-heading") {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) { WorkspaceHeading("PROJECT QUEUE", "Queue is saved per project") }
                TextButton(enabled = playback.queue.isNotEmpty(), onClick = { clearQueue = true }) { Text("CLEAR QUEUE") }
            }
        }
        if (playback.queue.isEmpty()) wideTile("audio-queue-empty") {
            WorkspacePanel {
                Text("No audio tracks imported yet. Tap IMPORT AUDIO to load MP3, WAV, FLAC, AAC, or OGG files.",
                    style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
            }
        }
        itemsIndexed(playback.queue, key = { _, t -> "track-${t.id}" },
            span = { index, _ -> GridItemSpan(if (index == playback.currentIndex) maxLineSpan else minOf(2, maxLineSpan)) }
        ) { idx, track ->
            val current = idx == playback.currentIndex
            val playing = current && playback.isPlaying
            var trackMenuOpen by remember(track.id) { mutableStateOf(false) }
            val playTrack: () -> Unit = {
                if (current) vm.playbackController.togglePlayPause() else vm.playbackController.playIndex(idx)
            }
            WorkspacePanel(selected = current, onClick = playTrack) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = playTrack) {
                        Icon(if (playing) Icons.Default.Pause else Icons.Default.PlayArrow,
                            if (playing) "Pause track" else "Play track",
                            tint = if (current) palette.accent else palette.textSecondary)
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(track.title, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary,
                            maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(listOfNotNull(track.artist.takeIf { it.isNotBlank() }, formatDuration(track.durationMs)).joinToString(" · "),
                            style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis,
                            color = if (current) palette.accent else palette.textSecondary)
                    }
                    Box {
                        IconButton(onClick = { trackMenuOpen = true }) {
                            Icon(Icons.Default.MoreVert, "Track actions", tint = palette.textSecondary,
                                modifier = Modifier.size(18.dp))
                        }
                        androidx.compose.material3.DropdownMenu(expanded = trackMenuOpen, onDismissRequest = { trackMenuOpen = false }) {
                            androidx.compose.material3.DropdownMenuItem(
                                text = { Text("Move track up") }, enabled = idx > 0, onClick = {
                                    trackMenuOpen = false; vm.playbackController.moveQueueItem(idx, idx - 1)
                                })
                            androidx.compose.material3.DropdownMenuItem(
                                text = { Text("Move track down") }, enabled = idx < playback.queue.lastIndex, onClick = {
                                    trackMenuOpen = false; vm.playbackController.moveQueueItem(idx, idx + 1)
                                })
                            androidx.compose.material3.DropdownMenuItem(
                                text = { Text("Remove from queue", color = palette.danger) }, onClick = {
                                    trackMenuOpen = false; vm.playbackController.removeFromQueue(idx)
                                })
                        }
                    }
                }
            }
        }
    }
}

@UnstableApi
@Composable
fun ExportScreen(
    vm: StudioViewModel,
    uiState: StudioUiState,
    playback: PlaybackUiState,
    exportState: ExportProgress,
    onPickExportUri: (String) -> Unit
) {
    val palette = LocalVexoPalette.current
    val exp = uiState.project.exportSettings
    var filename by androidx.compose.runtime.saveable.rememberSaveable(uiState.project.id){mutableStateOf(exp.outputFileName.ifBlank{com.vexo.studio.export.ExportFileName.defaultName()})}
    var autoName by androidx.compose.runtime.saveable.rememberSaveable(uiState.project.id){mutableStateOf(exp.outputFileName.isBlank())}
    val safeFilename=com.vexo.studio.export.ExportFileName.normalize(filename)
    androidx.compose.runtime.LaunchedEffect(exportState.publishedUri){
        if(exportState.publishedUri!=null&&autoName)filename=com.vexo.studio.export.ExportFileName.defaultName()
    }
    val trackDurMs = playback.durationMs.coerceAtLeast(1000L)
    // Recompute only when encoder-relevant settings change, off the UI thread.
    val capabilityState=remember(exp.aspectRatio,exp.adaptiveVideoBitrate,exp.videoBitrateMbps,exp.useHevcIfSupported,exp.hardwareOnly,exp.bitrateMode,exp.keyframeIntervalSec){
        mutableStateOf<Map<VideoResolution,List<com.vexo.studio.export.DeviceExportCapabilities.Choice>>?>(null)
    }
    androidx.compose.runtime.LaunchedEffect(capabilityState){
        capabilityState.value=kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO){
            com.vexo.studio.export.DeviceExportCapabilities.matrix(exp)
        }
    }
    val capabilities=capabilityState.value
    val resolutions=VideoResolution.entries.filter{capabilities?.get(it).orEmpty().isNotEmpty()}
    val rates=capabilities?.get(exp.resolution).orEmpty()
    val currentChoice=rates.firstOrNull{it.fps==exp.fps}
    val canExport=currentChoice!=null
    val dimensions=com.vexo.studio.export.ExportEncoderPolicy.dimensions(exp.aspectRatio.widthRatio,exp.aspectRatio.heightRatio,exp.resolution.shortSide)

    var selectedPanel by rememberSaveable(uiState.project.id) { mutableStateOf<String?>(null) }
    val panels = listOf(
        Triple("VIDEO FORMAT", exp.aspectRatio.label, StudioIcons.Grid),
        Triple("ENCODING & QUALITY", "Video and audio bitrate", StudioIcons.Sliders),
        Triple("TRIM & DURATION", if (playback.durationMs > 0) formatDuration(playback.durationMs) else "No audio loaded", StudioIcons.Music),
        Triple("SAVE LOCATION", if (exp.customOutputUri == null) "Movies/Auralis" else "Custom file", StudioIcons.Folder)
    )
    WorkspaceGrid {
        wideTile("export-heading") {
            WorkspaceHeading("EXPORT VIDEO", "Create a video from the current project")
        }
        wideTile("export-summary") {
            ExportPanel("OUTPUT SUMMARY") {
                Text("MP4 VIDEO / AAC AUDIO", style=MaterialTheme.typography.labelMedium,color=palette.accent)
                Text(currentChoice?.let{"${it.codec} · ${if(it.hardware) "Hardware" else "Software"} · %.1f Mbps".format(it.bitrate/1_000_000.0)}?:"Checking / select supported quality",style=MaterialTheme.typography.labelSmall,color=palette.textSecondary)
            }
        }
        item("export-resolution") { ExportMetric("RESOLUTION", "${dimensions.first} × ${dimensions.second}", Modifier.fillMaxWidth()) }
        item("export-fps") { ExportMetric("FRAME RATE", "${exp.fps} FPS", Modifier.fillMaxWidth()) }
        wideTile("export-status") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (exportState.isRunning) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(palette.shape)
                            .background(gridTileBrush(palette, selected = true))
                            .border(1.dp, gridTileBorder(palette, selected = true), palette.shape)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "${exportState.statusText} (${(exportState.progress * 100).toInt()}%)",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.accent
                        )
                        LinearProgressIndicator(
                            progress = { exportState.progress },
                            modifier = Modifier.fillMaxWidth().height(6.dp),
                            color = palette.accent,
                            trackColor = palette.border
                        )
                        if (exportState.etaSeconds > 0) {
                            Text("Estimated remaining: ${exportState.etaSeconds}s", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(palette.buttonShape)
                                .border(1.dp, palette.danger, palette.buttonShape)
                                .clickable { vm.cancelVideoExport() }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("CANCEL EXPORT", style = MaterialTheme.typography.labelSmall, color = palette.danger)
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if(canExport)palette.accent else palette.panelElevated,palette.shape)
                            .clickable(enabled=canExport) { vm.startVideoExport(safeFilename) }
                            .padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if(canExport)"START MP4 EXPORT" else if(capabilities==null)"CHECKING ENCODERS" else "SELECT SUPPORTED QUALITY", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = if(canExport)palette.accentOn else palette.textSecondary)
                    }
                }

                exportState.publishedUri?.let { uri ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(palette.shape)
                            .background(gridTileBrush(palette, selected = true))
                            .border(1.dp, gridTileBorder(palette, selected = true), palette.shape)
                            .padding(12.dp)
                    ) {
                        Text("Verified & saved to:\n$uri", style = MaterialTheme.typography.bodySmall, color = palette.accent)
                    }
                }
                exportState.errorMessage?.let { err ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, palette.danger)
                            .background(palette.glassPanel, palette.shape)
                            .padding(12.dp)
                    ) {
                        Text("Export error: $err", style = MaterialTheme.typography.bodySmall, color = palette.danger)
                    }
                }
            }
        }
        wideTile("export-config-heading") { WorkspaceHeading("EXPORT SETTINGS", "Pick a card to edit its options") }
        panels.forEach { (label, detail, icon) ->
            item("export-option-$label") {
                WorkspaceTile(label, detail, icon, selected = selectedPanel == label) {
                    selectedPanel = if (selectedPanel == label) null else label
                }
            }
        }
        selectedPanel?.let { panel ->
            wideTile("export-controls-$panel") {
                ExportPanel(panel) {
                    when (panel) {
                        "VIDEO FORMAT" -> {
                            StudioChipSelector("Aspect Ratio", AspectRatioPreset.entries, exp.aspectRatio, { it.label }) { ratio ->
                                vm.updateExportSettings { it.copy(aspectRatio = ratio) }
                                vm.setAspectRatio(ratio)
                            }
                            if(capabilities==null){
                                Text("CHECKING DEVICE ENCODERS…",style=MaterialTheme.typography.labelSmall,color=palette.textSecondary)
                            }else if(resolutions.isEmpty()){
                                Text("No encoder supports the current ratio and bitrate. Try automatic bitrate or another aspect ratio.",style=MaterialTheme.typography.bodySmall,color=palette.danger)
                            }else{
                                StudioChipSelector("Resolution",resolutions,exp.resolution,{if(it==VideoResolution.QHD_1440)"2K / 1440p" else it.label}){res->
                                    val supportedRates=capabilities[res].orEmpty().map{it.fps}
                                    val fps=com.vexo.studio.export.ExportEncoderPolicy.preferredRate(supportedRates,exp.fps)
                                    if(fps!=null)vm.updateExportSettings{it.copy(resolution=res,fps=fps)}
                                }
                                if(rates.isNotEmpty())StudioChipSelector("Frame Rate",rates.map{it.fps},exp.fps,{"$it FPS"}){fps->
                                    vm.updateExportSettings{it.copy(fps=fps)}
                                }
                                if(currentChoice!=null)Text("${dimensions.first} × ${dimensions.second} · ${exp.fps} FPS · ${currentChoice.codec}",color=palette.accent,style=MaterialTheme.typography.labelMedium)
                                else Text("Saved export quality is unsupported. Select an available resolution and frame rate.",color=palette.danger,style=MaterialTheme.typography.bodySmall)
                                Text("Only device-reported supported options are shown. Changing resolution may select the nearest supported FPS.",style=MaterialTheme.typography.labelSmall,color=palette.textSecondary)
                            }
                        }
                        "ENCODING & QUALITY" -> {
                            StudioToggleRow("Automatic video bitrate",exp.adaptiveVideoBitrate){v->vm.updateExportSettings{it.copy(adaptiveVideoBitrate=v)}}
                            if(!exp.adaptiveVideoBitrate)StudioSlider(
                                label = "Video Bitrate",
                                value = exp.videoBitrateMbps.toFloat(),
                                min = 2f,
                                max = 80f,
                                defaultValue = 12f,
                                units = "Mbps",
                                step = 1f,
                                onValueChange = { v -> vm.updateExportSettings { it.copy(videoBitrateMbps = v.toInt()) } }
                            )

                            StudioToggleRow("Prefer HEVC (H.265)",exp.useHevcIfSupported){v->vm.updateExportSettings{it.copy(useHevcIfSupported=v)}}
                            StudioToggleRow("Hardware encoder only",exp.hardwareOnly){v->vm.updateExportSettings{it.copy(hardwareOnly=v)}}
                            StudioChipSelector("Bitrate Mode",com.vexo.studio.model.ExportBitrateMode.entries,exp.bitrateMode,{it.name}){v->vm.updateExportSettings{it.copy(bitrateMode=v)}}
                            StudioChipSelector("Keyframe Interval",listOf(1,2,3,4,5),exp.keyframeIntervalSec,{"$it s"}){v->vm.updateExportSettings{it.copy(keyframeIntervalSec=v)}}
                            Text("Explicit VBR or CBR is available only for matching device encoders. Auto leaves rate control to the codec.",style=MaterialTheme.typography.labelSmall,color=palette.textSecondary)
                            val heavySurface=dimensions.first.toLong()*dimensions.second>1920L*1080||exp.fps>=50
                            if(!heavySurface)StudioToggleRow("Smooth edges (GPU MSAA)",exp.smoothEdges){v->vm.updateExportSettings{it.copy(smoothEdges=v)}}
                            else Text("High-quality export: surface MSAA disabled to reduce GPU memory. Composition effects remain enabled.",style=MaterialTheme.typography.labelSmall,color=palette.textSecondary)
                            StudioToggleRow("Smooth composition edges",exp.offscreenSmoothEdges){v->vm.updateExportSettings{it.copy(offscreenSmoothEdges=v)}}
                            StudioToggleRow("High resolution image textures",exp.highResolutionTextures){v->vm.updateExportSettings{it.copy(highResolutionTextures=v)}}
                            Text("H.264 and HEVC are tried in preference order, with hardware encoders prioritized. HEVC can be used as a fallback when H.264 is unavailable.",style=MaterialTheme.typography.labelSmall,color=palette.textSecondary)
                            val estimatedMs=(if(exp.trimEndMs>exp.trimStartMs)minOf(trackDurMs,exp.trimEndMs) else trackDurMs)-exp.trimStartMs
                            val targetBitrate=com.vexo.studio.export.ExportEncoderPolicy.targetBitrate(exp)
                            if(exp.adaptiveVideoBitrate)Text("Automatic target: %.1f Mbps · adjusted to codec limits".format(targetBitrate/1_000_000.0),style=MaterialTheme.typography.labelSmall,color=palette.textSecondary)
                            val estimatedBytes=com.vexo.studio.export.ExportBudget.encodedBytes(estimatedMs.coerceAtLeast(0L)*1000L,currentChoice?.bitrate?:targetBitrate,exp.audioBitrateKbps*1000)
                            Text("Estimated output: %.1f MB".format(estimatedBytes/1_000_000.0),style=MaterialTheme.typography.labelMedium,color=palette.accent)
                            StudioChipSelector("AAC Audio Bitrate", listOf(96,128,192,256,320), exp.audioBitrateKbps, { "$it kbps" }) { v -> vm.updateExportSettings { it.copy(audioBitrateKbps=v) } }
                            Text("Video + AAC · Encoder capability and temporary storage are checked before rendering.", style=MaterialTheme.typography.bodySmall, color=palette.textSecondary)
                        }
                        "TRIM & DURATION" -> {
                            if (playback.durationMs <= 0L) Text("Import audio to trim the video to your track.", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                            if (playback.durationMs > 0L) {
                                StudioSlider(
                                    label = "Trim Start",
                                    value = exp.trimStartMs.toFloat(),
                                    min = 0f,
                                    max = trackDurMs.toFloat(),
                                    defaultValue = 0f,
                                    units = "ms",
                                    step = 500f,
                                    onValueChange = { v -> vm.updateExportSettings { it.copy(trimStartMs = v.toLong()) } }
                                )
                                StudioSlider(
                                    label = "Trim End (0 = Full)",
                                    value = exp.trimEndMs.toFloat(),
                                    min = 0f,
                                    max = trackDurMs.toFloat(),
                                    defaultValue = 0f,
                                    units = "ms",
                                    step = 500f,
                                    onValueChange = { v -> vm.updateExportSettings { it.copy(trimEndMs = v.toLong()) } }
                                )
                            }
                        }
                        "SAVE LOCATION" -> {
                            OutlinedTextField(value=filename,onValueChange={filename=it.take(180);autoName=false},enabled=!exportState.isRunning&&exp.customOutputUri==null,singleLine=true,label={Text("VIDEO FILE NAME")},modifier=Modifier.fillMaxWidth())
                            Text(if(exp.customOutputUri==null)"SAVE AS: $safeFilename" else "The selected document name is used. Reset location to edit.",style=MaterialTheme.typography.labelSmall,color=palette.textSecondary)
                            TextButton(enabled=!exportState.isRunning&&exp.customOutputUri==null,onClick={filename=com.vexo.studio.export.ExportFileName.defaultName();autoName=true}){Text("AUTO DATE / TIME NAME")}
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .border(1.dp, palette.border, palette.shape)
                                        .background(palette.glassPanel, palette.shape)
                                        .clickable(enabled=!exportState.isRunning){onPickExportUri(safeFilename)}
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        if (exp.customOutputUri == null) "DEST: MOVIES/AURALIS" else "CUSTOM FILE SET",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.textPrimary
                                    )
                                }
                                if (exp.customOutputUri != null) {
                                    Box(
                                        modifier = Modifier
                                            .border(1.dp, palette.border, palette.shape)
                                            .background(palette.glassPanel, palette.shape)
                                            .clickable { vm.updateExportSettings { it.copy(customOutputUri = null) } }
                                            .padding(horizontal = 12.dp, vertical = 10.dp)
                                    ) {
                                        Text("RESET", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Width follows the measured workspace, not the device or orientation label. */
@Composable
private fun WorkspaceGrid(modifier: Modifier = Modifier, content: LazyGridScope.() -> Unit) {
    val readableTileWidth = 154.dp * LocalDensity.current.fontScale.coerceAtLeast(1f)
    LazyVerticalGrid(
        columns = GridCells.Adaptive(readableTileWidth),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = content
    )
}

private fun LazyGridScope.wideTile(key: String, content: @Composable () -> Unit) {
    item(key = key, span = { GridItemSpan(maxLineSpan) }) { content() }
}

@Composable
private fun WorkspaceHeading(title: String, subtitle: String) {
    val palette = LocalVexoPalette.current
    Column(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
    }
}

@Composable
private fun WorkspaceGlyph(icon: ImageVector) {
    val palette = LocalVexoPalette.current
    Box(Modifier.size(32.dp).clip(palette.buttonShape).background(palette.accent.copy(alpha = .15f)),
        contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = palette.accent, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun WorkspacePanel(
    modifier: Modifier = Modifier,
    featured: Boolean = false,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val palette = LocalVexoPalette.current
    val action = if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier
    Column(
        modifier.fillMaxWidth().clip(palette.shape)
            .background(gridTileBrush(palette, featured = featured, selected = selected))
            .border(1.dp, gridTileBorder(palette, featured = featured, selected = selected), palette.shape)
            .then(if (selected) Modifier.semantics { this.selected = true } else Modifier)
            .then(action).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) { content() }
}

@Composable
private fun CompactWorkspaceAction(
    title: String,
    detail: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    featured: Boolean = false,
    selected: Boolean = false,
    onClick: () -> Unit
) {
    val palette = LocalVexoPalette.current
    WorkspacePanel(modifier.heightIn(min = 60.dp), featured = featured, selected = selected, onClick = onClick) {
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
            WorkspaceGlyph(icon)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.labelMedium, color = palette.textPrimary,
                    maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(detail, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun WorkspaceTile(
    title: String,
    details: String,
    icon: ImageVector,
    featured: Boolean = false,
    selected: Boolean = false,
    onClick: () -> Unit
) {
    val palette = LocalVexoPalette.current
    WorkspacePanel(Modifier.heightIn(min = if (featured) 64.dp else 100.dp),
        featured = featured, selected = selected, onClick = onClick) {
        if (featured) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                WorkspaceGlyph(icon)
                Column(Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                    Text(details, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                }
            }
        } else {
            WorkspaceGlyph(icon)
            Text(title, style = MaterialTheme.typography.labelMedium, color = palette.textPrimary,
                maxLines = 2, minLines = 2, overflow = TextOverflow.Ellipsis)
            Text(details, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary,
                maxLines = 2, minLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@UnstableApi
@Composable
fun SettingsScreen(
    vm: StudioViewModel,
    settings: AppSettings
) {
    val palette = LocalVexoPalette.current
    var sectionName by rememberSaveable { mutableStateOf<String?>(null) }
    val section = StudioSettingsSection.entries.firstOrNull { it.name == sectionName }
    BackHandler(section != null) { sectionName = null }

    key(section) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (section == null) {
                Text("Settings", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                UserProfilePanel(vm, settings)
                SettingsDashboard(settings) { sectionName = it.name }
                DeveloperPanel()
            } else {
                TextButton(onClick = { sectionName = null }) { Text("ALL SETTINGS") }
                Text(section.title, style = MaterialTheme.typography.headlineSmall, color = palette.textPrimary)
                Text(section.detail(settings), style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                if (section == StudioSettingsSection.APPEARANCE) {
                    AppearanceSettings(vm, settings)
                } else Column(
                    Modifier.fillMaxWidth().clip(palette.shape).background(palette.glassPanel)
                        .border(1.dp, palette.border, palette.shape).padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    when (section) {
                        StudioSettingsSection.WALLPAPER -> WallpaperSettings(vm, settings)
                        StudioSettingsSection.APPEARANCE -> Unit
                        StudioSettingsSection.EDITOR -> EditorPerformanceSettings(vm, settings)
                        StudioSettingsSection.AUDIO -> AudioAnalysisSettings(vm, settings)
                        StudioSettingsSection.DIAGNOSTICS -> LocalCrashPanel()
                        StudioSettingsSection.ABOUT -> AboutVexoPanel()
                    }
                }
            }
        }
    }
}

private enum class StudioSettingsSection(val title: String, val icon: ImageVector, val featured: Boolean) {
    APPEARANCE("Appearance", StudioIcons.Settings, true),
    WALLPAPER("Custom wallpaper", StudioIcons.Image, false),
    EDITOR("Editor & performance", StudioIcons.Sliders, true),
    AUDIO("Audio analysis", StudioIcons.Music, false),
    DIAGNOSTICS("Local crash diagnostics", StudioIcons.Folder, false),
    ABOUT("About Auralis", StudioIcons.Grid, false);

    fun detail(settings: AppSettings): String = when (this) {
        APPEARANCE -> "${settings.themePreset.label} · Colors, gradients, corners and controls"
        WALLPAPER -> if (settings.wallpaperUri.isBlank()) "Choose a workspace backdrop" else "Wallpaper enabled"
        EDITOR -> "${settings.previewFps} FPS · Preview area and render quality"
        AUDIO -> "FFT ${settings.defaultFftSize} · Default response"
        DIAGNOSTICS -> "Error reports stored on this device"
        ABOUT -> "Version " + com.vexo.studio.BuildConfig.VERSION_NAME + " · File formats and app info"
    }
}

@Composable
private fun SettingsDashboard(settings: AppSettings, onOpen: (StudioSettingsSection) -> Unit) {
    val palette = LocalVexoPalette.current
    val fontScale = LocalDensity.current.fontScale
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val columns = LibraryWorkspaceGrid.settingsColumns(maxWidth.value, fontScale)
        val tiles = StudioSettingsSection.entries
        // On compact dashboards the short cards share rows; on wide layouts
        // each featured card sits alongside the directly related shorter card.
        val order = if (columns == 2) listOf(tiles[0], tiles[2], tiles[1], tiles[3], tiles[4], tiles[5]) else tiles.toList()
        val rows = remember(columns) { LibraryWorkspaceGrid.settingsRows(order, columns) { it.featured } }
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (row in rows) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (tile in row) {
                        val width = LibraryWorkspaceGrid.settingsSpan(columns, tile.featured)
                        Column(
                            Modifier.weight(width.toFloat()).heightIn(min = if (tile.featured) 106.dp else 98.dp)
                                .then(if (tile == StudioSettingsSection.APPEARANCE) Modifier.testTag("appearance_category") else Modifier)
                                .clip(palette.shape)
                                .background(gridTileBrush(palette, featured = tile.featured))
                                .border(1.dp, gridTileBorder(palette, featured = tile.featured), palette.shape)
                                .clickable(role = Role.Button, onClickLabel = "Open settings category") { onOpen(tile) }
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                Modifier.size(if (tile.featured) 35.dp else 28.dp)
                                    .clip(palette.buttonShape).background(palette.accent.copy(alpha = .13f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(tile.icon, contentDescription = null, tint = gridTileInk(palette),
                                    modifier = Modifier.size(if (tile.featured) 20.dp else 16.dp))
                            }
                            Text(tile.title, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                            Text(tile.detail(settings), style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                        }
                    }
                    val unused = columns - row.sumOf { LibraryWorkspaceGrid.settingsSpan(columns, it.featured) }
                    if (unused > 0) Spacer(Modifier.weight(unused.toFloat()))
                }
            }
        }
    }
}

@UnstableApi
@Composable
private fun EditorPerformanceSettings(vm: StudioViewModel, settings: AppSettings) {
    StudioToggleRow("Portrait overlay workspace", settings.portraitOverlay) { value -> vm.updateSettings { it.copy(portraitOverlay = value) } }
    StudioSlider("Preview area", settings.previewShare * 100f, 30f, 65f, AppSettings.DEFAULT_PREVIEW_SHARE * 100f, "%", 1f, onValueChange = { value -> vm.updateSettings { it.copy(previewShare = value / 100f) } })
    StudioChipSelector("Preview FPS limit", listOf(15, 24, 30, 60), settings.previewFps, { "$it FPS" }) { fps -> vm.updateSettings { it.copy(previewFps = fps) } }
    StudioChipSelector("Preview render quality",listOf(.5f,.75f,1f),settings.previewScale,{"${(it*100).toInt()}%"}){v->vm.updateSettings{it.copy(previewScale=v)}}
    StudioToggleRow("Adaptive preview quality",settings.adaptivePreview){v->vm.updateSettings{it.copy(adaptivePreview=v)}}
    StudioToggleRow("Live preview diagnostics",settings.showPreviewDiagnostics){v->vm.updateSettings{it.copy(showPreviewDiagnostics=v)}}
    Text("Reports measured render callbacks, CPU submission time and estimated texture/FBO allocation. Not total GPU memory or GPU execution time.",style=MaterialTheme.typography.labelSmall)
    Text("Lower preview resolution reduces GPU load. MP4 export resolution stays unchanged.",style=MaterialTheme.typography.labelSmall)
    TextButton(onClick = {
        vm.updateSettings { current ->
            current.copy(
                themePreset = ThemePreset.LIME_STUDIO,
                customAccentArgb = 0xFFA1E9D5.toInt(),
                glassEnabled = false,
                glassOpacity = 1f,
                backdropBlurDp = 36f,
                cornerRadiusDp = 12f,
                separateCornerRadii = false,
                cardRadiusDp = 12f,
                buttonRadiusDp = 12f,
                dialogRadiusDp = 20f,
                navigationRadiusDp = 32f,
                playerRadiusDp = 16f,
                controlScale = 1f,
                uiTextScale = 1f,
                uppercaseInterfaceText = false,
                previewFps = 30,
                previewScale = 1f,
                adaptivePreview = false,
                showPreviewDiagnostics = false,
                previewShare = AppSettings.DEFAULT_PREVIEW_SHARE,
                portraitOverlay = false,
                gridGradientEnabled = true,
                gridGradientStrength = AppSettings.DEFAULT_GRID_GRADIENT,
                gridGradientDirection = GridGradientDirection.DIAGONAL
            )
        }
    }) { Text("RESET INTERFACE SETTINGS") }
}

@UnstableApi
@Composable
private fun AudioAnalysisSettings(vm: StudioViewModel, settings: AppSettings) {
    StudioChipSelector("Default FFT Size", listOf(256, 512, 1024, 2048, 4096), settings.defaultFftSize, { "$it" }) { sz ->
        vm.updateSettings { it.copy(defaultFftSize = sz) }
    }
    StudioChipSelector("Default Hop Size", listOf(128, 256, 512, 1024), settings.defaultHopSize, { "$it" }) { hop ->
        vm.updateSettings { it.copy(defaultHopSize = hop) }
    }
    StudioChipSelector("Pause Behavior", PauseBehavior.entries, settings.pauseBehavior, { it.label }) { pb ->
        vm.updateSettings { it.copy(pauseBehavior = pb) }
    }
    StudioToggleRow("Show Property Help Icons", settings.showPropertyHelpHints) { show ->
        vm.updateSettings { it.copy(showPropertyHelpHints = show) }
    }
}

@Composable
private fun LocalCrashPanel(){
    val context=androidx.compose.ui.platform.LocalContext.current
    var report by androidx.compose.runtime.remember{androidx.compose.runtime.mutableStateOf(com.vexo.studio.data.LocalCrashReport.read(context))}
    Text("Fatal error summaries are stored locally. No automatic upload.",style=MaterialTheme.typography.labelSmall)
    if(report.isEmpty())Text("No saved fatal error report.",style=MaterialTheme.typography.bodySmall)
    else{
        Text(report,style=MaterialTheme.typography.bodySmall)
        Row{
            TextButton(onClick={
                val clipboard=context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Auralis crash report",report))
            }){Text("COPY")}
            TextButton(onClick={com.vexo.studio.data.LocalCrashReport.clear(context);report=""}){Text("CLEAR")}
        }
    }
}


@Composable
private fun ExportPanel(title:String,content:@Composable ()->Unit){
    val p=LocalVexoPalette.current
    WorkspacePanel(featured = true) {
        Text(title, style = MaterialTheme.typography.labelMedium, color = p.accent)
        content()
    }
}
@Composable
private fun ExportMetric(label:String,value:String,modifier:Modifier){
    val p=LocalVexoPalette.current
    WorkspacePanel(modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = p.textSecondary)
        Text(value, style = MaterialTheme.typography.titleMedium, color = p.textPrimary, maxLines = 2)
    }
}
@UnstableApi
@Composable
private fun WallpaperSettings(vm:StudioViewModel,settings:AppSettings){
    val p=LocalVexoPalette.current
    val picker=androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.OpenDocument()){uri->if(uri!=null)vm.setWallpaper(uri)}
    Text(if(settings.wallpaperUri.isBlank())"No custom wallpaper" else "Custom wallpaper active",style=MaterialTheme.typography.bodySmall,color=p.textSecondary)
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
        TextButton(onClick={picker.launch(arrayOf("image/*"))}){Text("CHOOSE IMAGE")}
        TextButton(enabled=settings.wallpaperUri.isNotBlank(),onClick={vm.updateSettings{it.copy(wallpaperUri="")}}){Text("REMOVE")}
    }
    StudioSlider("Wallpaper blur",settings.wallpaperBlurDp,0f,48f,16f,"dp",1f,onValueChange={v->vm.updateSettings{it.copy(wallpaperBlurDp=v)}})
    StudioSlider("Wallpaper dim",settings.wallpaperDim*100f,25f,95f,72f,"%",1f,onValueChange={v->vm.updateSettings{it.copy(wallpaperDim=v/100f)}})
    Text("Wallpaper affects the interface only, never the exported video.",style=MaterialTheme.typography.labelSmall,color=p.textSecondary)
}
@Composable
private fun DeveloperPanel(){
    val p=LocalVexoPalette.current
    val links=androidx.compose.ui.platform.LocalUriHandler.current
    ExportPanel("DEVELOPER"){
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){
            Box(Modifier.size(52.dp).background(p.accent,p.shape),contentAlignment=Alignment.Center){Text("J",style=MaterialTheme.typography.headlineMedium,color=p.accentOn)}
            Column(Modifier.weight(1f)){
                Text("jhaa2k",style=MaterialTheme.typography.titleLarge,color=p.textPrimary)
                Text("AURALIS STUDIO · v"+com.vexo.studio.BuildConfig.VERSION_NAME,style=MaterialTheme.typography.labelSmall,color=p.textSecondary)
            }
        }
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)){
            TextButton(onClick={links.openUri("https://github.com/jhaa2k")}){Text("PROFILE")}
            TextButton(onClick={links.openUri("https://github.com/jhaa2k/auralis-android")}){Text("REPOSITORY")}
        }
        TextButton(onClick={links.openUri("https://github.com/jhaa2k/auralis-android/releases")}){Text("LATEST APP / RELEASES")}
    }
}

@Composable
private fun AboutVexoPanel(){
    val p=LocalVexoPalette.current
    Column(Modifier.fillMaxWidth().padding(8.dp),verticalArrangement=Arrangement.spacedBy(6.dp)){
        Text("AURALIS STUDIO",style=MaterialTheme.typography.titleMedium,color=p.accent)
        Text("Version "+com.vexo.studio.BuildConfig.VERSION_NAME+" · Android 7+",style=MaterialTheme.typography.labelSmall,color=p.textSecondary)
        Text("Native audio visualization studio for creating music-reactive videos, editing compositions, layers and effects, managing local audio, and exporting MP4.",style=MaterialTheme.typography.bodySmall,color=p.textPrimary)
        Text("Projects, presets, creator profile and settings are stored locally. Export resolution and frame rate depend on device encoder capabilities. Artwork and UI backdrop are separate from exported scenes.",style=MaterialTheme.typography.bodySmall,color=p.textSecondary)
        Text("Native .vexo projects and .vex presets include the scene and linked local media. Older VIXO files and supported Avee files remain importable.",style=MaterialTheme.typography.bodySmall,color=p.textSecondary)
        Text("Built with Kotlin, Jetpack Compose, Media3 and OpenGL ES.",style=MaterialTheme.typography.labelSmall,color=p.textSecondary)
    }
}
