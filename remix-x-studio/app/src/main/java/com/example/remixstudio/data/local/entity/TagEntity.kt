package com.example.remixstudio.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * TagEntity
 *
 * Represents a Tag associated with a [CreativeProjectEntity] in a one-to-many relationship.
 */
@Entity(
    tableName = "project_tags",
    foreignKeys = [
        ForeignKey(
            entity = CreativeProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["projectId"])]
)
data class TagEntity(
    @PrimaryKey val id: String,
    val projectId: String,
    val tagName: String
)
