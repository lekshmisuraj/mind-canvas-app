package com.pictureperception.app.data.database.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.pictureperception.app.data.database.Converters
import com.pictureperception.app.domain.model.*

@Entity(tableName = "evaluations")
@TypeConverters(Converters::class)
data class EvaluationEntity(
    @PrimaryKey
    val id: String,
    val pictureId: String,
    val userId: String,
    val storyText: String,
    val emotionalTone: String,
    val emotionalIntensity: Double,
    @Embedded(prefix = "personality_")
    val personalityIndicators: PersonalityIndicatorsEntity,
    val cognitivePatterns: List<String>,
    val keyThemes: List<String>,
    val briefAnalysis: String,
    val confidenceScore: Double,
    val redFlags: List<String>,
    val evaluationTime: Double,
    val createdAt: Long,
    @Embedded(prefix = "metadata_")
    val metadata: EvaluationMetadataEntity
) {
    fun toDomain(): Evaluation = Evaluation(
        id = id,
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
        evaluationTime = evaluationTime,
        createdAt = createdAt,
        metadata = metadata.toDomain()
    )
    
    companion object {
        fun fromDomain(evaluation: Evaluation): EvaluationEntity = EvaluationEntity(
            id = evaluation.id,
            pictureId = evaluation.pictureId,
            userId = evaluation.userId,
            storyText = evaluation.storyText,
            emotionalTone = evaluation.emotionalTone,
            emotionalIntensity = evaluation.emotionalIntensity,
            personalityIndicators = PersonalityIndicatorsEntity.fromDomain(evaluation.personalityIndicators),
            cognitivePatterns = evaluation.cognitivePatterns,
            keyThemes = evaluation.keyThemes,
            briefAnalysis = evaluation.briefAnalysis,
            confidenceScore = evaluation.confidenceScore,
            redFlags = evaluation.redFlags,
            evaluationTime = evaluation.evaluationTime,
            createdAt = evaluation.createdAt,
            metadata = EvaluationMetadataEntity.fromDomain(evaluation.metadata)
        )
    }
}

data class PersonalityIndicatorsEntity(
    val opennessLevel: String,
    val opennessScore: Double,
    val conscientiousnessLevel: String,
    val conscientiousnessScore: Double,
    val extraversionLevel: String,
    val extraversionScore: Double,
    val agreeablenessLevel: String,
    val agreeablenessScore: Double,
    val neuroticismLevel: String,
    val neuroticismScore: Double
) {
    fun toDomain(): PersonalityIndicators = PersonalityIndicators(
        openness = PersonalityLevel(opennessLevel, opennessScore),
        conscientiousness = PersonalityLevel(conscientiousnessLevel, conscientiousnessScore),
        extraversion = PersonalityLevel(extraversionLevel, extraversionScore),
        agreeableness = PersonalityLevel(agreeablenessLevel, agreeablenessScore),
        neuroticism = PersonalityLevel(neuroticismLevel, neuroticismScore)
    )
    
    companion object {
        fun fromDomain(indicators: PersonalityIndicators): PersonalityIndicatorsEntity = 
            PersonalityIndicatorsEntity(
                opennessLevel = indicators.openness.level,
                opennessScore = indicators.openness.score,
                conscientiousnessLevel = indicators.conscientiousness.level,
                conscientiousnessScore = indicators.conscientiousness.score,
                extraversionLevel = indicators.extraversion.level,
                extraversionScore = indicators.extraversion.score,
                agreeablenessLevel = indicators.agreeableness.level,
                agreeablenessScore = indicators.agreeableness.score,
                neuroticismLevel = indicators.neuroticism.level,
                neuroticismScore = indicators.neuroticism.score
            )
    }
}

data class EvaluationMetadataEntity(
    val modelVersion: String,
    val processingTime: Double,
    val wordCount: Int
) {
    fun toDomain(): EvaluationMetadata = EvaluationMetadata(
        modelVersion = modelVersion,
        processingTime = processingTime,
        wordCount = wordCount
    )
    
    companion object {
        fun fromDomain(metadata: EvaluationMetadata): EvaluationMetadataEntity =
            EvaluationMetadataEntity(
                modelVersion = metadata.modelVersion,
                processingTime = metadata.processingTime,
                wordCount = metadata.wordCount
            )
    }
}