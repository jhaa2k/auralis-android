package com.auralis.app

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.auralis.app.data.MusicRepository
import com.auralis.app.data.Track
import com.auralis.app.player.PlaybackService
import com.auralis.app.visualizer.TemplateLoader
import com.auralis.app.visualizer.VisualizerEngine
import com.auralis.app.visualizer.VisualizerView
import kotlinx.coroutines.delay
import java.io.File
import kotlin.math.max

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFF7C5CFF))) {
                Surface(Modifier.fillMaxSize(), color = Color(0xFF0B0B14)) { AuralisApp() }
            }
        }
    }
}

private fun formatTime(ms: Long): String {
    val s = (ms / 1000).coerceAtLeast(0)
    return "%d:%02d".format(s / 60, s % 60)
}

/** Loads a gallery image, downsampled so huge photos do not exhaust memory. */
private fun loadBitmap(context: Context, uri: Uri): ImageBitmap? = runCatching {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    var sample = 1
    while (max(bounds.outWidth, bounds.outHeight) / sample > 1600) sample *= 2
    val opts = BitmapFactory.Options().apply { inSampleSize = sample }
    context.contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, opts)?.asImageBitmap()
    }
}.getOrNull()

// The chosen background is copied into app storage so it survives restarts.
private fun backgroundFile(context: Context) = File(context.filesDir, "background.jpg")

private fun loadSavedBackground(context: Context): ImageBitmap? = runCatching {
    val f = backgroundFile(context)
    if (f.exists()) BitmapFactory.decodeFile(f.path)?.asImageBitmap() else null
}.getOrNull()

private fun saveBackground(context: Context, image: ImageBitmap) {
    runCatching {
        backgroundFile(context).outputStream().use {
            image.asAndroidBitmap().compress(Bitmap.CompressFormat.JPEG, 90, it)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuralisApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("auralis", Context.MODE_PRIVATE) }
    val repo = remember { MusicRepository(context) }
    val templates = remember { TemplateLoader.loadAll(context) }
    val engine = remember { VisualizerEngine() }

    var tracks by remember { mutableStateOf<List<Track>>(emptyList()) }
    var controller by remember { mutableStateOf<MediaController?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var currentId by remember { mutableStateOf<String?>(null) }
    var template by remember {
        mutableStateOf(templates.firstOrNull { it.name == prefs.getString("template", null) } ?: templates.first())
    }
    var granted by remember { mutableStateOf(false) }
    var fullscreen by remember { mutableStateOf(false) }
    var showQueue by remember { mutableStateOf(false) }
    var bgImage by remember { mutableStateOf<ImageBitmap?>(loadSavedBackground(context)) }

    var positionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var seeking by remember { mutableStateOf(false) }
    var seekValue by remember { mutableFloatStateOf(0f) }
    var shuffleOn by remember { mutableStateOf(false) }
    var repeatAll by remember { mutableStateOf(false) }

    var query by remember { mutableStateOf("") }
    val filtered = remember(tracks, query) {
        if (query.isBlank()) tracks
        else tracks.filter { it.title.contains(query, ignoreCase = true) || it.artist.contains(query, ignoreCase = true) }
    }

    val permissions = remember {
        buildList {
            if (Build.VERSION.SDK_INT >= 33) {
                add(Manifest.permission.READ_MEDIA_AUDIO)
                add(Manifest.permission.POST_NOTIFICATIONS)
            } else add(Manifest.permission.READ_EXTERNAL_STORAGE)
            add(Manifest.permission.RECORD_AUDIO) // required by the Visualizer API
        }.toTypedArray()
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { r ->
        granted = r.entries.firstOrNull { it.key.contains("READ_") }?.value ?: false
    }
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            loadBitmap(context, uri)?.let {
                bgImage = it
                saveBackground(context, it)
            }
        }
    }
    LaunchedEffect(Unit) { launcher.launch(permissions) }
    LaunchedEffect(granted) { if (granted) tracks = repo.loadTracks() }

    // Connect to the playback service.
    DisposableEffect(Unit) {
        val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        future.addListener({
            val c = future.get()
            c.addListener(object : Player.Listener {
                override fun onIsPlayingChanged(playing: Boolean) { isPlaying = playing }
                override fun onMediaItemTransition(item: MediaItem?, reason: Int) { currentId = item?.mediaId }
                override fun onShuffleModeEnabledChanged(enabled: Boolean) { shuffleOn = enabled }
                override fun onRepeatModeChanged(repeatMode: Int) { repeatAll = repeatMode == Player.REPEAT_MODE_ALL }
            })
            isPlaying = c.isPlaying
            currentId = c.currentMediaItem?.mediaId
            shuffleOn = c.shuffleModeEnabled
            repeatAll = c.repeatMode == Player.REPEAT_MODE_ALL
            controller = c
        }, androidx.core.content.ContextCompat.getMainExecutor(context))
        onDispose {
            MediaController.releaseFuture(future)
            controller = null
        }
    }

    // Poll playback position for the seek bar.
    LaunchedEffect(controller) {
        val c = controller ?: return@LaunchedEffect
        while (true) {
            if (!seeking) {
                positionMs = c.currentPosition
                durationMs = if (c.duration > 0) c.duration else 0L
            }
            delay(250)
        }
    }

    // Attach the visualizer to the player's audio session.
    val sessionId by PlaybackService.audioSessionId.collectAsState()
    LaunchedEffect(sessionId, granted) { if (granted) engine.attach(sessionId) }
    DisposableEffect(Unit) { onDispose { engine.release() } }

    // Back exits fullscreen instead of closing the app.
    BackHandler(enabled = fullscreen) { fullscreen = false }

    if (fullscreen) {
        Box(Modifier.fillMaxSize().clickable { fullscreen = false }) {
            VisualizerView(template, engine, background = bgImage)
        }
    } else {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            Box(Modifier.fillMaxWidth().height(260.dp).clickable { fullscreen = true }) {
                VisualizerView(template, engine, background = bgImage)
            }
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(templates) { t ->
                    FilterChip(
                        selected = t == template,
                        onClick = {
                            template = t
                            prefs.edit().putString("template", t.name).apply()
                        },
                        label = { Text(t.name) }
                    )
                }
                item {
                    AssistChip(
                        onClick = {
                            imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        label = { Text(if (bgImage == null) "Background" else "Change background") }
                    )
                }
                if (bgImage != null) {
                    item {
                        AssistChip(
                            onClick = {
                                bgImage = null
                                backgroundFile(context).delete()
                            },
                            label = { Text("Clear") }
                        )
                    }
                }
            }

            val current = tracks.firstOrNull { it.id.toString() == currentId }
            val title = current?.let { "${it.title} \u00B7 ${it.artist}" } ?: "Pick a song"
            Text(
                title,
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleMedium
            )

            Slider(
                value = if (seeking) seekValue else positionMs.toFloat().coerceAtMost(durationMs.coerceAtLeast(1L).toFloat()),
                onValueChange = { seeking = true; seekValue = it },
                onValueChangeFinished = {
                    controller?.seekTo(seekValue.toLong())
                    positionMs = seekValue.toLong()
                    seeking = false
                },
                valueRange = 0f..durationMs.coerceAtLeast(1L).toFloat(),
                enabled = durationMs > 0,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(formatTime(if (seeking) seekValue.toLong() else positionMs), style = MaterialTheme.typography.labelSmall)
                Text(formatTime(durationMs), style = MaterialTheme.typography.labelSmall)
            }

            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                IconButton(onClick = { controller?.let { it.shuffleModeEnabled = !it.shuffleModeEnabled } }) {
                    Icon(
                        Icons.Filled.Shuffle, "Shuffle",
                        tint = if (shuffleOn) MaterialTheme.colorScheme.primary else LocalContentColor.current
                    )
                }
                IconButton(onClick = { controller?.seekToPreviousMediaItem() }) {
                    Icon(Icons.Filled.SkipPrevious, "Previous")
                }
                IconButton(onClick = { controller?.let { if (it.isPlaying) it.pause() else it.play() } }) {
                    Icon(if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow, "Play or pause")
                }
                IconButton(onClick = { controller?.seekToNextMediaItem() }) {
                    Icon(Icons.Filled.SkipNext, "Next")
                }
                IconButton(onClick = {
                    controller?.let {
                        it.repeatMode = if (it.repeatMode == Player.REPEAT_MODE_ALL) Player.REPEAT_MODE_OFF else Player.REPEAT_MODE_ALL
                    }
                }) {
                    Icon(
                        Icons.Filled.Repeat, "Repeat",
                        tint = if (repeatAll) MaterialTheme.colorScheme.primary else LocalContentColor.current
                    )
                }
                IconButton(onClick = { showQueue = true }) {
                    Icon(Icons.AutoMirrored.Filled.QueueMusic, "Queue")
                }
            }
            HorizontalDivider()

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                placeholder = { Text("Search songs or artists") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
            )

            if (filtered.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        when {
                            !granted -> "Allow audio access to see your music"
                            tracks.isEmpty() -> "No music found on this device"
                            else -> "No songs match your search"
                        }
                    )
                }
            } else {
                LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
                    items(filtered, key = { it.id }) { track ->
                        val isCurrent = track.id.toString() == currentId
                        ListItem(
                            headlineContent = {
                                Text(
                                    track.title,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = if (isCurrent) MaterialTheme.colorScheme.primary else Color.Unspecified
                                )
                            },
                            supportingContent = { Text(track.artist, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            modifier = Modifier.clickable {
                                val c = controller ?: return@clickable
                                c.setMediaItems(filtered.map { it.toMediaItem() }, filtered.indexOf(track), 0L)
                                c.prepare()
                                c.play()
                            }
                        )
                    }
                }
            }
        }
    }

    if (showQueue) {
        ModalBottomSheet(onDismissRequest = { showQueue = false }) {
            val c = controller
            val queue = remember(showQueue, currentId) {
                c?.let { mc -> List(mc.mediaItemCount) { mc.getMediaItemAt(it) } } ?: emptyList()
            }
            Text(
                "Up next",
                Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                style = MaterialTheme.typography.titleMedium
            )
            if (queue.isEmpty()) {
                Text(
                    "Nothing queued yet. Pick a song to start.",
                    Modifier.padding(horizontal = 16.dp, vertical = 24.dp)
                )
            } else {
                LazyColumn(contentPadding = PaddingValues(bottom = 32.dp)) {
                    itemsIndexed(queue) { index, item ->
                        val isCurrent = item.mediaId == currentId
                        ListItem(
                            headlineContent = {
                                Text(
                                    item.mediaMetadata.title?.toString() ?: "Unknown",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = if (isCurrent) MaterialTheme.colorScheme.primary else Color.Unspecified
                                )
                            },
                            supportingContent = {
                                Text(
                                    item.mediaMetadata.artist?.toString() ?: "",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            modifier = Modifier.clickable {
                                c?.seekToDefaultPosition(index)
                                c?.play()
                                showQueue = false
                            }
                        )
                    }
                }
            }
        }
    }
}
