package com.pictureperception.app.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.pictureperception.app.data.database.dao.EvaluationDao
import com.pictureperception.app.data.database.dao.PendingStoryDao
import com.pictureperception.app.data.database.dao.PictureDao
import com.pictureperception.app.data.database.entity.EvaluationEntity
import com.pictureperception.app.data.database.entity.PendingStoryEntity
import com.pictureperception.app.data.database.entity.PictureEntity

@Database(
    entities = [
        PictureEntity::class,
        EvaluationEntity::class,
        PendingStoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun pictureDao(): PictureDao
    abstract fun evaluationDao(): EvaluationDao
    abstract fun pendingStoryDao(): PendingStoryDao
    
    companion object {
        const val DATABASE_NAME = "picture_perception_db"
    }
}