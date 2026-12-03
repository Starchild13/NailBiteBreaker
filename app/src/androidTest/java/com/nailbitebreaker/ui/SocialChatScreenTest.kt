package com.nailbitebreaker.ui

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.nailbitebreaker.MainActivity
import org.junit.Rule
import org.junit.Test

class SocialChatScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun socialChatScreen_navigationAndInteraction() {
        // Navigate to Social Support from Home screen grid items (under Strategies tab)
        composeTestRule.onNodeWithText("Strategies").performScrollTo().performClick()
        composeTestRule.onNodeWithText("AI Support Friend").performScrollTo().performClick()

        // Verify Social Support header
        composeTestRule.onNodeWithText("Supportive Friend").assertExists()
    }
}
