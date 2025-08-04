package com.pictureperception.app.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.pictureperception.app.data.database.Converters
import com.pictureperception.app.domain.model.Picture
import com.pictureperception.app.domain.model.PictureCategory

@Entity(tableName = "pictures")
@TypeConverters(Converters::class)
data class PictureEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val description: String,
    val imageUrl: String,
    val category: PictureCategory,
    val difficultyLevel: Int,
    val tags: List<String>,
    val isUnlocked: Boolean,
    val orderIndex: Int,
    val createdAt: Long
) {
    fun toDomain(): Picture = Picture(
        id = id,
        title = title,
        description = description,
        imageUrl = imageUrl,
        category = category,
        difficultyLevel = difficultyLevel,
        tags = tags,
        isUnlocked = isUnlocked,
        orderIndex = orderIndex,
        createdAt = createdAt
    )
    
    companion object {
        fun fromDomain(picture: Picture): PictureEntity = PictureEntity(
            id = picture.id,
            title = picture.title,
            description = picture.description,
            imageUrl = picture.imageUrl,
            category = picture.category,
            difficultyLevel = picture.difficultyLevel,
            tags = picture.tags,
            isUnlocked = picture.isUnlocked,
            orderIndex = picture.orderIndex,
            createdAt = picture.createdAt
        )
    }
}