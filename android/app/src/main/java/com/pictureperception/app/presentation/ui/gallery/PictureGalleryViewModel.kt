package com.pictureperception.app.presentation.ui.gallery

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.pictureperception.app.data.database.SampleDataSeeder
import com.pictureperception.app.data.database.FullPictureSeeder
import com.pictureperception.app.domain.model.Picture
import com.pictureperception.app.domain.model.PictureCategory
import com.pictureperception.app.domain.usecase.GetPicturesUseCase
import com.pictureperception.app.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PictureGalleryViewModel @Inject constructor(
    private val getPicturesUseCase: GetPicturesUseCase,
    private val sampleDataSeeder: SampleDataSeeder,
    private val fullPictureSeeder: FullPictureSeeder
) : BaseViewModel() {
    
    private val _pictures = MutableLiveData<List<Picture>>()
    val pictures: LiveData<List<Picture>> = _pictures
    
    private val _selectedCategory = MutableLiveData<PictureCategory?>()
    val selectedCategory: LiveData<PictureCategory?> = _selectedCategory
    
    private val _navigationEvent = MutableLiveData<PictureGalleryNavigationEvent>()
    val navigationEvent: LiveData<PictureGalleryNavigationEvent> = _navigationEvent
    
    init {
        seedDataAndLoadPictures()
    }
    
    private fun seedDataAndLoadPictures() {
        launchSafely {
            // Use full picture seeder for all 100 images
            // Comment out the line below and uncomment sampleDataSeeder if you want just 20 sample images
            fullPictureSeeder.seedAllPictures()
            // sampleDataSeeder.seedSamplePictures()
        }
        // Then load pictures
        loadPictures()
    }
    
    fun loadPictures(category: PictureCategory? = null) {
        launchSafely {
            _selectedCategory.value = category
            getPicturesUseCase(category)
                .catch { throwable ->
                    setError(throwable.message ?: "Failed to load pictures")
                }
                .collect { pictureList ->
                    _pictures.value = pictureList
                }
        }
    }
    
    fun onPictureClicked(picture: Picture) {
        if (picture.isUnlocked) {
            _navigationEvent.value = PictureGalleryNavigationEvent.NavigateToStoryInput(picture.id)
        } else {
            setError("This picture requires a premium subscription")
        }
    }
    
    fun clearNavigationEvent() {
        _navigationEvent.value = null
    }
    
    fun onRandomPictureClicked() {
        launchSafely {
            val randomPicture = getPicturesUseCase.getRandomPicture()
            if (randomPicture != null) {
                onPictureClicked(randomPicture)
            } else {
                setError("No pictures available")
            }
        }
    }
    
    fun onCategorySelected(category: PictureCategory?) {
        loadPictures(category)
    }
    
    fun refreshPictures() {
        launchSafely {
            val result = getPicturesUseCase.refreshPictures()
            if (result.isFailure) {
                setError(result.exceptionOrNull()?.message ?: "Failed to refresh pictures")
            } else {
                loadPictures(_selectedCategory.value)
            }
        }
    }
    
    fun onProfileClicked() {
        _navigationEvent.value = PictureGalleryNavigationEvent.NavigateToProfile
    }
}

sealed class PictureGalleryNavigationEvent {
    data class NavigateToStoryInput(val pictureId: String) : PictureGalleryNavigationEvent()
    object NavigateToProfile : PictureGalleryNavigationEvent()
}