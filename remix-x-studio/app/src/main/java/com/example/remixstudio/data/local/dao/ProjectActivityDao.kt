package com.example.remixstudio.data.local.dao

import androidx.room.*
import com.example.remixstudio.data.local.entity.ProjectActivityEntity
import kotlinx.coroutines.flow.Flow

/**
 * ProjectActivityDao
 *
 * Data Access Object managing SQLite operations for project activity log history.
 */
@Dao
interface ProjectActivityDao {

    @Query("SELECT * FROM project_activities WHERE projectId = :projectId ORDER BY timestamp DESC")
    fun getActivitiesForProjectFlow(projectId: String): Flow<List<ProjectActivityEntity>>

    @Query("SELECT * FROM project_activities ORDER BY timestamp DESC")
    fun getAllActivitiesFlow(): Flow<List<ProjectActivityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivity(activity: ProjectActivityEntity)

    @Query("DELETE FROM project_activities WHERE projectId = :projectId")
    suspend fun deleteActivitiesForProject(projectId: String)
}
