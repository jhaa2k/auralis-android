package com.vexo.studio.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.util.UnstableApi
import com.vexo.studio.engine.audio.AudioResponseStyle
import com.vexo.studio.engine.scene.ProviderResponseProfile
import com.vexo.studio.model.AudioProviderConfig
import com.vexo.studio.ui.StudioViewModel
import com.vexo.studio.ui.theme.LocalVexoPalette

@Composable
internal fun <T> AuralisInspectorRail(
    choices: List<Pair<T, String>>,
    selected: T,
    select: (T) -> Unit,
    trailing: @Composable () -> Unit = {},
) {
    val p = LocalVexoPalette.current
    Column {
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).selectableGroup(),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            choices.forEach { (item, label) ->
                key(item) {
                    val active = item == selected
                    Column(Modifier.width(IntrinsicSize.Max).selectable(active, role = Role.Tab) { select(item) },
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.heightIn(min = 42.dp).padding(horizontal = 2.dp), contentAlignment = Alignment.Center) {
                            Text(label, style = MaterialTheme.typography.titleSmall, maxLines = 1,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (active) p.accent else p.textSecondary)
                        }
                        Box(Modifier.height(2.dp).fillMaxWidth().background(if (active) p.accent else p.border.copy(alpha = .18f)))
                    }
                }
            }
            trailing()
        }
        HorizontalDivider(color = p.border.copy(alpha = .65f))
    }
}

@Composable
internal fun AuralisInspectorToolbar(mode: String, select: (String) -> Unit, query: String, setQuery: (String) -> Unit) {
    val p = LocalVexoPalette.current
    var findOpen by rememberSaveable(mode) { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f)) {
            AuralisInspectorRail(listOf("LAYER" to "Layer controls", "PROVIDER" to "Audio sources"), mode, select)
        }
        TextButton(onClick = { findOpen = !findOpen; if (!findOpen) setQuery("") }) {
            Icon(Icons.Default.Search, null, Modifier.size(16.dp), tint = p.accent)
            Text(if (findOpen) "Hide find" else "Find", modifier = Modifier.padding(start = 5.dp), color = p.accent)
        }
    }
    if (findOpen) OutlinedTextField(
        query, setQuery, modifier = Modifier.fillMaxWidth().testTag("auralis_inspector_search"),
        textStyle = MaterialTheme.typography.bodyMedium, label = { Text("Find a control") }, singleLine = true,
    )
}

@Composable
internal fun AuralisInspectorContext(kind: String, title: String) {
    val p = LocalVexoPalette.current
    Column(Modifier.fillMaxWidth().padding(top = 3.dp, bottom = 2.dp)) {
        Text(kind, style = MaterialTheme.typography.labelMedium, fontFamily = FontFamily.Monospace, color = p.accent)
        Text(title, style = MaterialTheme.typography.titleLarge, color = p.textPrimary,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
internal fun AuralisInspectorChapters(sections: List<InspectorSection>, query: String, scroll: ScrollState, target: Any?) {
    val p = LocalVexoPalette.current
    val routes = sections.sortedWith(compareBy { when (it.title.lowercase()) {
        "general & transform", "general & spectrum" -> 0
        "surface projection / 3d perspective" -> 1
        "keyframe animation" -> 2
        else -> 3
    } })
    var detail by rememberSaveable(target, query) { mutableStateOf<String?>(null) }
    var indexPosition by rememberSaveable(target, query) { mutableStateOf(0) }
    val opened = routes.firstOrNull { it.title == detail }
    LaunchedEffect(target, query, detail) { scroll.scrollTo(if (opened == null) indexPosition else 0) }
    BackHandler(enabled = opened != null) { detail = null }

    if (opened != null) {
        Row(Modifier.fillMaxWidth().heightIn(min = 44.dp).clickable(role = Role.Button) { detail = null }
            .testTag("auralis_inspector_back"), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, null, Modifier.size(18.dp), tint = p.accent)
            Text("All chapters", style = MaterialTheme.typography.labelMedium, color = p.accent, modifier = Modifier.padding(start = 8.dp))
        }
        Text(auralisChapterTitle(opened.title), style = MaterialTheme.typography.titleLarge, color = p.textPrimary)
        HorizontalDivider(color = p.border)
        key(target, opened.title) { Column(Modifier.fillMaxWidth().testTag("auralis_inspector_detail"), verticalArrangement = Arrangement.spacedBy(5.dp)) { opened.content() } }
        return
    }

    Text(if (query.isBlank()) "Chapters" else "Matching chapters", color = p.textSecondary,
        style = MaterialTheme.typography.labelMedium, fontFamily = FontFamily.Monospace)
    Column(Modifier.fillMaxWidth().testTag("auralis_inspector_chapters")) {
        val results = routes.withIndex().filter { query.isBlank() || InspectorSearch.matches(it.value.title, query) ||
            InspectorSearch.matches(auralisChapterTitle(it.value.title), query) }
        if (results.isEmpty()) Text("No chapter matches. Try a different control name.", color = p.textSecondary,
            style = MaterialTheme.typography.bodySmall)
        results.forEach { (index, chapter) ->
            key(chapter.title) {
                HorizontalDivider(color = p.border.copy(alpha = .63f))
                Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(role = Role.Button) {
                    indexPosition = scroll.value
                    detail = chapter.title
                }.padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Text((index + 1).toString().padStart(2, '0'), modifier = Modifier.width(37.dp),
                        style = MaterialTheme.typography.labelMedium, fontFamily = FontFamily.Monospace, color = p.accent)
                    Text(auralisChapterTitle(chapter.title), modifier = Modifier.weight(1f).padding(end = 10.dp),
                        style = MaterialTheme.typography.titleSmall, color = p.textPrimary)
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.size(15.dp), tint = p.textSecondary)
                }
            }
        }
    }
}

private fun auralisChapterTitle(name: String): String = when (name.lowercase()) {
    "general & transform" -> "Placement and blend"
    "surface projection / 3d perspective" -> "Surface and perspective"
    "keyframe animation" -> "Keyframes"
    "general & spectrum" -> "Sampling and spectrum"
    "hz range & filtering" -> "Frequency and filters"
    "response & beat envelope" -> "Response and beat"
    else -> if (name.any(Char::isLowerCase)) name else name.lowercase().replaceFirstChar(Char::titlecase)
}

@UnstableApi
@Composable
internal fun AuralisSignalReadout(vm: StudioViewModel, provider: AudioProviderConfig) {
    val palette = LocalVexoPalette.current
    val frames by vm.audioSnapshots.collectAsState()
    val frame = if (provider.enabled) frames[provider.index] else null
    var profiles by rememberSaveable(provider.id) { mutableStateOf(false) }
    fun level(value: Float): Float = value.takeIf(Float::isFinite)?.coerceAtLeast(0f)?.let { it / (1f + it) } ?: 0f
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Signal", style = MaterialTheme.typography.labelMedium, color = palette.textPrimary)
            Text(when {
                !provider.enabled -> "Analysis off"
                frame == null -> "Waiting for audio"
                else -> "FFT ${provider.fftSize}"
            }, style = MaterialTheme.typography.labelSmall, fontFamily = FontFamily.Monospace, color = palette.textSecondary)
        }
        Canvas(Modifier.fillMaxWidth().height(40.dp).background(palette.panelElevated)) {
            val bottom = (size.height - 3.dp.toPx()).coerceAtLeast(0f)
            val top = 3.dp.toPx()
            drawLine(palette.border.copy(alpha = .5f), Offset(0f, bottom), Offset(size.width, bottom), 1.dp.toPx())
            drawLine(palette.border.copy(alpha = .35f), Offset(0f, bottom / 2), Offset(size.width, bottom / 2), 1.dp.toPx())
            val values = frame?.bars
            if (values != null && values.size > 1) {
                val segments = minOf(values.size, 72)
                val curve = Path()
                for (i in 0 until segments) {
                    val from = i * values.size / segments
                    val to = ((i + 1) * values.size / segments).coerceAtLeast(from + 1).coerceAtMost(values.size)
                    var peak = 0f
                    for (k in from until to) peak = maxOf(peak, level(values[k]))
                    val x = size.width * i / (segments - 1)
                    val y = bottom - peak * (bottom - top)
                    if (i == 0) curve.moveTo(x, y) else curve.lineTo(x, y)
                }
                drawPath(curve, palette.accent, style = Stroke(1.5.dp.toPx()))
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Bass" to (frame?.bass ?: 0f), "Mid" to (frame?.mid ?: 0f),
                "High" to (frame?.treble ?: 0f), "Beat" to (frame?.beatPulse ?: 0f)).forEach { (label, value) ->
                Column(Modifier.weight(1f)) {
                    Text(label, color = palette.textSecondary, style = MaterialTheme.typography.labelSmall,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Box(Modifier.fillMaxWidth().height(2.dp).background(palette.border)) {
                        Box(Modifier.fillMaxWidth(level(value)).height(2.dp).background(palette.accent))
                    }
                }
            }
        }
        Text("${provider.lowerHz.toInt()}–${provider.higherHz.toInt()} Hz · ${provider.sampleOutCount} samples",
            color = palette.textSecondary, style = MaterialTheme.typography.labelSmall, fontFamily = FontFamily.Monospace)
        TextButton(onClick = { profiles = !profiles }) { Text(if (profiles) "Hide response profiles" else "Response profiles") }
        if (profiles) {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                TextButton(onClick = { vm.updateAudioProvider(provider.index) { AudioResponseStyle.LIVE.apply(it) } }) { Text("Studio Live") }
                TextButton(onClick = vm::applyStudioLiveResponse) { Text("Apply Live to all") }
            }
            ProviderResponseProfile.entries.forEach { profile ->
                Row(Modifier.fillMaxWidth().heightIn(min = 44.dp).clickable(role = Role.Button) {
                    vm.updateAudioProvider(provider.index) { profile.applyTo(it) }
                }, verticalAlignment = Alignment.CenterVertically) {
                    Text(profile.label, style = MaterialTheme.typography.bodySmall, color = palette.textPrimary, modifier = Modifier.weight(1f))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.size(14.dp), tint = palette.accent)
                }
            }
            Text("Profiles shape analysis, not playback. Undo restores previous values.",
                style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
        }
    }
}
