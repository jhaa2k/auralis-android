package com.vexo.studio.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.ScrollState
import androidx.compose.material3.Text as EditorialText
import com.vexo.studio.ui.components.LocalAuralisControlChrome
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.semantics.semantics
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.stateDescription
import com.vexo.studio.ui.components.LocalCompactInspectorLabels
import com.vexo.studio.ui.components.StudioLayoutPolicy
import com.vexo.studio.ui.components.LandscapeTransportMode
import com.vexo.studio.ui.components.HoldFullscreenOverlay
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.outlined.CropFree
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.outlined.Redo
import androidx.compose.material.icons.outlined.Undo
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.ExpandMore
import com.vexo.studio.ui.components.AuralisAlertDialog as AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import com.vexo.studio.ui.theme.StudioText as Text
import androidx.compose.material3.TextButton
import com.vexo.studio.ui.theme.StudioText as PanelText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import kotlinx.coroutines.flow.StateFlow
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.saveable.SaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.util.UnstableApi
import com.vexo.studio.engine.gl.RenderSceneSnapshot
import com.vexo.studio.engine.scene.BatchLayerAction
import com.vexo.studio.engine.gl.VexoPreviewSurface
import com.vexo.studio.model.AppSettings
import com.vexo.studio.model.AspectRatioPreset
import com.vexo.studio.model.BarsSegmentType
import com.vexo.studio.model.BarsShapePath
import com.vexo.studio.model.BlendMode
import com.vexo.studio.model.ChannelMode
import com.vexo.studio.model.ForceFieldType
import com.vexo.studio.model.ImageShape
import com.vexo.studio.model.ImageSourceType
import com.vexo.studio.model.LayerConfig
import com.vexo.studio.model.LayerNode
import com.vexo.studio.model.LayerType
import com.vexo.studio.model.MeasureWhat
import com.vexo.studio.model.MirrorMode
import com.vexo.studio.model.PauseBehavior
import com.vexo.studio.model.SampleProviderType
import com.vexo.studio.model.ShapeKind
import com.vexo.studio.model.SpawnAreaType
import com.vexo.studio.model.StudioTab
import com.vexo.studio.model.VexoProject
import com.vexo.studio.model.WindowType
import com.vexo.studio.playback.PlaybackUiState
import com.vexo.studio.ui.StudioUiState
import com.vexo.studio.ui.StudioViewModel
import com.vexo.studio.ui.components.CompactStudioSlider
import com.vexo.studio.ui.components.StudioIconButton
import com.vexo.studio.ui.components.StudioIcons
import com.vexo.studio.ui.components.RegisteredSlider
import com.vexo.studio.ui.components.StudioChipSelector
import com.vexo.studio.ui.components.StudioColorPickerRow
import com.vexo.studio.ui.components.studioPaneEnter
import com.vexo.studio.ui.components.StudioSlider
import com.vexo.studio.ui.components.StudioToggleRow
import com.vexo.studio.ui.theme.LocalVexoPalette
import com.vexo.studio.ui.theme.gridTileBorder
import com.vexo.studio.ui.theme.gridTileBrush

@UnstableApi
@Composable
fun EditorScreen(
    vm: StudioViewModel,
    uiState: StudioUiState,
    playback: PlaybackUiState,
    sceneSnapshot: StateFlow<RenderSceneSnapshot?>,
    settings: AppSettings,
    onPickAudio: () -> Unit,
    onPickImage: () -> Unit,
    onImportPreset: () -> Unit,
    onExportPreset: () -> Unit,
    onSceneGlass:((android.graphics.Bitmap?)->Unit)?=null,
    landscapeInspectorVisible:Boolean=true
) {
    val palette = LocalVexoPalette.current
    val configuration = LocalConfiguration.current
    val landscapeOrientation = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val toggleStudioPlayback = { vm.toggleStudioPlayback(landscapeOrientation) }
    val isLandscape=StudioLayoutPolicy.splitWorkspace(configuration.screenWidthDp.toFloat(),landscapeOrientation)
    val landscapeEditor=StudioLayoutPolicy.landscapeEditor(configuration.screenWidthDp.toFloat(),configuration.orientation==Configuration.ORIENTATION_LANDSCAPE)
    val requestedShare=settings.previewShare.takeIf{it.isFinite()}?.coerceIn(.30f,.65f)?: AppSettings.DEFAULT_PREVIEW_SHARE
    val previewShare = requestedShare
    val layerTabState = key(uiState.project.id, uiState.selectedCompositionIndex) { rememberSaveableStateHolder() }

    if (uiState.isFullscreenPreview) {
        FullscreenPlayback(
            vm = vm,
            uiState = uiState,
            playback = playback,
            sceneSnapshot = sceneSnapshot,
            settings = settings,
            onPickAudio = onPickAudio
        ) {
            layerTabState.SaveableStateProvider("fullscreen-properties") {
                PropertiesTab(vm, uiState, settings, compactLandscape = true)
            }
        }
        return
    }

    if (isLandscape) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            // MainActivity already consumes the rail and system insets before measuring this pane.
            val paneShare = if (landscapeEditor) {
                StudioLayoutPolicy.landscapePreviewShare((maxWidth.value - 1f).coerceAtLeast(0f))
            } else {
                StudioLayoutPolicy.splitPreviewShare(maxWidth.value, requestedShare)
            }
            Row(modifier = Modifier.fillMaxSize()) {
                Column(modifier = Modifier.weight(if(landscapeEditor&&!landscapeInspectorVisible)1f else paneShare).fillMaxHeight()) {
                    PreviewBlock(
                        vm = vm,
                        uiState = uiState,
                        sceneSnapshot = sceneSnapshot,
                        targetFps = settings.previewFps,
                        renderScale = settings.previewScale,
                        showDiagnostics = settings.showPreviewDiagnostics,
                        adaptiveQuality = settings.adaptivePreview,
                        continuousRendering = playback.isPlaying || settings.pauseBehavior != PauseBehavior.FREEZE,
                        glassBlurDp=if(settings.glassEnabled)settings.backdropBlurDp else null,onGlassFrame=onSceneGlass,
                        modifier = Modifier.weight(1f).fillMaxWidth()
                    )
                    CompactTransportBar(
                        playback = playback,
                        onTogglePlay = toggleStudioPlayback,
                        onPrev = { vm.playbackController.previous() },
                        onNext = { vm.playbackController.next() },
                        onSeek = { vm.playbackController.seekTo(it) },
                        onPickAudio = onPickAudio,
                        modifier = Modifier.fillMaxWidth(),
                        landscapeSingleRow=landscapeEditor
                    )
                }
                if (!landscapeEditor || landscapeInspectorVisible) {
                    Box(
                        modifier = Modifier.width(1.dp).fillMaxHeight().background(palette.border)
                    )
                    StudioWorkspacePanel(
                        vm = vm,
                        uiState = uiState,
                        settings = settings,
                        onPickImage = onPickImage,
                        onImportPreset = onImportPreset,
                        onExportPreset = onExportPreset,
                        modifier = Modifier.weight(1f - paneShare).fillMaxHeight(),
                        compactLandscape = landscapeEditor,
                        layerTabState = layerTabState
                    )
                }
            }
        }
    } else if (settings.portraitOverlay && uiState.project.canvas.aspectRatio.heightRatio > uiState.project.canvas.aspectRatio.widthRatio) {
        var glassFrame by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
        Box(Modifier.fillMaxSize()) {
            PreviewBlock(vm, uiState, sceneSnapshot, settings.previewFps,
                playback.isPlaying || settings.pauseBehavior != PauseBehavior.FREEZE,
                modifier = Modifier.fillMaxSize(),renderScale=settings.previewScale,showDiagnostics=settings.showPreviewDiagnostics,adaptiveQuality=settings.adaptivePreview,glassBlurDp=if(settings.glassEnabled)settings.backdropBlurDp else null,onGlassFrame={glassFrame=it;onSceneGlass?.invoke(it)})
            com.vexo.studio.ui.components.SceneGlass(glassFrame,Modifier.align(Alignment.BottomCenter).fillMaxWidth().fillMaxHeight(1f - previewShare).padding(horizontal=4.dp)) {
            Column(Modifier.fillMaxSize().clipToBounds()) {
                CompactTransportBar(playback, toggleStudioPlayback, { vm.playbackController.previous() }, { vm.playbackController.next() }, { vm.playbackController.seekTo(it) }, onPickAudio, Modifier.fillMaxWidth(),glassBacked=true)
                StudioWorkspacePanel(vm, uiState, settings, onPickImage, onImportPreset, onExportPreset, Modifier.weight(1f).fillMaxWidth(),glassBacked=true,layerTabState=layerTabState)
            }
            }
        }
    } else {
        Column(modifier = Modifier.fillMaxSize().clipToBounds()) {
            PreviewToolbar(vm, uiState)
            PreviewBlock(
                vm = vm,
                uiState = uiState,
                sceneSnapshot = sceneSnapshot,
                targetFps = settings.previewFps,
                showToolbar = false,
                renderScale = settings.previewScale,
                showDiagnostics = settings.showPreviewDiagnostics,
                adaptiveQuality = settings.adaptivePreview,
                continuousRendering = playback.isPlaying || settings.pauseBehavior != PauseBehavior.FREEZE,
                glassBlurDp=if(settings.glassEnabled)settings.backdropBlurDp else null,onGlassFrame=onSceneGlass,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(previewShare)
                    .clipToBounds()
            )
            CompactTransportBar(
                playback = playback,
                onTogglePlay = toggleStudioPlayback,
                onPrev = { vm.playbackController.previous() },
                onNext = { vm.playbackController.next() },
                onSeek = { vm.playbackController.seekTo(it) },
                onPickAudio = onPickAudio,
                modifier = Modifier.fillMaxWidth()
            )
            StudioWorkspacePanel(
                vm = vm,
                uiState = uiState,
                settings = settings,
                onPickImage = onPickImage,
                onImportPreset = onImportPreset,
                onExportPreset = onExportPreset,
                modifier = Modifier.weight(1f - previewShare).fillMaxWidth(),
                layerTabState = layerTabState
            )
        }
    }
}

@UnstableApi
@Composable
private fun PreviewBlock(
    vm: StudioViewModel,
    uiState: StudioUiState,
    sceneSnapshot: StateFlow<RenderSceneSnapshot?>,
    targetFps: Int,
    continuousRendering: Boolean,
    modifier: Modifier = Modifier,
    renderScale: Float = 1f,
    showToolbar: Boolean = true,
    showDiagnostics:Boolean=false,
    adaptiveQuality:Boolean=false,
    glassBlurDp:Float?=null,
    onGlassFrame:((android.graphics.Bitmap?)->Unit)?=null
) {
    Column(modifier = modifier.clipToBounds()) {
        if (showToolbar) PreviewToolbar(vm, uiState)
        VexoPreviewSurface(aspectRatio=uiState.project.canvas.aspectRatio,sceneSnapshot=sceneSnapshot.collectAsState().value,onTransformGesture=vm::updatePreviewTransform,modifier=Modifier.weight(1f).fillMaxWidth().clipToBounds(),targetFps=targetFps,continuousRendering=continuousRendering,renderScale=renderScale,showDiagnostics=showDiagnostics,adaptiveQuality=adaptiveQuality,glassBlurDp=glassBlurDp,onGlassFrame=onGlassFrame)
    }
}

@UnstableApi
@Composable
private fun PreviewToolbar(vm: StudioViewModel, uiState: StudioUiState) {
    val palette = LocalVexoPalette.current
    BoxWithConstraints(Modifier.fillMaxWidth().background(palette.glassPanel)){
        val fontScale=LocalDensity.current.fontScale
        val compact=StudioLayoutPolicy.compactToolbar(maxWidth.value,fontScale)
        val overflowHistory=StudioLayoutPolicy.overflowHistory(maxWidth.value,fontScale)
        var ratios by remember{mutableStateOf(false)}
        var more by remember{mutableStateOf(false)}
        val selectedPreview=uiState.previewSelectedComposition&&uiState.selectedCompositionIndex!=0
        Row(Modifier.fillMaxWidth().padding(horizontal=2.dp),verticalAlignment=Alignment.CenterVertically){
            if(!overflowHistory){
                IconButton(onClick=vm::undo,enabled=uiState.canUndo,modifier=Modifier.size(40.dp)){Icon(Icons.Outlined.Undo,"Undo",modifier=Modifier.size(18.dp),tint=if(uiState.canUndo)palette.textPrimary else palette.border)}
                IconButton(onClick=vm::redo,enabled=uiState.canRedo,modifier=Modifier.size(40.dp)){Icon(Icons.Outlined.Redo,"Redo",modifier=Modifier.size(18.dp),tint=if(uiState.canRedo)palette.textPrimary else palette.border)}
            }
            Box(Modifier.weight(1f)){
                Row(Modifier.fillMaxWidth().clip(palette.buttonShape).background(palette.panelElevated).clickable{ratios=true}.padding(horizontal=6.dp,vertical=10.dp),verticalAlignment=Alignment.CenterVertically){
                    Text(uiState.project.canvas.aspectRatio.label,style=MaterialTheme.typography.labelSmall,color=palette.accent,maxLines=1,overflow=TextOverflow.Ellipsis,modifier=Modifier.weight(1f))
                    Icon(Icons.Default.ExpandMore,"Aspect ratio",modifier=Modifier.size(16.dp),tint=palette.textSecondary)
                }
                DropdownMenu(expanded=ratios,onDismissRequest={ratios=false}){
                    AspectRatioPreset.entries.forEach{ratio->
                        DropdownMenuItem(text={Text(ratio.label,color=if(ratio==uiState.project.canvas.aspectRatio)palette.accent else palette.textPrimary)},onClick={vm.setAspectRatio(ratio);ratios=false})
                    }
                }
            }
            if(!compact){
                Text(if(selectedPreview)"C${uiState.selectedCompositionIndex}" else "FINAL",style=MaterialTheme.typography.labelSmall,color=if(selectedPreview)palette.accent else palette.textSecondary,
                    modifier=Modifier.clickable(enabled=uiState.selectedCompositionIndex!=0){vm.toggleCompositionPreview()}.padding(horizontal=6.dp,vertical=12.dp))
                IconButton(onClick=vm::toggleSafeAreaGuides,modifier=Modifier.size(40.dp)){Icon(Icons.Outlined.GridOn,"Safe area",tint=if(uiState.project.canvas.showSafeAreaGuides)palette.accent else palette.textSecondary,modifier=Modifier.size(18.dp))}
                IconButton(onClick=vm::resetPreviewCamera,modifier=Modifier.size(40.dp)){Icon(Icons.Outlined.CropFree,"Reset zoom",tint=palette.textSecondary,modifier=Modifier.size(18.dp))}
            }else{
                Box{
                    IconButton(onClick={more=true},modifier=Modifier.size(40.dp)){Icon(Icons.Default.MoreVert,"Preview actions",tint=palette.textSecondary)}
                    DropdownMenu(expanded=more,onDismissRequest={more=false}){
                        if(overflowHistory){
                            DropdownMenuItem(enabled=uiState.canUndo,text={Text("Undo")},onClick={vm.undo();more=false})
                            DropdownMenuItem(enabled=uiState.canRedo,text={Text("Redo")},onClick={vm.redo();more=false})
                        }
                        DropdownMenuItem(enabled=uiState.selectedCompositionIndex!=0,text={Text(if(selectedPreview)"Preview final composition" else "Preview selected composition")},onClick={vm.toggleCompositionPreview();more=false})
                        DropdownMenuItem(text={Text(if(uiState.project.canvas.showSafeAreaGuides)"Hide safe area" else "Show safe area")},onClick={vm.toggleSafeAreaGuides();more=false})
                        DropdownMenuItem(text={Text("Reset preview zoom")},onClick={vm.resetPreviewCamera();more=false})
                    }
                }
            }
            IconButton(onClick=vm::toggleFullscreenPreview,modifier=Modifier.size(44.dp)){Icon(Icons.Outlined.Fullscreen,"Fullscreen",tint=palette.textPrimary,modifier=Modifier.size(21.dp))}
        }
    }
}

@Composable
fun CompactTransportBar(
    playback: PlaybackUiState,
    onTogglePlay: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Long) -> Unit,
    onPickAudio: () -> Unit,
    modifier: Modifier = Modifier,
    glassBacked:Boolean=false,
    landscapeSingleRow:Boolean=false
) {
    val palette=LocalVexoPalette.current
    val maxDur=playback.durationMs.coerceAtLeast(1L).toFloat()
    var scrub by remember(playback.queue.getOrNull(playback.currentIndex)?.id){mutableStateOf<Float?>(null)}
    val pos=(scrub?:playback.positionMs.toFloat()).coerceIn(0f,maxDur)
    val enabled=playback.durationMs>0
    val seek by rememberUpdatedState(onSeek)
    val shortWorkspace=StudioLayoutPolicy.compactVerticalWorkspace(LocalConfiguration.current.screenHeightDp.toFloat())
    BoxWithConstraints(modifier){
    val transportWidth=maxWidth.value
    val compact=StudioLayoutPolicy.compactTransport(transportWidth)||shortWorkspace
    val landscapeMode = if (landscapeSingleRow) {
        StudioLayoutPolicy.landscapeTransport(transportWidth, LocalDensity.current.fontScale)
    } else LandscapeTransportMode.STACKED
    if (landscapeMode != LandscapeTransportMode.STACKED) {
        Row(Modifier.fillMaxWidth().background(palette.panel).padding(horizontal=3.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(2.dp)){
            val hasTracks=playback.queue.isNotEmpty()
            StudioIconButton(StudioIcons.Import,"Import audio",onPickAudio,tint=palette.accent)
            StudioIconButton(StudioIcons.Previous,"Previous track",onPrev,enabled=hasTracks)
            StudioIconButton(if(playback.isPlaying)StudioIcons.Pause else StudioIcons.Play,if(playback.isPlaying)"Pause" else "Play",onTogglePlay,enabled=hasTracks,tint=palette.accent)
            StudioIconButton(StudioIcons.Next,"Next track",onNext,enabled=hasTracks)
            if (landscapeMode == LandscapeTransportMode.SINGLE_ELAPSED || landscapeMode == LandscapeTransportMode.SINGLE_BOTH) {
                Text(formatDuration(pos.toLong()), style = MaterialTheme.typography.labelSmall, color = palette.accent, maxLines = 1)
            }
            key(playback.queue.getOrNull(playback.currentIndex)?.id){
                CompactStudioSlider(label="Playback position",value=pos,onChange={scrub=it},modifier=Modifier.weight(1f).height(40.dp),max=maxDur,enabled=enabled,onCommit={scrub?.let{seek(it.toLong())};scrub=null},onCancel={scrub=null})
            }
            if (landscapeMode == LandscapeTransportMode.SINGLE_BOTH) {
                Text(formatDuration(playback.durationMs), style = MaterialTheme.typography.labelSmall, color = palette.textSecondary, maxLines = 1)
            }
        }
    }else{
    Column(Modifier.fillMaxWidth().padding(horizontal=3.dp,vertical=if(compact)1.dp else 3.dp).clip(palette.playerShape).background(if(glassBacked)Color.Transparent else palette.glassPanel,palette.playerShape).border(1.dp,palette.border.copy(alpha=.8f),palette.playerShape).padding(horizontal=if(compact)5.dp else 10.dp,vertical=if(compact)1.dp else 4.dp)){
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
            Column(Modifier.weight(1f)){
                Text(if(playback.importTotal>0)"Importing ${playback.importCompleted}/${playback.importTotal}" else if(playback.queue.isEmpty())"Import music" else playback.trackMeta.title,style=MaterialTheme.typography.bodySmall,fontWeight=FontWeight.SemiBold,color=palette.textPrimary,maxLines=1,overflow=TextOverflow.Ellipsis)
                if(!compact)Text(if(playback.queue.isEmpty())"Select audio" else playback.trackMeta.artist,style=MaterialTheme.typography.labelSmall,color=palette.textSecondary,maxLines=1,overflow=TextOverflow.Ellipsis)
            }
            val hasTracks = playback.queue.isNotEmpty()
            StudioIconButton(StudioIcons.Import, "Import audio", onPickAudio, tint = palette.accent)
            StudioIconButton(StudioIcons.Previous, "Previous track", onPrev, enabled = hasTracks)
            StudioIconButton(if (playback.isPlaying) StudioIcons.Pause else StudioIcons.Play,
                if (playback.isPlaying) "Pause" else "Play", onTogglePlay, enabled = hasTracks, tint = palette.accent)
            StudioIconButton(StudioIcons.Next, "Next track", onNext, enabled = hasTracks)
        }
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
            Text(formatDuration(pos.toLong()),style=MaterialTheme.typography.labelSmall,color=palette.accent)
            key(playback.queue.getOrNull(playback.currentIndex)?.id) {
                CompactStudioSlider(
                    label = "Playback position",
                    value = pos,
                    onChange = { scrub = it },
                    modifier = Modifier.weight(1f).height(if (compact) 28.dp else 32.dp),
                    max = maxDur,
                    enabled = enabled,
                    onCommit = { scrub?.let { seek(it.toLong()) }; scrub = null },
                    onCancel = { scrub = null }
                )
            }
            Text(formatDuration(playback.durationMs),style=MaterialTheme.typography.labelSmall,color=palette.textSecondary)
        }
    }
    }
    }
}

@UnstableApi
@Composable
private fun StudioWorkspacePanel(
    vm: StudioViewModel,
    uiState: StudioUiState,
    settings: AppSettings,
    onPickImage: () -> Unit,
    onImportPreset: () -> Unit,
    onExportPreset: () -> Unit,
    modifier: Modifier = Modifier,
    glassBacked:Boolean=false,
    compactLandscape:Boolean=false,
    layerTabState: SaveableStateHolder
) {
    val palette = LocalVexoPalette.current
    Column(modifier = modifier.background(if(glassBacked)Color.Transparent else palette.glassPanel).clipToBounds()) {
        Box(Modifier.weight(1f).fillMaxWidth().clipToBounds().studioPaneEnter(
            uiState.studioTab, enabled = uiState.studioTab != StudioTab.PRESETS
        )) {
        when (uiState.studioTab) {
            StudioTab.LAYERS -> layerTabState.SaveableStateProvider("layer-tab") {
                LayersTab(vm = vm, uiState = uiState)
            }
            StudioTab.PROPERTIES -> PropertiesTab(vm = vm, uiState = uiState, settings = settings,compactLandscape=compactLandscape)
            StudioTab.ASSETS -> AssetsTab(vm = vm, uiState = uiState, onPickImage = onPickImage)
            StudioTab.PRESETS -> PresetsTab(vm = vm, onImportPreset = onImportPreset, onExportPreset = onExportPreset)
        }
        }
    }
}

@UnstableApi
@Composable
private fun LayersTab(
    vm: StudioViewModel,
    uiState: StudioUiState
) {
    val palette = LocalVexoPalette.current
    var showAddLayerDialog by remember { mutableStateOf(false) }
    var renameComp by remember{mutableStateOf(false)}
    var deleteComp by remember{mutableStateOf(false)}
    var renameLayerTarget by remember { mutableStateOf<LayerNode?>(null) }
    var deleteLayerTarget by remember { mutableStateOf<LayerNode?>(null) }
    var moveTarget by remember { mutableStateOf<LayerNode?>(null) }
    var groupTarget by remember { mutableStateOf<LayerNode?>(null) }
    var searchOpen by remember { mutableStateOf(false) }
    var layerQuery by remember { mutableStateOf("") }
    var timeline by rememberSaveable(uiState.project.id){mutableStateOf(false)}
    var multi by rememberSaveable(uiState.project.id,uiState.selectedCompositionIndex){mutableStateOf(false)}
    var selectedIds by rememberSaveable(
        uiState.project.id, uiState.selectedCompositionIndex,
        stateSaver = listSaver<Set<String>, String>(save = { it.toList() }, restore = { it.toSet() })
    ) { mutableStateOf(emptySet<String>()) }
    var confirmBatchDelete by remember{mutableStateOf(false)}
    var batchGroup by remember{mutableStateOf(false)}
    var batchMove by remember{mutableStateOf(false)}
    var batchPrecompose by remember{mutableStateOf(false)}
    var batchSurface by rememberSaveable(uiState.project.id, uiState.selectedCompositionIndex) { mutableStateOf(false) }

    val activeComp = uiState.project.compositions.firstOrNull { it.index == uiState.selectedCompositionIndex }
        ?: uiState.project.compositions.first()

    val validIds=selectedIds.intersect(activeComp.layers.map{it.common.id}.toSet())
    val visibleLayers=activeComp.layers.filter{layerQuery.isBlank()||it.common.name.contains(layerQuery,true)||it.common.groupName.contains(layerQuery,true)||it.type.label.contains(layerQuery,true)}
    Column(modifier = Modifier.fillMaxSize()) {
        if (multi) {
            LayerSelectionScreen(
                layers = activeComp.layers,
                initialQuery = layerQuery,
                selectedIds = validIds,
                onSelectionChange = { selectedIds = it },
                canMove = uiState.project.compositions.size > 1,
                onGroup = { batchGroup = true },
                onMove = { batchMove = true },
                onPrecompose = { batchPrecompose = true },
                onProjectSurface = { if (vm.createSurfaceLayer(validIds)) { multi = false; selectedIds = emptySet() } },
                onApplySurface = { batchSurface = true },
                onAction = { action ->
                    if (action == BatchLayerAction.DELETE) confirmBatchDelete = true
                    else vm.batchEditLayers(validIds, action)
                },
                onClose = { multi = false; selectedIds = emptySet() }
            )
            return@Column
        }
        var compositionMenu by remember { mutableStateOf(false) }
        var showDependencies by remember{mutableStateOf(false)}
        Row(Modifier.fillMaxWidth().padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            Box(Modifier.weight(1f)) {
                Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(palette.buttonShape)
                    .clickable(role = Role.Button, onClickLabel = "Choose composition") { compositionMenu = true }
                    .padding(start = 8.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    PanelText(activeComp.name, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyMedium)
                    Icon(StudioIcons.ChevronDown, null, tint = palette.textSecondary, modifier = Modifier.size(18.dp))
                }
                DropdownMenu(expanded = compositionMenu, onDismissRequest = { compositionMenu = false }) {
                    uiState.project.compositions.forEach { comp -> DropdownMenuItem(text = { Text(comp.name) }, onClick = { vm.selectComposition(comp.index); compositionMenu = false }) }
                    DropdownMenuItem(text = { Text("New composition") }, onClick = { vm.addComposition(); compositionMenu = false })
                    DropdownMenuItem(text={Text("Rename composition")},onClick={compositionMenu=false;renameComp=true})
                    DropdownMenuItem(text={Text("Duplicate composition")},onClick={compositionMenu=false;vm.duplicateComposition(activeComp.index)})
                    DropdownMenuItem(text={Text("Composition connections")},onClick={compositionMenu=false;showDependencies=true})
                    if(activeComp.index!=0)DropdownMenuItem(text={Text("Delete composition",color=palette.danger)},onClick={compositionMenu=false;deleteComp=true})
                }
            }
            TextButton(onClick = { searchOpen = !searchOpen; if (!searchOpen) layerQuery = "" }) {
                PanelText(if (searchOpen) "Close" else "Find", color = palette.textSecondary)
            }
            if (uiState.clipboardLayerType != null) {
                TextButton(onClick = vm::pasteLayer) { PanelText("Paste", color = palette.textSecondary) }
            }
            TextButton(onClick = { showAddLayerDialog = true }) {
                Icon(Icons.Default.Add, null, tint = palette.accent, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                PanelText("Layer", color = palette.accent)
            }
        }
        if(showDependencies){
            val nodes=uiState.project.compositions.associateBy{it.index}
            val uses=activeComp.layers.flatMap{l->com.vexo.studio.engine.scene.SceneGraph.referencesOf(l.config).map{it to l.common.name}}.distinct()
            val parents=uiState.project.compositions.filter{it.index!=activeComp.index&&it.layers.any{l->activeComp.index in com.vexo.studio.engine.scene.SceneGraph.referencesOf(l.config)}}
            AlertDialog(onDismissRequest={showDependencies=false},title={Text("COMPOSITION CONNECTIONS")},text={
                Column(Modifier.fillMaxWidth().heightIn(max=320.dp).verticalScroll(rememberScrollState())){
                    Text("SOURCES",color=palette.accent,style=MaterialTheme.typography.labelMedium)
                    if(uses.isEmpty())Text("No composition sources",style=MaterialTheme.typography.bodySmall)
                    uses.forEach{(id,label)->
                        val node=nodes[id]
                        TextButton(enabled=node!=null,onClick={vm.selectComposition(id);showDependencies=false}){Text(label+" → "+(node?.name?:"Missing composition "+id),color=if(node==null)palette.danger else palette.textPrimary)}
                    }
                    Text("USED BY",color=palette.accent,style=MaterialTheme.typography.labelMedium)
                    if(parents.isEmpty())Text("No incoming references",style=MaterialTheme.typography.bodySmall)
                    parents.forEach{node->TextButton(onClick={vm.selectComposition(node.index);showDependencies=false}){Text(node.name)}}
                }
            },confirmButton={TextButton(onClick={showDependencies=false}){Text("CLOSE")}})
        }
        var canvasOpen by rememberSaveable(uiState.project.id) { mutableStateOf(false) }
        var cameraOpen by rememberSaveable(uiState.project.id) { mutableStateOf(false) }
        val showProjectControls = activeComp.index == 0
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(Modifier.selectableGroup(), verticalAlignment = Alignment.CenterVertically) {
                LayerViewTab("Layers", !timeline) { timeline = false }
                LayerViewTab("Timeline", timeline) { timeline = true }
            }
            if (!timeline) {
                TextButton(onClick = { multi = true; selectedIds = emptySet() }) {
                    PanelText("Multi-select", color = palette.accent)
                }
            }
            if (showProjectControls) {
                TextButton(onClick = { canvasOpen = !canvasOpen }) {
                    PanelText("Canvas background", color = palette.textPrimary)
                }
                TextButton(onClick = { cameraOpen = true }) {
                    val enabled = uiState.project.canvas.camera.enabled
                    PanelText("Project camera", color = palette.textPrimary)
                    Spacer(Modifier.width(6.dp))
                    PanelText(
                        if (enabled) "On" else "Off", style = MaterialTheme.typography.labelSmall,
                        color = if (enabled) palette.accent else palette.textSecondary
                    )
                }
            }
        }
        if (showProjectControls && canvasOpen) {
            CanvasBackgroundDialog(
                uiState.project.id, uiState.project.canvas,
                onDismiss = { canvasOpen = false },
                onApply = { vm.setCanvasBackground(it); canvasOpen = false }
            )
        }
        if (showProjectControls && cameraOpen) {
            ProjectCameraDialog(
                uiState.project.canvas.camera,
                uiState.project.audioProviders.map { it.index },
                onDismiss = { cameraOpen = false },
                onApply = { vm.setProjectCamera(it); cameraOpen = false }
            )
        }
        if (timeline) {
            LayerTimelinePanel(vm, uiState, activeComp)
            return@Column
        }
        if (searchOpen) CompactStudioSearch(
            layerQuery, { layerQuery = it.take(80) }, "Search layers",
            Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp)
        )
        LazyColumn(
            modifier = Modifier
                .weight(1f).fillMaxWidth()
                .padding(horizontal = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(visibleLayers, key = { it.common.id }) { layer ->
                val isSelected = layer.common.id == uiState.selectedLayerId
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(palette.shape)
                        .background(if (isSelected) palette.glassElevated else palette.glassPanel,palette.shape)
                        .border(1.dp, if (isSelected) palette.accent else palette.border, palette.shape)
                        .clickable { vm.selectLayer(layer.common.id); vm.selectStudioTab(StudioTab.PROPERTIES) }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            vm.updateLayer(layer.common.id) {
                                it.copy(common = it.common.copy(visible = !it.common.visible))
                            }
                        },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            if (layer.common.visible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                            "Toggle visibility",
                            tint = if (layer.common.visible) palette.accent else palette.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f).padding(horizontal = 6.dp)) {
                        Text(
                            text = layer.common.name,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = layer.type.label + if(layer.common.groupName.isBlank()) "" else " · "+layer.common.groupName,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary,
                            maxLines = 1
                        )
                    }
                    val layerIndex=activeComp.layers.indexOfFirst{it.common.id==layer.common.id}
                    IconButton(onClick={vm.moveLayer(layer.common.id,-1)},enabled=layerIndex>0&&!layer.common.locked,modifier=Modifier.size(36.dp)){
                        Icon(Icons.Default.ArrowUpward,"Move layer up",tint=if(layerIndex>0&&!layer.common.locked)palette.textPrimary else palette.border,modifier=Modifier.size(18.dp))
                    }
                    IconButton(onClick={vm.moveLayer(layer.common.id,1)},enabled=layerIndex in 0 until activeComp.layers.lastIndex&&!layer.common.locked,modifier=Modifier.size(36.dp)){
                        Icon(Icons.Default.ArrowDownward,"Move layer down",tint=if(layerIndex in 0 until activeComp.layers.lastIndex&&!layer.common.locked)palette.textPrimary else palette.border,modifier=Modifier.size(18.dp))
                    }
                    var menu by remember { mutableStateOf(false) }
                    Box {
                        IconButton(onClick = { menu = true }, modifier = Modifier.size(40.dp)) { Icon(Icons.Default.MoreVert, "Layer actions", tint = palette.textSecondary) }
                        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                            DropdownMenuItem(text = { Text(if(layer.common.locked) "Unlock" else "Lock") }, onClick = { menu = false; vm.updateLayer(layer.common.id) { it.copy(common = it.common.copy(locked = !it.common.locked)) } })
                            DropdownMenuItem(text = { Text("Rename") }, onClick = { menu = false; renameLayerTarget = layer })
                            DropdownMenuItem(text = { Text("Duplicate") }, onClick = { menu = false; vm.duplicateLayer(layer.common.id) })
                            DropdownMenuItem(text={Text("Copy layer")},onClick={menu=false;vm.copyLayer(layer.common.id)})
                            if(!layer.common.locked){
                                DropdownMenuItem(text={Text("Group label")},onClick={menu=false;groupTarget=layer})
                                if(uiState.project.compositions.size>1)DropdownMenuItem(text={Text("Move to composition")},onClick={menu=false;moveTarget=layer})
                            }
                            if(!layer.common.locked&&uiState.clipboardLayerType!=null)DropdownMenuItem(text={Text("Paste transform")},onClick={menu=false;vm.pasteLayerStyle(layer.common.id,true)})
                            if(!layer.common.locked&&uiState.clipboardLayerType==layer.type)DropdownMenuItem(text={Text("Paste style")},onClick={menu=false;vm.pasteLayerStyle(layer.common.id,false)})
                            DropdownMenuItem(text = { Text("Delete", color = palette.danger) }, onClick = { menu = false; deleteLayerTarget = layer })
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    if(confirmBatchDelete)AlertDialog(onDismissRequest={confirmBatchDelete=false},title={Text("DELETE SELECTED LAYERS?")},text={Text("Locked layers are kept. Keyframes belonging to deleted layers will be removed.")},confirmButton={TextButton(onClick={vm.batchEditLayers(validIds,com.vexo.studio.engine.scene.BatchLayerAction.DELETE);selectedIds=emptySet();confirmBatchDelete=false}){Text("DELETE")}},dismissButton={TextButton(onClick={confirmBatchDelete=false}){Text("CANCEL")}})
    if (batchSurface) {
        var surface by rememberSaveable(stateSaver = SurfaceProjectionDraftSaver) { mutableStateOf(WallPerspective) }
        AlertDialog(
            onDismissRequest = { batchSurface = false },
            title = { Text("APPLY PERSPECTIVE TO LAYERS") },
            text = {
                Column(Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState())) {
                    Text("Applies one perspective to unlocked selected layers without changing their order. The preview updates on Apply.")
                    SurfaceProjectionControls(surface, onChange = { next, _ -> surface = next }, canvasAspect = uiState.project.canvas.aspectRatio.widthRatio.toFloat() / uiState.project.canvas.aspectRatio.heightRatio)
                }
            },
            confirmButton = { TextButton(onClick = { vm.applySurfaceToLayers(validIds, surface); batchSurface = false }) { Text("APPLY") } },
            dismissButton = {
                Row {
                    TextButton(onClick = { vm.applySurfaceToLayers(validIds, null); batchSurface = false }) { Text("CLEAR") }
                    TextButton(onClick = { batchSurface = false }) { Text("CANCEL") }
                }
            }
        )
    }
    if(batchGroup||batchPrecompose){
        var name by remember(batchPrecompose){mutableStateOf("")}
        AlertDialog(onDismissRequest={batchGroup=false;batchPrecompose=false},title={Text(if(batchPrecompose)"PRECOMPOSE LAYERS" else "GROUP SELECTED LAYERS")},text={
            Column{
                Text(if(batchPrecompose)"Consecutive unlocked normal-alpha layers become a nested composition. Backdrop blending and preview resolution can change; undo is available." else "Apply a shared group label to unlocked selected layers.",style=MaterialTheme.typography.bodySmall)
                OutlinedTextField(name,{name=it.take(80)},singleLine=true,label={Text("Name")})
            }
        },confirmButton={TextButton(onClick={if(batchPrecompose)vm.precomposeLayers(validIds,name)else vm.labelLayers(validIds,name);batchGroup=false;batchPrecompose=false}){Text("APPLY")}},dismissButton={TextButton(onClick={batchGroup=false;batchPrecompose=false}){Text("CANCEL")}})
    }
    if(batchMove)AlertDialog(onDismissRequest={batchMove=false},title={Text("MOVE SELECTED LAYERS")},text={
        Column(Modifier.heightIn(max=320.dp).verticalScroll(rememberScrollState())){
            uiState.project.compositions.filter{it.index!=activeComp.index}.forEach{comp->TextButton(onClick={vm.moveSelectedLayers(validIds,comp.index);batchMove=false}){Text(comp.name)}}
        }
    },confirmButton={TextButton(onClick={batchMove=false}){Text("CANCEL")}})
    groupTarget?.let{layer->
        var name by remember(layer.common.id){mutableStateOf(layer.common.groupName)}
        AlertDialog(onDismissRequest={groupTarget=null},title={Text("GROUP LABEL")},text={OutlinedTextField(name,{name=it.take(80)},label={Text("Group (blank to clear)")},singleLine=true)},confirmButton={TextButton(onClick={vm.updateLayer(layer.common.id){it.copy(common=it.common.copy(groupName=name.trim()))};groupTarget=null}){Text("SAVE")}},dismissButton={TextButton(onClick={groupTarget=null}){Text("CANCEL")}})
    }
    moveTarget?.let{layer->
        AlertDialog(onDismissRequest={moveTarget=null},title={Text("MOVE TO COMPOSITION")},text={Column(Modifier.heightIn(max=320.dp).verticalScroll(rememberScrollState())){uiState.project.compositions.filter{it.index!=activeComp.index}.forEach{comp->TextButton(onClick={vm.moveLayerToComposition(layer.common.id,comp.index);moveTarget=null}){Text(comp.name)}}}},confirmButton={TextButton(onClick={moveTarget=null}){Text("CANCEL")}})
    }
    if(renameComp){
        var name by remember{mutableStateOf(activeComp.name)}
        AlertDialog(onDismissRequest={renameComp=false},title={Text("RENAME COMPOSITION")},text={OutlinedTextField(name,{name=it},singleLine=true)},confirmButton={TextButton(onClick={vm.renameComposition(activeComp.index,name);renameComp=false}){Text("SAVE")}},dismissButton={TextButton(onClick={renameComp=false}){Text("CANCEL")}})
    }
    if(deleteComp)AlertDialog(onDismissRequest={deleteComp=false},title={Text("DELETE COMPOSITION?")},text={Text("Referenced compositions are protected from deletion.")},confirmButton={TextButton(onClick={vm.deleteComposition(activeComp.index);deleteComp=false}){Text("DELETE")}},dismissButton={TextButton(onClick={deleteComp=false}){Text("CANCEL")}})
    if (showAddLayerDialog) {
        var showEffects by rememberSaveable { mutableStateOf(false) }
        var effectWarning by remember { mutableStateOf(false) }
        val effectTarget = activeComp.layers.firstOrNull {
            it.common.id == uiState.selectedLayerId && it.common.visible && !it.common.locked
        }
        AlertDialog(
            onDismissRequest = { showAddLayerDialog = false },
            title = { Text("ADD LAYER OR EFFECT", style = MaterialTheme.typography.titleMedium) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = !showEffects, onClick = { showEffects = false },
                            label = { Text("Layers") }, modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = showEffects, onClick = { showEffects = true },
                            label = { Text("Creative FX") }, modifier = Modifier.weight(1f)
                        )
                    }
                    key(showEffects) {
                        Column(Modifier.heightIn(max = 300.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (showEffects) {
                                if (effectTarget == null) {
                                    Text("Select a visible, unlocked layer first.", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                                } else {
                                    Text("Apply to ${effectTarget.common.name}", style = MaterialTheme.typography.labelMedium,
                                        color = palette.accent, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    CreativeLayerEffectRows {
                                        if (vm.addCreativeLayerEffect(it)) showAddLayerDialog = false
                                        else effectWarning = true
                                    }
                                    if (effectWarning) {
                                        Text("Cannot apply to this layer. Check its blend mode and composition space.",
                                            style = MaterialTheme.typography.labelSmall, color = palette.danger)
                                    }
                                    Box(Modifier.fillMaxWidth().background(palette.panelElevated, palette.shape)
                                        .border(1.dp, palette.border, palette.shape)
                                        .clickable { vm.addGlowLayer(); showAddLayerDialog = false }.padding(12.dp)) {
                                        Text("Glow", style = MaterialTheme.typography.labelMedium, color = palette.textPrimary)
                                    }
                                }
                            } else {
                                LayerType.entries.forEach { type ->
                                    Box(Modifier.fillMaxWidth().border(1.dp, palette.border, palette.shape)
                                        .background(palette.glassPanel, palette.shape).clickable {
                                            vm.addLayer(type)
                                            vm.selectStudioTab(StudioTab.PROPERTIES)
                                            showAddLayerDialog = false
                                        }.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                        Text(type.label.uppercase(), style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAddLayerDialog = false }) { Text("CLOSE") }
            }
        )
    }

    renameLayerTarget?.let { target ->
        var text by remember { mutableStateOf(target.common.name) }
        AlertDialog(
            onDismissRequest = { renameLayerTarget = null },
            title = { Text("RENAME LAYER") },
            text = {
                OutlinedTextField(value = text, onValueChange = { text = it }, singleLine = true)
            },
            confirmButton = {
                TextButton(onClick = {
                    if (text.isNotBlank()) {
                        vm.updateLayer(target.common.id) {
                            it.copy(common = it.common.copy(name = text.trim()))
                        }
                    }
                    renameLayerTarget = null
                }) { Text("SAVE") }
            },
            dismissButton = {
                TextButton(onClick = { renameLayerTarget = null }) { Text("CANCEL") }
            }
        )
    }

    deleteLayerTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteLayerTarget = null },
            title = { Text("DELETE LAYER?") },
            text = { Text("Remove \"${target.common.name}\" from ${activeComp.name}?") },
            confirmButton = {
                TextButton(onClick = {
                    vm.deleteLayer(target.common.id)
                    deleteLayerTarget = null
                }) { Text("DELETE", color = palette.danger) }
            },
            dismissButton = {
                TextButton(onClick = { deleteLayerTarget = null }) { Text("CANCEL") }
            }
        )
    }
}

@Composable
private fun LayerViewTab(label: String, selected: Boolean, onClick: () -> Unit) {
    val palette = LocalVexoPalette.current
    Box(
        Modifier.heightIn(min = 48.dp).clip(palette.buttonShape)
            .selectable(selected, role = Role.Tab, onClick = onClick).padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        PanelText(
            label, color = if (selected) palette.accent else palette.textSecondary,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.clip(palette.buttonShape)
                .background(if (selected) palette.accent.copy(alpha = .12f) else Color.Transparent)
                .padding(horizontal = 8.dp, vertical = 5.dp)
        )
    }
}

@UnstableApi
@Composable
private fun PropertiesTab(
    vm: StudioViewModel,
    uiState: StudioUiState,
    settings: AppSettings,
    compactLandscape:Boolean=false,
    startProvider:Boolean=false,
    editorial: Boolean = false,
) {
    val palette = LocalVexoPalette.current
    var editTarget by rememberSaveable(uiState.selectedLayerId, startProvider) { mutableStateOf(if (startProvider) "PROVIDER" else "LAYER") } // LAYER or PROVIDER
    val sectionSaver = remember {
        listSaver<SnapshotStateMap<String, Boolean>, String>(
            save = { state -> state.filterValues { it }.keys.toList() },
            restore = { open -> mutableStateMapOf(*open.map { it to true }.toTypedArray()) }
        )
    }
    val expandedSections = rememberSaveable(uiState.project.id, uiState.selectedLayerId, editTarget, saver = sectionSaver) {
        mutableStateMapOf<String, Boolean>()
    }
    var propertyQuery by rememberSaveable(uiState.project.id,editTarget){mutableStateOf("")}
    var landscapeSearchOpen by rememberSaveable{mutableStateOf(false)}
    val inspectorScroll = rememberScrollState()
    LaunchedEffect(editTarget) { if (editorial) inspectorScroll.scrollTo(0) }
    val anchorState=remember(uiState.project.id,uiState.selectedLayerId,uiState.selectedProviderIndex,editTarget){mutableStateOf<VexoProject?>(null)}

    fun beginDrag() {
        if(anchorState.value==null)anchorState.value=uiState.project
    }

    fun endDrag() {
        val previous=anchorState.value
        anchorState.value=null
        previous?.let{vm.commitUndoSnapshot(it)}
    }

    // Share the same anchor with disposal, so a completed drag cannot commit twice.
    DisposableEffect(anchorState){onDispose{
        val previous=anchorState.value
        anchorState.value=null
        previous?.let{vm.commitUndoSnapshot(it)}
    }}
    CompositionLocalProvider(
        LocalInspectorQuery provides propertyQuery,
        LocalCompactInspectorLabels provides true,
        LocalAuralisControlChrome provides editorial
    ){
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(inspectorScroll)
            .padding(horizontal = if (editorial) 0.dp else 6.dp, vertical = if (editorial) 2.dp else 6.dp),
        verticalArrangement = Arrangement.spacedBy(if (editorial) 10.dp else 5.dp)
    ) {
        if (editorial) {
            AuralisInspectorToolbar(editTarget, { editTarget = it; propertyQuery = "" }, propertyQuery,
                { propertyQuery = it.take(80) })
        } else {
        Row(Modifier.fillMaxWidth(),horizontalArrangement = Arrangement.spacedBy(4.dp),verticalAlignment=Alignment.CenterVertically) {
            listOf("LAYER", "PROVIDER").forEach { mode ->
                val active = editTarget == mode
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("property_target_${mode.lowercase()}")
                        .border(1.dp, if (active) palette.accent else palette.border, palette.shape)
                        .background(if (active) palette.accent else palette.glassPanel, palette.shape)
                        .clickable { editTarget = mode }
                        .padding(vertical = if(compactLandscape)10.dp else 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (mode == "LAYER") "LAYER" else "AUDIO",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) palette.accentOn else palette.textPrimary
                    )
                }
            }
            if(compactLandscape)IconButton(onClick={landscapeSearchOpen=!landscapeSearchOpen;if(!landscapeSearchOpen)propertyQuery=""},modifier=Modifier.size(44.dp)){
                Icon(StudioIcons.Search,"Search properties",tint=if(landscapeSearchOpen)palette.accent else palette.textSecondary,modifier=Modifier.size(18.dp))
            }
        }

        if(!compactLandscape||landscapeSearchOpen||propertyQuery.isNotBlank())Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
            CompactStudioSearch(propertyQuery,{propertyQuery=it.take(80)},"Find a control",Modifier.weight(1f))
        }
        if(propertyQuery.isNotBlank())Text("Matching sections",style=MaterialTheme.typography.labelSmall,color=palette.textSecondary)
        }
        if (editTarget == "PROVIDER") {
            AudioProviderEditorSection(
                vm = vm,
                uiState = uiState,
                settings = settings,
                expandedSections = expandedSections,
                onBeginDrag = ::beginDrag,
                onEndDrag = ::endDrag,
                compactLandscape=compactLandscape,
                editorialScroll=inspectorScroll.takeIf { editorial }
            )
            return@Column
        }

        val layer = uiState.project.compositions.firstOrNull { it.index == uiState.selectedCompositionIndex }?.layers?.firstOrNull { it.common.id == uiState.selectedLayerId }
        if (layer == null) {
            Text(
                "Select or add a layer in the Layers tab to edit properties.",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary,
                modifier = Modifier.padding(16.dp)
            )
            return@Column
        }

        if (layer.common.locked) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, palette.danger)
                    .background(palette.glassPanel, palette.shape)
                    .padding(10.dp)
            ) {
                Text("LAYER LOCKED — Unlock in Layers tab to edit.", style = MaterialTheme.typography.labelSmall, color = palette.danger)
            }
            return@Column
        }

        if (editorial) {
            AuralisInspectorContext(layer.type.label, layer.common.name)
        } else {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(layer.common.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(layer.type.label, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                }
                TextButton(onClick = { vm.selectStudioTab(StudioTab.LAYERS) }) { Text("Layers") }
            }
        }
        val sections = mutableListOf<InspectorSection>()
        fun addSection(title: String, expanded: Boolean, onToggle: () -> Unit, content: @Composable () -> Unit) {
            sections.add(InspectorSection(title, expanded, onToggle, content))
        }
        addSection(
            title = "Surface Projection / 3D Perspective",
            expanded = expandedSections["surfaceProjection"] ?: (expandedSections.isEmpty() && layer.common.surfaceProjection != null),
            onToggle = {
                if (expandedSections.isEmpty() && layer.common.surfaceProjection != null) expandedSections["surfaceProjection"] = true
                toggleAccordion(expandedSections, "surfaceProjection")
            }
        ) {
            val projection = layer.common.surfaceProjection
            StudioToggleRow("Surface Projection", projection != null) { enabled ->
                vm.applySurfaceToLayers(setOf(layer.common.id), if (enabled) com.vexo.studio.model.SurfaceProjection() else null)
            }
            if (projection != null) {
                SurfaceProjectionControls(projection, onChange = { next, immediate ->
                    if (immediate) endDrag() else beginDrag()
                    vm.updateLayer(layer.common.id, immediate) { it.copy(common = it.common.copy(surfaceProjection = next)) }
                }, onCommit = ::endDrag, canvasAspect = uiState.project.canvas.aspectRatio.widthRatio.toFloat() / uiState.project.canvas.aspectRatio.heightRatio)
            }
        }
        // Section 1: Transform & Blend
        addSection(
            title = "General & Transform",
            expanded = expandedSections["transform"] ?: (expandedSections.isEmpty() && layer.common.surfaceProjection == null),
            onToggle = {
                if (expandedSections.isEmpty() && layer.common.surfaceProjection != null) expandedSections["transform"] = false
                toggleAccordion(expandedSections, "transform")
            }
        ) {
            StudioToggleRow(
                label = "Visible",
                checked = layer.common.visible,
                onCheckedChange = { vis ->
                    vm.updateLayer(layer.common.id) { it.copy(common = it.common.copy(visible = vis)) }
                }
            )
            StudioChipSelector(
                label = "Blend Mode",
                options = BlendMode.entries,
                selected = layer.common.blendMode,
                optionLabel = { it.label },
                onSelect = { bm ->
                    vm.updateLayer(layer.common.id) { it.copy(common = it.common.copy(blendMode = bm)) }
                }
            )
            RegisteredSlider("opacity", layer.common.opacity, settings.showPropertyHelpHints, { v ->
                beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(common = it.common.copy(opacity = v)) }
            }, ::endDrag)
            PreciseLayerPlacement(layer.common, uiState.project) { x, y ->
                endDrag()
                vm.updateLayer(layer.common.id) { current ->
                    if (current.common.locked) current else current.copy(common = current.common.copy(
                        posX = x?.invoke(current.common.posX) ?: current.common.posX,
                        posY = y?.invoke(current.common.posY) ?: current.common.posY
                    ))
                }
            }
            // Preserve normalized position editing and its existing keyframe/measure units.
            RegisteredSlider("posX", layer.common.posX, settings.showPropertyHelpHints, { v ->
                beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(common = it.common.copy(posX = v)) }
            }, ::endDrag)
            RegisteredSlider("posY", layer.common.posY, settings.showPropertyHelpHints, { v ->
                beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(common = it.common.copy(posY = v)) }
            }, ::endDrag)
            StudioToggleRow("Uniform Scale", layer.common.scaleIsUniform) { v -> vm.updateLayer(layer.common.id) { it.copy(common = it.common.copy(scaleIsUniform = v,scaleY=if(v)it.common.scaleX else it.common.scaleY)) } }
            StudioChipSelector("Anchor X", com.vexo.studio.model.AnchorMode.entries, layer.common.anchorX, { it.name }) { v -> vm.updateLayer(layer.common.id) { it.copy(common=it.common.copy(anchorX=v)) } }
            StudioChipSelector("Anchor Y", com.vexo.studio.model.AnchorMode.entries, layer.common.anchorY, { it.name }) { v -> vm.updateLayer(layer.common.id) { it.copy(common=it.common.copy(anchorY=v)) } }
            StudioSlider("Pivot X", layer.common.alignmentX, 0f, 1f, 0.5f, "", 0.01f, onValueChange = { v -> beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(common = it.common.copy(alignmentX = v)) } }, onCommit = ::endDrag)
            StudioSlider("Pivot Y", layer.common.alignmentY, 0f, 1f, 0.5f, "", 0.01f, onValueChange = { v -> beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(common = it.common.copy(alignmentY = v)) } }, onCommit = ::endDrag)
            RegisteredSlider("scaleX", layer.common.scaleX, settings.showPropertyHelpHints, { v ->
                beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(common = it.common.copy(scaleX = v,scaleY=if(it.common.scaleIsUniform)v else it.common.scaleY)) }
            }, ::endDrag)
            if(layer.common.scaleIsUniform)Text("Scale Y follows Scale X",style=MaterialTheme.typography.labelSmall,color=palette.textSecondary)
            else RegisteredSlider("scaleY", layer.common.scaleY, settings.showPropertyHelpHints, { v ->
                beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(common = it.common.copy(scaleY = v)) }
            }, ::endDrag)
            RegisteredSlider("rotationDeg", layer.common.rotationDeg, settings.showPropertyHelpHints, { v ->
                beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(common = it.common.copy(rotationDeg = v)) }
            }, ::endDrag)
        }

        // Section 2: Audio-Reactive Measures
        addSection(
            title = "Audio reactive",
            expanded = expandedSections["measures"] ?: false,
            onToggle = { toggleAccordion(expandedSections, "measures") }
        ) {
            val ids=uiState.project.audioProviders.map{it.index}
            var binding by rememberSaveable(layer.common.id){mutableStateOf("SCALE")}
            StudioChipSelector("Property",listOf("POSITION","SCALE","ROTATION","OPACITY"),binding,{it}){binding=it}
            val measure=when(binding){
                "POSITION"->layer.common.measurePos
                "ROTATION"->layer.common.measureRot
                "OPACITY"->layer.common.measureOpacity
                else->layer.common.measureScale
            }
            if(binding=="SCALE"&&layer.common.scaleIsUniform)Text("Uniform scale uses Amount X for both axes.",style=MaterialTheme.typography.labelSmall,color=palette.textSecondary)
            val scalar=binding=="ROTATION"||binding=="OPACITY"
            if(binding=="ROTATION")Text("Rotation amount is multiplied by 20 degrees.",style=MaterialTheme.typography.labelSmall,color=palette.textSecondary)
            val range=when(binding){"POSITION"->-.5f.. .5f;"SCALE"->-1f..2f;"ROTATION"->-5f..5f;else->-1f..1f}
            TransformMeasureControls(measure,ids,range,scalar,binding=="SCALE"&&layer.common.scaleIsUniform,::beginDrag,::endDrag){m,record->
                vm.updateLayer(layer.common.id,record){l->
                    l.copy(common=when(binding){
                        "POSITION"->l.common.copy(measurePos=m)
                        "ROTATION"->l.common.copy(measureRot=m)
                        "OPACITY"->l.common.copy(measureOpacity=m)
                        else->l.common.copy(measureScale=m)
                    })
                }
            }
        }

        addSection("Quick layer tools",expandedSections["quick_tools"]==true,{toggleAccordion(expandedSections,"quick_tools")}){
            LayerPresetSavePanel(vm,layer)
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())){
                TextButton(onClick={vm.copyLayer(layer.common.id)}){Text("COPY")}
                TextButton(enabled=uiState.clipboardLayerType!=null,onClick={vm.pasteLayerStyle(layer.common.id,true)}){Text("PASTE TRANSFORM")}
                TextButton(enabled=uiState.clipboardLayerType==layer.type,onClick={vm.pasteLayerStyle(layer.common.id,false)}){Text("PASTE STYLE")}
            }
            TextButton(onClick={vm.resetLayerTransform(layer.common.id)}){Text("RESET TRANSFORM")}
            StudioChipSelector("Horizontal anchor",listOf(0f,.5f,1f),layer.common.posX,{when(it){0f->"Left";1f->"Right";else->"Center"}}){vm.alignLayer(layer.common.id,it,null)}
            StudioChipSelector("Vertical anchor",listOf(0f,.5f,1f),layer.common.posY,{when(it){0f->"Top";1f->"Bottom";else->"Center"}}){vm.alignLayer(layer.common.id,null,it)}
            Text("Positions align the layer pivot, not its visible bounds.",style=MaterialTheme.typography.labelSmall)
        }
        addSection("Layer timing & fades",expandedSections["timing"]==true,{toggleAccordion(expandedSections,"timing")}){
            val playback by vm.playbackState.collectAsState()
            val t=layer.common.timing
            fun timing(edit:(com.vexo.studio.model.LayerTiming)->com.vexo.studio.model.LayerTiming){vm.updateLayer(layer.common.id){l->l.copy(common=l.common.copy(timing=edit(l.common.timing)))}}
            Text("Start / end in seconds. End 0 follows track duration.",style=MaterialTheme.typography.labelSmall)
            TimingNumber("Start",t.startMs){v->timing{it.copy(startMs=v)}}
            TimingNumber("End",t.endMs){v->timing{it.copy(endMs=v)}}
            TimingNumber("Fade in",t.fadeInMs){v->timing{it.copy(fadeInMs=v)}}
            TimingNumber("Fade out",t.fadeOutMs){v->timing{it.copy(fadeOutMs=v)}}
            Row(Modifier.horizontalScroll(rememberScrollState())){
                TextButton(onClick={timing{it.copy(startMs=playback.positionMs)}}){Text("SET IN")}
                TextButton(onClick={timing{it.copy(endMs=playback.positionMs)}}){Text("SET OUT")}
                TextButton(onClick={timing{com.vexo.studio.model.LayerTiming()}}){Text("RESET")}
            }
            if(t.endMs>0&&t.endMs<=t.startMs)Text("End must be after start",color=palette.danger)
        }
        addSection("Keyframe animation",expandedSections["keyframes"]==true,{toggleAccordion(expandedSections,"keyframes")}){
            MotionPresetPanel(vm,layer)
            TransformKeyframePanel(vm,uiState,layer)
        }

        when (val cfg = layer.config) {
            is LayerConfig.Bars -> {
                addSection("Creative spectrum",expandedSections["creative_bars"]==true,{toggleAccordion(expandedSections,"creative_bars")}){
                    SpectrumStyleGallery(layer.common.id,cfg){next->vm.updateLayer(layer.common.id){it.copy(config=next)}}
                    StudioChipSelector("Creative path",com.vexo.studio.model.CreativeSpectrumPath.entries,cfg.creativePath,{it.name}){v->vm.updateLayer(layer.common.id){l->l.copy(config=(l.config as LayerConfig.Bars).copy(creativePath=v,customPathEnabled=false))}}
                    StudioChipSelector("Creative style",com.vexo.studio.model.CreativeSpectrumStyle.entries,cfg.creativeStyle,{it.name.replace('_',' ')}){v->vm.updateLayer(layer.common.id){l->l.copy(config=(l.config as LayerConfig.Bars).copy(creativeStyle=v,segment1=BarsSegmentType.BARS))}}
                    StudioSlider("Line / Outline Width",cfg.creativeStrokeWidth,.25f,24f,2f,"px",.25f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){l->l.copy(config=(l.config as LayerConfig.Bars).copy(creativeStrokeWidth=v))}},onCommit=::endDrag)
                    StudioSlider("Fill Opacity",cfg.creativeFillAlpha,0f,1f,.65f,"",.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){l->l.copy(config=(l.config as LayerConfig.Bars).copy(creativeFillAlpha=v))}},onCommit=::endDrag)
                    StudioSlider("Dot / Tip Size",cfg.creativeTipSize,.25f,3f,1f,"x",.05f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){l->l.copy(config=(l.config as LayerConfig.Bars).copy(creativeTipSize=v))}},onCommit=::endDrag)
                    StudioSlider("Radius",cfg.circleRadius,0.01f,0.8f,0.28f,"",0.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){l->l.copy(config=(l.config as LayerConfig.Bars).copy(circleRadius=v))}},onCommit=::endDrag)
                    StudioSlider("Turns",cfg.pathTurns,0.25f,5.0f,2.0f,"",0.05f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){l->l.copy(config=(l.config as LayerConfig.Bars).copy(pathTurns=v))}},onCommit=::endDrag)
                    CustomSpectrumPathEditor(layer.common.id,cfg){next->vm.updateLayer(layer.common.id){it.copy(config=next)}}
                    StudioSlider("Path Stretch X",cfg.pathStretchX,.1f,3f,1f,"x",.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){l->l.copy(config=(l.config as LayerConfig.Bars).copy(pathStretchX=v))}},onCommit=::endDrag)
                    StudioSlider("Path Stretch Y",cfg.pathStretchY,.1f,3f,1f,"x",.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){l->l.copy(config=(l.config as LayerConfig.Bars).copy(pathStretchY=v))}},onCommit=::endDrag)
                    StudioSlider("Wave spread",cfg.pathSpread,0.0f,1.0f,0.3f,"",0.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){l->l.copy(config=(l.config as LayerConfig.Bars).copy(pathSpread=v))}},onCommit=::endDrag)
                    StudioToggleRow("Signed PCM Waveform",cfg.signedWaveform){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Bars).copy(signedWaveform=v))}}
                    StudioSlider("Smooth Curve Segments",cfg.curveSubdivisions.toFloat(),1f,8f,1f,"",1f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){l->l.copy(config=(l.config as LayerConfig.Bars).copy(curveSubdivisions=v.toInt()))}},onCommit=::endDrag)
                    StudioSlider("Gradient Repeat",cfg.gradientRepeats.toFloat(),1f,8f,1f,"",1f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){l->l.copy(config=(l.config as LayerConfig.Bars).copy(gradientRepeats=v.toInt()))}},onCommit=::endDrag)
                    StudioSlider("Sample Offset",cfg.sampleOffset,-1f,1f,0f,"",.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){l->l.copy(config=(l.config as LayerConfig.Bars).copy(sampleOffset=v))}},onCommit=::endDrag)
                    StudioSlider("Spectrum Repeat",cfg.sampleRepeats.toFloat(),1f,8f,1f,"",1f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){l->l.copy(config=(l.config as LayerConfig.Bars).copy(sampleRepeats=v.toInt()))}},onCommit=::endDrag)
                    StudioSlider("Amplitude Curve",cfg.amplitudeCurve,.25f,3f,1f,"",.05f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){l->l.copy(config=(l.config as LayerConfig.Bars).copy(amplitudeCurve=v))}},onCommit=::endDrag)
                    StudioSlider("Baseline Offset",cfg.baselineOffset,-1f,1f,0f,"",.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){l->l.copy(config=(l.config as LayerConfig.Bars).copy(baselineOffset=v))}},onCommit=::endDrag)
                    StudioSlider("Steps",cfg.stepCount.toFloat(),2.0f,16.0f,8.0f,"",1.0f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){l->l.copy(config=(l.config as LayerConfig.Bars).copy(stepCount=v.toInt()))}},onCommit=::endDrag)
                }
                addSection("Bar fill & stroke",expandedSections["bar_paint"]==true,{toggleAccordion(expandedSections,"bar_paint")}){
                    Text("Stroke and fill apply to solid bars, capsules, steps, dots and polygon segments.",style=MaterialTheme.typography.labelSmall,color=palette.textSecondary)
                    StudioSlider("Bar Stroke Width",cfg.barStrokeWidth,0f,24f,0f,"px",.25f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Bars).copy(barStrokeWidth=v))}},onCommit=::endDrag)
                    StudioColorPickerRow("Bar Stroke Color",cfg.barStrokeColorArgb){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Bars).copy(barStrokeColorArgb=v))}}
                    StudioSlider("Bar Fill Opacity",cfg.barFillOpacity,0f,1f,1f,"",.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Bars).copy(barFillOpacity=v))}},onCommit=::endDrag)
                    StudioSlider("Bar Tip Width",cfg.barTipWidth,.05f,2f,1f,"x",.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Bars).copy(barTipWidth=v))}},onCommit=::endDrag)
                    StudioChipSelector("Gradient Mode",com.vexo.studio.model.SpectrumGradientMode.entries,cfg.barGradientMode,{it.name.replace('_',' ')}){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Bars).copy(barGradientMode=v))}}
                }
                addSection("Dynamic spectrum",expandedSections["dynamic_spectrum"]==true,{toggleAccordion(expandedSections,"dynamic_spectrum")}){
                    TextButton(onClick={vm.updateLayer(layer.common.id){it.copy(config=com.vexo.studio.engine.scene.SpectrumCreativeControls.resetDynamics(it.config as LayerConfig.Bars))}}){Text("RESET DYNAMIC RESPONSE")}
                    Text("Gradient animation follows the audio playhead. Reactive controls use the selected spectrum provider.",style=MaterialTheme.typography.labelSmall,color=palette.textSecondary)
                    StudioSlider("Gradient Speed",cfg.gradientSpeed,-2f,2f,0f,"/s",.05f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Bars).copy(gradientSpeed=v))}},onCommit=::endDrag)
                    StudioToggleRow("Cycle Gradient",cfg.gradientCycle){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Bars).copy(gradientCycle=v))}}
                    MeasureBindingControls("Gradient Audio Binding",cfg.colorBlendMeasure,uiState.project.audioProviders.map{it.index},::beginDrag,::endDrag){v,undo->vm.updateLayer(layer.common.id,undo){it.copy(config=(it.config as LayerConfig.Bars).copy(colorBlendMeasure=v))}}
                    StudioChipSelector("Reactive Source",com.vexo.studio.model.SpectrumReactiveSource.entries,cfg.reactiveSource,{it.name}){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Bars).copy(reactiveSource=v))}}
                    StudioSlider("Reactive Height",cfg.reactiveHeight,-1f,3f,0f,"x",.05f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Bars).copy(reactiveHeight=v))}},onCommit=::endDrag)
                    StudioSlider("Reactive Stroke",cfg.reactiveStroke,0f,16f,0f,"px",.25f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Bars).copy(reactiveStroke=v))}},onCommit=::endDrag)
                    StudioSlider("Reactive Color Mix",cfg.reactiveColorMix,0f,1f,0f,"",.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Bars).copy(reactiveColorMix=v))}},onCommit=::endDrag)
                    StudioColorPickerRow("Reactive Color",cfg.reactiveColorArgb){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Bars).copy(reactiveColorArgb=v))}}
                }
                addSection("Peak marker detail",expandedSections["peak_detail"]==true,{toggleAccordion(expandedSections,"peak_detail")}){
                    StudioToggleRow("Peak Hold Markers",cfg.showPeaks){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Bars).copy(showPeaks=v))}}
                    StudioChipSelector("Peak Shape",com.vexo.studio.model.SpectrumPeakStyle.entries,cfg.peakMarkerStyle,{it.name}){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Bars).copy(peakMarkerStyle=v))}}
                    StudioSlider("Peak Width",cfg.peakMarkerWidth,.2f,3f,1f,"x",.05f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Bars).copy(peakMarkerWidth=v))}},onCommit=::endDrag)
                    StudioSlider("Peak Thickness",cfg.peakMarkerThickness,.25f,5f,1f,"x",.05f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Bars).copy(peakMarkerThickness=v))}},onCommit=::endDrag)
                    StudioSlider("Peak Offset",cfg.peakMarkerOffset,-32f,32f,0f,"px",.5f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Bars).copy(peakMarkerOffset=v))}},onCommit=::endDrag)
                    StudioColorPickerRow("Peak Color",cfg.peakMarkerColorArgb?:cfg.colorToArgb){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Bars).copy(peakMarkerColorArgb=v))}}
                    TextButton(onClick={vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Bars).copy(peakMarkerColorArgb=null))}}){Text("USE GRADIENT COLOR")}
                }
                addSection("Wave detail",expandedSections["wave_detail"]==true,{toggleAccordion(expandedSections,"wave_detail")}){
                    TextButton(onClick={vm.updateLayer(layer.common.id){it.copy(config=com.vexo.studio.engine.scene.SpectrumCreativeControls.resetWave(it.config as LayerConfig.Bars))}}){Text("RESET WAVE DETAIL")}
                    StudioToggleRow("Limit Wave Overshoot",cfg.limitWaveOvershoot){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Bars).copy(limitWaveOvershoot=v,curveSubdivisions=if(v)maxOf(2,(it.config as LayerConfig.Bars).curveSubdivisions)else (it.config as LayerConfig.Bars).curveSubdivisions))}}
                    if(cfg.signedWaveform)StudioToggleRow("Preserve Wave Peaks",cfg.preserveWavePeaks){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Bars).copy(preserveWavePeaks=v))}}
                    Text("Use line, double line, ribbon or fill to customize connected waves.",style=MaterialTheme.typography.labelSmall,color=palette.textSecondary)
                    StudioToggleRow("Smooth Wave Joins",cfg.waveSmoothJoins){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Bars).copy(waveSmoothJoins=v))}}
                    StudioSlider("Curve Tension",cfg.waveCurveTension,0f,1f,.5f,"",.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Bars).copy(waveCurveTension=v,curveSubdivisions=maxOf(2,(it.config as LayerConfig.Bars).curveSubdivisions)))}},onCommit=::endDrag)
                    StudioSlider("Double Wave Gap",cfg.waveLineGap,.25f,12f,2.5f,"x",.05f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Bars).copy(waveLineGap=v))}},onCommit=::endDrag)
                    StudioSlider("Ribbon Thickness",cfg.waveRibbonWidth,.1f,5f,1f,"x",.05f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Bars).copy(waveRibbonWidth=v))}},onCommit=::endDrag)
                    StudioSlider("Wave Dash Coverage",cfg.waveDashRatio,.05f,1f,1f,"",.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Bars).copy(waveDashRatio=v))}},onCommit=::endDrag)
                    if(cfg.waveDashRatio<.999f)StudioSlider("Wave Dash Count",cfg.waveDashCount.toFloat(),1f,64f,12f,"",1f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Bars).copy(waveDashCount=v.toInt()))}},onCommit=::endDrag)
                    if(cfg.waveDashRatio<.999f){
                        StudioSlider("Dash Phase",cfg.waveDashPhase,0f,1f,0f,"",.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Bars).copy(waveDashPhase=v))}},onCommit=::endDrag)
                        StudioSlider("Dash Speed",cfg.waveDashSpeed,-4f,4f,0f,"/s",.05f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Bars).copy(waveDashSpeed=v))}},onCommit=::endDrag)
                    }
                }
                addSection("Path & geometry", expandedSections["Bars_Pathgeometry"] == true, { toggleAccordion(expandedSections, "Bars_Pathgeometry") }) {
                    StudioSlider("Polygon Sides", cfg.polygonSides.toFloat(), 3f, 24f, 6f, "", 1f, onValueChange = { v ->
                        beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Bars).copy(polygonSides = v.toInt())) }
                    }, onCommit = ::endDrag)
                    StudioSlider("Path Angle", cfg.pathAngleDeg, -360f, 360f, 0f, "deg", 1f, onValueChange = { v ->
                        beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Bars).copy(pathAngleDeg = v)) }
                    }, onCommit = ::endDrag)
                    StudioChipSelector("Path Shape", BarsShapePath.entries, cfg.shapePath, { it.label }) { path ->
                        vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Bars).copy(shapePath = path,creativePath=com.vexo.studio.model.CreativeSpectrumPath.LEGACY,customPathEnabled=false)) }
                    }
                    StudioSlider("Circular Path Gap", cfg.pathGap, 0f, 0.9f, 0f, "", 0.01f, onValueChange = { v -> beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Bars).copy(pathGap = v)) } }, onCommit = ::endDrag)
                    if (cfg.shapePath == BarsShapePath.CIRCLE || cfg.shapePath == BarsShapePath.SIDED_POLYGON) {
                        RegisteredSlider("circleRadius", cfg.circleRadius, settings.showPropertyHelpHints, { v ->
                            beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Bars).copy(circleRadius = v)) }
                        }, ::endDrag)
                    }
                }
                addSection("Primary segment", expandedSections["Bars_Primarysegment"] == true, { toggleAccordion(expandedSections, "Bars_Primarysegment") }) {
                    StudioSlider("Bar Height Multiplier", cfg.barHeightMultiplier, -2f, 2f, 1f, "x", 0.05f, onValueChange = { v ->
                        beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Bars).copy(barHeightMultiplier = v)) }
                    }, onCommit = ::endDrag)
                    StudioSlider("Fixed Height", cfg.fixedHeight, -50f, 50f, 0f, "", 0.5f, onValueChange = { v ->
                        beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Bars).copy(fixedHeight = v)) }
                    }, onCommit = ::endDrag)
                    StudioChipSelector("Segment Style", BarsSegmentType.entries, cfg.segment1, { it.label }) { seg ->
                        vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Bars).copy(segment1 = seg,creativeStyle=com.vexo.studio.model.CreativeSpectrumStyle.BARS)) }
                    }
                    StudioToggleRow("Mirror Symmetry", cfg.mirror) { m ->
                        vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Bars).copy(mirror = m)) }
                    }
                    StudioToggleRow("Flip Input", cfg.flipInput) { f ->
                        vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Bars).copy(flipInput = f)) }
                    }
                    StudioChipSelector("Bar Width Mode",listOf("AUTO","PATH","FIXED"),when(cfg.barWidthAffectedByShape){true->"PATH";false->"FIXED";null->"AUTO"},{it}){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Bars).copy(barWidthAffectedByShape=when(v){"PATH"->true;"FIXED"->false;else->null}))}}
                    StudioToggleRow("Alternating Dir", cfg.alternatingDirection) { a ->
                        vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Bars).copy(alternatingDirection = a)) }
                    }
                    if(!cfg.signedWaveform)StudioChipSelector("Spectrum Sampling",com.vexo.studio.model.SpectrumSampling.entries,cfg.spectrumSampling,{it.name}){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Bars).copy(spectrumSampling=v))}}
                    StudioSlider("Bar Count (0 = Provider)", cfg.barCount.toFloat(), 0f, 512f, 0f, "", 1f, onValueChange={v -> beginDrag(); vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Bars).copy(barCount=v.toInt()))}}, onCommit=::endDrag)
                    StudioSlider("Bar Spacing", cfg.barSpacing, 0f, .95f, 0f, "", .01f, onValueChange={v -> beginDrag(); vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Bars).copy(barSpacing=v))}}, onCommit=::endDrag)
                    if (cfg.segment1 == BarsSegmentType.ROUND_BARS || cfg.creativeStyle==com.vexo.studio.model.CreativeSpectrumStyle.CAPSULE) StudioSlider("Roundness", cfg.roundness, 0f, 1f, 1f, "", .01f, onValueChange={v -> beginDrag(); vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Bars).copy(roundness=v))}}, onCommit=::endDrag)
                    if(cfg.segment1!=BarsSegmentType.LINE || cfg.creativePath!=com.vexo.studio.model.CreativeSpectrumPath.LEGACY || cfg.creativeStyle!=com.vexo.studio.model.CreativeSpectrumStyle.BARS) StudioToggleRow("Peak Hold Markers",cfg.showPeaks){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Bars).copy(showPeaks=v))}}
                    RegisteredSlider("barWidth", cfg.barWidth, settings.showPropertyHelpHints, { v ->
                        beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Bars).copy(barWidth = v)) }
                    }, ::endDrag)
                    RegisteredSlider("heightScale", cfg.heightScale, settings.showPropertyHelpHints, { v ->
                        beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Bars).copy(heightScale = v)) }
                    }, ::endDrag)
                    StudioSlider("Minimum Height Scale", cfg.minHeightScale, minOf(-.03f, cfg.minHeightScale), maxOf(.03f, cfg.minHeightScale), .006f, "", .001f, onValueChange = { v ->
                        beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Bars).copy(minHeightScale = v)) }
                    }, onCommit = ::endDrag)
                    StudioSlider("Maximum Height Scale", cfg.maxHeightScale, 0.1f, maxOf(1f, cfg.maxHeightScale), 1f, "", .01f, onValueChange = { v ->
                        beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Bars).copy(maxHeightScale = v)) }
                    }, onCommit = ::endDrag)
                }
                addSection("Secondary segment", expandedSections["Bars_Secondarysegment"] == true, { toggleAccordion(expandedSections, "Bars_Secondarysegment") }) {
                    StudioChipSelector("Secondary Segment", BarsSegmentType.entries, cfg.segment2, { it.label }) { v -> vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Bars).copy(segment2 = v)) } }
                    if (cfg.segment2 != BarsSegmentType.NONE) {
                    StudioChipSelector("Secondary Creative Style",com.vexo.studio.model.CreativeSpectrumStyle.entries,cfg.secondaryCreativeStyle,{it.name.replace('_',' ')}){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Bars).copy(secondaryCreativeStyle=v))}}
                    StudioSlider("Segment 2 Width", cfg.segment2Width, 0.05f, 1.5f, 0.72f, "", 0.01f, onValueChange = { v -> beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Bars).copy(segment2Width = v)) } }, onCommit = ::endDrag)
                    StudioSlider("Segment 2 Height", cfg.segment2HeightMultiplier, -2f, 2f, 1f, "", 0.05f, onValueChange = { v -> beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Bars).copy(segment2HeightMultiplier = v)) } }, onCommit = ::endDrag)
                    StudioSlider("Segment 2 Fixed Height", cfg.segment2FixedHeight, -50f, 50f, 0f, "", 0.5f, onValueChange = { v -> beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Bars).copy(segment2FixedHeight = v)) } }, onCommit = ::endDrag)
                        StudioSlider("Segment 2 Stroke Width",cfg.segment2StrokeWidth,0f,24f,0f,"px",.25f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Bars).copy(segment2StrokeWidth=v))}},onCommit=::endDrag)
                        StudioColorPickerRow("Segment 2 Stroke Color",cfg.segment2StrokeColorArgb){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Bars).copy(segment2StrokeColorArgb=v))}}
                        StudioSlider("Segment 2 Fill Opacity",cfg.segment2FillOpacity,0f,1f,1f,"",.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Bars).copy(segment2FillOpacity=v))}},onCommit=::endDrag)
                        StudioToggleRow("Segment 2 Mirror", cfg.segment2Mirror) { v -> vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Bars).copy(segment2Mirror = v)) } }
                        StudioChipSelector("Segment 2 Width Mode",listOf("AUTO","PATH","FIXED"),when(cfg.segment2WidthAffectedByShape){true->"PATH";false->"FIXED";null->"AUTO"},{it}){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Bars).copy(segment2WidthAffectedByShape=when(v){"PATH"->true;"FIXED"->false;else->null}))}}
                        StudioToggleRow("Segment 2 Alternating Direction",cfg.segment2AlternatingDirection?:cfg.alternatingDirection){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Bars).copy(segment2AlternatingDirection=v))}}
                        if(cfg.segment2AlternatingDirection!=null)TextButton(onClick={vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Bars).copy(segment2AlternatingDirection=null))}}){Text("INHERIT PRIMARY DIRECTION")}
                        StudioColorPickerRow("Segment 2 Color From", cfg.segment2ColorFrom) { v -> vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Bars).copy(segment2ColorFrom = v)) } }
                        StudioColorPickerRow("Segment 2 Color To", cfg.segment2ColorTo) { v -> vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Bars).copy(segment2ColorTo = v)) } }
                    }
                }
                addSection("Colors", expandedSections["Bars_Colors"] == true, { toggleAccordion(expandedSections, "Bars_Colors") }) {
                    StudioSlider("Gradient Offset", cfg.colorBlendOffset, 0f, 1f, 0f, "", 0.01f, onValueChange = { v ->
                        beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Bars).copy(colorBlendOffset = v)) }
                    }, onCommit = ::endDrag)
                    StudioColorPickerRow("Color From", cfg.colorFromArgb) { col ->
                        vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Bars).copy(colorFromArgb = col)) }
                    }
                    StudioColorPickerRow("Color To", cfg.colorToArgb) { col ->
                        vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Bars).copy(colorToArgb = col)) }
                    }
                }
                addSection("Audio response", expandedSections["Bars_Audioresponse"] == true, { toggleAccordion(expandedSections, "Bars_Audioresponse") }) {
                    StudioSlider("Spectrum Softness",cfg.softness.toFloat(),0f,20f,2f,"",1f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Bars).copy(softness=v.toInt()))}},onCommit=::endDrag)
                    StudioChipSelector("Audio Provider", uiState.project.audioProviders.map { it.index }, cfg.audioProviderIndex, { "Provider $it" }) { v -> vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Bars).copy(audioProviderIndex = v)) } }
                    StudioSlider("Accumulated Delay",cfg.reactionAccumulatedDelay.toFloat(),0f,9f,0f,"",1f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Bars).copy(reactionAccumulatedDelay=v.toInt()))}},onCommit=::endDrag)
                    StudioSlider("Reaction Delay", cfg.reactionDelay.toFloat(), 0f, 9f, 0f, "frames", 1f, onValueChange = { v ->
                        beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Bars).copy(reactionDelay = v.toInt())) }
                    }, onCommit = ::endDrag)
                }
            }
            is LayerConfig.Image -> {
                val c=cfg.creative
                fun change(undo:Boolean=true,edit:(com.vexo.studio.model.CreativeImageConfig)->com.vexo.studio.model.CreativeImageConfig){
                    vm.updateLayer(layer.common.id,undo){l->val image=l.config as LayerConfig.Image;l.copy(config=image.copy(creative=edit(image.creative)))}
                }
                addSection("Procedural backgrounds",expandedSections["patterns"]==true,{toggleAccordion(expandedSections,"patterns")}){
                    StudioChipSelector("Pattern",com.vexo.studio.model.ProceduralPattern.entries,c.pattern,{it.name}){v->change{it.copy(pattern=v)}}
                    if(c.pattern!=com.vexo.studio.model.ProceduralPattern.NONE){
                        StudioColorPickerRow("Pattern dark",c.gradientFrom){v->change{it.copy(gradientFrom=v)}}
                        StudioColorPickerRow("Pattern light",c.gradientTo){v->change{it.copy(gradientTo=v)}}
                        StudioSlider("Density",c.patternDensity,1.0f,48.0f,8.0f,"",1.0f,onValueChange={v->beginDrag();change(false){it.copy(patternDensity=v)}},onCommit=::endDrag)
                        StudioSlider("Intensity",c.patternIntensity,0.0f,1.0f,0.5f,"",0.01f,onValueChange={v->beginDrag();change(false){it.copy(patternIntensity=v)}},onCommit=::endDrag)
                        StudioSlider("Motion speed",c.patternSpeed,-4.0f,4.0f,0.25f,"",0.05f,onValueChange={v->beginDrag();change(false){it.copy(patternSpeed=v)}},onCommit=::endDrag)
                    }
                }
                addSection("Feathered aperture",expandedSections["aperture"]==true,{toggleAccordion(expandedSections,"aperture")}){
                    TextButton(onClick={change{com.vexo.studio.engine.scene.ImageEffectTools.resetAperture(it)}}){Text("RESET APERTURE")}
                    StudioChipSelector("Mask shape",com.vexo.studio.model.Aperture.entries,c.aperture,{it.name}){v->change{it.copy(aperture=v)}}
                    if(c.aperture!=com.vexo.studio.model.Aperture.NONE){
                        StudioToggleRow("Invert",c.apertureInvert){v->change{it.copy(apertureInvert=v)}}
                        StudioSlider("Aperture Aspect",c.apertureAspect,.1f,4f,1f,"x",.05f,onValueChange={v->beginDrag();change(false){it.copy(apertureAspect=v)}},onCommit=::endDrag)
                        StudioSlider("Aperture Rotation",c.apertureRotation,-180f,180f,0f,"°",1f,onValueChange={v->beginDrag();change(false){it.copy(apertureRotation=v)}},onCommit=::endDrag)
                        StudioSlider("Size",c.apertureSize,0.01f,2.0f,0.75f,"",0.01f,onValueChange={v->beginDrag();change(false){it.copy(apertureSize=v)}},onCommit=::endDrag)
                        StudioSlider("Feather",c.apertureFeather,0.001f,0.5f,0.05f,"",0.005f,onValueChange={v->beginDrag();change(false){it.copy(apertureFeather=v)}},onCommit=::endDrag)
                        StudioSlider("Center X",c.apertureX,0.0f,1.0f,0.5f,"",0.01f,onValueChange={v->beginDrag();change(false){it.copy(apertureX=v)}},onCommit=::endDrag)
                        StudioSlider("Center Y",c.apertureY,0.0f,1.0f,0.5f,"",0.01f,onValueChange={v->beginDrag();change(false){it.copy(apertureY=v)}},onCommit=::endDrag)
                    }
                }
                addSection("Creative gradients",expandedSections["Image_gradient"]==true,{toggleAccordion(expandedSections,"Image_gradient")}){
                    StudioChipSelector("Gradient",com.vexo.studio.model.CreativeGradient.entries,c.gradient,{it.name}){v->change{it.copy(gradient=v)}}
                    if(c.gradient!=com.vexo.studio.model.CreativeGradient.NONE){
                        StudioColorPickerRow("Gradient Start",c.gradientFrom){v->change{it.copy(gradientFrom=v)}}
                        StudioColorPickerRow("Gradient End",c.gradientTo){v->change{it.copy(gradientTo=v)}}
                        StudioSlider("Gradient Angle",c.gradientAngle,-360.0f,360.0f,0.0f,"°",1.0f,onValueChange={v->beginDrag();change(false){it.copy(gradientAngle=v)}},onCommit=::endDrag)
                        StudioSlider("Center X",c.gradientCenterX,0.0f,1.0f,0.5f,"",0.01f,onValueChange={v->beginDrag();change(false){it.copy(gradientCenterX=v)}},onCommit=::endDrag)
                        StudioSlider("Center Y",c.gradientCenterY,0.0f,1.0f,0.5f,"",0.01f,onValueChange={v->beginDrag();change(false){it.copy(gradientCenterY=v)}},onCommit=::endDrag)
                        StudioSlider("Gradient Scale",c.gradientScale,0.05f,4.0f,1.0f,"x",0.01f,onValueChange={v->beginDrag();change(false){it.copy(gradientScale=v)}},onCommit=::endDrag)
                        StudioSlider("Gradient Mix",c.gradientMix,0.0f,1.0f,1.0f,"",0.01f,onValueChange={v->beginDrag();change(false){it.copy(gradientMix=v)}},onCommit=::endDrag)
                    }
                }
                addSection("Creative distortion",expandedSections["Image_distortion"]==true,{toggleAccordion(expandedSections,"Image_distortion")}){
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())){
                        com.vexo.studio.engine.scene.ImageMotionStyle.entries.forEach{style->TextButton(onClick={change{style.apply(it)}}){Text(style.label)}}
                    }
                    TextButton(onClick={change{com.vexo.studio.engine.scene.ImageEffectTools.resetDistortion(it)}}){Text("RESET DISTORTION")}
                    StudioChipSelector("Effect",com.vexo.studio.model.CreativeDistortion.entries,c.distortion,{it.name.replace('_',' ')}){v->change{it.copy(distortion=v)}}
                    if(c.distortion!=com.vexo.studio.model.CreativeDistortion.NONE){
                        StudioSlider("Intensity",c.amount,0.0f,1.0f,0.15f,"",0.01f,onValueChange={v->beginDrag();change(false){it.copy(amount=v)}},onCommit=::endDrag)
                        StudioSlider("Frequency / Sectors",c.frequency,2.0f,24.0f,6.0f,"",1.0f,onValueChange={v->beginDrag();change(false){it.copy(frequency=v)}},onCommit=::endDrag)
                        StudioSlider("Animation Speed",c.speed,-4.0f,4.0f,1.0f,"x",0.05f,onValueChange={v->beginDrag();change(false){it.copy(speed=v)}},onCommit=::endDrag)
                        MeasureBindingControls("Effect audio reactivity",c.audio,uiState.project.audioProviders.map{it.index},::beginDrag,::endDrag){v,undo->change(undo){it.copy(audio=v)}}
                    }
                }
                addSection("Color grading & film",expandedSections["Image_grade"]==true,{toggleAccordion(expandedSections,"Image_grade")}){
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())){
                        com.vexo.studio.engine.scene.ImageGradeStyle.entries.forEach{style->TextButton(onClick={change{style.apply(it)}}){Text(style.label)}}
                    }
                    StudioSlider("Brightness",c.brightness,-1.0f,1.0f,0.0f,"",0.01f,onValueChange={v->beginDrag();change(false){it.copy(brightness=v)}},onCommit=::endDrag)
                    StudioSlider("Contrast",c.contrast,0.0f,3.0f,1.0f,"x",0.01f,onValueChange={v->beginDrag();change(false){it.copy(contrast=v)}},onCommit=::endDrag)
                    StudioSlider("Temperature",c.temperature,-1.0f,1.0f,0.0f,"",0.01f,onValueChange={v->beginDrag();change(false){it.copy(temperature=v)}},onCommit=::endDrag)
                    StudioSlider("Hue",c.hue,-180.0f,180.0f,0.0f,"°",1.0f,onValueChange={v->beginDrag();change(false){it.copy(hue=v)}},onCommit=::endDrag)
                    StudioSlider("Vignette",c.vignette,0.0f,1.0f,0.0f,"",0.01f,onValueChange={v->beginDrag();change(false){it.copy(vignette=v)}},onCommit=::endDrag)
                    StudioSlider("Scanlines",c.scanlines,0.0f,1.0f,0.0f,"",0.01f,onValueChange={v->beginDrag();change(false){it.copy(scanlines=v)}},onCommit=::endDrag)
                    StudioSlider("Film Grain",c.grain,0.0f,1.0f,0.0f,"",0.01f,onValueChange={v->beginDrag();change(false){it.copy(grain=v)}},onCommit=::endDrag)
                    TextButton(onClick={change{com.vexo.studio.engine.scene.ImageEffectTools.resetGrading(it)}}){Text("RESET GRADING")}
                }
                addSection("Source & fitting", expandedSections["Image_Sourcefitting"] == true, { toggleAccordion(expandedSections, "Image_Sourcefitting") }) {
                    StudioChipSelector("Image Source", ImageSourceType.entries, cfg.sourceType, { it.label }) { src ->
                        vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Image).copy(sourceType = src)) }
                    }
                    if (cfg.sourceType == ImageSourceType.INTERNAL) {
                        val choices = (AuralisInspectorCatalog.imageTextures + cfg.internalRes).distinct()
                        StudioChipSelector("Built-in Image", choices, cfg.internalRes, AuralisInspectorCatalog::assetLabel) { key ->
                            vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Image).copy(internalRes = key)) }
                        }
                    }
                    if (cfg.sourceType == ImageSourceType.COMPOSITION) {
                    StudioChipSelector("Source Composition", uiState.project.compositions.map { it.index }.filter { it != uiState.selectedCompositionIndex }, cfg.sourceCompositionIndex, { "Composition $it" }) { v -> vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Image).copy(sourceCompositionIndex = v)) } }
                    }
                    if(cfg.sourceType == ImageSourceType.IMPORTED) {
                        MediaAssetButton("CHOOSE IMAGE OR VIDEO", listOf("image/*", "video/*")){uri->if(vm.currentSelectedLayer()?.common?.id == layer.common.id) vm.attachImageToSelectedLayer(uri)}
                        StudioToggleRow("Video source",cfg.videoEnabled){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Image).copy(videoEnabled=v))}}
                        if(cfg.videoEnabled){
                            StudioToggleRow("Loop video",cfg.videoLoop){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Image).copy(videoLoop=v))}}
                            StudioSlider("Video speed",cfg.videoSpeed,.25f,4f,1f,"x",.05f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Image).copy(videoSpeed=v))}},onCommit=::endDrag)
                            StudioSlider("Video offset",cfg.videoOffsetMs/1000f,0f,60f,0f,"s",.1f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Image).copy(videoOffsetMs=(v*1000).toLong()))}},onCommit=::endDrag)
                            StudioChipSelector("Decode mode",com.vexo.studio.model.VideoDecodeMode.entries,cfg.videoDecodeMode,{if(it==com.vexo.studio.model.VideoDecodeMode.AUTO)"Auto codec" else "Frame sampling"}){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Image).copy(videoDecodeMode=v))}}
                            StudioChipSelector("Texture quality",listOf(480,720,1280,1920),cfg.videoTextureLimit,{"$it px"}){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Image).copy(videoTextureLimit=v))}}
                            StudioChipSelector("Video sample FPS",listOf(6,12,15,24,30,60),cfg.videoSampleFps,{"$it FPS"}){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Image).copy(videoSampleFps=v))}}
                        }
                    }
                    StudioChipSelector("Shape Mask", ImageShape.entries, cfg.shape, { it.label }) { sh ->
                        vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Image).copy(shape = sh)) }
                    }
                    StudioToggleRow("Keep Aspect Ratio", cfg.keepAspectRatio) { k ->
                        vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Image).copy(keepAspectRatio = k)) }
                    }
                    StudioToggleRow("Crop To Fit", cfg.keepAspectRatioAndCropToFit) { k ->
                        vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Image).copy(keepAspectRatioAndCropToFit = k)) }
                    }
                    StudioToggleRow("Flip Horizontal", cfg.flipU) { v -> vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Image).copy(flipU = v)) } }
                    StudioToggleRow("Flip Vertical", cfg.flipV) { v -> vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Image).copy(flipV = v)) } }
                }
                if (cfg.sourceType == ImageSourceType.ALBUM_ART) {
                    addSection("Generated album art", expandedSections["Image_Art"] == true, { toggleAccordion(expandedSections, "Image_Art") }) {
                        StudioToggleRow("Shift Generated Hue", cfg.generatedAlbumArtHintShiftHue) { v -> vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Image).copy(generatedAlbumArtHintShiftHue = v)) } }
                        StudioToggleRow("Hide Generated Text", cfg.generatedAlbumArtHintNoText) { v -> vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Image).copy(generatedAlbumArtHintNoText = v)) } }
                        StudioToggleRow("Force Generated Art", cfg.generatedAlbumArtHintForceGen) { v -> vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Image).copy(generatedAlbumArtHintForceGen = v)) } }
                        StudioColorPickerRow("Generated Art Color", cfg.generatedAlbumArtColorArgb) { v -> vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Image).copy(generatedAlbumArtColorArgb = v)) } }
                    }
                }
                if(cfg.sourceType==ImageSourceType.IMPORTED&&!cfg.videoEnabled){
                    addSection("Image animation",expandedSections["Image_animation"]==true,{toggleAccordion(expandedSections,"Image_animation")}){
                        Text("Applies to supported animated GIF images.",style=MaterialTheme.typography.bodySmall)
                        StudioSlider("GIF Speed",cfg.imageAnimationSpeed,0f,8f,1f,"x",.05f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Image).copy(imageAnimationSpeed=v))}},onCommit=::endDrag)
                        MeasureBindingControls("Image Animation Audio Binding",cfg.animationSpeedMeasure,uiState.project.audioProviders.map{it.index},::beginDrag,::endDrag){v,undo->vm.updateLayer(layer.common.id,undo){it.copy(config=(it.config as LayerConfig.Image).copy(animationSpeedMeasure=v))}}
                    }
                }
                addSection("Mask & chroma key", expandedSections["Image_Maskchromakey"] == true, { toggleAccordion(expandedSections, "Image_Maskchromakey") }) {
                    MediaAssetButton("IMPORT MASK") { uri -> vm.attachLayerAsset(layer.common.id,uri,"mask") }
                    val maskChoices = listOf("") + AuralisInspectorCatalog.maskTextures + uiState.project.compositions.filter { it.index != uiState.selectedCompositionIndex }.map { "composition:${it.index}" }
                    StudioChipSelector("Mask Image", (maskChoices + cfg.maskImage).distinct(), cfg.maskImage, AuralisInspectorCatalog::assetLabel) { v -> vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Image).copy(maskImage = v)) } }
                    StudioChipSelector("Mask Mode", com.vexo.studio.model.MaskMode.entries, cfg.maskMode, { it.label }) { v -> vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Image).copy(maskMode = v)) } }
                    StudioToggleRow("Color Key Chroma", cfg.colorKeyEnabled) { k ->
                        vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Image).copy(colorKeyEnabled = k)) }
                    }
                    if(cfg.colorKeyEnabled){
                        StudioToggleRow("Auto Key (image corner)",cfg.autoDetectColorKey){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Image).copy(autoDetectColorKey=v))}}
                        StudioColorPickerRow("Key Color",cfg.colorKeyArgb){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Image).copy(colorKeyArgb=v,autoDetectColorKey=false))}}
                        StudioSlider("Transparency Strength",cfg.transparencyStrength,0f,4f,1f,"",.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Image).copy(transparencyStrength=v))}},onCommit=::endDrag)
                    }
                }
                addSection("Color & opacity", expandedSections["Image_Coloropacity"] == true, { toggleAccordion(expandedSections, "Image_Coloropacity") }) {
                    MeasureBindingControls("Color Blend",cfg.measureColorBlend,uiState.project.audioProviders.map{it.index},::beginDrag,::endDrag){v,undo->vm.updateLayer(layer.common.id,undo){it.copy(config=(it.config as LayerConfig.Image).copy(measureColorBlend=v))}}
                    StudioSlider("Image Opacity Strength", cfg.opacityStrength, 0f, 4f, 1f, "x", 0.01f, onValueChange = { v ->
                        beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Image).copy(opacityStrength = v)) }
                    }, onCommit = ::endDrag)
                    StudioToggleRow("Measure Saturation", cfg.saturationMeasure != null) { enabled ->
                        vm.updateLayer(layer.common.id) { current ->
                            val image = current.config as LayerConfig.Image
                            current.copy(config = image.copy(saturationMeasure = if (enabled) com.vexo.studio.model.MeasureConfig(
                                measureWhat = MeasureWhat.BEAT, amountA = image.saturation.coerceIn(0f, 1f), amountB = image.saturation.coerceIn(0f, 1f)
                            ) else null))
                        }
                    }
                    val saturationBinding = cfg.saturationMeasure
                    if (saturationBinding == null) {
                        StudioSlider("Saturation", cfg.saturation, 0f, maxOf(1f, cfg.saturation), 1f, "", .01f, onValueChange = { v ->
                            beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Image).copy(saturation = v)) }
                        }, onCommit = ::endDrag)
                    } else {
                        TransformMeasureControls(saturationBinding, uiState.project.audioProviders.map { it.index },
                            0f..1f, scalar = true, uniform = false, ::beginDrag, ::endDrag) { v, undo ->
                            vm.updateLayer(layer.common.id, undo) { it.copy(config = (it.config as LayerConfig.Image).copy(saturationMeasure = v.takeUnless { binding -> binding.measureWhat == MeasureWhat.NOTHING })) }
                        }
                    }
                    StudioColorPickerRow("Secondary Tint", cfg.colorToArgb) { col ->
                        vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Image).copy(colorToArgb = col)) }
                    }
                    StudioColorPickerRow("Tint Color", cfg.colorArgb) { col ->
                        vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Image).copy(colorArgb = col)) }
                    }
                }
                addSection("Blur", expandedSections["Image_Blur"] == true, { toggleAccordion(expandedSections, "Image_Blur") }) {
                    StudioToggleRow("Blurred Border (fit mode)",cfg.blurredBorder){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Image).copy(blurredBorder=v))}}
                    StudioToggleRow("Image Blur", cfg.blurEnabled) { v -> vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Image).copy(blurEnabled = v)) } }
                    if (cfg.blurEnabled) {
                        StudioChipSelector("Blur Quality",com.vexo.studio.model.BlurQuality.entries,cfg.blurQuality,{it.name}){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Image).copy(blurQuality=v))}}
                        StudioSlider("Image Blur Radius", cfg.blurRadius.toFloat(), minOf(1, cfg.blurRadius).toFloat(), maxOf(25, cfg.blurRadius).toFloat(), 7f, "px", 1f, onValueChange = { v -> beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Image).copy(blurRadius = v.toInt())) } }, onCommit = ::endDrag)
                        StudioSlider("Blur Divider", cfg.blurDivider.toFloat(), 0f, maxOf(10, cfg.blurDivider).toFloat(), 5f, "", 1f, onValueChange = { v -> beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Image).copy(blurDivider = v.toInt())) } }, onCommit = ::endDrag)
                    }
                }
            }
            is LayerConfig.Text -> {
                addSection("Text animation",expandedSections["text_motion"]==true,{toggleAccordion(expandedSections,"text_motion")}){
                    StudioChipSelector("Motion",com.vexo.studio.model.TextMotion.entries,cfg.animation,{it.name}){v->vm.updateLayer(layer.common.id){l->l.copy(config=(l.config as LayerConfig.Text).copy(animation=v))}}
                    StudioChipSelector("Easing",com.vexo.studio.model.TextEasing.entries,cfg.animationEasing,{it.name.replace('_',' ')}){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Text).copy(animationEasing=v))}}
                    TextButton(onClick={vm.updateLayer(layer.common.id){it.copy(config=com.vexo.studio.engine.scene.TextCreativeTools.resetMotion(it.config as LayerConfig.Text))}}){Text("RESET MOTION")}
                    StudioToggleRow("Loop",cfg.animationLoop){v->vm.updateLayer(layer.common.id){l->l.copy(config=(l.config as LayerConfig.Text).copy(animationLoop=v))}}
                    StudioSlider("Duration (s)",cfg.animationDuration,0.1f,20.0f,2.0f,"",0.1f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){l->l.copy(config=(l.config as LayerConfig.Text).copy(animationDuration=v))}},onCommit=::endDrag)
                    StudioSlider("Delay (s)",cfg.animationDelay,0.0f,60.0f,0.0f,"",0.1f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){l->l.copy(config=(l.config as LayerConfig.Text).copy(animationDelay=v))}},onCommit=::endDrag)
                    StudioSlider("Amount",cfg.animationAmount,0.0f,1.0f,0.2f,"",0.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){l->l.copy(config=(l.config as LayerConfig.Text).copy(animationAmount=v))}},onCommit=::endDrag)
                    MeasureBindingControls("Text audio response",cfg.animationAudio,uiState.project.audioProviders.map{it.index},::beginDrag,::endDrag){v,undo->vm.updateLayer(layer.common.id,undo){l->l.copy(config=(l.config as LayerConfig.Text).copy(animationAudio=v))}}
                    StudioColorPickerRow("Shadow color",cfg.shadowColorArgb){v->vm.updateLayer(layer.common.id){l->l.copy(config=(l.config as LayerConfig.Text).copy(shadowColorArgb=v))}}
                }
                addSection("Content & typography", expandedSections["Text_Contenttypography"] == true, { toggleAccordion(expandedSections, "Text_Contenttypography") }) {
                    StudioChipSelector("Text Case",com.vexo.studio.model.TextCase.entries,cfg.textCase,{it.name}){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Text).copy(textCase=v))}}
                    StudioToggleRow("Auto Fit Text",cfg.autoFit){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Text).copy(autoFit=v))}}
                    OutlinedTextField(
                        value = cfg.text,
                        onValueChange = { text -> vm.updateLayer(layer.common.id) { l -> l.copy(config = (l.config as LayerConfig.Text).copy(text = text)) } },
                        label = { Text("TEXT ({Title}, {Artist}, {Album}, {Time}, {Duration}, {Progress})") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    StudioSlider("Font Size", cfg.fontSize.toFloat(), 8f, maxOf(100, cfg.fontSize).toFloat(), 44f, "sp", 1f, onValueChange = { v ->
                        beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Text).copy(fontSize = v.toInt())) }
                    }, onCommit = ::endDrag)
                    val fontOptions=com.vexo.studio.engine.scene.StudioFonts.families.map{it.name}
                    StudioChipSelector("Font Family",fontOptions,cfg.fontFamily,{it}){name->vm.updateLayer(layer.common.id){it.copy(config = (it.config as LayerConfig.Text).copy(fontFamily=name,fontAssetUri=null))}}
                    val currentWeight=if(cfg.fontWeight in 100..900)cfg.fontWeight else if(cfg.bold)700 else 400
                    StudioChipSelector("Font Weight",com.vexo.studio.engine.scene.StudioFonts.weights,currentWeight,{com.vexo.studio.engine.scene.StudioFonts.weightLabel(it)}){weight->vm.updateLayer(layer.common.id){it.copy(config = (it.config as LayerConfig.Text).copy(fontWeight=weight,bold=weight>=700))}}
                    StudioToggleRow("Bold", currentWeight>=700) { b ->
                        vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Text).copy(bold = b,fontWeight=if(b)700 else 400)) }
                    }
                    StudioToggleRow("Italic", cfg.italic) { i ->
                        vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Text).copy(italic = i)) }
                    }
                    val fontPicker = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.OpenDocument()) { uri ->
                        if(uri!=null) vm.attachFont(layer.common.id,uri)
                    }
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){
                        TextButton(onClick={fontPicker.launch(arrayOf("font/*","application/octet-stream","application/x-font-ttf","application/x-font-opentype"))}){Text("IMPORT FONT")}
                        if(cfg.fontAssetUri!=null) TextButton(onClick={vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Text).copy(fontAssetUri=null))}}){Text("RESET FONT")}
                    }
                    StudioChipSelector("Text Alignment", listOf(-1, 0, 1), cfg.alignment, { when(it) { -1 -> "Left"; 1 -> "Right"; else -> "Center" } }) { v -> vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Text).copy(alignment = v)) } }
                    StudioSlider("Letter Spacing", cfg.letterSpacing, 0f, 0.5f, 0.04f, "", 0.01f, onValueChange = { v ->
                        beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Text).copy(letterSpacing = v)) }
                    }, onCommit = ::endDrag)
                    StudioSlider("Line Spacing", cfg.lineSpacing, 0.8f, 2.5f, 1.2f, "x", 0.05f, onValueChange = { v ->
                        beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Text).copy(lineSpacing = v)) }
                    }, onCommit = ::endDrag)
                }
                addSection("Color & effects", expandedSections["Text_Coloreffects"] == true, { toggleAccordion(expandedSections, "Text_Coloreffects") }) {
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())){
                        com.vexo.studio.engine.scene.TextPaintStyle.entries.forEach{style->TextButton(onClick={vm.updateLayer(layer.common.id){it.copy(config=style.apply(it.config as LayerConfig.Text))}}){Text(style.label)}}
                    }
                    TextButton(onClick={vm.updateLayer(layer.common.id){it.copy(config=com.vexo.studio.engine.scene.TextCreativeTools.resetPaint(it.config as LayerConfig.Text))}}){Text("RESET TEXT EFFECTS")}
                    StudioSlider("Text Fill Opacity",cfg.fillOpacity,0f,1f,1f,"",.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Text).copy(fillOpacity=v))}},onCommit=::endDrag)
                    StudioToggleRow("Text Gradient",cfg.gradientEnabled){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Text).copy(gradientEnabled=v))}}
                    if(cfg.gradientEnabled){
                        StudioColorPickerRow("Gradient End",cfg.gradientEndArgb){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Text).copy(gradientEndArgb=v))}}
                    StudioSlider("Gradient Angle",cfg.gradientAngle,-180f,180f,90f,"°",1f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Text).copy(gradientAngle=v))}},onCommit=::endDrag)
                    }
                    StudioSlider("Shadow Offset X",cfg.shadowOffsetX,-48f,48f,0f,"px",.5f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Text).copy(shadowOffsetX=v))}},onCommit=::endDrag)
                    StudioSlider("Shadow Offset Y",cfg.shadowOffsetY,-48f,48f,2f,"px",.5f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Text).copy(shadowOffsetY=v))}},onCommit=::endDrag)
                    StudioSlider("Stroke Width", cfg.strokeWidth, 0f, 12f, 0f, "px", 0.5f, onValueChange = { v ->
                        beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Text).copy(strokeWidth = v)) }
                    }, onCommit = ::endDrag)
                    StudioColorPickerRow("Stroke Color", cfg.strokeColorArgb) { v -> vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Text).copy(strokeColorArgb = v)) } }
                    StudioSlider("Shadow Radius", cfg.shadowRadius, 0f, 24f, 4f, "px", 0.5f, onValueChange = { v ->
                        beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Text).copy(shadowRadius = v)) }
                    }, onCommit = ::endDrag)
                    StudioColorPickerRow("Text Color", cfg.colorArgb) { col ->
                        vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Text).copy(colorArgb = col)) }
                    }
                }
            }
            is LayerConfig.Shape -> {
                addSection("Shape motion",expandedSections["shape_motion"]==true,{toggleAccordion(expandedSections,"shape_motion")}){
                    StudioSlider("Radius",cfg.radius,0.005f,0.8f,0.32f,"",0.005f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){l->l.copy(config=(l.config as LayerConfig.Shape).copy(radius=v))}},onCommit=::endDrag)
                    StudioSlider("Star inner radius",cfg.starInnerRatio,0.05f,0.99f,0.48f,"",0.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){l->l.copy(config=(l.config as LayerConfig.Shape).copy(starInnerRatio=v))}},onCommit=::endDrag)
                    StudioSlider("Spin (degrees/sec)",cfg.spin,-360.0f,360.0f,0.0f,"",1.0f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){l->l.copy(config=(l.config as LayerConfig.Shape).copy(spin=v))}},onCommit=::endDrag)
                    MeasureBindingControls("Radius pulse",cfg.pulse,uiState.project.audioProviders.map{it.index},::beginDrag,::endDrag){v,undo->vm.updateLayer(layer.common.id,undo){l->l.copy(config=(l.config as LayerConfig.Shape).copy(pulse=v))}}
                    MeasureBindingControls("Stroke pulse",cfg.strokePulse,uiState.project.audioProviders.map{it.index},::beginDrag,::endDrag){v,undo->vm.updateLayer(layer.common.id,undo){l->l.copy(config=(l.config as LayerConfig.Shape).copy(strokePulse=v))}}
                }
                addSection("Geometry", expandedSections["Shape_Geometry"] == true, { toggleAccordion(expandedSections, "Shape_Geometry") }) {
                    StudioChipSelector("Creative Geometry",com.vexo.studio.model.ShapeCreativeGeometry.entries,cfg.creativeGeometry,{it.name}){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Shape).copy(creativeGeometry=v))}}
                    StudioSlider("Aspect",cfg.aspect,.1f,4f,1f,"x",.05f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Shape).copy(aspect=v))}},onCommit=::endDrag)
                    if(cfg.creativeGeometry in listOf(com.vexo.studio.model.ShapeCreativeGeometry.RING,com.vexo.studio.model.ShapeCreativeGeometry.ARC)){
                    StudioSlider("Inner Radius",cfg.innerRadius,.05f,.95f,.7f,"",.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Shape).copy(innerRadius=v))}},onCommit=::endDrag)
                    }
                    if(cfg.creativeGeometry==com.vexo.studio.model.ShapeCreativeGeometry.ARC){
                    StudioSlider("Arc Sweep",cfg.arcSweep,5f,359f,270f,"°",1f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Shape).copy(arcSweep=v))}},onCommit=::endDrag)
                    }
                    StudioChipSelector("Shape Kind", ShapeKind.entries, cfg.kind, { it.label }) { k ->
                        vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Shape).copy(kind = k)) }
                    }
                    if(cfg.kind==ShapeKind.RECTANGLE) StudioSlider("Corner Radius",cfg.cornerRadius,0f,0.5f,0f,"",.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Shape).copy(cornerRadius=v))}},onCommit=::endDrag)
                    StudioSlider("Sides", cfg.sides.toFloat(), 3f, 24f, 6f, "", 1f, onValueChange = { v ->
                        beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Shape).copy(sides = v.toInt())) }
                    }, onCommit = ::endDrag)
                }
                addSection("Fill & stroke", expandedSections["Shape_Fillstroke"] == true, { toggleAccordion(expandedSections, "Shape_Fillstroke") }) {
                    StudioChipSelector("Shape Fill Mode",com.vexo.studio.model.ShapeFillMode.entries,cfg.fillMode,{it.name}){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Shape).copy(fillMode=v))}}
                    StudioSlider("Shape Fill Opacity",cfg.fillOpacity,0f,1f,1f,"",.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Shape).copy(fillOpacity=v))}},onCommit=::endDrag)
                    if(cfg.fillMode==com.vexo.studio.model.ShapeFillMode.LINEAR){
                    StudioSlider("Shape Gradient Angle",cfg.gradientAngle,-180f,180f,0f,"°",1f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Shape).copy(gradientAngle=v))}},onCommit=::endDrag)
                    }
                    StudioSlider("Border Dash Coverage",cfg.borderDashCoverage,.05f,1f,1f,"",.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Shape).copy(borderDashCoverage=v))}},onCommit=::endDrag)
                    if(cfg.borderDashCoverage<.999f){
                    StudioSlider("Border Dash Count",cfg.borderDashCount.toFloat(),1f,64f,12f,"",1f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Shape).copy(borderDashCount=v.toInt()))}},onCommit=::endDrag)
                    StudioSlider("Border Dash Phase",cfg.borderDashPhase,0f,1f,0f,"",.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Shape).copy(borderDashPhase=v))}},onCommit=::endDrag)
                    StudioSlider("Border Dash Speed",cfg.borderDashSpeed,-4f,4f,0f,"/s",.05f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Shape).copy(borderDashSpeed=v))}},onCommit=::endDrag)
                    }
                    TextButton(onClick={vm.updateLayer(layer.common.id){it.copy(config=com.vexo.studio.engine.scene.ShapeCreativeMesh.resetBorder(it.config as LayerConfig.Shape))}}){Text("RESET BORDER")}
                    StudioSlider("Stroke Width", cfg.strokeWidth, 0f, 32f, 3f, "px", 0.5f, onValueChange = { v ->
                        beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Shape).copy(strokeWidth = v)) }
                    }, onCommit = ::endDrag)
                    StudioColorPickerRow("Stroke Color", cfg.strokeColorArgb) { col ->
                        vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Shape).copy(strokeColorArgb = col)) }
                    }
                    StudioColorPickerRow("Gradient End", cfg.gradientEndArgb) { v -> vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Shape).copy(gradientEndArgb = v)) } }
                    StudioColorPickerRow("Fill Color", cfg.fillColorArgb) { col ->
                        vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Shape).copy(fillColorArgb = col)) }
                    }
                }
            }
            is LayerConfig.Particles -> {
                addSection("Creative emitter",expandedSections["emitter"]==true,{toggleAccordion(expandedSections,"emitter")}){
                    StudioChipSelector("Emitter",com.vexo.studio.model.ParticleEmitter.entries,cfg.emitter,{it.name}){v->vm.updateLayer(layer.common.id){l->l.copy(config=(l.config as LayerConfig.Particles).copy(emitter=v))}}
                    if(cfg.emitter!=com.vexo.studio.model.ParticleEmitter.LEGACY)StudioSlider("Emitter Rotation",cfg.emitterAngle,-180f,180f,0f,"°",1f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Particles).copy(emitterAngle=v))}},onCommit=::endDrag)
                    StudioSlider("Emitter X",cfg.emitterX,0.0f,1.0f,0.5f,"",0.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){l->l.copy(config=(l.config as LayerConfig.Particles).copy(emitterX=v))}},onCommit=::endDrag)
                    StudioSlider("Emitter Y",cfg.emitterY,0.0f,1.0f,0.5f,"",0.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){l->l.copy(config=(l.config as LayerConfig.Particles).copy(emitterY=v))}},onCommit=::endDrag)
                    StudioSlider("Emitter width",cfg.emitterWidth,0.0f,2.0f,1.0f,"",0.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){l->l.copy(config=(l.config as LayerConfig.Particles).copy(emitterWidth=v))}},onCommit=::endDrag)
                    StudioSlider("Emitter height",cfg.emitterHeight,0.0f,2.0f,1.0f,"",0.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){l->l.copy(config=(l.config as LayerConfig.Particles).copy(emitterHeight=v))}},onCommit=::endDrag)
                    StudioSlider("Direction spread",cfg.directionSpread,0.0f,360.0f,37.0f,"",1.0f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){l->l.copy(config=(l.config as LayerConfig.Particles).copy(directionSpread=v))}},onCommit=::endDrag)
                    StudioSlider("Drag",cfg.drag,0.0f,10.0f,0.0f,"",0.1f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){l->l.copy(config=(l.config as LayerConfig.Particles).copy(drag=v))}},onCommit=::endDrag)
                    StudioSlider("Beat burst count",cfg.burstCount.toFloat(),0.0f,256.0f,0.0f,"",1.0f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){l->l.copy(config=(l.config as LayerConfig.Particles).copy(burstCount=v.toInt()))}},onCommit=::endDrag)
                    StudioSlider("Burst threshold",cfg.burstThreshold,0.05f,1.0f,0.65f,"",0.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){l->l.copy(config=(l.config as LayerConfig.Particles).copy(burstThreshold=v))}},onCommit=::endDrag)
                    StudioChipSelector("Burst provider",uiState.project.audioProviders.map{it.index},cfg.burstProvider,{"#$it"}){v->vm.updateLayer(layer.common.id){l->l.copy(config=(l.config as LayerConfig.Particles).copy(burstProvider=v))}}
                    StudioChipSelector("Burst source",com.vexo.studio.model.ParticleBurstSource.entries,cfg.burstSource,{it.name.replace('_',' ')}){v->vm.updateLayer(layer.common.id){l->l.copy(config=(l.config as LayerConfig.Particles).copy(burstSource=v))}}
                    StudioSlider("Burst cooldown",cfg.burstCooldownMs.toFloat(),0f,1000f,80f,"ms",10f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){l->l.copy(config=(l.config as LayerConfig.Particles).copy(burstCooldownMs=v.toInt()))}},onCommit=::endDrag)
                    StudioSlider("Burst speed",cfg.burstSpeedMultiplier,0f,5f,1f,"x",.05f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){l->l.copy(config=(l.config as LayerConfig.Particles).copy(burstSpeedMultiplier=v))}},onCommit=::endDrag)
                    StudioSlider("Reactive emission",cfg.reactiveEmission,0f,5f,0f,"x",.05f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){l->l.copy(config=(l.config as LayerConfig.Particles).copy(reactiveEmission=v))}},onCommit=::endDrag)
                }
                addSection("Particle forces",expandedSections["particle_forces"]==true,{toggleAccordion(expandedSections,"particle_forces")}){
                    Text("MOTION PRESETS",style=MaterialTheme.typography.labelSmall)
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())){
                        com.vexo.studio.engine.scene.ParticleMotionStyle.entries.forEach{style->
                            TextButton(onClick={vm.updateLayer(layer.common.id){it.copy(config=style.apply(it.config as LayerConfig.Particles))}}){Text(style.label)}
                        }
                    }
                    StudioSlider("Turbulence",cfg.turbulence,0f,3f,0f,"",.05f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){l->l.copy(config=(l.config as LayerConfig.Particles).copy(turbulence=v))}},onCommit=::endDrag)
                    StudioChipSelector("Boundary Mode",com.vexo.studio.model.ParticleBoundaryMode.entries,cfg.boundaryMode,{it.name}){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Particles).copy(boundaryMode=v))}}
                    if(cfg.boundaryMode==com.vexo.studio.model.ParticleBoundaryMode.BOUNCE){
                        StudioSlider("Boundary Restitution",cfg.boundaryRestitution,0f,1f,.8f,"x",.05f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Particles).copy(boundaryRestitution=v))}},onCommit=::endDrag)
                    }
                    if(cfg.forceField==com.vexo.studio.model.ForceFieldType.VORTEX){
                        StudioSlider("Vortex Center X",cfg.vortexCenterX,0f,1f,.5f,"",.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Particles).copy(vortexCenterX=v))}},onCommit=::endDrag)
                        StudioSlider("Vortex Center Y",cfg.vortexCenterY,0f,1f,.5f,"",.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Particles).copy(vortexCenterY=v))}},onCommit=::endDrag)
                        StudioSlider("Vortex Strength",cfg.vortexStrength,-3f,3f,1f,"x",.05f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Particles).copy(vortexStrength=v))}},onCommit=::endDrag)
                    }
                    StudioSlider("Attract / repel",cfg.centerForce,-3f,3f,0f,"",.05f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){l->l.copy(config=(l.config as LayerConfig.Particles).copy(centerForce=v))}},onCommit=::endDrag)
                }
                addSection("Emission", expandedSections["Particles_Emission"] == true, { toggleAccordion(expandedSections, "Particles_Emission") }) {
                    StudioSlider("Spawn Interval", cfg.spawnTimeSec, 0.005f, maxOf(.05f, cfg.spawnTimeSec), 0.015f, "s", 0.001f, onValueChange = { v ->
                        beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Particles).copy(spawnTimeSec = v)) }
                    }, onCommit = ::endDrag)
                    StudioSlider("Lifetime Variation",cfg.lifetimeVariation,0f,1f,.3f,"x",.05f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Particles).copy(lifetimeVariation=v))}},onCommit=::endDrag)
                    StudioSlider("Lifetime", cfg.lifetimeSec, 0.1f, 10f, 6f, "s", 0.1f, onValueChange = { v ->
                        beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Particles).copy(lifetimeSec = v)) }
                    }, onCommit = ::endDrag)
                    StudioChipSelector("Spawn Area", SpawnAreaType.entries, cfg.spawnArea, { it.label }) { s ->
                        vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Particles).copy(spawnArea = s)) }
                    }
                    StudioSlider("Count Limit", cfg.countLimit.toFloat(), 1f, 5000f, 650f, "", 1f, onValueChange = { v ->
                        beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Particles).copy(countLimit = v.toInt())) }
                    }, onCommit = ::endDrag)
                }
                addSection("Motion & forces", expandedSections["Particles_Motionforces"] == true, { toggleAccordion(expandedSections, "Particles_Motionforces") }) {
                    StudioSlider("Speed Random", cfg.speedRandom, -300f, 300f, 80f, "", 1f, onValueChange = { v ->
                        beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Particles).copy(speedRandom = v)) }
                    }, onCommit = ::endDrag)
                    StudioSlider("Gravity X", cfg.gravityX, -300f, 300f, 0f, "", 1f, onValueChange = { v ->
                        beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Particles).copy(gravityX = v)) }
                    }, onCommit = ::endDrag)
                    StudioSlider("Gravity Y", cfg.gravityY, -300f, 300f, 0f, "", 1f, onValueChange = { v ->
                        beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Particles).copy(gravityY = v)) }
                    }, onCommit = ::endDrag)
                    StudioSlider("Vector Z", cfg.vectorAngleZ, -1f, 1f, 0f, "", 0.05f, onValueChange = { v ->
                        beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Particles).copy(vectorAngleZ = v)) }
                    }, onCommit = ::endDrag)
                    StudioToggleRow("Random Vector", cfg.useRandomVectorInstead) { v -> vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Particles).copy(useRandomVectorInstead = v)) } }
                    StudioToggleRow("Vector Relative To Center", cfg.vectorRelativeToCenter) { v -> vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Particles).copy(vectorRelativeToCenter = v)) } }
                    StudioChipSelector("Force Field", ForceFieldType.entries, cfg.forceField, { it.label }) { f ->
                        vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Particles).copy(forceField = f)) }
                    }
                    RegisteredSlider("speed", cfg.speed, settings.showPropertyHelpHints, { v ->
                        beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Particles).copy(speed = v)) }
                    }, ::endDrag)
                    StudioSlider("Vector Angle", cfg.vectorAngleDeg, 0f, 360f, 270f, "deg", 5f, onValueChange = { v ->
                        beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Particles).copy(vectorAngleDeg = v)) }
                    }, onCommit = ::endDrag)
                }
                addSection("Particle side wave", expandedSections["Particles_SideWave"] == true, { toggleAccordion(expandedSections, "Particles_SideWave") }) {
                    StudioSlider("Side Wave Frequency", cfg.sideSineWaveFreq, 0f, 10f, 0f, "", 0.1f, onValueChange = { v ->
                        beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Particles).copy(sideSineWaveFreq = v)) }
                    }, onCommit = ::endDrag)
                    StudioSlider("Side Wave Magnitude", cfg.sideSineWaveMag, 0f, 10f, 0f, "", 0.1f, onValueChange = { v ->
                        beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Particles).copy(sideSineWaveMag = v)) }
                    }, onCommit = ::endDrag)
                    StudioSlider("Side Wave Frequency Random",cfg.sideSineWaveFreqRandom,-10f,10f,0f,"",.05f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Particles).copy(sideSineWaveFreqRandom=v))}},onCommit=::endDrag)
                    StudioSlider("Side Wave Magnitude Random",cfg.sideSineWaveMagRandom,-10f,10f,0f,"",.05f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Particles).copy(sideSineWaveMagRandom=v))}},onCommit=::endDrag)
                }
                addSection("Size & fading", expandedSections["Particles_Sizefading"] == true, { toggleAccordion(expandedSections, "Particles_Sizefading") }) {
                    Text("Audio-reactive size and opacity use the Burst provider and source selected under Creative emitter.",style=MaterialTheme.typography.labelSmall,color=palette.textSecondary)
                    StudioSlider("Reactive Size",cfg.reactiveSize,-1f,3f,0f,"x",.05f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Particles).copy(reactiveSize=v))}},onCommit=::endDrag)
                    StudioSlider("Reactive Opacity",cfg.reactiveOpacity,-1f,1f,0f,"",.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Particles).copy(reactiveOpacity=v))}},onCommit=::endDrag)
                    TextButton(onClick={vm.updateLayer(layer.common.id){it.copy(config=com.vexo.studio.engine.scene.ParticleCreativeTools.resetReactivity(it.config as LayerConfig.Particles))}}){Text("RESET SIZE & OPACITY RESPONSE")}
                    StudioSlider("Fade-in Size",cfg.fadeInSize,0f,20f,3f,"",.1f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Particles).copy(fadeInSize=v))}},onCommit=::endDrag)
                    StudioSlider("Start Size", cfg.startSize, 0f, 20f, 2f, "", 0.1f, onValueChange = { v ->
                        beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Particles).copy(startSize = v)) }
                    }, onCommit = ::endDrag)
                    StudioSlider("End Size", cfg.endSize, 0f, 20f, 4f, "", 0.1f, onValueChange = { v ->
                        beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Particles).copy(endSize = v)) }
                    }, onCommit = ::endDrag)
                    StudioSlider("End Size Z Factor", cfg.endSizeZFactor, 0f, 40f, 0f, "", .01f, onValueChange = { v ->
                        beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Particles).copy(endSizeZFactor = v)) }
                    }, onCommit = ::endDrag)
                    StudioSlider("Random End Size", cfg.endSizeRandom, 0f, 20f, 0f, "", 0.1f, onValueChange = { v ->
                        beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Particles).copy(endSizeRandom = v)) }
                    }, onCommit = ::endDrag)
                    StudioSlider("Size Aspect Ratio",cfg.sizeAspectRatio,.1f,10f,1f,"x",.05f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Particles).copy(sizeAspectRatio=v))}},onCommit=::endDrag)
                    StudioSlider("Fade In / Out", cfg.fadeInAndOutTime, 0f, .5f, 0.15f, "", 0.01f, onValueChange = { v ->
                        beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Particles).copy(fadeInAndOutTime = v)) }
                    }, onCommit = ::endDrag)
                    StudioSlider("Particle Scale", cfg.particleScale, minOf(.25f, cfg.particleScale), maxOf(8f, cfg.particleScale), 0.65f, "x", 0.05f, onValueChange = { v ->
                        beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Particles).copy(particleScale = v)) }
                    }, onCommit = ::endDrag)
                }
                addSection("Perspective", expandedSections["Particles_Perspective"] == true, { toggleAccordion(expandedSections, "Particles_Perspective") }) {
                    StudioSlider("Perspective Depth (0 = 2D)", cfg.perspectiveDepth, 0f, maxOf(1000f, cfg.perspectiveDepth), 900f, "", 10f, onValueChange = { v ->
                        beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Particles).copy(perspectiveDepth = v)) }
                    }, onCommit = ::endDrag)
                    StudioSlider("Perspective FOV", cfg.perspectiveFov, minOf(30f, cfg.perspectiveFov), 180f, 48.75f, "deg", .25f, onValueChange = { v ->
                        beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Particles).copy(perspectiveFov = v)) }
                    }, onCommit = ::endDrag)
                    StudioSlider("Near Camera Fade", cfg.nearCameraFadeOutDistance, 0f, 500f, 75f, "", 1f, onValueChange = { v ->
                        beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Particles).copy(nearCameraFadeOutDistance = v)) }
                    }, onCommit = ::endDrag)
                }
                addSection("Particle shapes & rotation",expandedSections["particle_shapes"]==true,{toggleAccordion(expandedSections,"particle_shapes")}){
                    var showShapes by remember { mutableStateOf(false) }
                    HoldFullscreenOverlay(showShapes)
                    Box {
                        TextButton(onClick = { showShapes = true }) {
                            Text("Shape · ${cfg.particleShape.label}")
                        }
                        DropdownMenu(expanded = showShapes, onDismissRequest = { showShapes = false }) {
                            com.vexo.studio.model.ParticleShape.entries.forEach { shape ->
                                DropdownMenuItem(
                                    text = { Text(shape.label, color = if (cfg.particleShape == shape) palette.accent else palette.textPrimary) },
                                    onClick = {
                                        showShapes = false
                                        vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Particles).copy(particleShape = shape)) }
                                    }
                                )
                            }
                        }
                    }
                    fun editParticle(action: LayerConfig.Particles.() -> LayerConfig.Particles) {
                        beginDrag()
                        vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.Particles).action()) }
                    }
                    StudioSlider("Size variation", cfg.particleSizeVariation * 100f, 0f, 90f, 0f, "%", 1f,
                        onValueChange = { v -> editParticle { copy(particleSizeVariation = v / 100f) } }, onCommit = ::endDrag)
                    if (cfg.trailLength > 0f) {
                        Text("Rotation follows velocity while trails are active.", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                    } else {
                        StudioToggleRow("Random rotation", cfg.randomRotation) { v ->
                            vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Particles).copy(randomRotation = v)) }
                        }
                        StudioSlider("Initial rotation", cfg.initialRotationDegrees, -180f, 180f, 0f, "°", 1f,
                            onValueChange = { v -> editParticle { copy(initialRotationDegrees = v) } }, onCommit = ::endDrag)
                        StudioSlider("Spin speed", cfg.spinDegreesPerSecond, -720f, 720f, 0f, "°/s", 5f,
                            onValueChange = { v -> editParticle { copy(spinDegreesPerSecond = v) } }, onCommit = ::endDrag)
                        StudioSlider("Spin variation", cfg.spinVariationDegreesPerSecond, 0f, 720f, 0f, "°/s", 5f,
                            onValueChange = { v -> editParticle { copy(spinVariationDegreesPerSecond = v) } }, onCommit = ::endDrag)
                    }
                    TextButton(onClick = {
                        vm.updateLayer(layer.common.id) {
                            it.copy(config = (it.config as LayerConfig.Particles).copy(
                                particleShape = com.vexo.studio.model.ParticleShape.TEXTURE,
                                randomRotation = false, spinDegreesPerSecond = 0f, initialRotationDegrees = 0f,
                                spinVariationDegreesPerSecond = 0f, particleSizeVariation = 0f
                            ))
                        }
                    }) { Text("Reset particle appearance") }
                }
                addSection("Texture, mirrors & trails",expandedSections["Particles_texture"]==true,{toggleAccordion(expandedSections,"Particles_texture")}){
                    MediaAssetButton("IMPORT PARTICLE TEXTURE"){uri->vm.attachLayerAsset(layer.common.id,uri,"particle")}
                    val particleImages = AuralisInspectorCatalog.particleTextures + uiState.project.compositions
                        .filter { it.index != uiState.selectedCompositionIndex }.map { "composition:${it.index}" }
                    StudioChipSelector("Particle Image", (particleImages + cfg.customImage).distinct(), cfg.customImage, AuralisInspectorCatalog::assetLabel){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Particles).copy(customImage=v,particleShape=com.vexo.studio.model.ParticleShape.TEXTURE))}}
                    StudioToggleRow("Mirror X",cfg.mirrorX){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Particles).copy(mirrorX=v))}}
                    StudioToggleRow("Mirror Y",cfg.mirrorY){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Particles).copy(mirrorY=v))}}
                    StudioToggleRow("Velocity Angle",cfg.velocityAngle){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Particles).copy(velocityAngle=v))}}
                    StudioSlider("Trail Length",cfg.trailLength,0f,1f,0f,"",.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Particles).copy(trailLength=v))}},onCommit=::endDrag)
                    StudioSlider("Random Seed",cfg.seed.toFloat(),0f,10000f,42f,"",1f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.Particles).copy(seed=v.toInt()))}},onCommit=::endDrag)
                    MeasureBindingControls("Overall Speed",cfg.measureOverallSpeed,uiState.project.audioProviders.map{it.index},::beginDrag,::endDrag){v,undo->vm.updateLayer(layer.common.id,undo){it.copy(config=(it.config as LayerConfig.Particles).copy(measureOverallSpeed=v))}}
                }
                addSection("Colors", expandedSections["Particles_Colors"] == true, { toggleAccordion(expandedSections, "Particles_Colors") }) {
                    StudioChipSelector("Particle Color Mode",com.vexo.studio.model.ParticleColorMode.entries,cfg.colorMode,{it.name.replace('_',' ')}){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Particles).copy(colorMode=v))}}
                    if(cfg.colorMode==com.vexo.studio.model.ParticleColorMode.RAINBOW)Text("Rainbow uses per-particle hues. Tint and lifetime alpha still apply.",style=MaterialTheme.typography.labelSmall,color=palette.textSecondary)
                    StudioColorPickerRow("Particle Tint",cfg.colorArgb){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.Particles).copy(colorArgb=v))}}
                    StudioColorPickerRow("Color From", cfg.colorFromArgb) { col ->
                        vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Particles).copy(colorFromArgb = col)) }
                    }
                    StudioColorPickerRow("Color To", cfg.colorToArgb) { col ->
                        vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.Particles).copy(colorToArgb = col)) }
                    }
                }
            }
            is LayerConfig.BlurEffect -> {
                addSection("Source & compositing", expandedSections["BlurEffect_Sourcecompositing"] == true, { toggleAccordion(expandedSections, "BlurEffect_Sourcecompositing") }) {
                    StudioChipSelector("Content Blend", BlendMode.entries, cfg.blendModeContent, { it.label }) { v ->
                        vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.BlurEffect).copy(blendModeContent = v)) }
                    }
                    StudioColorPickerRow("Blur Tint", cfg.effectTintArgb ?: -1) { v ->
                        vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.BlurEffect).copy(effectTintArgb = v)) }
                    }
                    if (cfg.effectTintArgb != null) TextButton(onClick = {
                        vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.BlurEffect).copy(effectTintArgb = null)) }
                    }) { Text("CLEAR BLUR TINT") }
                    StudioChipSelector("Source Composition", uiState.project.compositions.map { it.index }.filter { it != uiState.selectedCompositionIndex }, cfg.sourceCompositionIndex, { "Composition $it" }) { v -> vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.BlurEffect).copy(sourceCompositionIndex = v)) } }
                    StudioToggleRow("Show Unblurred Content", cfg.showUnblurredContent) { v -> vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.BlurEffect).copy(showUnblurredContent = v)) } }
                    StudioToggleRow("Show Unblurred Under", cfg.showUnblurredContentUnder) { s ->
                        vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.BlurEffect).copy(showUnblurredContentUnder = s)) }
                    }
                    MediaAssetButton("IMPORT BLUR MASK"){uri->vm.attachLayerAsset(layer.common.id,uri,"mask")}
                    TextButton(onClick={vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.BlurEffect).copy(maskImage=""))}}){Text("CLEAR MASK")}
                    val masks = listOf("") + AuralisInspectorCatalog.maskTextures + uiState.project.compositions.filter { it.index != uiState.selectedCompositionIndex }.map { "composition:${it.index}" }
                    StudioChipSelector("Blur Mask Image", (masks + cfg.maskImage).distinct(), cfg.maskImage, AuralisInspectorCatalog::assetLabel) { v ->
                        vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.BlurEffect).copy(maskImage = v)) }
                    }
                    if(cfg.maskImage.isNotBlank()&&cfg.maskImage!="internalres:transparent"){
                        StudioChipSelector("Blur Mask Mode",com.vexo.studio.model.MaskMode.entries,cfg.maskMode,{it.label}){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.BlurEffect).copy(maskMode=v))}}
                        StudioSlider("Mask Strength",cfg.maskStrength,0f,1f,1f,"",.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.BlurEffect).copy(maskStrength=v))}},onCommit=::endDrag)
                        StudioSlider("Mask Contrast",cfg.maskContrast,.25f,8f,1f,"x",.05f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.BlurEffect).copy(maskContrast=v))}},onCommit=::endDrag)
                        StudioToggleRow("Mask Original Content",cfg.maskOriginalContent){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.BlurEffect).copy(maskOriginalContent=v))}}
                        StudioToggleRow("Screen-space Mask",cfg.maskScreenSpace){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.BlurEffect).copy(maskScreenSpace=v))}}
                        TextButton(onClick={vm.updateLayer(layer.common.id){it.copy(config=com.vexo.studio.engine.scene.EffectPropertyTools.resetMask(it.config as LayerConfig.BlurEffect))}}){Text("RESET MASK CONTROLS")}
                    }
                }
                addSection("Blur parameters", expandedSections["BlurEffect_Blurparameters"] == true, { toggleAccordion(expandedSections, "BlurEffect_Blurparameters") }) {
                    Text("QUICK BLUR STYLES",style=MaterialTheme.typography.labelSmall)
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())){
                    TextButton(onClick={vm.updateLayer(layer.common.id){it.copy(config=com.vexo.studio.engine.scene.EffectPropertyTools.resetBlur(it.config as LayerConfig.BlurEffect))}}){Text("RESET BLUR")}
                    TextButton(onClick={vm.updateLayer(layer.common.id){it.copy(config=com.vexo.studio.engine.scene.EffectPropertyTools.resetBloom(it.config as LayerConfig.BlurEffect))}}){Text("RESET BLOOM")}
                    TextButton(onClick={vm.updateLayer(layer.common.id){it.copy(config=com.vexo.studio.engine.scene.EffectPropertyTools.resetGlow(it.config as LayerConfig.BlurEffect))}}){Text("RESET GLOW")}
                    }
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())){
                        com.vexo.studio.engine.scene.BlurStyle.entries.forEach{style->
                            TextButton(onClick={vm.updateLayer(layer.common.id){it.copy(config=style.apply(it.config as LayerConfig.BlurEffect))}}){Text(style.label)}
                        }
                    }
                    StudioChipSelector("Blur Quality",com.vexo.studio.model.BlurQuality.entries,cfg.blurQuality,{it.name}){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.BlurEffect).copy(blurQuality=v))}}
                    StudioChipSelector("Filter Mode",com.vexo.studio.model.BlurFilterMode.entries,cfg.filterMode,{it.name.replace('_',' ')}){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.BlurEffect).copy(filterMode=v))}}
                    if(cfg.filterMode!=com.vexo.studio.model.BlurFilterMode.GAUSSIAN){
                    StudioSlider("Radial Strength",cfg.radialStrength,0f,1f,0.12f,"",0.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.BlurEffect).copy(radialStrength=v))}},onCommit=::endDrag)
                    StudioSlider("Radial Center X",cfg.radialCenterX,0f,1f,0.5f,"",0.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.BlurEffect).copy(radialCenterX=v))}},onCommit=::endDrag)
                    StudioSlider("Radial Center Y",cfg.radialCenterY,0f,1f,0.5f,"",0.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.BlurEffect).copy(radialCenterY=v))}},onCommit=::endDrag)
                    }
                    StudioChipSelector("Bloom Extraction",com.vexo.studio.model.BloomExtraction.entries,cfg.bloomExtraction,{it.name.replace('_',' ')}){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.BlurEffect).copy(bloomExtraction=v))}}
                    StudioSlider("Bloom Threshold",cfg.bloomThreshold,0f,1f,0f,"",0.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.BlurEffect).copy(bloomThreshold=v))}},onCommit=::endDrag)
                    StudioSlider("Bloom Soft Knee",cfg.bloomKnee,0f,0.5f,0.1f,"",0.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.BlurEffect).copy(bloomKnee=v))}},onCommit=::endDrag)
                    StudioSlider("Bloom Intensity",cfg.bloomIntensity,0f,4f,1f,"",0.05f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.BlurEffect).copy(bloomIntensity=v))}},onCommit=::endDrag)
                    StudioChipSelector("Blur Edge Mode",com.vexo.studio.model.EffectEdgeMode.entries,cfg.blurEdgeMode,{it.name}){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.BlurEffect).copy(blurEdgeMode=v))}}
                    StudioSlider("Blur Direction",cfg.blurAngleDeg,-180f,180f,0f,"°",1f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.BlurEffect).copy(blurAngleDeg=v))}},onCommit=::endDrag)
                    StudioSlider("Cross Axis Spread",cfg.blurCrossAxis,0f,2f,1f,"x",.02f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.BlurEffect).copy(blurCrossAxis=v))}},onCommit=::endDrag)
                    MeasureBindingControls("Blur Audio Binding",cfg.measureBlur,uiState.project.audioProviders.map{it.index},::beginDrag,::endDrag){v,undo->vm.updateLayer(layer.common.id,undo){it.copy(config=(it.config as LayerConfig.BlurEffect).copy(measureBlur=v))}}
                    StudioChipSelector("Glow Blend",BlendMode.entries,cfg.glowBlendMode?:cfg.blendModeContent,{it.label}){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.BlurEffect).copy(glowBlendMode=v))}}
                    StudioChipSelector("Original Content Blend",BlendMode.entries,cfg.unblurredBlendMode?:cfg.blendModeContent,{it.label}){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.BlurEffect).copy(unblurredBlendMode=v))}}
                    StudioSlider("Blur Radius", cfg.blurRadius, 0f, maxOf(3f, cfg.blurRadius), 2f, "", .01f, onValueChange = { v ->
                        beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.BlurEffect).copy(blurRadius = v)) }
                    }, onCommit = ::endDrag)
                    StudioSlider("Blur Multiplier", cfg.blurMultiplier, minOf(1f, cfg.blurMultiplier), maxOf(6f, cfg.blurMultiplier), 4.1f, "x", .01f, onValueChange = { v ->
                        beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.BlurEffect).copy(blurMultiplier = v)) }
                    }, onCommit = ::endDrag)
                }
                addSection("Blur glow layers", expandedSections["BlurEffect_GlowLayers"] == true, { toggleAccordion(expandedSections, "BlurEffect_GlowLayers") }) {
                    StudioSlider("Glow 1 Scale",cfg.layer1Scale,0f,10f,1f,"x",.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.BlurEffect).copy(layer1Scale=v))}},onCommit=::endDrag)
                    val glow1Axes=com.vexo.studio.engine.scene.LegacyGlowMath.axes(cfg.layer1Scale,cfg.layer1AxisRatio)
                    StudioSlider("Glow 1 Scale X",glow1Axes.first,0f,10f,1f,"x",.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){l->
                        val current=l.config as LayerConfig.BlurEffect
                        val (scale,ratio)=com.vexo.studio.engine.scene.LegacyGlowMath.editAxis(current.layer1Scale,current.layer1AxisRatio,v,true)
                        l.copy(config=current.copy(layer1Scale=scale,layer1AxisRatio=ratio))
                    }},onCommit=::endDrag)
                    StudioSlider("Glow 1 Scale Y",glow1Axes.second,0f,10f,1f,"x",.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){l->
                        val current=l.config as LayerConfig.BlurEffect
                        val (scale,ratio)=com.vexo.studio.engine.scene.LegacyGlowMath.editAxis(current.layer1Scale,current.layer1AxisRatio,v,false)
                        l.copy(config=current.copy(layer1Scale=scale,layer1AxisRatio=ratio))
                    }},onCommit=::endDrag)
                    StudioColorPickerRow("Glow 1 Color",cfg.layer1ColorArgb){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.BlurEffect).copy(layer1ColorArgb=v))}}
                    StudioSlider("Glow 2 Scale",cfg.layer2Scale,0f,10f,0f,"x",.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.BlurEffect).copy(layer2Scale=v))}},onCommit=::endDrag)
                    val glow2Axes=com.vexo.studio.engine.scene.LegacyGlowMath.axes(cfg.layer2Scale,cfg.layer2AxisRatio)
                    StudioSlider("Glow 2 Scale X",glow2Axes.first,0f,10f,0f,"x",.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){l->
                        val current=l.config as LayerConfig.BlurEffect
                        val (scale,ratio)=com.vexo.studio.engine.scene.LegacyGlowMath.editAxis(current.layer2Scale,current.layer2AxisRatio,v,true)
                        l.copy(config=current.copy(layer2Scale=scale,layer2AxisRatio=ratio))
                    }},onCommit=::endDrag)
                    StudioSlider("Glow 2 Scale Y",glow2Axes.second,0f,10f,0f,"x",.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){l->
                        val current=l.config as LayerConfig.BlurEffect
                        val (scale,ratio)=com.vexo.studio.engine.scene.LegacyGlowMath.editAxis(current.layer2Scale,current.layer2AxisRatio,v,false)
                        l.copy(config=current.copy(layer2Scale=scale,layer2AxisRatio=ratio))
                    }},onCommit=::endDrag)
                    StudioColorPickerRow("Glow 2 Color",cfg.layer2ColorArgb){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.BlurEffect).copy(layer2ColorArgb=v))}}
                    StudioSlider("Glow 3 Scale",cfg.layer3Scale,0f,10f,0f,"x",.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.BlurEffect).copy(layer3Scale=v))}},onCommit=::endDrag)
                    val glow3Axes=com.vexo.studio.engine.scene.LegacyGlowMath.axes(cfg.layer3Scale,cfg.layer3AxisRatio)
                    StudioSlider("Glow 3 Scale X",glow3Axes.first,0f,10f,0f,"x",.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){l->
                        val current=l.config as LayerConfig.BlurEffect
                        val (scale,ratio)=com.vexo.studio.engine.scene.LegacyGlowMath.editAxis(current.layer3Scale,current.layer3AxisRatio,v,true)
                        l.copy(config=current.copy(layer3Scale=scale,layer3AxisRatio=ratio))
                    }},onCommit=::endDrag)
                    StudioSlider("Glow 3 Scale Y",glow3Axes.second,0f,10f,0f,"x",.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){l->
                        val current=l.config as LayerConfig.BlurEffect
                        val (scale,ratio)=com.vexo.studio.engine.scene.LegacyGlowMath.editAxis(current.layer3Scale,current.layer3AxisRatio,v,false)
                        l.copy(config=current.copy(layer3Scale=scale,layer3AxisRatio=ratio))
                    }},onCommit=::endDrag)
                    StudioColorPickerRow("Glow 3 Color",cfg.layer3ColorArgb){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.BlurEffect).copy(layer3ColorArgb=v))}}
                }
            }
            is LayerConfig.RgbSplitEffect -> {
                addSection("Source & blend", expandedSections["RgbSplitEffect_Sourceblend"] == true, { toggleAccordion(expandedSections, "RgbSplitEffect_Sourceblend") }) {
                    StudioChipSelector("Source Composition", uiState.project.compositions.map { it.index }.filter { it != uiState.selectedCompositionIndex }, cfg.targetCompositionIndex, { "Composition $it" }) { v -> vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.RgbSplitEffect).copy(targetCompositionIndex = v)) } }
                    StudioChipSelector("Effect Blend",BlendMode.entries,cfg.effectBlendMode?:cfg.blendModeContent,{it.label}){v->vm.updateLayer(layer.common.id){l->
                        val current=l.config as LayerConfig.RgbSplitEffect
                        l.copy(config=current.copy(effectBlendMode=v,blendModeContent=if(current.effectBlendMode==null)BlendMode.ALPHA else current.blendModeContent))
                    }}
                    StudioChipSelector("Content Blend",BlendMode.entries,if(cfg.effectBlendMode==null)BlendMode.ALPHA else cfg.blendModeContent,{it.label}){v->vm.updateLayer(layer.common.id){l->
                        val current=l.config as LayerConfig.RgbSplitEffect
                        l.copy(config=current.copy(effectBlendMode=current.effectBlendMode?:current.blendModeContent,blendModeContent=v))
                    }}
                    StudioToggleRow("Source Under",cfg.showUnblurredContentUnder){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.RgbSplitEffect).copy(showUnblurredContentUnder=v))}}
                    StudioToggleRow("Source Above",cfg.showUnblurredContent){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.RgbSplitEffect).copy(showUnblurredContent=v))}}
                }
                addSection("Channel offsets", expandedSections["RgbSplitEffect_Channeloffsets"] == true, { toggleAccordion(expandedSections, "RgbSplitEffect_Channeloffsets") }) {
                    TextButton(onClick={vm.updateLayer(layer.common.id){it.copy(config=com.vexo.studio.engine.scene.EffectPropertyTools.resetRgb(it.config as LayerConfig.RgbSplitEffect))}}){Text("RESET OFFSETS")}
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())){
                        com.vexo.studio.engine.scene.RgbEffectStyle.entries.forEach{style->
                            TextButton(onClick={vm.updateLayer(layer.common.id){it.copy(config=style.apply(it.config as LayerConfig.RgbSplitEffect))}}){Text(style.label)}
                        }
                    }
                    StudioChipSelector("Aberration Mode",com.vexo.studio.model.AberrationMode.entries,cfg.aberrationMode,{it.name.replace('_',' ')}){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.RgbSplitEffect).copy(aberrationMode=v))}}
                    StudioChipSelector("RGB Edge Mode",com.vexo.studio.model.EffectEdgeMode.entries,cfg.edgeMode,{it.name}){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.RgbSplitEffect).copy(edgeMode=v))}}
                    StudioSlider("Red Displacement",cfg.redDisplacement,-2f,2f,1f,"x",.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.RgbSplitEffect).copy(redDisplacement=v))}},onCommit=::endDrag)
                    StudioSlider("Green Displacement",cfg.greenDisplacement,-2f,2f,0f,"x",.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.RgbSplitEffect).copy(greenDisplacement=v))}},onCommit=::endDrag)
                    StudioSlider("Blue Displacement",cfg.blueDisplacement,-2f,2f,-1f,"x",.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.RgbSplitEffect).copy(blueDisplacement=v))}},onCommit=::endDrag)
                    StudioSlider("Effect Mix",cfg.aberrationMix,0f,1f,1f,"",0.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.RgbSplitEffect).copy(aberrationMix=v))}},onCommit=::endDrag)
                    if(cfg.aberrationMode==com.vexo.studio.model.AberrationMode.RADIAL){
                    StudioSlider("Center X",cfg.aberrationCenterX,0f,1f,0.5f,"",0.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.RgbSplitEffect).copy(aberrationCenterX=v))}},onCommit=::endDrag)
                    StudioSlider("Center Y",cfg.aberrationCenterY,0f,1f,0.5f,"",0.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.RgbSplitEffect).copy(aberrationCenterY=v))}},onCommit=::endDrag)
                    }
                    MeasureBindingControls("RGB Split Audio Binding",cfg.splitMeasure,uiState.project.audioProviders.map{it.index},::beginDrag,::endDrag){v,undo->vm.updateLayer(layer.common.id,undo){it.copy(config=(it.config as LayerConfig.RgbSplitEffect).copy(splitMeasure=v))}}
                    MeasureBindingControls("RGB Multiplier Audio Binding",cfg.splitMultiplierMeasure,uiState.project.audioProviders.map{it.index},::beginDrag,::endDrag){v,undo->vm.updateLayer(layer.common.id,undo){it.copy(config=(it.config as LayerConfig.RgbSplitEffect).copy(splitMultiplierMeasure=v))}}
                    StudioSlider("Split Y", cfg.splitAmountY, -0.1f, 0.1f, 0.008f, "", 0.002f, onValueChange = { v ->
                        beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.RgbSplitEffect).copy(splitAmountY = v)) }
                    }, onCommit = ::endDrag)
                    StudioSlider("Split Multiplier", cfg.splitMultiplier, 0f, maxOf(6f, cfg.splitMultiplier), 3f, "x", .01f, onValueChange = { v ->
                        beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.RgbSplitEffect).copy(splitMultiplier = v)) }
                    }, onCommit = ::endDrag)
                    StudioSlider("Split X", cfg.splitAmountX, -0.1f, 0.1f, 0.015f, "", 0.002f, onValueChange = { v ->
                        beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.RgbSplitEffect).copy(splitAmountX = v)) }
                    }, onCommit = ::endDrag)
                }
                addSection("Channel colors", expandedSections["RgbSplitEffect_Channelcolors"] == true, { toggleAccordion(expandedSections, "RgbSplitEffect_Channelcolors") }) {
                    TextButton(onClick={vm.updateLayer(layer.common.id){it.copy(config=com.vexo.studio.engine.scene.EffectPropertyTools.resetRgbColors(it.config as LayerConfig.RgbSplitEffect))}}){Text("RESET CHANNEL COLORS")}
                    StudioColorPickerRow("RGB Effect Color", cfg.colorArgb) { v ->
                        vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.RgbSplitEffect).copy(colorArgb = v)) }
                    }
                    StudioColorPickerRow("Red Channel", cfg.splitColor0Argb) { v -> vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.RgbSplitEffect).copy(splitColor0Argb = v)) } }
                    StudioColorPickerRow("Green Channel", cfg.splitColor1Argb) { v -> vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.RgbSplitEffect).copy(splitColor1Argb = v)) } }
                    StudioColorPickerRow("Blue Channel", cfg.splitColor2Argb) { v -> vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.RgbSplitEffect).copy(splitColor2Argb = v)) } }
                }
            }
            is LayerConfig.MotionBlurEffect -> {
                addSection("Source & blend", expandedSections["MotionBlurEffect_Sourceblend"] == true, { toggleAccordion(expandedSections, "MotionBlurEffect_Sourceblend") }) {
                    StudioChipSelector("Source Composition", uiState.project.compositions.map { it.index }.filter { it != uiState.selectedCompositionIndex }, cfg.targetCompositionIndex, { "Composition $it" }) { v -> vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.MotionBlurEffect).copy(targetCompositionIndex = v)) } }
                    StudioToggleRow("Show Source Under", cfg.showUnblurredContentUnder) { v -> vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.MotionBlurEffect).copy(showUnblurredContentUnder = v)) } }
                    StudioToggleRow("Show Source Above", cfg.showUnblurredContent) { v -> vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.MotionBlurEffect).copy(showUnblurredContent = v)) } }
                    StudioChipSelector("Content Blend", BlendMode.entries, cfg.blendModeContent, { it.label }) { v -> vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.MotionBlurEffect).copy(blendModeContent = v)) } }
                }
                addSection("Motion trail", expandedSections["MotionBlurEffect_Motiontrail"] == true, { toggleAccordion(expandedSections, "MotionBlurEffect_Motiontrail") }) {
                    TextButton(onClick={vm.updateLayer(layer.common.id){it.copy(config=com.vexo.studio.engine.scene.EffectPropertyTools.resetMotion(it.config as LayerConfig.MotionBlurEffect))}}){Text("RESET MOTION")}
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())){
                        com.vexo.studio.engine.scene.MotionEffectStyle.entries.forEach{style->
                            TextButton(onClick={vm.updateLayer(layer.common.id){it.copy(config=style.apply(it.config as LayerConfig.MotionBlurEffect))}}){Text(style.label)}
                        }
                    }
                    StudioChipSelector("Motion Source",com.vexo.studio.model.MotionSource.entries,cfg.motionSource,{it.label}){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.MotionBlurEffect).copy(motionSource=v))}}
                    StudioToggleRow("Relative Motion",cfg.relativeMotionMode){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.MotionBlurEffect).copy(relativeMotionMode=v))}}
                    if(cfg.motionSource==com.vexo.studio.model.MotionSource.MANUAL){
                        StudioSlider("Motion X",cfg.manualMotionX,-.25f,.25f,.025f,"",.001f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.MotionBlurEffect).copy(manualMotionX=v))}},onCommit=::endDrag)
                        StudioSlider("Motion Y",cfg.manualMotionY,-.25f,.25f,0f,"",.001f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.MotionBlurEffect).copy(manualMotionY=v))}},onCommit=::endDrag)
                    }
                    if(cfg.motionSource==com.vexo.studio.model.MotionSource.MANUAL){
                        StudioSlider("Manual Spin",cfg.manualRotationDeg,-90f,90f,0f,"°",.5f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.MotionBlurEffect).copy(manualRotationDeg=v))}},onCommit=::endDrag)
                        StudioSlider("Manual Zoom Trail",cfg.manualZoom,-.5f,.5f,0f,"x",.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.MotionBlurEffect).copy(manualZoom=v))}},onCommit=::endDrag)
                    }else StudioToggleRow("Include Rotation & Zoom",cfg.includeRotationAndZoom){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.MotionBlurEffect).copy(includeRotationAndZoom=v))}}
                    StudioChipSelector("Exposure Direction",com.vexo.studio.model.MotionExposure.entries,cfg.exposureMode,{it.name}){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.MotionBlurEffect).copy(exposureMode=v))}}
                    StudioChipSelector("Motion Samples",com.vexo.studio.model.MotionSampleQuality.entries,cfg.sampleQuality,{it.name+" / "+it.samples}){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.MotionBlurEffect).copy(sampleQuality=v))}}
                    StudioChipSelector("Motion Edge Mode",com.vexo.studio.model.EffectEdgeMode.entries,cfg.edgeMode,{it.name}){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.MotionBlurEffect).copy(edgeMode=v))}}
                    StudioSlider("Shutter Angle",cfg.shutterAngle,0f,360f,180f,"°",1f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.MotionBlurEffect).copy(shutterAngle=v))}},onCommit=::endDrag)
                    StudioSlider("Motion Pivot X",cfg.motionPivotX,0f,1f,.5f,"",.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.MotionBlurEffect).copy(motionPivotX=v))}},onCommit=::endDrag)
                    StudioSlider("Motion Pivot Y",cfg.motionPivotY,0f,1f,.5f,"",.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.MotionBlurEffect).copy(motionPivotY=v))}},onCommit=::endDrag)
                    StudioSlider("Trail Persistence",cfg.trailPersistence,0f,.95f,.65f,"",.01f,onValueChange={v->beginDrag();vm.updateLayer(layer.common.id,false){it.copy(config=(it.config as LayerConfig.MotionBlurEffect).copy(trailPersistence=v))}},onCommit=::endDrag)
                    StudioColorPickerRow("Trail Tint", cfg.colorArgb) { v -> vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.MotionBlurEffect).copy(colorArgb = v)) } }
                    MeasureBindingControls("Motion Blur Audio Binding",cfg.blurAmountMeasure,uiState.project.audioProviders.map{it.index},::beginDrag,::endDrag){v,undo->vm.updateLayer(layer.common.id,undo){it.copy(config=(it.config as LayerConfig.MotionBlurEffect).copy(blurAmountMeasure=v))}}
                    StudioChipSelector("Motion Effect Blend",BlendMode.entries,cfg.effectBlendMode?:cfg.blendModeContent,{it.label}){v->vm.updateLayer(layer.common.id){it.copy(config=(it.config as LayerConfig.MotionBlurEffect).copy(effectBlendMode=v))}}
                    StudioSlider("Blur Amount", cfg.blurAmountMultiplier, 0f, 3f, 0.85f, "x", 0.05f, onValueChange = { v ->
                        beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.MotionBlurEffect).copy(blurAmountMultiplier = v)) }
                    }, onCommit = ::endDrag)
                }
            }
            is LayerConfig.MirrorEffect -> {
                addSection("Source", expandedSections["MirrorEffect_Source"] == true, { toggleAccordion(expandedSections, "MirrorEffect_Source") }) {
                    StudioChipSelector("Source Composition", uiState.project.compositions.map { it.index }.filter { it != uiState.selectedCompositionIndex }, cfg.targetCompositionIndex, { "Composition $it" }) { v -> vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.MirrorEffect).copy(targetCompositionIndex = v)) } }
                }
                addSection("Mirror geometry", expandedSections["MirrorEffect_Mirrorgeometry"] == true, { toggleAccordion(expandedSections, "MirrorEffect_Mirrorgeometry") }) {
                    TextButton(onClick={vm.updateLayer(layer.common.id){it.copy(config=com.vexo.studio.engine.scene.EffectPropertyTools.resetMirror(it.config as LayerConfig.MirrorEffect))}}){Text("RESET MIRROR")}
                    StudioChipSelector("Mirror Mode", MirrorMode.entries, cfg.mirrorMode, { it.label }) { m ->
                        vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.MirrorEffect).copy(mirrorMode = m)) }
                    }
                    StudioSlider("Mirror Repeats", cfg.repeatCount.toFloat(), 1f, 12f, 1f, "", 1f, onValueChange = { v -> beginDrag(); vm.updateLayer(layer.common.id, false) { it.copy(config = (it.config as LayerConfig.MirrorEffect).copy(repeatCount = v.toInt())) } }, onCommit = ::endDrag)
                    StudioToggleRow("Flip Mirror", cfg.flipMirror) { f ->
                        vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.MirrorEffect).copy(flipMirror = f)) }
                    }
                }
                addSection("Tint", expandedSections["MirrorEffect_Tint"] == true, { toggleAccordion(expandedSections, "MirrorEffect_Tint") }) {
                    StudioColorPickerRow("Mirror Tint", cfg.colorArgb) { v -> vm.updateLayer(layer.common.id) { it.copy(config = (it.config as LayerConfig.MirrorEffect).copy(colorArgb = v)) } }
                }
            }
        }
        if (editorial) AuralisInspectorChapters(sections, propertyQuery, inspectorScroll, uiState.selectedLayerId)
        else InspectorSectionGrid(sections, propertyQuery)
        Spacer(Modifier.height(16.dp))
    }
    }
}

@UnstableApi
@Composable
private fun AudioProviderEditorSection(
    vm: StudioViewModel,
    uiState: StudioUiState,
    settings: AppSettings,
    expandedSections: MutableMap<String, Boolean>,
    onBeginDrag: () -> Unit,
    onEndDrag: () -> Unit,
    compactLandscape:Boolean=false,
    editorialScroll: ScrollState? = null,
) {
    val palette = LocalVexoPalette.current
    val provider = uiState.project.audioProviders.firstOrNull { it.index == uiState.selectedProviderIndex }
        ?: uiState.project.audioProviders.first()
    val editorial = editorialScroll != null
    if (editorial) {
        AuralisInspectorContext("Analysis source", provider.tag)
        AuralisInspectorRail(
            uiState.project.audioProviders.map { it.index to "#${it.index}  ${it.tag}" },
            provider.index, vm::selectAudioProvider,
            trailing = { TextButton(onClick = vm::addAudioProvider, enabled = uiState.project.audioProviders.size < 16) { EditorialText("+ Source") } }
        )
    } else {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        uiState.project.audioProviders.forEach { p ->
            val active = p.index == provider.index
            Box(
                modifier = Modifier
                    .border(1.dp, if (active) palette.accent else palette.border, palette.shape)
                    .background(if (active) palette.accent else palette.glassPanel, palette.shape)
                    .clickable { vm.selectAudioProvider(p.index) }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text("#${p.index} ${p.tag}", style = MaterialTheme.typography.labelSmall, color = if (active) palette.accentOn else palette.textPrimary)
            }
        }
        Box(
            modifier = Modifier
                .border(1.dp, palette.border, palette.shape)
                .background(palette.panelElevated,palette.shape)
                .clickable { vm.addAudioProvider() }
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Text("+ PROVIDER", style = MaterialTheme.typography.labelSmall, color = palette.accent)
        }
    }

    }
    if (editorial) AuralisSignalReadout(vm, provider) else ProviderMonitor(vm,provider,compact=compactLandscape)
    var providerAction by remember(provider.id){mutableStateOf("")}
    HoldFullscreenOverlay(providerAction.isNotEmpty())
    var providerName by remember(provider.id){mutableStateOf(provider.tag)}
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())){
        TextButton(onClick={providerName=provider.tag;providerAction="rename"}){if (editorial) EditorialText("Rename") else Text("RENAME")}
        TextButton(enabled=uiState.project.audioProviders.size<16,onClick={vm.duplicateAudioProvider(provider.index)}){if (editorial) EditorialText("Duplicate") else Text("DUPLICATE")}
        TextButton(onClick={providerAction="reset"}){if (editorial) EditorialText("Reset") else Text("RESET")}
        TextButton(enabled=uiState.project.audioProviders.size>1,onClick={providerAction="delete"}){if (editorial) EditorialText("Remove") else Text("DELETE")}
    }
    if(providerAction.isNotEmpty())AlertDialog(onDismissRequest={providerAction=""},title={Text(providerAction.uppercase()+" PROVIDER")},text={
        when(providerAction){
            "rename"->OutlinedTextField(providerName,{providerName=it.take(80)},singleLine=true,label={Text("Provider name")})
            "delete"->Text("Bindings using this provider will move to the first remaining provider.")
            else->Text("Reset analysis parameters to defaults while keeping the provider identity.")
        }
    },confirmButton={TextButton(enabled=providerAction!="rename"||providerName.isNotBlank(),onClick={
        when(providerAction){"rename"->vm.renameAudioProvider(provider.index,providerName);"delete"->vm.deleteAudioProvider(provider.index);"reset"->vm.resetAudioProvider(provider.index)}
        providerAction=""
    }){Text("CONFIRM")}},dismissButton={TextButton(onClick={providerAction=""}){Text("CANCEL")}})
    val sections = mutableListOf<InspectorSection>()
    fun addSection(title: String, expanded: Boolean, onToggle: () -> Unit, content: @Composable () -> Unit) {
        sections.add(InspectorSection(title, expanded, onToggle, content))
    }
    addSection(
        title = "GENERAL & SPECTRUM",
        expanded = expandedSections["provider_general"] ?: false,
        onToggle = { toggleAccordion(expandedSections, "provider_general") }
    ) {
        StudioChipSelector("Sample Mode", SampleProviderType.entries, provider.sampleProvider, { it.aveeName }) { mode ->
            vm.updateAudioProvider(provider.index) { it.copy(sampleProvider = mode) }
        }
        StudioChipSelector("FFT Size", listOf(128, 256, 512, 1024, 2048, 4096, 8192), provider.fftSize, { "${Integer.numberOfTrailingZeros(it)} · $it" }) { sz ->
            vm.updateAudioProvider(provider.index) { it.copy(fftSize = sz,hopSize=it.hopSize.coerceAtMost(sz)) }
        }
        StudioChipSelector("Window", WindowType.entries, provider.window, { it.label }) { win ->
            vm.updateAudioProvider(provider.index) { it.copy(window = win) }
        }
        StudioChipSelector("Channel Mode", ChannelMode.entries, provider.channelMode, { it.label }) { ch ->
            vm.updateAudioProvider(provider.index) { it.copy(channelMode = ch) }
        }
        StudioToggleRow("Provider Enabled", provider.enabled) { v -> vm.updateAudioProvider(provider.index) { it.copy(enabled = v) } }
        StudioSlider("Pre-smoothing",provider.preSmooth,minOf(.1f,provider.preSmooth),1f,.5f,"",.01f,onValueChange={v->onBeginDrag();vm.updateAudioProvider(provider.index,false){it.copy(preSmooth=v)}},onCommit=onEndDrag)
        StudioSlider("Smooth", provider.smooth, 0.1f, 1f, 0.75f, "", 0.01f, onValueChange = { v ->
            onBeginDrag(); vm.updateAudioProvider(provider.index, false) { it.copy(smooth = v) }
        }, onCommit = onEndDrag)
        StudioSlider("Sample Output Count", provider.sampleOutCount.toFloat(), 1f, 512f, 100f, "bars", 1f, onValueChange = { v ->
            onBeginDrag(); vm.updateAudioProvider(provider.index, false) { it.copy(sampleOutCount = v.toInt()) }
        }, onCommit = onEndDrag)
        StudioSlider("Output Multiplier", provider.outputMultiplier, .1f, maxOf(3f, provider.outputMultiplier), .753f, "x", .001f, onValueChange = { v ->
            onBeginDrag(); vm.updateAudioProvider(provider.index, false) { it.copy(outputMultiplier = v) }
        }, onCommit = onEndDrag)
        StudioToggleRow("Mirror Samples", provider.mirrorSamples) { m ->
            vm.updateAudioProvider(provider.index) { it.copy(mirrorSamples = m) }
        }
        StudioSlider("Repeat Samples", provider.repeatSamples.toFloat(), 1f, 6f, 1f, "x", 1f, onValueChange = { v ->
            onBeginDrag(); vm.updateAudioProvider(provider.index, false) { it.copy(repeatSamples = v.toInt()) }
        }, onCommit = onEndDrag)
        StudioSlider("Edge Gap", provider.startAndEndGap.toFloat(), 0f, 30f, 0f, "bars", 1f, onValueChange = { v ->
            onBeginDrag(); vm.updateAudioProvider(provider.index, false) { it.copy(startAndEndGap = v.toInt()) }
        }, onCommit = onEndDrag)
    }

    addSection(
        title = "HZ RANGE & FILTERING",
        expanded = expandedSections["provider_hz"] ?: false,
        onToggle = { toggleAccordion(expandedSections, "provider_hz") }
    ) {
        StudioSlider("Lower Hz", provider.lowerHz, 10f, maxOf(300f, provider.lowerHz), 52.5f, "Hz", .5f, onValueChange = { v ->
            onBeginDrag(); vm.updateAudioProvider(provider.index, false) { it.copy(lowerHz = v) }
        }, onCommit = onEndDrag)
        StudioSlider("Higher Hz", provider.higherHz, 300f, maxOf(18000f, provider.higherHz), 16000f, "Hz", 1f, onValueChange = { v ->
            onBeginDrag(); vm.updateAudioProvider(provider.index, false) { it.copy(higherHz = v) }
        }, onCommit = onEndDrag)
        StudioSlider("Hz Linear Factor", provider.hzLinearFactor, 0f, 1f, 0.15f, "", 0.02f, onValueChange = { v ->
            onBeginDrag(); vm.updateAudioProvider(provider.index, false) { it.copy(hzLinearFactor = v) }
        }, onCommit = onEndDrag)
        StudioSlider("Frequency Shift", provider.freqShift, minOf(0f, provider.freqShift), 1f, 0f, "", 0.01f, onValueChange = { v ->
            onBeginDrag(); vm.updateAudioProvider(provider.index, false) { it.copy(freqShift = v) }
        }, onCommit = onEndDrag)
        StudioSlider("A-Weighting", provider.aWeight, 0f, 1f, 0.2f, "", 0.02f, onValueChange = { v ->
            onBeginDrag(); vm.updateAudioProvider(provider.index, false) { it.copy(aWeight = v) }
        }, onCommit = onEndDrag)
        StudioSlider("Filter Radius", provider.filterRadius.toFloat(), 0f, 20f, 1f, "bins", 1f, onValueChange = { v ->
            onBeginDrag(); vm.updateAudioProvider(provider.index, false) { it.copy(filterRadius = v.toInt()) }
        }, onCommit = onEndDrag)
        StudioSlider("Filter Strength", provider.filterStrength, minOf(.1f, provider.filterStrength), 2f, 0.62f, "", 0.01f, onValueChange = { v ->
            onBeginDrag(); vm.updateAudioProvider(provider.index, false) { it.copy(filterStrength = v) }
        }, onCommit = onEndDrag)
    }

    addSection(
        title = "RESPONSE & BEAT ENVELOPE",
        expanded = expandedSections["provider_response"] ?: false,
        onToggle = { toggleAccordion(expandedSections, "provider_response") }
    ) {
        RegisteredSlider("attackMs", provider.attackMs, settings.showPropertyHelpHints, { v ->
            onBeginDrag(); vm.updateAudioProvider(provider.index, false) { it.copy(attackMs = v) }
        }, onEndDrag)
        RegisteredSlider("releaseMs", provider.releaseMs, settings.showPropertyHelpHints, { v ->
            onBeginDrag(); vm.updateAudioProvider(provider.index, false) { it.copy(releaseMs = v) }
        }, onEndDrag)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())){
            com.vexo.studio.engine.audio.AudioResponseStyle.entries.forEach{style->
                TextButton(onClick={vm.updateAudioProvider(provider.index){style.apply(it)}}){Text(style.label)}
            }
        }
        StudioToggleRow("Continuous spectrum mapping",provider.continuousSpectrum){v->vm.updateAudioProvider(provider.index){it.copy(continuousSpectrum=v)}}
        Text("Smooth fractional FFT bands, balanced mirror and repeat. Turn off for legacy mapping.",style=MaterialTheme.typography.labelSmall,color=palette.textSecondary)
        StudioSlider("Bass Boost",provider.bassBoost,.5f,3f,1f,"x",.05f,onValueChange={v->onBeginDrag();vm.updateAudioProvider(provider.index,false){it.copy(bassBoost=v)}},onCommit=onEndDrag)
        StudioSlider("Mid Boost",provider.midBoost,.5f,3f,1f,"x",.05f,onValueChange={v->onBeginDrag();vm.updateAudioProvider(provider.index,false){it.copy(midBoost=v)}},onCommit=onEndDrag)
        StudioSlider("Treble Boost",provider.trebleBoost,.5f,3f,1f,"x",.05f,onValueChange={v->onBeginDrag();vm.updateAudioProvider(provider.index,false){it.copy(trebleBoost=v)}},onCommit=onEndDrag)
        StudioSlider("Spectrum Noise Floor",provider.spectrumNoiseFloor,0f,.2f,0f,"",.002f,onValueChange={v->onBeginDrag();vm.updateAudioProvider(provider.index,false){it.copy(spectrumNoiseFloor=v)}},onCommit=onEndDrag)
        StudioSlider("Spectrum Compression",provider.spectrumCompression,.5f,2f,1f,"",.05f,onValueChange={v->onBeginDrag();vm.updateAudioProvider(provider.index,false){it.copy(spectrumCompression=v)}},onCommit=onEndDrag)
        StudioChipSelector("FFT hop (samples)",listOf(64,128,256,512,1024,2048,4096).filter{it<=provider.fftSize},provider.hopSize,{"$it"}){v->vm.updateAudioProvider(provider.index){it.copy(hopSize=v)}}
        StudioToggleRow("Adaptive Beat Detection",provider.adaptiveBeat){v->vm.updateAudioProvider(provider.index){it.copy(adaptiveBeat=v)}}
        if(provider.adaptiveBeat){
            StudioToggleRow("Transient Beat Detection",provider.transientBeat){v->vm.updateAudioProvider(provider.index){it.copy(transientBeat=v)}}
            if(provider.transientBeat){
                StudioChipSelector("Onset Mode",com.vexo.studio.model.AudioOnsetMode.entries,provider.onsetMode,{it.name.replace('_',' ')}){v->vm.updateAudioProvider(provider.index){it.copy(onsetMode=v)}}
                if(provider.onsetMode==com.vexo.studio.model.AudioOnsetMode.SPECTRAL_FLUX){
                    StudioSlider("Onset Bass Bias",provider.onsetBassBias,0f,1f,.65f,"",.05f,onValueChange={v->onBeginDrag();vm.updateAudioProvider(provider.index,false){it.copy(onsetBassBias=v)}},onCommit=onEndDrag)
                    StudioSlider("Onset Baseline",provider.onsetBaselineMs,80f,1500f,320f,"ms",10f,onValueChange={v->onBeginDrag();vm.updateAudioProvider(provider.index,false){it.copy(onsetBaselineMs=v)}},onCommit=onEndDrag)
                    StudioSlider("Onset Threshold Ratio",provider.onsetThresholdRatio,1f,5f,2.1f,"x",.05f,onValueChange={v->onBeginDrag();vm.updateAudioProvider(provider.index,false){it.copy(onsetThresholdRatio=v)}},onCommit=onEndDrag)
                    StudioSlider("Onset Noise Floor",provider.onsetNoiseFloor,0f,.2f,.015f,"",.005f,onValueChange={v->onBeginDrag();vm.updateAudioProvider(provider.index,false){it.copy(onsetNoiseFloor=v)}},onCommit=onEndDrag)
                }
            }
            if(provider.transientBeat)StudioSlider("Beat Cooldown",provider.beatCooldownMs.toFloat(),40f,300f,100f,"ms",5f,onValueChange={v->onBeginDrag();vm.updateAudioProvider(provider.index,false){it.copy(beatCooldownMs=v.toInt())}},onCommit=onEndDrag)
        }
        StudioSlider("Beat Pulse Duration",provider.beatPulseDurationMs.toFloat(),40f,600f,180f,"ms",5f,onValueChange={v->onBeginDrag();vm.updateAudioProvider(provider.index,false){it.copy(beatPulseDurationMs=v.toInt())}},onCommit=onEndDrag)
        StudioToggleRow("Enhanced Frequency Response",provider.enhancedBands){v->vm.updateAudioProvider(provider.index){it.copy(enhancedBands=v)}}
        if(provider.enhancedBands)StudioSlider("Band Response Gain",provider.bandResponseGain,.25f,3f,1f,"x",.05f,onValueChange={v->onBeginDrag();vm.updateAudioProvider(provider.index,false){it.copy(bandResponseGain=v)}},onCommit=onEndDrag)
        StudioSlider("Band Attack",provider.bandAttackMs,0f,600f,0f,"ms",5f,onValueChange={v->onBeginDrag();vm.updateAudioProvider(provider.index,false){it.copy(bandAttackMs=v)}},onCommit=onEndDrag)
        StudioSlider("Band Release",provider.bandReleaseMs,0f,600f,0f,"ms",5f,onValueChange={v->onBeginDrag();vm.updateAudioProvider(provider.index,false){it.copy(bandReleaseMs=v)}},onCommit=onEndDrag)
        StudioSlider("Beat Smooth", provider.beatSmooth, 0.1f, 1f, 0.4f, "", 0.01f, onValueChange = { v ->
            onBeginDrag(); vm.updateAudioProvider(provider.index, false) { it.copy(beatSmooth = v) }
        }, onCommit = onEndDrag)
        if(!provider.adaptiveBeat){
        StudioSlider("Beat Range Lower", provider.beatRangeValueLower, 0f, 50f, 0.7f, "", 0.1f, onValueChange = { v ->
            onBeginDrag(); vm.updateAudioProvider(provider.index, false) { it.copy(beatRangeValueLower = v) }
        }, onCommit = onEndDrag)
        StudioSlider("Beat Range Higher", provider.beatRangeValueHigher, 0f, 100f, 35f, "", 0.1f, onValueChange = { v ->
            onBeginDrag(); vm.updateAudioProvider(provider.index, false) { it.copy(beatRangeValueHigher = v) }
        }, onCommit = onEndDrag)
        }
        StudioSlider("Peak Hold", provider.peakHoldMs, 0f, 1000f, 180f, "", 5f, onValueChange = { v ->
            onBeginDrag(); vm.updateAudioProvider(provider.index, false) { it.copy(peakHoldMs = v) }
        }, onCommit = onEndDrag)
        StudioSlider("Peak Decay", provider.peakDecay, 0.5f, 0.995f, 0.85f, "", 0.005f, onValueChange = { v ->
            onBeginDrag(); vm.updateAudioProvider(provider.index, false) { it.copy(peakDecay = v) }
        }, onCommit = onEndDrag)
        RegisteredSlider("beatSensitivity", provider.beatSensitivity, settings.showPropertyHelpHints, { v ->
            onBeginDrag(); vm.updateAudioProvider(provider.index, false) { it.copy(beatSensitivity = v) }
        }, onEndDrag)
        StudioSlider("Beat Range First", provider.beatRangeBarFirst, 0f, 1f, 0f, "", 0.02f, onValueChange = { v ->
            onBeginDrag(); vm.updateAudioProvider(provider.index, false) { it.copy(beatRangeBarFirst = v) }
        }, onCommit = onEndDrag)
        StudioSlider("Beat Range Last", provider.beatRangeBarLast, 0f, 1f, 0.2f, "", 0.02f, onValueChange = { v ->
            onBeginDrag(); vm.updateAudioProvider(provider.index, false) { it.copy(beatRangeBarLast = v) }
        }, onCommit = onEndDrag)
    }
    if (editorialScroll != null) AuralisInspectorChapters(sections, LocalInspectorQuery.current, editorialScroll, provider.id)
    else InspectorSectionGrid(sections, LocalInspectorQuery.current)
}

internal fun toggleAccordion(sections: MutableMap<String, Boolean>, key: String) {
    val wasOpen=sections[key] ?: (key=="transform"&&sections.isEmpty())
    sections.clear()
    sections["transform"]=false
    sections[key]=!wasOpen
}

private val LocalInspectorQuery=staticCompositionLocalOf{ "" }

@Composable
internal fun ExpandableSectionHeader(
    title: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable () -> Unit
) {
    val query=LocalInspectorQuery.current
    if(query.isNotBlank()&&!InspectorSearch.matches(title,query))return
    val opened=expanded
    val palette = LocalVexoPalette.current
    val sectionBorder by animateColorAsState(gridTileBorder(palette, selected = opened),tween(160),label="section border")
    val sectionBackground by animateColorAsState(if(opened)palette.panelElevated else Color.Transparent,tween(160),label="section heading")
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, sectionBorder, palette.shape)
            .background(gridTileBrush(palette, selected = opened), palette.shape)
            .clip(palette.shape)
            .animateContentSize(tween(180))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(sectionBackground)
                .semantics{stateDescription=if(opened)"Expanded" else "Collapsed"}
                .clickable(role=Role.Button,onClick = onToggle)
                .padding(horizontal = 10.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = if (opened) palette.accent else palette.textPrimary, modifier = Modifier.weight(1f))
        }
        if (opened) {
            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                content()
            }
        }
    }
}

private enum class AssetSection { IMPORT, LINKED, TEXTURES }

@UnstableApi
@Composable
private fun AssetsTab(
    vm: StudioViewModel,
    uiState: StudioUiState,
    onPickImage: () -> Unit
) {
    val palette = LocalVexoPalette.current
    val selected = vm.currentSelectedLayer()
    val hasImage = selected?.type == LayerType.IMAGE
    val canEditTextures = hasImage && selected?.common?.locked == false
    var section by rememberSaveable(uiState.project.id) { mutableStateOf(AssetSection.IMPORT.name) }
    var pendingTexture by rememberSaveable(uiState.project.id, selected?.common?.id) { mutableStateOf<String?>(null) }
    val tools = listOf(
        Triple(AssetSection.IMPORT, "Import", "Image or video"),
        Triple(AssetSection.LINKED, "Linked files", "Project media"),
        Triple(AssetSection.TEXTURES, "Textures", if (hasImage) "Selected image" else "Select an image layer")
    )
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("ASSET LIBRARY", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
        InspectorTileGrid(tools, featured = { it.first == AssetSection.IMPORT }) { (mode, title, subtitle), modifier ->
            InspectorTile(title, section == mode.name, onClick = {
                section = mode.name
                pendingTexture = null
            }, modifier = modifier, subtitle = subtitle, featured = mode == AssetSection.IMPORT)
        }
        when (section) {
            AssetSection.IMPORT.name -> {
                Text("Choose a file from your device.", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                if (hasImage && !canEditTextures) {
                    Text("Unlock the selected image layer before replacing its media.", color = palette.danger,
                        style = MaterialTheme.typography.bodySmall)
                } else {
                    InspectorTile(
                        if (hasImage) "IMPORT TO SELECTED IMAGE" else "IMPORT AS NEW LAYER",
                        active = false, onClick = onPickImage, modifier = Modifier.fillMaxWidth(),
                        subtitle = "Image or video", featured = true
                    )
                }
            }
            AssetSection.LINKED.name -> ProjectAssetInventory(vm, uiState)
            AssetSection.TEXTURES.name -> {
                if (!hasImage || selected == null) {
                    Text("Select an image layer in Layers to use textures and album artwork.", color = palette.textSecondary,
                        style = MaterialTheme.typography.bodySmall)
                } else if (!canEditTextures) {
                    Text("Unlock this layer before replacing its media.", color = palette.danger,
                        style = MaterialTheme.typography.bodySmall)
                } else {
                    val cfg = selected.config as LayerConfig.Image
                    Text("BUILT-IN TEXTURES", style = MaterialTheme.typography.labelMedium, color = palette.accent)
                    InspectorTileGrid(listOf(
                        "internalres:vignette80" to "Studio Vignette 80",
                        "internalres:particle_circle_blur4" to "Soft Radial Glow",
                        "internalres:white" to "Pure White",
                        "internalres:black" to "Solid Black"
                    )) { (resKey, title), modifier ->
                        val active = cfg.sourceType == ImageSourceType.INTERNAL && cfg.internalRes == resKey
                        val pending = pendingTexture == resKey
                        InspectorTile(
                            title, active || pending, onClick = { pendingTexture = if (pending) null else resKey },
                            modifier = modifier, subtitle = if (pending) "Ready to apply" else if (active) "In use" else null
                        )
                    }
                    pendingTexture?.let { key ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = { pendingTexture = null }) { Text("CANCEL") }
                            TextButton(onClick = {
                                vm.updateLayer(selected.common.id) { layer ->
                                    val image = layer.config as? LayerConfig.Image
                                    if (layer.common.locked || image == null) layer else layer.copy(
                                        config = image.copy(sourceType = ImageSourceType.INTERNAL, internalRes = key, videoEnabled = false, customUri = null)
                                    )
                                }
                                pendingTexture = null
                            }) { Text("APPLY") }
                        }
                    }
                    TextButton(onClick = {
                        vm.updateLayer(selected.common.id) { layer ->
                            val image = layer.config as? LayerConfig.Image
                            if (layer.common.locked || image == null) layer else layer.copy(
                                config = image.copy(sourceType = ImageSourceType.ALBUM_ART, customUri = null, videoEnabled = false)
                            )
                        }
                        pendingTexture = null
                    }) { Text("RESTORE ALBUM ART") }
                }
            }
        }
    }
}

@UnstableApi
@Composable
private fun PresetsTab(
    vm: StudioViewModel,
    onImportPreset: () -> Unit,
    onExportPreset: () -> Unit
) {
    val palette = LocalVexoPalette.current
    var showDefaults by rememberSaveable { mutableStateOf(false) }
    var showLayerRecipes by rememberSaveable { mutableStateOf(false) }
    if (showDefaults) DefaultPresetPicker(vm, onDismiss = { showDefaults = false })
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 8.dp, vertical = 5.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text("PRESET STUDIO", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
        PresetWorkspaceAction(
            "Default presets", StudioIcons.Grid, Modifier.fillMaxWidth().testTag("open_default_presets"),
            featured = true
        ) { showDefaults = true }
        SavedPresetLibraryPanel(vm)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            PresetWorkspaceAction("Import .VEX", StudioIcons.Import, Modifier.weight(1f), onClick = onImportPreset)
            PresetWorkspaceAction("Export .VEX", StudioIcons.Export, Modifier.weight(1f), onClick = onExportPreset)
        }
        PresetWorkspaceAction(if (showLayerRecipes) "Hide layer presets" else "Layer presets",
            StudioIcons.Layers, Modifier.fillMaxWidth()) { showLayerRecipes = !showLayerRecipes }
        if (showLayerRecipes) LayerPresetLibrary(vm)
    }
}

fun formatDuration(ms: Long): String {
    val sec = (ms / 1000L).coerceAtLeast(0L)
    return "%d:%02d".format(sec / 60, sec % 60)
}

@Composable
private fun MediaAssetButton(label:String, mimeTypes:List<String> = listOf("image/*"), onPicked:(android.net.Uri)->Unit){
    var pending by remember{mutableStateOf<android.net.Uri?>(null)}
    HoldFullscreenOverlay(pending != null)
    val picker=androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.OpenDocument()){uri->pending=uri}
    TextButton(onClick={picker.launch(mimeTypes.toTypedArray())}){Text(label)}
    pending?.let{uri->AlertDialog(onDismissRequest={pending=null},title={Text("Apply asset?")},text={Text("Use selected media for this property?")},confirmButton={TextButton(onClick={onPicked(uri);pending=null}){Text("APPLY")}},dismissButton={TextButton(onClick={pending=null}){Text("CANCEL")}})}
}

@Composable
private fun TransformMeasureControls(cfg:com.vexo.studio.model.MeasureConfig,ids:List<Int>,range:ClosedFloatingPointRange<Float>,scalar:Boolean,uniform:Boolean,begin:()->Unit,end:()->Unit,onChange:(com.vexo.studio.model.MeasureConfig,Boolean)->Unit){
    StudioChipSelector("Measure",MeasureWhat.entries.filter{it!=MeasureWhat.KEYFRAME},cfg.measureWhat,{it.label}){v->onChange(cfg.copy(measureWhat=v),true)}
    StudioChipSelector("Audio Provider",(ids+cfg.providerIndex).distinct(),cfg.providerIndex,{"#$it"}){v->onChange(cfg.copy(providerIndex=v),true)}
    if(cfg.measureWhat!=MeasureWhat.NOTHING){
        val x=if(scalar)(cfg.amountA+cfg.amountB)*.5f else cfg.amountA
        StudioSlider(if(scalar)"Amount" else if(uniform)"Uniform Amount" else "Amount X",x,range.start,range.endInclusive,0f,"",.01f,onValueChange={v->begin();onChange(cfg.copy(amountA=v,amountB=if(scalar||uniform)v else cfg.amountB),false)},onCommit=end)
        if(!scalar&&!uniform)StudioSlider("Amount Y",cfg.amountB,range.start,range.endInclusive,0f,"",.01f,onValueChange={v->begin();onChange(cfg.copy(amountB=v),false)},onCommit=end)
        StudioSlider("Response Smoothing",cfg.smoothing,0f,1f,.25f,"",.01f,onValueChange={v->begin();onChange(cfg.copy(smoothing=v),false)},onCommit=end)
        StudioSlider("Trigger Threshold",cfg.triggerThreshold,0f,.99f,0f,"",.01f,onValueChange={v->begin();onChange(cfg.copy(triggerThreshold=v),false)},onCommit=end)
        TextButton(onClick={onChange(com.vexo.studio.model.MeasureConfig(providerIndex=cfg.providerIndex),true)}){Text("RESET BINDING")}
    }
}

@Composable
private fun MeasureBindingControls(label:String,cfg:com.vexo.studio.model.MeasureConfig,ids:List<Int>,begin:()->Unit,end:()->Unit,onChange:(com.vexo.studio.model.MeasureConfig,Boolean)->Unit){
    Text(label.uppercase(),style=MaterialTheme.typography.labelMedium)
    StudioChipSelector("Measure",MeasureWhat.entries.filter{it!=MeasureWhat.KEYFRAME},cfg.measureWhat,{it.label}){v->onChange(cfg.copy(measureWhat=v),true)}
    StudioChipSelector("Audio Provider",(ids+cfg.providerIndex).distinct(),cfg.providerIndex,{"#$it"}){v->onChange(cfg.copy(providerIndex=v),true)}
    StudioSlider("Amount X",cfg.amountA,-8f,8f,0f,"",.01f,onValueChange={v->begin();onChange(cfg.copy(amountA=v),false)},onCommit=end)
    StudioSlider("Amount Y",cfg.amountB,-8f,8f,0f,"",.01f,onValueChange={v->begin();onChange(cfg.copy(amountB=v),false)},onCommit=end)
    StudioSlider("Response Smoothing",cfg.smoothing,0f,1f,.25f,"",.01f,onValueChange={v->begin();onChange(cfg.copy(smoothing=v),false)},onCommit=end)
    StudioSlider("Trigger Threshold",cfg.triggerThreshold,0f,.99f,0f,"",.01f,onValueChange={v->begin();onChange(cfg.copy(triggerThreshold=v),false)},onCommit=end)
}

@UnstableApi
@Composable
private fun TransformKeyframePanel(vm:StudioViewModel,ui:StudioUiState,layer:LayerNode){
    val playback by vm.playbackState.collectAsState()
    val keys=com.vexo.studio.engine.scene.LayerPropertyAnimation.keys(layer)
    var selectedKey by rememberSaveable(layer.common.id){mutableStateOf("posX")}
    val key=selectedKey.takeIf{it in keys}?:keys.first()
    var snap by rememberSaveable(layer.common.id){mutableStateOf(true)}
    var selectedFrame by remember(layer.common.id,key){mutableStateOf<Long?>(null)}
    fun snapTime(t:Long):Long=if(snap)com.vexo.studio.engine.scene.LayerPropertyAnimation.snap(t,ui.project.exportSettings.fps)else t.coerceIn(0L,86400000L)
    var mode by remember{mutableStateOf(com.vexo.studio.model.InterpolationType.LINEAR)}
    var draft by remember(layer.common.id,key){mutableStateOf(com.vexo.studio.engine.scene.LayerPropertyAnimation.value(layer,key).toString())}
    val track=ui.project.keyframes.firstOrNull{it.targetLayerId==layer.common.id&&it.propertyKey==com.vexo.studio.engine.scene.LayerPropertyAnimation.trackKey(key)}
    val frames=track?.keyframes.orEmpty().sortedBy{it.timeMs}
    val palette=LocalVexoPalette.current
    var editTime by remember(layer.common.id,key){mutableStateOf<Long?>(null)}
    HoldFullscreenOverlay(editTime != null)
    var timeDraft by remember{mutableStateOf("")}
    val duration=maxOf(1000L,playback.durationMs,frames.lastOrNull()?.timeMs?:0L)
    var draggedTime by remember(layer.common.id,key,track){mutableStateOf<Long?>(null)}
    var dragTarget by remember(layer.common.id,key,track){mutableStateOf<Long?>(null)}
    var dragStartX by remember{mutableStateOf(0f)}
    var zoom by rememberSaveable(layer.common.id){mutableStateOf(1f)}
    var scroll by rememberSaveable(layer.common.id){mutableStateOf(0f)}
    var page by remember(layer.common.id,key){mutableStateOf(0)}
    val window=com.vexo.studio.engine.scene.TimelineWindow.create(duration,zoom,scroll)
    val visibleFrames=frames.filter{it.timeMs in window.start..window.end}
    val pages=((frames.size+19)/20).coerceAtLeast(1)
    val currentPage=page.coerceIn(0,pages-1)
    LaunchedEffect(frames,selectedFrame){if(selectedFrame!=null&&frames.none{it.timeMs==selectedFrame})selectedFrame=null}
    StudioChipSelector("Property",keys,key,{com.vexo.studio.engine.scene.LayerPropertyAnimation.label(it)}){selectedKey=it}
    StudioToggleRow("Snap to export frames",snap){snap=it}
    StudioChipSelector("Interpolation",com.vexo.studio.model.InterpolationType.entries,mode,{it.name}){mode=it}
    CurvePreview(mode)
    Text("Playhead: "+formatDuration(playback.positionMs),style=MaterialTheme.typography.labelMedium)
    StudioSlider("Timeline zoom",zoom,1f,16f,1f,"x",1f,onValueChange={zoom=it;scroll=com.vexo.studio.engine.scene.TimelineWindow.centerFraction(duration,it,playback.positionMs)})
    if(zoom>1f)StudioSlider("Timeline scroll",scroll,0f,1f,0f,"",.01f,onValueChange={scroll=it})
    StudioIconButton(StudioIcons.Center, "Center playhead", {
        scroll = com.vexo.studio.engine.scene.TimelineWindow.centerFraction(duration, zoom, playback.positionMs)
    })
    Text("Drag a diamond to move it. Tap a diamond to edit or ruler to seek.",style=MaterialTheme.typography.labelSmall)
    Canvas(Modifier.fillMaxWidth().height(44.dp).background(palette.panelElevated,palette.shape).pointerInput(window,track,playback.durationMs){
        detectTapGestures{p->
            val hit=visibleFrames.minByOrNull{kotlin.math.abs(window.fraction(it.timeMs)*size.width-p.x)}
                ?.takeIf{kotlin.math.abs(window.fraction(it.timeMs)*size.width-p.x)<=12.dp.toPx()}
            if(hit!=null){selectedFrame=hit.timeMs;draft=hit.value.toString();mode=hit.interpolation}
            else selectedFrame=null
            if(playback.durationMs>0)vm.playbackController.seekTo((hit?.timeMs?:window.timeAt(p.x/size.width.coerceAtLeast(1))).coerceIn(0L,playback.durationMs))
        }
    }.pointerInput(window,track,snap,ui.project.exportSettings.fps,layer.common.locked){
        if (layer.common.locked) return@pointerInput
        detectHorizontalDragGestures(onDragStart={p->
            val closest=visibleFrames.minByOrNull{kotlin.math.abs(window.fraction(it.timeMs)*size.width-p.x)}
            if(closest!=null&&kotlin.math.abs(window.fraction(closest.timeMs)*size.width-p.x)<=18.dp.toPx()){
                draggedTime=closest.timeMs;dragTarget=closest.timeMs;dragStartX=p.x-window.fraction(closest.timeMs)*size.width
            }
        },onDragEnd={
            val old=draggedTime;val next=dragTarget
            if(old!=null&&next!=null&&old!=next&&vm.moveTransformKeyframe(layer.common.id,key,old,next)){selectedFrame=next}
            draggedTime=null;dragTarget=null
        },onDragCancel={draggedTime=null;dragTarget=null}){change,_->
            if(draggedTime!=null){change.consume();dragTarget=snapTime(window.timeAt((change.position.x-dragStartX)/size.width.coerceAtLeast(1))).coerceAtMost(duration)}
        }
    }){
        val y=size.height*.5f
        drawLine(palette.border,Offset(0f,y),Offset(size.width,y),2.dp.toPx())
        visibleFrames.forEach{frame->
            val t=if(frame.timeMs==draggedTime)dragTarget?:frame.timeMs else frame.timeMs
            val x=window.fraction(t)*size.width
            val r=if(frame.timeMs==draggedTime)6.dp.toPx() else 4.dp.toPx()
            val diamond=androidx.compose.ui.graphics.Path().apply{moveTo(x,y-r);lineTo(x+r,y);lineTo(x,y+r);lineTo(x-r,y);close()}
            drawPath(diamond,if(frame.timeMs==selectedFrame)palette.textPrimary else palette.accent)
        }
        val x=window.fraction(playback.positionMs)*size.width
        if(playback.positionMs in window.start..window.end)drawLine(palette.textPrimary,Offset(x,0f),Offset(x,size.height),1.dp.toPx())
    }
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())){
        TextButton(enabled=frames.any{it.timeMs<playback.positionMs},onClick={frames.lastOrNull{it.timeMs<playback.positionMs}?.let{vm.playbackController.seekTo(it.timeMs)}}){Text("PREV KEY")}
        TextButton(enabled=frames.any{it.timeMs>playback.positionMs},onClick={frames.firstOrNull{it.timeMs>playback.positionMs}?.let{vm.playbackController.seekTo(it.timeMs)}}){Text("NEXT KEY")}
        TextButton(onClick={draft=com.vexo.studio.engine.scene.KeyframeEvaluator.evaluate(track,selectedFrame?:playback.positionMs,com.vexo.studio.engine.scene.LayerPropertyAnimation.value(layer,key)).toString()}){Text("READ VALUE")}
    }
    val editingTime=selectedFrame?.takeIf{t->frames.any{it.timeMs==t}}
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())){
        TextButton(enabled=editingTime!=null,onClick={vm.copyKeyframes(layer.common.id,key,editingTime)}){Text("COPY KEY")}
        TextButton(enabled=frames.isNotEmpty(),onClick={vm.copyKeyframes(layer.common.id,key,null)}){Text("COPY TRACK")}
        TextButton(enabled=!layer.common.locked,onClick={vm.editKeyframeTrack(layer.common.id,key,"paste",snapTime(playback.positionMs))}){Text("PASTE AT PLAYHEAD")}
        TextButton(enabled=editingTime!=null&&!layer.common.locked,onClick={vm.copyKeyframes(layer.common.id,key,editingTime);vm.editKeyframeTrack(layer.common.id,key,"paste",snapTime(playback.positionMs))}){Text("DUPLICATE AT PLAYHEAD")}
        TextButton(enabled=frames.size>1&&!layer.common.locked,onClick={vm.editKeyframeTrack(layer.common.id,key,"reverse");selectedFrame=null}){Text("REVERSE")}
        TextButton(enabled=frames.size>1&&!layer.common.locked,onClick={vm.editKeyframeTrack(layer.common.id,key,"retime",factor=.5f);selectedFrame=null}){Text("2X SPEED")}
        TextButton(enabled=frames.size>1&&!layer.common.locked,onClick={vm.editKeyframeTrack(layer.common.id,key,"retime",factor=2f);selectedFrame=null}){Text("0.5X SPEED")}
    }
    if(editingTime!=null){
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
            Text("EDITING KEY: "+formatDuration(editingTime),color=palette.accent,style=MaterialTheme.typography.labelSmall,modifier=Modifier.weight(1f))
            TextButton(onClick={selectedFrame=null}){Text("USE PLAYHEAD")}
        }
    }
    OutlinedTextField(draft,{draft=it.take(24)},label={Text(if(editingTime!=null)"Keyframe value" else "Value at playhead")},singleLine=true,modifier=Modifier.fillMaxWidth())
    val value=draft.toFloatOrNull()?.takeIf{it.isFinite()}
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){
        TextButton(enabled=value!=null&&!layer.common.locked,onClick={value?.let{vm.putTransformKeyframe(layer.common.id,key,editingTime?:snapTime(playback.positionMs),it,mode)}}){Text("ADD / UPDATE KEY")}
        TextButton(enabled=track!=null&&!layer.common.locked,onClick={vm.removeTransformKeyframe(layer.common.id,key,null);selectedFrame=null}){Text("CLEAR")}
    }
    if(pages>1)Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){
        TextButton(enabled=currentPage>0,onClick={page=currentPage-1}){Text("PREVIOUS")}
        Text("${currentPage+1} / $pages",style=MaterialTheme.typography.labelSmall)
        TextButton(enabled=currentPage<pages-1,onClick={page=currentPage+1}){Text("NEXT")}
    }
    frames.drop(currentPage*20).take(20).forEach{frame->
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
            Text(formatDuration(frame.timeMs)+" · "+("%.3f".format(frame.value))+" · "+frame.interpolation.name,modifier=Modifier.weight(1f),style=MaterialTheme.typography.labelSmall)
            TextButton(onClick={selectedFrame=frame.timeMs;vm.playbackController.seekTo(frame.timeMs);draft=frame.value.toString();mode=frame.interpolation}){Text("EDIT")}
            TextButton(onClick={editTime=frame.timeMs;timeDraft=(frame.timeMs/1000.0).toString()}){Text("TIME")}
            TextButton(onClick={vm.removeTransformKeyframe(layer.common.id,key,frame.timeMs)}){Text("X")}
        }
    }
    editTime?.let{old->
        val value=timeDraft.toDoubleOrNull()?.takeIf{it.isFinite()&&it>=0&&it<=86400}
        AlertDialog(onDismissRequest={editTime=null},title={Text("MOVE KEYFRAME")},text={
            OutlinedTextField(timeDraft,{timeDraft=it.take(16)},label={Text("Time in seconds")},singleLine=true)
        },confirmButton={TextButton(enabled=value!=null,onClick={value?.let{val next=snapTime((it*1000).toLong());if(vm.moveTransformKeyframe(layer.common.id,key,old,next)){selectedFrame=next;editTime=null}}}){Text("MOVE")}},dismissButton={TextButton(onClick={editTime=null}){Text("CANCEL")}})
    }

}

@Composable
private fun TimingNumber(label:String,ms:Long,commit:(Long)->Unit){
    var draft by remember(ms){mutableStateOf((ms/1000.0).toString())}
    val parsed=draft.toDoubleOrNull()?.takeIf{it.isFinite()&&it>=0&&it<=86400}
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
        OutlinedTextField(draft,{draft=it.take(16)},label={Text(label+" (s)")},singleLine=true,modifier=Modifier.weight(1f),isError=parsed==null)
        TextButton(enabled=parsed!=null,onClick={parsed?.let{commit((it*1000).toLong())}}){Text("SET")}
    }
}

@Composable
private fun CurvePreview(mode:com.vexo.studio.model.InterpolationType){
    val palette=LocalVexoPalette.current
    Canvas(Modifier.fillMaxWidth().height(64.dp).background(palette.panelElevated,palette.shape)){
        val pad=6.dp.toPx()
        fun y(v:Float)=size.height-pad-(v+.15f)/1.3f*(size.height-2*pad)
        drawLine(palette.border,Offset(pad,y(0f)),Offset(size.width-pad,y(0f)),1.dp.toPx())
        drawLine(palette.border,Offset(pad,y(1f)),Offset(size.width-pad,y(1f)),1.dp.toPx())
        val path=androidx.compose.ui.graphics.Path()
        for(i in 0..64){
            val t=i/64f
            val x=pad+(size.width-2*pad)*t
            val y=y(com.vexo.studio.engine.scene.AnimationCurves.ease(mode,t))
            if(i==0)path.moveTo(x,y)else path.lineTo(x,y)
        }
        drawPath(path,palette.accent,style=androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx()))
    }
}

@UnstableApi
@Composable
private fun MotionPresetPanel(vm:StudioViewModel,layer:LayerNode){
    val playback by vm.playbackState.collectAsState()
    val saved by vm.motionPresets.collectAsState()
    var recipe by remember{mutableStateOf(com.vexo.studio.engine.scene.MotionRecipe.FADE_IN)}
    var duration by remember{mutableStateOf(1f)}
    var strength by remember{mutableStateOf(1f)}
    var selectedSaved by remember{mutableStateOf("")}
    var name by remember{mutableStateOf("")}
    var confirm by remember{mutableStateOf(false)}
    HoldFullscreenOverlay(confirm)
    var useSaved by remember{mutableStateOf(false)}
    StudioChipSelector("Motion preset",com.vexo.studio.engine.scene.MotionRecipe.entries,recipe,{it.label}){recipe=it}
    StudioSlider("Preset duration",duration,.1f,10f,1f,"s",.1f,onValueChange={duration=it})
    StudioSlider("Strength",strength,0f,2f,1f,"x",.05f,onValueChange={strength=it})
    TextButton(onClick={useSaved=false;confirm=true}){Text("APPLY AT PLAYHEAD")}
    OutlinedTextField(name,{name=it.take(60)},label={Text("Save keyframes as preset")},singleLine=true,modifier=Modifier.fillMaxWidth())
    TextButton(enabled=name.isNotBlank(),onClick={vm.saveMotionPreset(layer.common.id,name);name=""}){Text("SAVE MOTION PRESET")}
    if(saved.isNotEmpty()){
        StudioChipSelector("Saved motion",saved.map{it.name},selectedSaved,{it}){selectedSaved=it}
        Row(Modifier.horizontalScroll(rememberScrollState())){
            TextButton(enabled=saved.any{it.name==selectedSaved},onClick={useSaved=true;confirm=true}){Text("APPLY SAVED")}
            TextButton(enabled=saved.any{it.name==selectedSaved},onClick={vm.deleteMotionPreset(selectedSaved);selectedSaved=""}){Text("REMOVE SAVED")}
        }
    }
    if(confirm)AlertDialog(onDismissRequest={confirm=false},title={Text("APPLY ANIMATION?")},text={Text("Replaces existing keyframes for the affected transform properties. Saved presets use absolute values and the selected duration.")},confirmButton={TextButton(onClick={vm.applyMotionPreset(layer.common.id,if(useSaved)null else recipe,if(useSaved)selectedSaved else null,playback.positionMs,(duration*1000).toLong(),strength);confirm=false}){Text("APPLY")}},dismissButton={TextButton(onClick={confirm=false}){Text("CANCEL")}})
}

@UnstableApi
@Composable
private fun LayerPresetSavePanel(vm:StudioViewModel,layer:LayerNode){
    var open by remember(layer.common.id){mutableStateOf(false)}
    HoldFullscreenOverlay(open)
    var name by remember(layer.common.id){mutableStateOf(layer.common.name)}
    val supported=com.vexo.studio.engine.scene.SceneGraph.referencesOf(layer.config).isEmpty()
    TextButton(enabled=supported,onClick={open=true}){Text("SAVE LAYER PRESET")}
    if(!supported)Text("Composition-dependent layers can be saved in a VEXO project instead.",style=MaterialTheme.typography.labelSmall)
    if(open)AlertDialog(onDismissRequest={open=false},title={Text("SAVE LAYER STYLE")},text={
        Column{
            OutlinedTextField(name,{name=it.take(60)},label={Text("Preset name")},singleLine=true)
            Text("Includes transform, native effects, timing and keyframes. Imported image/video becomes album art; external masks, fonts and textures are not embedded. Same name replaces the saved preset.")
        }
    },confirmButton={TextButton(enabled=name.isNotBlank(),onClick={vm.saveLayerPreset(layer.common.id,name);open=false}){Text("SAVE")}},dismissButton={TextButton(onClick={open=false}){Text("CANCEL")}})
}
@UnstableApi
@Composable
private fun LayerPresetLibrary(vm:StudioViewModel){
    val palette=LocalVexoPalette.current
    val presets by vm.layerPresets.collectAsState()
    var query by rememberSaveable{mutableStateOf("")}
    var remove by remember{mutableStateOf<String?>(null)}
    HoldFullscreenOverlay(remove != null)
    Text("MY LAYER PRESETS · "+presets.size+"/32",style=MaterialTheme.typography.labelMedium,color=palette.accent)
    vm.currentSelectedLayer()?.let{LayerPresetSavePanel(vm,it)}
    if(presets.isEmpty())Text("Save a selected layer to reuse its style in another project.",style=MaterialTheme.typography.labelSmall)
    else {
        CompactStudioSearch(query,{query=it.take(80)},"Find layer preset",Modifier.fillMaxWidth())
        presets.filter{it.name.contains(query,true)||it.layer.type.label.contains(query,true)}.forEach{p->
            Row(Modifier.fillMaxWidth().background(palette.panelElevated,palette.shape).padding(6.dp),verticalAlignment=Alignment.CenterVertically){
                Column(Modifier.weight(1f)){
                    Text(p.name,maxLines=1,overflow=TextOverflow.Ellipsis,style=MaterialTheme.typography.bodyMedium)
                    Text(p.layer.type.label+" · "+p.tracks.sumOf{it.keyframes.size}+" keys",style=MaterialTheme.typography.labelSmall,color=palette.textSecondary)
                }
                TextButton(onClick={vm.addSavedLayerPreset(p.id)}){Text("ADD")}
                IconButton(onClick={remove=p.id},modifier=Modifier.size(32.dp)){Icon(Icons.Outlined.Delete,"Delete preset",tint=palette.danger,modifier=Modifier.size(16.dp))}
            }
        }
    }
    remove?.let{id->AlertDialog(onDismissRequest={remove=null},title={Text("DELETE SAVED PRESET?")},text={Text("Existing project layers will not be affected.")},confirmButton={TextButton(onClick={vm.deleteLayerPreset(id);remove=null}){Text("DELETE")}},dismissButton={TextButton(onClick={remove=null}){Text("CANCEL")}})}
}


@UnstableApi
@Composable
internal fun AuralisAdvancedInspector(vm: StudioViewModel, state: StudioUiState, settings: AppSettings,
                                      modifier: Modifier, audioFirst: Boolean = false) {
    Box(modifier.testTag("auralis_advanced_inspector")) {
        PropertiesTab(vm, state, settings, compactLandscape = true, startProvider = audioFirst, editorial = true)
    }
}
