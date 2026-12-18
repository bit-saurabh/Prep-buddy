package com.prepbuddy.app.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SeedTest {
    @Test fun ignoresBothFenceTypesAndDeeperHeadings() {
        val entries = parseSeed(listOf("""
            # 01 · **System design**
            ## 01 Caching
            ````python
            # not a subject
            ```
            ## still code
            ````
            ~~~
            ### not a child
            ~~~
            ### Eviction
            #### No fourth level
            ## Empty
        """.trimIndent()))
        assertEquals(
            listOf("system-design", "system-design/caching", "system-design/caching/eviction", "system-design/empty"),
            entries.map { it.key },
        )
    }

    @Test fun cleanupKeepsPunctuationAndCase() {
        assertEquals("Node.js & CI/CD", cleanTitle("🚀 06 · **[Node.js](x)** & `CI/CD` ###"))
        assertEquals("TCP/IP", cleanTitle("12.3) __TCP/IP__ ✨"))
        assertEquals("OAuth 2.0", cleanTitle("10 OAuth 2.0"))
        assertEquals("foo_bar", cleanTitle("foo_bar"))
        assertEquals("3D", cleanTitle("3D"))
        assertEquals("dijkstra-s-algorithm", seedSlug("Dijkstra’s algorithm"))
    }

    @Test fun jumpsDuplicatesAndPunctuationCollisionsAreDeterministic() {
        val files = listOf("# A\n### B\n### B!\n## B\n### C\n### c\n## ...", "# A\n## B")
        val entries = parseSeed(files)
        assertEquals(listOf("a", "a/b", "a/b~2", "a/b~3", "a/b~3/c", "a/b~3/c~2", "a/section", "a~2", "a~2/b"),
            entries.map { it.key })
        assertEquals(entries, parseSeed(files))
    }

    @Test fun invalidFilesFailBeforeSync() {
        for (file in listOf("", "## Orphan", "# A\n# B", "# A\n~~~", "# A\n##   ")) {
            assertFailsWith<IllegalArgumentException> { parseSeed(listOf(file)) }
        }
    }

    @Test fun identicalSyncAndReturningKeysPreserveEditsAndProgress() {
        val initial = parseSeed(listOf("# A\n## B\n## C"))
        val imported = mergeSeed(emptyList(), initial)
        assertEquals(imported, mergeSeed(imported, initial))
        val done = LeafState(StudyStatus.DONE, 123, 123)
        val edited = imported.map {
            if (it.node.seedKey == "a/b") StudyRecord(it.node.copy(titleOverride = "Mine", position = 8), done)
            else it
        } + StudyRecord(StudyNode(20, 1, "Manual", 9), done)
        assertEquals(edited, mergeSeed(edited, initial))
        val removed = mergeSeed(edited, parseSeed(listOf("# A\n## Changed\n## C")))
        assertTrue(removed[1].node.archived)
        assertEquals(done, removed[1].state)
        assertNull(removed.last().state)
        assertEquals(edited.last(), removed[3])
        val returned = mergeSeed(removed, parseSeed(listOf("# A\n## b!\n## C")))
        assertFalse(returned[1].node.archived)
        assertEquals("Mine", returned[1].node.displayTitle)
        assertEquals("b!", returned[1].node.title)
        assertEquals(done, returned[1].state)
        assertEquals(8, returned[1].node.position)
        assertEquals(edited[1].node.id, returned[1].node.id)
    }

    @Test fun customChildStaysReachableAndBranchCannotResurrectOldStatus() {
        val base = parseSeed(listOf("# A\n## B"))
        val before = mergeSeed(emptyList(), base).toMutableList()
        before[1] = before[1].copy(state = LeafState(StudyStatus.DONE, 7, 7))
        val nested = mergeSeed(before, parseSeed(listOf("# A\n## B\n### Child")))
        assertNull(nested[1].state)
        assertNull(mergeSeed(nested, base)[1].state)
        val custom = StudyRecord(StudyNode(20, 2, "Custom", 1), null)
        assertEquals(listOf(1L, 2L, 20L), visibleRecords(mergeSeed(nested + custom, emptyList())).map { it.node.id })
    }
}
