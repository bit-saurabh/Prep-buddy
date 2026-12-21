package com.prepbuddy.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.room.Room
import androidx.room.withTransaction
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.prepbuddy.app.domain.*
import java.io.*
import java.time.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.runBlocking
import org.junit.*
import org.junit.Assert.*
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BackupTest {
    @get:Rule val folder = TemporaryFolder()
    private val clock = Clock.fixed(Instant.parse("2026-12-21T00:00:00Z"), ZoneOffset.UTC)
    private val date = "2026-12-21"
    private lateinit var db: PrepDatabase
    private lateinit var events: EventRepository
    private lateinit var repo: BackupRepository
    private var failSettings = false
    private val preferences = MutableStateFlow(emptyPreferences())
    private val store = SettingsStore(object : DataStore<Preferences> {
        override val data: Flow<Preferences> = preferences
        override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences {
            if (failSettings) throw IOException("Simulated full disk")
            return transform(preferences.value).also { preferences.value = it }
        }
    })

    @Before fun open() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, PrepDatabase::class.java).build()
        events = EventRepository(db.events(), clock)
        repo = BackupRepository(db, store, SafetyFiles(folder.root), events, clock)
    }
    @After fun close() = db.close()

    private suspend fun populate() {
        val root = db.study().insert(NodeRow(title = "Maths", position = 0))
        val node = db.study().insert(NodeRow(title = "Leaf", parentId = root, position = 0))
        db.study().saveLeaves(listOf(LeafRow(node, StudyStatus.DONE, 10, 10)))
        db.study().setSeedState(SeedState(1, "1", 10))
        val list = db.tasks().insert(ChecklistRow(name = "List"))
        db.tasks().insert(ChecklistItemRow(0, list, 0, "Item", true))
        db.tasks().insert(ChecklistRunRow(0, list, 42))
        val task = db.tasks().insert(TaskRow(0, "Task", "Note", "HIGH", status = "OPEN",
            nodeId = node, checklistId = list, rule = "DAILY", startDate = date))
        db.tasks().complete(TaskCompletionRow(task, date, 11))
        db.revisions().add(RevisionItemRow(node, 1, date, 20, "MEDIUM"))
        db.revisions().log(RevisionLogRow(0, node, date, 11, ENROL, 0, 0))
        db.revisions().log(RevisionLogRow(0, node, date, 20, "MEDIUM", 0, 1))
        db.timer().put(TimerState().start(TimerSetup(TimerMode.COUNTDOWN, 37, nodeId = node),
            "draft", clock.millis()).row())
        db.timer().insert(listOf(SessionRow(groupId = "saved", startAt = 1, endAt = 90001, activeMs = 90000,
            mode = "MANUAL", nodeId = node, source = "MANUAL", note = "Personal", saved = true)))
        ReminderRepository(db.reminders()).save(Reminder(Kind.STUDY, 7, true, "Alarm", 90, 0, node))
        db.rest().add(RestDayRow(date))
        SettingsRepository(store).set(ThemeChoice.DARK)
        SettingsRepository(store).setAutoEnrol(false)
        TimerPreferences(store).configure(TimerSetup(TimerMode.COUNTDOWN, 37, Pomodoro(15, 3, 10, 2, true, 5)))
        TimerPreferences(store).remember(node)
        store.edit { it[intPreferencesKey("threshold")] = 40; it[intPreferencesKey("daily_goal")] = 120 }
        events.record("TEST_REQUESTED")
    }

    private suspend fun json(): String {
        val out = ByteArrayOutputStream()
        repo.export(null) { out }
        return out.toString("UTF-8")
    }

    @Test fun roundTripWipeImportRestoreAndRetention() = runBlocking {
        populate()
        val original = repo.snapshot()
        assertTrue(original.counts.values.all { it > 0 })
        val encoded = json()
        assertFalse(encoded.contains("TEST_REQUESTED"))
        db.withTransaction { db.openHelper.writableDatabase.replaceTables(tableNames.associateWith { emptyList() }) }
        store.edit { it.clear() }
        val empty = repo.snapshot()
        val preview = repo.preview(null) { encoded.byteInputStream() }
        assertEquals(empty, repo.snapshot())
        assertTrue(repo.confirm(preview))
        assertEquals(original, repo.snapshot())
        assertEquals(listOf(date), db.sessions().revisionDates(date, date).first())
        assertEquals(listOf(date), db.sessions().recurringDates(date, date).first())
        val file = repo.copies().single()
        val output = ByteArrayOutputStream()
        repo.export(file) { output }
        assertEquals(empty, readBackup(output.toByteArray().inputStream()))
        val restore = repo.preview(file) { error("No picker") }
        assertTrue(repo.confirm(restore))
        assertEquals(empty, repo.snapshot())
        repeat(2) { repo.confirm(preview) }
        assertEquals(3, repo.copies().size)
        assertTrue(events.events.first().any { it.type == "BACKUP_RESTORE" })
    }

    @Test fun malformedTruncatedNewerAndBrokenReferencesFailBeforeWriting() = runBlocking {
        populate()
        val original = repo.snapshot()
        val good = json()
        val invalid = listOf("{bad}", good.dropLast(3), good + "garbage",
            good.replace("\"formatVersion\":1", "\"formatVersion\":2"),
            good.replace("\"nodes\":2", "\"nodes\":3"),
            good.replace("\"parentId\":1", "\"parentId\":1234"),
            good.replace("\"countdown_seconds\":37", "\"countdown_seconds\":-1"),
            good.replace("\"appVersion\":\"${original.appVersion}\"", "\"appVersion\":\"99.9.9\""),
            good.replace("\"versionCode\":${original.appCode}", "\"versionCode\":9999"))
        for ((index, text) in invalid.withIndex()) {
            assertTrue("Invalid fixture $index", runCatching { repo.preview(null) { text.byteInputStream() } }.isFailure)
        }
        assertEquals(original, repo.snapshot())
        assertTrue(repo.copies().isEmpty())
    }

    @Test fun safetyFileAndSettingsFailuresKeepBothStores() = runBlocking {
        val empty = ImportPreview(repo.snapshot(), false)
        populate()
        val old = repo.snapshot()
        val bad = BackupRepository(db, store, SafetyFiles(folder.newFile()), events, clock)
        assertTrue(runCatching { bad.confirm(empty) }.isFailure)
        assertEquals(old, repo.snapshot())
        failSettings = true
        assertTrue(runCatching { repo.confirm(empty) }.isFailure)
        assertEquals(old, repo.snapshot())
        assertEquals(old, readBackup(repo.copies().single().file.inputStream()))
        assertTrue(events.events.first().any { it.type == "BACKUP_FAILED" })
    }
}
