package com.pictureperception.app.data.api.dto

import com.google.gson.annotations.SerializedName
import com.pictureperception.app.domain.model.*
import java.util.UUID

data class EvaluationRequestDto(
    @SerializedName("story")
    val story: String,
    @SerializedName("user_id")
    val userId: String? = null,
    @SerializedName("picture_id")
    val pictureId: String? = null
)

data class EvaluationResponseDto(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("evaluation")
    val evaluation: EvaluationDto?,
    @SerializedName("error")
    val error: String?,
    @SerializedName("metadata")
    val metadata: MetadataDto?
)

data class EvaluationDto(
    @SerializedName("emotional_tone")
    val emotionalTone: String,
    @SerializedName("emotional_intensity")
    val emotionalIntensity: Double,
    @SerializedName("personality_indicators")
    val personalityIndicators: PersonalityIndicatorsDto,
    @SerializedName("cognitive_patterns")
    val cognitivePatterns: List<String>,
    @SerializedName("key_themes")
    val keyThemes: List<String>,
    @SerializedName("brief_analysis")
    val briefAnalysis: String,
    @SerializedName("confidence_score")
    val confidenceScore: Double,
    @SerializedName("red_flags")
    val redFlags: List<String>,
    @SerializedName("metadata")
    val metadata: EvaluationMetadataDto
) {
    fun toDomain(pictureId: String, userId: String, storyText: String): Evaluation = Evaluation(
        id = UUID.randomUUID().toString(),
        pictureId = pictureId,
        userId = userId,
        storyText = storyText,
        emotionalTone = emotionalTone,
        emotionalIntensity = emotionalIntensity,
        personalityIndicators = personalityIndicators.toDomain(),
        cognitivePatterns = cognitivePatterns,
        keyThemes = keyThemes,
        briefAnalysis = briefAnalysis,
        confidenceScore = confidenceScore,
        redFlags = redFlags,
        evaluationTime = 0.0,  // Will be updated from response metadata
        createdAt = System.currentTimeMillis(),
        metadata = metadata.toDomain()
    )
}

data class PersonalityIndicatorsDto(
    @SerializedName("openness")
    val openness: String,  // "high", "moderate", "low"
    @SerializedName("conscientiousness")
    val conscientiousness: String,
    @SerializedName("extraversion")
    val extraversion: String,
    @SerializedName("agreeableness")
    val agreeableness: String,
    @SerializedName("neuroticism")
    val neuroticism: String
) {
    fun toDomain(): PersonalityIndicators = PersonalityIndicators(
        openness = mapToPersonalityLevel(openness),
        conscientiousness = mapToPersonalityLevel(conscientiousness),
        extraversion = mapToPersonalityLevel(extraversion),
        agreeableness = mapToPersonalityLevel(agreeableness),
        neuroticism = mapToPersonalityLevel(neuroticism)
    )
    
    private fun mapToPersonalityLevel(level: String): PersonalityLevel {
        val score = when(level.lowercase()) {
            "high" -> 0.8
            "moderate" -> 0.5
            "low" -> 0.2
            else -> 0.5
        }
        return PersonalityLevel(level, score)
    }
}


data class EvaluationMetadataDto(
    @SerializedName("model")
    val model: String,
    @SerializedName("knowledge_version")
    val knowledgeVersion: String
) {
    fun toDomain(): EvaluationMetadata = EvaluationMetadata(
        modelVersion = model,
        processingTime = 0.0,  // Will be set from response metadata
        wordCount = 0  // Will be calculated if needed
    )
}

data class MetadataDto(
    @SerializedName("user_id")
    val userId: String?,
    @SerializedName("picture_id")
    val pictureId: String?,
    @SerializedName("evaluation_time_seconds")
    val evaluationTimeSeconds: Double,
    @SerializedName("lambda_request_id")
    val lambdaRequestId: String
)