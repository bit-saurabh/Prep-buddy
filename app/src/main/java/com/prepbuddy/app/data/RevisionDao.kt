package com.prepbuddy.app.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

internal const val ENROL = "ENROL"
internal const val REVISION_SEED = 2L

internal data class ReviewWithTitle(@Embedded val log: RevisionLogRow, val title: String)

@Dao
internal interface RevisionDao {
    @Query("SELECT * FROM revision_items")
    fun observe(): Flow<List<RevisionItemRow>>

    @Query("SELECT * FROM revision_items WHERE nodeId = :id")
    suspend fun get(id: Long): RevisionItemRow?

    @Query("SELECT nodeId FROM revision_log UNION SELECT nodeId FROM revision_items")
    suspend fun known(): List<Long>

    @Query("SELECT * FROM seed_state WHERE id = $REVISION_SEED")
    suspend fun marker(): SeedState?

    @Insert suspend fun add(item: RevisionItemRow)
    @Update suspend fun update(item: RevisionItemRow)
    @Insert suspend fun log(row: RevisionLogRow): Long

    @Query("DELETE FROM revision_items WHERE nodeId = :id")
    suspend fun remove(id: Long)

    @Query("SELECT id FROM revision_log WHERE nodeId = :id AND rating = '$ENROL'")
    suspend fun enrolmentIds(id: Long): List<Long>

    @Query("DELETE FROM revision_log WHERE nodeId = :id AND id >= :first AND (:next IS NULL OR id < :next)")
    suspend fun removeLogs(id: Long, first: Long, next: Long?)

    @Query("""
        SELECT revision_log.*, COALESCE(nodes.titleOverride, nodes.title) AS title
        FROM revision_log JOIN nodes ON nodes.id = revision_log.nodeId
        WHERE rating != '$ENROL' ORDER BY revisedAt DESC, revision_log.id DESC
    """)
    fun history(): Flow<List<ReviewWithTitle>>

    @Query("SELECT * FROM revision_log ORDER BY id")
    suspend fun logs(): List<RevisionLogRow>
}
