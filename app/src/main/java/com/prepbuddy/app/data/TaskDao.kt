package com.prepbuddy.app.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

internal data class TaskWithDates(
    @Embedded val task: TaskRow,
    @Relation(parentColumn = "id", entityColumn = "taskId")
    val dates: List<TaskCompletionRow>,
)

internal data class ListWithItems(
    @Embedded val list: ChecklistRow,
    @Relation(parentColumn = "id", entityColumn = "checklistId")
    val items: List<ChecklistItemRow>,
)

@Dao
internal interface TaskDao {
    @Transaction
    @Query("SELECT * FROM tasks WHERE deletedAt IS NULL ORDER BY id")
    fun tasks(): Flow<List<TaskWithDates>>

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun task(id: Long): TaskRow?

    @Insert suspend fun insert(row: TaskRow): Long
    @Update suspend fun update(row: TaskRow)
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun complete(row: TaskCompletionRow)

    @Query("DELETE FROM task_completions WHERE taskId = :id AND localDate = :date")
    suspend fun uncheck(id: Long, date: String)

    @Transaction
    @Query("SELECT * FROM checklists WHERE deletedAt IS NULL ORDER BY id")
    fun lists(): Flow<List<ListWithItems>>

    @Transaction
    @Query("SELECT * FROM checklists WHERE id = :id")
    suspend fun checklist(id: Long): ListWithItems

    @Insert suspend fun insert(row: ChecklistRow): Long
    @Update suspend fun update(row: ChecklistRow)
    @Insert suspend fun insert(row: ChecklistItemRow): Long
    @Update suspend fun update(row: ChecklistItemRow)
    @Delete suspend fun delete(row: ChecklistItemRow)
    @Insert suspend fun insert(row: ChecklistRunRow): Long

    @Query("SELECT * FROM checklist_runs WHERE checklistId = :id")
    suspend fun runs(id: Long): List<ChecklistRunRow>

    @Query("DELETE FROM checklist_runs WHERE id = :runId")
    suspend fun removeRun(runId: Long)
}
