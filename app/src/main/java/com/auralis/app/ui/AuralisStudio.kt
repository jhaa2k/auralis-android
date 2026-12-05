package com.auralis.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.auralis.app.data.Track
import com.auralis.app.visualizer.VisualizerEngine
import com.auralis.app.visualizer.VisualizerTemplate
import com.auralis.app.visualizer.VisualizerView

internal data class StudioTransport(
    val title: String, val artist: String, val playing: Boolean, val hasTrack: Boolean,
    val shuffle: Boolean, val repeat: Boolean, val position: Long, val duration: Long,
    val canPrevious: Boolean, val canNext: Boolean,
    val onSeekChange: (Float) -> Unit, val onSeekFinish: () -> Unit,
    val onPlay: () -> Unit, val onPrevious: () -> Unit, val onNext: () -> Unit,
    val onShuffle: () -> Unit, val onRepeat: () -> Unit,
)
internal data class ClassicQueueItem(val id: String, val title: String, val artist: String)
private enum class ListeningPage(val label: String, val icon: ImageVector) {
    Listen("Listen", Icons.Default.Headphones),
    Library("Library", Icons.Default.LibraryMusic),
    Visuals("Visuals", Icons.Default.GraphicEq),
    Queue("Queue", Icons.AutoMirrored.Filled.QueueMusic),
}

@Composable
internal fun AuralisStudio(
    active: VisualizerTemplate, templates: List<VisualizerTemplate>, engine: VisualizerEngine,
    background: ImageBitmap?, artwork: ImageBitmap?, hasCapture: Boolean, transport: StudioTransport,
    libraryAccess: Boolean, libraryLoading: Boolean, tracks: List<Track>, totalTracks: Int,
    currentId: String?, query: String, onQuery: (String) -> Unit,
    queue: List<ClassicQueueItem>, onQueueItem: (Int) -> Unit,
    connected: Boolean, connectionError: Boolean, onRetryConnection: () -> Unit, onBackToStudio: () -> Unit,
    onTemplate: (VisualizerTemplate) -> Unit, onBackground: () -> Unit, onClear: () -> Unit,
    onLibraryAccess: () -> Unit, onCaptureAccess: () -> Unit,
    onFullscreen: () -> Unit, onTrack: (Track) -> Unit,
) {
    var page by rememberSaveable { mutableStateOf(ListeningPage.Listen) }
    BackHandler(page != ListeningPage.Listen) { page = ListeningPage.Listen }
    val onSelectTrack: (Track) -> Unit = { track -> onTrack(track); page = ListeningPage.Listen }
    BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding().testTag("classic_player")) {
        val wide = maxWidth >= 620.dp
        val cover = if (wide) (maxHeight * .58f).coerceIn(145.dp, 325.dp)
            else (maxWidth - 42.dp).coerceIn(120.dp, (maxHeight * .45f).coerceIn(190.dp, 460.dp))
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth().padding(start = 7.dp, end = 12.dp, top = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundControl(Icons.AutoMirrored.Filled.ArrowBack, "Back to Studio", onBackToStudio)
                Column(Modifier.weight(1f)) {
                    Text("Auralis", style = MaterialTheme.typography.titleLarge)
                    Mono("CLASSIC PLAYER", color = Mist)
                }
                Mono("ON DEVICE", color = SeaGlass, modifier = Modifier.padding(horizontal = 5.dp))
            }
            if (!connected) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 5.dp).semantics { liveRegion = LiveRegionMode.Polite },
                    verticalAlignment = Alignment.CenterVertically) {
                    Text(if (connectionError) "Can’t connect to playback." else "Connecting to playback…",
                        modifier = Modifier.weight(1f).testTag("classic_connecting"), color = Mist, style = MaterialTheme.typography.bodySmall)
                    if (connectionError) TextButton(onRetryConnection) { Text("Retry") }
                }
            } else Spacer(Modifier.size(1.dp).testTag("classic_playback_ready"))
            val controls: @Composable () -> Unit = {
                Transport(transport, onQueue = { page = ListeningPage.Queue }, openLibrary = { page = ListeningPage.Library })
            }
            val contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 14.dp)
            if (wide && page == ListeningPage.Listen) {
                Row(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(.83f), contentAlignment = Alignment.Center) { RecordArtwork(artwork, cover) }
                    LazyColumn(Modifier.weight(1f).testTag("classic_listen"), contentPadding = PaddingValues(start = 14.dp)) { item { controls() } }
                }
            } else when (page) {
                ListeningPage.Listen -> LazyColumn(Modifier.weight(1f).fillMaxWidth().testTag("classic_listen"),
                    contentPadding = contentPadding, horizontalAlignment = Alignment.CenterHorizontally) {
                    item("artwork") { RecordArtwork(artwork, cover) }
                    item("transport") { Spacer(Modifier.height(18.dp)); controls() }
                }
                ListeningPage.Library -> LazyColumn(Modifier.weight(1f).fillMaxWidth().testTag("classic_library"), contentPadding = contentPadding) {
                    item {
                        SectionHeading("Library", if (libraryAccess) "$totalTracks LOCAL TRACKS" else "LOCAL MUSIC")
                        if (libraryAccess) {
                            OutlinedTextField(query, onQuery, Modifier.fillMaxWidth().testTag("music_search"),
                                singleLine = true, label = { Text("Find a song or artist") }, leadingIcon = { Icon(Icons.Default.Search, null) },
                                trailingIcon = if (query.isBlank()) null else ({ RoundControl(Icons.Default.Close, "Clear search", { onQuery("") }) }),
                                shape = RoundedCornerShape(10.dp))
                            Spacer(Modifier.height(12.dp))
                        }
                    }
                    if (tracks.isEmpty()) item("empty") {
                        when {
                            !libraryAccess -> EmptyState("Music access", "Give Auralis permission to list the tracks stored on this device.",
                                "Allow music access", onLibraryAccess)
                            libraryLoading -> EmptyState("Scanning tracks", "Just a moment while your library loads.")
                            totalTracks == 0 -> EmptyState("Nothing in your library", "Add audio to the Music folder on this device.")
                            else -> EmptyState("No matches", "Try another title or artist.", "Clear search") { onQuery("") }
                        }
                    } else items(tracks, key = { it.id }) {
                        TrackRow(it.title, it.artist, it.id.toString() == currentId, enabled = connected) { onSelectTrack(it) }
                    }
                }
                ListeningPage.Visuals -> LazyColumn(Modifier.weight(1f).fillMaxWidth().testTag("classic_visuals"), contentPadding = contentPadding) {
                    item {
                        SectionHeading("Visuals", "LISTEN IN COLOR")
                        VisualStage(active, engine, background, hasCapture && transport.playing, onFullscreen)
                        if (!hasCapture) TextButton(onCaptureAccess) { Text("Allow sound-reactive visuals") }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Canvas photo", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                            TextButton(onBackground) { Text(if (background == null) "Choose" else "Change") }
                            if (background != null) TextButton(onClear) { Text("Remove") }
                        }
                        Spacer(Modifier.height(6.dp))
                        Mono("VISUAL PRESETS", color = Mist)
                    }
                    items(templates, key = { it.name }) { preset ->
                        TrackRow(preset.name, preset.type.name.lowercase().replaceFirstChar(Char::uppercase), preset == active) { onTemplate(preset) }
                    }
                }
                ListeningPage.Queue -> LazyColumn(Modifier.weight(1f).fillMaxWidth().testTag("classic_queue"), contentPadding = contentPadding) {
                    item { SectionHeading("Up next", "${queue.size} IN QUEUE") }
                    if (queue.isEmpty()) item {
                        EmptyState("Empty queue", "Choose a track to play it and queue that library selection.", "Browse library") {
                            page = ListeningPage.Library
                        }
                    } else items(queue.size) { index ->
                        val item = queue[index]
                        TrackRow(item.title, item.artist, item.id == currentId) { onQueueItem(index); page = ListeningPage.Listen }
                    }
                }
            }
            HorizontalDivider(color = Hairline)
            Row(Modifier.fillMaxWidth().selectableGroup().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween) {
                listOf(ListeningPage.Listen, ListeningPage.Library, ListeningPage.Visuals).forEach { destination ->
                    val selected = page == destination || (page == ListeningPage.Queue && destination == ListeningPage.Listen)
                    Column(Modifier.weight(1f).heightIn(min = 52.dp).selectable(selected, role = Role.Tab) { page = destination }
                        .testTag("classic_${destination.name.lowercase()}_tab").padding(vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Icon(destination.icon, null, Modifier.size(19.dp), tint = if (selected) SeaGlass else Mist)
                        Text(destination.label, style = MaterialTheme.typography.labelMedium, color = if (selected) Paper else Mist)
                    }
                }
            }
        }
    }
}

@Composable
private fun RecordArtwork(artwork: ImageBitmap?, size: androidx.compose.ui.unit.Dp) {
    val shape = RoundedCornerShape(10.dp)
    Box(Modifier.size(size).clip(shape).background(Slate).testTag("classic_artwork")) {
        if (artwork != null) Image(artwork, "Album artwork", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        else {
            Canvas(Modifier.fillMaxSize()) {
                val w = this.size.width
                val h = this.size.height
                drawRect(Brush.linearGradient(listOf(Color(0xFF201D38), Color(0xFF4D3B6A), Color(0xFF201D38))))
                repeat(27) { row -> repeat(27) { col ->
                    if ((row + col) % 2 == 1) drawCircle(Color(0xFFDED5FA).copy(alpha = .18f), w * .0026f,
                        Offset(w * (.04f + col * .035f), h * (.04f + row * .035f)))
                } }
                rotate(-33f) {
                    drawOval(Brush.linearGradient(listOf(Color(0xFFE0C7FB), Color(0xFF927BCA), Color(0xFF33274D))),
                        topLeft = Offset(w * .18f, h * .28f), size = Size(w * .70f, h * .43f))
                    drawOval(Brush.linearGradient(listOf(Color(0xFFF5D2B1), Color(0xFFCDACE5), Color(0xFF9081C3))),
                        topLeft = Offset(w * .12f, h * .39f), size = Size(w * .74f, h * .13f))
                    drawOval(Color(0xFF251B39), topLeft = Offset(w * .21f, h * .427f), size = Size(w * .53f, h * .031f))
                }
            }
            Mono("AURALIS / 01", color = Paper, modifier = Modifier.align(Alignment.TopStart).padding(13.dp))
            Mono("LISTENING ROOM", color = Paper, modifier = Modifier.align(Alignment.BottomEnd).padding(13.dp))
        }
    }
}

@Composable
private fun Transport(state: StudioTransport, onQueue: () -> Unit, openLibrary: () -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Mono(if (!state.hasTrack) "READY TO LISTEN" else if (state.playing) "NOW PLAYING" else "PAUSED", color = SeaGlass)
        Spacer(Modifier.height(4.dp))
        Text(state.title, style = MaterialTheme.typography.headlineMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(state.artist, color = Mist, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        val duration = state.duration.coerceAtLeast(1L).toFloat()
        Slider(state.position.toFloat().coerceIn(0f, duration), state.onSeekChange, Modifier.fillMaxWidth().height(34.dp),
            enabled = state.duration > 0, valueRange = 0f..duration, onValueChangeFinished = state.onSeekFinish)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Mono(time(state.position), color = SeaGlass)
            Mono(time(state.duration), color = Mist)
        }
        Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically) {
            RoundControl(Icons.Default.Shuffle, if (state.shuffle) "Shuffle on" else "Shuffle off",
                state.onShuffle, state.hasTrack, state.shuffle)
            RoundControl(Icons.Default.SkipPrevious, "Previous track", state.onPrevious, state.canPrevious)
            FilledIconButton(if (state.hasTrack) state.onPlay else openLibrary, Modifier.size(54.dp),
                shape = RoundedCornerShape(15.dp)) {
                Icon(if (!state.hasTrack) Icons.Default.LibraryMusic else if (state.playing) Icons.Default.Pause else Icons.Default.PlayArrow,
                    if (!state.hasTrack) "Browse library" else if (state.playing) "Pause" else "Play", Modifier.size(29.dp))
            }
            RoundControl(Icons.Default.SkipNext, "Next track", state.onNext, state.canNext)
            RoundControl(Icons.Default.Repeat, if (state.repeat) "Repeat on" else "Repeat off", state.onRepeat, state.hasTrack, state.repeat)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            TextButton(onQueue) {
                Icon(Icons.AutoMirrored.Filled.QueueMusic, null, Modifier.size(18.dp)); Spacer(Modifier.width(7.dp))
                Text("Up next")
            }
            Mono("CLASSIC • OFFLINE", color = Mist)
        }
    }
}

@Composable
private fun VisualStage(template: VisualizerTemplate, engine: VisualizerEngine, background: ImageBitmap?, live: Boolean, onFullscreen: () -> Unit) {
    Box(Modifier.fillMaxWidth().height(175.dp).clip(RoundedCornerShape(12.dp)).background(Slate).testTag("visual_stage")) {
        VisualizerView(template, engine, background = background)
        Surface(Modifier.align(Alignment.TopStart).padding(8.dp), color = DeepTide, shape = CircleShape) {
            Mono(if (live) "REACTIVE" else "PREVIEW", modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp), color = SeaGlass)
        }
        FilledTonalIconButton(onFullscreen, Modifier.align(Alignment.BottomEnd).padding(7.dp)) {
            Icon(Icons.Default.Fullscreen, "Open fullscreen")
        }
    }
}
@Composable
private fun SectionHeading(title: String, tag: String) {
    Mono(tag, color = SeaGlass)
    Text(title, Modifier.padding(top = 4.dp, bottom = 15.dp), style = MaterialTheme.typography.headlineMedium)
}

@Composable
private fun EmptyState(title: String, detail: String, action: String? = null, onAction: () -> Unit = {}) {
    Column(Modifier.fillMaxWidth().background(Slate, RoundedCornerShape(12.dp)).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Text(detail, color = Mist, style = MaterialTheme.typography.bodySmall)
        if (action != null) TextButton(onAction) { Text(action) }
    }
}

@Composable
private fun TrackRow(title: String, artist: String, active: Boolean, enabled: Boolean = true, click: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(enabled = enabled, role = Role.Button, onClick = click)
        .heightIn(min = 55.dp).padding(horizontal = 4.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(34.dp).background(if (active) Raised else Slate, RoundedCornerShape(7.dp)), contentAlignment = Alignment.Center) {
            Icon(if (active) Icons.Default.GraphicEq else Icons.Default.MusicNote, null, Modifier.size(17.dp), tint = if (active) SeaGlass else Mist)
        }
        Column(Modifier.weight(1f)) {
            Text(title, color = if (active) SeaGlass else Paper, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (artist.isNotBlank()) Text(artist, style = MaterialTheme.typography.bodySmall, color = Mist, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (active) Icon(Icons.Default.Check, "Selected", Modifier.size(16.dp), tint = SeaGlass)
    }
    HorizontalDivider(color = Hairline)
}

@Composable
private fun RoundControl(icon: ImageVector, label: String, click: () -> Unit, enabled: Boolean = true, selected: Boolean = false) {
    IconButton(click, modifier = Modifier.size(48.dp), enabled = enabled) {
        Icon(icon, label, Modifier.size(22.dp), tint = if (!enabled) Mist.copy(alpha = .42f) else if (selected) SeaGlass else Paper)
    }
}

@Composable
private fun Mono(text: String, color: Color, modifier: Modifier = Modifier) {
    Text(text, modifier, color = color, style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
        maxLines = 1, overflow = TextOverflow.Ellipsis)
}

private fun time(ms: Long): String {
    val sec = (ms / 1000).coerceAtLeast(0)
    return "${sec / 60}:${(sec % 60).toString().padStart(2, '0')}"
}
