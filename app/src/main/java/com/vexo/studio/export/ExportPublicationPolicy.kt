package com.vexo.studio.export

internal object ExportPublicationPolicy {
    fun destinationAllowed(scheme: String?, custom: Boolean, api: Int): Boolean =
        if (custom) scheme == "content" else api >= 29

    fun completeCopy(expectedBytes: Long, copiedBytes: Long): Boolean =
        expectedBytes > 0 && expectedBytes == copiedBytes
}
