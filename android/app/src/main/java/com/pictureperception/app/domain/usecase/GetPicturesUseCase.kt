package com.pictureperception.app.domain.usecase

import com.pictureperception.app.domain.model.Picture
import com.pictureperception.app.domain.model.PictureCategory
import com.pictureperception.app.domain.repository.PictureRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetPicturesUseCase @Inject constructor(
    private val pictureRepository: PictureRepository
) {
    suspend operator fun invoke(category: PictureCategory? = null): Flow<List<Picture>> {
        return if (category != null) {
            // Convert single category result to Flow
            kotlinx.coroutines.flow.flow {
                emit(pictureRepository.getPicturesByCategory(category))
            }
        } else {
            pictureRepository.getPictures()
        }
    }
    
    suspend fun refreshPictures(): Result<Unit> {
        return pictureRepository.refreshPictures()
    }
    
    suspend fun getRandomPicture(): Picture? {
        return pictureRepository.getRandomPicture()
    }
}