package com.pictureperception.app.domain.usecase

import com.pictureperception.app.domain.model.Evaluation
import com.pictureperception.app.domain.repository.EvaluationRepository
import java.io.File
import javax.inject.Inject

class SubmitStoryUseCase @Inject constructor(
    private val evaluationRepository: EvaluationRepository
) {
    suspend operator fun invoke(
        pictureId: String,
        story: String,
        audioFile: File? = null
    ): Result<Evaluation> {
        return if (story.trim().length < 10) {
            Result.failure(Exception("Story is too short. Please provide more details."))
        } else {
            evaluationRepository.submitStoryForEvaluation(pictureId, story, audioFile)
        }
    }
}