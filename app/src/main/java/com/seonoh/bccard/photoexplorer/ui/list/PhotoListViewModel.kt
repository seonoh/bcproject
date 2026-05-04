package com.seonoh.bccard.photoexplorer.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seonoh.bccard.photoexplorer.domain.model.Photo
import com.seonoh.bccard.photoexplorer.domain.repository.PhotoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PhotoListViewModel @Inject constructor(
    private val repository: PhotoRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<PhotoListUiState>(PhotoListUiState.Loading)
    val uiState: StateFlow<PhotoListUiState> = _uiState.asStateFlow()

    init {
        loadPhotos()
    }

    fun loadPhotos() {
        viewModelScope.launch {
            _uiState.value = PhotoListUiState.Loading
            try {
                val photos = repository.getPhotos(page = 1, perPage = 30)
                _uiState.value = PhotoListUiState.Success(photos)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = PhotoListUiState.Error(
                    e.message ?: "사진을 불러오지 못했습니다",
                )
            }
        }
    }
}

sealed interface PhotoListUiState {
    data object Loading : PhotoListUiState
    data class Success(val photos: List<Photo>) : PhotoListUiState
    data class Error(val message: String) : PhotoListUiState
}
