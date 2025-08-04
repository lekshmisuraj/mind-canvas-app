package com.pictureperception.app.presentation.ui.story

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.pictureperception.app.domain.model.Picture
import com.pictureperception.app.domain.repository.PictureRepository
import com.pictureperception.app.domain.usecase.SubmitStoryUseCase
import com.pictureperception.app.domain.usecase.SpeechTranscriptionManager
import com.pictureperception.app.presentation.base.BaseViewModel
import com.pictureperception.app.util.AudioRecorder
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@HiltViewModel
class StoryInputViewModel @Inject constructor(
    private val pictureRepository: PictureRepository,
    private val submitStoryUseCase: SubmitStoryUseCase,
    private val audioRecorder: AudioRecorder,
    private val speechTranscriptionManager: SpeechTranscriptionManager
) : BaseViewModel() {
    
    private val _picture = MutableLiveData<Picture>()
    val picture: LiveData<Picture> = _picture
    
    private val _isVoiceMode = MutableLiveData(true)
    val isVoiceMode: LiveData<Boolean> = _isVoiceMode
    
    private val _storyText = MutableLiveData("")
    val storyText: MutableLiveData<String> = _storyText
    
    private val _isRecording = MutableLiveData(false)
    val isRecording: LiveData<Boolean> = _isRecording
    
    private val _recordingTime = MutableLiveData(0L)
    val recordingTime: LiveData<Long> = _recordingTime
    
    private val _recordingTimeFormatted = MutableLiveData("00:00")
    val recordingTimeFormatted: LiveData<String> = _recordingTimeFormatted
    
    private val _hasRecording = MutableLiveData(false)
    val hasRecording: LiveData<Boolean> = _hasRecording
    
    private val _wordCount = MediatorLiveData<Int>()
    val wordCount: LiveData<Int> = _wordCount
    
    private val _wordCountWarning = MutableLiveData(false)
    val wordCountWarning: LiveData<Boolean> = _wordCountWarning
    
    private val _canSubmit = MediatorLiveData<Boolean>()
    val canSubmit: LiveData<Boolean> = _canSubmit
    
    private val _navigationEvent = MutableLiveData<StoryInputNavigationEvent>()
    val navigationEvent: LiveData<StoryInputNavigationEvent> = _navigationEvent
    
    private val _pictureViewTimeRemaining = MutableLiveData(10)
    val pictureViewTimeRemaining: LiveData<Int> = _pictureViewTimeRemaining
    
    private val _isPictureBlurred = MutableLiveData(false)
    val isPictureBlurred: LiveData<Boolean> = _isPictureBlurred
    
    private val _canInteract = MutableLiveData(false)
    val canInteract: LiveData<Boolean> = _canInteract
    
    private val _realTimeTranscription = MutableLiveData("")
    val realTimeTranscription: MutableLiveData<String> = _realTimeTranscription
    
    private val _isTranscribing = MutableLiveData(false)
    val isTranscribing: LiveData<Boolean> = _isTranscribing
    
    private val _transcriptionError = MutableLiveData<String?>()
    val transcriptionError: LiveData<String?> = _transcriptionError
    
    private val _showTranscriptionCard = MediatorLiveData<Boolean>()
    val showTranscriptionCard: LiveData<Boolean> = _showTranscriptionCard
    
    private var recordingTimerJob: Job? = null
    private var currentRecordingFile: File? = null
    private var pictureViewTimerJob: Job? = null
    private var hasTimerCompleted = false
    private var transcriptionJob: Job? = null
    
    init {
        _wordCount.value = 0
        observeAudioRecorder()
        observeCanSubmitState()
        observeWordCount()
        observeTranscriptionState()
        observeShowTranscriptionCard()
    }
    
    companion object {
        private const val MAX_RECORDING_TIME_MS = 90_000L // 90 seconds
        private const val WORD_WARNING_LIMIT = 180
        private const val WORD_HARD_LIMIT = 200
    }
    
    fun loadPicture(pictureId: String) {
        launchSafely {
            val loadedPicture = pictureRepository.getPictureById(pictureId)
            if (loadedPicture != null) {
                _picture.value = loadedPicture
                // Only start timer if it hasn't completed yet
                if (!hasTimerCompleted) {
                    startPictureViewTimer()
                } else {
                    // Timer already completed, show blurred state
                    _isPictureBlurred.value = true
                    _canInteract.value = true
                    _pictureViewTimeRemaining.value = 0
                }
            } else {
                setError("Picture not found")
            }
        }
    }
    
    private fun startPictureViewTimer() {
        pictureViewTimerJob?.cancel()
        pictureViewTimerJob = viewModelScope.launch {
            for (i in 10 downTo 0) {
                _pictureViewTimeRemaining.value = i
                if (i == 0) {
                    _isPictureBlurred.value = true
                    _canInteract.value = true
                    hasTimerCompleted = true
                } else {
                    delay(1000)
                }
            }
        }
    }
    
    fun setInputMethod(isVoice: Boolean) {
        _isVoiceMode.value = isVoice
        if (!isVoice) {
            // Stop recording if switching to text mode
            if (_isRecording.value == true) {
                stopRecording()
            }
        }
    }
    
    fun toggleRecording() {
        if (_isRecording.value == true) {
            stopRecording()
        } else {
            startRecording()
        }
    }
    
    private fun startRecording() {
        android.util.Log.d("StoryInputViewModel", "=== ViewModel startRecording() called ===")
        val result = audioRecorder.startRecording()
        if (result.isSuccess) {
            android.util.Log.d("StoryInputViewModel", "Recording started successfully")
            currentRecordingFile = result.getOrNull()
            startRecordingTimer()
            
            // Set a placeholder to show transcription card is working
            if (_realTimeTranscription.value.isNullOrEmpty()) {
                _realTimeTranscription.value = "Listening..."
            }
            
            // Start real-time transcription with a delay to ensure audio recording is established
            viewModelScope.launch {
                android.util.Log.d("StoryInputViewModel", "Starting real-time transcription with delay")
                delay(500) // Wait 500ms for audio recording to stabilize
                speechTranscriptionManager.startRealTimeTranscription()
            }
        } else {
            val errorMsg = "Failed to start recording: ${result.exceptionOrNull()?.message}"
            android.util.Log.e("StoryInputViewModel", errorMsg)
            setError(errorMsg)
        }
    }
    
    private fun stopRecording() {
        recordingTimerJob?.cancel()
        // Stop real-time transcription
        speechTranscriptionManager.stopRealTimeTranscription()
        
        val result = audioRecorder.stopRecording()
        if (result.isSuccess) {
            currentRecordingFile = result.getOrNull()
            _hasRecording.value = currentRecordingFile != null
            
            // Start WhisperAI transcription if we have a recording
            currentRecordingFile?.let { file ->
                transcribeAudioWithWhisper(file)
            }
        } else {
            setError("Failed to stop recording: ${result.exceptionOrNull()?.message}")
        }
    }
    
    private fun startRecordingTimer() {
        recordingTimerJob = viewModelScope.launch {
            var elapsedTime = 0L
            while (_isRecording.value == true && elapsedTime < MAX_RECORDING_TIME_MS) {
                audioRecorder.updateRecordingTime()
                delay(100) // Update every 100ms for smooth UI
                elapsedTime += 100
            }
            // Auto-stop if time limit reached
            if (elapsedTime >= MAX_RECORDING_TIME_MS && _isRecording.value == true) {
                stopRecording()
            }
        }
    }
    
    private fun observeAudioRecorder() {
        viewModelScope.launch {
            combine(
                audioRecorder.isRecording,
                audioRecorder.recordingTime
            ) { isRecording, time ->
                _isRecording.value = isRecording
                _recordingTime.value = time
                _recordingTimeFormatted.value = formatTime(time)
            }.collect { }
        }
    }
    
    private fun observeCanSubmitState() {
        _canSubmit.addSource(_isVoiceMode) { updateCanSubmit() }
        _canSubmit.addSource(_storyText) { updateCanSubmit() }
        _canSubmit.addSource(_hasRecording) { updateCanSubmit() }
        _canSubmit.addSource(_wordCount) { updateCanSubmit() }
    }
    
    private fun updateCanSubmit() {
        val isVoice = _isVoiceMode.value ?: true
        val text = _storyText.value ?: ""
        val hasRecording = _hasRecording.value ?: false
        val wordCount = _wordCount.value ?: 0
        
        val canSubmit = if (isVoice) {
            hasRecording
        } else {
            wordCount >= 1 // Show button after first word
        }
        _canSubmit.value = canSubmit
    }
    
    fun submitStory() {
        val currentPicture = _picture.value ?: return
        
        launchSafely {
            val story = if (_isVoiceMode.value == true) {
                // Use edited transcription if available, otherwise use the original
                _realTimeTranscription.value?.takeIf { it.isNotBlank() }
                    ?: _storyText.value?.takeIf { it.isNotBlank() }
                    ?: "Audio story recorded" // Fallback if no transcription available
            } else {
                _storyText.value ?: ""
            }
            
            val audioFile = if (_isVoiceMode.value == true) currentRecordingFile else null
            
            val result = submitStoryUseCase(currentPicture.id, story, audioFile)
            
            if (result.isSuccess) {
                val evaluation = result.getOrThrow()
                _navigationEvent.value = StoryInputNavigationEvent.NavigateToResults(evaluation.id)
            } else {
                setError(result.exceptionOrNull()?.message ?: "Failed to submit story")
            }
        }
    }
    
    private fun formatTime(timeMs: Long): String {
        // Show countdown from 90 seconds
        val remainingMs = MAX_RECORDING_TIME_MS - timeMs
        val seconds = (remainingMs / 1000) % 60
        val minutes = (remainingMs / (1000 * 60)) % 60
        return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
    }
    
    private fun observeWordCount() {
        // Use MediatorLiveData to avoid memory leaks
        _wordCount.addSource(_storyText) { text ->
            val words = text?.trim()?.split("\\s+".toRegex())?.filter { it.isNotBlank() } ?: emptyList()
            val count = words.size
            _wordCount.value = count
            _wordCountWarning.value = count >= WORD_WARNING_LIMIT
            
            // Hard limit: truncate text if over 200 words
            if (count > WORD_HARD_LIMIT) {
                val truncatedWords = words.take(WORD_HARD_LIMIT)
                val truncatedText = truncatedWords.joinToString(" ")
                if (text != truncatedText) {
                    _storyText.value = truncatedText
                }
            }
        }
    }
    
    fun stopRecordingPublic() {
        if (_isRecording.value == true) {
            stopRecording()
        }
    }
    
    fun clearCurrentStory() {
        _storyText.value = ""
        _hasRecording.value = false
        currentRecordingFile = null
        audioRecorder.clearRecording()
        recordingTimerJob?.cancel()
        
        // Clear transcriptions
        speechTranscriptionManager.clearTranscriptions()
        _realTimeTranscription.value = ""
        _transcriptionError.value = null
        _isTranscribing.value = false
        transcriptionJob?.cancel()
        
        // Reset timer state for new evaluation
        hasTimerCompleted = false
        _pictureViewTimeRemaining.value = 10
        _isPictureBlurred.value = false
        _canInteract.value = false
        pictureViewTimerJob?.cancel()
    }
    
    private fun observeTranscriptionState() {
        viewModelScope.launch {
            speechTranscriptionManager.realTimeTranscriptionState.collect { state ->
                val transcriptionText = if (state.partialText.isNotEmpty()) {
                    "${state.finalText} ${state.partialText}".trim()
                } else {
                    state.finalText
                }
                
                android.util.Log.d("StoryInputViewModel", "Transcription state update - Final: '${state.finalText}', Partial: '${state.partialText}', Combined: '$transcriptionText'")
                _realTimeTranscription.value = transcriptionText
                
                state.error?.let { error ->
                    android.util.Log.e("StoryInputViewModel", "Transcription error: $error")
                    _transcriptionError.value = error
                }
            }
        }
    }
    
    private fun observeShowTranscriptionCard() {
        _showTranscriptionCard.addSource(_isRecording) { updateShowTranscriptionCard() }
        _showTranscriptionCard.addSource(_hasRecording) { updateShowTranscriptionCard() }
        _showTranscriptionCard.addSource(_realTimeTranscription) { updateShowTranscriptionCard() }
    }
    
    private fun updateShowTranscriptionCard() {
        val isRecording = _isRecording.value ?: false
        val hasRecording = _hasRecording.value ?: false
        val hasTranscription = !_realTimeTranscription.value.isNullOrEmpty()
        
        val shouldShow = isRecording || hasRecording || hasTranscription
        android.util.Log.d("StoryInputViewModel", "updateShowTranscriptionCard - isRecording: $isRecording, hasRecording: $hasRecording, hasTranscription: $hasTranscription, shouldShow: $shouldShow")
        _showTranscriptionCard.value = shouldShow
    }
    
    private fun transcribeAudioWithWhisper(audioFile: File) {
        transcriptionJob?.cancel()
        transcriptionJob = viewModelScope.launch {
            _isTranscribing.value = true
            _transcriptionError.value = null
            
            val result = speechTranscriptionManager.transcribeAudioFile(
                audioFile = audioFile,
                language = "en",
                prompt = "This is a psychological story telling about a picture. The speaker is describing what they see and how it makes them feel."
            )
            
            _isTranscribing.value = false
            
            result.fold(
                onSuccess = { response ->
                    // Update both storyText and realTimeTranscription with WhisperAI result
                    _storyText.value = response.text
                    _realTimeTranscription.value = response.text
                    android.util.Log.d("StoryInputViewModel", "WhisperAI transcription: ${response.text}")
                },
                onFailure = { error ->
                    // Fall back to real-time transcription if WhisperAI fails
                    val fallbackText = _realTimeTranscription.value ?: ""
                    _storyText.value = fallbackText
                    _transcriptionError.value = "Failed to transcribe with WhisperAI: ${error.message}"
                    android.util.Log.e("StoryInputViewModel", "WhisperAI transcription failed", error)
                }
            )
        }
    }
    
    override fun onCleared() {
        super.onCleared()
        recordingTimerJob?.cancel()
        pictureViewTimerJob?.cancel()
        transcriptionJob?.cancel()
        if (_isRecording.value == true) {
            audioRecorder.stopRecording()
            speechTranscriptionManager.stopRealTimeTranscription()
        }
        speechTranscriptionManager.destroy()
    }
}

sealed class StoryInputNavigationEvent {
    data class NavigateToResults(val evaluationId: String) : StoryInputNavigationEvent()
}