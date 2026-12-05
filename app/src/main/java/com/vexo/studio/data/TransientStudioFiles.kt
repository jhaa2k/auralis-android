package com.vexo.studio.data

import java.io.Closeable
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * App-owned staging files can survive process death, when normal finally blocks never run.
 * Only reclaim old files made by these exact temp-file producers; never walk user media.
 */
internal object TransientStudioFiles {
    private val retentionMs = TimeUnit.HOURS.toMillis(24)
    private val active = mutableSetOf<File>()

    enum class Kind(val prefix: String, val suffix: String, val companionSuffix: String? = null) {
        ARCHIVE("vixo_stage_", ".zip"),
        PRESET("preset_", ".partial"),
        VIDEO("vexo_export_", ".mp4", ".pcm");

        private val pattern = Regex(
            Regex.escape(prefix) + "[0-9]+" +
                listOfNotNull(suffix, companionSuffix).joinToString("|", "(?:", ")") { Regex.escape(it) }
        )

        fun owns(name: String): Boolean = pattern.matches(name)
    }

    class Lease internal constructor(val primary: File, val companion: File?) : Closeable {
        override fun close() = release(primary, companion)
    }

    @Synchronized
    fun create(directory: File, kind: Kind): Lease {
        val root = directory.canonicalFile
        prune(root, kind)
        val primary = File.createTempFile(kind.prefix, kind.suffix, root)
        val companion = kind.companionSuffix?.let { File(root, primary.nameWithoutExtension + it) }
        active.add(primary)
        companion?.let(active::add)
        return Lease(primary, companion)
    }

    @Synchronized
    internal fun prune(directory: File, kind: Kind, nowMs: Long = System.currentTimeMillis()) {
        val root = runCatching { directory.canonicalFile }.getOrNull() ?: return
        if (nowMs <= retentionMs) return // Invalid or uninitialized device clock.
        val cutoff = nowMs - retentionMs
        runCatching {
            root.listFiles().orEmpty().forEach { file ->
                if (file in active || !kind.owns(file.name) || !file.isFile) return@forEach
                // Do not follow links out of or within the app-owned directory.
                if (runCatching { file.canonicalFile == file }.getOrDefault(false)) {
                    val modified = file.lastModified()
                    if (modified > 0L && modified < cutoff) file.delete()
                }
            }
        }
    }

    @Synchronized
    private fun release(primary: File, companion: File?) {
        for (file in listOfNotNull(companion, primary)) {
            // A repeated close cannot delete anything a later operation might have created.
            if (active.remove(file)) runCatching { file.delete() }
        }
    }
}
