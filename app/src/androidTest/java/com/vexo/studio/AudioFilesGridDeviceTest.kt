package com.vexo.studio

import android.Manifest
import android.os.Build
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.hasClickAction
import androidx.lifecycle.ViewModelProvider
import androidx.media3.common.util.UnstableApi
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.vexo.studio.ui.StudioViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@UnstableApi
@RunWith(AndroidJUnit4::class)
class AudioFilesGridDeviceTest {
    @get:Rule val compose = createEmptyComposeRule()

    @Test fun audioWorkspaceOptionsAndDedicatedProjectSaveRemainFunctional() {
        val inst = InstrumentationRegistry.getInstrumentation()
        if (Build.VERSION.SDK_INT >= 33) {
            inst.uiAutomation.grantRuntimePermission(inst.targetContext.packageName, Manifest.permission.POST_NOTIFICATIONS)
        }
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            fun showTag(tag: String) = compose.waitUntil(30_000) {
                runCatching { compose.onNodeWithTag(tag).assertIsDisplayed() }.isSuccess
            }
            lateinit var vm: StudioViewModel
            var draftId: String? = null
            try {
                showTag("auralis_stage")
                val canvasBounds = compose.onNodeWithTag("auralis_stage").fetchSemanticsNode().boundsInWindow
                scenario.onActivity {
                    vm = ViewModelProvider(it)[StudioViewModel::class.java]
                    vm.createNewProject("Workspace card test")
                    vm.resolveProjectSwitch(save = false, discard = true)
                    draftId = vm.uiState.value.project.id
                    assertTrue(vm.uiState.value.unsaved)
                    assertTrue(vm.uiState.value.statusBanner?.contains("Unsaved draft") == true)
                }
                showTag("auralis_status")
                assertEquals("Status messages must not squeeze the canvas", canvasBounds,
                    compose.onNodeWithTag("auralis_stage").fetchSemanticsNode().boundsInWindow)
                compose.onNode(hasContentDescription("Studio menu") and hasClickAction()).assertIsDisplayed().performClick()
                val library = compose.onNode(hasText("Project library", ignoreCase = true) and hasClickAction())
                compose.waitUntil(15_000) { runCatching { library.assertIsDisplayed() }.isSuccess }
                library.performClick()
                compose.waitUntil(15_000) {
                    runCatching { compose.onNode(hasText("Save current project", ignoreCase = true) and hasClickAction()).assertIsDisplayed() }.isSuccess
                }
                compose.onNode(hasText("Save current project", ignoreCase = true) and hasClickAction()).performClick()
                compose.waitUntil(10_000) {
                    vm.uiState.value.let { !it.unsaved && it.projects.any { p -> p.id == draftId } }
                }
                compose.onNode(hasContentDescription("Close panel")).performClick()
                compose.onNodeWithTag("auralis_tool_sound").performClick()
                showTag("auralis_sound")
                compose.onNode(hasText("FX and EQ", ignoreCase = true) and hasClickAction()).performClick()
                compose.waitUntil(15_000) {
                    runCatching { compose.onNode(hasText("Sound Studio", ignoreCase = true)).assertIsDisplayed() }.isSuccess
                }
            } finally {
                draftId?.let { id -> scenario.onActivity { vm.deleteProject(id) } }
            }
        }
    }
}
