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
import androidx.compose.foundation.layout.width
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.colorResource
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.border
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import kotlinx.coroutines.delay
import androidx.compose.material.icons.outlined.Save
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import com.vexo.studio.ui.theme.StudioText as Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.documentfile.provider.DocumentFile
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.util.UnstableApi
import com.vexo.studio.model.NavDestination
import com.vexo.studio.model.StudioTab
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Image
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material3.Surface
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Close
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.DisposableEffect
import com.vexo.studio.ui.StudioViewModel
import com.vexo.studio.ui.components.StudioIconButton
import com.vexo.studio.ui.components.StudioIcons
import com.vexo.studio.ui.components.studioPaneEnter
import com.vexo.studio.ui.screens.AudioLibraryScreen
import com.vexo.studio.ui.screens.EditorScreen
import com.vexo.studio.ui.screens.ExportScreen
import com.vexo.studio.ui.screens.ProjectsScreen
import com.vexo.studio.ui.screens.SettingsScreen
import com.vexo.studio.ui.screens.VexoStartupBrand
import com.vexo.studio.ui.theme.LocalVexoPalette
import com.vexo.studio.ui.theme.VexoTheme

@UnstableApi
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
                    VexoTheme(settings = loaded) {
                        VexoRootApp(vm = vm, settings = loaded)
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
private fun VexoRootApp(vm: StudioViewModel, settings:com.vexo.studio.model.AppSettings) {
    val context = LocalContext.current
    val configuration=LocalConfiguration.current
    val compactHeight=com.vexo.studio.ui.components.StudioLayoutPolicy.compactVerticalWorkspace(configuration.screenHeightDp.toFloat())
    val palette = LocalVexoPalette.current
    val uiState by vm.uiState.collectAsState()
    val playback by vm.playbackState.collectAsState()
    val landscapeStudio=uiState.navDestination==NavDestination.STUDIO && !uiState.isFullscreenPreview && com.vexo.studio.ui.components.StudioLayoutPolicy.landscapeEditor(configuration.screenWidthDp.toFloat(),configuration.orientation==android.content.res.Configuration.ORIENTATION_LANDSCAPE)
    var landscapeInspectorVisible by rememberSaveable { mutableStateOf(true) }
    val sceneSnapshot = vm.sceneSnapshot
    val exportState by vm.exportState.collectAsState()
    DisposableEffect(context){
        val token=androidx.media3.session.SessionToken(context,android.content.ComponentName(context,com.vexo.studio.playback.VexoPlaybackService::class.java))
        val future=androidx.media3.session.MediaController.Builder(context,token).buildAsync()
        onDispose{androidx.media3.session.MediaController.releaseFuture(future)}
    }

    var showRenameProject by remember { mutableStateOf(false) }
    var showAppMenu by remember { mutableStateOf(false) }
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

    val wallpaper by androidx.compose.runtime.produceState<android.graphics.Bitmap?>(null,settings.wallpaperUri){
        value=kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO){com.vexo.studio.data.UiWallpaper.decode(context,settings.wallpaperUri)}
    }
    var sceneGlass by remember(uiState.project.id){mutableStateOf<android.graphics.Bitmap?>(null)}
    Box(Modifier.fillMaxSize().background(palette.bg)) {
        if(wallpaper!=null){
            com.vexo.studio.ui.components.BlurredBackdrop(wallpaper!!,if(settings.glassEnabled)maxOf(settings.wallpaperBlurDp,settings.backdropBlurDp) else settings.wallpaperBlurDp,Modifier.fillMaxSize())
            Box(Modifier.fillMaxSize().background(palette.bg.copy(alpha=settings.wallpaperDim.coerceIn(.25f,.95f))))
        } else if (settings.glassEnabled) {
            val artwork = playback.trackMeta.artwork
            if (artwork != null) {
                com.vexo.studio.ui.components.BlurredBackdrop(artwork,settings.backdropBlurDp,Modifier.fillMaxSize())
                Box(Modifier.fillMaxSize().background(palette.bg.copy(alpha = 0.36f)))
            } else if(sceneGlass!=null){
                Image(bitmap=sceneGlass!!.asImageBitmap(),contentDescription=null,contentScale=ContentScale.Crop,modifier=Modifier.fillMaxSize())
                Box(Modifier.fillMaxSize().background(palette.bg.copy(alpha=.36f)))
            } else {
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(palette.panelElevated, palette.bg))))
            }
        }
    Scaffold(
        contentWindowInsets = if (uiState.isFullscreenPreview) WindowInsets(0, 0, 0, 0)
            else ScaffoldDefaults.contentWindowInsets,
        containerColor = if (wallpaper!=null || (settings.glassEnabled)) Color.Transparent else palette.bg,
        contentColor = palette.textPrimary,
        topBar = {
            if (!uiState.isFullscreenPreview) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(palette.glassPanel)
                        .statusBarsPadding()
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                        .padding(horizontal = 8.dp, vertical = if(compactHeight)0.dp else 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (uiState.navDestination == NavDestination.STUDIO) uiState.studioTab.label else uiState.navDestination.label,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.accent
                        )
                        Text(
                            text = uiState.project.name + if(uiState.unsaved) " *" else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f,fill=false).clickable { showRenameProject = true }
                        )
                    }
                    Box {
                        StudioIconButton(StudioIcons.More, "Studio menu", { showAppMenu = true })
                        DropdownMenu(expanded = showAppMenu, onDismissRequest = { showAppMenu = false }) {
                            DropdownMenuItem(text = { Text("Rename project") }, onClick = {
                                showAppMenu = false
                                showRenameProject = true
                            })
                            DropdownMenuItem(text = { Text("Classic Auralis player") }, onClick = {
                                showAppMenu = false
                                vm.playbackController.player.pause()
                                context.startActivity(android.content.Intent(context, com.auralis.app.MainActivity::class.java))
                            })
                            NavDestination.entries.filter { it != NavDestination.TEMPLATES }.forEach { dest ->
                                DropdownMenuItem(text = { Text(dest.label) },
                                    leadingIcon = { Icon(dest.navigationIcon, null) },
                                    onClick = { showAppMenu = false; vm.navigateTo(dest) })
                            }
                        }
                    }
                    StudioIconButton(StudioIcons.Save, "Save project", { vm.saveCurrentProject() },
                        tint = if (uiState.unsaved) palette.accent else palette.textSecondary)
                    if (uiState.navDestination != NavDestination.EXPORT) {
                        StudioIconButton(StudioIcons.Export, "Export video", { vm.navigateTo(NavDestination.EXPORT) },
                            tint = palette.accent)
                    }
                }
            }
        },
        bottomBar = {
            if (!uiState.isFullscreenPreview && !landscapeStudio) {
                Column(Modifier.navigationBarsPadding().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))) {
                    if (uiState.navDestination != NavDestination.STUDIO && playback.queue.isNotEmpty()) {
                        com.vexo.studio.ui.screens.CompactTransportBar(playback, {vm.playbackController.togglePlayPause()}, {vm.playbackController.previous()}, {vm.playbackController.next()}, {vm.playbackController.seekTo(it)}, {audioPicker.launch(arrayOf("audio/*"))}, Modifier.fillMaxWidth().padding(horizontal=8.dp))
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = if (compactHeight) 1.dp else 4.dp),
                        shape = palette.navShape,
                        color = palette.glassPanel,
                        tonalElevation = 0.dp,
                        shadowElevation = 0.dp,
                        border = androidx.compose.foundation.BorderStroke(1.dp, palette.border)
                    ) {
                        if (uiState.navDestination == NavDestination.STUDIO) {
                            StudioBottomDock(uiState.studioTab, vm::selectStudioTab, vm::navigateTo)
                        } else {
                            Row(
                                Modifier.fillMaxWidth().selectableGroup().padding(3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                primaryDestinations.forEach { destination ->
                                    StudioNavItem(
                                        destination.label, destination.navigationIcon, uiState.navDestination == destination,
                                        modifier = Modifier.weight(1f)
                                    ) { vm.navigateTo(destination) }
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)){
            Column(Modifier.fillMaxSize().studioPaneEnter(
                uiState.navDestination,
                enabled = uiState.navDestination != NavDestination.STUDIO
            )){
            when (uiState.navDestination) {
                NavDestination.STUDIO -> Row(Modifier.fillMaxSize()) {
                    if(landscapeStudio){
                        LandscapeStudioRail(uiState.studioTab,landscapeInspectorVisible,{landscapeInspectorVisible=!landscapeInspectorVisible},{tab->vm.selectStudioTab(tab);landscapeInspectorVisible=true},vm::navigateTo)
                    }
                    Box(Modifier.weight(1f).fillMaxHeight()){
                    EditorScreen(
                    vm = vm,
                    uiState = uiState,
                    playback = playback,
                    sceneSnapshot = sceneSnapshot,
                    settings = settings,
                    onPickAudio = { audioPicker.launch(arrayOf("audio/*")) },
                    onPickImage = {
                        pendingImageProject = uiState.project.id
                        pendingImageLayer = uiState.selectedLayerId
                        pendingImageComposition = uiState.selectedCompositionIndex
                        imagePicker.launch(arrayOf("image/*", "video/*"))
                    },
                    onImportPreset = { presetImportPicker.launch(arrayOf("application/json", "application/octet-stream", "*/*")) },
                    onExportPreset = { presetExportPicker.launch(com.vexo.studio.data.VixoFileName.create(uiState.project.name)) },
                    onSceneGlass={sceneGlass=it},
                    landscapeInspectorVisible=landscapeInspectorVisible
                )
                    }
                }
                NavDestination.PROJECTS -> ProjectsScreen(vm=vm,uiState=uiState,onImportProject={projectImportPicker.launch(arrayOf("*/*"))},onExportProject={id,name->exportProjectId=id;projectExportPicker.launch(com.vexo.studio.data.VixoFileName.project(name))})
                NavDestination.AUDIO -> AudioLibraryScreen(
                    vm = vm,
                    playback = playback,
                    onImportAudio = { audioPicker.launch(arrayOf("audio/*")) }
                )
                NavDestination.TEMPLATES -> LaunchedEffect(Unit){vm.navigateTo(NavDestination.TEMPLATES)}
                NavDestination.EXPORT -> ExportScreen(
                    vm = vm,
                    uiState = uiState,
                    playback = playback,
                    exportState = exportState,
                    onPickExportUri = { filename -> exportDestPicker.launch(filename) }
                )
                NavDestination.SETTINGS -> SettingsScreen(vm = vm, settings = settings)
            }
            }
            val banner = playback.errorMessage ?: uiState.statusBanner.takeUnless { uiState.isFullscreenPreview && playback.isPlaying }
            if(banner!=null){
                val isError=playback.errorMessage!=null||banner.contains("failed",true)||banner.contains("error",true)
                val tint=if(isError)palette.danger else palette.accent
                Surface(modifier=Modifier.align(Alignment.TopCenter).padding(horizontal=12.dp,vertical=8.dp),shape=palette.shape,color=palette.panelElevated,shadowElevation=8.dp,border=androidx.compose.foundation.BorderStroke(1.dp,tint.copy(alpha=.65f))){
                    Row(Modifier.padding(start=12.dp,end=4.dp,top=3.dp,bottom=3.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
                        Icon(if(isError)Icons.Outlined.Info else Icons.Default.CheckCircle,null,tint=tint,modifier=Modifier.size(20.dp))
                        Text(banner,style=MaterialTheme.typography.bodySmall,color=palette.textPrimary,modifier=Modifier.weight(1f,fill=false),maxLines=4,overflow=TextOverflow.Ellipsis)
                        IconButton(onClick={vm.clearBanner();vm.playbackController.clearError()},modifier=Modifier.size(36.dp)){Icon(Icons.Outlined.Close,"Dismiss message",tint=palette.textSecondary,modifier=Modifier.size(18.dp))}
                    }
                }
            }
        }
    }

    }

    uiState.pendingPreset?.let{tpl->
        UnsavedSwitchDialog("Apply "+tpl.name+"? Save your edits first, or discard them. Music and canvas ratio stay unchanged.","APPLY",{vm.resolvePresetSwitch(true,false)},{vm.resolvePresetSwitch(false,true)},{vm.resolvePresetSwitch(false,false)})
    }
    uiState.pendingProjectSwitch?.let{target->
        val action=when(target){
            is com.vexo.studio.ui.ProjectSwitch.Open->"OPEN PROJECT"
            is com.vexo.studio.ui.ProjectSwitch.Create->"CREATE PROJECT"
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
            title = { Text("APPLY IMAGE / VIDEO?") },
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
                }) { Text("APPLY") }
            },
            dismissButton = { TextButton(onClick = { pendingImage = null }) { Text("CANCEL") } }
        )
    }
    if (showRenameProject) {
        var text by remember { mutableStateOf(uiState.project.name) }
        AlertDialog(
            onDismissRequest = { showRenameProject = false },
            title = { Text("RENAME PROJECT") },
            text = { OutlinedTextField(value = text, onValueChange = { text = it }, singleLine = true) },
            confirmButton = {
                TextButton(onClick = {
                    vm.renameCurrentProject(text)
                    showRenameProject = false
                }) { Text("SAVE") }
            },
            dismissButton = {
                TextButton(onClick = { showRenameProject = false }) { Text("CANCEL") }
            }
        )
    }
}

private val NavDestination.navigationIcon: ImageVector
    get() = when (this) {
        NavDestination.STUDIO -> StudioIcons.Layers
        NavDestination.PROJECTS -> StudioIcons.Folder
        NavDestination.AUDIO -> StudioIcons.Music
        NavDestination.TEMPLATES -> StudioIcons.Grid
        NavDestination.EXPORT -> StudioIcons.Export
        NavDestination.SETTINGS -> StudioIcons.Settings
    }

private val primaryDestinations = listOf(
    NavDestination.STUDIO, NavDestination.PROJECTS, NavDestination.AUDIO,
    NavDestination.EXPORT, NavDestination.SETTINGS
)

private val StudioTab.navigationIcon: ImageVector
    get() = when (this) {
        StudioTab.LAYERS -> StudioIcons.Layers
        StudioTab.PROPERTIES -> StudioIcons.Sliders
        StudioTab.ASSETS -> StudioIcons.Image
        StudioTab.PRESETS -> StudioIcons.Grid
    }

@Composable
private fun StudioBottomDock(
    activeTab: StudioTab,
    onTab: (StudioTab) -> Unit,
    onDestination: (NavDestination) -> Unit
) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        // All four editor tabs fit without horizontal scrolling. Secondary destinations
        // are always in the Studio menu and appear as shortcuts when the dock has room.
        val showShortcuts = maxWidth >= 520.dp
        Row(
            Modifier.fillMaxWidth().padding(3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                Modifier.weight(1f).selectableGroup(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                StudioTab.entries.forEach { tab ->
                    StudioNavItem(
                        tab.label, tab.navigationIcon, activeTab == tab,
                        accessibilityLabel = "Studio ${tab.label}",
                        modifier = Modifier.weight(1f),
                        showLabel = true
                    ) { onTab(tab) }
                }
            }
            if (showShortcuts) {
                StudioNavDivider()
                primaryDestinations.filterNot { it == NavDestination.STUDIO }.forEach { destination ->
                    StudioNavItem(destination.label, destination.navigationIcon, false, isTab = false) {
                        onDestination(destination)
                    }
                }
            }
        }
    }
}

@Composable
private fun LandscapeStudioRail(activeTab:StudioTab,inspectorVisible:Boolean,onFocus:()->Unit,onTab:(StudioTab)->Unit,onDestination:(NavDestination)->Unit){
    val p=LocalVexoPalette.current
    Row(Modifier.fillMaxHeight().background(p.panel)){
        Column(Modifier.width(52.dp).fillMaxHeight().verticalScroll(rememberScrollState()).selectableGroup().padding(vertical=2.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(2.dp)){
            StudioNavItem(if(inspectorVisible)"Preview focus" else "Show inspector",StudioIcons.Center,!inspectorVisible,isTab=false,onClick=onFocus)
            Box(Modifier.width(28.dp).height(1.dp).background(p.border))
            StudioTab.entries.forEach{tab->
                StudioNavItem(tab.label,tab.navigationIcon,inspectorVisible&&activeTab==tab,accessibilityLabel="Studio "+tab.label){onTab(tab)}
            }
            Box(Modifier.width(28.dp).height(1.dp).background(p.border))
            listOf(NavDestination.PROJECTS,NavDestination.AUDIO,NavDestination.EXPORT,NavDestination.SETTINGS).forEach{dest->
                StudioNavItem(dest.label,dest.navigationIcon,false,isTab=false){onDestination(dest)}
            }
        }
        Box(Modifier.width(1.dp).fillMaxHeight().background(p.border))
    }
}

@Composable
private fun StudioNavDivider() {
    Box(Modifier.width(1.dp).height(24.dp).background(LocalVexoPalette.current.border))
}

@Composable
private fun StudioNavItem(
    label: String,
    glyph: ImageVector,
    active: Boolean,
    accessibilityLabel: String = label,
    modifier: Modifier = Modifier.width(48.dp),
    isTab: Boolean = true,
    showLabel: Boolean = false,
    onClick: () -> Unit
) {
    val palette = LocalVexoPalette.current
    val fill by animateColorAsState(if (active) palette.accent.copy(alpha = .15f) else Color.Transparent, tween(150), label = "nav selection")
    val tint by animateColorAsState(if (active) palette.accent else palette.textSecondary, tween(150), label = "nav icon color")
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val iconScale by animateFloatAsState(if (pressed) .88f else 1f, tween(120), label = "nav icon press")
    val indication = androidx.compose.foundation.LocalIndication.current
    val activate = if (isTab) {
        Modifier.selectable(selected = active, role = Role.Tab, onClick = onClick,
            interactionSource = interaction, indication = indication)
    } else {
        Modifier.clickable(role = Role.Button, onClick = onClick,
            interactionSource = interaction, indication = indication)
    }
    Column(
        modifier = modifier.height(48.dp).clip(if (showLabel) palette.navShape else CircleShape)
            .background(fill)
            .testTag("navigation_" + accessibilityLabel.replace(' ', '_'))
            .semantics { contentDescription = accessibilityLabel }
            .then(activate),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            glyph, null, tint = tint,
            modifier = Modifier.size(if (showLabel) 19.dp else 21.dp)
                .graphicsLayer { scaleX = iconScale; scaleY = iconScale }
        )
        if (showLabel) {
            // The tab already has one accessible name; the visual caption isn't a second node.
            Text(
                label, color = tint, style = MaterialTheme.typography.labelSmall,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.clearAndSetSemantics { }
            )
        }
    }
}

@Composable
private fun UnsavedSwitchDialog(message:String,action:String,onSave:()->Unit,onDiscard:()->Unit,onCancel:()->Unit){
    val p=LocalVexoPalette.current
    androidx.compose.ui.window.Dialog(onDismissRequest=onCancel){
        Surface(shape=p.dialogShape,color=p.panelElevated,modifier=Modifier.fillMaxWidth()){
            Column(Modifier.fillMaxWidth().heightIn(max=460.dp).verticalScroll(rememberScrollState()).padding(18.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
                Text("UNSAVED EDITS",style=MaterialTheme.typography.titleLarge,color=p.textPrimary)
                Text(message,style=MaterialTheme.typography.bodyMedium,color=p.textSecondary)
                androidx.compose.material3.Button(onClick=onSave,modifier=Modifier.fillMaxWidth(),shape=p.buttonShape){Text("SAVE & "+action)}
                androidx.compose.material3.OutlinedButton(onClick=onDiscard,modifier=Modifier.fillMaxWidth(),shape=p.buttonShape){Text("DISCARD & "+action,color=p.danger)}
                TextButton(onClick=onCancel,modifier=Modifier.fillMaxWidth()){Text("CANCEL")}
            }
        }
    }
}
