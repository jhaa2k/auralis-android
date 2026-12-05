package com.vexo.studio

import com.vexo.studio.ui.screens.LibraryWorkspaceGrid
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LibraryWorkspaceGridTest {
    @Test fun presetsScaleWithMeasuredPaneWithoutCrampingNarrowInspects() {
        assertEquals(1, LibraryWorkspaceGrid.savedPresetColumns(230f))
        assertEquals(2, LibraryWorkspaceGrid.savedPresetColumns(385f))
        assertEquals(3, LibraryWorkspaceGrid.savedPresetColumns(566f))
        assertEquals(4, LibraryWorkspaceGrid.savedPresetColumns(800f))
        assertEquals(1, LibraryWorkspaceGrid.savedPresetColumns(Float.POSITIVE_INFINITY))
    }

    @Test fun settingsReflowWhenSystemTextSizeIncreases() {
        assertEquals(1, LibraryWorkspaceGrid.settingsColumns(250f, 1f))
        assertEquals(2, LibraryWorkspaceGrid.settingsColumns(375f, 1f))
        assertEquals(1, LibraryWorkspaceGrid.settingsColumns(375f, 1.5f))
        assertEquals(3, LibraryWorkspaceGrid.settingsColumns(680f, 1f))
        assertEquals(2, LibraryWorkspaceGrid.settingsColumns(680f, 1.2f))
    }

    @Test fun featuredSettingsStayWideWithoutExceedingColumnsOrLosingCards() {
        val items = listOf("appearance", "wallpaper", "editor", "audio", "diagnostics", "about")
        val featured: (String) -> Boolean = { it == "appearance" || it == "editor" }
        for (columns in 1..3) {
            val rows = LibraryWorkspaceGrid.settingsRows(items, columns, featured)
            assertEquals(items, rows.flatten())
            assertTrue(rows.all { row -> row.sumOf { LibraryWorkspaceGrid.settingsSpan(columns, featured(it)) } <= columns })
        }
        assertEquals(listOf(items.take(2), items.drop(2).take(2), items.takeLast(2)),
            LibraryWorkspaceGrid.settingsRows(items, 3, featured))
    }
}
