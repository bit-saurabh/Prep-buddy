package com.prepbuddy.app.data

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

internal data class NodeWithState(@Embedded val node: NodeRow, @Embedded val leaf: LeafRow?)

private const val TREE = """
    SELECT nodes.*, leaf_progress.* FROM nodes
    LEFT JOIN leaf_progress ON nodeId = nodes.id
    ORDER BY position, nodes.id
"""

@Dao
internal interface StudyDao {
    @Query(TREE)
    fun observe(): Flow<List<NodeWithState>>

    @Query(TREE)
    suspend fun snapshot(): List<NodeWithState>

    @Insert
    suspend fun insert(row: NodeRow): Long

    @Update
    suspend fun update(rows: List<NodeRow>)

    @Upsert
    suspend fun saveLeaves(rows: List<LeafRow>)

    @Query("DELETE FROM leaf_progress WHERE nodeId IN (:ids)")
    suspend fun clearLeaves(ids: List<Long>)

    @Query("SELECT * FROM seed_state WHERE id = 1")
    suspend fun seedState(): SeedState?

    @Upsert
    suspend fun setSeedState(state: SeedState)
}
