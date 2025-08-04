package com.pictureperception.app.data.api

import com.pictureperception.app.data.api.dto.EvaluationRequestDto
import com.pictureperception.app.data.api.dto.EvaluationResponseDto
import com.pictureperception.app.data.api.dto.PictureDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface PsychEvalApiService {
    
    @POST("evaluate")
    suspend fun evaluateStory(
        @Body request: EvaluationRequestDto
    ): Response<EvaluationResponseDto>
    
    @GET("pictures")
    suspend fun getPictures(): Response<List<PictureDto>>
}