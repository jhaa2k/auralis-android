package com.vexo.studio
import com.vexo.studio.ui.components.StudioLayoutPolicy
import org.junit.Assert.*
import org.junit.Test
class Phase117StabilityTest{
    @Test fun invalidGestureCannotPoisonPreviewMatrix(){
        assertEquals(1f,StudioLayoutPolicy.previewZoom(Float.NaN,Float.NaN),0f)
        assertEquals(2f,StudioLayoutPolicy.previewZoom(2f,Float.POSITIVE_INFINITY),0f)
        assertEquals(2f,StudioLayoutPolicy.previewZoom(2f,0f),0f)
        assertEquals(3.5f,StudioLayoutPolicy.previewZoom(3f,Float.MAX_VALUE),0f)
        assertEquals(.5f,StudioLayoutPolicy.previewZoom(1f,.01f),0f)
        assertEquals(0f,StudioLayoutPolicy.previewPan(Float.NaN,Float.NaN),0f)
        assertEquals(400f,StudioLayoutPolicy.previewPan(10f,Float.MAX_VALUE),0f)
        assertEquals(-400f,StudioLayoutPolicy.previewPan(-10f,-Float.MAX_VALUE),0f)
    }
    @Test fun invalidBackdropRadiusDoesNotReachBitmapMath(){
        assertEquals(0f,StudioLayoutPolicy.backdropRadius(Float.NaN),0f)
        assertEquals(0f,StudioLayoutPolicy.backdropRadius(Float.POSITIVE_INFINITY),0f)
        assertEquals(0f,StudioLayoutPolicy.backdropRadius(-1f),0f)
        assertEquals(36f,StudioLayoutPolicy.backdropRadius(36f),0f)
    }
}
