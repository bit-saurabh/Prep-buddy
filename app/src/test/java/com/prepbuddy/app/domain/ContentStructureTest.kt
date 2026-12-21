package com.prepbuddy.app.domain

import com.prepbuddy.app.BuildConfig
import java.io.File
import kotlin.test.*

class ContentStructureTest {
    // Move this boundary only when a batch is complete. Never exempt edits to later topics.
    private val completedThrough: String? = "dsa-patterns/strings"

    private fun resource(name: String) =
        requireNotNull(javaClass.getResourceAsStream("/$name")) { name }
            .bufferedReader().use { it.readText() }

    private fun outline(text: String): List<Pair<Int, String>> {
        // sliceSections rejects open fences and ignores heading-like comments in examples.
        val sections = sliceSections(text)
        require(sections.none { it.level == 3 }) { "H3 changes a leaf into a branch" }
        require(sections.all { it.level in setOf(1, 2, 4) }) { "Use H4 inside topics" }
        return sections.filter { it.level <= 2 }.map { it.level to it.title }
    }

    private fun normalized(text: String) =
        text.lineSequence().joinToString("\n") { it.trimEnd() }.trimEnd()

    private val words = Regex("""[\p{L}\p{N}]+(?:[-'’][\p{L}\p{N}]+)*""")
    private fun checkExpansion(key: String, old: String, body: String): Int {
        // Require every old paragraph, complete table and example in the original order.
        var cursor = 0
        for (block in normalized(old).split(Regex("""\n{2,}"""))) {
            val at = body.indexOf(block, cursor)
            require(at >= 0) { "$key lost or rewrote an original block: " + block.take(60) }
            cursor = at + block.length
        }
        val notes = parseNotes(body)
        val count = notes.sumOf { note ->
            val prose = when (note) {
                is NoteBlock.Code -> ""
                is NoteBlock.Paragraph -> note.text
                is NoteBlock.Quote -> note.text
                is NoteBlock.ListItem -> note.text
                is NoteBlock.Subheading -> ""
                is NoteBlock.Table -> {
                    require(note.headers.size <= 4 && note.rows.all { it.size == note.headers.size }) {
                        "$key contains a wide or malformed table"
                    }
                    note.rows.flatten().joinToString(" ")
                }
            }
            words.findAll(prose).count()
        }
        require(count >= 500) { "$key has $count words, minimum 500" }
        return count
    }

    @Test fun realFilesPreserveTreeAndOriginalNotes() {
        val files = File(requireNotNull(System.getProperty("prep.study"))).listFiles()!!
            .filter { it.name.matches(Regex("""0[1-8]-.+\.md""")) }.sortedBy { it.name }
        assertEquals((1..8).map { "0$it" }, files.map { it.name.take(2) })
        val original = files.map { resource("seed-v1/" + it.name) }
        val current = files.map { it.readText() }
        for (i in files.indices) {
            assertEquals(outline(original[i]), outline(current[i]), files[i].name)
        }
        val snapshot = resource("seed-keys.txt").lineSequence().filter(String::isNotEmpty).toList()
        val index = indexSections(current)
        assertEquals(snapshot, index.map { it.entry.key })
        assertEquals(8, index.count { it.entry.parentKey == null })
        val topics = index.filter { it.entry.parentKey != null }
        assertEquals(133, topics.size)
        val baseline = indexSections(original).associate { it.entry.key to it.body }
        val through = completedThrough?.let { key ->
            topics.indexOfFirst { it.entry.key == key }.also { require(it >= 0) { key } }
        } ?: -1
        for ((i, topic) in topics.withIndex()) {
            val key = topic.entry.key
            val old = baseline.getValue(key)
            val body = normalized(topic.body)
            // During drafting only, the untouched suffix is still the short 1.0 corpus.
            if (BuildConfig.VERSION_NAME == "1.0.0" && i > through && body == old) continue
            val count = checkExpansion(key, old, body)
            println("$key $count words")
        }
    }

    @Test fun detectsStructuralAndContentRegressions() {
        assertFailsWith<IllegalArgumentException> { outline("# A\n## B\n### C") }
        assertFailsWith<IllegalArgumentException> { outline("# A\n## B\n~~~python\ncode") }
        assertNotEquals(outline("# A\n## B"), outline("# A\n## B!"))
        assertEquals(2, outline("# A\n## B\n~~~\n### comment\n~~~\n#### Hint").size)
        val original = "Recall this."
        val short = original + "\n\n" + "word ".repeat(497)
        assertFailsWith<IllegalArgumentException> { checkExpansion("short", original, short) }
        assertEquals(500, checkExpansion("limit", original, short + "end"))
        assertFailsWith<IllegalArgumentException> { checkExpansion("lost", original, "word ".repeat(600)) }
    }
}
