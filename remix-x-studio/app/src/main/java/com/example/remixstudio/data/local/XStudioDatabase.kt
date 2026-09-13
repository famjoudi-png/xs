package com.example.remixstudio.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.remixstudio.data.local.dao.CreativeProjectDao
import com.example.remixstudio.data.local.dao.DraftDao
import com.example.remixstudio.data.local.dao.ProjectActivityDao
import com.example.remixstudio.data.local.dao.ProjectDao
import com.example.remixstudio.data.local.dao.TagDao
import com.example.remixstudio.data.local.entity.CreativeProjectEntity
import com.example.remixstudio.data.local.entity.DraftEntity
import com.example.remixstudio.data.local.entity.ProjectActivityEntity
import com.example.remixstudio.data.local.entity.ProjectEntity
import com.example.remixstudio.data.local.entity.TagEntity

/**
 * XStudioDatabase
 *
 * Primary Room Database instance for X Studio local persistence.
 */
@Database(
    entities = [ProjectEntity::class, ProjectActivityEntity::class, CreativeProjectEntity::class, TagEntity::class, DraftEntity::class],
    version = 8,
    exportSchema = false
)
abstract class XStudioDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao
    abstract fun projectActivityDao(): ProjectActivityDao
    abstract fun creativeProjectDao(): CreativeProjectDao
    abstract fun tagDao(): TagDao
    abstract fun draftDao(): DraftDao

    companion object {
        const val DATABASE_NAME = "x_studio_db"
        val MIGRATIONS = DatabaseMigrations.ALL_MIGRATIONS
    }
}

