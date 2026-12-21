package com.prepbuddy.app.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TopicNotesTest {
    @Test fun sectionIncludesDeeperHeadingsButStopsAtSiblingOrHigherHeading() {
        val sections = sliceSections("# A\r\n## B\r\none\r\n### C\r\ntwo\r\n## D\r\nthree\r\n# E")
        assertEquals(listOf("A", "B", "C", "D", "E"), sections.map { it.title })
        assertEquals("one\n### C\ntwo", sections[1].body)
        assertEquals("two", sections[2].body)
        assertEquals("three", sections[3].body)
        assertEquals("", sections.last().body)
    }

    @Test fun fenceBoundariesRespectMarkerAndLengthAndPreserveCodeIndentation() {
        val sections = sliceSections("""
            ## Arrays
            ````python
            # a comment
            ```
            ## still code
                indent

            ~~~
            ````
            ~~~javascript
            # also code
            ~~~
            ## Next
        """.trimIndent())
        assertEquals(listOf("Arrays", "Next"), sections.map { it.title })
        assertEquals(listOf(
            NoteBlock.Code("python", "# a comment\n```\n## still code\n    indent\n\n~~~"),
            NoteBlock.Code("javascript", "# also code"),
        ), parseNotes(sections.first().body))
    }

    @Test fun emptyAndDuplicateSectionsKeepTheirOwnSeedKeyAndBody() {
        val files = listOf("# A\n## B\n## B!\nsecond\n## C\n\n", "# A\n## B\nthird")
        val index = indexSections(files)
        assertEquals(parseSeed(files), index.map { it.entry })
        val byKey = index.associate { it.entry.key to it.body }
        assertEquals("", byKey["a/b"])
        assertEquals("second", byKey["a/b~2"])
        assertEquals("", byKey["a/c"])
        assertEquals("third", byKey["a~2/b"])
        assertTrue(parseNotes("").isEmpty())
    }

    @Test fun paragraphsQuotesListsAndAdjacentTables() {
        val body = "first  \nline\ncontinued\n\n> quote\n- item\n2. next\n\n" +
            "| A | B |\n|---|---|\n| x | `z` |\n\n| C | D |\n|---|---|\n| y | 2 |"
        assertEquals(listOf(
            NoteBlock.Paragraph("first\nline continued"),
            NoteBlock.Quote("quote"),
            NoteBlock.ListItem("-", "item"),
            NoteBlock.ListItem("2.", "next"),
            NoteBlock.Table(listOf("A", "B"), listOf(listOf("x", "`z`"))),
            NoteBlock.Table(listOf("C", "D"), listOf(listOf("y", "2"))),
        ), parseNotes(body))
    }

    @Test fun h4AndBothListKindsSurviveInOneLeaf() {
        val file = "# A\n## B\n#### Trace\n**State**\n- a\n1. b\n> c"
        val topic = indexSections(listOf(file)).single { it.entry.parentKey != null }
        assertEquals(listOf(
            NoteBlock.Subheading("Trace"), NoteBlock.Paragraph("**State**"),
            NoteBlock.ListItem("-", "a"), NoteBlock.ListItem("1.", "b"), NoteBlock.Quote("c"),
        ), topic.notes)
        assertTrue(topic.notes === topic.notes)
    }

    @Test fun longTopicProducesSeparateLazyItemsAndReusesParsedBlocks() {
        val input = buildString {
            appendLine("# Subject")
            appendLine("## Long")
            repeat(350) { i ->
                appendLine("#### Step $i")
                appendLine("Keep the largest sum ending here and the best seen anywhere.")
                appendLine("- Compare the two candidates.")
                appendLine()
            }
            appendLine("## Next")
        }
        val slices = mutableListOf<Long>()
        val parses = mutableListOf<Long>()
        repeat(6) { run ->
            val start = System.nanoTime()
            val topic = indexSections(listOf(input))[1]
            val sliced = System.nanoTime()
            val blocks = topic.notes
            val parsed = System.nanoTime()
            assertEquals(1050, blocks.size)
            assertTrue(blocks === topic.notes)
            assertEquals(NoteBlock.Subheading("Step 349"), blocks[1047])
            if (run > 0) {
                slices += sliced - start
                parses += parsed - sliced
            }
        }
        println("Long topic median of five in microseconds: slice=" + slices.sorted()[2] / 1000 +
            " parse=" + parses.sorted()[2] / 1000)
    }
}
