package com.vexo.studio.ui.screens

import com.vexo.studio.ui.components.AuralisAlertDialog as AlertDialog
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import com.vexo.studio.ui.components.StudioIconButton
import com.vexo.studio.ui.components.StudioIcons
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.vexo.studio.data.ProjectAssets
import com.vexo.studio.model.StudioTab
import com.vexo.studio.ui.StudioUiState
import com.vexo.studio.ui.StudioViewModel
import com.vexo.studio.ui.theme.LocalVexoPalette
import com.vexo.studio.ui.theme.StudioText as Text
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.ensureActive

private data class AssetStatus(val name:String,val readable:Boolean,val size:Long?)
@androidx.media3.common.util.UnstableApi
@Composable
internal fun ProjectAssetInventory(vm:StudioViewModel,uiState:StudioUiState){
    val palette=LocalVexoPalette.current
    val context=LocalContext.current
    val assets=remember(uiState.project){ProjectAssets.collect(uiState.project)}
    data class Target(val project:String,val layer:String,val role:String,val uri:String)
    var pending by remember{mutableStateOf<Target?>(null)}
    var remove by remember{mutableStateOf<Target?>(null)}
    var shared by remember{mutableStateOf<Pair<String,String>?>(null)}
    val picker=androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.OpenDocument()){uri->
        val target=pending;pending=null
        val bulk=shared;shared=null
        if(uri!=null&&bulk!=null)vm.replaceSharedAsset(bulk.first,bulk.second,uri)
        else if(uri!=null&&target!=null)vm.editLinkedAsset(target.project,target.layer,target.role,target.uri,uri)
    }
    remove?.let{target->AlertDialog(onDismissRequest={remove=null},title={Text("REMOVE ASSET LINK?")},text={Text("Detaches this layer reference only. Your original file is not deleted.")},confirmButton={TextButton(onClick={vm.editLinkedAsset(target.project,target.layer,target.role,target.uri,null);remove=null}){Text("REMOVE")}},dismissButton={TextButton(onClick={remove=null}){Text("CANCEL")}})}
    var query by remember(uiState.project.id){mutableStateOf("")}
    var refresh by remember{mutableIntStateOf(0)}
    var statuses by remember(uiState.project.id){mutableStateOf<Map<String,AssetStatus>>(emptyMap())}
    LaunchedEffect(assets,refresh){
        statuses=emptyMap()
        withContext(Dispatchers.IO){
            val resolver=context.contentResolver
            val result=linkedMapOf<String,AssetStatus>()
            for(asset in assets){
                ensureActive()
                val uri=Uri.parse(asset.uri)
                var name=uri.lastPathSegment?.substringAfterLast('/') ?: "Linked media"
                var size:Long?=null
                if(uri.scheme=="content")runCatching {
                    resolver.query(uri,arrayOf(OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE),null,null,null)?.use{cursor->
                        if(cursor.moveToFirst()){
                            if(!cursor.isNull(0))name=cursor.getString(0)
                            if(!cursor.isNull(1))size=cursor.getLong(1).takeIf{it>=0L}
                        }
                    }
                } else size=uri.path?.let{java.io.File(it)}?.takeIf{it.isFile}?.length()
                val readable=runCatching { resolver.openInputStream(uri)?.use{true}?:false }.getOrDefault(false)
                result[asset.uri]=AssetStatus(name,readable,size)
            }
            result.toMap()
        }.let{statuses=it}
    }
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
        Text("PROJECT MEDIA (${assets.size})",style=MaterialTheme.typography.labelMedium,color=palette.accent,modifier=Modifier.weight(1f))
        TextButton(onClick={refresh++}){Text("CHECK FILES")}
    }
    if(assets.isEmpty()){
        Text("No linked local media. Import an image, video, audio or font.",style=MaterialTheme.typography.bodySmall,color=palette.textSecondary)
        return
    }
    CompactStudioSearch(query,{query=it.take(80)},"Find project media",Modifier.fillMaxWidth())
    val missing=statuses.values.count{!it.readable}
    if(missing>0)Text("$missing unavailable media file(s). Open the affected layer to replace its source.",color=palette.danger,style=MaterialTheme.typography.bodySmall)
    val visible = assets.filter { asset ->
        query.isBlank() || (statuses[asset.uri]?.name ?: asset.uri).contains(query, true) ||
            asset.uses.any { it.label.contains(query, true) || it.role.contains(query, true) }
    }
    if (visible.isEmpty()) {
        Text("No matching media", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
    }
    val editableLayers = remember(uiState.project.compositions) {
        uiState.project.compositions.flatMap { it.layers }.filterNot { it.common.locked }.map { it.common.id }.toSet()
    }
    for (asset in visible) {
        val status = statuses[asset.uri]
        val name = status?.name ?: Uri.parse(asset.uri).lastPathSegment.orEmpty()
        val availability = when (status?.readable) {
            true -> "Available"
            false -> "Unavailable"
            null -> "Checking"
        }
        val usageCount = asset.uses.size
        val metadata = listOfNotNull(
            availability,
            if (usageCount == 1) "1 link" else "$usageCount links",
            status?.size?.let { android.text.format.Formatter.formatShortFileSize(context, it) }
        ).joinToString(" · ")
        Column(
            Modifier.fillMaxWidth().clip(palette.shape).background(palette.panel)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(StudioIcons.Folder, null, tint = palette.textSecondary, modifier = Modifier.size(20.dp))
                Column(Modifier.weight(1f)) {
                    Text(name.ifBlank { "Linked media" }, style = MaterialTheme.typography.titleSmall,
                        color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(metadata, style = MaterialTheme.typography.labelSmall,
                        color = if (status?.readable == false) palette.danger else palette.textSecondary,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (asset.uses.count { it.layerId != null } > 1) {
                    StudioIconButton(StudioIcons.Import, "Replace compatible links", {
                        shared = uiState.project.id to asset.uri
                        pending = null
                        picker.launch(arrayOf("image/*", "video/*", "font/*", "application/octet-stream"))
                    })
                }
            }
            HorizontalDivider(color = palette.border)
            for (use in asset.uses) {
                val layer = use.layerId
                val composition = use.compositionIndex
                if (layer != null && composition != null) {
                    val target = Target(uiState.project.id, layer, use.role, asset.uri)
                    val unlocked = layer in editableLayers
                    var actionsOpen by remember(asset.uri, layer, use.role) { mutableStateOf(false) }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(
                            Modifier.weight(1f).heightIn(min = 48.dp).clip(palette.buttonShape)
                                .clickable(role = Role.Button, onClickLabel = "Open layer") {
                                    vm.selectComposition(composition)
                                    vm.selectLayer(layer)
                                    vm.selectStudioTab(StudioTab.PROPERTIES)
                                }.padding(horizontal = 6.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(use.label, style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(use.role, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                        }
                        Box {
                            StudioIconButton(StudioIcons.More, "Actions for ${use.label}", { actionsOpen = true })
                            DropdownMenu(expanded = actionsOpen, onDismissRequest = { actionsOpen = false }) {
                                DropdownMenuItem(
                                    text = { Text("Replace link") }, enabled = unlocked,
                                    onClick = {
                                        actionsOpen = false
                                        pending = target
                                        picker.launch(when (use.role) {
                                            "Font" -> arrayOf("*/*")
                                            "Image", "Video" -> arrayOf("image/*", "video/*")
                                            else -> arrayOf("image/*")
                                        })
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Remove link", color = if (unlocked) palette.danger else palette.textSecondary) },
                                    enabled = unlocked, onClick = { actionsOpen = false; remove = target }
                                )
                            }
                        }
                    }
                } else {
                    TextButton(onClick = { vm.navigateTo(com.vexo.studio.model.NavDestination.AUDIO) }) {
                        Text("Manage audio queue")
                    }
                }
            }
        }
    }
}
