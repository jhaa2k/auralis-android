package com.vexo.studio

import com.vexo.studio.ui.components.SliderValuePolicy
import org.junit.Assert.*
import org.junit.Test

class CreativeNumericPrecisionTest {
    @Test fun coarseIntegerSliderStepsThroughAdjacentValues() {
        val step = SliderValuePolicy.inputStep(10f)
        var value = 10f
        (11..20).forEach { expected ->
            value = SliderValuePolicy.nudge(value, step, 1, 0f, 30f)
            assertEquals(expected.toFloat(), value, 0f)
        }
        (19 downTo 10).forEach { expected ->
            value = SliderValuePolicy.nudge(value, step, -1, 0f, 30f)
            assertEquals(expected.toFloat(), value, 0f)
        }
    }

    @Test fun exactTypingKeepsExtraDecimalsAndRejectsOutOfBounds() {
        assertEquals(.375125f, SliderValuePolicy.exactInput("0,375125", -1f, 2f)!!, 0f)
        assertEquals(-.0005f, SliderValuePolicy.exactInput(" -0.0005 ", -1f, 2f)!!, 0f)
        assertNull(SliderValuePolicy.exactInput("2.1", -1f, 2f))
        assertNull(SliderValuePolicy.exactInput("NaN", -1f, 2f))
    }

    @Test fun relativeGestureKeepsTypedDecimalsAndSaturatesAtEdges() {
        val precise = 10.375f
        assertEquals(precise, SliderValuePolicy.relativeDrag(precise, .2f, 1f, 0f, 20f), 0f)
        assertEquals(11.375f, SliderValuePolicy.relativeDrag(precise, .6f, 1f, 0f, 20f), 0f)
        assertEquals(9.375f, SliderValuePolicy.relativeDrag(precise, -.8f, 1f, 0f, 20f), 0f)
        assertEquals(20f, SliderValuePolicy.relativeDrag(precise, 12f, 1f, 0f, 20f), 0f)
        assertEquals(0f, SliderValuePolicy.relativeDrag(precise, -12f, 1f, 0f, 20f), 0f)
    }
}
