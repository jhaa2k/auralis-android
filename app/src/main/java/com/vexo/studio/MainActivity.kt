package com.vexo.studio

import android.Manifest
import android.animation.ValueAnimator
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.verticalScroll
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.ui.res.colorResource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import kotlinx.coroutines.delay
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.documentfile.provider.DocumentFile
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.util.UnstableApi
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material3.Surface
import androidx.compose.runtime.DisposableEffect
import com.vexo.studio.ui.StudioViewModel
import com.vexo.studio.ui.screens.AuralisCanvasDesk
import com.vexo.studio.ui.screens.VexoStartupBrand
import com.vexo.studio.ui.theme.LocalVexoPalette
import com.vexo.studio.ui.theme.AuralisStudioTheme
import com.vexo.studio.ui.theme.usesPaper
import androidx.core.view.WindowCompat

@UnstableApi
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Let older releases fit the editor to the window; forced edge-to-edge changes their
        // layout whenever the system recalculates the status/navigation insets.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            WindowCompat.setDecorFitsSystemWindows(window, false)
            @Suppress("DEPRECATION")
            window.statusBarColor = android.graphics.Color.TRANSPARENT
            @Suppress("DEPRECATION")
            window.navigationBarColor = android.graphics.Color.TRANSPARENT
            window.isNavigationBarContrastEnforced = false
        }
        // The launch drawable must not remain behind SurfaceView holes in task snapshots.
        window.setBackgroundDrawableResource(android.R.color.black)
        window.decorView.setBackgroundColor(android.graphics.Color.BLACK)
        window.setFormat(android.graphics.PixelFormat.OPAQUE)
        @Suppress("DEPRECATION")
        setTaskDescription(android.app.ActivityManager.TaskDescription("Auralis",null,android.graphics.Color.BLACK))
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && savedInstanceState == null) {
            splashScreen.setOnExitAnimationListener { splash ->
                if (!ValueAnimator.areAnimatorsEnabled()) {
                    splash.remove()
                } else {
                    splash.animate().alpha(0f).setDuration(155L)
                        .withEndAction { splash.remove() }.start()
                }
            }
        }
        val showStartupBrand = savedInstanceState == null
        setContent {
            val vm: StudioViewModel = viewModel()
            val settings by vm.loadedSettings.collectAsState()
            val startupInk = if (showStartupBrand && settings == null) {
                colorResource(R.color.vexo_launch_ink)
            } else Color.Black
            Box(Modifier.fillMaxSize().background(startupInk)) {
                settings?.let { loaded ->
                    AuralisStudioTheme(settings = loaded) {
                        AuralisRootApp(vm = vm, settings = loaded)
                    }
                }
                if (showStartupBrand) {
                    AnimatedVisibility(visible = settings == null, exit = fadeOut(tween(180))) {
                        VexoStartupBrand()
                    }
                }
            }
        }
    }
}

@UnstableApi
@Composable
private fun AuralisRootApp(vm: StudioViewModel, settings:com.vexo.studio.model.AppSettings) {
    val context = LocalContext.current
    val palette = LocalVexoPalette.current
    val uiState by vm.uiState.collectAsState()
    val playback by vm.playbackState.collectAsState()
    val sceneSnapshot = vm.sceneSnapshot
    val exportState by vm.exportState.collectAsState()
    DisposableEffect(context) {
        // Binding failures must not take the scene editor down.
        val future = runCatching {
            val component = android.content.ComponentName(context, com.vexo.studio.playback.VexoPlaybackService::class.java)
            val token = androidx.media3.session.SessionToken(context, component)
            androidx.media3.session.MediaController.Builder(context, token).buildAsync()
        }.onFailure { android.util.Log.w("AuralisStudio", "Cannot bind to playback", it) }.getOrNull()
        onDispose { future?.let { androidx.media3.session.MediaController.releaseFuture(it) } }
    }

    var showRenameProject by remember { mutableStateOf(false) }
    LaunchedEffect(uiState.statusBanner) { if (uiState.statusBanner != null) { delay(3500); vm.clearBanner() } }

    val notifPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    val audioPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            vm.importAudioTracks(uris)
        }
    }

    var pendingImage by rememberSaveable { mutableStateOf<android.net.Uri?>(null) }
    var pendingImageProject by rememberSaveable { mutableStateOf("") }
    var pendingImageLayer by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingImageComposition by rememberSaveable { mutableStateOf(-1) }
    val imagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) pendingImage = uri
    }

    val presetImportPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val name = DocumentFile.fromSingleUri(context, uri)?.name ?: "preset.vex"
            vm.importPresetFromUri(uri, name)
        }
    }

    val presetExportPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        if (uri != null) {
            vm.exportPresetToUri(uri)
        }
    }

    val projectImportPicker=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()){uri->
        if(uri!=null){val name=DocumentFile.fromSingleUri(context,uri)?.name?:"project.vexo";vm.importProjectFromUri(uri,name)}
    }
    var exportProjectId by rememberSaveable{mutableStateOf("")}
    val projectExportPicker=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")){uri->
        if(uri!=null&&exportProjectId.isNotBlank())vm.exportSavedProjectToUri(exportProjectId,uri)
        exportProjectId=""
    }

    val exportDestPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("video/mp4")
    ) { uri ->
        if (uri != null) {
            runCatching{context.contentResolver.takePersistableUriPermission(uri,android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION)}
            vm.updateExportSettings { it.copy(customOutputUri = uri.toString()) }
        }
    }

    val window = (context as? android.app.Activity)?.window
    val fullscreen = uiState.isFullscreenPreview
    val lightBars = !fullscreen && settings.usesPaper()
    val systemBarColor = (if (fullscreen) Color.Black else palette.bg).toArgb()
    // Player frames and seek progress can update the composition multiple times a second.
    // Only touch the window when its appearance actually changes.
    DisposableEffect(window, lightBars, systemBarColor) {
        window?.let {
            if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.R) {
                @Suppress("DEPRECATION")
                it.statusBarColor = systemBarColor
                @Suppress("DEPRECATION")
                it.navigationBarColor = systemBarColor
            }
            val bars = WindowCompat.getInsetsController(it, it.decorView)
            bars.isAppearanceLightStatusBars = lightBars
            bars.isAppearanceLightNavigationBars = lightBars
        }
        onDispose { }
    }
    Box(Modifier.fillMaxSize().background(if (fullscreen) Color.Black else palette.bg)) {
        AuralisCanvasDesk(
            vm = vm, state = uiState, playback = playback, scene = sceneSnapshot,
            settings = settings, export = exportState,
            pickAudio = { audioPicker.launch(arrayOf("audio/*")) },
            pickImage = {
                pendingImageProject = uiState.project.id
                pendingImageLayer = uiState.selectedLayerId
                pendingImageComposition = uiState.selectedCompositionIndex
                imagePicker.launch(arrayOf("image/*", "video/*"))
            },
            importLook = { presetImportPicker.launch(arrayOf("application/json", "application/octet-stream", "*/*")) },
            exportLook = { presetExportPicker.launch(com.vexo.studio.data.VixoFileName.create(uiState.project.name)) },
            pickProject = { projectImportPicker.launch(arrayOf("*/*")) },
            exportProject = { id, name ->
                exportProjectId = id
                projectExportPicker.launch(com.vexo.studio.data.VixoFileName.project(name))
            },
            pickOutput = { exportDestPicker.launch(com.vexo.studio.export.ExportFileName.normalize(uiState.project.exportSettings.outputFileName)) },
            rename = { showRenameProject = true },
            classic = {
                vm.playbackController.player.pause()
                context.startActivity(android.content.Intent(context, com.auralis.app.MainActivity::class.java))
            },
        )
    }

    uiState.pendingPreset?.let{tpl->
        UnsavedSwitchDialog("Apply "+tpl.name+"? Save your edits first, or discard them. Music and canvas ratio stay unchanged.","Apply",{vm.resolvePresetSwitch(true,false)},{vm.resolvePresetSwitch(false,true)},{vm.resolvePresetSwitch(false,false)})
    }
    uiState.pendingProjectSwitch?.let{target->
        val action=when(target){
            is com.vexo.studio.ui.ProjectSwitch.Open->"open project"
            is com.vexo.studio.ui.ProjectSwitch.Create->"create project"
        }
        UnsavedSwitchDialog("Save the current project before switching, discard unsaved changes, or cancel to continue editing.",action,{vm.resolveProjectSwitch(true,false)},{vm.resolveProjectSwitch(false,true)},{vm.resolveProjectSwitch(false,false)})
    }
    pendingImage?.let { uri ->
        val targetMatches = uiState.project.id == pendingImageProject &&
            uiState.selectedLayerId == pendingImageLayer &&
            uiState.selectedCompositionIndex == pendingImageComposition
        val selectedLayer = uiState.project.compositions.firstOrNull { it.index == pendingImageComposition }?.layers?.firstOrNull { it.common.id == pendingImageLayer }
        val replacesImage = selectedLayer?.type == com.vexo.studio.model.LayerType.IMAGE
        val lockedImage = replacesImage && selectedLayer?.common?.locked == true
        AlertDialog(
            onDismissRequest = { pendingImage = null },
            title = { Text("Apply image or video?") },
            text = { Text(when {
                !targetMatches -> "The original selection changed while choosing media. Cancel and select media again for the intended layer."
                lockedImage -> "Unlock the selected image layer before replacing media."
                replacesImage -> "Replace media in the selected image layer, or cancel to keep the original."
                else -> "Add selected media as a new image layer in this composition, or cancel."
            }) },
            confirmButton = {
                TextButton(enabled = targetMatches && !lockedImage, onClick = {
                    if (targetMatches) vm.attachImageToSelectedLayer(uri)
                    pendingImage = null
                }) { Text("Apply") }
            },
            dismissButton = { TextButton(onClick = { pendingImage = null }) { Text("Cancel") } }
        )
    }
    if (showRenameProject) {
        var text by remember { mutableStateOf(uiState.project.name) }
        AlertDialog(
            onDismissRequest = { showRenameProject = false },
            title = { Text("Rename project") },
            text = { OutlinedTextField(value = text, onValueChange = { text = it }, singleLine = true) },
            confirmButton = {
                TextButton(onClick = {
                    vm.renameCurrentProject(text)
                    showRenameProject = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showRenameProject = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun UnsavedSwitchDialog(message:String,action:String,onSave:()->Unit,onDiscard:()->Unit,onCancel:()->Unit){
    val p=LocalVexoPalette.current
    androidx.compose.ui.window.Dialog(onDismissRequest=onCancel){
        Surface(shape=p.dialogShape,color=p.panelElevated,modifier=Modifier.fillMaxWidth()){
            Column(Modifier.fillMaxWidth().heightIn(max=460.dp).verticalScroll(rememberScrollState()).padding(18.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
                Text("Unsaved edits",style=MaterialTheme.typography.titleLarge,color=p.textPrimary)
                Text(message,style=MaterialTheme.typography.bodyMedium,color=p.textSecondary)
                androidx.compose.material3.Button(onClick=onSave,modifier=Modifier.fillMaxWidth(),shape=p.buttonShape){Text("Save & "+action)}
                androidx.compose.material3.OutlinedButton(onClick=onDiscard,modifier=Modifier.fillMaxWidth(),shape=p.buttonShape){Text("Discard & "+action,color=p.danger)}
                TextButton(onClick=onCancel,modifier=Modifier.fillMaxWidth()){Text("Cancel")}
            }
        }
    }
}
