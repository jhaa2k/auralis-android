package com.vexo.studio

import com.vexo.studio.export.ExportEncoderPolicy
import com.vexo.studio.export.ExportPublicationPolicy
import org.junit.Assert.*
import org.junit.Test

class Phase120ExportSafetyTest {
    @Test fun legacyDevicesRequireDocumentDestination() {
        assertFalse(ExportPublicationPolicy.destinationAllowed(null, false, 28))
        assertTrue(ExportPublicationPolicy.destinationAllowed("content", true, 24))
        assertTrue(ExportPublicationPolicy.destinationAllowed(null, false, 29))
        assertFalse(ExportPublicationPolicy.destinationAllowed("https", true, 35))
        assertFalse(ExportPublicationPolicy.destinationAllowed("file", true, 35))
    }

    @Test fun onlyCompleteNonemptyCopiesCanBePublished() {
        assertTrue(ExportPublicationPolicy.completeCopy(1024L, 1024L))
        assertFalse(ExportPublicationPolicy.completeCopy(1024L, 1023L))
        assertFalse(ExportPublicationPolicy.completeCopy(1024L, 1025L))
        assertFalse(ExportPublicationPolicy.completeCopy(0L, 0L))
    }

    @Test fun portraitAndLandscapeDimensionsStayExact() {
        for ((shortSide, longSide) in listOf(1080 to 1920, 1440 to 2560, 2160 to 3840)) {
            assertEquals(longSide to shortSide, ExportEncoderPolicy.dimensions(16, 9, shortSide))
            assertEquals(shortSide to longSide, ExportEncoderPolicy.dimensions(9, 16, shortSide))
        }
    }

    @Test fun highFrameRateDoesNotSilentlyFallBack() {
        for (fps in listOf(30, 50, 60)) assertEquals(fps, ExportEncoderPolicy.requireFrameRate(fps))
        assertThrows(IllegalArgumentException::class.java) { ExportEncoderPolicy.requireFrameRate(59) }
        assertEquals(listOf(0), ExportEncoderPolicy.surfaceSamples(true, 3840, 2160, 60))
    }
}
