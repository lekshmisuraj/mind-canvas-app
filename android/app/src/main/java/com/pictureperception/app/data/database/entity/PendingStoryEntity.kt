package com.pictureperception.app.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "pending_stories")
data class PendingStoryEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val pictureId: String,
    val storyText: String,
    val audioFilePath: String?,
    val createdAt: Long = System.currentTimeMillis(),
    val retryCount: Int = 0
)