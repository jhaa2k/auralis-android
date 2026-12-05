package com.vexo.studio.ui.screens
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import com.vexo.studio.ui.theme.StudioText as Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.util.UnstableApi
import com.vexo.studio.model.*
import com.vexo.studio.engine.scene.*
import com.vexo.studio.ui.StudioViewModel
import com.vexo.studio.ui.StudioUiState
import com.vexo.studio.ui.theme.LocalVexoPalette
import com.vexo.studio.ui.components.StudioChipSelector
import com.vexo.studio.ui.components.CompactStudioSlider
import com.vexo.studio.ui.components.StudioIconButton
import com.vexo.studio.ui.components.StudioIcons
import androidx.compose.runtime.saveable.rememberSaveable
import kotlin.math.roundToLong

@UnstableApi
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun ColumnScope.LayerTimelinePanel(vm:StudioViewModel,ui:StudioUiState,comp:CompositionNode){
    val palette=LocalVexoPalette.current
    val playback by vm.playbackState.collectAsState()
    var mode by remember{mutableStateOf(TimelineDragMode.MOVE)}
    var zoom by rememberSaveable(ui.project.id, comp.index){mutableFloatStateOf(1f)}
    var scrollFraction by rememberSaveable(ui.project.id, comp.index){mutableFloatStateOf(0f)}
    var snap by rememberSaveable(ui.project.id, comp.index){mutableStateOf(true)}
    val duration=playback.durationMs
    val trackId = playback.queue.getOrNull(playback.currentIndex)?.id
    var scrubPosition by remember(trackId) { mutableStateOf<Long?>(null) }
    val playhead = scrubPosition ?: playback.positionMs
    val layerIds=remember(comp.layers){comp.layers.map{it.common.id}.toSet()}
    val lastKey=remember(ui.project.keyframes,layerIds){ui.project.keyframes.filter{it.targetLayerId in layerIds}.flatMap{it.keyframes}.maxOfOrNull{it.timeMs.coerceIn(0L,86400000L)}?:0L}
    val total=maxOf(if(duration>0)1000L else 10000L,duration,comp.layers.maxOfOrNull{maxOf(it.common.timing.startMs+100L,it.common.timing.endMs)}?:0L,lastKey)
    val window=TimelineWindow.create(total,zoom,scrollFraction)
    val fps=ui.project.exportSettings.fps
    fun snapTime(t:Long)=if(snap)LayerPropertyAnimation.snap(t,fps)else t
    fun fraction(t:Long)=window.fraction(t)
    fun stamp(t:Long)="%d:%02d".format(t/60000,t/1000%60)
    LazyColumn(Modifier.fillMaxWidth().weight(1f).padding(horizontal = 6.dp)) {
        item(key = "timeline controls") {
            Column {
                Text("Layer timeline",style=MaterialTheme.typography.labelMedium,color=palette.accent,modifier=Modifier.padding(6.dp))
                StudioChipSelector("Drag mode", TimelineDragMode.entries, mode, {
                    when (it) {
                        TimelineDragMode.MOVE -> "Move"
                        TimelineDragMode.TRIM_START -> "Trim start"
                        TimelineDragMode.TRIM_END -> "Trim end"
                    }
                }) { mode = it }
                Row(Modifier.fillMaxWidth().padding(horizontal=6.dp),verticalAlignment=Alignment.CenterVertically){
                    Text("Zoom ${zoom.toInt()}×",style=MaterialTheme.typography.labelSmall,modifier=Modifier.width(72.dp))
                    CompactStudioSlider("Timeline zoom", zoom, { next ->
                        val anchor = playback.positionMs.takeIf { it in window.start..window.end } ?: window.timeAt(.5f)
                        scrollFraction = TimelineWindow.centerFraction(total, next, anchor)
                        zoom = next
                    }, Modifier.weight(1f).height(36.dp), 1f, 16f, 1f, defaultValue = 1f)
                    StudioIconButton(StudioIcons.Center, "Center playhead", {
                        scrollFraction = TimelineWindow.centerFraction(total, zoom, playback.positionMs)
                    })
                }
                if(window.span<total)CompactStudioSlider("Timeline scroll",scrollFraction,{scrollFraction=it},Modifier.fillMaxWidth().height(28.dp).padding(horizontal=6.dp))
                Row(Modifier.fillMaxWidth().padding(horizontal=6.dp),verticalAlignment=Alignment.CenterVertically){
                    Text("Frame snap",style=MaterialTheme.typography.labelSmall,modifier=Modifier.weight(1f))
                    Switch(checked=snap,onCheckedChange={snap=it},modifier=Modifier.height(32.dp))
                }
                if (duration <= 0) Text("Import audio to scrub the timeline.", style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(horizontal = 6.dp))
                Text("${stamp(window.start)} – ${stamp(window.end)} / ${stamp(total)}",
                    style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 6.dp))
            }
        }
        stickyHeader(key = "timeline ruler") {
            Row(Modifier.fillMaxWidth().background(palette.panel),verticalAlignment=Alignment.CenterVertically){
                Text(stamp(playhead), style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(84.dp))
                fun seekTarget(x: Float, width: Int): Long =
                    snapTime(window.timeAt(x / width.coerceAtLeast(1))).coerceIn(0L, duration)
                Canvas(
                    Modifier.weight(1f).height(34.dp).background(palette.panelElevated)
                        .pointerInput(window, duration, snap, fps, trackId) {
                            if (duration > 0) detectTapGestures { point ->
                                vm.playbackController.seekTo(seekTarget(point.x, size.width))
                            }
                        }
                        .pointerInput(window, duration, snap, fps, trackId) {
                            if (duration > 0) detectHorizontalDragGestures(
                                onDragStart = { scrubPosition = seekTarget(it.x, size.width) },
                                onDragEnd = {
                                    scrubPosition?.let(vm.playbackController::seekTo)
                                    scrubPosition = null
                                },
                                onDragCancel = { scrubPosition = null }
                            ) { change, _ ->
                                change.consume()
                                scrubPosition = seekTarget(change.position.x, size.width)
                            }
                        }
                ) {
                    for (i in 0..20) {
                        val x = size.width * i / 20f
                        val height = size.height * if (i % 5 == 0) .75f else .35f
                        drawLine(palette.border, Offset(x, 0f), Offset(x, height), 1.dp.toPx())
                    }
                    val x = fraction(playhead) * size.width
                    if (x in 0f..size.width) drawLine(palette.accent, Offset(x, 0f), Offset(x, size.height), 2.dp.toPx())
                }
            }
        }
        if (comp.layers.isEmpty()) item(key = "timeline empty") {
            Text("No layers in this composition.", modifier = Modifier.padding(12.dp))
        }
        items(comp.layers,key={ "layer ${it.common.id}" }){layer->
            val t=layer.common.timing
            var draft by remember(layer.common.id,t){mutableStateOf<LayerTiming?>(null)}
            var delta by remember(layer.common.id,t){mutableStateOf(0f)}
            val shown=draft?:t
            val markers=remember(ui.project.keyframes,layer.common.id){ui.project.keyframes.filter{it.targetLayerId==layer.common.id}.flatMap{it.keyframes}.map{it.timeMs}.distinct().sorted()}
            Row(Modifier.fillMaxWidth().height(42.dp),verticalAlignment=Alignment.CenterVertically){
                Text(layer.common.name,style=MaterialTheme.typography.labelSmall,color=if(ui.selectedLayerId==layer.common.id)palette.accent else palette.textPrimary,maxLines=2,overflow=TextOverflow.Ellipsis,modifier=Modifier.width(84.dp).clickable{vm.selectLayer(layer.common.id);vm.selectStudioTab(StudioTab.PROPERTIES)})
                Canvas(Modifier.weight(1f).height(32.dp).background(palette.panelElevated).pointerInput(t,total,window,mode,layer.common.locked,snap,fps){
                    if (!layer.common.locked) detectHorizontalDragGestures(
                        onDragStart = { point ->
                            val clipEnd = t.endMs.takeIf { it > 0 } ?: total
                            val tolerance = 8.dp.toPx()
                            val left = fraction(t.startMs) * size.width
                            val right = fraction(clipEnd) * size.width
                            delta = 0f
                            draft = t.takeIf {
                                t.startMs < window.end && clipEnd > window.start &&
                                    point.x >= left - tolerance && point.x <= right + tolerance
                            }
                        },
                        onDragEnd = {
                            draft?.takeIf { it != t }?.let { vm.setTimelineTiming(layer.common.id, it) }
                            draft = null
                        },
                        onDragCancel = { draft = null }
                    ) { change, amount ->
                        if (draft != null) {
                            change.consume()
                            delta += amount
                            val shift = (delta.toDouble() / size.width.coerceAtLeast(1) * window.span).roundToLong()
                            draft = if (snap) TimelineEditing.editSnapped(t, shift, total, mode, fps)
                                else TimelineEditing.edit(t, shift, total, mode)
                        }
                    }
                }){
                    val rawStart=fraction(shown.startMs)*size.width
                    val rawEnd=fraction(if(shown.endMs>0)shown.endMs else total)*size.width
                    val start=rawStart.coerceIn(0f,size.width)
                    val end=rawEnd.coerceIn(0f,size.width)
                    val width=(end-start).coerceAtLeast(0f)
                    val color=if(layer.common.visible)palette.accent else palette.textSecondary
                    drawRect(color.copy(alpha=if(layer.common.locked).25f else .55f),Offset(start,4.dp.toPx()),Size(width,(size.height-8.dp.toPx()).coerceAtLeast(0f)))
                    val fadeIn=(shown.fadeInMs.toFloat()/window.span*size.width).coerceIn(0f,(rawEnd-rawStart).coerceAtLeast(0f))
                    val fadeOut=(shown.fadeOutMs.toFloat()/window.span*size.width).coerceIn(0f,(rawEnd-rawStart).coerceAtLeast(0f))
                    clipRect(0f,0f,size.width,size.height){
                        if(fadeIn>0)drawLine(palette.textPrimary,Offset(rawStart,size.height-4.dp.toPx()),Offset(rawStart+fadeIn,4.dp.toPx()),1.dp.toPx())
                        if(fadeOut>0)drawLine(palette.textPrimary,Offset(rawEnd-fadeOut,4.dp.toPx()),Offset(rawEnd,size.height-4.dp.toPx()),1.dp.toPx())
                    }
                    markers.filter{it in window.start..window.end}.forEach{time->
                        val x=fraction(time)*size.width;val y=size.height*.5f;val r=3.dp.toPx()
                        val path=androidx.compose.ui.graphics.Path().apply{moveTo(x,y-r);lineTo(x+r,y);lineTo(x,y+r);lineTo(x-r,y);close()}
                        drawPath(path,palette.textPrimary)
                    }
                    val play=fraction(playhead)*size.width
                    if(play in 0f..size.width)drawLine(palette.textPrimary,Offset(play,0f),Offset(play,size.height),1.dp.toPx())
                }
            }
        }
    }
}
