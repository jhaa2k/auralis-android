package com.vexo.studio.ui.screens

import com.vexo.studio.ui.components.AuralisClearDialogDim
import android.graphics.Bitmap
import android.graphics.Paint
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import android.util.LruCache
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.vexo.studio.engine.scene.CanvasBackground
import com.vexo.studio.engine.scene.*
import com.vexo.studio.engine.gl.*
import com.vexo.studio.model.*
import com.vexo.studio.ui.StudioViewModel
import com.vexo.studio.ui.components.StudioIcons
import com.vexo.studio.ui.theme.LocalVexoPalette
import com.vexo.studio.ui.theme.gridTileBorder
import com.vexo.studio.ui.theme.gridTileBrush
import com.vexo.studio.ui.theme.StudioText as Text
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay

/** Browse and preview in one bounded pop-up. Only the explicitly animated detail uses GL. */
@androidx.media3.common.util.UnstableApi
@Composable
internal fun DefaultPresetPicker(vm: StudioViewModel, onDismiss: () -> Unit) {
    val palette = LocalVexoPalette.current
    var classics by rememberSaveable { mutableStateOf(false) }
    val templates = remember(vm, classics) {
        if (classics) vm.availableTemplates() else ModernDefaultPresets.designs
    }
    var query by rememberSaveable { mutableStateOf("") }
    var categoryName by rememberSaveable { mutableStateOf(PresetCategory.ALL.name) }
    val category = PresetCategory.entries.firstOrNull { it.name == categoryName } ?: PresetCategory.ALL
    val filtered = remember(templates, query, category) {
        templates.filter { PresetPreviewData.matches(it, query, category) }
    }
    val categories = remember(templates) {
        val present = templates.flatMap(PresetPreviewData::categories).toSet()
        PresetCategory.entries.filter { it == PresetCategory.ALL || it in present }
    }
    val grid = rememberLazyGridState()
    val categoryScroll = rememberScrollState()
    val tileWidth = (102 * LocalDensity.current.fontScale.coerceIn(1f, 1.6f)).dp
    LaunchedEffect(query, category, classics) { grid.scrollToItem(0) }
    var selectedName by rememberSaveable { mutableStateOf<String?>(null) }
    val selected = selectedName?.let { name -> templates.firstOrNull { it.name == name } }
    val featured = if (query.isBlank() && category == PresetCategory.ALL) filtered.firstOrNull() else null

    Dialog(
        onDismissRequest = { if (selected != null) selectedName = null else onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        AuralisClearDialogDim()
        Column(
            Modifier.testTag("default_presets_picker").padding(horizontal = 10.dp, vertical = 8.dp).widthIn(max = 550.dp)
                .fillMaxWidth().fillMaxHeight(.83f).clip(palette.shape).background(palette.panel)
                .border(1.dp, palette.border, palette.shape),
        ) {
            Row(
                Modifier.fillMaxWidth().background(palette.panelElevated).padding(start = 12.dp, end = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(28.dp).clip(palette.buttonShape).background(palette.accent.copy(alpha = .14f)),
                    contentAlignment = Alignment.Center) {
                    Icon(StudioIcons.Grid, null, tint = palette.accent, modifier = Modifier.size(16.dp))
                }
                Column(Modifier.weight(1f).padding(vertical = 5.dp)) {
                    Text(selected?.name ?: if (classics) "LEGACY PRESETS" else "DEFAULT PRESETS",
                        style = MaterialTheme.typography.titleSmall, color = palette.textPrimary,
                        maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(if (selected == null) "${filtered.size} of ${templates.size} designs" else "PREVIEW",
                        style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                }
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("dismiss_default_presets")) {
                    Icon(StudioIcons.Close, "Close default presets", tint = palette.textPrimary)
                }
            }
            if (selected != null) {
                PresetPickerDetail(
                    project = selected,
                    onBack = { selectedName = null },
                    onApply = { onDismiss(); vm.applyPreset(selected) }
                )
            } else {
                Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    CompactStudioSearch(query, { query = it.take(80) }, "Search presets",
                        Modifier.weight(1f))
                    TextButton(
                        onClick = { classics = !classics; categoryName = PresetCategory.ALL.name; query = "" },
                        modifier = Modifier.testTag("toggle_preset_collection"),
                        contentPadding = PaddingValues(horizontal = 6.dp)
                    ) { Text(if (classics) "MODERN" else "LEGACY", style = MaterialTheme.typography.labelSmall) }
                }
                Column(Modifier.padding(horizontal = 8.dp)) {
                    Row(Modifier.fillMaxWidth().horizontalScroll(categoryScroll),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        categories.forEach { cat ->
                            FilterChip(selected = category == cat, onClick = { categoryName = cat.name },
                                label = { Text(cat.name.lowercase().replaceFirstChar { it.uppercaseChar() },
                                    style = MaterialTheme.typography.labelSmall) })
                        }
                    }
                }
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(tileWidth),
                    state = grid,
                    modifier = Modifier.weight(1f).fillMaxWidth().testTag("default_preset_grid"),
                    contentPadding = PaddingValues(start = 8.dp, end = 8.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (filtered.isEmpty()) item(span = { GridItemSpan(maxLineSpan) }) {
                        Column(Modifier.fillMaxWidth().padding(12.dp)) {
                            Text("No matching presets", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                            Text("Try another category or search term.",
                                style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                            TextButton(onClick = { query = ""; categoryName = PresetCategory.ALL.name }) { Text("RESET FILTERS") }
                        }
                    }
                    items(filtered, key = { it.id }) { project ->
                        PresetGalleryTile(project, featured = project.id == featured?.id) { selectedName = project.name }
                    }
                }
            }
        }
    }
}

@Composable
internal fun PresetWorkspaceAction(
    label: String, icon: ImageVector, modifier: Modifier = Modifier, featured: Boolean = false, onClick: () -> Unit,
) {
    val palette = LocalVexoPalette.current
    Row(
        modifier.heightIn(min = 48.dp).clip(palette.shape)
            .background(gridTileBrush(palette, featured))
            .border(1.dp, gridTileBorder(palette, featured), palette.shape)
            .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = palette.accent, modifier = Modifier.size(16.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = palette.textPrimary, maxLines = 2,
            overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun PresetGalleryTile(project: VexoProject, featured: Boolean, onPreview: () -> Unit) {
    val palette = LocalVexoPalette.current
    Column(
        Modifier.fillMaxWidth().then(if (featured) Modifier.testTag("featured_default_preset") else Modifier)
            .clip(palette.shape).background(gridTileBrush(palette, featured))
            .border(1.dp, gridTileBorder(palette, featured), palette.shape)
            .clickable(role = Role.Button, onClickLabel = "Preview preset", onClick = onPreview)
    ) {
        Box(Modifier.fillMaxWidth()) {
            ProjectPresetThumbnail(project, Modifier.fillMaxWidth().height(58.dp), description = null)
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(project.name, modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelMedium,
                color = palette.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (featured) Icon(StudioIcons.Play, null, tint = palette.accent, modifier = Modifier.size(13.dp))
        }
    }
}

@Composable
private fun ColumnScope.PresetPickerDetail(project: VexoProject, onBack: () -> Unit, onApply: () -> Unit) {
    val palette = LocalVexoPalette.current
    var animated by remember(project.id) { mutableStateOf(false) }
    Column(Modifier.weight(1f).fillMaxWidth().testTag("default_preset_preview")
        .verticalScroll(rememberScrollState()).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)) {
        val preview = Modifier.fillMaxWidth().heightIn(max = 184.dp)
            .aspectRatio(16f / 9f).clip(palette.shape).background(palette.panelElevated)
        if (animated) key(project.id) { AnimatedPresetPreview(project, preview) }
        else ProjectPresetThumbnail(project, preview)
        TextButton(onClick = { animated = !animated }) { Text(if (animated) "STOP DEMO" else "ANIMATE DEMO") }
        Text("Applying changes the design, not your music or canvas ratio.",
            style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
    }
    Row(Modifier.fillMaxWidth().background(palette.panelElevated).padding(horizontal = 8.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        TextButton(onClick = onBack, modifier = Modifier.testTag("back_to_default_preset_grid")) { Text("BACK TO GRID") }
        Button(onClick = onApply) { Text("APPLY PRESET") }
    }
}

@Composable
private fun AnimatedPresetPreview(project:VexoProject,modifier:Modifier){
    var time by remember(project.id){mutableStateOf(0f)}
    LaunchedEffect(project.id){while(true){delay(50);time+=.05f}}
    val snapshot=remember(project,time){
        RenderSceneSnapshot(project,project.audioProviders.associate{it.index to PresetPreviewData.sample(it,time)},TrackMetadataSnapshot(title="DEMO TRACK",artist="AURALIS STUDIO",positionMs=(time*1000).toLong(),durationMs=3600000),true,time,time)
    }
    VexoPreviewSurface(project.canvas.aspectRatio,snapshot,{_,_,_->},modifier,targetFps=20,renderScale=.75f)
}

private val presetThumbnails = object : LruCache<String, Bitmap>(6 * 1024 * 1024) {
    override fun sizeOf(key: String, value: Bitmap): Int = value.allocationByteCount
}

@Composable
private fun ProjectPresetThumbnail(
    project: VexoProject,
    modifier: Modifier,
    description: String? = "Spectrum geometry preview for " + project.name
) {
    // This cache is used only for shipped, read-only templates. Names are unique
    // in the app catalog and stable when its projects are recreated on rotation.
    val thumbnailKey = project.name
    val bitmap by produceState<Bitmap?>(presetThumbnails.get(thumbnailKey), thumbnailKey) {
        if (value == null) {
            value = withContext(Dispatchers.Default) {
                runCatching {
                    presetThumbnails.get(thumbnailKey) ?: renderThumbnail(project).also {
                        presetThumbnails.put(thumbnailKey, it)
                    }
                }.getOrNull()
            }
        }
    }
    val b=bitmap
    if(b!=null)Image(b.asImageBitmap(),contentDescription=description,modifier=modifier,contentScale=ContentScale.Fit)
    else Box(modifier.background(Color(project.canvas.backgroundColorArgb)))
}

/** Software-rasterized real spectrum triangles with per-vertex color and layer transforms.
 * Lightweight thumbnail intentionally excludes blur, particles and external artwork.
 */
private fun renderThumbnail(project:VexoProject):Bitmap{
    val ratio = project.canvas.aspectRatio
    val largest = maxOf(ratio.widthRatio, ratio.heightRatio)
    val w = (256 * ratio.widthRatio / largest).coerceAtLeast(1)
    val h = (256 * ratio.heightRatio / largest).coerceAtLeast(1)
    val bmp=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888)
    val canvas=android.graphics.Canvas(bmp)
    val background = project.canvas
    val start = CanvasBackground.withOpacity(background.backgroundColorArgb, background.backgroundOpacity)
    if (background.backgroundGradientEnabled) {
        val end = CanvasBackground.withOpacity(background.backgroundEndColorArgb, background.backgroundOpacity)
        val axis = CanvasBackground.axis(background.backgroundAngleDeg, w, h)
        val x = axis.dx * axis.halfLength
        val y = axis.dy * axis.halfLength
        val fill = Paint().apply {
            shader = android.graphics.LinearGradient(
                w * .5f - x, h * .5f - y, w * .5f + x, h * .5f + y,
                start, end, android.graphics.Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), fill)
    } else canvas.drawColor(start)
    val paint=Paint(Paint.ANTI_ALIAS_FLAG).apply{color=android.graphics.Color.WHITE}
    for(comp in SceneGraph.resolveOutput(project,0).order){
        for(layer in comp.layers){
            val cfg=layer.config as? LayerConfig.Bars?:continue
            if(!layer.common.visible)continue
            val common=layer.common
            val provider=project.audioProviders.firstOrNull{it.index==cfg.audioProviderIndex}?:continue
            val sample=PresetPreviewData.sample(provider,.12f)
            val coords=ArrayList<Float>();val colors=ArrayList<Int>()
            fun draw(b:LayerConfig.Bars){
                coords.clear();colors.clear()
                val evaluated=DynamicSpectrum.evaluate(b,sample,120L)
                val values=SpectrumCreativeControls.resample(evaluated,if(b.signedWaveform)sample.waveform else sample.bars)
                val peaks=if(!b.signedWaveform&&b.showPeaks)SpectrumCreativeControls.resampleSpectrum(sample.peakBars,values.size,b.spectrumSampling)else null
                SpectrumStudioMesh.emit(evaluated,values,peaks,w,h){x,y,col->
                    coords.add(x);coords.add(y)
                    colors.add((col and 0xFFFFFF) or (((col ushr 24)*common.opacity.coerceIn(0f,1f)).toInt() shl 24))
                }
                if(coords.isNotEmpty())canvas.drawVertices(android.graphics.Canvas.VertexMode.TRIANGLES,coords.size,coords.toFloatArray(),0,null,0,colors.toIntArray(),0,null,0,0,paint)
            }
            canvas.save()
            canvas.translate(common.posX*w,common.posY*h)
            canvas.rotate(common.rotationDeg)
            canvas.scale(common.scaleX,if(common.scaleIsUniform)common.scaleX else common.scaleY)
            canvas.translate(-common.alignmentX*w,-common.alignmentY*h)
            if(cfg.segment1!=BarsSegmentType.NONE)draw(cfg)
            if(cfg.segment2!=BarsSegmentType.NONE)draw(cfg.copy(segment1=cfg.segment2,segment2=BarsSegmentType.NONE,creativeStyle=cfg.secondaryCreativeStyle,barWidth=cfg.segment2Width,barHeightMultiplier=cfg.segment2HeightMultiplier,fixedHeight=cfg.segment2FixedHeight,mirror=cfg.segment2Mirror,alternatingDirection=cfg.segment2AlternatingDirection?:cfg.alternatingDirection,barWidthAffectedByShape=cfg.segment2WidthAffectedByShape,colorFromArgb=cfg.segment2ColorFrom,colorToArgb=cfg.segment2ColorTo,barStrokeWidth=cfg.segment2StrokeWidth,barStrokeColorArgb=cfg.segment2StrokeColorArgb,barFillOpacity=cfg.segment2FillOpacity))
            canvas.restore()
        }
    }
    return bmp
}
