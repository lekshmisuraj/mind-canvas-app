package com.pictureperception.app.util

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RealTimeSpeechRecognizer @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var speechRecognizer: SpeechRecognizer? = null
    private var recognitionIntent: Intent? = null
    
    private val _transcriptionState = MutableStateFlow(TranscriptionState())
    val transcriptionState: StateFlow<TranscriptionState> = _transcriptionState.asStateFlow()
    
    private val _isAvailable = MutableStateFlow(false)
    val isAvailable: StateFlow<Boolean> = _isAvailable.asStateFlow()
    
    init {
        checkAvailability()
        setupRecognitionIntent()
    }
    
    private fun checkAvailability() {
        _isAvailable.value = SpeechRecognizer.isRecognitionAvailable(context)
    }
    
    private fun setupRecognitionIntent() {
        recognitionIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
            // Enable continuous recognition
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 1500)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 1500)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 15000)
        }
    }
    
    fun startListening() {
        android.util.Log.d("RealTimeSpeechRecognizer", "startListening() called")
        
        // Check if microphone permission is granted
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) 
            != PackageManager.PERMISSION_GRANTED) {
            android.util.Log.e("RealTimeSpeechRecognizer", "RECORD_AUDIO permission not granted")
            _transcriptionState.value = _transcriptionState.value.copy(
                error = "Microphone permission required for speech recognition"
            )
            return
        }
        
        if (!_isAvailable.value) {
            android.util.Log.e("RealTimeSpeechRecognizer", "Speech recognition not available")
            _transcriptionState.value = _transcriptionState.value.copy(
                error = "Speech recognition not available on this device"
            )
            return
        }
        
        stopListening() // Clean up any existing instance
        
        try {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                setRecognitionListener(createRecognitionListener())
                startListening(recognitionIntent)
            }
            
            _transcriptionState.value = TranscriptionState(isListening = true)
            android.util.Log.d("RealTimeSpeechRecognizer", "Speech recognizer started, isListening = true")
        } catch (e: Exception) {
            android.util.Log.e("RealTimeSpeechRecognizer", "Failed to start speech recognizer", e)
            _transcriptionState.value = _transcriptionState.value.copy(
                error = "Failed to start speech recognition: ${e.message}"
            )
        }
    }
    
    fun stopListening() {
        speechRecognizer?.apply {
            stopListening()
            cancel()
            destroy()
        }
        speechRecognizer = null
        _transcriptionState.value = _transcriptionState.value.copy(isListening = false)
    }
    
    private fun createRecognitionListener() = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {
            android.util.Log.d("RealTimeSpeechRecognizer", "Ready for speech")
        }
        
        override fun onBeginningOfSpeech() {
            android.util.Log.d("RealTimeSpeechRecognizer", "Speech started")
            _transcriptionState.value = _transcriptionState.value.copy(
                isSpeaking = true,
                error = null
            )
        }
        
        override fun onRmsChanged(rmsdB: Float) {
            // Audio level changed
        }
        
        override fun onBufferReceived(buffer: ByteArray?) {
            // Buffer received
        }
        
        override fun onEndOfSpeech() {
            android.util.Log.d("RealTimeSpeechRecognizer", "Speech ended")
            _transcriptionState.value = _transcriptionState.value.copy(
                isSpeaking = false
            )
        }
        
        override fun onError(error: Int) {
            val errorMessage = when (error) {
                SpeechRecognizer.ERROR_AUDIO -> "Audio recording error"
                SpeechRecognizer.ERROR_CLIENT -> "Client side error"
                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Insufficient permissions"
                SpeechRecognizer.ERROR_NETWORK -> "Network error"
                SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network timeout"
                SpeechRecognizer.ERROR_NO_MATCH -> "No speech match"
                SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Recognition service busy"
                SpeechRecognizer.ERROR_SERVER -> "Server error"
                SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech input"
                else -> "Unknown error"
            }
            
            android.util.Log.e("RealTimeSpeechRecognizer", "Error: $errorMessage (code: $error)")
            
            // Don't treat no speech as error, just restart listening
            if (error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT || error == SpeechRecognizer.ERROR_NO_MATCH) {
                if (_transcriptionState.value.isListening) {
                    // Restart listening
                    speechRecognizer?.startListening(recognitionIntent)
                }
            } else if (error == SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS) {
                // For permission errors, just set a warning but don't fail completely
                android.util.Log.w("RealTimeSpeechRecognizer", "Permission error - real-time transcription disabled")
                _transcriptionState.value = _transcriptionState.value.copy(
                    error = "Real-time transcription disabled - will use AI transcription after recording",
                    isListening = false
                )
            } else {
                _transcriptionState.value = _transcriptionState.value.copy(
                    error = errorMessage,
                    isListening = false
                )
            }
        }
        
        override fun onResults(results: Bundle?) {
            val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            if (!matches.isNullOrEmpty()) {
                val newText = matches[0]
                val currentText = _transcriptionState.value.finalText
                val updatedText = if (currentText.isNotEmpty()) "$currentText $newText" else newText
                
                _transcriptionState.value = _transcriptionState.value.copy(
                    finalText = updatedText,
                    partialText = "",
                    confidence = results.getFloatArray(SpeechRecognizer.CONFIDENCE_SCORES)?.firstOrNull() ?: 0f
                )
                
                // Continue listening
                if (_transcriptionState.value.isListening) {
                    speechRecognizer?.startListening(recognitionIntent)
                }
            }
        }
        
        override fun onPartialResults(partialResults: Bundle?) {
            val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            android.util.Log.d("RealTimeSpeechRecognizer", "onPartialResults: ${matches?.firstOrNull()}")
            if (!matches.isNullOrEmpty()) {
                _transcriptionState.value = _transcriptionState.value.copy(
                    partialText = matches[0]
                )
            }
        }
        
        override fun onEvent(eventType: Int, params: Bundle?) {
            android.util.Log.d("RealTimeSpeechRecognizer", "Event: $eventType")
        }
    }
    
    fun clearTranscription() {
        _transcriptionState.value = TranscriptionState()
    }
    
    fun destroy() {
        stopListening()
    }
}

data class TranscriptionState(
    val finalText: String = "",
    val partialText: String = "",
    val isListening: Boolean = false,
    val isSpeaking: Boolean = false,
    val confidence: Float = 0f,
    val error: String? = null
)