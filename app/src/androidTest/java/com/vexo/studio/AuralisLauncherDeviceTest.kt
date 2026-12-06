package com.vexo.studio

import android.Manifest
import android.content.Intent
import android.os.Build
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.media3.common.util.UnstableApi
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@UnstableApi
@RunWith(AndroidJUnit4::class)
class AuralisLauncherDeviceTest {
    @get:Rule val compose = createEmptyComposeRule()

    @Test fun opensStudioFromTheLauncherWithOnePlaybackService() {
        val inst = InstrumentationRegistry.getInstrumentation()
        val context = inst.targetContext
        val applicationId = context.packageName
        assertEquals("com.auralis.app", applicationId)
        val manager = context.packageManager
        val launch = requireNotNull(manager.getLaunchIntentForPackage(applicationId))
        assertEquals(MainActivity::class.java.name, launch.component?.className)
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setPackage(applicationId)
        val sessionIntent = Intent("androidx.media3.session.MediaSessionService").setPackage(applicationId)
        assertEquals(listOf(MainActivity::class.java.name),
            manager.queryIntentActivities(launcherIntent, 0).map { it.activityInfo.name })
        assertEquals(listOf("com.vexo.studio.playback.VexoPlaybackService"),
            manager.queryIntentServices(sessionIntent, 0).map { it.serviceInfo.name })
        if (Build.VERSION.SDK_INT >= 33) {
            inst.uiAutomation.grantRuntimePermission(applicationId, Manifest.permission.POST_NOTIFICATIONS)
        }
        ActivityScenario.launch<MainActivity>(launch).use {
            compose.waitUntil(30_000) {
                runCatching { compose.onNodeWithTag("auralis_stage").assertIsDisplayed() }.isSuccess
            }
            compose.onNode(hasContentDescription("Studio menu") and hasClickAction()).performClick()
            compose.waitUntil(15_000) {
                runCatching { compose.onNode(hasText("Project library", ignoreCase = true)).assertIsDisplayed() }.isSuccess
            }
            compose.onNode(hasText("Classic Auralis player", ignoreCase = true, substring = true)).assertDoesNotExist()
        }
    }
}
