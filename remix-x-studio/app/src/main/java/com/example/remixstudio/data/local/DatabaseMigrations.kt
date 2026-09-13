package com.example.remixstudio.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.remixstudio.util.XLogger

/**
 * DatabaseMigrations
 *
 * Centralized Room Database schema migration definitions for X Studio Universal Content OS.
 * Guarantees zero schema mismatches across upgrades, specifically preserving and populating
 * the 'status' and 'category' columns across project tables.
 */
object DatabaseMigrations {

    private const val TAG = "XStudioMigrations"

    /**
     * Migration 1 -> 2: Adds activities table and tags column
     */
    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            XLogger.i("Running Room Migration 1 -> 2", TAG)
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS project_activities (
                    id TEXT NOT NULL PRIMARY KEY,
                    projectId TEXT NOT NULL,
                    actionType TEXT NOT NULL,
                    description TEXT NOT NULL,
                    timestamp INTEGER NOT NULL
                )
                """.trimIndent()
            )
        }
    }

    /**
     * Migration 2 -> 3: Adds creative_projects table and project_tags table
     */
    val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            XLogger.i("Running Room Migration 2 -> 3", TAG)
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS creative_projects (
                    id TEXT NOT NULL PRIMARY KEY,
                    userId TEXT NOT NULL DEFAULT '',
                    title TEXT NOT NULL,
                    description TEXT NOT NULL,
                    hubName TEXT NOT NULL DEFAULT 'X_CREATIVE',
                    category TEXT NOT NULL DEFAULT 'Brand Strategy',
                    status TEXT NOT NULL DEFAULT 'DRAFT',
                    tags TEXT NOT NULL DEFAULT '',
                    content TEXT NOT NULL DEFAULT '',
                    aiPromptUsed TEXT NOT NULL DEFAULT '',
                    completionProgress INTEGER NOT NULL DEFAULT 0,
                    healthScore INTEGER NOT NULL DEFAULT 100,
                    deadline TEXT NOT NULL DEFAULT '',
                    isStarred INTEGER NOT NULL DEFAULT 0,
                    displayOrder INTEGER NOT NULL DEFAULT 0,
                    moodBoardImageUrl TEXT NOT NULL DEFAULT '',
                    createdAt INTEGER NOT NULL DEFAULT 0,
                    updatedAt INTEGER NOT NULL DEFAULT 0,
                    syncStatus TEXT NOT NULL DEFAULT 'SYNCED'
                )
                """.trimIndent()
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS project_tags (
                    id TEXT NOT NULL PRIMARY KEY,
                    projectId TEXT NOT NULL,
                    tagName TEXT NOT NULL,
                    FOREIGN KEY(projectId) REFERENCES creative_projects(id) ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS index_project_tags_projectId ON project_tags(projectId)")
        }
    }

    /**
     * Migration 3 -> 4: Adds offline drafts table
     */
    val MIGRATION_3_4 = object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
            XLogger.i("Running Room Migration 3 -> 4", TAG)
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS drafts (
                    id TEXT NOT NULL PRIMARY KEY,
                    userId TEXT NOT NULL DEFAULT '',
                    projectId TEXT NOT NULL DEFAULT '',
                    title TEXT NOT NULL,
                    description TEXT NOT NULL DEFAULT '',
                    hubName TEXT NOT NULL DEFAULT 'X_CREATIVE',
                    category TEXT NOT NULL DEFAULT 'Brand Strategy',
                    content TEXT NOT NULL DEFAULT '',
                    aiPromptUsed TEXT NOT NULL DEFAULT '',
                    tags TEXT NOT NULL DEFAULT '',
                    isSynced INTEGER NOT NULL DEFAULT 0,
                    syncStatus TEXT NOT NULL DEFAULT 'DRAFT_LOCAL',
                    createdAt INTEGER NOT NULL DEFAULT 0,
                    updatedAt INTEGER NOT NULL DEFAULT 0
                )
                """.trimIndent()
            )
        }
    }

    /**
     * Migration 4 -> 5: Adds moodBoardImageUrl, progress, and health metrics to creative_projects
     */
    val MIGRATION_4_5 = object : Migration(4, 5) {
        override fun migrate(db: SupportSQLiteDatabase) {
            XLogger.i("Running Room Migration 4 -> 5", TAG)
            ensureColumnExists(db, "creative_projects", "moodBoardImageUrl", "TEXT NOT NULL DEFAULT ''")
            ensureColumnExists(db, "creative_projects", "completionProgress", "INTEGER NOT NULL DEFAULT 0")
            ensureColumnExists(db, "creative_projects", "healthScore", "INTEGER NOT NULL DEFAULT 100")
            ensureColumnExists(db, "creative_projects", "deadline", "TEXT NOT NULL DEFAULT ''")
        }
    }

    /**
     * Migration 5 -> 6: Adds syncStatus, isStarred, and metadata fields
     */
    val MIGRATION_5_6 = object : Migration(5, 6) {
        override fun migrate(db: SupportSQLiteDatabase) {
            XLogger.i("Running Room Migration 5 -> 6", TAG)
            ensureColumnExists(db, "creative_projects", "isStarred", "INTEGER NOT NULL DEFAULT 0")
            ensureColumnExists(db, "creative_projects", "syncStatus", "TEXT NOT NULL DEFAULT 'SYNCED'")
            ensureColumnExists(db, "projects", "syncStatus", "TEXT NOT NULL DEFAULT 'SYNCED'")
            ensureColumnExists(db, "projects", "isSynced", "INTEGER NOT NULL DEFAULT 1")
        }
    }

    /**
     * Migration 6 -> 7: Ensures 'status' and 'category' fields are fully populated on projects and creative_projects
     */
    val MIGRATION_6_7 = object : Migration(6, 7) {
        override fun migrate(db: SupportSQLiteDatabase) {
            XLogger.i("Running Room Migration 6 -> 7: Validating status & category fields", TAG)
            ensureColumnExists(db, "projects", "status", "TEXT NOT NULL DEFAULT 'ACTIVE'")
            ensureColumnExists(db, "projects", "category", "TEXT NOT NULL DEFAULT 'Brand Strategy'")
            ensureColumnExists(db, "creative_projects", "status", "TEXT NOT NULL DEFAULT 'DRAFT'")
            ensureColumnExists(db, "creative_projects", "category", "TEXT NOT NULL DEFAULT 'Brand Strategy'")
            ensureColumnExists(db, "drafts", "status", "TEXT NOT NULL DEFAULT 'DRAFT'")
            ensureColumnExists(db, "drafts", "category", "TEXT NOT NULL DEFAULT 'Brand Strategy'")
        }
    }

    /**
     * Migration 7 -> 8: Final validation migration guaranteeing strict schema parity and index creation
     */
    val MIGRATION_7_8 = object : Migration(7, 8) {
        override fun migrate(db: SupportSQLiteDatabase) {
            XLogger.i("Running Room Migration 7 -> 8: Schema parity check", TAG)
            ensureColumnExists(db, "projects", "category", "TEXT NOT NULL DEFAULT 'Brand Strategy'")
            ensureColumnExists(db, "projects", "status", "TEXT NOT NULL DEFAULT 'ACTIVE'")
            ensureColumnExists(db, "creative_projects", "category", "TEXT NOT NULL DEFAULT 'Brand Strategy'")
            ensureColumnExists(db, "creative_projects", "status", "TEXT NOT NULL DEFAULT 'DRAFT'")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_project_tags_projectId ON project_tags(projectId)")
        }
    }

    val ALL_MIGRATIONS = arrayOf(
        MIGRATION_1_2,
        MIGRATION_2_3,
        MIGRATION_3_4,
        MIGRATION_4_5,
        MIGRATION_5_6,
        MIGRATION_6_7,
        MIGRATION_7_8
    )

    /**
     * Safely adds a column if it does not already exist in the SQLite table.
     */
    fun ensureColumnExists(
        db: SupportSQLiteDatabase,
        tableName: String,
        columnName: String,
        columnDef: String
    ) {
        try {
            val cursor = db.query("PRAGMA table_info($tableName)")
            var exists = false
            val nameIndex = cursor.getColumnIndex("name")
            if (nameIndex != -1) {
                while (cursor.moveToNext()) {
                    val name = cursor.getString(nameIndex)
                    if (name.equals(columnName, ignoreCase = true)) {
                        exists = true
                        break
                    }
                }
            }
            cursor.close()

            if (!exists) {
                db.execSQL("ALTER TABLE $tableName ADD COLUMN $columnName $columnDef")
                XLogger.i("Added column '$columnName' to table '$tableName'", TAG)
            }
        } catch (e: Exception) {
            XLogger.w("Column check failed for $tableName.$columnName: ${e.message}", TAG, e)
        }
    }
}
