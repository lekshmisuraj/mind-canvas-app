package com.pictureperception.app.domain.model

data class Evaluation(
    val id: String,
    val pictureId: String,
    val userId: String,
    val storyText: String,
    val emotionalTone: String,
    val emotionalIntensity: Double,
    val personalityIndicators: PersonalityIndicators,
    val cognitivePatterns: List<String>,
    val keyThemes: List<String>,
    val briefAnalysis: String,
    val confidenceScore: Double,
    val redFlags: List<String>,
    val evaluationTime: Double,
    val createdAt: Long,
    val metadata: EvaluationMetadata
)

data class PersonalityIndicators(
    val openness: PersonalityLevel,
    val conscientiousness: PersonalityLevel,
    val extraversion: PersonalityLevel,
    val agreeableness: PersonalityLevel,
    val neuroticism: PersonalityLevel
) {
    fun toScoreMap(): Map<String, Double> = mapOf(
        "openness" to openness.score,
        "conscientiousness" to conscientiousness.score,
        "extraversion" to extraversion.score,
        "agreeableness" to agreeableness.score,
        "neuroticism" to neuroticism.score
    )
}

data class PersonalityLevel(
    val level: String, // "high", "moderate", "low"
    val score: Double // 0.0 to 1.0
)

data class EvaluationMetadata(
    val modelVersion: String,
    val processingTime: Double,
    val wordCount: Int
)