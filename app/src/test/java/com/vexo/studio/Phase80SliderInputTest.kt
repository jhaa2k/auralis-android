package com.vexo.studio

import com.vexo.studio.ui.components.SliderValuePolicy
import org.junit.Assert.*
import org.junit.Test

class Phase80SliderInputTest{
    @Test fun invalidInputCannotReachRenderer(){
        assertNull(SliderValuePolicy.parse("NaN"))
        assertNull(SliderValuePolicy.parse("Infinity"))
        assertNull(SliderValuePolicy.parse("invalid"))
        assertEquals(1f,SliderValuePolicy.safe(Float.NaN,0f,2f,1f),0f)
    }
    @Test fun gestureGridAndDecimalCommaInput(){
        assertEquals(.35f,SliderValuePolicy.quantize(.34f,.05f,1f,.1f,.05f),.0001f)
        assertEquals(.35f,SliderValuePolicy.parse("0,35")!!,.0001f)
        assertEquals(-.25f,SliderValuePolicy.quantize(-.26f,-.25f,.25f,.1f,0f),0f)
    }
    @Test fun endpointsRemainReachable(){
        assertEquals(1f,SliderValuePolicy.quantize(1f,.05f,1f,.3f,.05f),0f)
        assertEquals(.05f,SliderValuePolicy.quantize(0f,.05f,1f,.3f,.05f),0f)
    }
    @Test fun fineStepsDoNotDriftAcrossThousands() {
        val step = SliderValuePolicy.inputStep(5f / 2f)
        assertEquals(.1f, step, 0f)
        var value = 1f
        for (index in 11..20_000) {
            value = SliderValuePolicy.nudge(value, step, 1, 1f, 2_000f)
            assertEquals(index / 10f, value, 0f)
        }
        assertEquals("2000.0", SliderValuePolicy.format(value, step))
        assertEquals(1999.9f, SliderValuePolicy.nudge(value, step, -1, 1f, 2_000f), 0f)
        assertEquals(1f, SliderValuePolicy.inputStep(10f), 0f)
        assertEquals(.01f, SliderValuePolicy.inputStep(.01f), 0f)
        assertEquals("1001.035", SliderValuePolicy.format(1001.035f, .1f))
    }
}
