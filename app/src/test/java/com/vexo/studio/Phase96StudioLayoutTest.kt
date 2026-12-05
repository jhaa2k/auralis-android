package com.vexo.studio

import com.vexo.studio.ui.components.StudioLayoutPolicy
import org.junit.Assert.*
import org.junit.Test
class Phase96StudioLayoutTest{
    @Test fun toolbarUsesPaneWidthRatherThanDeviceOrientation(){
        assertTrue(StudioLayoutPolicy.compactToolbar(300f))
        assertTrue(StudioLayoutPolicy.compactToolbar(360f))
        assertFalse(StudioLayoutPolicy.compactToolbar(420f))
        assertTrue(StudioLayoutPolicy.compactToolbar(Float.NaN))
    }
    @Test fun sliderRetainsUsableTouchAreaAtEveryDensity(){
        assertEquals(40f,StudioLayoutPolicy.sliderTouchHeight(.85f),.001f)
        assertEquals(50f,StudioLayoutPolicy.sliderTouchHeight(1.25f),.001f)
        assertEquals(40f,StudioLayoutPolicy.sliderTouchHeight(Float.NaN),.001f)
    }
}
