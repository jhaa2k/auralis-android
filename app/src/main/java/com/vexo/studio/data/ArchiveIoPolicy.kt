package com.vexo.studio.data

/** Pure archive validation shared by the Android I/O layer and JVM regression tests. */
internal object ArchiveIoPolicy {
    fun isDeviceLocalReference(value: String): Boolean =
        value.startsWith("content:", ignoreCase = true) || value.startsWith("file:", ignoreCase = true)

    fun validDestinationScheme(scheme: String?): Boolean =
        scheme == "content" || scheme == "file"

    fun validStagedSize(size: Long, uncompressedLimit: Long): Boolean =
        size > 0L && size <= uncompressedLimit + 1024L * 1024L

    fun manifestEntriesAllowed(entries: Set<String>, checked: Set<String>): Boolean =
        entries.all { it in checked || it == "integrity.json" || it == "assets/" }
}
