package com.example.remixstudio.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * ProjectEntity
 *
 * Room table entity for persisting project metadata locally to support
 * offline access, real-time synchronization with Firestore, conflict resolution,
 * and AI voice insights.
 */
@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val hubName: String,
    val category: String = "Brand Strategy",
    val status: String = "ACTIVE",
    val tags: String = "",
    val syncStatus: String = "SYNCED", // "SYNCED", "PENDING_SYNC", "CONFLICT_RESOLVED"
    val aiInsights: String = "",
    val collaboratorCount: Int = 1,
    val creationTimestamp: Long = System.currentTimeMillis(),
    val metadata: String = "{}",
    val updatedAt: Long = System.currentTimeMillis(),
    val isSynced: Boolean = true
)

