package com.example.remixstudio.data.local.dao

import androidx.room.*
import com.example.remixstudio.data.local.entity.CreativeProjectEntity
import com.example.remixstudio.data.local.relation.CreativeProjectWithTags
import kotlinx.coroutines.flow.Flow

/**
 * CreativeProjectDao
 *
 * Data Access Object for CRUD operations on [CreativeProjectEntity] in Room.
 */
@Dao
interface CreativeProjectDao {

    @Query("SELECT * FROM creative_projects ORDER BY displayOrder ASC, updatedAt DESC")
    fun getAllProjectsFlow(): Flow<List<CreativeProjectEntity>>

    @Transaction
    @Query("SELECT * FROM creative_projects ORDER BY displayOrder ASC, updatedAt DESC")
    fun getProjectsWithTagsFlow(): Flow<List<CreativeProjectWithTags>>

    @Transaction
    @Query("SELECT DISTINCT creative_projects.* FROM creative_projects LEFT JOIN project_tags ON creative_projects.id = project_tags.projectId WHERE creative_projects.title LIKE '%' || :query || '%' OR creative_projects.description LIKE '%' || :query || '%' OR creative_projects.category LIKE '%' || :query || '%' OR project_tags.tagName LIKE '%' || :query || '%' ORDER BY displayOrder ASC, updatedAt DESC")
    fun searchProjectsWithTags(query: String): Flow<List<CreativeProjectWithTags>>

    @Transaction
    @Query("SELECT * FROM creative_projects WHERE id = :id")
    suspend fun getProjectWithTagsById(id: String): CreativeProjectWithTags?

    @Query("SELECT * FROM creative_projects WHERE id = :id")
    suspend fun getProjectById(id: String): CreativeProjectEntity?

    @Query("UPDATE creative_projects SET displayOrder = :order, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateProjectOrder(id: String, order: Int, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE creative_projects SET moodBoardImageUrl = :imageUrl, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateProjectMoodBoard(id: String, imageUrl: String, updatedAt: Long = System.currentTimeMillis())

    @Query("SELECT * FROM creative_projects WHERE userId = :userId ORDER BY updatedAt DESC")
    fun getProjectsByUserFlow(userId: String): Flow<List<CreativeProjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: CreativeProjectEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProjects(projects: List<CreativeProjectEntity>)

    @Update
    suspend fun updateProject(project: CreativeProjectEntity)

    @Delete
    suspend fun deleteProject(project: CreativeProjectEntity)

    @Query("DELETE FROM creative_projects WHERE id = :id")
    suspend fun deleteProjectById(id: String)

    @Query("DELETE FROM creative_projects")
    suspend fun deleteAllProjects()
}
