package com.pictureperception.app.presentation.ui.onboarding

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.pictureperception.app.R
import com.pictureperception.app.data.preferences.UserPreferencesManager
import com.pictureperception.app.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val userPreferencesManager: UserPreferencesManager
) : BaseViewModel() {
    
    private val _currentPage = MutableLiveData(0)
    val currentPage: LiveData<Int> = _currentPage
    
    private val _isLastPage = MutableLiveData(false)
    val isLastPage: LiveData<Boolean> = _isLastPage
    
    private val _navigationEvent = MutableLiveData<OnboardingNavigationEvent>()
    val navigationEvent: LiveData<OnboardingNavigationEvent> = _navigationEvent
    
    val pages = listOf(
        OnboardingPage(
            title = "Welcome to MindCanvas",
            description = "Discover insights about your personality through storytelling",
            illustration = R.drawable.ic_image_placeholder
        ),
        OnboardingPage(
            title = "How It Works",
            description = "1. Choose a picture\n2. Tell a story about what you see\n3. Get AI-powered psychological insights",
            illustration = R.drawable.ic_image_placeholder
        ),
        OnboardingPage(
            title = "Your Privacy Matters",
            description = "Your stories are analyzed privately and securely. We never share your personal data.",
            illustration = R.drawable.ic_image_placeholder
        )
    )
    
    fun setCurrentPage(position: Int) {
        _currentPage.value = position
        _isLastPage.value = position == pages.size - 1
    }
    
    fun onNextClicked() {
        val current = _currentPage.value ?: 0
        if (current < pages.size - 1) {
            setCurrentPage(current + 1)
        } else {
            completeOnboarding()
        }
    }
    
    fun onSkipClicked() {
        completeOnboarding()
    }
    
    private fun completeOnboarding() {
        viewModelScope.launch {
            userPreferencesManager.setOnboardingCompleted(true)
            _navigationEvent.value = OnboardingNavigationEvent.NavigateToGallery
        }
    }
}

sealed class OnboardingNavigationEvent {
    object NavigateToGallery : OnboardingNavigationEvent()
}