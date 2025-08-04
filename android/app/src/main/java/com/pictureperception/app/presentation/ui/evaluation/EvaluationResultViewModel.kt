package com.pictureperception.app.presentation.ui.evaluation

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.pictureperception.app.domain.model.Evaluation
import com.pictureperception.app.domain.usecase.GetEvaluationHistoryUseCase
import com.pictureperception.app.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class EvaluationResultViewModel @Inject constructor(
    private val getEvaluationHistoryUseCase: GetEvaluationHistoryUseCase
) : BaseViewModel() {
    
    private val _evaluation = MutableLiveData<Evaluation>()
    val evaluation: LiveData<Evaluation> = _evaluation
    
    private val _navigationEvent = MutableLiveData<EvaluationResultNavigationEvent>()
    val navigationEvent: LiveData<EvaluationResultNavigationEvent> = _navigationEvent
    
    fun loadEvaluation(evaluationId: String) {
        launchSafely {
            val loadedEvaluation = getEvaluationHistoryUseCase.getEvaluationById(evaluationId)
            if (loadedEvaluation != null) {
                _evaluation.value = loadedEvaluation
            } else {
                setError("Evaluation not found")
            }
        }
    }
    
    fun onShareClicked() {
        val currentEvaluation = _evaluation.value ?: return
        _navigationEvent.value = EvaluationResultNavigationEvent.ShareEvaluation(currentEvaluation)
    }
    
    fun onNewEvaluationClicked() {
        _navigationEvent.value = EvaluationResultNavigationEvent.NavigateToGallery
    }
}

sealed class EvaluationResultNavigationEvent {
    data class ShareEvaluation(val evaluation: Evaluation) : EvaluationResultNavigationEvent()
    object NavigateToGallery : EvaluationResultNavigationEvent()
}