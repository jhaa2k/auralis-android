package com.vexo.studio.model

import kotlinx.serialization.Serializable

/** Destination corners in normalized canvas coordinates, clockwise from top left. */
@Serializable
data class SurfacePoint(val x: Float, val y: Float)

@Serializable
data class SurfaceProjection(
    val topLeft: SurfacePoint = SurfacePoint(0f, 0f),
    val topRight: SurfacePoint = SurfacePoint(1f, 0f),
    val bottomRight: SurfacePoint = SurfacePoint(1f, 1f),
    val bottomLeft: SurfacePoint = SurfacePoint(0f, 1f)
) {
    fun corners(): List<SurfacePoint> = listOf(topLeft, topRight, bottomRight, bottomLeft)

    fun withCorner(index: Int, point: SurfacePoint): SurfaceProjection = when (index) {
        0 -> copy(topLeft = point)
        1 -> copy(topRight = point)
        2 -> copy(bottomRight = point)
        3 -> copy(bottomLeft = point)
        else -> this
    }
}
