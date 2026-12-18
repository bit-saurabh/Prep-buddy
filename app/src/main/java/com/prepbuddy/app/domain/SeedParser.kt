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

/** Files arrive in module order. Collisions are local to the full parent path. */
fun parseSeed(files: List<String>): List<SeedEntry> {
    val result = mutableListOf<SeedEntry>()
    val counts = mutableMapOf<String, Int>()
    for (file in files) {
        var fence: String? = null
        var subject: String? = null
        var topic: String? = null
        for (line in file.removePrefix("\uFEFF").lineSequence()) {
            val marker = fenceStart.find(line)?.groupValues?.get(1)
            val opening = fence
            if (opening != null) {
                if (marker != null && marker.startsWith(opening) && line.trim() == marker) {
                    fence = null
                }
                continue
            }
            if (marker != null) {
                fence = marker
                continue
            }
            val match = heading.matchEntire(line) ?: continue
            val level = match.groupValues[1].length
            if (level > 3) continue
            val parent = when (level) {
                1 -> {
                    require(subject == null) { "Only one subject per file" }
                    null
                }
                2 -> requireNotNull(subject) { "Topic before subject" }
                else -> topic ?: requireNotNull(subject) { "Sub-topic before subject" }
            }
            val title = cleanTitle(match.groupValues[2])
            require(title.isNotBlank()) { "Empty heading" }
            val path = (parent?.let { "$it/" } ?: "") + seedSlug(title)
            val ordinal = counts.getOrDefault(path, 0) + 1
            counts[path] = ordinal
            val key = if (ordinal == 1) path else "$path~$ordinal"
            result += SeedEntry(key, parent, title)
            if (level == 1) subject = key
            if (level == 2) topic = key
        }
        require(subject != null && fence == null) { "Missing subject or unclosed code fence" }
    }
    return result
}
