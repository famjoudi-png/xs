package com.example.remixstudio.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * DraftEntity
 *
 * Room database table representing offline creative drafts created by users.
 * Allows users to store creative work locally with offline persistence,
 * AI prompts, content sections, and tags before synchronizing with Firebase Firestore.
 */
@Entity(tableName = "drafts")
data class DraftEntity(
    @PrimaryKey val id: String,
    val userId: String = "",
    val projectId: String = "",
    val title: String,
    val description: String = "",
    val hubName: String = "X_CREATIVE",
    val category: String = "Brand Strategy",
    val content: String = "",
    val aiPromptUsed: String = "",
    val tags: String = "",
    val isSynced: Boolean = false,
    val syncStatus: String = "DRAFT_LOCAL", // "DRAFT_LOCAL", "SYNC_PENDING", "SYNCED"
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
