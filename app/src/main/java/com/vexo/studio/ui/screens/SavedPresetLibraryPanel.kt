package com.vexo.studio.ui.screens

import com.vexo.studio.ui.components.AuralisAlertDialog as AlertDialog
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.saveable.rememberSaveable
import com.vexo.studio.ui.components.StudioIcons
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.documentfile.provider.DocumentFile
import com.vexo.studio.data.SavedPresetEntry
import com.vexo.studio.ui.StudioViewModel
import com.vexo.studio.ui.theme.LocalVexoPalette
import com.vexo.studio.ui.theme.gridTileBorder
import com.vexo.studio.ui.theme.gridTileBrush
import com.vexo.studio.ui.theme.StudioText as Text

@androidx.media3.common.util.UnstableApi
@Composable
internal fun SavedPresetLibraryPanel(vm:StudioViewModel,allowSave:Boolean=true){
    val palette=LocalVexoPalette.current
    val entries by vm.savedPresets.collectAsState()
    val context=LocalContext.current
    val picker=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()){uri->
        if(uri!=null){
            val name=runCatching{DocumentFile.fromSingleUri(context,uri)?.name}.getOrNull()?:"Imported preset"
            vm.addPresetFileToLibrary(uri,name)
        }
    }
    var query by rememberSaveable{mutableStateOf("")}
    val filtered=entries.filter{it.name.contains(query.trim(),ignoreCase=true)}
    var deleteTarget by remember{mutableStateOf<SavedPresetEntry?>(null)}
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Column(
            Modifier.fillMaxWidth().clip(palette.shape)
                .background(gridTileBrush(palette, featured = true))
                .border(1.dp, gridTileBorder(palette, featured = true), palette.shape).padding(7.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PresetLibraryIcon(StudioIcons.Folder)
                Column(Modifier.weight(1f)) {
                    Text("MY PRESETS", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                    Text(if (entries.isEmpty()) "No saved designs" else "${entries.size} saved",
                        style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                }
            }
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val sideBySide = allowSave && LibraryWorkspaceGrid.savedPresetColumns(
                    maxWidth.value / LocalDensity.current.fontScale.coerceAtLeast(1f)
                ) > 1
                if (sideBySide) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PresetLibraryAction("SAVE PRESET", StudioIcons.Save, Modifier.weight(1f), vm::savePresetToLibrary)
                        PresetLibraryAction("ADD FILE", StudioIcons.Import, Modifier.weight(1f)) { picker.launch(arrayOf("*/*")) }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        if (allowSave) PresetLibraryAction("SAVE PRESET", StudioIcons.Save, Modifier.fillMaxWidth(), vm::savePresetToLibrary)
                        PresetLibraryAction("ADD FILE", StudioIcons.Import, Modifier.fillMaxWidth()) { picker.launch(arrayOf("*/*")) }
                    }
                }
            }
        }
        if (entries.size >= 3 || query.isNotBlank()) {
            CompactStudioSearch(query, { query = it.take(80) }, "Search my presets", Modifier.fillMaxWidth())
        }
        if (entries.isNotEmpty() && filtered.isEmpty()) Text("No matching presets",
            style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)

        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val columns = LibraryWorkspaceGrid.savedPresetColumns(
                maxWidth.value / LocalDensity.current.fontScale.coerceAtLeast(1f)
            )
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                filtered.chunked(columns).forEach { entriesInRow ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        entriesInRow.forEach { entry ->
                            key(entry.id) {
                                SavedPresetCard(entry, Modifier.weight(1f), { vm.applySavedPreset(entry.id) }, { deleteTarget = entry })
                            }
                        }
                        repeat(columns - entriesInRow.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
    deleteTarget?.let{entry->
        AlertDialog(onDismissRequest={deleteTarget=null},title={Text("REMOVE SAVED PRESET?")},
            text={Text("Remove "+entry.name+" from the app library? Exported files and saved projects remain unchanged.")},
            confirmButton={TextButton(onClick={vm.deleteSavedPreset(entry.id);deleteTarget=null}){Text("REMOVE",color=palette.danger)}},
            dismissButton={TextButton(onClick={deleteTarget=null}){Text("CANCEL")}})
    }
}


@Composable
private fun PresetLibraryIcon(icon: ImageVector) {
    val palette = LocalVexoPalette.current
    Box(Modifier.size(25.dp).clip(palette.buttonShape).background(palette.accent.copy(alpha = .15f)),
        contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = palette.accent, modifier = Modifier.size(14.dp))
    }
}

@Composable
private fun PresetLibraryAction(label: String, icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    PresetWorkspaceAction(label, icon, modifier, onClick = onClick)
}

@Composable
private fun SavedPresetCard(
    entry: SavedPresetEntry,
    modifier: Modifier,
    apply: () -> Unit,
    remove: () -> Unit,
) {
    val palette = LocalVexoPalette.current
    val size = remember(entry.bytes) {
        if (entry.bytes < 1048576L) "${(entry.bytes / 1024L).coerceAtLeast(1)} KB"
        else "${java.text.DecimalFormat("0.##").format(entry.bytes / 1048576.0)} MB"
    }
    Row(
        modifier.heightIn(min = 48.dp).clip(palette.shape).background(gridTileBrush(palette))
            .border(1.dp, gridTileBorder(palette), palette.shape),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            Modifier.weight(1f).heightIn(min = 48.dp)
                .clickable(role = Role.Button, onClickLabel = "Apply ${entry.name}", onClick = apply)
                .padding(start = 8.dp, end = 2.dp, top = 6.dp, bottom = 5.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(entry.name, style = MaterialTheme.typography.labelMedium, color = palette.textPrimary,
                maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(size, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
        }
        IconButton(onClick = remove, modifier = Modifier.size(48.dp)) {
            Icon(Icons.Outlined.Delete, "Remove ${entry.name}", tint = palette.danger, modifier = Modifier.size(15.dp))
        }
    }
}
