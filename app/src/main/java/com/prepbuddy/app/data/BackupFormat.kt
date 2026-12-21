package com.prepbuddy.app.data

import android.util.JsonReader
import android.util.JsonToken
import android.util.JsonWriter
import androidx.datastore.preferences.core.*
import com.prepbuddy.app.BuildConfig
import java.io.*

// This allowlist is the v1 file format. Only these application-owned names enter SQL.
internal typealias Fields = Map<String, Any?>
internal typealias Tables = Map<String, List<Fields>>
internal val tableNames = listOf("nodes", "leaf_progress", "seed_state", "checklists", "checklist_items",
    "checklist_runs", "tasks", "task_completions", "revision_items", "revision_log", "timer_state", "sessions",
    "reminders", "rest_days")

internal data class BackupImage(
    val exportedAt: Long, val tables: Tables, val settings: Preferences,
    val appVersion: String = BuildConfig.VERSION_NAME, val appCode: Int = BuildConfig.VERSION_CODE,
) {
    val counts get() = tables.mapValues { it.value.size.toLong() }
}

private val settingTypes = buildMap {
    for (key in listOf("theme", "timer_mode", "recent_timer_nodes")) put(key, "text")
    for (key in listOf("last_topic_id", "timer_node")) put(key, "long")
    for (key in listOf("revision_auto_enrol", "auto_start_next", "timer_screen_on")) put(key, "boolean")
    for (key in listOf("threshold", "weekly_rest", "daily_goal", "weekly_goal", "countdown_minutes",
        "countdown_seconds", "focus_minutes", "short_break_minutes", "long_break_minutes", "long_break_every",
        "target_cycles", "minimum_save_minutes")) put(key, "int")
}

private fun Fields.preferences(): Preferences {
    require(keys == settingTypes.keys)
    val result = mutablePreferencesOf()
    for ((name, value) in this) {
        if (value == null) continue
        when (settingTypes.getValue(name)) {
            "boolean" -> result[booleanPreferencesKey(name)] = value as Boolean
            "text" -> result[stringPreferencesKey(name)] = value as String
            "long" -> result[longPreferencesKey(name)] = value as Long
            "int" -> result[intPreferencesKey(name)] = Math.toIntExact(value as Long)
        }
    }
    return result.toPreferences()
}

private fun JsonWriter.fields(values: Fields) {
    beginObject()
    for ((key, field) in values) {
        name(key)
        when (field) {
            null -> nullValue()
            is String -> value(field)
            is Number -> value(field)
            is Boolean -> value(field)
            else -> error("Unknown field type")
        }
    }
    endObject()
}

internal fun BackupImage.write(output: OutputStream) {
    JsonWriter(output.writer()).use { json ->
        json.beginObject()
        json.name("formatVersion").value(1L)
        json.name("appVersion").value(appVersion)
        json.name("versionCode").value(appCode.toLong())
        json.name("exportedAt").value(exportedAt)
        json.name("counts").fields(counts)
        val values = settings.asMap().mapKeys { it.key.name }
        require(settingTypes.keys.containsAll(values.keys))
        json.name("settings").fields(settingTypes.mapValues { values[it.key] })
        json.name("tables").beginObject()
        for (name in tableNames) {
            json.name(name).beginArray()
            tables.getValue(name).forEach { json.fields(it) }
            json.endArray()
        }
        json.endObject()
        json.endObject()
    }
}

private fun <T> JsonReader.objectMap(read: JsonReader.(String) -> T): Map<String, T> {
    beginObject()
    val fields = linkedMapOf<String, T>()
    while (hasNext()) {
        val key = nextName()
        require(key !in fields)
        fields[key] = read(key)
    }
    endObject()
    return fields
}

private fun JsonReader.scalar(): Any? = when (peek()) {
    JsonToken.NULL -> { nextNull(); null }
    JsonToken.BOOLEAN -> nextBoolean()
    JsonToken.NUMBER -> nextString().toLong()
    JsonToken.STRING -> nextString()
    else -> error("Expected a single value")
}

private fun JsonReader.tables(): Tables = objectMap { name ->
    require(name in tableNames)
    beginArray()
    val rows = buildList { while (hasNext()) add(objectMap { scalar() }) }
    endArray()
    rows
}

internal class NewerBackup : IllegalArgumentException()

internal fun readBackup(input: InputStream): BackupImage =
    JsonReader(InputStreamReader(input, Charsets.UTF_8.newDecoder())).use { json ->
        var tables: Tables? = null
        var counts: Fields? = null
        var settings: Preferences? = null
        val header = json.objectMap { key ->
            when (key) {
                "counts" -> { counts = objectMap { scalar() }; null }
                "tables" -> { tables = tables(); null }
                "settings" -> { settings = objectMap { scalar() }.preferences(); null }
                "formatVersion", "appVersion", "versionCode", "exportedAt" -> scalar()
                else -> error("Unknown section")
            }
        }
        require(json.peek() == JsonToken.END_DOCUMENT && header["formatVersion"] == 1L)
        val code = Math.toIntExact(header["versionCode"] as Long)
        val version = header["appVersion"] as String
        fun parts(name: String) = name.split('.').map { it.toInt().also { part -> require(part >= 0) } }
            .also { require(it.size == 3) }
        val delta = parts(version).zip(parts(BuildConfig.VERSION_NAME)).firstOrNull { it.first != it.second }
        if (code > BuildConfig.VERSION_CODE || (delta != null && delta.first > delta.second)) throw NewerBackup()
        val image = BackupImage(header["exportedAt"] as Long, requireNotNull(tables), requireNotNull(settings), version, code)
        require(code > 0 && image.exportedAt >= 0 && image.counts == counts)
        image.validate()
        image
    }
