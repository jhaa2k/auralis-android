package com.vexo.studio

import com.vexo.studio.ui.components.LandscapeTransportMode
import com.vexo.studio.ui.components.StudioLayoutPolicy
import com.vexo.studio.ui.components.SurfaceCornerPadPolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProjectionControlLayoutTest {
    @Test fun transportRemovesOptionalTimesBeforeSacrificingPreviewHeight() {
        assertEquals(LandscapeTransportMode.STACKED, StudioLayoutPolicy.landscapeTransport(240f, 1f))
        assertEquals(LandscapeTransportMode.SINGLE_NO_TIMES, StudioLayoutPolicy.landscapeTransport(275f, 1f))
        assertEquals(LandscapeTransportMode.SINGLE_ELAPSED, StudioLayoutPolicy.landscapeTransport(345f, 1f))
        assertEquals(LandscapeTransportMode.SINGLE_BOTH, StudioLayoutPolicy.landscapeTransport(390f, 1f))
        assertEquals(LandscapeTransportMode.SINGLE_NO_TIMES, StudioLayoutPolicy.landscapeTransport(345f, 2f))
    }

    @Test fun constrainedLandscapeMakesMoreRoomForInspector() {
        val share = StudioLayoutPolicy.landscapePreviewShare(480f)
        assertTrue(share >= .45f)
        assertTrue(480f * (1f - share) >= 260f - .01f)
        assertEquals(.60f, StudioLayoutPolicy.landscapePreviewShare(750f), .001f)
    }

    @Test fun cornerPadCoordinatesRoundTripAndClamp() {
        for (coordinate in listOf(-.25f, 0f, .37f, 1f, 1.25f)) {
            assertEquals(coordinate, SurfaceCornerPadPolicy.coordinate(SurfaceCornerPadPolicy.fraction(coordinate)), .00001f)
        }
        assertEquals(-.25f, SurfaceCornerPadPolicy.coordinate(-.2f), .00001f)
        assertEquals(1.25f, SurfaceCornerPadPolicy.coordinate(1.9f), .00001f)
        assertEquals(0f, SurfaceCornerPadPolicy.fraction(-10f), .00001f)
        assertEquals(1f, SurfaceCornerPadPolicy.fraction(10f), .00001f)
    }
}
