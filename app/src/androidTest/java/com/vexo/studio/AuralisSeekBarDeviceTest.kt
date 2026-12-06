package com.vexo.studio

import android.Manifest
import android.os.Build
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.dp
import androidx.media3.common.util.UnstableApi
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.vexo.studio.model.AppSettings
import com.vexo.studio.ui.components.AuralisSeekBar
import com.vexo.studio.ui.theme.VexoTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@UnstableApi
@RunWith(AndroidJUnit4::class)
class AuralisSeekBarDeviceTest {
    @get:Rule val compose = createEmptyComposeRule()

    @Test fun thinTimelineHasFullTouchTargetAndCommitsTapDragAndAccessibleSeek() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        if (Build.VERSION.SDK_INT >= 33) {
            instrumentation.uiAutomation.grantRuntimePermission(
                instrumentation.targetContext.packageName, Manifest.permission.POST_NOTIFICATIONS,
            )
        }
        val seeks = mutableListOf<Long>()
        val duration = mutableLongStateOf(10_000L)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                activity.setContent {
                    VexoTheme(AppSettings()) {
                        var position by remember { mutableLongStateOf(0L) }
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            AuralisSeekBar(position, duration.longValue, {
                                seeks.add(it)
                                position = it
                            }, modifier = Modifier.width(240.dp).testTag("seek_under_test"))
                        }
                    }
                }
            }

            val bar = compose.onNodeWithTag("seek_under_test").assertHeightIsAtLeast(48.dp)
            // Above the visible center line; the full row should still accept a tap.
            bar.performTouchInput { click(center.copy(y = height * .2f)) }
            compose.runOnIdle {
                assertEquals(1, seeks.size)
                assertTrue("Center tap was not a midpoint seek: $seeks", seeks.single() in 4_900L..5_100L)
            }

            bar.performTouchInput {
                swipe(center, center.copy(x = width * .85f), durationMillis = 450)
            }
            compose.runOnIdle {
                assertEquals("Drag should commit exactly once", 2, seeks.size)
                assertTrue("Drag did not reach the latter part of the track: $seeks", seeks.last() in 8_000L..9_500L)
            }

            bar.performSemanticsAction(SemanticsActions.SetProgress) { assertTrue(it(.25f)) }
            compose.runOnIdle {
                assertEquals(listOf(2_500L), seeks.drop(2))
                duration.longValue = 0L
            }
            bar.assertIsNotEnabled()
        }
    }
}
