package com.vexo.studio.engine.scene

import com.vexo.studio.model.BarsShapePath
import com.vexo.studio.model.LayerConfig
import org.junit.Assert.*
import org.junit.Test

class SpectrumLetterPathTest {
    @Test fun visiblyFollowsALetterInsteadOfAHorizontalLine() {
        val pts = (0..64).map { SpectrumStudioMesh.letterPoint(it / 64f) }
        assertEquals(pts.first(), pts.last())
        assertTrue(pts.minOf { it.y } <= -.31f)
        assertTrue(pts.maxOf { it.x } >= .31f)
        assertNotEquals(pts.first(), SpectrumStudioMesh.letterPoint(0f, .25f))

        val output = mutableListOf<Pair<Float, Float>>()
        SpectrumStudioMesh.emit(LayerConfig.Bars(shapePath = BarsShapePath.LETTER),
            FloatArray(32) { .2f }, null, 480, 320) { x, y, _ -> output.add(x to y) }
        assertTrue(output.isNotEmpty() && output.all { it.first.isFinite() && it.second.isFinite() })
        assertTrue(output.maxOf { it.second } - output.minOf { it.second } > 120)
    }
}
