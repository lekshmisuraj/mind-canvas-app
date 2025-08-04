package com.pictureperception.app.domain.repository

import com.pictureperception.app.domain.model.Evaluation
import kotlinx.coroutines.flow.Flow
import java.io.File

interface EvaluationRepository {
    suspend fun submitStoryForEvaluation(
        pictureId: String,
        story: String,
        audioFile: File? = null
    ): Result<Evaluation>
    
    fun getEvaluationHistory(): Flow<List<Evaluation>>
    
    suspend fun getEvaluationById(id: String): Evaluation?
    
    suspend fun deleteEvaluation(id: String): Result<Unit>
    
    suspend fun syncPendingEvaluations(): Result<Int>
}