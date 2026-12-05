package com.vexo.studio
import com.vexo.studio.ui.components.StudioLayoutPolicy
import org.junit.Assert.*
import org.junit.Test
class Phase114ResponsiveLayoutTest{
    @Test fun splitPanesStayUsable(){
        assertFalse(StudioLayoutPolicy.splitWorkspace(480f,true))
        assertTrue(StudioLayoutPolicy.splitWorkspace(600f,true))
        assertFalse(StudioLayoutPolicy.splitWorkspace(600f,false))
        assertTrue(StudioLayoutPolicy.splitWorkspace(800f,false))
        for(w in listOf(560f,600f,720f,1000f))for(s in listOf(.3f,.41f,.65f)){
            val f=StudioLayoutPolicy.splitPreviewShare(w,s)
            assertTrue((w-1)*f>=239.99f)
            assertTrue((w-1)*(1-f)>=279.99f)
        }
        assertEquals(.41f,StudioLayoutPolicy.splitPreviewShare(1000f,.41f),.001f)
    }
    @Test fun narrowToolbarAndNavigationUseOverflow(){
        assertTrue(StudioLayoutPolicy.overflowHistory(240f))
        assertFalse(StudioLayoutPolicy.overflowHistory(280f))
        assertTrue(StudioLayoutPolicy.compactNavigation(320f,1f))
        assertTrue(StudioLayoutPolicy.compactNavigation(400f,1.3f))
        assertFalse(StudioLayoutPolicy.compactNavigation(400f,1f))
    }
}
