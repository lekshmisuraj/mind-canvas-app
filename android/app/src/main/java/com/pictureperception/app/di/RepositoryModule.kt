package com.pictureperception.app.di

import com.pictureperception.app.data.repository.EvaluationRepositoryImpl
import com.pictureperception.app.data.repository.PictureRepositoryImpl
import com.pictureperception.app.domain.repository.EvaluationRepository
import com.pictureperception.app.domain.repository.PictureRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    
    @Binds
    @Singleton
    abstract fun bindPictureRepository(
        pictureRepositoryImpl: PictureRepositoryImpl
    ): PictureRepository
    
    @Binds
    @Singleton
    abstract fun bindEvaluationRepository(
        evaluationRepositoryImpl: EvaluationRepositoryImpl
    ): EvaluationRepository
}