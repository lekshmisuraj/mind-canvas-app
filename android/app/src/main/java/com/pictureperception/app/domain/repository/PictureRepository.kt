package com.pictureperception.app.domain.repository

import com.pictureperception.app.domain.model.Picture
import com.pictureperception.app.domain.model.PictureCategory
import kotlinx.coroutines.flow.Flow

interface PictureRepository {
    suspend fun getPictures(): Flow<List<Picture>>
    suspend fun getPicturesByCategory(category: PictureCategory): List<Picture>
    suspend fun getPictureById(id: String): Picture?
    suspend fun getRandomPicture(): Picture?
    suspend fun refreshPictures(): Result<Unit>
}