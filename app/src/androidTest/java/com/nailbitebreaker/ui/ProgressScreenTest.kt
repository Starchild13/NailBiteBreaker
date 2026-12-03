package com.nailbitebreaker.ui

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.nailbitebreaker.MainActivity
import org.junit.Rule
import org.junit.Test

class ProgressScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun progressScreen_navigationAndDisplay() {
        // Navigate to Progress tab via bottom nav
        composeTestRule.onNodeWithText("Progress").performClick()

        // Verify Progress screen elements
        composeTestRule.onNodeWithText("Habit Dashboard").assertExists()
    }
}
