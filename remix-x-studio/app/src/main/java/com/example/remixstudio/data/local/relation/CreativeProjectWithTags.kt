package com.example.remixstudio.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.example.remixstudio.data.local.entity.CreativeProjectEntity
import com.example.remixstudio.data.local.entity.TagEntity

/**
 * CreativeProjectWithTags
 *
 * One-to-many relationship mapping between a [CreativeProjectEntity] and its associated [TagEntity] items.
 */
data class CreativeProjectWithTags(
    @Embedded val project: CreativeProjectEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "projectId"
    )
    val tags: List<TagEntity>
)
