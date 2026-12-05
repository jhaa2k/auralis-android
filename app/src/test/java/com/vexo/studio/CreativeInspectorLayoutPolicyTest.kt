package com.vexo.studio

import com.vexo.studio.model.AnchorMode
import com.vexo.studio.ui.components.CreativeInspectorLayoutPolicy
import org.junit.Assert.assertEquals
import org.junit.Test

class CreativeInspectorLayoutPolicyTest {
    @Test fun adaptsTileCountToPhonePaneAndFontScale() {
        assertEquals(1, CreativeInspectorLayoutPolicy.columns(210f, 1f))
        assertEquals(2, CreativeInspectorLayoutPolicy.columns(270f, 1f))
        assertEquals(3, CreativeInspectorLayoutPolicy.columns(420f, 1f))
        assertEquals(1, CreativeInspectorLayoutPolicy.columns(270f, 1.5f))
        assertEquals(1, CreativeInspectorLayoutPolicy.columns(Float.NaN, 1f))
    }

    @Test fun packsFeaturedAndCompactRowsWithoutDroppingOrReorderingTiles() {
        val tiles = listOf("Transform", "3D", "Audio", "Timing", "Keyframes", "Mask")
        val isFeatured: (String) -> Boolean = { it == "Transform" }
        assertEquals(listOf(tiles.take(1), tiles.subList(1, 4), tiles.drop(4)),
            CreativeInspectorLayoutPolicy.rows(tiles, 3, isFeatured))
        assertEquals(listOf(tiles.take(1), tiles.subList(1, 3), tiles.subList(3, 5), tiles.takeLast(1)),
            CreativeInspectorLayoutPolicy.rows(tiles, 2, isFeatured))
        assertEquals(tiles.map { listOf(it) }, CreativeInspectorLayoutPolicy.rows(tiles, 1, isFeatured))
        assertEquals(listOf(listOf("Mask"), listOf("Transform"), listOf("3D")),
            CreativeInspectorLayoutPolicy.rows(listOf("Mask", "Transform", "3D"), 3, isFeatured))
        assertEquals(emptyList<List<String>>(), CreativeInspectorLayoutPolicy.rows(emptyList(), 3, isFeatured))
    }

    @Test fun bentoSpansAreStableAndFitOneTwoOrThreeColumns() {
        val titles = listOf("Transform", "3D", "Audio", "Tools", "Timing", "Keyframes", "Fill")
        fun rows(columns: Int) = CreativeInspectorLayoutPolicy.spannedRows(titles, columns) { title, slots ->
            when {
                title == "Transform" -> slots
                slots == 3 && title in setOf("3D", "Keyframes") -> 2
                else -> 1
            }
        }
        assertEquals(listOf(listOf(3), listOf(2, 1), listOf(1, 1), listOf(2, 1)),
            rows(3).map { row -> row.map { it.span } })
        assertEquals(listOf(listOf(2), listOf(1, 1), listOf(1, 1), listOf(1, 1)),
            rows(2).map { row -> row.map { it.span } })
        for (columns in 1..3) {
            val packed = rows(columns)
            assertEquals(titles, packed.flatten().map { it.item })
            org.junit.Assert.assertTrue(packed.all { row -> row.sumOf { it.span } <= columns })
            assertEquals(packed, rows(columns))
        }
    }

    @Test fun pixelNudgesStaySequentialAtCommonExportSizes() {
        for (size in listOf(648, 1080, 1920, 2160, 3840)) {
            val axis = CreativeInspectorLayoutPolicy.axis(size, AnchorMode.UNSET)
            var stored = axis.toStored(10)
            for (pixel in 11..20) {
                stored = axis.nudge(stored, 1)
                assertEquals(pixel, axis.display(stored))
            }
            for (pixel in 19 downTo 10) {
                stored = axis.nudge(stored, -1)
                assertEquals(pixel, axis.display(stored))
            }
        }
    }

    @Test fun displayAndExactInputRespectTheExistingAnchor() {
        val left = CreativeInspectorLayoutPolicy.axis(1920, AnchorMode.START)
        val right = CreativeInspectorLayoutPolicy.axis(1920, AnchorMode.END)
        assertEquals(0, left.display(.5f))
        assertEquals(1920, right.display(.5f))
        assertEquals(.5f, left.toStored(0), 0f)
        assertEquals(.5f, right.toStored(1920), 0f)
        assertEquals(-1f, left.nudge(-1f, -1), 0f)
        assertEquals(2f, right.nudge(2f, 1), 0f)
    }
}
