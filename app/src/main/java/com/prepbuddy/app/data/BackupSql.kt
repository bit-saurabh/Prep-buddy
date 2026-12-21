package com.prepbuddy.app.data

import androidx.sqlite.db.SupportSQLiteDatabase

// Called only on the Room transaction thread. The row format preserves nulls and 64-bit IDs.
internal fun SupportSQLiteDatabase.captureTables(): Tables = tableNames.associateWith { table ->
    query("SELECT * FROM $table ORDER BY rowid").use { cursor ->
        val columns = cursor.columnNames
        buildList {
            while (cursor.moveToNext()) add(columns.mapIndexed { index, column ->
                column to when (cursor.getType(index)) {
                    android.database.Cursor.FIELD_TYPE_NULL -> null
                    android.database.Cursor.FIELD_TYPE_INTEGER -> cursor.getLong(index)
                    android.database.Cursor.FIELD_TYPE_STRING -> cursor.getString(index)
                    else -> error("Unexpected column type")
                }
            }.toMap())
        }
    }
}

internal fun SupportSQLiteDatabase.replaceTables(tables: Tables) {
    for (table in tableNames.asReversed()) {
        // The self-reference is RESTRICT. Disconnect only inside the replacement transaction.
        if (table == "nodes") execSQL("UPDATE nodes SET parentId = NULL")
        execSQL("DELETE FROM $table")
    }
    for (table in tableNames) {
        val columns = columnsByTable.getValue(table).keys
        val sql = "INSERT INTO $table (${columns.joinToString()}) VALUES (${columns.joinToString { "?" }})"
        val rows = tables.getValue(table)
        val ordered = if (table == "nodes") rows.parentFirst() else rows
        compileStatement(sql).use { statement ->
            for (row in ordered) {
                columns.forEachIndexed { i, key ->
                    when (val value = row.getValue(key)) {
                        null -> statement.bindNull(i + 1)
                        is String -> statement.bindString(i + 1, value)
                        is Long -> statement.bindLong(i + 1, value)
                        else -> error("Invalid column")
                    }
                }
                statement.executeInsert()
            }
        }
    }
}
