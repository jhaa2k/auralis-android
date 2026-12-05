package com.vexo.studio

import com.vexo.studio.engine.scene.SurfacePlaneAdjustment
import com.vexo.studio.engine.scene.SurfacePlaneTools
import com.vexo.studio.engine.scene.SurfaceProjectionMath
import com.vexo.studio.model.SurfacePoint
import com.vexo.studio.model.SurfaceProjection
import org.junit.Assert.*
import org.junit.Test

class SurfacePlaneToolsTest {
    @Test fun neutralKeepsExistingSkewAndPlacement() {
        val original = SurfaceProjection(
            SurfacePoint(.2f,.1f), SurfacePoint(.89f,.22f),
            SurfacePoint(.79f,.8f), SurfacePoint(.06f,.94f)
        )
        assertEquals(original, SurfacePlaneTools.transform(original, SurfacePlaneAdjustment(), 16f/9f))
    }

    @Test fun preciseTranslationDoesNotRebuildThePlane() {
        val result = checkNotNull(SurfacePlaneTools.transform(SurfaceProjection(),
            SurfacePlaneAdjustment(shiftXPercent = 12.3f, shiftYPercent = -4.1f), 16f/9f))
        assertEquals(.123f, result.topLeft.x, .000001f)
        assertEquals(-.041f, result.topLeft.y, .000001f)
        assertEquals(1.123f, result.bottomRight.x, .000001f)
        assertEquals(.959f, result.bottomRight.y, .000001f)
    }

    @Test fun yawAndDepthCreatePerspectiveNotOnlySkew() {
        val flat = SurfaceProjection()
        val noDepth = checkNotNull(SurfacePlaneTools.transform(flat,
            SurfacePlaneAdjustment(yaw = 40f, depthPercent = 0f), 16f/9f))
        val depth = checkNotNull(SurfacePlaneTools.transform(flat,
            SurfacePlaneAdjustment(yaw = 40f, depthPercent = 70f), 16f/9f))
        assertEquals(noDepth.bottomLeft.y - noDepth.topLeft.y, noDepth.bottomRight.y - noDepth.topRight.y, .000001f)
        assertTrue(depth.bottomRight.y - depth.topRight.y > depth.bottomLeft.y - depth.topLeft.y)
        assertTrue(SurfaceProjectionMath.isValid(depth))
    }

    @Test fun fitCentersExpandedSurfaceWithoutFolding() {
        val offCanvas = SurfaceProjection(SurfacePoint(-.2f, -.12f), SurfacePoint(1f,.1f),
            SurfacePoint(1.1f,1.2f), SurfacePoint(-.1f,.9f))
        val result = checkNotNull(SurfacePlaneTools.fit(offCanvas))
        assertTrue(result.corners().all { it.x in .05f.. .95f && it.y in .05f.. .95f })
        assertEquals(1f, result.corners().minOf { it.x } + result.corners().maxOf { it.x }, .000001f)
    }

    @Test fun invalidDraftDoesNotReplaceTheLastGoodSurface() {
        assertNull(SurfacePlaneTools.transform(SurfaceProjection(), SurfacePlaneAdjustment(pitch = Float.NaN), 1f))
        val folded = SurfaceProjection(topLeft = SurfacePoint(1f, 1f))
        assertNull(SurfacePlaneTools.transform(folded, SurfacePlaneAdjustment(), 1f))
        assertNull(SurfacePlaneTools.fit(folded))
    }
}
