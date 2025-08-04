package com.pictureperception.app.data.database.dao

import androidx.room.*
import com.pictureperception.app.data.database.entity.EvaluationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EvaluationDao {
    
    @Query("SELECT * FROM evaluations ORDER BY createdAt DESC")
    fun getAllEvaluations(): Flow<List<EvaluationEntity>>
    
    @Query("SELECT * FROM evaluations WHERE id = :id")
    suspend fun getEvaluationById(id: String): EvaluationEntity?
    
    @Query("SELECT * FROM evaluations WHERE userId = :userId ORDER BY createdAt DESC")
    fun getEvaluationsByUser(userId: String): Flow<List<EvaluationEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvaluation(evaluation: EvaluationEntity)
    
    @Update
    suspend fun updateEvaluation(evaluation: EvaluationEntity)
    
    @Delete
    suspend fun deleteEvaluation(evaluation: EvaluationEntity)
    
    @Query("DELETE FROM evaluations WHERE id = :id")
    suspend fun deleteEvaluationById(id: String)
    
    @Query("SELECT COUNT(*) FROM evaluations WHERE createdAt >= :startTime")
    suspend fun getEvaluationCountSince(startTime: Long): Int
}