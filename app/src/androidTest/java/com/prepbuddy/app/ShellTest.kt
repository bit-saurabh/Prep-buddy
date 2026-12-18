package com.prepbuddy.app

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ShellTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private fun tab(name: String) = compose.onNode(hasText(name) and hasClickAction())

    private fun assertSummary(done: Int, total: Int) {
        awaitText("$done / $total done")
        val range = compose.onNodeWithTag("summary-progress", useUnmergedTree = true)
            .fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo]
        org.junit.Assert.assertEquals(done.toFloat() / total, range.current, 0.0001f)
    }

    private fun reveal(title: String) {
        compose.onNodeWithTag("study-list").performScrollToNode(hasText(title))
    }

    private fun awaitText(text: String) {
        compose.waitUntil(timeoutMillis = 30_000) {
            compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun opensHomeAndSwitchesAllFiveTabs() {
        compose.onNodeWithText("Prep Buddy").assertIsDisplayed()
        compose.onNodeWithText("Version 0.2.0").assertIsDisplayed()
        listOf("Home", "Subjects", "Tasks", "Revise", "Timer", "Home").forEachIndexed { i, name ->
            val tab = tab(name)
            if (i > 0) tab.performClick()
            tab.assertIsSelected()
            compose.onNode(hasText(name) and !hasClickAction()).assertIsDisplayed()
            if (name == "Subjects") awaitText("8 subjects · 133 topics")
            else compose.onNodeWithText("This screen is a placeholder.").assertIsDisplayed()
        }
    }

    @Test
    fun topicControlsUpdateAllLevelsAndSurviveResync() {
        assertSummary(0, 133)
        tab("Subjects").performClick()
        reveal("DSA patterns")
        compose.onNodeWithText("DSA patterns").performClick()
        assertSummary(0, 28)
        reveal("Arrays")
        compose.onNodeWithText("Arrays").performScrollTo().performClick()
        compose.onNodeWithText("Done").performClick()
        awaitText("Done  ·  1 / 1 done")
        reveal("Strings")
        compose.onNodeWithText("Strings").performScrollTo().performClick()
        compose.onNodeWithText("In progress").performClick()
        awaitText("In progress  ·  0 / 1 done")
        compose.onNodeWithTag("study-list").performScrollToIndex(0)
        assertSummary(1, 28)
        compose.onNodeWithText("‹  Subjects").performClick()
        assertSummary(1, 133)
        reveal("DSA patterns")
        compose.onNodeWithText("In progress  ·  1 / 28 done").assertExists()
        tab("Home").performClick()
        assertSummary(1, 133)
        compose.onNodeWithText("Settings").performClick()
        compose.onNodeWithText("Re-sync study material").performScrollTo().performClick()
        awaitText("Study material is up to date.")
        compose.onNodeWithText("Back to Home").performScrollTo().performClick()
        assertSummary(1, 133)
        tab("Subjects").performClick()
        reveal("DSA patterns")
        compose.onNodeWithText("DSA patterns").performClick()
        assertSummary(1, 28)
        reveal("Strings")
        compose.onNodeWithText("In progress  ·  0 / 1 done").assertExists()
    }
}
