package com.vexo.studio.engine.scene

import com.vexo.studio.model.SurfacePoint
import com.vexo.studio.model.SurfaceProjection
import kotlin.math.cos
import kotlin.math.sin

/** These edits are baked to the existing four pins so projects and exports need no format migration. */
internal data class SurfacePlaneAdjustment(
    val pitch: Float = 0f,
    val yaw: Float = 0f,
    val roll: Float = 0f,
    val sizePercent: Float = 100f,
    val shiftXPercent: Float = 0f,
    val shiftYPercent: Float = 0f,
    val depthPercent: Float = 45f
)

internal object SurfacePlaneTools {
    fun transform(base: SurfaceProjection, adjustment: SurfacePlaneAdjustment, canvasAspect: Float): SurfaceProjection? {
        if (!SurfaceProjectionMath.isValid(base)) return null
        val a = adjustment
        if (listOf(a.pitch, a.yaw, a.roll, a.sizePercent, a.shiftXPercent, a.shiftYPercent, a.depthPercent).any { !it.isFinite() }) return null
        val aspect = canvasAspect.takeIf { it.isFinite() }?.toDouble()?.coerceIn(.25, 4.0) ?: 1.0
        val points = base.corners()
        val cx = points.sumOf { it.x.toDouble() } / 4.0
        val cy = points.sumOf { it.y.toDouble() } / 4.0
        val scale = a.sizePercent.coerceIn(25f, 175f) / 100.0
        val depth = (a.depthPercent.coerceIn(0f, 100f) / 100.0) / maxOf(1.0, aspect)
        val pitch = Math.toRadians(a.pitch.coerceIn(-70f, 70f).toDouble())
        val yaw = Math.toRadians(a.yaw.coerceIn(-70f, 70f).toDouble())
        val roll = Math.toRadians(a.roll.coerceIn(-180f, 180f).toDouble())
        val cp = cos(pitch)
        val sp = sin(pitch)
        val cyaw = cos(yaw)
        val syaw = sin(yaw)
        val cr = cos(roll)
        val sr = sin(roll)

        val vertices = points.map { point ->
            val x = (point.x - cx) * aspect * scale
            val y = (point.y - cy) * scale
            val y1 = y * cp
            val z1 = y * sp
            val x2 = x * cyaw + z1 * syaw
            val z2 = -x * syaw + z1 * cyaw
            val w = 1.0 + z2 * depth
            if (w < .18) return null
            SurfacePoint(
                (cx + (x2 * cr - y1 * sr) / (w * aspect) + a.shiftXPercent.coerceIn(-75f, 75f) / 100.0).toFloat(),
                (cy + (x2 * sr + y1 * cr) / w + a.shiftYPercent.coerceIn(-75f, 75f) / 100.0).toFloat()
            )
        }
        return quad(vertices)
    }

    /** Recenter without losing the current skew, shrinking only if required to fit inside the margins. */
    fun fit(base: SurfaceProjection, inset: Float = .06f): SurfaceProjection? {
        if (!SurfaceProjectionMath.isValid(base)) return null
        val margin = inset.takeIf { it.isFinite() }?.coerceIn(0f, .30f) ?: .06f
        val p = base.corners()
        val minX = p.minOf { it.x }
        val maxX = p.maxOf { it.x }
        val minY = p.minOf { it.y }
        val maxY = p.maxOf { it.y }
        val scale = minOf(1f, (1f - 2f * margin) / maxOf(maxX - minX, maxY - minY))
        return quad(p.map {
            SurfacePoint(.5f + (it.x - (minX + maxX) / 2f) * scale,
                .5f + (it.y - (minY + maxY) / 2f) * scale)
        })
    }

    private fun quad(points: List<SurfacePoint>) =
        SurfaceProjection(points[0], points[1], points[2], points[3]).takeIf(SurfaceProjectionMath::isValid)
}
