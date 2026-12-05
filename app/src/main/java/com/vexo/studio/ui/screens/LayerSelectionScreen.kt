package com.vexo.studio.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.vexo.studio.ui.theme.StudioText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.activity.compose.BackHandler
import com.vexo.studio.engine.scene.BatchLayerAction
import com.vexo.studio.model.LayerNode
import com.vexo.studio.ui.components.StudioIconButton
import com.vexo.studio.ui.components.StudioIcons
import com.vexo.studio.ui.theme.LocalVexoPalette
import java.util.Locale

@Composable
internal fun LayerSelectionScreen(
    layers: List<LayerNode>,
    initialQuery: String,
    selectedIds: Set<String>,
    onSelectionChange: (Set<String>) -> Unit,
    canMove: Boolean,
    onGroup: () -> Unit,
    onMove: () -> Unit,
    onPrecompose: () -> Unit,
    onProjectSurface: () -> Unit,
    onApplySurface: () -> Unit,
    onAction: (BatchLayerAction) -> Unit,
    onClose: () -> Unit
) {
    val palette = LocalVexoPalette.current
    var query by rememberSaveable { mutableStateOf(initialQuery) }
    var searchOpen by rememberSaveable { mutableStateOf(initialQuery.isNotBlank()) }
    var actionsOpen by rememberSaveable { mutableStateOf(false) }
    val shown = remember(layers, query) {
        layers.filter { layer ->
            query.isBlank() || layer.common.name.contains(query, ignoreCase = true) ||
                layer.common.groupName.contains(query, ignoreCase = true) ||
                layer.type.label.contains(query, ignoreCase = true)
        }
    }

    BackHandler(onBack = onClose)
    Surface(modifier = Modifier.fillMaxSize(), color = palette.glassPanel, contentColor = palette.textPrimary) {
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier.fillMaxWidth().background(palette.panel).padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StudioIconButton(StudioIcons.Close, "Exit multi-select", onClose)
                Text(
                    if (selectedIds.isEmpty()) "Select layers" else "${selectedIds.size} selected",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                StudioIconButton(
                    if (searchOpen) StudioIcons.Close else StudioIcons.Search,
                    if (searchOpen) "Close layer search" else "Search layers",
                    { searchOpen = !searchOpen; if (!searchOpen) query = "" }
                )
                Box {
                    StudioIconButton(StudioIcons.More, "More selection actions", { actionsOpen = true })
                    DropdownMenu(
                        expanded = actionsOpen,
                        onDismissRequest = { actionsOpen = false },
                        modifier = Modifier.heightIn(max = 420.dp)
                    ) {
                        DropdownMenuItem(
                            text = { Text("Select all shown") },
                            enabled = shown.any { it.common.id !in selectedIds },
                            onClick = {
                                actionsOpen = false
                                onSelectionChange(selectedIds + shown.map { it.common.id })
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Clear selection") },
                            enabled = selectedIds.isNotEmpty(),
                            onClick = { actionsOpen = false; onSelectionChange(emptySet()) }
                        )
                        if (selectedIds.isNotEmpty()) {
                            HorizontalDivider()
                            DropdownMenuItem(text = { Text("Group layers") }, onClick = { actionsOpen = false; onGroup() })
                            DropdownMenuItem(text = { Text("Move to composition") }, enabled = canMove,
                                onClick = { actionsOpen = false; onMove() })
                            DropdownMenuItem(text = { Text("Precompose") }, onClick = { actionsOpen = false; onPrecompose() })
                            DropdownMenuItem(text = { Text("Create Surface Projection") }, onClick = { actionsOpen = false; onProjectSurface() })
                            DropdownMenuItem(text = { Text("Apply Perspective to Layers") }, onClick = { actionsOpen = false; onApplySurface() })
                            BatchLayerAction.entries.forEach { action ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            action.label.lowercase(Locale.ROOT).replaceFirstChar { it.titlecase(Locale.ROOT) },
                                            color = if (action == BatchLayerAction.DELETE) palette.danger else palette.textPrimary
                                        )
                                    },
                                    onClick = { actionsOpen = false; onAction(action) }
                                )
                            }
                        }
                    }
                }
            }
            HorizontalDivider(color = palette.border)
            val listState = rememberLazyListState()
            LaunchedEffect(searchOpen) {
                if (searchOpen) listState.scrollToItem(0)
            }
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (searchOpen) item(key = "search") {
                    CompactStudioSearch(query, { query = it.take(80) }, "Search layers", Modifier.fillMaxWidth())
                }
                if (shown.isEmpty()) item(key = "empty") {
                    Text(
                        if (layers.isEmpty()) "This composition has no layers." else "No layers match your search.",
                        color = palette.textSecondary,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                items(shown, key = { "layer ${it.common.id}" }) { layer ->
                    val id = layer.common.id
                    val checked = id in selectedIds
                    Surface(
                        shape = palette.shape,
                        color = if (checked) palette.accent.copy(alpha = .12f) else palette.panel,
                        contentColor = palette.textPrimary
                    ) {
                        Row(
                            Modifier.fillMaxWidth().heightIn(min = 52.dp)
                                .toggleable(value = checked, role = Role.Checkbox, onValueChange = {
                                    onSelectionChange(if (it) selectedIds + id else selectedIds - id)
                                })
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Checkbox(checked = checked, onCheckedChange = null)
                            Column(Modifier.weight(1f)) {
                                Text(layer.common.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                val details = listOf(layer.type.label, layer.common.groupName)
                                    .filter { it.isNotBlank() }.joinToString(" · ")
                                Text(details, style = MaterialTheme.typography.labelSmall,
                                    color = palette.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            if (layer.common.locked) Icon(Icons.Outlined.Lock, "Locked", Modifier.size(16.dp),
                                tint = palette.textSecondary)
                        }
                    }
                }
            }
        }
    }
}
