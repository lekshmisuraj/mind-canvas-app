package com.pictureperception.app.presentation.ui.whatsnext

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.pictureperception.app.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class WhatsNextViewModel @Inject constructor() : BaseViewModel() {
    
    private val _navigationEvent = MutableLiveData<WhatsNextNavigationEvent>()
    val navigationEvent: LiveData<WhatsNextNavigationEvent> = _navigationEvent
    
    private val _notificationRequested = MutableLiveData(false)
    val notificationRequested: LiveData<Boolean> = _notificationRequested
    
    fun onBackToExploringClicked() {
        _navigationEvent.value = WhatsNextNavigationEvent.NavigateToGallery
    }
    
    fun onNotifyMeClicked() {
        _notificationRequested.value = true
        // In a real app, this would save the notification preference
        // For now, just show visual feedback
        launchSafely {
            // Simulate saving preference
            kotlinx.coroutines.delay(1000)
            _navigationEvent.value = WhatsNextNavigationEvent.NavigateToGallery
        }
    }
}