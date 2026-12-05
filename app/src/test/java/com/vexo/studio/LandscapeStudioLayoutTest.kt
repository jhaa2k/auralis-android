package com.vexo.studio

import com.vexo.studio.ui.components.StudioLayoutPolicy
import org.junit.Assert.*
import org.junit.Test

class LandscapeStudioLayoutTest {
    @Test fun landscapeToolsOnlyOnWideLandscapeScreens(){
        assertTrue(StudioLayoutPolicy.landscapeEditor(720f,true))
        assertFalse(StudioLayoutPolicy.landscapeEditor(720f,false))
        assertFalse(StudioLayoutPolicy.landscapeEditor(480f,true))
        assertFalse(StudioLayoutPolicy.landscapeEditor(Float.NaN,true))
    }

    @Test fun wideWorkspacePrioritizesPreview(){
        assertEquals(.60f,StudioLayoutPolicy.landscapePreviewShare(760f),.001f)
    }

    @Test fun smallLandscapeWorkspaceProtectsInspectorWidth(){
        for(width in listOf(507f,560f,600f,720f,1000f)){
            val share=StudioLayoutPolicy.landscapePreviewShare(width)
            assertTrue(share>=.48f)
            assertTrue(width*(1f-share)>=260f-.01f)
        }
    }

    @Test fun existingPortraitTabletShareUnchanged(){
        assertEquals(.43f,StudioLayoutPolicy.splitPreviewShare(1000f,.43f),.001f)
    }
}
