package com.auralis.app

import android.Manifest
import android.content.ComponentName
import android.os.Build
import android.os.ParcelFileDescriptor
import android.os.SystemClock
import android.view.accessibility.AccessibilityNodeInfo
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.common.util.concurrent.ListenableFuture
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class AuralisStudioTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun opensArtworkQueueLibraryAndFullscreenVisuals() {
        compose.onNodeWithTag("classic_artwork").assertIsDisplayed()
        compose.onNodeWithTag("classic_listen").performScrollToNode(hasText("Up next"))
        compose.onNodeWithText("Up next").performClick()
        compose.onNodeWithTag("classic_queue").assertIsDisplayed()
        compose.onNodeWithTag("classic_library_tab").performClick()
        compose.onNodeWithTag("classic_library").assertIsDisplayed()
        compose.onNodeWithTag("classic_visuals_tab").performClick()
        compose.onNodeWithTag("visual_stage").assertIsDisplayed()
        compose.onNodeWithContentDescription("Open fullscreen").performClick()
        compose.onNodeWithContentDescription("Exit fullscreen").assertIsDisplayed().performClick()
        compose.onNodeWithTag("classic_visuals").performScrollToNode(hasText("Neon Bars"))
        compose.onNodeWithText("Neon Bars").assertIsDisplayed().performClick()
    }
}

/** The reported crash occurred when both MediaSession services were alive, not on standalone launch. */
@UnstableApi
@RunWith(AndroidJUnit4::class)
class ClassicEntryDeviceTest {
    @Test fun entersClassicFromStudioWithBothPlaybackSessionsAlive() {
        val inst = InstrumentationRegistry.getInstrumentation()
        val context = inst.targetContext
        if (Build.VERSION.SDK_INT >= 33) inst.uiAutomation.grantRuntimePermission(context.packageName, Manifest.permission.POST_NOTIFICATIONS)
        fun connect(service: Class<*>): ListenableFuture<MediaController> {
            lateinit var result: ListenableFuture<MediaController>
            inst.runOnMainSync {
                result = MediaController.Builder(context, SessionToken(context, ComponentName(context, service))).buildAsync()
            }
            return result
        }
        val future = connect(com.vexo.studio.playback.VexoPlaybackService::class.java)
        try {
            assertTrue("Studio must have a live session before entering Classic", future.get(15, TimeUnit.SECONDS) != null)
            ActivityScenario.launch(com.vexo.studio.MainActivity::class.java).use {
                await("Studio menu") { act(node("Studio menu")) }
                await("Classic Auralis player") { act(node("Classic Auralis player")) }
                await("Classic player opens") { node("Back to Studio") != null }
                await("Classic media connection finishes") { node("Connecting to playback…") == null && node("Can’t connect to playback.") == null }
                val classic = connect(com.auralis.app.player.PlaybackService::class.java)
                try {
                    assertTrue("Classic must connect while Studio is still active", classic.get(15, TimeUnit.SECONDS) != null)
                } finally { inst.runOnMainSync { MediaController.releaseFuture(classic) } }
                // Keep best-effort visual evidence where Gradle APK cleanup cannot remove it.
                runCatching {
                    val output = inst.uiAutomation.executeShellCommand("screencap -p /sdcard/auralis-classic-preview.png")
                    ParcelFileDescriptor.AutoCloseInputStream(output).use { stream ->
                        val buffer = ByteArray(512)
                        while (stream.read(buffer) != -1) Unit
                    }
                }
                await("Back to Studio") { act(node("Back to Studio")) }
                await("Returns to Studio root") { node("Studio menu") != null }
            }
        } finally { inst.runOnMainSync { MediaController.releaseFuture(future) } }
    }

    private fun node(label: String): AccessibilityNodeInfo? {
        val root = InstrumentationRegistry.getInstrumentation().uiAutomation.rootInActiveWindow
        fun find(node: AccessibilityNodeInfo?): AccessibilityNodeInfo? {
            node ?: return null
            if (node.isVisibleToUser && (node.text?.toString() == label || node.contentDescription?.toString() == label)) return node
            for (index in 0 until node.childCount) find(node.getChild(index))?.let { return it }
            return null
        }
        return find(root)
    }

    private fun act(start: AccessibilityNodeInfo?): Boolean {
        var current = start
        while (current != null) {
            if (current.isClickable) return current.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            current = current.parent
        }
        return false
    }

    private fun await(description: String, condition: () -> Boolean) {
        val deadline = SystemClock.elapsedRealtime() + 25_000
        while (SystemClock.elapsedRealtime() < deadline) {
            if (condition()) return
            SystemClock.sleep(120)
        }
        error("Timed out: $description")
    }
}
