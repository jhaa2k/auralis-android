package com.vexo.studio

import android.app.UiAutomation
import android.graphics.Color
import androidx.compose.ui.geometry.Rect
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import kotlin.math.roundToInt

/** Sample an inset patch above the center of the canvas, away from moving center artwork. */
internal fun UiAutomation.previewPatch(bounds: Rect): Float {
    val frame = requireNotNull(takeScreenshot())
    try {
        val x = (bounds.left + bounds.width * .19f).roundToInt()
        val y = (bounds.top + bounds.height * .23f).roundToInt()
        require(x in 4 until frame.width - 4 && y in 4 until frame.height - 4)
        var value = 0f
        for (dy in -3..3) for (dx in -3..3) {
            val pixel = frame.getPixel(x + dx, y + dy)
            value += (Color.red(pixel) + Color.green(pixel) + Color.blue(pixel)) / 3f
        }
        return value / 49f
    } finally {
        frame.recycle()
    }
}

internal fun assertPreviewStayedBright(before: Float, after: Float) {
    assertTrue("The baseline should sample painted canvas, not a black letterbox: $before", before > 10f)
    assertEquals("The overlay must not dim the visible canvas", before, after, 4f)
}
