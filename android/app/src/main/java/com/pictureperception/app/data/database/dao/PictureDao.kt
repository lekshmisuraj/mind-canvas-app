package com.pictureperception.app.data.database.dao

import androidx.room.*
import com.pictureperception.app.data.database.entity.PictureEntity
import com.pictureperception.app.domain.model.PictureCategory
import kotlinx.coroutines.flow.Flow

@Dao
interface PictureDao {
    
    @Query("SELECT * FROM pictures ORDER BY orderIndex")
    fun getAllPictures(): Flow<List<PictureEntity>>
    
    @Query("SELECT * FROM pictures ORDER BY orderIndex")
    suspend fun getAllPicturesSync(): List<PictureEntity>
    
    @Query("SELECT * FROM pictures WHERE category = :category ORDER BY orderIndex")
    suspend fun getPicturesByCategory(category: PictureCategory): List<PictureEntity>
    
    @Query("SELECT * FROM pictures WHERE id = :id")
    suspend fun getPictureById(id: String): PictureEntity?
    
    @Query("SELECT * FROM pictures ORDER BY RANDOM() LIMIT 1")
    suspend fun getRandomPicture(): PictureEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPictures(pictures: List<PictureEntity>)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPicture(picture: PictureEntity)
    
    @Update
    suspend fun updatePicture(picture: PictureEntity)
    
    @Delete
    suspend fun deletePicture(picture: PictureEntity)
    
    @Query("DELETE FROM pictures")
    suspend fun deleteAllPictures()
}