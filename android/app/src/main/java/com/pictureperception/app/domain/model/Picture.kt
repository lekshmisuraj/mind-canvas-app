package com.pictureperception.app.domain.model

data class Picture(
    val id: String,
    val title: String,
    val description: String,
    val imageUrl: String,
    val category: PictureCategory,
    val difficultyLevel: Int, // 1-5
    val tags: List<String>,
    val isUnlocked: Boolean = true,
    val orderIndex: Int,
    val createdAt: Long = System.currentTimeMillis()
)

enum class PictureCategory {
    RELATIONSHIPS,
    CONFLICT,
    AMBITION,
    FAMILY,
    WORK,
    EMOTIONS,
    ABSTRACT,
    NATURE
}