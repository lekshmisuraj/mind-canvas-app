package com.pictureperception.app.data.api.dto

import com.google.gson.annotations.SerializedName
import com.pictureperception.app.domain.model.Picture
import com.pictureperception.app.domain.model.PictureCategory

data class PictureDto(
    @SerializedName("id")
    val id: String,
    @SerializedName("title")
    val title: String,
    @SerializedName("description")
    val description: String,
    @SerializedName("image_url")
    val imageUrl: String,
    @SerializedName("category")
    val category: String,
    @SerializedName("difficulty_level")
    val difficultyLevel: Int,
    @SerializedName("tags")
    val tags: List<String>,
    @SerializedName("is_unlocked")
    val isUnlocked: Boolean,
    @SerializedName("order_index")
    val orderIndex: Int,
    @SerializedName("created_at")
    val createdAt: Long
) {
    fun toDomain(): Picture = Picture(
        id = id,
        title = title,
        description = description,
        imageUrl = imageUrl,
        category = PictureCategory.valueOf(category),
        difficultyLevel = difficultyLevel,
        tags = tags,
        isUnlocked = isUnlocked,
        orderIndex = orderIndex,
        createdAt = createdAt
    )
}