package com.prepbuddy.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ShellTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun opensHomeAndSwitchesAllFiveTabs() {
        compose.onNodeWithText("Prep Buddy").assertIsDisplayed()
        listOf("Home", "Subjects", "Tasks", "Revise", "Timer", "Home").forEachIndexed { i, name ->
            val tab = compose.onNode(hasText(name) and hasClickAction())
            if (i > 0) tab.performClick()
            tab.assertIsSelected()
            compose.onNode(hasText(name) and !hasClickAction()).assertIsDisplayed()
            compose.onNodeWithText("This screen is a placeholder.").assertIsDisplayed()
        }
    }
}
