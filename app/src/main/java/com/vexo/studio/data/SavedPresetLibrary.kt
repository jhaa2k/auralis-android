package com.vexo.studio.data

import android.content.Context
import android.net.Uri
import com.vexo.studio.model.VexoProject
import java.io.File
import java.io.InputStream
import java.util.UUID

data class SavedPresetEntry(val id:String,val name:String,val savedAtMs:Long,val bytes:Long)

/** Independent of the project library. Keep portable archives rather than transient URI grants. */
internal class SavedPresetLibrary(private val context:Context){
    private val root=File(context.filesDir,"vixo_presets")
    private val maxBytes=257L*1024*1024
    private fun entry(file:File):SavedPresetEntry?{
        val suffix=file.extension.lowercase(java.util.Locale.ROOT)
        if(!file.isFile||suffix !in setOf("vex","vixo")||file.length()<=0L)return null
        val id=file.name.substringBefore("--")
        if(runCatching{UUID.fromString(id).toString()==id}.getOrDefault(false).not())return null
        val name=file.name.substringAfter("--","").dropLast(suffix.length+1)
        if(name.isBlank())return null
        return SavedPresetEntry(id,name,file.lastModified(),file.length())
    }
    @Synchronized fun list():List<SavedPresetEntry> =
        root.listFiles().orEmpty().mapNotNull(::entry).sortedByDescending{it.savedAtMs}
    private fun find(id:String):File?=root.listFiles().orEmpty().firstOrNull{entry(it)?.id==id}
    @Synchronized fun uri(id:String):Uri?=find(id)?.let(Uri::fromFile)
    @Synchronized fun delete(id:String):Boolean=find(id)?.delete()==true

    private fun commit(name:String,write:(File)->Unit):SavedPresetEntry{
        check(root.isDirectory||root.mkdirs()){"Cannot create preset library"}
        val staging = TransientStudioFiles.create(root, TransientStudioFiles.Kind.PRESET)
        val temp = staging.primary
        try{
            write(temp)
            require(temp.length() in 1L..maxBytes){"Invalid preset archive size"}
            val safeName=VixoFileName.create(name.removeSuffix(".viz"))
            val target=File(root,UUID.randomUUID().toString()+"--"+safeName)
            check(temp.renameTo(target)){"Cannot save preset to library"}
            return checkNotNull(entry(target))
        }finally{staging.close()}
    }
    @Synchronized fun save(project:VexoProject):SavedPresetEntry =
        commit(project.name){temp->temp.outputStream().use{VexArchive.write(context,project,it)}}
    @Synchronized fun saveArchive(name:String,archive:File):SavedPresetEntry =
        commit(name){temp->archive.inputStream().use{copyBounded(it,temp)}}
    @Synchronized fun add(uri:Uri,name:String):SavedPresetEntry =
        commit(name){temp->
            checkNotNull(context.contentResolver.openInputStream(uri)){"Cannot read preset"}.use{copyBounded(it,temp)}
            // Validate the archive before publishing the library entry. Extracted validation media
            // are not retained; opening a saved preset will extract its own owned copy.
            val owned=temp.inputStream().use{VexArchive.readOwned(context,it,name)}
            owned.discard()
        }
    private fun copyBounded(input:InputStream,target:File){
        target.outputStream().use{out->
            val buffer=ByteArray(32768)
            var total=0L
            while(true){
                val count=input.read(buffer)
                if(count<0)break
                if(count==0){
                    val byte=input.read()
                    if(byte<0)break
                    require(total<maxBytes){"Preset exceeds archive limit"}
                    out.write(byte);total++
                }else{
                    total+=count
                    require(total<=maxBytes){"Preset exceeds archive limit"}
                    out.write(buffer,0,count)
                }
            }
        }
    }
}
