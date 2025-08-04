package com.pictureperception.app.data.repository

import com.pictureperception.app.data.api.PsychEvalApiService
import com.pictureperception.app.data.api.dto.EvaluationRequestDto
import com.pictureperception.app.data.database.dao.EvaluationDao
import com.pictureperception.app.data.database.dao.PendingStoryDao
import com.pictureperception.app.data.database.entity.EvaluationEntity
import com.pictureperception.app.data.database.entity.PendingStoryEntity
import com.pictureperception.app.data.preferences.UserPreferencesManager
import com.pictureperception.app.domain.model.Evaluation
import com.pictureperception.app.domain.repository.EvaluationRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

class EvaluationRepositoryImpl @Inject constructor(
    private val apiService: PsychEvalApiService,
    private val evaluationDao: EvaluationDao,
    private val pendingStoryDao: PendingStoryDao,
    private val userPreferencesManager: UserPreferencesManager
) : EvaluationRepository {
    
    override suspend fun submitStoryForEvaluation(
        pictureId: String,
        story: String,
        audioFile: File?
    ): Result<Evaluation> {
        return withContext(Dispatchers.IO) {
            try {
                val userId = userPreferencesManager.getUserId()
                val request = EvaluationRequestDto(
                    story = story,
                    userId = userId,
                    pictureId = pictureId
                )
                
                val response = apiService.evaluateStory(request)
                
                if (response.isSuccessful && response.body()?.success == true) {
                    val responseBody = response.body()!!
                    val evaluationDto = responseBody.evaluation!!
                    var evaluation = evaluationDto.toDomain(pictureId, userId, story)
                    
                    // Update evaluation time from response metadata if available
                    responseBody.metadata?.evaluationTimeSeconds?.let { time ->
                        evaluation = evaluation.copy(evaluationTime = time)
                    }
                    
                    // Save to local database
                    evaluationDao.insertEvaluation(EvaluationEntity.fromDomain(evaluation))
                    
                    Result.success(evaluation)
                } else {
                    // Queue for later if failed
                    queueStoryForLater(pictureId, story, audioFile)
                    Result.failure(Exception("API Error: ${response.body()?.error ?: response.message()}"))
                }
            } catch (e: Exception) {
                // Queue for later if network error
                queueStoryForLater(pictureId, story, audioFile)
                Result.failure(e)
            }
        }
    }
    
    override fun getEvaluationHistory(): Flow<List<Evaluation>> {
        return evaluationDao.getAllEvaluations()
            .map { entities -> entities.map { it.toDomain() } }
            .flowOn(Dispatchers.IO)
    }
    
    override suspend fun getEvaluationById(id: String): Evaluation? {
        return withContext(Dispatchers.IO) {
            evaluationDao.getEvaluationById(id)?.toDomain()
        }
    }
    
    override suspend fun deleteEvaluation(id: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                evaluationDao.deleteEvaluationById(id)
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    override suspend fun syncPendingEvaluations(): Result<Int> {
        return withContext(Dispatchers.IO) {
            var successCount = 0
            val pendingStories = pendingStoryDao.getAllPendingStories()
            
            for (pendingStory in pendingStories) {
                try {
                    val audioFile = pendingStory.audioFilePath?.let { File(it) }
                    val result = submitStoryForEvaluation(
                        pendingStory.pictureId,
                        pendingStory.storyText,
                        audioFile
                    )
                    
                    if (result.isSuccess) {
                        pendingStoryDao.deletePendingStory(pendingStory)
                        successCount++
                    } else {
                        // Update retry count
                        if (pendingStory.retryCount < 3) {
                            pendingStoryDao.updateRetryCount(
                                pendingStory.id,
                                pendingStory.retryCount + 1
                            )
                        }
                    }
                } catch (e: Exception) {
                    // Log error but continue with other stories
                }
            }
            
            Result.success(successCount)
        }
    }
    
    private suspend fun queueStoryForLater(
        pictureId: String,
        story: String,
        audioFile: File?
    ) {
        val pendingStory = PendingStoryEntity(
            pictureId = pictureId,
            storyText = story,
            audioFilePath = audioFile?.absolutePath
        )
        pendingStoryDao.insertPendingStory(pendingStory)
    }
}