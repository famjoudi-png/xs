package com.example.remixstudio.di

import android.content.Context
import androidx.room.Room
import com.example.remixstudio.data.local.XStudioDatabase
import com.example.remixstudio.data.local.dao.ProjectDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * DatabaseModule
 *
 * Hilt module providing Room database and DAO instances.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): XStudioDatabase {
        return Room.databaseBuilder(
            context,
            XStudioDatabase::class.java,
            XStudioDatabase.DATABASE_NAME
        )
            .addMigrations(*XStudioDatabase.MIGRATIONS)
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideProjectDao(database: XStudioDatabase): ProjectDao {
        return database.projectDao()
    }

    @Provides
    fun provideProjectActivityDao(database: XStudioDatabase): com.example.remixstudio.data.local.dao.ProjectActivityDao {
        return database.projectActivityDao()
    }

    @Provides
    fun provideCreativeProjectDao(database: XStudioDatabase): com.example.remixstudio.data.local.dao.CreativeProjectDao {
        return database.creativeProjectDao()
    }

    @Provides
    fun provideTagDao(database: XStudioDatabase): com.example.remixstudio.data.local.dao.TagDao {
        return database.tagDao()
    }

    @Provides
    fun provideDraftDao(database: XStudioDatabase): com.example.remixstudio.data.local.dao.DraftDao {
        return database.draftDao()
    }
}
