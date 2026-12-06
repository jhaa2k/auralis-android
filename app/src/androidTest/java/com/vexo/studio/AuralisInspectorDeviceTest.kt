package com.vexo.studio

import android.Manifest
import android.os.Build
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.ViewModelProvider
import androidx.media3.common.util.UnstableApi
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.vexo.studio.ui.StudioViewModel
import com.vexo.studio.model.LayerConfig
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@UnstableApi
@RunWith(AndroidJUnit4::class)
class AuralisInspectorDeviceTest {
    @get:Rule val compose = createEmptyComposeRule()

    @Test fun chapterControlsReachRealLayerAndSourceParameters() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        if (Build.VERSION.SDK_INT >= 33) {
            instrumentation.uiAutomation.grantRuntimePermission(instrumentation.targetContext.packageName, Manifest.permission.POST_NOTIFICATIONS)
        }
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            fun await(matcher: SemanticsMatcher) {
                compose.waitUntil(15_000) { runCatching { compose.onNode(matcher).assertExists() }.isSuccess }
            }
            val chapters = hasTestTag("auralis_inspector_chapters")
            val detail = hasTestTag("auralis_inspector_detail")
            fun clickInScroll(text: String) {
                val matcher = hasText(text, ignoreCase = true) and hasClickAction()
                await(matcher)
                compose.onNode(matcher).performScrollTo().performClick()
            }

            await(hasTestTag("auralis_stage"))
            compose.onNode(hasContentDescription("Add layer") and hasClickAction()).performClick()
            clickInScroll("Shape")
            await(hasTestTag("auralis_inspector"))
            // Set a bright, solid background so this assertion measures dimming, not a
            // moving visualizer or a screenshot captured before GL draws the new scene.
            scenario.onActivity {
                val vm = ViewModelProvider(it)[StudioViewModel::class.java]
                vm.setCanvasBackground(vm.uiState.value.project.canvas.copy(
                    backgroundColorArgb = 0xFF507090.toInt(), backgroundOpacity = 1f,
                    backgroundGradientEnabled = false,
                ))
            }
            lateinit var stage: Rect
            compose.waitUntil(15_000) {
                runCatching {
                    stage = scenario.previewSurfaceOnScreen().second
                    instrumentation.uiAutomation.previewPatch(stage) > 90f
                }.getOrDefault(false)
            }
            val before = instrumentation.uiAutomation.previewPatch(stage)
            clickInScroll("All controls")
            await(chapters)
            compose.onNodeWithTag("auralis_floating_panel").assertIsDisplayed()
            assertPreviewStayedBright(before, instrumentation.uiAutomation.previewPatch(stage))
            clickInScroll("Placement and blend")
            await(detail)

            var original = 0f
            scenario.onActivity {
                original = requireNotNull(ViewModelProvider(it)[StudioViewModel::class.java].currentSelectedLayer()).common.opacity
            }
            val opacityDecrease = hasContentDescription("Decrease Opacity", ignoreCase = true)
            await(opacityDecrease)
            compose.onNode(opacityDecrease).performScrollTo().performClick()
            scenario.onActivity {
                val layer = requireNotNull(ViewModelProvider(it)[StudioViewModel::class.java].currentSelectedLayer())
                assertEquals(original - .01f, layer.common.opacity, .0001f)
            }
            compose.onNodeWithTag("auralis_inspector_back").performScrollTo().performClick()
            await(chapters)
            clickInScroll("Keyframes")
            await(detail)
            compose.onNode(hasText("Interpolation", ignoreCase = true)).performScrollTo().assertIsDisplayed()

            compose.onNode(hasContentDescription("Close panel") and hasClickAction()).performClick()
            compose.onNodeWithTag("auralis_tool_sound").performClick()
            await(hasTestTag("auralis_sound"))
            clickInScroll("Audio routing")
            await(chapters)
            compose.onNode(hasText("Find") and hasClickAction()).performClick()
            compose.onNodeWithTag("auralis_inspector_search").performTextInput("lower Hz")
            await(hasText("Frequency and filters") and hasClickAction())
            compose.onNode(hasText("Sampling and spectrum") and hasClickAction()).assertDoesNotExist()
        }
    }

    @Test fun documentedParticleSizeControlEditsSelectedLayer() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        if (Build.VERSION.SDK_INT >= 33) {
            instrumentation.uiAutomation.grantRuntimePermission(instrumentation.targetContext.packageName, Manifest.permission.POST_NOTIFICATIONS)
        }
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            fun clickInScroll(text: String) {
                val matcher = hasText(text, ignoreCase = true) and hasClickAction()
                compose.waitUntil(15_000) { runCatching { compose.onNode(matcher).assertExists() }.isSuccess }
                compose.onNode(matcher).performScrollTo().performClick()
            }
            compose.waitUntil(15_000) { runCatching { compose.onNodeWithTag("auralis_stage").assertExists() }.isSuccess }
            compose.onNode(hasContentDescription("Add layer") and hasClickAction()).performClick()
            clickInScroll("Particles")
            clickInScroll("All controls")
            clickInScroll("Particle size and fades")
            val increment = hasContentDescription("Increase End Size Z Factor", ignoreCase = true)
            compose.waitUntil(15_000) { runCatching { compose.onNode(increment).assertExists() }.isSuccess }

            var original = 0f
            scenario.onActivity {
                original = (ViewModelProvider(it)[StudioViewModel::class.java].currentSelectedLayer()?.config as LayerConfig.Particles).endSizeZFactor
            }
            compose.onNode(increment).performScrollTo().performClick()
            scenario.onActivity {
                val cfg = ViewModelProvider(it)[StudioViewModel::class.java].currentSelectedLayer()?.config as LayerConfig.Particles
                assertEquals(original + .01f, cfg.endSizeZFactor, .0001f)
            }
        }
    }

}
