package com.vexo.studio.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.media3.common.util.UnstableApi
import com.vexo.studio.export.DeviceExportCapabilities
import com.vexo.studio.export.ExportFileName
import com.vexo.studio.export.ExportProgress
import com.vexo.studio.model.*
import com.vexo.studio.playback.PlaybackUiState
import com.vexo.studio.ui.StudioUiState
import com.vexo.studio.ui.StudioViewModel
import com.vexo.studio.ui.components.StudioSlider
import com.vexo.studio.ui.theme.LocalVexoPalette
import com.vexo.studio.ui.theme.usesPaper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

@UnstableApi
@Composable
internal fun DeskPreferences(vm: StudioViewModel, state: StudioUiState, settings: AppSettings) {
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        PageChapter("01", "Appearance")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SessionThemeCard("Mist", settings.usesPaper(), Color(0xFFEDF3F1), Color(0xFF006254), Modifier.weight(1f)) {
                vm.updateSettings { it.copy(themePreset = ThemePreset.CLEAN_LIGHT) }
            }
            SessionThemeCard("Night", !settings.usesPaper(), Color(0xFF101716), Color(0xFF77E2C6), Modifier.weight(1f)) {
                vm.updateSettings { it.copy(themePreset = ThemePreset.MONOCHROME_DARK) }
            }
        }
        Text("Accent", style = MaterialTheme.typography.bodySmall)
        val accents = listOf("Studio" to null, "Sky" to 0xFF1476B0.toInt(),
            "Mulberry" to 0xFF8B3581.toInt(), "Moss" to 0xFF416738.toInt())
        val activeAccent = if (settings.customAccentAllThemes) accents.firstOrNull { it.second == settings.customAccentArgb } else accents.first()
        OptionStrip(accents, activeAccent ?: ("Custom" to settings.customAccentArgb), { it.first }) { (_, argb) ->
            vm.updateSettings { it.copy(customAccentAllThemes = argb != null, customAccentArgb = argb ?: it.customAccentArgb) }
        }
        Text("Poppins · interface size", style = MaterialTheme.typography.bodySmall)
        OptionStrip(listOf(.9f, 1f, 1.1f, 1.2f), settings.uiTextScale, { "${(it * 100).roundToInt()}%" }) { scale ->
            vm.updateSettings { it.copy(uiTextScale = scale) }
        }
        PageChapter("02", "Preview")
        Text("Target frame rate", style = MaterialTheme.typography.bodySmall)
        OptionStrip(listOf(15, 24, 30, 60), settings.previewFps, { "$it fps" }) { value ->
            vm.updateSettings { it.copy(previewFps = value) }
        }
        Text("Render scale", style = MaterialTheme.typography.bodySmall)
        OptionStrip(listOf(.41f, .75f, 1f), settings.previewScale, { "${(it * 100).roundToInt()}%" }) { value ->
            vm.updateSettings { it.copy(previewScale = value) }
        }
        PageSwitch("Adaptive quality", settings.adaptivePreview) { value -> vm.updateSettings { it.copy(adaptivePreview = value) } }
        PageSwitch("Performance readout", settings.showPreviewDiagnostics) { value -> vm.updateSettings { it.copy(showPreviewDiagnostics = value) } }
        PageSwitch("Freeze frame when paused", settings.pauseBehavior == PauseBehavior.FREEZE) { value ->
            vm.updateSettings { it.copy(pauseBehavior = if (value) PauseBehavior.FREEZE else PauseBehavior.DECAY) }
        }
        PageChapter("03", "Editing")
        PageSwitch("Safe-area guides", state.project.canvas.showSafeAreaGuides) { vm.toggleSafeAreaGuides() }
        PageSwitch("Property hints", settings.showPropertyHelpHints) { value -> vm.updateSettings { it.copy(showPropertyHelpHints = value) } }
        Spacer(Modifier.height(6.dp))
    }
}

@Composable
private fun SessionThemeCard(
    name: String, selected: Boolean, previewBg: Color, previewAccent: Color,
    modifier: Modifier = Modifier, select: () -> Unit,
) {
    val p = LocalVexoPalette.current
    Surface(onClick = select, modifier = modifier, color = p.panel,
        shape = RoundedCornerShape(11.dp),
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) p.accent else p.border)) {
        Column(Modifier.padding(7.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(Modifier.fillMaxWidth().height(28.dp).clip(RoundedCornerShape(7.dp)).background(previewBg)
                .padding(5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(Modifier.size(13.dp).background(previewAccent, RoundedCornerShape(3.dp)))
                Box(Modifier.width(23.dp).height(4.dp).background(previewAccent.copy(alpha = .6f), RoundedCornerShape(3.dp)))
            }
            Text(if (selected) "$name · active" else name, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@UnstableApi
@Composable
internal fun DeskSoundRoom(vm: StudioViewModel) {
    val p = LocalVexoPalette.current
    val effects = vm.playbackController.soundEffects
    val fx by effects.state.collectAsState()
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text("Sound Studio", style = MaterialTheme.typography.titleLarge)
        PageSwitch("Process playback audio", fx.enabled, effects::enable)
        PageChapter("01", "Equalizer")
        if (fx.bands.isEmpty()) Text("Device EQ is unavailable. Load and play a track to open an audio session.", color = p.textSecondary)
        if (fx.presets.isNotEmpty()) OptionStrip(fx.presets.indices.toList(), fx.preset, { fx.presets[it] }, choose = effects::preset)
        fx.bands.forEach { band ->
            StudioSlider("${band.hz} Hz", band.level / 100f, fx.minLevel / 100f, fx.maxLevel / 100f, 0f, "dB", .1f,
                onValueChange = { effects.band(band.index, (it * 100).roundToInt()) })
        }
        PageChapter("02", "Room")
        if (fx.reverbSupported) {
            val rooms = listOf("Dry", "Small room", "Medium room", "Large room", "Medium hall", "Large hall", "Plate")
            OptionStrip(rooms.indices.toList(), fx.reverb, { rooms[it] }, choose = effects::reverb)
        } else Text("Reverb is unavailable for this session.", color = p.textSecondary)
        if (fx.bassSupported) StudioSlider("Bass boost", fx.bass / 10f, 0f, 100f, 0f, "%", 1f,
            onValueChange = { effects.bass((it * 10).roundToInt()) })
        if (fx.virtualSupported) StudioSlider("Virtualizer", fx.virtual / 10f, 0f, 100f, 0f, "%", 1f,
            onValueChange = { effects.virtual((it * 10).roundToInt()) })
        fx.message?.let { Text(it, color = p.danger) }
        Text("Effects change what you hear. MP4 exports keep the original audio.", style = MaterialTheme.typography.bodySmall, color = p.textSecondary)
    }
}

@UnstableApi
@Composable
internal fun DeskOutput(vm: StudioViewModel, state: StudioUiState, playback: PlaybackUiState,
                        export: ExportProgress, pickDestination: () -> Unit) {
    val p = LocalVexoPalette.current
    val exp = state.project.exportSettings
    var tuning by rememberSaveable { mutableStateOf(false) }
    var name by rememberSaveable(state.project.id) { mutableStateOf(exp.outputFileName) }
    val options by produceState<Map<VideoResolution, List<DeviceExportCapabilities.Choice>>?>(null,
        exp.aspectRatio, exp.adaptiveVideoBitrate, exp.videoBitrateMbps, exp.useHevcIfSupported,
        exp.hardwareOnly, exp.bitrateMode, exp.keyframeIntervalSec) {
        value = null
        value = withContext(Dispatchers.IO) { DeviceExportCapabilities.matrix(exp) }
    }
    val resolutions = VideoResolution.entries.filter { options?.get(it).orEmpty().isNotEmpty() }
    val fpsList = options?.get(exp.resolution).orEmpty().map { it.fps }.distinct()
    val ready = exp.fps in fpsList && playback.queue.isNotEmpty()
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Text("MP4 / AAC  ·  ${state.project.canvas.aspectRatio.label}", style = MaterialTheme.typography.titleMedium)
        if (options == null) Text("Checking video formats supported on this device…", style = MaterialTheme.typography.bodySmall)
        OptionStrip(resolutions, exp.resolution, { it.label }, enabled = !export.isRunning) { resolution ->
            val rates = options?.get(resolution).orEmpty().map { it.fps }
            vm.updateExportSettings { it.copy(resolution = resolution, fps = if (it.fps in rates) it.fps else rates.minByOrNull { fps -> kotlin.math.abs(fps - 30) } ?: 30) }
        }
        OptionStrip(fpsList, exp.fps, { "$it fps" }, enabled = !export.isRunning) { value ->
            vm.updateExportSettings { it.copy(fps = value) }
        }
        if (export.isRunning) {
            Text(export.statusText)
            LinearProgressIndicator(progress = { export.progress.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
            TextButton(onClick = vm::cancelVideoExport) { Text("Cancel render") }
        } else {
            if (playback.queue.isEmpty()) Text("Add a track in Audio before rendering.", style = MaterialTheme.typography.bodySmall)
            export.errorMessage?.let { Text(it, color = p.danger) }
            if (export.publishedUri != null) Text("Video saved", color = p.accent)
            Button(onClick = { vm.startVideoExport(ExportFileName.normalize(name)) }, enabled = ready, modifier = Modifier.fillMaxWidth()) {
                Text("Render MP4")
            }
        }
        if (!export.isRunning) {
            HorizontalDivider(color = p.border)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(if (exp.customOutputUri == null) "Movies / Auralis" else "Custom location", style = MaterialTheme.typography.bodySmall)
                TextButton(onClick = pickDestination) { Text("Choose destination") }
            }
            if (exp.customOutputUri != null) TextButton(onClick = { vm.updateExportSettings { it.copy(customOutputUri = null) } }) { Text("Use default folder") }
            TextButton(onClick = { tuning = !tuning }) { Text(if (tuning) "Hide render settings" else "Render settings") }
            if (tuning) {
                PageChapter("01", "File")
                OutlinedTextField(value = name, onValueChange = { n -> name = n.take(100); vm.updateExportSettings { it.copy(outputFileName = name) } },
                    singleLine = true, label = { Text("File name (optional)") }, modifier = Modifier.fillMaxWidth())
                PageChapter("02", "Encoding")
                PageSwitch("Prefer HEVC when supported", exp.useHevcIfSupported) { b -> vm.updateExportSettings { it.copy(useHevcIfSupported = b) } }
                PageSwitch("Hardware encoder only", exp.hardwareOnly) { b -> vm.updateExportSettings { it.copy(hardwareOnly = b) } }
                PageSwitch("Automatic video bitrate", exp.adaptiveVideoBitrate) { b -> vm.updateExportSettings { it.copy(adaptiveVideoBitrate = b) } }
                StudioSlider("Video bitrate", exp.videoBitrateMbps.toFloat(), 1f, 100f, 12f, "Mbps", 1f,
                    onValueChange = { value -> vm.updateExportSettings { it.copy(videoBitrateMbps = value.roundToInt()) } })
                StudioSlider("AAC bitrate", exp.audioBitrateKbps.toFloat(), 64f, 320f, 192f, "kbps", 1f,
                    onValueChange = { value -> vm.updateExportSettings { it.copy(audioBitrateKbps = value.roundToInt()) } })
                OptionStrip(ExportBitrateMode.entries, exp.bitrateMode, { it.name }) { value ->
                    vm.updateExportSettings { it.copy(bitrateMode = value) }
                }
                StudioSlider("Keyframe interval", exp.keyframeIntervalSec.toFloat(), 1f, 10f, 1f, "s", 1f,
                    onValueChange = { value -> vm.updateExportSettings { it.copy(keyframeIntervalSec = value.roundToInt()) } })
                PageChapter("03", "Trim & detail")
                if (playback.durationMs > 0L) {
                    ExportTimeField("Start (seconds)", exp.trimStartMs) { value -> vm.updateExportSettings { it.copy(trimStartMs = value.coerceAtMost(playback.durationMs)) } }
                    ExportTimeField("End (0 = full track)", exp.trimEndMs) { value -> vm.updateExportSettings { it.copy(trimEndMs = value.coerceAtMost(playback.durationMs)) } }
                }
                PageSwitch("Smooth preview edges", exp.smoothEdges) { b -> vm.updateExportSettings { it.copy(smoothEdges = b) } }
                PageSwitch("Smooth export edges", exp.offscreenSmoothEdges) { b -> vm.updateExportSettings { it.copy(offscreenSmoothEdges = b) } }
                PageSwitch("Full-resolution textures", exp.highResolutionTextures) { b -> vm.updateExportSettings { it.copy(highResolutionTextures = b) } }
            }
        }
    }
}

@Composable
private fun ExportTimeField(title: String, millis: Long, set: (Long) -> Unit) {
    var draft by remember(millis) { mutableStateOf((millis / 1000.0).toString()) }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(draft, { draft = it.take(12) }, modifier = Modifier.weight(1f),
            label = { Text(title) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        val seconds = draft.replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
        TextButton(onClick = { seconds?.let { set((it * 1000).toLong()) } }, enabled = seconds != null) { Text("Set") }
    }
}

@Composable
private fun PageChapter(number: String, name: String) {
    val p = LocalVexoPalette.current
    Column(Modifier.fillMaxWidth().padding(top = 6.dp)) {
        HorizontalDivider(color = p.border)
        Row(Modifier.fillMaxWidth().padding(top = 7.dp), horizontalArrangement = Arrangement.spacedBy(9.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Text(number, color = p.accent, style = MaterialTheme.typography.labelSmall)
            Text(name, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun PageSwitch(name: String, value: Boolean, set: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(name, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Switch(checked = value, onCheckedChange = set)
    }
}

@Composable
private fun <T> OptionStrip(options: List<T>, selected: T, name: (T) -> String, enabled: Boolean = true, choose: (T) -> Unit) {
    val p = LocalVexoPalette.current
    Row(Modifier.fillMaxWidth().background(p.bg).horizontalScroll(rememberScrollState()).padding(horizontal = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        options.forEach { item ->
            if (item == selected) Button(onClick = { choose(item) }, enabled = enabled) { Text(name(item)) }
            else TextButton(onClick = { choose(item) }, enabled = enabled) { Text(name(item)) }
        }
    }
}
