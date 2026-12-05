package com.vexo.studio.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.security.MessageDigest

/** Optional v1 manifest for native archives. Integrity detects accidental
 * damage, not authenticity: it is not a signature or encryption. */
object ArchiveIntegrity{
    const val MAX_MANIFEST_BYTES=128*1024
    @Serializable data class Entry(val size:Long,val sha256:String)
    @Serializable private data class Manifest(val version:Int=1,val entries:Map<String,Entry>)
    private val json=Json{encodeDefaults=true}
    fun hex(bytes:ByteArray):String{
        val chars="0123456789abcdef"
        return buildString(bytes.size*2){for(b in bytes){val n=b.toInt() and 255;append(chars[n ushr 4]);append(chars[n and 15])}}
    }
    fun bytes(data:ByteArray)=Entry(data.size.toLong(),hex(MessageDigest.getInstance("SHA-256").digest(data)))
    fun encode(entries:Map<String,Entry>):String{
        validate(entries)
        return json.encodeToString(Manifest.serializer(),Manifest(entries=entries))
    }
    private fun validate(entries:Map<String,Entry>){
        require(entries.size in 1..255&&"project.json" in entries){"Invalid archive integrity entries"}
        require(entries.all{(name,e)->(name=="project.json"||name.matches(Regex("assets/media_[0-9]+")))&&e.size>0L&&e.sha256.matches(Regex("[0-9a-f]{64}"))}){"Invalid archive integrity metadata"}
    }
    fun verify(text:String,actual:Map<String,Entry>){
        require(text.length<=MAX_MANIFEST_BYTES){"Integrity manifest too large"}
        val manifest=json.decodeFromString(Manifest.serializer(),text)
        require(manifest.version==1){"Unsupported integrity manifest"}
        validate(manifest.entries)
        require(manifest.entries.keys==actual.keys){"Archive has missing or unexpected native entries"}
        for((name,expected) in manifest.entries)require(actual[name]==expected){"Archive integrity mismatch: $name"}
    }
}
