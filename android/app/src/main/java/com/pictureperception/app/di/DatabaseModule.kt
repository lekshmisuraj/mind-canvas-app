package com.pictureperception.app.di

import android.content.Context
import androidx.room.Room
import com.pictureperception.app.data.database.AppDatabase
import com.pictureperception.app.data.database.dao.EvaluationDao
import com.pictureperception.app.data.database.dao.PendingStoryDao
import com.pictureperception.app.data.database.dao.PictureDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    
    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        )
            .fallbackToDestructiveMigration()
            .build()
    }
    
    @Provides
    fun providePictureDao(database: AppDatabase): PictureDao {
        return database.pictureDao()
    }
    
    @Provides
    fun provideEvaluationDao(database: AppDatabase): EvaluationDao {
        return database.evaluationDao()
    }
    
    @Provides
    fun providePendingStoryDao(database: AppDatabase): PendingStoryDao {
        return database.pendingStoryDao()
    }
}