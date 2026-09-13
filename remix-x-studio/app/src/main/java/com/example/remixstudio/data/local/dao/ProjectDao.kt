package com.example.remixstudio.data.local.dao

import androidx.room.*
import com.example.remixstudio.data.local.entity.ProjectEntity
import kotlinx.coroutines.flow.Flow

/**
 * ProjectDao
 *
 * Data Access Object managing SQLite operations for Room local cache layer.
 */
@Dao
interface ProjectDao {

    @Query("SELECT * FROM projects ORDER BY updatedAt DESC")
    fun getAllProjectsFlow(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects WHERE id = :id")
    suspend fun getProjectById(id: String): ProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: ProjectEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProjects(projects: List<ProjectEntity>)

    @Query("DELETE FROM projects WHERE id = :id")
    suspend fun deleteProjectById(id: String)

    @Query("SELECT * FROM projects WHERE isSynced = 0")
    suspend fun getUnsyncedProjects(): List<ProjectEntity>

    @Query("DELETE FROM projects")
    suspend fun clearAll()
}
