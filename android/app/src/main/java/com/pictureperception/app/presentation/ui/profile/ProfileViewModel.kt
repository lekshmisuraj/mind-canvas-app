package com.pictureperception.app.presentation.ui.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.pictureperception.app.domain.model.Evaluation
import com.pictureperception.app.domain.usecase.GetEvaluationHistoryUseCase
import com.pictureperception.app.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val getEvaluationHistoryUseCase: GetEvaluationHistoryUseCase
) : BaseViewModel() {
    
    private val _evaluations = MutableLiveData<List<Evaluation>>()
    val evaluations: LiveData<List<Evaluation>> = _evaluations
    
    private val _totalEvaluations = MutableLiveData(0)
    val totalEvaluations: LiveData<Int> = _totalEvaluations
    
    private val _navigationEvent = MutableLiveData<ProfileNavigationEvent>()
    val navigationEvent: LiveData<ProfileNavigationEvent> = _navigationEvent
    
    init {
        loadEvaluationHistory()
    }
    
    private fun loadEvaluationHistory() {
        viewModelScope.launch {
            getEvaluationHistoryUseCase()
                .catch { throwable ->
                    setError(throwable.message ?: "Failed to load evaluation history")
                }
                .collect { evaluationList ->
                    _evaluations.value = evaluationList.take(10) // Show last 10 evaluations
                    _totalEvaluations.value = evaluationList.size
                }
        }
    }
    
    fun onEvaluationClicked(evaluation: Evaluation) {
        _navigationEvent.value = ProfileNavigationEvent.NavigateToEvaluationResult(evaluation.id)
    }
    
    fun onStartFirstEvaluationClicked() {
        _navigationEvent.value = ProfileNavigationEvent.NavigateToGallery
    }
}

sealed class ProfileNavigationEvent {
    data class NavigateToEvaluationResult(val evaluationId: String) : ProfileNavigationEvent()
    object NavigateToGallery : ProfileNavigationEvent()
}