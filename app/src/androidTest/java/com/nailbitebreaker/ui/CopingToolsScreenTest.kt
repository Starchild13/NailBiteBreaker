package com.nailbitebreaker.ui

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.nailbitebreaker.MainActivity
import org.junit.Rule
import org.junit.Test

class CopingToolsScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun copingToolsTab_navigatesAndDisplaysTools() {
        // Click the Tools tab in the navigation bar
        composeTestRule.onNodeWithText("Tools").performClick()

        // Verify header in Coping Tools screen
        composeTestRule.onNodeWithText("Coping Tools").assertExists()

        // Verify non-game coping tools exist on the screen
        composeTestRule.onNodeWithText("Box Breathing").assertExists()
        composeTestRule.onNodeWithText("AI Support Friend").assertExists()
        composeTestRule.onNodeWithText("Affirmation Mirror").assertExists()

        // Click the Games tab in the navigation bar
        composeTestRule.onNodeWithText("Games").performClick()

        // Verify header in Games screen
        composeTestRule.onNodeWithText("Games").assertExists()

        // Verify games exist on the screen
        composeTestRule.onNodeWithText("Reaction Tap").assertExists()
        composeTestRule.onNodeWithText("Pattern Memory").assertExists()
        composeTestRule.onNodeWithText("Camera Tapping").assertExists()
    }
}
