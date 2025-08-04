package com.pictureperception.app.data.remote.api

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface WhisperApiService {
    
    @Multipart
    @POST("audio/transcriptions")
    suspend fun transcribeAudio(
        @Part file: MultipartBody.Part,
        @Part("model") model: RequestBody = RequestBody.create(null, "whisper-1"),
        @Part("language") language: RequestBody? = null,
        @Part("prompt") prompt: RequestBody? = null,
        @Part("response_format") responseFormat: RequestBody = RequestBody.create(null, "json"),
        @Part("temperature") temperature: RequestBody? = null
    ): Response<WhisperTranscriptionResponse>
    
    @Multipart
    @POST("audio/translations")
    suspend fun translateAudio(
        @Part file: MultipartBody.Part,
        @Part("model") model: RequestBody = RequestBody.create(null, "whisper-1"),
        @Part("prompt") prompt: RequestBody? = null,
        @Part("response_format") responseFormat: RequestBody = RequestBody.create(null, "json"),
        @Part("temperature") temperature: RequestBody? = null
    ): Response<WhisperTranscriptionResponse>
}

data class WhisperTranscriptionResponse(
    val text: String,
    val language: String? = null,
    val duration: Float? = null,
    val segments: List<TranscriptionSegment>? = null
)

data class TranscriptionSegment(
    val id: Int,
    val seek: Int,
    val start: Float,
    val end: Float,
    val text: String,
    val tokens: List<Int>,
    val temperature: Float,
    val avg_logprob: Float,
    val compression_ratio: Float,
    val no_speech_prob: Float
)