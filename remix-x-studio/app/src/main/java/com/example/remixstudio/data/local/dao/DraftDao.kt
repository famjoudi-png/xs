package com.example.remixstudio.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.remixstudio.data.local.entity.DraftEntity
import kotlinx.coroutines.flow.Flow

/**
 * DraftDao
 *
 * Data Access Object providing reactive Flow queries and CRUD operations
 * for offline creative drafts stored in Room database.
 */
@Dao
interface DraftDao {

    @Query("SELECT * FROM drafts ORDER BY updatedAt DESC")
    fun getAllDraftsFlow(): Flow<List<DraftEntity>>

    @Query("SELECT * FROM drafts WHERE userId = :userId ORDER BY updatedAt DESC")
    fun getDraftsByUserIdFlow(userId: String): Flow<List<DraftEntity>>

    @Query("SELECT * FROM drafts WHERE id = :id LIMIT 1")
    fun getDraftByIdFlow(id: String): Flow<DraftEntity?>

    @Query("SELECT * FROM drafts WHERE id = :id LIMIT 1")
    suspend fun getDraftById(id: String): DraftEntity?

    @Query("SELECT * FROM drafts WHERE isSynced = 0 ORDER BY updatedAt ASC")
    fun getUnsyncedDraftsFlow(): Flow<List<DraftEntity>>

    @Query("SELECT * FROM drafts WHERE isSynced = 0")
    suspend fun getUnsyncedDrafts(): List<DraftEntity>

    @Query("SELECT COUNT(*) FROM drafts WHERE isSynced = 0")
    fun getUnsyncedDraftCountFlow(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDraft(draft: DraftEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDrafts(drafts: List<DraftEntity>)

    @Update
    suspend fun updateDraft(draft: DraftEntity)

    @Delete
    suspend fun deleteDraft(draft: DraftEntity)

    @Query("DELETE FROM drafts WHERE id = :id")
    suspend fun deleteDraftById(id: String)

    @Query("UPDATE drafts SET isSynced = 1, syncStatus = 'SYNCED', updatedAt = :syncTimestamp WHERE id = :id")
    suspend fun markDraftAsSynced(id: String, syncTimestamp: Long = System.currentTimeMillis())

    @Query("DELETE FROM drafts")
    suspend fun clearAllDrafts()
}
