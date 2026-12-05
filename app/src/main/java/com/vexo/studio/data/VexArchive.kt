package com.vexo.studio.data

import android.content.Context
import android.net.Uri
import com.vexo.studio.model.LayerConfig
import com.vexo.studio.model.VexoProject
import java.io.BufferedInputStream
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.io.ByteArrayOutputStream
import java.util.UUID
import java.security.DigestOutputStream
import java.security.MessageDigest
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/** Self-contained VIXO / legacy VEX archives: project.json plus referenced local media. */
object VexArchive {
    private const val MAX_BYTES = 256L * 1024 * 1024
    private const val MAX_ENTRIES = 256
    private const val PREFIX = "vexasset:"
    private fun isLocal(s: String) = ArchiveIoPolicy.isDeviceLocalReference(s)

    /** Ownership is restricted to a directory created by this particular read. */
    internal class OwnedImport internal constructor(val project: VexoProject, private val mediaDirectory: File?) {
        fun discard() { mediaDirectory?.deleteRecursively() }
    }

    internal fun readOwned(context: Context, input: InputStream, fallbackName: String): OwnedImport {
        var directory: File? = null
        val project = readInternal(context, input, fallbackName) { directory = it }
        return OwnedImport(project, directory)
    }

    private fun remap(project: VexoProject, map: (String) -> String): VexoProject = project.copy(
        audioUri = project.audioUri?.let(map),
        exportSettings = project.exportSettings.copy(customOutputUri = null),
        compositions = project.compositions.map { comp -> comp.copy(layers = comp.layers.map { layer ->
            layer.copy(config = when(val cfg = layer.config) {
                is LayerConfig.Image -> cfg.copy(customUri = cfg.customUri?.let(map), maskImage = map(cfg.maskImage))
                is LayerConfig.Text -> cfg.copy(fontAssetUri = cfg.fontAssetUri?.let(map))
                is LayerConfig.Particles -> cfg.copy(customImage = map(cfg.customImage))
                is LayerConfig.BlurEffect -> cfg.copy(maskImage = map(cfg.maskImage))
                else -> cfg
            })
        }) }
    )

    private fun copyLimited(input: InputStream, output: OutputStream, limit: Long): Long {
        require(limit >= 0L) { "VEX archive exceeds size limit" }
        val buf = ByteArray(32768)
        var total = 0L
        while(true) {
            val n = input.read(buf)
            if(n < 0) break
            if(n == 0) {
                val single = input.read()
                if(single < 0) break
                require(total < limit) { "VEX archive exceeds size limit" }
                output.write(single)
                total++
                continue
            }
            total += n
            require(total <= limit) { "VEX archive exceeds size limit" }
            output.write(buf, 0, n)
        }
        return total
    }

    fun write(context: Context, project: VexoProject, output: OutputStream) {
        val refs = linkedMapOf<String, String>()
        val packed = remap(project) { value ->
            if (!isLocal(value)) value else refs.getOrPut(value) { PREFIX + "assets/media_${refs.size}" }
        }
        require(refs.size <= MAX_ENTRIES-2) { "Too many media assets" }
        TemplateDiagnostics.requireNoUnpackedAssets(project)
        NativeVexCodec.validateStructure(project)
        val payload = NativeVexCodec.encode(packed).toByteArray(Charsets.UTF_8)
        require(payload.size <= NativeVexCodec.MAX_JSON_BYTES) { "Project JSON is too large" }
        val checks=linkedMapOf("project.json" to ArchiveIntegrity.bytes(payload))
        ZipOutputStream(output).use { zip ->
            zip.putNextEntry(ZipEntry("project.json")); zip.write(payload); zip.closeEntry()
            var total = payload.size.toLong()
            refs.forEach { (uri, ref) ->
                val source = context.contentResolver.openInputStream(Uri.parse(uri)) ?: error("Cannot read a linked media file")
                source.use {
                    val name=ref.removePrefix(PREFIX)
                    zip.putNextEntry(ZipEntry(name))
                    val digest=MessageDigest.getInstance("SHA-256")
                    val length=copyLimited(it,DigestOutputStream(zip,digest),MAX_BYTES-total)
                    require(length>0L){"Empty linked media file"}
                    total+=length
                    checks[name]=ArchiveIntegrity.Entry(length,ArchiveIntegrity.hex(digest.digest()))
                    zip.closeEntry()
                }
            }
            val manifest=ArchiveIntegrity.encode(checks).toByteArray(Charsets.UTF_8)
            require(total+manifest.size<=MAX_BYTES){"VEX archive exceeds size limit"}
            zip.putNextEntry(ZipEntry("integrity.json"));zip.write(manifest);zip.closeEntry()
        }
    }

    /** Do not truncate the user's chosen document until all source assets have
     * been successfully packed. A destination I/O failure can still leave a partial file. */
    fun writeStaged(context:Context,project:VexoProject,destination:Uri,onPublished:((File)->Unit)?=null){
        require(ArchiveIoPolicy.validDestinationScheme(destination.scheme)) { "Choose a writable document destination" }
        val staging = TransientStudioFiles.create(context.cacheDir, TransientStudioFiles.Kind.ARCHIVE)
        val temp = staging.primary
        try{
            temp.outputStream().use{write(context,project,it)}
            val stagedSize = temp.length()
            require(ArchiveIoPolicy.validStagedSize(stagedSize, MAX_BYTES)) { "Invalid staged VIXO archive size" }
            context.contentResolver.openOutputStream(destination,"wt")?.use{out->
                val copied = temp.inputStream().use{copyLimited(it,out,stagedSize)}
                check(copied == stagedSize) { "Incomplete staged archive copy" }
                out.flush()
            }?:error("Cannot write VIXO destination")
            onPublished?.invoke(temp)
        }finally{staging.close()}
    }

    fun read(context: Context, input: InputStream, fallbackName: String): VexoProject =
        readInternal(context, input, fallbackName) {}

    private fun readInternal(context: Context, input: InputStream, fallbackName: String, onDirectory: (File) -> Unit): VexoProject {
        val buffered = BufferedInputStream(input)
        buffered.mark(4)
        val a = buffered.read(); val b = buffered.read(); buffered.reset()
        if (a != 0x50 || b != 0x4b) {
            val bytes = ByteArrayOutputStream()
            copyLimited(buffered, bytes, NativeVexCodec.MAX_JSON_BYTES.toLong())
            val text = bytes.toString("UTF-8").removePrefix("\uFEFF")
            val project=if(NativeVexCodec.isNative(text)) NativeVexCodec.decode(text)
                else NativeVexCodec.validateStructure(AveeJsonCodec.importFromText(text,fallbackName))
            TemplateDiagnostics.requireNoUnpackedAssets(project)
            // Standalone JSON cannot safely carry references to another device's local files.
            remap(project) { ref -> require(!isLocal(ref)) { "Local media requires a bundled archive" }; ref }
            return project.copy(exportSettings = project.exportSettings.copy(customOutputUri = null))
        }
        val dir = File(context.filesDir, "vex_media/${UUID.randomUUID()}")
        check(dir.mkdirs()) { "Cannot create archive media directory" }
        val assets = linkedMapOf<String, File>()
        var projectText: String? = null
        var legacyText: String? = null
        var manifest: String? = null
        val nativeChecks=linkedMapOf<String,ArchiveIntegrity.Entry>()
        val legacyAssets=linkedMapOf<String,File>()
        var total = 0L
        val entryNames=mutableSetOf<String>()
        try {
            onDirectory(dir)
            ZipInputStream(buffered).use { zip ->
                var count = 0
                while(true) {
                    val entry = zip.nextEntry ?: break
                    require(++count <= MAX_ENTRIES) { "Too many VEX entries" }
                    val name = entry.name
                    require(entryNames.add(name)){"Duplicate archive entry: "+name.take(120)}
                    require(!name.startsWith("/") && !name.contains('\\') && name.split('/').none { it == ".." }) { "Unsafe archive path" }
                    if(!entry.isDirectory) {
                        when {
                            name == "integrity.json" -> {
                                require(manifest==null){"Duplicate integrity manifest"}
                                val bytes=ByteArrayOutputStream()
                                total+=copyLimited(zip,bytes,minOf(MAX_BYTES-total,ArchiveIntegrity.MAX_MANIFEST_BYTES.toLong()))
                                manifest=bytes.toString("UTF-8")
                            }
                            name == "project.json" || name.substringAfterLast('/') == "scene.json" -> {
                                val bytes = ByteArrayOutputStream()
                                total += copyLimited(zip, bytes, minOf(MAX_BYTES-total, NativeVexCodec.MAX_JSON_BYTES.toLong()))
                                if(name == "project.json") { require(projectText == null); projectText = bytes.toString("UTF-8");nativeChecks[name]=ArchiveIntegrity.bytes(bytes.toByteArray()) }
                                else { require(legacyText==null) { "Duplicate scene.json" };legacyText = bytes.toString("UTF-8").removePrefix("\uFEFF") }
                            }
                            name.matches(Regex("assets/media_[0-9]+")) -> {
                                require(name !in assets) { "Duplicate VEX asset" }
                                val file = File(dir, name.substringAfterLast('/'))
                                val digest=MessageDigest.getInstance("SHA-256")
                                val length=file.outputStream().use{copyLimited(zip,DigestOutputStream(it,digest),MAX_BYTES-total)}
                                total+=length
                                nativeChecks[name]=ArchiveIntegrity.Entry(length,ArchiveIntegrity.hex(digest.digest()))
                                assets[name] = file
                            }
                            LegacyAssetReferences.isMedia(name) || LegacyAssetReferences.isNumericAsset(name) -> {
                                require(name !in legacyAssets) { "Duplicate preset asset" }
                                val numeric=LegacyAssetReferences.isNumericAsset(name)
                                val file=File(dir,"legacy_${count}.${if(numeric)"bin" else name.substringAfterLast('.').lowercase()}")
                                file.outputStream().use{total+=copyLimited(zip,it,minOf(MAX_BYTES-total,64L*1024*1024))}
                                if(numeric){
                                    val header=file.inputStream().use{input->
                                        val bytes=ByteArray(12)
                                        var n=0
                                        while(n<bytes.size){
                                            val read=input.read(bytes,n,bytes.size-n)
                                            if(read<=0)break
                                            n+=read
                                        }
                                        bytes.copyOf(n)
                                    }
                                    val ext=LegacyAssetReferences.mediaExtension(header)
                                    if(ext==null)file.delete() else {
                                        val typed=File(dir,"legacy_${count}.$ext")
                                        check(file.renameTo(typed)){"Cannot store bundled media"}
                                        legacyAssets[name]=typed
                                    }
                                }else legacyAssets[name]=file
                            }
                            else -> total += copyLimited(zip, object : OutputStream() { override fun write(b: Int) {} ; override fun write(b: ByteArray, off: Int, len: Int) {} }, MAX_BYTES-total)
                        }
                    } else {
                        // Reject directory entries with payloads rather than silently draining unbounded data.
                        require(zip.read() == -1) { "Archive directory contains unexpected data" }
                    }
                    zip.closeEntry()
                }
            }
            val native = projectText
            require(native==null||legacyText==null){"Archive contains both native project.json and legacy scene.json"}
            manifest?.let{
                require(native!=null){"Integrity manifest requires project.json"}
                require(ArchiveIoPolicy.manifestEntriesAllowed(entryNames, nativeChecks.keys)) { "Unexpected archive entries outside integrity manifest" }
                ArchiveIntegrity.verify(it,nativeChecks)
            }
            if(native == null) {
                val raw=NativeVexCodec.validateStructure(AveeJsonCodec.importFromText(legacyText ?: error("No scene.json or project.json in archive"), fallbackName))
                val used=mutableSetOf<File>()
                fun linked(value:String?):String? {
                    val name=LegacyAssetReferences.match(value,legacyAssets.keys) ?: return null
                    val file=legacyAssets.getValue(name)
                    require(file.isFile&&file.length()>0L){"Empty or unreadable bundled media: "+name.take(120)}
                    used.add(file)
                    return Uri.fromFile(file).toString()
                }
                fun safe(value:String):String {
                    val resolved=linked(value)
                    require(resolved!=null||(!value.startsWith("local:")&&!value.startsWith("asset:"))){"Missing bundled asset: $value"}
                    return resolved ?: if(isLocal(value)) "" else value
                }
                val project=raw.copy(compositions=raw.compositions.map{comp->comp.copy(layers=comp.layers.map{layer->
                    val cfg=when(val c=layer.config){
                        is LayerConfig.Image -> {
                            val original=LegacyAssetReferences.rawValue(layer.common.extraFields["customImage"])
                            val reference=original?:c.customUri
                            val resolved=linked(reference)
                            require(resolved!=null||reference==null||(!reference.startsWith("local:")&&!reference.startsWith("asset:"))){"Missing bundled image: $reference"}
                            if(resolved!=null)c.copy(sourceType=com.vexo.studio.model.ImageSourceType.IMPORTED,customUri=resolved,maskImage=safe(c.maskImage),videoEnabled=LegacyAssetReferences.isVideo(resolved))
                            else if(c.sourceType==com.vexo.studio.model.ImageSourceType.IMPORTED)c.copy(sourceType=com.vexo.studio.model.ImageSourceType.ALBUM_ART,customUri=null,maskImage=safe(c.maskImage))
                            else c.copy(maskImage=safe(c.maskImage))
                        }
                        is LayerConfig.Text -> {
                            val ref=c.fontAssetUri
                            val font=linked(ref)
                            require(font!=null||ref==null||(!ref.startsWith("local:")&&!ref.startsWith("asset:"))){"Missing bundled font: $ref"}
                            c.copy(fontAssetUri=font)
                        }
                        is LayerConfig.Particles -> c.copy(customImage=safe(c.customImage).ifBlank{"internalres:particle_circle_blur4"})
                        is LayerConfig.BlurEffect -> c.copy(maskImage=safe(c.maskImage))
                        else -> c
                    }
                    layer.copy(config=cfg)
                })})
                TemplateDiagnostics.requireNoUnpackedAssets(project)
                // A legacy scene cannot introduce a device-local audio path from another installation.
                require(project.audioUri?.let(::isLocal)!=true){"Legacy audio must be selected again on this device"}
                (assets.values+legacyAssets.values).filter{it !in used}.forEach{it.delete()}
                if(used.isEmpty())dir.deleteRecursively()
                return project
            }
            val usedNative=mutableSetOf<File>()
            val project = remap(NativeVexCodec.decode(native)) { ref ->
                if(!ref.startsWith(PREFIX)) {
                    require(!isLocal(ref)) { "Unbundled local media reference" }
                    ref
                } else {
                    val file=assets[ref.removePrefix(PREFIX)] ?: error("Missing bundled media: "+ref.removePrefix(PREFIX))
                    require(file.length()>0L){"Empty bundled media"}
                    usedNative.add(file)
                    Uri.fromFile(file).toString()
                }
            }
            TemplateDiagnostics.requireNoUnpackedAssets(project)
            (assets.values+legacyAssets.values).filter{it !in usedNative}.forEach{it.delete()}
            if(usedNative.isEmpty()) dir.deleteRecursively()
            return project
        } catch(t: Throwable) {
            dir.deleteRecursively()
            throw t
        }
    }
}
