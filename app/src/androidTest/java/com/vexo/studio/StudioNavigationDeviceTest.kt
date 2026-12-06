package com.vexo.studio

import android.Manifest
import android.content.pm.ActivityInfo
import android.os.Build
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.lifecycle.ViewModelProvider
import androidx.media3.common.util.UnstableApi
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.vexo.studio.model.LayerType
import com.vexo.studio.ui.StudioViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@UnstableApi
@RunWith(AndroidJUnit4::class)
class StudioNavigationDeviceTest {
    @get:Rule val compose = createEmptyComposeRule()
    private fun caption(text: String) = hasText(text, ignoreCase = true)
    private fun command(label: String) = compose.onNode(hasContentDescription(label) and hasClickAction())
    private fun await(matcher: SemanticsMatcher) {
        compose.waitUntil(30_000) { runCatching { compose.onNode(matcher).assertIsDisplayed() }.isSuccess }
    }
    @Test fun realCanvasDeskEditsLayersAndSwitchesLooks() {
        val inst = InstrumentationRegistry.getInstrumentation()
        if (Build.VERSION.SDK_INT >= 33) {
            inst.uiAutomation.grantRuntimePermission(inst.targetContext.packageName, Manifest.permission.POST_NOTIFICATIONS)
        }
        ActivityScenario.launch(MainActivity::class.java).use { activity ->
            await(hasTestTag("auralis_stage"))
            compose.onNodeWithTag("auralis_tool_layers").assertIsSelected()
            command("Add layer").performClick()
            await(caption("Shape"))
            compose.onNode(caption("Shape") and hasClickAction()).performClick()
            await(hasTestTag("auralis_inspector"))
            compose.waitForIdle()
            inst.uiAutomation.takeScreenshot()?.let { bitmap ->
                try {
                    inst.targetContext.openFileOutput("auralis-canvas-preview.png", android.content.Context.MODE_PRIVATE).use {
                        bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it)
                    }
                } finally { bitmap.recycle() }
            }
            compose.onNodeWithTag("auralis_tool_adjust").assertIsSelected()
            activity.onActivity { assertEquals(LayerType.SHAPE, ViewModelProvider(it)[StudioViewModel::class.java].currentSelectedLayer()?.type) }
            compose.onNode(hasContentDescription("Decrease Opacity")).performScrollTo().performClick()
            activity.onActivity {
                val layer = ViewModelProvider(it)[StudioViewModel::class.java].currentSelectedLayer()
                assertEquals(.99f, requireNotNull(layer).common.opacity, .0001f)
            }
            compose.onNodeWithTag("auralis_tool_looks").performClick()
            await(hasTestTag("auralis_looks"))
            await(caption("Lithograph"))
            val canvasBefore = compose.onNodeWithTag("auralis_stage").fetchSemanticsNode().boundsInWindow
            val surfaceBefore = activity.previewSurfaceOnScreen().second
            val brightnessBefore = inst.uiAutomation.previewPatch(surfaceBefore)
            compose.onNode(caption("Lithograph") and hasClickAction()).performClick()
            await(caption("Apply look"))
            compose.onNodeWithTag("auralis_preset_overlay").assertIsDisplayed()
            compose.onNodeWithTag("auralis_looks").assertExists()
            assertPreviewStayedBright(brightnessBefore, inst.uiAutomation.previewPatch(surfaceBefore))
            compose.onNode(caption("Cancel") and hasClickAction()).performClick()
            compose.onNodeWithTag("auralis_preset_overlay").assertDoesNotExist()
            assertEquals(canvasBefore, compose.onNodeWithTag("auralis_stage").fetchSemanticsNode().boundsInWindow)
            await(caption("Reference"))
            compose.onNode(caption("Reference") and hasClickAction()).performClick()
            val reference = caption("Signal Room Reference") and hasClickAction()
            await(reference)
            compose.onNode(reference).performClick()
            await(caption("Apply look"))
            compose.onNode(caption("Cancel") and hasClickAction()).performClick()
            compose.onNodeWithTag("auralis_tool_sound").performClick()
            await(hasTestTag("auralis_sound"))
            command("Fullscreen").performClick()
            await(hasContentDescription("Exit fullscreen"))
            command("Exit fullscreen").performClick()
            await(hasTestTag("auralis_stage"))
            compose.onNodeWithTag("auralis_output").performClick()
            compose.onNode(caption("Render MP4")).performScrollTo().assertIsDisplayed()
        }
    }

    @Test fun dockSwitchingKeepsTheSameNativePreviewInPortraitAndLandscape() {
        val inst = InstrumentationRegistry.getInstrumentation()
        if (Build.VERSION.SDK_INT >= 33) {
            inst.uiAutomation.grantRuntimePermission(inst.targetContext.packageName, Manifest.permission.POST_NOTIFICATIONS)
        }
        ActivityScenario.launch(MainActivity::class.java).use { activity ->
            await(hasTestTag("auralis_stage"))
            fun switchTools() {
                compose.waitUntil(30_000) { runCatching { activity.previewSurfaceOnScreen() }.isSuccess }
                val initialStage = compose.onNodeWithTag("auralis_stage").fetchSemanticsNode().boundsInWindow
                val (initialView, initialSurface) = activity.previewSurfaceOnScreen()
                for ((tool, panel) in listOf("adjust" to "auralis_inspector", "looks" to "auralis_looks",
                    "sound" to "auralis_sound", "layers" to "auralis_layers")) {
                    compose.onNodeWithTag("auralis_tool_$tool").performClick().assertIsSelected()
                    await(hasTestTag(panel))
                    val (view, surface) = activity.previewSurfaceOnScreen()
                    assertSame("Switching to $tool must not recreate the preview", initialView, view)
                    assertEquals("GL surface when selecting $tool", initialSurface, surface)
                    assertEquals("Stage when selecting $tool", initialStage,
                        compose.onNodeWithTag("auralis_stage").fetchSemanticsNode().boundsInWindow)
                }
            }
            switchTools()
            activity.onActivity { it.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE }
            await(hasTestTag("auralis_split"))
            switchTools()
        }
    }
}
