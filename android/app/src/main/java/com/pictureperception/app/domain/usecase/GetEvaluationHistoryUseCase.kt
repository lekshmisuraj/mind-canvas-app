package com.pictureperception.app.domain.usecase

import com.pictureperception.app.domain.model.Evaluation
import com.pictureperception.app.domain.repository.EvaluationRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetEvaluationHistoryUseCase @Inject constructor(
    private val evaluationRepository: EvaluationRepository
) {
    operator fun invoke(): Flow<List<Evaluation>> {
        return evaluationRepository.getEvaluationHistory()
    }
    
    suspend fun getEvaluationById(id: String): Evaluation? {
        return evaluationRepository.getEvaluationById(id)
    }
}