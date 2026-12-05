package com.vexo.studio.engine.scene

import com.vexo.studio.model.SurfaceProjection

/**
 * A renderer-local cache of immutable results. Shared projections are solved once per viewport
 * instead of on every animated frame. A rejected quad is cached as a flat-render fallback.
 */
internal class SurfaceProjectionMatrixCache(capacity: Int = 128) {
    private val maxEntries = capacity.coerceAtLeast(1)
    private val entries = object : LinkedHashMap<SurfaceProjection, Entry>(16, .75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<SurfaceProjection, Entry>?): Boolean =
            size > maxEntries
    }

    private class Entry(val matrix: FloatArray?)
    private var width = 0
    private var height = 0

    /** The returned array is read-only and owned by this cache. */
    fun matrixFor(surface: SurfaceProjection, viewportWidth: Int, viewportHeight: Int): FloatArray? {
        if (viewportWidth <= 0 || viewportHeight <= 0) return null
        if (width != viewportWidth || height != viewportHeight) {
            entries.clear()
            width = viewportWidth
            height = viewportHeight
        }
        return entries.getOrPut(surface) {
            val matrix = FloatArray(16)
            Entry(matrix.takeIf { SurfaceProjectionMath.writeMatrix(surface, width, height, it) })
        }.matrix
    }
}
