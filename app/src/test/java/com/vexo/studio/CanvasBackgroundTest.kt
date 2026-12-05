package com.vexo.studio

import com.vexo.studio.data.NativeVexCodec
import com.vexo.studio.engine.scene.CanvasBackground
import com.vexo.studio.model.CanvasConfig
import com.vexo.studio.model.VexoProject
import org.junit.Assert.assertEquals
import org.junit.Test

class CanvasBackgroundTest {
    @Test fun diagonalSpansTheCornersOfAWideCanvas() {
        val axis = CanvasBackground.axis(45f, 1920, 1080)
        assertEquals(0f, axis.fraction(-960f, -540f), .0001f)
        assertEquals(.5f, axis.fraction(0f, 0f), .0001f)
        assertEquals(1f, axis.fraction(960f, 540f), .0001f)
    }

    @Test fun backgroundSettingsRoundTripAndOpacityRespectsSourceAlpha() {
        val canvas = CanvasConfig(
            backgroundGradientEnabled = true,
            backgroundEndColorArgb = 0x80304050.toInt(),
            backgroundAngleDeg = 37.5f,
            backgroundOpacity = .5f
        )
        val project = VexoProject(name = "Canvas gradient", canvas = canvas)
        assertEquals(canvas, NativeVexCodec.decode(NativeVexCodec.encode(project)).canvas)
        assertEquals(0x40304050, CanvasBackground.withOpacity(canvas.backgroundEndColorArgb, canvas.backgroundOpacity))
    }
}
