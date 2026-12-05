package com.vexo.studio.engine.scene

import com.vexo.studio.model.SurfaceProjection
import kotlin.math.abs

/** Exact homography, represented in GL with the perspective term in clip-space W. */
object SurfaceProjectionMath {
    fun writeMatrix(surface: SurfaceProjection, width: Int, height: Int, out: FloatArray): Boolean {
        if (width <= 0 || height <= 0 || out.size < 16) return false
        val p = surface.corners()
        if (p.any { it.x !in -1f..2f || it.y !in -1f..2f }) return false
        for (i in 0..3) {
            val a = p[i]
            val b = p[(i + 1) % 4]
            val c = p[(i + 2) % 4]
            val cross = (b.x - a.x) * (c.y - b.y) - (b.y - a.y) * (c.x - b.x)
            if (cross < 0.001f) return false // Reject folds, reversed winding and slivers.
        }
        val (tl, tr, br, bl) = p
        val dx1 = tr.x - br.x
        val dx2 = bl.x - br.x
        val dx3 = tl.x - tr.x + br.x - bl.x
        val dy1 = tr.y - br.y
        val dy2 = bl.y - br.y
        val dy3 = tl.y - tr.y + br.y - bl.y
        val det = dx1 * dy2 - dx2 * dy1
        if (abs(det) < 0.001f) return false
        val g = (dx3 * dy2 - dx2 * dy3) / det
        val h = (dx1 * dy3 - dx3 * dy1) / det
        if (minOf(1f + g, 1f + h, 1f + g + h) < 0.025f || maxOf(abs(g), abs(h)) > 20f) return false

        out.fill(0f, 0, 16)
        out[0] = tr.x - tl.x + g * tr.x
        out[1] = (tr.y - tl.y + g * tr.y) * height / width
        out[3] = g / width
        out[4] = (bl.x - tl.x + h * bl.x) * width / height
        out[5] = bl.y - tl.y + h * bl.y
        out[7] = h / height
        out[10] = 1f
        out[12] = tl.x * width
        out[13] = tl.y * height
        out[15] = 1f
        return true
    }

    fun isValid(surface: SurfaceProjection) = writeMatrix(surface, 1, 1, FloatArray(16))
}
