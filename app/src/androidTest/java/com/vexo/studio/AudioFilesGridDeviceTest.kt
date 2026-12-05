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
import androidx.compose.ui.test.performScrollToKey
import androidx.lifecycle.ViewModelProvider
import androidx.media3.common.util.UnstableApi
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.vexo.studio.ui.StudioViewModel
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
                showTag("navigation_Studio_Layers")
                scenario.onActivity {
                    vm = ViewModelProvider(it)[StudioViewModel::class.java]
                    vm.createNewProject("Workspace card test")
                    vm.resolveProjectSwitch(save = false, discard = true)
                    draftId = vm.uiState.value.project.id
                    assertTrue(vm.uiState.value.unsaved)
                }
                // Open Files through the real Studio menu rather than changing destinations in the VM.
                compose.onNode(hasContentDescription("Studio menu")).performClick()
                compose.onNode(hasText("Projects", ignoreCase = true)).performClick()
                showTag("projects_save_current")
                compose.onNodeWithTag("projects_save_current").performClick()
                compose.waitUntil(10_000) {
                    vm.uiState.value.let { !it.unsaved && it.projects.any { p -> p.id == draftId } }
                }

                compose.onNodeWithTag("navigation_Audio").performClick()
                showTag("audio_import")
                val audioGrid = compose.onNodeWithTag("audio_workspace_grid")
                audioGrid.performScrollToKey("audio-options")
                compose.onNodeWithTag("audio_play_options").assertIsDisplayed().performClick()
                audioGrid.performScrollToKey("audio-options-panel")
                compose.onNodeWithTag("audio_play_options_panel").assertIsDisplayed()
                audioGrid.performScrollToKey("audio-effects")
                compose.onNodeWithTag("audio_eq_fx").assertIsDisplayed().performClick()
                compose.waitUntil(15_000) {
                    runCatching { compose.onNode(hasText("Sound Studio", ignoreCase = true)).assertIsDisplayed() }.isSuccess
                }
            } finally {
                draftId?.let { id -> scenario.onActivity { vm.deleteProject(id) } }
            }
        }
    }
}
