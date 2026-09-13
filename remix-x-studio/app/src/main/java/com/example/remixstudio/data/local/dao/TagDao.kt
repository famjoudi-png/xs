package com.example.remixstudio.data.local.dao

import androidx.room.*
import com.example.remixstudio.data.local.entity.TagEntity
import kotlinx.coroutines.flow.Flow

/**
 * TagDao
 *
 * Data Access Object for managing project tags in Room.
 */
@Dao
interface TagDao {
    @Query("SELECT * FROM project_tags WHERE projectId = :projectId")
    fun getTagsForProjectFlow(projectId: String): Flow<List<TagEntity>>

    @Query("SELECT * FROM project_tags WHERE projectId = :projectId")
    suspend fun getTagsForProject(projectId: String): List<TagEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTag(tag: TagEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTags(tags: List<TagEntity>)

    @Delete
    suspend fun deleteTag(tag: TagEntity)

    @Query("DELETE FROM project_tags WHERE projectId = :projectId")
    suspend fun deleteTagsForProject(projectId: String)
}
