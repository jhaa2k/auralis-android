package com.vexo.studio

import com.vexo.studio.ui.components.StudioLayoutPolicy
import org.junit.Assert.*
import org.junit.Test

class Phase126ResponsiveLayoutTest {
    @Test fun largeFontsMoveToolbarActionsIntoOverflow() {
        assertFalse(StudioLayoutPolicy.compactToolbar(420f))
        assertTrue(StudioLayoutPolicy.compactToolbar(420f,1.5f))
        assertFalse(StudioLayoutPolicy.overflowHistory(300f))
        assertTrue(StudioLayoutPolicy.overflowHistory(300f,1.5f))
    }

    @Test fun narrowPanesKeepWorkspaceTabsCompact() {
        assertTrue(StudioLayoutPolicy.compactWorkspaceTabs(280f,1f))
        assertTrue(StudioLayoutPolicy.compactWorkspaceTabs(380f,1.5f))
        assertFalse(StudioLayoutPolicy.compactWorkspaceTabs(440f,1.5f))
    }

    @Test fun compactTransportPreservesSpaceOnShortScreens() {
        assertTrue(StudioLayoutPolicy.compactTransport(260f))
        assertFalse(StudioLayoutPolicy.compactTransport(360f))
        assertTrue(StudioLayoutPolicy.compactVerticalWorkspace(360f))
        assertFalse(StudioLayoutPolicy.compactVerticalWorkspace(720f))
    }

    @Test fun invalidWidthsUseSafeCompactControls() {
        assertTrue(StudioLayoutPolicy.compactToolbar(Float.NaN))
        assertTrue(StudioLayoutPolicy.compactTransport(Float.NaN))
        assertTrue(StudioLayoutPolicy.compactWorkspaceTabs(Float.NaN,1f))
    }
}
