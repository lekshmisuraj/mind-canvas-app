package com.pictureperception.app.data.database.dao

import androidx.room.*
import com.pictureperception.app.data.database.entity.PendingStoryEntity

@Dao
interface PendingStoryDao {
    
    @Query("SELECT * FROM pending_stories ORDER BY createdAt ASC")
    suspend fun getAllPendingStories(): List<PendingStoryEntity>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPendingStory(story: PendingStoryEntity)
    
    @Delete
    suspend fun deletePendingStory(story: PendingStoryEntity)
    
    @Query("DELETE FROM pending_stories WHERE id = :id")
    suspend fun deletePendingStoryById(id: String)
    
    @Query("UPDATE pending_stories SET retryCount = :retryCount WHERE id = :id")
    suspend fun updateRetryCount(id: String, retryCount: Int)
    
    @Query("DELETE FROM pending_stories WHERE retryCount >= 3")
    suspend fun deleteFailedStories()
}