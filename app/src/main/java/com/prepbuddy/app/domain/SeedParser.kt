package com.prepbuddy.app.domain

data class SeedEntry(val key: String, val parentKey: String?, val title: String)

private val heading = Regex("""^ {0,3}(#{1,6})(?:[ \t]+(.*))?$""")
private val fenceStart = Regex("""^ {0,3}(`{3,}|~{3,})""")
private val emoji = Regex("""[\x{1F000}-\x{1FAFF}\u2600-\u27BF\uFE0F\u200D\u20E3]""")
private val numbering = Regex("""^\s*\d+(?:\.\d+)*(?:[.)·:–—-]|\s)+(?:[·:–—-]\s*)?""")
private val link = Regex("""!?\[([^]]+)]\([^)]+\)""")
private val separator = Regex("""[^\p{L}\p{N}]+""")

fun cleanTitle(raw: String): String = raw
    .replace(Regex("""\s+#+\s*$"""), "")
    .replace(link, "$1")
    .replace(Regex("""\*\*?|`+|~~|__|(?<!\w)_|_(?!\w)"""), "")
    .replace(emoji, "")
    .replace(numbering, "")
    .replace(Regex("""\s+"""), " ")
    .trim()

fun seedSlug(title: String): String =
    title.lowercase().replace(separator, "-").trim('-').ifEmpty { "section" }

data class MarkdownSection(val level: Int, val title: String, val body: String)

internal fun fenceMarker(line: String): String? = fenceStart.find(line)?.groupValues?.get(1)

internal fun closesFence(line: String, opening: String): Boolean {
    val marker = fenceMarker(line) ?: return false
    return marker.startsWith(opening) && line.trim() == marker
}

/** Body includes nested headings, but stops before the next sibling or ancestor. */
fun sliceSections(markdown: String): List<MarkdownSection> {
    data class Heading(val line: Int, val level: Int, val title: String)

    val lines = markdown.removePrefix("\uFEFF").lines()
    val headings = mutableListOf<Heading>()
    var fence: String? = null
    for ((index, line) in lines.withIndex()) {
        val opening = fence
        if (opening != null) {
            if (closesFence(line, opening)) fence = null
            continue
        }
        fence = fenceMarker(line)
        if (fence != null) continue
        val match = heading.matchEntire(line) ?: continue
        headings += Heading(index, match.groupValues[1].length, match.groupValues[2])
    }
    require(fence == null) { "Unclosed code fence" }

    return headings.mapIndexed { index, start ->
        var next = index + 1
        while (next < headings.size && headings[next].level > start.level) next++
        val end = headings.getOrNull(next)?.line ?: lines.size
        val body = lines.subList(start.line + 1, end).joinToString("\n").trim('\n')
        MarkdownSection(start.level, start.title, body)
    }
}

internal data class SeedSection(val entry: SeedEntry, val body: String) {
    // Reuse blocks while the repository holds the immutable index. Re-sync replaces that index.
    val notes: List<NoteBlock> by lazy { parseNotes(body) }
}

fun parseSeed(files: List<String>): List<SeedEntry> = indexSections(files).map { it.entry }

/** One key generator for import and reading, including duplicate and skipped headings. */
internal fun indexSections(files: List<String>): List<SeedSection> {
    val result = mutableListOf<SeedSection>()
    val counts = mutableMapOf<String, Int>()
    for (file in files) {
        var subject: String? = null
        var topic: String? = null
        for ((level, rawTitle, body) in sliceSections(file)) {
            if (level > 3) continue
            val parent = when (level) {
                1 -> {
                    require(subject == null) { "Only one subject per file" }
                    null
                }
                2 -> requireNotNull(subject) { "Topic before subject" }
                else -> topic ?: requireNotNull(subject) { "Sub-topic before subject" }
            }
            val title = cleanTitle(rawTitle)
            require(title.isNotBlank()) { "Empty heading" }
            val path = (parent?.let { "$it/" } ?: "") + seedSlug(title)
            val ordinal = counts.getOrDefault(path, 0) + 1
            counts[path] = ordinal
            val key = if (ordinal == 1) path else "$path~$ordinal"
            result += SeedSection(SeedEntry(key, parent, title), if (level == 1) "" else body)
            if (level == 1) subject = key
            if (level == 2) topic = key
        }
        require(subject != null) { "Missing subject" }
    }
    return result
}
