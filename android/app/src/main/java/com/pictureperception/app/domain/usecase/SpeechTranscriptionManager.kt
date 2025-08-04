package com.pictureperception.app.domain.usecase

import com.pictureperception.app.data.remote.api.WhisperApiService
import com.pictureperception.app.data.remote.api.WhisperTranscriptionResponse
import com.pictureperception.app.util.RealTimeSpeechRecognizer
import com.pictureperception.app.util.TranscriptionState
import kotlinx.coroutines.flow.StateFlow
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SpeechTranscriptionManager @Inject constructor(
    private val realTimeSpeechRecognizer: RealTimeSpeechRecognizer,
    private val whisperApiService: WhisperApiService
) {
    
    val realTimeTranscriptionState: StateFlow<TranscriptionState> = 
        realTimeSpeechRecognizer.transcriptionState
    
    fun startRealTimeTranscription() {
        realTimeSpeechRecognizer.startListening()
    }
    
    fun stopRealTimeTranscription() {
        realTimeSpeechRecognizer.stopListening()
    }
    
    suspend fun transcribeAudioFile(
        audioFile: File,
        language: String? = "en",
        prompt: String? = null
    ): Result<WhisperTranscriptionResponse> {
        return try {
            val requestFile = audioFile.asRequestBody("audio/*".toMediaTypeOrNull())
            val multipartBody = MultipartBody.Part.createFormData("file", audioFile.name, requestFile)
            
            val languageBody = language?.let { 
                okhttp3.RequestBody.create(null, it) 
            }
            
            val promptBody = prompt?.let { 
                okhttp3.RequestBody.create(null, it) 
            }
            
            val response = whisperApiService.transcribeAudio(
                file = multipartBody,
                language = languageBody,
                prompt = promptBody
            )
            
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Transcription failed: ${response.errorBody()?.string()}"))
            }
        } catch (e: Exception) {
            android.util.Log.e("SpeechTranscriptionManager", "Transcription error", e)
            Result.failure(e)
        }
    }
    
    fun getRealTimeTranscriptionText(): String {
        val state = realTimeTranscriptionState.value
        return if (state.partialText.isNotEmpty()) {
            "${state.finalText} ${state.partialText}".trim()
        } else {
            state.finalText
        }
    }
    
    fun clearTranscriptions() {
        realTimeSpeechRecognizer.clearTranscription()
    }
    
    fun destroy() {
        realTimeSpeechRecognizer.destroy()
    }
}