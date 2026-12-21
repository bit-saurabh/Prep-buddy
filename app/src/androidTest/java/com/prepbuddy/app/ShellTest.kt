package com.prepbuddy.app

import androidx.activity.compose.setContent
import androidx.room.Room
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.prepbuddy.app.data.*
import com.prepbuddy.app.domain.StudyStatus
import com.prepbuddy.app.domain.TimerMode
import com.prepbuddy.app.domain.TimerSetup
import com.prepbuddy.app.ui.*
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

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

    @Test fun statsOpensOnWeek() {
        awaitText("Stats")
        compose.onNodeWithText("Stats").performScrollTo().performClick()
        awaitText("Week")
        compose.onNodeWithTag("pane-Week").assertIsSelected()
        awaitText("Study time by day")
    }

    @Test fun countdownWheelStepsWithoutDragging() {
        compose.activityRule.scenario.onActivity { activity ->
            activity.setContent { PrepBuddyTheme { CountdownPicker(rememberCountdown(1500)) } }
        }
        compose.onNodeWithContentDescription("Minutes, 25").assertExists()
        compose.onNodeWithContentDescription("Seconds, 0")
            .performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.SetProgress) { it(1f) }
        compose.onNodeWithContentDescription("Seconds, 1").assertExists()
    }

    private fun tab(name: String) = compose.onNodeWithTag("tab-$name")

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
        compose.onNodeWithContentDescription("Back").performClick()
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
        awaitText("Overall progress")
        compose.onNodeWithText("Pick a topic to start").assertExists()
        compose.onNodeWithText("You're all caught up").assertExists()
        listOf("Home", "Subjects", "Tasks", "Revise", "Timer", "Home").forEachIndexed { i, name ->
            val tab = tab(name)
            if (i > 0) tab.performClick()
            tab.assertIsSelected()
            val heading = when (name) {
                "Home" -> hasText("Prep Buddy")
                "Tasks" -> hasText("Tasks · ", substring = true)
                else -> hasText(name)
            }
            if (name == "Timer") compose.onNodeWithTag("pane-Timer").assertIsSelected().assertIsDisplayed()
            else compose.onNode(heading and !hasClickAction()).assertIsDisplayed()
            if (name == "Subjects") awaitText("8 subjects · 133 topics")
            else if (name == "Tasks") awaitText("+ Task")
            else if (name == "Revise") {
                awaitText("History")
                awaitText("Nothing due today")
                compose.onNodeWithText("Browse subjects").assertExists()
            }
            else if (name == "Timer") {
                awaitText("Start")
                compose.onNodeWithText("Stopwatch").assertIsSelected()
                compose.onNodeWithText("Unassigned").assertExists()
            }
        }
    }

    @Test fun studyThisTopicPreselectsWithoutStarting() {
        awaitText("8 subjects · 133 topics")
        tab("Timer").performClick()
        compose.onNodeWithTag("pane-Alarms").performClick()
        awaitText("+ Alarm")
        compose.onNodeWithTag("pane-History").performClick()
        awaitText("No sessions yet")
        tab("Subjects").performClick()
        reveal("DSA patterns")
        compose.onNodeWithText("DSA patterns").performClick()
        read("Arrays")
        compose.onNodeWithTag("topic-notes").performScrollToNode(hasText("Study this topic"))
        compose.onNodeWithText("Study this topic").performClick()
        awaitText("Start")
        tab("Timer").assertIsSelected()
        compose.onNodeWithTag("pane-Timer").assertIsSelected()
        compose.onNodeWithText("DSA patterns › Arrays").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Pause").assertDoesNotExist()
    }

    @Test fun historyShowsPausedGroupAsOneEntryAndOpensAllIntervals() {
        awaitText("8 subjects · 133 topics")
        val app = compose.activity.application
        val db = Room.inMemoryDatabaseBuilder(app, PrepDatabase::class.java).build()
        try {
            val clock = Clock.fixed(Instant.parse("2026-12-20T12:00:00Z"), ZoneId.of("UTC"))
            val repo = SessionRepository(db, clock)
            val start = clock.millis() - 20 * 60_000
            val row = SessionRow(groupId = "paused", startAt = start, endAt = start + 300_000,
                activeMs = 300_000, mode = "STOPWATCH", source = "TIMER", saved = true)
            runBlocking {
                db.timer().insert(listOf(row, row.copy(startAt = start + 600_000, endAt = start + 900_000)))
            }
            compose.runOnUiThread {
                val activity = compose.activity
                val provider = ViewModelProvider(activity, viewModelFactory {
                    initializer { SessionViewModel(repo, flowOf(LocalDate.now(clock))) }
                })
                val sessions = provider["fixture-sessions", SessionViewModel::class.java]
                activity.setContent { PrepBuddyTheme { SessionHistoryScreen(sessions, null) } }
            }
            awaitText("Today · 10 min")
            compose.onNodeWithText("11:40 – 11:55").assertExists()
            compose.onNodeWithText("10 min · Timer").performClick()
            awaitText("Session details")
            compose.onNodeWithText("Timer · 10 min active").assertExists()
            compose.onNodeWithText("Focus intervals").assertExists()
            compose.onNodeWithText("Close").performClick()
        } finally {
            db.close()
        }
    }

    private fun withManualHistory(check: () -> Unit) {
        awaitText("8 subjects · 133 topics")
        val db = Room.inMemoryDatabaseBuilder(compose.activity.application, PrepDatabase::class.java).build()
        try {
            val clock = Clock.fixed(Instant.parse("2026-12-20T12:00:00Z"), ZoneId.of("UTC"))
            val repo = SessionRepository(db, clock)
            runBlocking { repo.save(com.prepbuddy.app.domain.SessionDraft(clock.millis() - 600_000, clock.millis())) }
            compose.runOnUiThread {
                val activity = compose.activity
                val provider = ViewModelProvider(activity, viewModelFactory {
                    initializer { SessionViewModel(repo, flowOf(LocalDate.now(clock))) }
                })
                val sessions = provider["manual-sessions", SessionViewModel::class.java]
                activity.setContent { PrepBuddyTheme {
                    SessionHistoryScreen(sessions, com.prepbuddy.app.domain.StudyTree(emptyList()))
                } }
            }
            awaitText("10 min · Manual")
            check()
        } finally {
            db.close()
        }
    }

    @Test fun manualEditorRefusesAndIdentifiesTheClashingSession() = withManualHistory {
        compose.onNodeWithText("+ Session").performClick()
        awaitText("Add session")
        compose.onNodeWithText("Save").performClick()
        awaitText("Overlaps Manual · 20 Dec 2026, 11:50:00 – 20 Dec 2026, 12:00:00.")
        compose.onNodeWithText("Cancel").performClick()
    }

    @Test fun historyDeleteSnackbarRestoresEntry() = withManualHistory {
        compose.onNodeWithText("10 min · Manual").performClick()
        compose.onNodeWithText("Delete").performClick()
        awaitText("Session deleted")
        compose.onNodeWithText("Undo").performClick()
        awaitText("Session restored")
        compose.onNodeWithText("10 min · Manual").assertExists()
    }

    @Test fun openStopwatchKeepsRedrawingAcrossMidnight() {
        awaitText("8 subjects · 133 topics")
        val app = compose.activity.application as PrepBuddyApplication
        val db = Room.inMemoryDatabaseBuilder(app, PrepDatabase::class.java).build()
        val start = Instant.parse("2026-12-20T23:59:00Z")
        val seconds = java.util.concurrent.atomic.AtomicLong()
        val clock = object : Clock() {
            override fun instant(): Instant = start.plusSeconds(seconds.get())
            override fun getZone(): ZoneId = ZoneId.of("UTC")
            override fun withZone(zone: ZoneId): Clock = fixed(instant(), zone)
        }
        try {
            val repo = TimerRepository(db, clock, EventRepository(db.events(), clock))
            runBlocking { repo.apply(TimerCommand.START, 0, TimerSetup()) }
            compose.runOnUiThread {
                val activity = compose.activity
                val provider = ViewModelProvider(activity, viewModelFactory {
                    initializer { TimerViewModel(repo, app.container.timerPreferences, flowOf(LocalDate.now(clock))) }
                })
                val timer = provider["midnight-timer", TimerViewModel::class.java]
                activity.setContent { PrepBuddyTheme { TimerScreen(timer, null) } }
            }
            awaitText("Pause")
            seconds.set(60)
            runBlocking { repo.apply(TimerCommand.RECONCILE) }
            compose.mainClock.advanceTimeBy(500)
            awaitText("01:00")
            seconds.set(125)
            compose.mainClock.advanceTimeBy(500)
            awaitText("02:05")
            compose.onNodeWithText("Today: 1 min").assertExists()
        } finally {
            db.close()
        }
    }

    @Test fun timerDisplaysFinishedGroupUntilAcknowledged() {
        awaitText("8 subjects · 133 topics")
        val app = compose.activity.application as PrepBuddyApplication
        val db = Room.inMemoryDatabaseBuilder(app, PrepDatabase::class.java).build()
        try {
            val start = Clock.fixed(Instant.parse("2026-12-20T10:00:00Z"), ZoneId.of("UTC"))
            val late = Clock.offset(start, java.time.Duration.ofMinutes(10))
            val repo = TimerRepository(db, late, EventRepository(db.events(), late))
            runBlocking {
                TimerRepository(db, start, EventRepository(db.events(), start))
                    .apply(TimerCommand.START, 0, TimerSetup(TimerMode.COUNTDOWN, 120))
                repo.apply(TimerCommand.RECONCILE)
            }
            compose.runOnUiThread {
                val activity = compose.activity
                val provider = ViewModelProvider(activity, viewModelFactory {
                    initializer { TimerViewModel(repo, app.container.timerPreferences, flowOf(LocalDate.now(late))) }
                })
                val timer = provider["fixture-timer", TimerViewModel::class.java]
                activity.setContent { PrepBuddyTheme { TimerScreen(timer, null) } }
            }
            awaitText("Finished")
            compose.onNodeWithText("02:00").assertExists()
            compose.onNodeWithText("Session saved · 2 min of focus").assertExists()
            compose.onNodeWithText("Today: 2 min").assertExists()
            compose.onNodeWithText("Done").performScrollTo().performClick()
            awaitText("Start")
            compose.onNodeWithText("Finished").assertDoesNotExist()
        } finally {
            db.close()
        }
    }

    @Test fun previouslyDoneArraysOpensNotesAndMediumAdvancesThreeDays() {
        val context = compose.activity.application
        val db = Room.inMemoryDatabaseBuilder(context, PrepDatabase::class.java).build()
        val clock = Clock.fixed(Instant.parse("2026-12-31T20:00:00Z"), ZoneId.of("Asia/Kolkata"))
        val seed = SeedRepository(db, context.assets, clock)
        val revision = RevisionRepository(db, clock)
        val study = StudyRepository(db, clock, revision)
        try {
            runBlocking {
                seed.sync()
                val id = db.study().snapshot().single { it.node.seedKey == "dsa-patterns/arrays" }.node.id
                db.study().saveLeaves(listOf(LeafRow(id, StudyStatus.DONE, 77, 66)))
            }
            // Use a separate database and fixed local day so this walkthrough never edits owner rows.
            compose.runOnUiThread {
                val activity = compose.activity
                val provider = ViewModelProvider(activity, viewModelFactory {
                    initializer { StudyViewModel(seed, study, flowOf(LocalDate.of(2027, 1, 1)), revision) }
                    initializer { TaskViewModel(TaskRepository(db, clock)) }
                })
                val model = provider["fixture-study", StudyViewModel::class.java]
                val tasks = provider["fixture-tasks", TaskViewModel::class.java]
                activity.setContent { PrepBuddyTheme {
                    PrepBuddyShell(model, tasks, provider[SettingsViewModel::class.java], provider[TimerViewModel::class.java],
                        provider[SessionViewModel::class.java])
                } }
            }
            awaitText("1 / 133 done")
            compose.onNodeWithText("Revisions due").performScrollTo().performClick()
            awaitText("Due today")
            compose.onNodeWithText("DSA patterns › Arrays", useUnmergedTree = true)
                .performScrollTo().performTouchInput { click() }
            awaitText("Arrays")
            compose.onNodeWithTag("topic-notes").performScrollToNode(hasText("In revision · Next due Today"))
            compose.onNodeWithText("In revision · Next due Today").assertIsDisplayed()
            compose.onNodeWithContentDescription("Back").performClick()
            compose.onNodeWithText("Done").performScrollTo().performClick()
            awaitText("Nothing due today")
            compose.onNodeWithText("Next: DSA patterns › Arrays on Mon, 4 Jan").assertExists()
            compose.onNodeWithText("1 topic in revision").assertExists()
            compose.onNodeWithText("Upcoming").assertExists()
            compose.onNodeWithText("DSA patterns › Arrays").performScrollTo().performClick()
            awaitText("Arrays")
            compose.onNodeWithContentDescription("Back").performClick()
            compose.onNodeWithText("History").performScrollTo().performClick()
            awaitText("Today · Medium · Step 1 → 2")
            tab("Subjects").performClick()
            reveal("DSA patterns")
            compose.onNodeWithText("DSA patterns").performClick()
            read("Arrays")
            compose.onNodeWithTag("topic-notes").performScrollToNode(hasText("In revision · Next due Mon, 4 Jan"))
            compose.onNodeWithText("In revision · Next due Mon, 4 Jan").assertIsDisplayed()
        } finally {
            compose.activityRule.scenario.close()
            db.close()
        }
    }

    @Test fun notesAllowManualEnrolmentAndOptOut() {
        awaitText("8 subjects · 133 topics")
        tab("Subjects").performClick()
        reveal("DSA patterns")
        compose.onNodeWithText("DSA patterns").performClick()
        read("Arrays")
        awaitText("Enrol")
        compose.onNodeWithText("Enrol").performScrollTo().performClick()
        awaitText("Un-enrol")
        compose.onNodeWithText("In revision · Next due", substring = true).assertExists()
        compose.onNodeWithText("Un-enrol").performScrollTo().performClick()
        awaitText("Not in revision")
        changeStatus("Done")
        read("Arrays")
        awaitText("Not in revision")
    }

    @Test fun dashboardShortcutsOverrideRestoredTaskPane() {
        awaitText("Tasks today")
        compose.onNodeWithText("Tasks today").performScrollTo().performClick()
        compose.onNodeWithTag("filter-Today").assertIsSelected()
        compose.onNodeWithTag("pane-Checklists").performClick()
        tab("Home").performClick()
        awaitText("View all")
        compose.onNodeWithText("View all").performScrollTo().performClick()
        compose.onNodeWithTag("filter-All").assertIsSelected()
    }

    @Test fun dashboardOpensTaskEditorAndRefreshes() {
        awaitText("+ Add task")
        compose.onNodeWithText("+ Add task").performScrollTo().performClick()
        compose.onAllNodes(hasSetTextAction())[0].performTextInput("Practice")
        compose.onNodeWithText("Save").performClick()
        awaitText("Practice")
        compose.onNode(hasText("Tasks today") and hasText("1")).assertExists()
        compose.onNodeWithText("Practice").performScrollTo().performClick()
        awaitText("Edit task")
    }

    @Test fun lastRowScrollsAboveFloatingActions() {
        compose.runOnUiThread {
            compose.activity.setContent {
                PrepBuddyTheme {
                    val snack = androidx.compose.runtime.remember { androidx.compose.material3.SnackbarHostState() }
                    FloatingActionList("rows", snack, actions = {
                        androidx.compose.material3.Button(onClick = {}) { androidx.compose.material3.Text("+ Task") }
                    }) {
                        items(80) { androidx.compose.material3.Text("Item $it") }
                    }
                }
            }
        }
        val list = compose.onNodeWithTag("rows")
        list.performScrollToIndex(79)
        val end = compose.onNodeWithText("Item 79").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val button = compose.onNodeWithText("+ Task").fetchSemanticsNode().boundsInRoot
        org.junit.Assert.assertTrue(end.bottom < button.top)
        org.junit.Assert.assertTrue(list.fetchSemanticsNode().boundsInRoot.bottom > button.bottom)
    }

    @Test fun tasksAndChecklistActionsUpdateToday() {
        awaitText("8 subjects · 133 topics")
        tab("Tasks").performClick()
        compose.onNodeWithText("+ Task").performClick()
        compose.onAllNodes(hasSetTextAction())[0].performTextInput("Read chapter")
        compose.onNodeWithText("Save").performClick()
        awaitText("Read chapter")
        compose.onNodeWithContentDescription("Complete Read chapter").performClick()
        compose.onNodeWithTag("filter-Done").performScrollTo().performClick()
        awaitText("Read chapter")
        compose.onNodeWithContentDescription("Complete Read chapter").assertIsOn().performClick()
        compose.onNodeWithTag("filter-Today").performScrollTo().performClick()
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
        compose.onNodeWithText("Reset").performScrollTo().performClick()
        awaitText("Run saved and ticks cleared")
        compose.onNodeWithContentDescription("Tick Notebook").assertIsOff()
        compose.mainClock.advanceTimeBy(12_000)
        compose.onNodeWithText("Add to today").performClick()
        awaitText("Added 1 to today")
        val message = compose.onNodeWithText("Added 1 to today").fetchSemanticsNode().boundsInRoot
        val action = compose.onNodeWithText("Add to today").fetchSemanticsNode().boundsInRoot
        org.junit.Assert.assertTrue(message.bottom <= action.top)
        compose.onNodeWithText("Add to today").performClick()
        awaitText("Added 0 to today · Already copied")
        compose.onNodeWithContentDescription("Back").performClick()
        compose.onNodeWithTag("pane-Tasks").performClick()
        compose.onNodeWithTag("filter-Today").assertIsSelected()
        compose.waitUntil(30_000) {
            compose.onAllNodesWithText("2 open", substring = true).fetchSemanticsNodes().isNotEmpty()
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

    @Test fun readingMarksOnceAndUndoKeepsTheTopicUnstarted() {
        awaitText("Overall progress")
        tab("Subjects").performClick()
        reveal("DSA patterns")
        compose.onNodeWithText("DSA patterns").performClick()
        read("Arrays")
        compose.mainClock.advanceTimeBy(10_100)
        awaitText("Marked In progress")
        awaitText("In progress")
        compose.onNodeWithTag("topic-status").assertTextEquals("In progress")
        compose.onNodeWithText("Undo").performClick()
        awaitText("Not started")
        compose.mainClock.advanceTimeBy(11_000)
        compose.onNodeWithTag("topic-status").assertTextEquals("Not started")
        compose.onNodeWithText("Marked In progress").assertDoesNotExist()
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
        compose.onNodeWithContentDescription("Back").performClick()
        val after = compose.onNodeWithText("Union-find").assertIsDisplayed().fetchSemanticsNode()
        org.junit.Assert.assertEquals(top, after.boundsInRoot.top, 1f)
    }

    @Test
    fun topicControlsUpdateAllLevelsAndSurviveResync() {
        assertSummary(0, 133)
        compose.onNodeWithText("Overall progress").performScrollTo().performClick()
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
        compose.onNodeWithContentDescription("Back").performClick()
        assertSummary(1, 133)
        reveal("DSA patterns")
        compose.onNodeWithText("In progress  ·  1 / 28 done").assertExists()
        tab("Home").performClick()
        assertSummary(1, 133)
        compose.onNodeWithText("Continue studying").performScrollTo()
        compose.onNodeWithText("DSA patterns › Strings").assertIsDisplayed()
        compose.onNodeWithContentDescription("Settings").performScrollTo()
        compose.onNodeWithContentDescription("Settings").performClick()
        compose.onNodeWithText("Re-sync study material").performScrollTo().performClick()
        awaitText("Study material is up to date.")
        compose.onNodeWithContentDescription("Back").performScrollTo().performClick()
        assertSummary(1, 133)
        tab("Subjects").performClick()
        reveal("DSA patterns")
        compose.onNodeWithText("DSA patterns").performClick()
        assertSummary(1, 28)
        reveal("Strings")
        compose.onNodeWithText("In progress  ·  0 / 1 done").assertExists()
    }

    @Test fun reliabilityShowsStatusAndBothTests() {
        awaitText("Overall progress")
        compose.onNodeWithContentDescription("Settings").performClick()
        compose.onNodeWithText("Make reminders reliable").performScrollTo().performClick()
        awaitText("Last alarm fired")
        compose.onNodeWithText("Notification permission").assertExists()
        compose.onNodeWithText("Send a test notification now").assertExists()
        compose.onNodeWithText("Test alarm in 1 minute").performScrollTo().assertIsDisplayed()
    }

    @Test fun diagnosticsCopiesStartupReconciliation() {
        awaitText("Overall progress")
        compose.onNodeWithContentDescription("Settings").performClick()
        compose.onNodeWithText("Diagnostics").performScrollTo().performClick()
        awaitText("Scheduled alarms")
        compose.onNodeWithTag("diagnostic-list").performScrollToNode(hasText("UNCHANGED IDLE"))
        awaitText("UNCHANGED IDLE")
        compose.onNodeWithText("Copy").performClick()
        awaitText("Diagnostics copied")
        val clipboard = compose.activity.getSystemService(android.content.ClipboardManager::class.java)
        val copied = clipboard?.primaryClip?.getItemAt(0)?.text.toString()
        org.junit.Assert.assertTrue(copied.contains("Notification permission"))
        org.junit.Assert.assertTrue(copied.contains("RECONCILE · TIMER · UNCHANGED IDLE"))
    }

    @Test fun themeSelectionSurvivesRecreation() {
        awaitText("8 subjects · 133 topics")
        compose.onNodeWithContentDescription("Settings").performClick()
        val repository = (compose.activity.application as PrepBuddyApplication).container.settings
        val original = runBlocking { repository.choice.first() }
        try {
            for (choice in listOf(ThemeChoice.DARK, ThemeChoice.LIGHT, ThemeChoice.SYSTEM)) {
                compose.onNodeWithText(choice.caption).performScrollTo().performClick()
                compose.waitUntil(30_000) {
                    compose.onAllNodes(hasText(choice.caption) and isSelected()).fetchSemanticsNodes().isNotEmpty()
                }
                org.junit.Assert.assertEquals(choice, runBlocking { repository.choice.first() })
                compose.activityRule.scenario.recreate()
                compose.onNodeWithText(choice.caption).performScrollTo().assertIsSelected()
            }
        } finally {
            runBlocking { repository.set(original) }
        }
    }

    @Test fun hiddenTaskLinksToNotesAndReturnsToItsFilter() {
        awaitText("8 subjects · 133 topics")
        tab("Tasks").performClick()
        compose.onNodeWithContentDescription("Filter priority").assertIsDisplayed()
        val first = compose.onNodeWithTag("filter-All").assertIsSelected().fetchSemanticsNode()
        val viewport = compose.onNodeWithTag("task-filters").fetchSemanticsNode().boundsInRoot
        org.junit.Assert.assertTrue(first.boundsInRoot.left > viewport.left && first.boundsInRoot.width == first.size.width.toFloat())
        org.junit.Assert.assertEquals(compose.onRoot().fetchSemanticsNode().boundsInRoot.right, viewport.right, 1f)
        compose.onNodeWithTag("filter-Upcoming").performScrollTo().performClick()
        compose.onNodeWithText("+ Task").performClick()
        compose.onAllNodes(hasSetTextAction())[0].performTextInput("Drill")
        compose.onNodeWithText("Link a topic").performScrollTo().performClick()
        compose.onNodeWithText("Select subject").performClick()
        compose.onNodeWithText("DSA patterns").performScrollTo().performClick()
        compose.onNodeWithText("Select topic").performScrollTo().performClick()
        compose.onNodeWithText("Search topics").performScrollTo().performTextInput("Prefix")
        compose.onNodeWithText("Prefix sums").performScrollTo().performClick()
        compose.onNodeWithText("Save").performClick()
        awaitText("Task added for Today.")
        compose.onNodeWithText("View").performClick()
        awaitText("Drill")
        compose.onNodeWithTag("filter-Today").assertIsSelected()
        compose.onNodeWithText("DSA patterns › Prefix sums").performScrollTo().performClick()
        awaitText("Prefix sums")
        compose.onNodeWithContentDescription("Back").performClick()
        awaitText("Drill")
        compose.onNodeWithTag("filter-Today").assertIsSelected()
    }

    @Test fun bothPalettesAtLargeFontKeepMainActionsReachable() {
        awaitText("8 subjects · 133 topics")
        val dark = androidx.compose.runtime.mutableStateOf(false)
        compose.runOnUiThread {
            val activity = compose.activity
            val provider = ViewModelProvider(activity)
            val study = provider[StudyViewModel::class.java]
            val tasks = provider[TaskViewModel::class.java]
            activity.setContent {
                val density = androidx.compose.ui.platform.LocalDensity.current
                androidx.compose.runtime.CompositionLocalProvider(
                    androidx.compose.ui.platform.LocalDensity provides
                        androidx.compose.ui.unit.Density(density.density, 1.6f),
                ) {
                    PrepBuddyTheme(dark.value) {
                        PrepBuddyShell(study, tasks, provider[SettingsViewModel::class.java], provider[TimerViewModel::class.java],
                            provider[SessionViewModel::class.java])
                    }
                }
            }
        }
        val overflows = mutableListOf<String>()
        fun checkText(label: String) {
            val layouts = mutableListOf<androidx.compose.ui.text.TextLayoutResult>()
            compose.onNodeWithText(label, useUnmergedTree = true).assertIsDisplayed()
                .performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.GetTextLayoutResult) {
                    it(layouts)
                }
            if (layouts.isEmpty()) overflows += "$label had no text layout"
            for (layout in layouts) {
                // Semantics can measure the paragraph at the full available width even for
                // a wrap-content button. Check the drawn lines against the actual label box.
                val clipped = (0 until layout.lineCount).any { line ->
                    layout.isLineEllipsized(line) || layout.getLineLeft(line) < 0f ||
                        layout.getLineRight(line) > layout.size.width ||
                        layout.getLineBottom(line) > layout.size.height
                }
                if (clipped || layout.didOverflowHeight ||
                    layout.getLineEnd(layout.lineCount - 1) != label.length
                ) overflows += "$label dark=${dark.value} ${layout.size} " +
                    "right=${layout.getLineRight(0)} bottom=${layout.getLineBottom(layout.lineCount - 1)}"
            }
        }
        awaitText("8 subjects · 133 topics")
        for (mode in listOf(false, true)) {
            compose.runOnIdle { dark.value = mode }
            checkText("Prep Buddy")
            compose.onNodeWithContentDescription("Settings").performClick()
            checkText("Theme")
            compose.onNodeWithContentDescription("Back").performClick()
            tab("Subjects").performClick()
            reveal("DSA patterns")
            checkText("DSA patterns")
            tab("Tasks").performClick()
            awaitText("+ Task")
            checkText("+ Task")
            checkText("Checklists")
            val left = compose.onNodeWithTag("pane-Tasks").fetchSemanticsNode().boundsInRoot
            val right = compose.onNodeWithTag("pane-Checklists").fetchSemanticsNode().boundsInRoot
            org.junit.Assert.assertTrue("Segment labels overlap", left.right <= right.left + compose.density.density * 2)
            val min = compose.density.density * 48 - 1
            for (tag in listOf("tab-Tasks", "pane-Tasks", "pane-Checklists", "filter-All")) {
                val box = compose.onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot
                org.junit.Assert.assertTrue("$tag $box", box.width >= min && box.height >= min)
            }
            compose.onNodeWithTag("pane-Checklists").performClick()
            checkText("+ Checklist")
            compose.onNodeWithTag("pane-Tasks").performClick()
            tab("Revise").performClick()
            awaitText("History")
            checkText("History")
            tab("Timer").performClick()
            checkText("Timer")
            awaitText("Start")
            compose.onNodeWithText("Start").performScrollTo()
            checkText("Start")
            compose.onNodeWithText("00:00").performScrollTo()
            checkText("00:00")
            tab("Home").performClick()
        }
        org.junit.Assert.assertTrue(overflows.joinToString(), overflows.isEmpty())
    }
}
