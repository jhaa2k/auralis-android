package com.auralis.app

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import android.content.pm.PackageManager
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
import com.auralis.app.ui.AuralisStudio
import com.auralis.app.ui.AuralisTheme
import com.auralis.app.ui.ClassicQueueItem
import com.auralis.app.ui.DeepTide
import com.auralis.app.ui.StudioTransport
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File
import android.util.Log
import kotlin.math.max

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }
        setContent {
            AuralisTheme {
                Surface(Modifier.fillMaxSize(), color = DeepTide) {
                    AuralisApp(WindowCompat.getInsetsController(window, window.decorView))
                }
            }
        }
    }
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

/** Decode only the playing track's local embedded art, off the UI thread. */
private fun loadAlbumArtwork(context: Context, uri: Uri): ImageBitmap? {
    val retriever = MediaMetadataRetriever()
    return try {
        retriever.setDataSource(context, uri)
        val art = retriever.embeddedPicture?.takeIf { it.size <= 12 * 1024 * 1024 } ?: return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(art, 0, art.size, bounds)
        var sample = 1
        while (max(bounds.outWidth, bounds.outHeight) / sample > 1050) sample *= 2
        BitmapFactory.decodeByteArray(art, 0, art.size, BitmapFactory.Options().apply { inSampleSize = sample })?.asImageBitmap()
    } catch (_: RuntimeException) {
        null
    } finally {
        runCatching { retriever.release() }
    }
}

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
private fun AuralisApp(windowInsets: WindowInsetsControllerCompat) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("auralis", Context.MODE_PRIVATE) }
    val repo = remember { MusicRepository(context) }
    val templates = remember { TemplateLoader.loadAll(context) }
    val engine = remember { VisualizerEngine() }

    var tracks by remember { mutableStateOf<List<Track>>(emptyList()) }
    var controller by remember { mutableStateOf<MediaController?>(null) }
    var connectionError by remember { mutableStateOf(false) }
    var connectionAttempt by remember { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(false) }
    var currentId by remember { mutableStateOf<String?>(null) }
    var template by remember {
        mutableStateOf(templates.firstOrNull { it.name == prefs.getString("template", null) } ?: templates.first())
    }
    val readPermission = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO else Manifest.permission.READ_EXTERNAL_STORAGE
    fun isGranted(permission: String) = ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
    var granted by remember { mutableStateOf(isGranted(readPermission)) }
    var captureGranted by remember { mutableStateOf(isGranted(Manifest.permission.RECORD_AUDIO)) }
    var libraryLoading by remember { mutableStateOf(granted) }
    var fullscreen by rememberSaveable { mutableStateOf(false) }
    val classicScreenState = rememberSaveableStateHolder()
    var bgImage by remember { mutableStateOf<ImageBitmap?>(null) }
    val scope = rememberCoroutineScope()
    val backgroundWrites = remember { Mutex() }
    var bgAction by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        val saved = withContext(Dispatchers.IO) { loadSavedBackground(context) }
        if (bgAction == 0) bgImage = saved
    }

    var positionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var seeking by remember { mutableStateOf(false) }
    var seekValue by remember { mutableFloatStateOf(0f) }
    var shuffleOn by remember { mutableStateOf(false) }
    var repeatAll by remember { mutableStateOf(false) }

    var query by rememberSaveable { mutableStateOf("") }
    var queueVersion by remember { mutableIntStateOf(0) }
    val filtered = remember(tracks, query) {
        if (query.isBlank()) tracks
        else tracks.filter { it.title.contains(query, ignoreCase = true) || it.artist.contains(query, ignoreCase = true) }
    }

    val libraryPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted = it }
    val visualizerPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { captureGranted = it }
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            val generation = ++bgAction
            scope.launch {
                val chosen = withContext(Dispatchers.IO) { loadBitmap(context, uri) }
                if (generation == bgAction && chosen != null) {
                    bgImage = chosen
                    backgroundWrites.withLock {
                        if (generation == bgAction) withContext(Dispatchers.IO) { saveBackground(context, chosen) }
                    }
                }
            }
        }
    }
    LaunchedEffect(granted) {
        libraryLoading = granted
        tracks = if (granted) {
            try { repo.loadTracks() }
            catch (cancel: CancellationException) { throw cancel }
            catch (failure: RuntimeException) {
                Log.w("ClassicPlayback", "Unable to read the local music library", failure)
                emptyList()
            }
        } else emptyList()
        libraryLoading = false
    }

    DisposableEffect(context, connectionAttempt) {
        connectionError = false
        var disposed = false
        val future = runCatching {
            val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
            MediaController.Builder(context, token).buildAsync()
        }.onFailure { Log.w("ClassicPlayback", "Unable to start the Classic connection", it) }.getOrNull()
        if (future == null) connectionError = true
        future?.addListener({
            if (disposed) return@addListener
            val c = runCatching { future.get() }.onFailure {
                Log.w("ClassicPlayback", "Classic playback connection failed", it)
            }.getOrNull()
            if (c == null) {
                connectionError = true
                return@addListener
            }
            c.addListener(object : Player.Listener {
                override fun onIsPlayingChanged(playing: Boolean) { isPlaying = playing }
                override fun onMediaItemTransition(item: MediaItem?, reason: Int) { currentId = item?.mediaId }
                override fun onTimelineChanged(timeline: androidx.media3.common.Timeline, reason: Int) { queueVersion++ }
                override fun onShuffleModeEnabledChanged(enabled: Boolean) { shuffleOn = enabled }
                override fun onRepeatModeChanged(repeatMode: Int) { repeatAll = repeatMode == Player.REPEAT_MODE_ALL }
            })
            isPlaying = c.isPlaying
            currentId = c.currentMediaItem?.mediaId
            shuffleOn = c.shuffleModeEnabled
            repeatAll = c.repeatMode == Player.REPEAT_MODE_ALL
            controller = c
        }, ContextCompat.getMainExecutor(context))
        onDispose {
            disposed = true
            future?.let(MediaController::releaseFuture)
            controller = null
        }
    }

    val artworkUri = remember(tracks, currentId) { tracks.firstOrNull { it.id.toString() == currentId }?.uri }
    val artwork by produceState<ImageBitmap?>(null, artworkUri) {
        value = null
        artworkUri?.let { value = withContext(Dispatchers.IO) { loadAlbumArtwork(context, it) } }
    }
    val queue = remember(queueVersion, controller) {
        controller?.let { conn ->
            List(conn.mediaItemCount) { index ->
                val item = conn.getMediaItemAt(index)
                ClassicQueueItem(item.mediaId, item.mediaMetadata.title?.toString() ?: "Unknown track",
                    item.mediaMetadata.artist?.toString().orEmpty())
            }
        }.orEmpty()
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
    LaunchedEffect(sessionId, captureGranted) { if (captureGranted) engine.attach(sessionId) else engine.release() }
    DisposableEffect(Unit) { onDispose { engine.release() } }

    // Back exits fullscreen instead of closing the app.
    val exitClassic: () -> Unit = {
        controller?.pause()
        (context as? ComponentActivity)?.finish()
    }
    BackHandler(enabled = !fullscreen, onBack = exitClassic)
    BackHandler(enabled = fullscreen) { fullscreen = false }

    DisposableEffect(fullscreen, windowInsets) {
        if (fullscreen) {
            windowInsets.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            windowInsets.hide(WindowInsetsCompat.Type.systemBars())
        } else windowInsets.show(WindowInsetsCompat.Type.systemBars())
        onDispose { if (fullscreen) windowInsets.show(WindowInsetsCompat.Type.systemBars()) }
    }

    if (fullscreen) {
        Box(Modifier.fillMaxSize()) {
            VisualizerView(template, engine, background = bgImage)
            FilledIconButton(
                onClick = { fullscreen = false },
                modifier = Modifier.align(Alignment.TopEnd).displayCutoutPadding().padding(12.dp),
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = DeepTide, contentColor = Color.White)
            ) { Icon(Icons.Filled.FullscreenExit, "Exit fullscreen") }
        }
    } else {
        val c = controller
        val metadata = c?.currentMediaItem?.mediaMetadata
        // Fullscreen replaces the composition; preserve the listening tab and its scroll state.
        classicScreenState.SaveableStateProvider("classic-listening-room") {
            AuralisStudio(
                active = template, templates = templates, engine = engine,
                background = bgImage, artwork = artwork, hasCapture = captureGranted,
                transport = StudioTransport(
                    title = metadata?.title?.toString() ?: "Nothing playing",
                    artist = metadata?.artist?.toString() ?: "Your songs stay on this device",
                    playing = isPlaying, hasTrack = c?.currentMediaItem != null,
                    shuffle = shuffleOn, repeat = repeatAll,
                    position = if (seeking) seekValue.toLong() else positionMs, duration = durationMs,
                    canPrevious = c?.hasPreviousMediaItem() == true, canNext = c?.hasNextMediaItem() == true,
                    onSeekChange = { seeking = true; seekValue = it },
                    onSeekFinish = {
                        if (seeking) {
                            c?.seekTo(seekValue.toLong())
                            positionMs = seekValue.toLong()
                            seeking = false
                        }
                    },
                    onPlay = { c?.let { if (it.isPlaying) it.pause() else it.play() } },
                    onPrevious = { c?.seekToPreviousMediaItem() },
                    onNext = { c?.seekToNextMediaItem() },
                    onShuffle = { c?.let { it.shuffleModeEnabled = !it.shuffleModeEnabled } },
                    onRepeat = { c?.let { it.repeatMode = if (repeatAll) Player.REPEAT_MODE_OFF else Player.REPEAT_MODE_ALL } },
                ),
                libraryAccess = granted, libraryLoading = libraryLoading, tracks = filtered,
                totalTracks = tracks.size, currentId = currentId, query = query, onQuery = { query = it },
                queue = queue, onQueueItem = { index -> c?.seekToDefaultPosition(index); c?.play() },
                connected = c != null, connectionError = connectionError, onRetryConnection = { connectionAttempt++ },
                onBackToStudio = exitClassic,
                onTemplate = { template = it; prefs.edit().putString("template", it.name).apply() },
                onBackground = { imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                onClear = {
                    val generation = ++bgAction
                    bgImage = null
                    scope.launch {
                        backgroundWrites.withLock {
                            if (generation == bgAction) withContext(Dispatchers.IO) { backgroundFile(context).delete() }
                        }
                    }
                },
                onLibraryAccess = { libraryPermission.launch(readPermission) },
                onCaptureAccess = { visualizerPermission.launch(Manifest.permission.RECORD_AUDIO) },
                onFullscreen = { fullscreen = true },
                onTrack = { track ->
                    c?.let {
                        it.setMediaItems(filtered.map(Track::toMediaItem), filtered.indexOf(track), 0L)
                        it.prepare()
                        it.play()
                    }
                }
            )
        }
    }
}
