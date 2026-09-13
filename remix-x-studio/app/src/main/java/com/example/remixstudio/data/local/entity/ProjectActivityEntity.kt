package com.example.remixstudio.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * ProjectActivityEntity
 *
 * Tracks project modification history and audit log over time in Room database.
 */
@Entity(tableName = "project_activities")
data class ProjectActivityEntity(
    @PrimaryKey
    val id: String,
    val projectId: String,
    val actionType: String, // CREATED, EDITED, SYNCED, AI_REMIX, EXPORTED
    val description: String,
    val timestamp: Long = System.currentTimeMillis()
)
