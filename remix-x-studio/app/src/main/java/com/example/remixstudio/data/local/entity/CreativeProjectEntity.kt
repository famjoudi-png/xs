package com.example.remixstudio.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * CreativeProjectEntity
 *
 * Room database entity representing creative projects with full CRUD support,
 * category/hub classification, progress tracking, and tags.
 */
@Entity(tableName = "creative_projects")
data class CreativeProjectEntity(
    @PrimaryKey val id: String,
    val userId: String = "",
    val title: String,
    val description: String,
    val hubName: String = "X_CREATIVE",
    val category: String = "Brand Strategy",
    val status: String = "DRAFT",
    val tags: String = "",
    val content: String = "",
    val aiPromptUsed: String = "",
    val completionProgress: Int = 0,
    val healthScore: Int = 100,
    val deadline: String = "",
    val isStarred: Boolean = false,
    val displayOrder: Int = 0,
    val moodBoardImageUrl: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val syncStatus: String = "SYNCED"
)
