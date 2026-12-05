package com.auralis.app.ui

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.auralis.app.data.Track
import com.auralis.app.visualizer.VisualizerEngine
import com.auralis.app.visualizer.VisualizerTemplate
import com.auralis.app.visualizer.VisualizerType
import com.auralis.app.visualizer.VisualizerView
import kotlin.math.sin

internal data class StudioTransport(
    val title: String, val artist: String, val playing: Boolean, val hasTrack: Boolean,
    val shuffle: Boolean, val repeat: Boolean, val position: Long, val duration: Long,
    val canPrevious: Boolean, val canNext: Boolean,
    val onSeekChange: (Float) -> Unit, val onSeekFinish: () -> Unit,
    val onPlay: () -> Unit, val onPrevious: () -> Unit, val onNext: () -> Unit,
    val onShuffle: () -> Unit, val onRepeat: () -> Unit, val onQueue: () -> Unit,
)

@Composable
internal fun AuralisStudio(
    active: VisualizerTemplate, templates: List<VisualizerTemplate>, engine: VisualizerEngine,
    background: ImageBitmap?, hasCapture: Boolean, transport: StudioTransport,
    libraryAccess: Boolean, libraryLoading: Boolean, tracks: List<Track>, totalTracks: Int,
    currentId: String?, query: String, onQuery: (String) -> Unit,
    onTemplate: (VisualizerTemplate) -> Unit, onBackground: () -> Unit, onClear: () -> Unit,
    onLibraryAccess: () -> Unit, onCaptureAccess: () -> Unit,
    onFullscreen: () -> Unit, onTrack: (Track) -> Unit,
) {
    var showMusic by rememberSaveable { mutableStateOf(false) }
    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val stage: @Composable () -> Unit = {
        Stage(active, engine, background, transport.playing && hasCapture, onFullscreen)
    }
    val panel: LazyListScope.() -> Unit = {
        item("workspace") { WorkspaceTabs(showMusic, totalTracks) { showMusic = it } }
        if (showMusic) {
            item("search") {
                OutlinedTextField(
                    value = query, onValueChange = onQuery, singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    trailingIcon = if (query.isNotEmpty()) ({
                        IconButton({ onQuery("") }) { Icon(Icons.Default.Close, "Clear search") }
                    }) else null,
                    label = { Text("Search songs or artists") },
                    modifier = Modifier.fillMaxWidth().testTag("music_search"), shape = RoundedCornerShape(16.dp)
                )
            }
            if (tracks.isEmpty()) item("music-empty") {
                when {
                    !libraryAccess -> Notice("Music access", "Allow access to list songs stored on your device.", "Allow", onLibraryAccess)
                    libraryLoading -> Notice("Finding music", "Reading your local library.")
                    totalTracks == 0 -> Notice("No local music yet", "Add a song to your device’s Music folder to get started.")
                    else -> Notice("No matches", "Try a different song or artist.", "Clear", { onQuery("") })
                }
            }
            items(tracks, key = { "track-${it.id}" }) { track -> TrackTile(track, currentId == track.id.toString()) { onTrack(track) } }
        } else {
            item("looks") {
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("Visual presets", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                        Text("${templates.size} LOOKS", style = MaterialTheme.typography.labelSmall, color = Mist)
                    }
                    templates.chunked(2).forEach { pair ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            pair.forEach { look -> LookTile(look, active == look, { onTemplate(look) }, Modifier.weight(1f)) }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
            item("background") {
                Notice("Canvas background", if (background == null) "Use a photo behind the visualizer." else "A photo is applied to the canvas.",
                    if (background == null) "Choose" else "Change", onBackground)
                if (background != null) TextButton(onClear, modifier = Modifier.testTag("clear_background")) { Text("Remove photo") }
            }
            if (!hasCapture) item("capture") {
                Notice("Sound-reactive visuals", "Android needs audio capture permission to sync visuals to playback.", "Allow", onCaptureAccess)
            }
        }
    }
    BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding()) {
        if (landscape && maxWidth >= 580.dp) {
            Row(Modifier.fillMaxSize().padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Column(
                    Modifier.weight(1.25f).fillMaxHeight().verticalScroll(rememberScrollState()).padding(bottom = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) { StudioHeader(compact = true); stage(); Transport(transport) }
                LazyColumn(Modifier.weight(1f).fillMaxHeight(), contentPadding = PaddingValues(top = 10.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp), content = panel)
            }
        } else {
            LazyColumn(Modifier.fillMaxSize().testTag("studio_scroll"), contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item("header") { StudioHeader() }
                item("stage") { stage() }
                item("transport") { Transport(transport) }
                panel()
            }
        }
    }
}

@Composable
private fun StudioHeader(compact: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(top = if (compact) 5.dp else 12.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(Modifier.size(35.dp).clip(RoundedCornerShape(11.dp)).background(SeaGlass), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.GraphicEq, null, tint = DeepTide, modifier = Modifier.size(21.dp))
        }
        Text("Auralis", style = if (compact) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium,
            modifier = Modifier.weight(1f))
        Text("AUDIO STUDIO", color = Mist, style = MaterialTheme.typography.labelSmall, maxLines = 1)
    }
}

@Composable
private fun Stage(look: VisualizerTemplate, engine: VisualizerEngine, image: ImageBitmap?, live: Boolean, onFullscreen: () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val height = (maxWidth * .50f).coerceIn(132.dp, 230.dp)
        Box(Modifier.fillMaxWidth().height(height).clip(shape).background(DeepTide)
            .clickable(role = Role.Button, onClickLabel = "Open fullscreen", onClick = onFullscreen).testTag("visual_stage")) {
            VisualizerView(look, engine, background = image)
            Surface(modifier = Modifier.align(Alignment.TopStart).padding(10.dp), color = DeepTide.copy(alpha = .91f), shape = CircleShape) {
                Text(if (live) "LIVE" else "PREVIEW", color = if (live) SeaGlass else Mist, style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
            }
            Surface(modifier = Modifier.align(Alignment.BottomStart).padding(10.dp).fillMaxWidth(.68f),
                color = DeepTide.copy(alpha = .89f), shape = RoundedCornerShape(10.dp)) {
                Text(look.name, modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                    style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            FilledIconButton(onFullscreen, modifier = Modifier.align(Alignment.BottomEnd).padding(7.dp).size(42.dp),
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = DeepTide.copy(alpha = .92f), contentColor = Paper)) {
                Icon(Icons.Default.Fullscreen, "Open fullscreen", modifier = Modifier.size(22.dp))
            }
        }
    }
}

@Composable
private fun Transport(s: StudioTransport) {
    Surface(color = Slate, shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, Hairline)) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 7.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(s.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(s.artist, color = Mist, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                TransportIcon(Icons.AutoMirrored.Filled.QueueMusic, "Queue", s.onQueue)
            }
            val max = s.duration.coerceAtLeast(1L).toFloat()
            Slider(value = s.position.toFloat().coerceIn(0f, max), onValueChange = s.onSeekChange,
                onValueChangeFinished = s.onSeekFinish, valueRange = 0f..max,
                enabled = s.duration > 0, modifier = Modifier.fillMaxWidth().height(37.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(time(s.position), style = MaterialTheme.typography.labelSmall, color = SeaGlass)
                Text(time(s.duration), style = MaterialTheme.typography.labelSmall, color = Mist)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                TransportIcon(Icons.Default.Shuffle, if (s.shuffle) "Shuffle on" else "Shuffle off", s.onShuffle, s.hasTrack, s.shuffle)
                TransportIcon(Icons.Default.SkipPrevious, "Previous track", s.onPrevious, s.canPrevious)
                FilledIconButton(s.onPlay, enabled = s.hasTrack, modifier = Modifier.size(48.dp)) {
                    Icon(if (s.playing) Icons.Default.Pause else Icons.Default.PlayArrow, if (s.playing) "Pause" else "Play")
                }
                TransportIcon(Icons.Default.SkipNext, "Next track", s.onNext, s.canNext)
                TransportIcon(Icons.Default.Repeat, if (s.repeat) "Repeat on" else "Repeat off", s.onRepeat, s.hasTrack, s.repeat)
            }
        }
    }
}

@Composable
private fun TransportIcon(icon: ImageVector, label: String, click: () -> Unit, enabled: Boolean = true, selected: Boolean = false) {
    IconButton(click, modifier = Modifier.size(48.dp), enabled = enabled) {
        Icon(icon, label, modifier = Modifier.size(22.dp), tint = if (!enabled) Mist.copy(alpha = .40f) else if (selected) SeaGlass else Paper)
    }
}

@Composable
private fun WorkspaceTabs(music: Boolean, count: Int, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().background(Slate, RoundedCornerShape(16.dp)).padding(4.dp).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        listOf(false to "Looks", true to "Music · $count").forEach { (isMusic, title) ->
            val chosen = isMusic == music
            Row(Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                .background(if (chosen) MaterialTheme.colorScheme.primaryContainer else Slate)
                .selectable(chosen, role = Role.Tab) { onChange(isMusic) }
                .testTag(if (isMusic) "workspace_music" else "workspace_looks")
                .heightIn(min = 46.dp).padding(horizontal = 5.dp),
                horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Icon(if (isMusic) Icons.Default.MusicNote else Icons.Default.AutoAwesome, null,
                    tint = if (chosen) SeaGlass else Mist, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(6.dp))
                Text(title, color = if (chosen) SeaGlass else Mist, style = MaterialTheme.typography.labelMedium,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun LookTile(look: VisualizerTemplate, chosen: Boolean, click: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(14.dp)
    Surface(modifier.clip(shape).selectable(chosen, role = Role.RadioButton, onClick = click),
        color = Slate, shape = shape, border = BorderStroke(1.dp, if (chosen) SeaGlass else Hairline)) {
        Column(Modifier.padding(7.dp)) {
            LookPreview(look, Modifier.fillMaxWidth().height(41.dp).clip(RoundedCornerShape(8.dp)))
            Row(Modifier.fillMaxWidth().padding(top = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(look.name, style = MaterialTheme.typography.labelMedium, maxLines = 1,
                    overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                if (chosen) Icon(Icons.Default.CheckCircle, "Active", tint = SeaGlass, modifier = Modifier.size(15.dp))
            }
        }
    }
}

@Composable
private fun LookPreview(look: VisualizerTemplate, modifier: Modifier) {
    val tint = look.colors.firstOrNull() ?: SeaGlass
    val end = look.colors.lastOrNull() ?: Clay
    Canvas(modifier.background(look.background)) {
        val mid = size.height * .5f
        when (look.type) {
            VisualizerType.BARS -> repeat(16) { index ->
                val h = size.height * (.19f + .58f * (sin(index * .69f) * .5f + .5f))
                val step = size.width / 18f
                drawRect(if (index < 8) tint else end, Offset(step * (index + 1), mid - h / 2), Size(step * .62f, h))
            }
            VisualizerType.WAVE -> {
                val path = Path()
                repeat(28) { i ->
                    val point = Offset(size.width * i / 27f, mid + sin(i * .63f) * mid * .55f)
                    if (i == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
                }
                drawPath(path, end, style = androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx()))
            }
            VisualizerType.CIRCLE -> {
                drawCircle(tint, radius = mid * .72f, style = androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx()))
                drawCircle(end, radius = mid * .40f, style = androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx()))
            }
        }
    }
}

@Composable
private fun Notice(title: String, detail: String, action: String? = null, onAction: (() -> Unit)? = null) {
    Surface(color = Slate, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, Hairline)) {
        Row(Modifier.fillMaxWidth().padding(11.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(detail, style = MaterialTheme.typography.bodySmall, color = Mist)
            }
            if (action != null && onAction != null) OutlinedButton(onAction) { Text(action) }
        }
    }
}

@Composable
private fun TrackTile(track: Track, selected: Boolean, click: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Row(Modifier.fillMaxWidth().clip(shape).background(if (selected) Raised else Slate)
        .clickable(role = Role.Button, onClick = click).padding(horizontal = 9.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
        Box(Modifier.size(36.dp).background(DeepTide, RoundedCornerShape(9.dp)), contentAlignment = Alignment.Center) {
            Icon(if (selected) Icons.Default.GraphicEq else Icons.Default.MusicNote, null, tint = if (selected) SeaGlass else Mist)
        }
        Column(Modifier.weight(1f)) {
            Text(track.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(track.artist, color = Mist, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(Icons.Default.PlayArrow, "Play track", tint = if (selected) SeaGlass else Mist, modifier = Modifier.size(20.dp))
    }
}

private fun time(ms: Long): String {
    val s = (ms / 1000).coerceAtLeast(0)
    return "${s / 60}:${(s % 60).toString().padStart(2, '0')}"
}
