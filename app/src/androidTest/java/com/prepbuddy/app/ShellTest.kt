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

    private fun read(title: String) {
        reveal(title)
        compose.onNodeWithText(title).performScrollTo().performClick()
        compose.waitUntil(timeoutMillis = 30_000) {
            compose.onAllNodesWithTag("topic-notes").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText(title).assertExists()
    }

    private fun changeStatus(label: String) {
        compose.onNodeWithTag("topic-status").performClick()
        compose.onNodeWithText(label).performClick()
        compose.waitUntil(timeoutMillis = 30_000) {
            compose.onAllNodes(hasTestTag("topic-status") and hasText(label)).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Back").performClick()
    }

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
        compose.onNodeWithText("Version 0.2.1").assertIsDisplayed()
        listOf("Home", "Subjects", "Tasks", "Revise", "Timer", "Home").forEachIndexed { i, name ->
            val tab = tab(name)
            if (i > 0) tab.performClick()
            tab.assertIsSelected()
            compose.onNode(hasText(name) and !hasClickAction()).assertIsDisplayed()
            if (name == "Subjects") awaitText("8 subjects · 133 topics")
            else if (name == "Tasks") awaitText("+ Task")
            else compose.onNodeWithText("This screen is a placeholder.").assertIsDisplayed()
        }
    }

    @Test fun tasksAndChecklistActionsUpdateToday() {
        awaitText("8 subjects · 133 topics")
        tab("Tasks").performClick()
        compose.onNodeWithText("+ Task").performClick()
        compose.onAllNodes(hasSetTextAction())[0].performTextInput("Read chapter")
        compose.onNodeWithText("Save").performClick()
        awaitText("Read chapter")
        compose.onNodeWithContentDescription("Complete Read chapter").performClick()
        compose.onNodeWithText("Done").performClick()
        awaitText("Read chapter")
        compose.onNodeWithContentDescription("Complete Read chapter").assertIsOn().performClick()
        compose.onNodeWithText("Today").performClick()
        compose.onNodeWithText("Checklists").performClick()
        fun add(button: String, title: String) {
            compose.onNodeWithText(button).performClick()
            compose.onNode(hasSetTextAction()).performTextInput(title)
            compose.onNodeWithText("Save").performClick()
            awaitText(title)
        }
        add("+ Checklist", "Pack")
        compose.onNodeWithText("Pack").performClick()
        add("+ Item", "Notebook")
        compose.onNodeWithContentDescription("Tick Notebook").performClick()
        compose.waitUntil(30_000) {
            compose.onAllNodes(isOn()).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Reset").performClick()
        awaitText("Run saved and ticks cleared")
        compose.onNodeWithContentDescription("Tick Notebook").assertIsOff()
        compose.mainClock.advanceTimeBy(12_000)
        compose.onNodeWithText("Add to today").performClick()
        awaitText("Added 1 to today")
        compose.onNodeWithText("All checklists").performClick()
        compose.onNodeWithText("Back to tasks").performClick()
        compose.waitUntil(30_000) {
            compose.onAllNodesWithText("2 shown", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("tasks-list").performScrollToNode(hasText("Notebook"))
        compose.onNodeWithText("Notebook").performScrollTo().assertIsDisplayed()
    }

    private fun assertPansHorizontally(tag: String) {
        val block = compose.onNodeWithTag(tag)
        val range = block.fetchSemanticsNode().config[SemanticsProperties.HorizontalScrollAxisRange]
        org.junit.Assert.assertTrue("Expected wide content: $tag " + block.fetchSemanticsNode().boundsInRoot, range.maxValue() > 0f)
        block.performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.ScrollBy) {
            it(140f, 0f)
        }
        compose.waitForIdle()
        org.junit.Assert.assertTrue("Expected horizontal movement: $tag", range.value() > 0f)
    }

    @Test
    fun reactHooksHasScrollableCodeAndTable() {
        awaitText("8 subjects · 133 topics")
        tab("Subjects").performClick()
        reveal("Web development")
        compose.onNodeWithText("Web development").performScrollTo().performClick()
        read("React hooks")
        val notes = compose.onNodeWithTag("topic-notes")
        notes.performScrollToNode(hasText("function useOrder", substring = true))
        assertPansHorizontally("code-2")
        notes.performScrollToNode(hasText("Avoid an effect when?"))
        assertPansHorizontally("table-4")
        compose.activityRule.scenario.recreate()
        awaitText("Avoid an effect when?")
        compose.onNodeWithTag("table-4").assertIsDisplayed()
        compose.onNodeWithTag("topic-status").assertIsDisplayed()
    }

    @Test
    fun customTopicWithoutNotesCanStillBeCompleted() {
        awaitText("8 subjects · 133 topics")
        tab("Subjects").performClick()
        reveal("DSA patterns")
        compose.onNodeWithText("DSA patterns").performClick()
        compose.onNodeWithText("+ Topic").performClick()
        compose.onNode(hasSetTextAction()).performTextInput("My own topic")
        compose.onNodeWithText("Save").performClick()
        assertSummary(0, 29)
        read("My own topic")
        compose.onNodeWithText("No study notes").assertExists()
        changeStatus("Done")
        compose.onNodeWithTag("study-list").performScrollToIndex(0)
        assertSummary(1, 29)
    }

    @Test
    fun deepTopicReturnsToSameTreePosition() {
        awaitText("8 subjects · 133 topics")
        tab("Subjects").performClick()
        reveal("DSA patterns")
        compose.onNodeWithText("DSA patterns").performClick()
        reveal("Union-find")
        compose.onNodeWithText("Union-find").performScrollTo()
        val top = compose.onNodeWithText("Union-find").fetchSemanticsNode().boundsInRoot.top
        compose.onNodeWithText("Union-find").performClick()
        compose.waitUntil(timeoutMillis = 30_000) {
            compose.onAllNodesWithTag("topic-notes").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("topic-notes").performScrollToNode(hasText("Swim in Rising Water"))
        compose.onNodeWithText("Back").performClick()
        val after = compose.onNodeWithText("Union-find").assertIsDisplayed().fetchSemanticsNode()
        org.junit.Assert.assertEquals(top, after.boundsInRoot.top, 1f)
    }

    @Test
    fun topicControlsUpdateAllLevelsAndSurviveResync() {
        assertSummary(0, 133)
        tab("Subjects").performClick()
        reveal("DSA patterns")
        compose.onNodeWithText("DSA patterns").performClick()
        assertSummary(0, 28)
        read("Arrays")
        val notes = compose.onNodeWithTag("topic-notes")
        notes.performScrollToNode(hasText("def best_sum", substring = true))
        notes.performScrollToNode(hasText("First Missing Positive"))
        compose.onNodeWithText("Use valid values as home indices.").assertExists()
        changeStatus("Done")
        awaitText("Done  ·  1 / 1 done")
        read("Strings")
        changeStatus("In progress")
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
