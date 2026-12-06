package com.vexo.studio

import android.app.UiAutomation
import android.graphics.Color
import android.opengl.GLSurfaceView
import android.view.View
import android.view.ViewGroup
import androidx.test.core.app.ActivityScenario
import androidx.compose.ui.geometry.Rect
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import kotlin.math.roundToInt

/** Read the actual native render view, not the bounds of its letterbox. */
internal fun ActivityScenario<MainActivity>.previewSurfaceOnScreen(): Pair<GLSurfaceView, Rect> {
    fun find(view: View): GLSurfaceView? {
        if (view is GLSurfaceView && view.isShown && view.width > 0 && view.height > 0) return view
        if (view is ViewGroup) {
            for (i in 0 until view.childCount) find(view.getChildAt(i))?.let { return it }
        }
        return null
    }
    lateinit var result: Pair<GLSurfaceView, Rect>
    onActivity {
        val surface = checkNotNull(find(it.window.decorView)) { "No visible preview GL surface" }
        val xy = IntArray(2)
        surface.getLocationOnScreen(xy)
        result = surface to Rect(
            xy[0].toFloat(), xy[1].toFloat(),
            (xy[0] + surface.width).toFloat(), (xy[1] + surface.height).toFloat(),
        )
    }
    return result
}

/** Sample an inset patch above the center of the canvas, away from moving center artwork. */
internal fun UiAutomation.previewPatch(bounds: Rect): Float {
    val frame = requireNotNull(takeScreenshot())
    try {
        val x = (bounds.left + bounds.width * .15f).roundToInt()
        val y = (bounds.top + bounds.height * .15f).roundToInt()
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
