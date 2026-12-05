package com.vexo.studio

import com.vexo.studio.engine.scene.SurfaceProjectionMath
import com.vexo.studio.engine.scene.SurfaceProjectionMatrixCache
import com.vexo.studio.model.SurfacePoint
import com.vexo.studio.model.SurfaceProjection
import org.junit.Assert.*
import org.junit.Test

class SurfaceProjectionMatrixCacheTest {
    private val wall = SurfaceProjection(
        SurfacePoint(.12f, .12f), SurfacePoint(.87f, .28f),
        SurfacePoint(.87f, .75f), SurfacePoint(.12f, .90f)
    )

    @Test fun repeatedFramesAndEqualLayerProjectionsReuseOneMatrix() {
        val cache = SurfaceProjectionMatrixCache()
        val first = checkNotNull(cache.matrixFor(wall, 1920, 1080))
        repeat(80) { assertSame(first, cache.matrixFor(wall.copy(), 1920, 1080)) }
    }

    @Test fun resizeRecomputesInPortraitAndNeverReusesAnInvalidMatrix() {
        val cache = SurfaceProjectionMatrixCache()
        val landscape = checkNotNull(cache.matrixFor(wall, 1920, 1080))
        val invalid = wall.copy(topLeft = wall.bottomRight)
        assertNull(cache.matrixFor(invalid, 1920, 1080))
        assertNull(cache.matrixFor(invalid, 1920, 1080))
        assertNull(cache.matrixFor(wall, 0, 1080))
        assertSame(landscape, cache.matrixFor(wall, 1920, 1080))
        val portrait = checkNotNull(cache.matrixFor(wall, 1080, 1920))
        assertNotSame(landscape, portrait)
        val expected = FloatArray(16)
        assertTrue(SurfaceProjectionMath.writeMatrix(wall, 1080, 1920, expected))
        assertArrayEquals(expected, portrait, 0f)
    }

    @Test fun editingManyCornerPositionsCannotGrowTheCacheWithoutBound() {
        val cache = SurfaceProjectionMatrixCache(capacity = 2)
        val first = checkNotNull(cache.matrixFor(wall, 640, 360))
        val second = wall.copy(topLeft = SurfacePoint(.13f, .12f))
        val active = checkNotNull(cache.matrixFor(second, 640, 360))
        assertSame(active, cache.matrixFor(second, 640, 360))
        assertNotNull(cache.matrixFor(wall.copy(topLeft = SurfacePoint(.14f, .12f)), 640, 360))
        assertSame(active, cache.matrixFor(second, 640, 360))
        assertNotSame(first, cache.matrixFor(wall, 640, 360))
    }
}
