package com.prepbuddy.app.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.prepbuddy.app.domain.StudyStatus
import java.time.Clock
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SeedDatabaseTest {
    @Test fun realAssetsAreIdempotentAndSurviveDatabaseReopen() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val file = "seed-test-${UUID.randomUUID()}.db"
        fun open() = Room.databaseBuilder(context, PrepDatabase::class.java, file).build()
        fun importer(db: PrepDatabase) = SeedRepository(db, context.assets, Clock.systemUTC())
        suspend fun withDatabase(block: suspend (PrepDatabase) -> Unit) {
            val db = open()
            try {
                block(db)
            } finally {
                db.close()
            }
        }
        try {
            withDatabase { db ->
                val seed = importer(db)
                seed.sync(firstLaunch = true)
                val dao = db.study()
                assertNotNull(dao.seedState())
                val initial = dao.snapshot()
                val subjects = initial.filter { it.node.parentId == null }
                assertEquals(8, subjects.size)
                assertEquals(141, initial.size)
                assertEquals(listOf(28,13,14,13,16,17,17,15), subjects.map { subject ->
                    initial.count { it.node.parentId == subject.node.id }
                })
                assertEquals("DSA patterns", subjects.first().node.title)
                assertEquals("Aptitude and communication", subjects.last().node.title)
                seed.sync()
                assertEquals(initial, dao.snapshot())
                val arrays = initial.single { it.node.seedKey == "dsa-patterns/arrays" }.node
                dao.saveLeaves(listOf(LeafRow(arrays.id, StudyStatus.DONE, 88, 77)))
                dao.update(listOf(arrays.copy(titleOverride = "Edited", position = 99)))
                dao.insert(NodeRow(title = "Mine", position = 100))
            }
            withDatabase { db ->
                importer(db).sync(firstLaunch = true)
                importer(db).sync()
                val rows = db.study().snapshot()
                assertEquals(142, rows.size)
                assertEquals(1, rows.count { it.node.title == "Mine" })
                val arrays = rows.single { it.node.titleOverride == "Edited" }
                assertEquals(99, arrays.node.position)
                assertEquals(LeafRow(arrays.node.id, StudyStatus.DONE, 88, 77), arrays.leaf)
            }
        } finally {
            context.deleteDatabase(file)
        }
    }
}
