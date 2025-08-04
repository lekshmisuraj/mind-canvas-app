package com.pictureperception.app.data.repository

import com.pictureperception.app.data.api.PsychEvalApiService
import com.pictureperception.app.data.database.dao.PictureDao
import com.pictureperception.app.data.database.entity.PictureEntity
import com.pictureperception.app.domain.model.Picture
import com.pictureperception.app.domain.model.PictureCategory
import com.pictureperception.app.domain.repository.PictureRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class PictureRepositoryImpl @Inject constructor(
    private val pictureDao: PictureDao,
    private val apiService: PsychEvalApiService
) : PictureRepository {
    
    override suspend fun getPictures(): Flow<List<Picture>> {
        return pictureDao.getAllPictures()
            .map { entities -> entities.map { it.toDomain() } }
            .flowOn(Dispatchers.IO)
    }
    
    override suspend fun getPicturesByCategory(category: PictureCategory): List<Picture> {
        return withContext(Dispatchers.IO) {
            pictureDao.getPicturesByCategory(category).map { it.toDomain() }
        }
    }
    
    override suspend fun getPictureById(id: String): Picture? {
        return withContext(Dispatchers.IO) {
            pictureDao.getPictureById(id)?.toDomain()
        }
    }
    
    override suspend fun getRandomPicture(): Picture? {
        return withContext(Dispatchers.IO) {
            pictureDao.getRandomPicture()?.toDomain()
        }
    }
    
    override suspend fun refreshPictures(): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getPictures()
                if (response.isSuccessful) {
                    response.body()?.let { pictureDtos ->
                        val pictureEntities = pictureDtos.map { dto ->
                            PictureEntity.fromDomain(dto.toDomain())
                        }
                        pictureDao.deleteAllPictures()
                        pictureDao.insertPictures(pictureEntities)
                    }
                    Result.success(Unit)
                } else {
                    Result.failure(Exception("Failed to fetch pictures: ${response.message()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}