package com.prepbuddy.app.domain

sealed interface NoteBlock {
    data class Paragraph(val text: String) : NoteBlock
    data class Subheading(val text: String) : NoteBlock
    data class Quote(val text: String) : NoteBlock
    data class ListItem(val marker: String, val text: String) : NoteBlock
    data class Code(val language: String, val text: String) : NoteBlock
    data class Table(val headers: List<String>, val rows: List<List<String>>) : NoteBlock
}

private val listItem = Regex("""^([-+*]|\d+[.)])\s+(.+)$""")
private val tableDivider = Regex("""^\|(?:\s*:?-{3,}:?\s*\|)+$""")
private val subheading = Regex("""^#{3,6}\s+(.+)$""")

private fun cells(line: String) = line.trim().removeSurrounding("|").split('|').map { it.trim() }

/** Keep the bundled tables intact so their columns share one horizontal scroll offset. */
fun parseNotes(body: String): List<NoteBlock> = buildList {
    val lines = body.lines()
    val paragraph = StringBuilder()
    fun flush() {
        if (paragraph.isNotEmpty()) {
            add(NoteBlock.Paragraph(paragraph.toString().trimEnd()))
            paragraph.clear()
        }
    }

    var i = 0
    while (i < lines.size) {
        val source = lines[i++]
        val line = source.trim()
        val fence = fenceMarker(source)
        val item = listItem.matchEntire(line)
        val heading = subheading.matchEntire(line)
        when {
            line.isEmpty() -> flush()
            fence != null -> {
                flush()
                val first = i
                while (i < lines.size && !closesFence(lines[i], fence)) i++
                val text = lines.subList(first, i).joinToString("\n")
                add(NoteBlock.Code(line.removePrefix(fence).trim(), text))
                i++
            }
            line.startsWith('|') && tableDivider.matches(lines.getOrNull(i)?.trim().orEmpty()) -> {
                flush()
                i++
                val headers = cells(line)
                val rows = mutableListOf<List<String>>()
                while (i < lines.size && lines[i].trimStart().startsWith('|')) {
                    rows.add(cells(lines[i++]))
                }
                add(NoteBlock.Table(headers, rows))
            }
            line.startsWith('>') -> {
                flush()
                add(NoteBlock.Quote(line.drop(1).trimStart()))
            }
            item != null -> {
                flush()
                add(NoteBlock.ListItem(item.groupValues[1], item.groupValues[2]))
            }
            heading != null -> {
                flush()
                add(NoteBlock.Subheading(heading.groupValues[1]))
            }
            else -> {
                paragraph.append(line)
                paragraph.append(if (source.endsWith("  ")) '\n' else ' ')
            }
        }
    }
    flush()
}
