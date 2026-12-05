package com.vexo.studio

import com.vexo.studio.data.NativeVexCodec
import com.vexo.studio.engine.scene.CompositionEdits
import com.vexo.studio.engine.scene.SceneGraph
import com.vexo.studio.engine.scene.SurfaceProjectionMath
import com.vexo.studio.model.*
import org.junit.Assert.*
import org.junit.Test

class SurfaceProjectionTest {
    private val quad = SurfaceProjection(
        SurfacePoint(.1f, .14f), SurfacePoint(.87f, .27f),
        SurfacePoint(.92f, .74f), SurfacePoint(.19f, .88f)
    )

    private fun layer(name: String, locked: Boolean = false) =
        LayerNode(LayerType.SHAPE, LayerCommon(name = name, locked = locked), LayerConfig.Shape())

    @Test fun cornersLandPreciselyInPortraitAndLandscape() {
        for ((width, height) in listOf(1920 to 1080, 1080 to 1920)) {
            for (surface in listOf(quad, SurfaceProjection())) {
                val matrix = FloatArray(16)
                assertTrue(SurfaceProjectionMath.writeMatrix(surface, width, height, matrix))
                val source = listOf(0 to 0, width to 0, width to height, 0 to height)
                source.zip(surface.corners()).forEach { (xy, target) ->
                    val (x, y) = xy
                    val w = matrix[3] * x + matrix[7] * y + matrix[15]
                    assertTrue(w > 0f)
                    assertEquals(target.x, (matrix[0] * x + matrix[4] * y + matrix[12]) / w / width, .00001f)
                    assertEquals(target.y, (matrix[1] * x + matrix[5] * y + matrix[13]) / w / height, .00001f)
                }
                if (surface == quad) assertTrue(matrix[3] != 0f || matrix[7] != 0f)
            }
        }
    }

    @Test fun rejectsBrokenQuads() {
        assertFalse(SurfaceProjectionMath.isValid(quad.copy(topLeft = quad.bottomRight)))
        assertFalse(SurfaceProjectionMath.isValid(quad.copy(topLeft = SurfacePoint(Float.NaN, 0f))))
        assertFalse(SurfaceProjectionMath.isValid(quad.copy(topLeft = quad.bottomLeft, bottomLeft = quad.topLeft)))
    }

    @Test fun groupedProjectionKeepsSourcesEditableAndRoundTrips() {
        val backdrop = layer("Backdrop")
        val one = layer("One")
        val two = layer("Two")
        val project = VexoProject(compositions = listOf(CompositionNode(index = 0, layers = listOf(backdrop, one, two))))
        val result = CompositionEdits.projectSurface(project, 0, setOf(one.common.id, two.common.id))
        assertNull(result.error)
        val projected = CompositionEdits.applySurface(result.project, 0, setOf(checkNotNull(result.selectedLayer)), quad)
        val restored = NativeVexCodec.decode(NativeVexCodec.encode(projected))
        val wrapper = restored.compositions.first().layers.last()
        val source = (wrapper.config as LayerConfig.Image).sourceCompositionIndex
        assertEquals(backdrop, restored.compositions.first().layers.first())
        assertEquals(quad, wrapper.common.surfaceProjection)
        assertEquals(listOf(one, two), restored.compositions.single { it.index == source }.layers)
        assertFalse(SceneGraph.resolve(restored).hasCycle)
    }

    @Test fun separatedProjectionPreservesLayerOrderAndSkipsLockedLayers() {
        val a = layer("A")
        val b = layer("B", locked = true)
        val c = layer("C")
        val project = VexoProject(compositions = listOf(CompositionNode(index = 0, layers = listOf(a, b, c))))
        val ids = setOf(a.common.id, b.common.id, c.common.id)
        val projected = CompositionEdits.applySurface(project, 0, ids, quad)
        assertEquals(listOf(a,b,c).map { it.common.id }, projected.compositions.first().layers.map { it.common.id })
        assertEquals(listOf(quad, null, quad), projected.compositions.first().layers.map { it.common.surfaceProjection })
        assertEquals(project, CompositionEdits.applySurface(projected, 0, ids, null))
        assertNotNull(CompositionEdits.projectSurface(project, 0, setOf(a.common.id, c.common.id)).error)
    }
}
