package com.vexo.studio

import android.Manifest
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.app.Instrumentation
import android.graphics.Rect
import android.net.Uri
import android.opengl.GLSurfaceView
import android.os.Build
import android.os.SystemClock
import android.view.InputDevice
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getAllSemanticsNodes
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.lifecycle.ViewModelProvider
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.vexo.studio.model.AspectRatioPreset
import com.vexo.studio.ui.StudioViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.sin

@OptIn(ExperimentalTestApi::class)
@UnstableApi
@RunWith(AndroidJUnit4::class)
class FullscreenPlaybackDeviceTest {
    @get:Rule val compose = createEmptyComposeRule()

    @Test fun playbackHidesOverlaysAndATapRestoresThemWithoutResizingPreview() {
        val inst = InstrumentationRegistry.getInstrumentation()
        if (Build.VERSION.SDK_INT >= 33) {
            inst.uiAutomation.grantRuntimePermission(inst.targetContext.packageName, Manifest.permission.POST_NOTIFICATIONS)
        }
        val app = inst.targetContext.applicationContext as VexoApplication
        val wav = File.createTempFile("fullscreen-preview-", ".wav", inst.targetContext.cacheDir)
        writeTone(wav)
        val canvas = compose.onNodeWithTag("fullscreen_playback_canvas")
        val controls = compose.onNodeWithTag("fullscreen_playback_overlays")
        val props = compose.onNodeWithTag("fullscreen_playback_properties")
        fun command(label: String) = compose.onNode(hasContentDescription(label) and hasClickAction())
        fun shown(node: SemanticsNodeInteraction) = runCatching { node.assertIsDisplayed() }.isSuccess
        try {
            ActivityScenario.launch(MainActivity::class.java).use { activity ->
                compose.waitUntil(30_000) { shown(command("Fullscreen")) }
                activity.onActivity {
                    it.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                    ViewModelProvider(it)[StudioViewModel::class.java].setAspectRatio(AspectRatioPreset.RATIO_16_9)
                    app.playbackController.clearQueue()
                    app.playbackController.importTracks(listOf(Uri.fromFile(wav)), playFirstImmediately = false)
                }
                compose.waitUntil(25_000) { app.playbackController.state.value.queue.isNotEmpty() }
                // Start at the ordinary landscape editor, not through its Fullscreen icon.
                compose.waitUntil(30_000) { shown(command("Fullscreen")) && shown(command("Play")) }
                lateinit var decorView: View
                val focusReady = runCatching {
                    compose.waitUntil(20_000) {
                        var focused = false
                        activity.onActivity {
                            decorView = it.window.decorView
                            focused = decorView.isAttachedToWindow && decorView.hasWindowFocus() &&
                                decorView.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
                        }
                        focused
                    }
                }
                if (focusReady.isFailure) {
                    val windows = focusSummary(inst)
                    throw AssertionError("Fullscreen window never regained focus after rotation: $windows", focusReady.exceptionOrNull())
                }
                val pausedBounds = surfaceBounds(activity)
                assertTrue(pausedBounds.width() > pausedBounds.height())
                assertTrue("Start should be outside fullscreen", fullscreenTags(inst, decorView).isEmpty())
                val clickPlay = checkNotNull(command("Play").fetchSemanticsNode().config[SemanticsActions.OnClick].action)
                // The Compose rule uses a virtual clock, including LaunchedEffect delays.
                // Drive it explicitly without waiting for Espresso idle during live playback.
                compose.mainClock.autoAdvance = false
                inst.runOnMainSync { assertTrue(clickPlay()) }
                waitFor("audio playback to start", 12_000) { app.playbackController.state.value.isPlaying }
                val playTime = compose.mainClock.currentTime
                waitFor("landscape Play to enter the immersive editor", 8_000) {
                    compose.mainClock.advanceTimeByFrame()
                    fullscreenTags(inst, decorView).containsAll(setOf(
                        "fullscreen_playback_canvas", "fullscreen_playback_overlays",
                        "fullscreen_playback_top_bar", "fullscreen_playback_transport",
                        "fullscreen_playback_properties"
                    ))
                }
                val fullscreenBounds = surfaceBounds(activity)
                assertTrue("Landscape Play should enlarge the preview", fullscreenBounds.width() > pausedBounds.width())
                compose.mainClock.advanceTimeBy(900)
                assertTrue("Fullscreen controls hid too early", "fullscreen_playback_overlays" in fullscreenTags(inst, decorView))
                val hideDeadline = playTime + 3_500
                fun hidden(): Boolean {
                    val tags = fullscreenTags(inst, decorView)
                    return tags == setOf("fullscreen_playback_canvas", "fullscreen_playback_reveal")
                }
                while (compose.mainClock.currentTime < hideDeadline && !hidden()) {
                    compose.mainClock.advanceTimeBy(96)
                }
                if (!hidden()) {
                    var window = ""
                    inst.runOnMainSync {
                        window = "focused=${decorView.hasWindowFocus()}, orientation=${decorView.resources.configuration.orientation}"
                    }
                    error("Landscape controls never hid: tags=${fullscreenTags(inst, decorView)}, $window, virtual elapsed=${compose.mainClock.currentTime - playTime}ms; ${focusSummary(inst)}")
                }
                assertTrue("Fullscreen controls hid before two seconds", compose.mainClock.currentTime - playTime >= 1_900)
                assertTrue("Audio must still be playing with controls hidden", app.playbackController.state.value.isPlaying)
                assertEquals(fullscreenBounds, surfaceBounds(activity))

                // Inject an actual screen tap without waiting for Espresso idle while
                // the OpenGL surface and playhead are continuously producing frames.
                tap(inst, fullscreenBounds.left + fullscreenBounds.width() / 4, fullscreenBounds.centerY())
                waitFor("a canvas tap to restore the Properties overlay", 5_000) {
                    compose.mainClock.advanceTimeByFrame()
                    fullscreenTags(inst, decorView).containsAll(setOf(
                        "fullscreen_playback_top_bar", "fullscreen_playback_transport", "fullscreen_playback_properties"
                    ))
                }
                assertTrue("Audio must still be playing with controls restored", app.playbackController.state.value.isPlaying)
                assertEquals(fullscreenBounds, surfaceBounds(activity))
                inst.runOnMainSync { app.playbackController.player.pause() }
                waitFor("audio to pause", 8_000) { !app.playbackController.state.value.isPlaying }
                compose.mainClock.autoAdvance = true
                controls.assertIsDisplayed()
                props.assertIsDisplayed()

                command("Exit fullscreen").performClick()
                compose.waitUntil(12_000) { shown(command("Fullscreen")) }
                canvas.assertDoesNotExist()
            }
        } finally {
            compose.mainClock.autoAdvance = true
            inst.runOnMainSync {
                app.playbackController.player.repeatMode = Player.REPEAT_MODE_OFF
                app.playbackController.clearQueue()
            }
            wav.delete()
        }
    }

    private fun waitFor(message: String, timeoutMs: Long, condition: () -> Boolean) {
        val deadline = SystemClock.uptimeMillis() + timeoutMs
        do {
            if (condition()) return
            SystemClock.sleep(50)
        } while (SystemClock.uptimeMillis() < deadline)
        error("Timed out waiting for $message")
    }

    // Read live Compose tags on the UI thread. Espresso waits for the running playhead to
    // settle, and virtual accessibility nodes can omit this transparent touch target.
    private fun fullscreenTags(inst: Instrumentation, decorView: View): Set<String> {
        fun scan(view: View, tags: MutableSet<String>) {
            if (view is ViewRootForTest) {
                view.semanticsOwner.getAllSemanticsNodes(mergingEnabled = false).forEach { node ->
                    node.config.getOrElseNullable(SemanticsProperties.TestTag) { null }
                        ?.takeIf { it.startsWith("fullscreen_playback_") }
                        ?.let(tags::add)
                }
            }
            if (view is ViewGroup) {
                for (i in 0 until view.childCount) scan(view.getChildAt(i), tags)
            }
        }
        val tags = mutableSetOf<String>()
        inst.runOnMainSync { scan(decorView, tags) }
        return tags
    }

    private fun focusSummary(inst: Instrumentation): String =
        android.os.ParcelFileDescriptor.AutoCloseInputStream(
            inst.uiAutomation.executeShellCommand("dumpsys window windows")
        ).bufferedReader().useLines { lines ->
            lines.filter { "mCurrentFocus=" in it || "mFocusedApp=" in it }
                .joinToString("; ") { it.trim() }
        }

    private fun tap(inst: Instrumentation, x: Int, y: Int) {
        val down = SystemClock.uptimeMillis()
        for (action in listOf(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP)) {
            val event = MotionEvent.obtain(down, SystemClock.uptimeMillis(), action, x.toFloat(), y.toFloat(), 0)
            try {
                event.source = InputDevice.SOURCE_TOUCHSCREEN
                assertTrue(inst.uiAutomation.injectInputEvent(event, true))
            } finally {
                event.recycle()
            }
        }
    }

    private fun surfaceBounds(activity: ActivityScenario<MainActivity>): Rect {
        fun findSurface(view: View): GLSurfaceView? {
            if (view is GLSurfaceView && view.isShown && view.width > 0) return view
            if (view is ViewGroup) {
                for (i in 0 until view.childCount) findSurface(view.getChildAt(i))?.let { return it }
            }
            return null
        }
        var bounds = Rect()
        activity.onActivity {
            val view = checkNotNull(findSurface(it.window.decorView)) { "No visible GL playback surface" }
            val xy = IntArray(2)
            view.getLocationOnScreen(xy)
            bounds = Rect(xy[0], xy[1], xy[0] + view.width, xy[1] + view.height)
        }
        return bounds
    }

    private fun writeTone(file: File) {
        val rate = 44100
        val frames = rate * 50
        val bytes = frames * 2
        val wav = ByteBuffer.allocate(44 + bytes).order(ByteOrder.LITTLE_ENDIAN)
        wav.put("RIFF".toByteArray()).putInt(36 + bytes).put("WAVEfmt ".toByteArray())
        wav.putInt(16).putShort(1).putShort(1).putInt(rate).putInt(rate * 2).putShort(2).putShort(16)
        wav.put("data".toByteArray()).putInt(bytes)
        repeat(frames) { i -> wav.putShort((sin(2.0 * PI * 220.0 * i / rate) * 5000).toInt().toShort()) }
        file.writeBytes(wav.array())
    }
}
