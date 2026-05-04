package com.seonoh.bccard.photoexplorer.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.seonoh.bccard.photoexplorer.domain.model.Photo
import com.seonoh.bccard.photoexplorer.domain.repository.PhotoRepository
import com.seonoh.bccard.photoexplorer.ui.navigation.PhotoDetail
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PhotoDetailViewModel @Inject constructor(
    private val repository: PhotoRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val photoId: String = savedStateHandle.toRoute<PhotoDetail>().photoId

    private val _uiState = MutableStateFlow<PhotoDetailUiState>(PhotoDetailUiState.Loading)
    val uiState: StateFlow<PhotoDetailUiState> = _uiState.asStateFlow()

    init {
        loadDetail()
    }

    fun loadDetail() {
        viewModelScope.launch {
            _uiState.value = PhotoDetailUiState.Loading
            try {
                val photo = repository.getPhotoDetail(photoId)
                _uiState.value = PhotoDetailUiState.Success(photo)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = PhotoDetailUiState.Error(
                    e.message ?: "사진 정보를 불러오지 못했습니다",
                )
            }
        }
    }
}

sealed interface PhotoDetailUiState {
    data object Loading : PhotoDetailUiState
    data class Success(val photo: Photo) : PhotoDetailUiState
    data class Error(val message: String) : PhotoDetailUiState
}
