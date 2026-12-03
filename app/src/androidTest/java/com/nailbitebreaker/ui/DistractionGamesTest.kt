package com.nailbitebreaker.ui

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.nailbitebreaker.MainActivity
import org.junit.Rule
import org.junit.Test

class DistractionGamesTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun boxBreathing_navigationAndInteraction() {
        composeTestRule.onNodeWithText("Strategies").performScrollTo().performClick()
        composeTestRule.onNodeWithText("Box Breathing").performScrollTo().performClick()
        composeTestRule.onNodeWithText("Box Breathing").assertExists()
    }

    @Test
    fun fingerTapping_navigationAndInteraction() {
        composeTestRule.onNodeWithText("Camera Tapping").performScrollTo().performClick()
        composeTestRule.onNodeWithText("Finger Tapping Exercise").assertExists()
    }

    @Test
    fun reactionGame_navigationAndInteraction() {
        composeTestRule.onNodeWithText("Reaction Tap").performScrollTo().performClick()
        composeTestRule.onNodeWithText("Reaction Speed Test").assertExists()
    }

    @Test
    fun patternGame_navigationAndInteraction() {
        composeTestRule.onNodeWithText("Pattern Memory").performScrollTo().performClick()
        composeTestRule.onNodeWithText("Pattern Memory").assertExists()
    }
}
