package com.auralis.app

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class AuralisStudioTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun switchesLookAndMusicAndReturnsFromFullscreen() {
        val studio = compose.onNodeWithTag("studio_scroll")
        compose.onNodeWithTag("visual_stage").assertIsDisplayed()
        compose.onNodeWithContentDescription("Open fullscreen").performClick()
        compose.onNodeWithContentDescription("Exit fullscreen").assertIsDisplayed().performClick()
        studio.performScrollToNode(hasText("Neon Bars"))
        compose.onNode(hasText("Neon Bars")).assertIsDisplayed().performClick()
        studio.performScrollToNode(hasTestTag("workspace_music"))
        compose.onNodeWithTag("workspace_music").performClick()
        studio.performScrollToNode(hasTestTag("music_search"))
        compose.onNodeWithTag("music_search").assertIsDisplayed()
        studio.performScrollToNode(hasText("Music access"))
        compose.onNode(hasText("Music access")).assertIsDisplayed()
    }
}
