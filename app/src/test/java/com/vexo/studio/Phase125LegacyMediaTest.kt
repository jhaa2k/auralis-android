package com.vexo.studio

import com.vexo.studio.data.LegacyAssetReferences
import org.junit.Assert.*
import org.junit.Test

class Phase125LegacyMediaTest {
    @Test fun numericMediaRecognizesFontHeaders() {
        val ttf = ByteArray(12).apply { this[1]=1 }
        val otf = ByteArray(12).apply { "OTTO".toByteArray().copyInto(this) }
        assertEquals("ttf", LegacyAssetReferences.mediaExtension(ttf))
        assertEquals("otf", LegacyAssetReferences.mediaExtension(otf))
        assertNull(LegacyAssetReferences.mediaExtension(byteArrayOf(0,1,0,0)))
    }
    @Test fun numericMediaRecognizesBmpAndRejectsUnknownHeader() {
        val bmp = ByteArray(12).apply { this[0]=66; this[1]=77 }
        assertEquals("bmp",LegacyAssetReferences.mediaExtension(bmp))
        assertNull(LegacyAssetReferences.mediaExtension(ByteArray(12)))
    }
    @Test fun ambiguousAssetNamesAreNotGuessed() {
        val names=setOf("a/cover.png","b/cover.png")
        assertNull(LegacyAssetReferences.match("local:cover.png",names))
        assertEquals("a/cover.png",LegacyAssetReferences.match("local:a/cover.png",names))
        assertNull(LegacyAssetReferences.match("../cover.png",names))
    }
    @Test fun resolvedVideoExtensionIsCaseInsensitive() {
        assertTrue(LegacyAssetReferences.isVideo("file:///media/legacy_2.MP4"))
        assertFalse(LegacyAssetReferences.isVideo("file:///media/legacy_3.png"))
    }
}
