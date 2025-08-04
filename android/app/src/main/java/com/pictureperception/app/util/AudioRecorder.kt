package com.pictureperception.app.util

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.File
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AudioRecorder @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var mediaRecorder: MediaRecorder? = null
    private var isCurrentlyRecording = false
    private var startTime: Long = 0
    
    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording
    
    private val _recordingTime = MutableStateFlow(0L)
    val recordingTime: StateFlow<Long> = _recordingTime
    
    private var recordingFile: File? = null
    
    fun startRecording(): Result<File> {
        return try {
            Log.d(TAG, "=== Starting recording attempt ===")
            
            if (isCurrentlyRecording) {
                Log.w(TAG, "Already recording, returning failure")
                return Result.failure(Exception("Already recording"))
            }
            
            // Check if we have microphone permission
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                val hasPermission = context.checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) == android.content.pm.PackageManager.PERMISSION_GRANTED
                Log.d(TAG, "RECORD_AUDIO permission granted: $hasPermission")
                if (!hasPermission) {
                    Log.e(TAG, "RECORD_AUDIO permission not granted")
                    return Result.failure(Exception("Microphone permission required"))
                }
            }
            
            // Check if device has microphone hardware
            val packageManager = context.packageManager
            val hasMicrophone = packageManager.hasSystemFeature(android.content.pm.PackageManager.FEATURE_MICROPHONE)
            Log.d(TAG, "Device has microphone hardware: $hasMicrophone")
            
            // Check if running on emulator
            val isEmulator = Build.FINGERPRINT.startsWith("generic") || 
                           Build.FINGERPRINT.startsWith("unknown") ||
                           Build.MODEL.contains("google_sdk") ||
                           Build.MODEL.contains("Emulator") ||
                           Build.MODEL.contains("Android SDK built for x86") ||
                           Build.MANUFACTURER.contains("Genymotion") ||
                           (Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic"))
            Log.d(TAG, "Running on emulator: $isEmulator")
            Log.d(TAG, "Build info - FINGERPRINT: ${Build.FINGERPRINT}, MODEL: ${Build.MODEL}, MANUFACTURER: ${Build.MANUFACTURER}, BRAND: ${Build.BRAND}, DEVICE: ${Build.DEVICE}")
            
            if (isEmulator && !hasMicrophone) {
                Log.w(TAG, "Running on emulator without microphone support - this may cause MediaRecorder to fail")
            }
            
            Log.d(TAG, "Creating recording directory...")
            val outputDir = File(context.cacheDir, "audio_recordings")
            if (!outputDir.exists()) {
                val created = outputDir.mkdirs()
                Log.d(TAG, "Created recording directory: $created")
            }
            
            recordingFile = File(outputDir, "recording_${System.currentTimeMillis()}.3gp")
            Log.d(TAG, "Recording file: ${recordingFile!!.absolutePath}")
            Log.d(TAG, "File directory exists: ${recordingFile!!.parentFile?.exists()}")
            Log.d(TAG, "File directory writable: ${recordingFile!!.parentFile?.canWrite()}")
            
            Log.d(TAG, "Creating MediaRecorder instance...")
            mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Log.d(TAG, "Using MediaRecorder(context) for API ${Build.VERSION.SDK_INT}")
                MediaRecorder(context)
            } else {
                Log.d(TAG, "Using deprecated MediaRecorder() for API ${Build.VERSION.SDK_INT}")
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            
            Log.d(TAG, "Configuring MediaRecorder...")
            mediaRecorder!!.apply {
                try {
                    // Use WhisperAI-compatible format for both emulator and real device
                    Log.d(TAG, "Using WhisperAI-compatible settings")
                    
                    if (isEmulator) {
                        Log.d(TAG, "Setting audio source: DEFAULT (emulator)")
                        setAudioSource(MediaRecorder.AudioSource.DEFAULT)
                    } else {
                        Log.d(TAG, "Setting audio source: MIC (real device)")
                        setAudioSource(MediaRecorder.AudioSource.MIC)
                    }
                    
                    Log.d(TAG, "Setting output format: MPEG_4")
                    setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                    
                    Log.d(TAG, "Setting audio encoder: AAC")
                    setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                    
                    // Set sample rate and bit rate for better quality
                    setAudioSamplingRate(44100)
                    setAudioEncodingBitRate(128000)
                    
                    // Update file extension for MPEG_4
                    recordingFile = File(recordingFile!!.parentFile, recordingFile!!.nameWithoutExtension + ".m4a")
                    Log.d(TAG, "Updated recording file for MPEG_4: ${recordingFile!!.absolutePath}")
                    
                    Log.d(TAG, "Setting output file: ${recordingFile!!.absolutePath}")
                    setOutputFile(recordingFile!!.absolutePath)
                    
                    Log.d(TAG, "Preparing MediaRecorder...")
                    prepare()
                    Log.d(TAG, "MediaRecorder prepared successfully")
                    
                    Log.d(TAG, "Starting MediaRecorder...")
                    start()
                    Log.d(TAG, "MediaRecorder started successfully")
                } catch (e: SecurityException) {
                    Log.e(TAG, "SecurityException during MediaRecorder configuration", e)
                    release()
                    throw e
                } catch (e: IOException) {
                    Log.e(TAG, "IOException during MediaRecorder configuration", e)
                    release()
                    throw e
                } catch (e: IllegalStateException) {
                    Log.e(TAG, "IllegalStateException during MediaRecorder configuration", e)
                    release()
                    throw e
                } catch (e: Exception) {
                    Log.e(TAG, "Unexpected exception during MediaRecorder configuration", e)
                    release()
                    throw e
                }
            }
            
            isCurrentlyRecording = true
            startTime = System.currentTimeMillis()
            _isRecording.value = true
            _recordingTime.value = 0
            
            Log.d(TAG, "=== Recording started successfully ===")
            Result.success(recordingFile!!)
        } catch (e: IOException) {
            Log.e(TAG, "IOException during recording start", e)
            cleanup()
            Result.failure(Exception("Failed to start recording - IO Error: ${e.message}"))
        } catch (e: SecurityException) {
            Log.e(TAG, "SecurityException during recording start - permission denied", e)
            cleanup()
            Result.failure(Exception("Microphone permission required"))
        } catch (e: IllegalStateException) {
            Log.e(TAG, "IllegalStateException during recording start", e)
            cleanup()
            Result.failure(Exception("MediaRecorder in invalid state: ${e.message}"))
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected error during recording start: ${e.javaClass.simpleName}", e)
            cleanup()
            Result.failure(Exception("Failed to start recording: ${e.message}"))
        }
    }
    
    private fun cleanup() {
        mediaRecorder?.release()
        mediaRecorder = null
        isCurrentlyRecording = false
        _isRecording.value = false
    }
    
    fun stopRecording(): Result<File?> {
        return try {
            if (!isCurrentlyRecording) {
                return Result.failure(Exception("Not currently recording"))
            }
            
            mediaRecorder?.apply {
                stop()
                release()
            }
            mediaRecorder = null
            
            isCurrentlyRecording = false
            _isRecording.value = false
            
            val duration = System.currentTimeMillis() - startTime
            _recordingTime.value = duration
            
            Result.success(recordingFile)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to stop recording", e)
            isCurrentlyRecording = false
            _isRecording.value = false
            mediaRecorder?.release()
            mediaRecorder = null
            Result.failure(e)
        }
    }
    
    fun updateRecordingTime() {
        if (isCurrentlyRecording) {
            _recordingTime.value = System.currentTimeMillis() - startTime
        }
    }
    
    fun getCurrentRecordingFile(): File? = recordingFile
    
    fun clearRecording() {
        recordingFile?.delete()
        recordingFile = null
        _recordingTime.value = 0
    }
    
    companion object {
        private const val TAG = "AudioRecorder"
    }
}