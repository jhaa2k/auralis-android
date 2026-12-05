package com.vexo.studio

import com.vexo.studio.engine.gl.SpectrumGeometry
import com.vexo.studio.engine.scene.ParticlePhysics
import org.junit.Assert.*
import org.junit.Test

class Phase122RenderingTest {
    @Test fun gradientFollowsBarOrientation() {
        assertEquals(.25f, SpectrumGeometry.gradientFraction(2.5f, 6f, 0f, 0f, 10f, 0f), .0001f)
        assertEquals(.25f, SpectrumGeometry.gradientFraction(6f, 7.5f, 0f, 10f, 0f, 0f), .0001f)
        assertEquals(.5f, SpectrumGeometry.gradientFraction(5f, 5f, 0f, 0f, 10f, 10f), .0001f)
        assertEquals(1f, SpectrumGeometry.gradientFraction(12f, 12f, 0f, 0f, 10f, 10f), 0f)
    }

    @Test fun invalidRoundedGeometryCannotGenerateNonFiniteVertices() {
        assertTrue(SpectrumGeometry.roundedQuad(Float.NaN,0f,10f,0f,0f,40f,10f,40f,1f).isEmpty())
        val mesh = SpectrumGeometry.roundedQuad(0f,0f,10f,0f,0f,40f,10f,40f,Float.NaN)
        assertTrue(mesh.isNotEmpty())
        assertTrue(mesh.all { it.isFinite() })
    }

    @Test fun roundedPillStaysWithinItsBounds() {
        val mesh = SpectrumGeometry.roundedQuad(0f,0f,10f,0f,0f,40f,10f,40f,1f)
        assertTrue(mesh.size > 60)
        for (i in mesh.indices step 2) {
            assertTrue(mesh[i] in -.001f..10.001f)
            assertTrue(mesh[i+1] in -.001f..40.001f)
        }
    }

    @Test fun particleWrapDoesNotMoveAnInBoundsCoordinate() {
        assertEquals(1f, ParticlePhysics.wrapBoundary(1f), 0f)
        assertEquals(.75f, ParticlePhysics.wrapBoundary(.75f), 0f)
        assertEquals(.25f, ParticlePhysics.wrapBoundary(1.25f), .0001f)
        assertEquals(.75f, ParticlePhysics.wrapBoundary(-.25f), .0001f)
    }
}
