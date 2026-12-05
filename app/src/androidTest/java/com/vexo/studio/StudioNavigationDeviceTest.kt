package com.vexo.studio

import android.Manifest
import android.os.Build
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.media3.common.util.UnstableApi
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@UnstableApi
@RunWith(AndroidJUnit4::class)
class StudioNavigationDeviceTest {
    @get:Rule val compose = createEmptyComposeRule()

    private fun caption(text: String) = hasText(text, ignoreCase = true)
    private fun description(label: String) = hasContentDescription(label, ignoreCase = true)
    private fun command(label: String) = compose.onNode(description(label) and hasClickAction())

    private fun awaitVisible(matcher: SemanticsMatcher) {
        compose.waitUntil(timeoutMillis = 30_000) {
            try {
                compose.onNode(matcher).assertIsDisplayed()
                true
            } catch (_: AssertionError) {
                false
            }
        }
    }

    @Test fun realActivityNavigationAndFullscreenControls() {
        val inst = InstrumentationRegistry.getInstrumentation()
        if (Build.VERSION.SDK_INT >= 33) {
            inst.uiAutomation.grantRuntimePermission(inst.targetContext.packageName, Manifest.permission.POST_NOTIFICATIONS)
        }
        ActivityScenario.launch(MainActivity::class.java).use {
            var stage = "Initial Layers pane"
            try {
                awaitVisible(caption("Timeline"))
                val layers = compose.onNodeWithTag("navigation_Studio_Layers")
                val properties = compose.onNodeWithTag("navigation_Studio_Properties")
                layers.assertIsDisplayed().assertIsSelected()

                stage = "Touch Properties"
                properties.assertIsDisplayed().assertHasClickAction().performTouchInput { click(center) }
                awaitVisible(hasTestTag("property_target_layer"))
                properties.assertIsSelected()
                compose.onNode(caption("Timeline")).assertDoesNotExist()

                stage = "Activate Layers through Compose semantics"
                layers.assertIsDisplayed().assertHasClickAction().performClick()
                awaitVisible(caption("Timeline"))
                layers.assertIsSelected()

                stage = "Open Presets workspace and the built-in pop-up"
                val presets = compose.onNodeWithTag("navigation_Studio_Presets")
                presets.assertIsDisplayed().performTouchInput { click(center) }
                awaitVisible(caption("Preset Studio"))
                compose.onNodeWithTag("default_presets_picker").assertDoesNotExist()
                compose.onNodeWithTag("open_default_presets").assertIsDisplayed().performClick()
                awaitVisible(hasTestTag("default_preset_grid"))
                awaitVisible(caption("Sea Glass"))
                val collection = compose.onNodeWithTag("toggle_preset_collection")
                collection.performClick()
                awaitVisible(caption("70 of 70 designs"))
                collection.performClick()
                awaitVisible(caption("Sea Glass"))

                stage = "Preview a built-in design and return to My Presets"
                compose.onNodeWithTag("featured_default_preset").assertIsDisplayed().performClick()
                awaitVisible(hasTestTag("default_preset_preview"))
                compose.onNodeWithTag("back_to_default_preset_grid").performClick()
                awaitVisible(hasTestTag("default_preset_grid"))
                compose.onNodeWithTag("dismiss_default_presets").performClick()
                compose.onNodeWithTag("default_presets_picker").assertDoesNotExist()
                awaitVisible(caption("Preset Studio"))
                compose.onNode(caption("My Presets"), useUnmergedTree = true).assertExists()
                layers.performClick()
                awaitVisible(caption("Timeline"))

                stage = "Open Settings from Studio menu"
                command("Studio menu").performClick()
                compose.onNode(caption("Settings") and hasClickAction()).performClick()
                awaitVisible(caption("Creator profile"))

                stage = "Change Appearance grid gradient"
                compose.onNodeWithTag("appearance_category").performScrollTo().performClick()
                compose.onNodeWithTag("appearance_grid_gradient").performScrollTo().performClick()
                val tileGradient = compose.onNode(caption("Tile gradient") and hasClickAction())
                tileGradient.performScrollTo().assertIsOn().performClick()
                compose.waitUntil(10_000) {
                    runCatching { tileGradient.assertIsOff() }.isSuccess
                }
                compose.onNode(caption("Reset grid gradient") and hasClickAction()).performScrollTo().performClick()
                compose.waitUntil(10_000) {
                    runCatching { tileGradient.assertIsOn() }.isSuccess
                }

                stage = "Open the Files, Audio, and Export grids"
                compose.onNodeWithTag("navigation_Projects").performClick()
                awaitVisible(caption("New project"))
                compose.onNodeWithTag("navigation_Audio").performClick()
                awaitVisible(caption("Import audio"))
                compose.onNodeWithTag("navigation_Export").performClick()
                awaitVisible(caption("Output summary"))
                compose.onNodeWithTag("navigation_Studio").performClick()
                awaitVisible(caption("Timeline"))

                stage = "Fullscreen enter, rotate control, and exit"
                command("Fullscreen").performClick()
                awaitVisible(description("Rotate fullscreen manually"))
                command("Exit fullscreen").performClick()
                awaitVisible(caption("Timeline"))
                layers.assertIsDisplayed()
                properties.assertIsDisplayed()
            } catch (failure: Throwable) {
                val tree = runCatching {
                    compose.onAllNodes(isRoot(), useUnmergedTree = true).printToString(maxDepth = 7).take(8_000)
                }.getOrElse { "Semantics unavailable: ${it.message}" }
                throw AssertionError("$stage: ${failure.message}\n$tree").apply { initCause(failure) }
            }
        }
    }
}
