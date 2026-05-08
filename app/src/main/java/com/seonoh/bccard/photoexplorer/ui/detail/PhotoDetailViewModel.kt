package com.seonoh.bccard.photoexplorer.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.seonoh.bccard.photoexplorer.core.network.ApiErrorMapper
import com.seonoh.bccard.photoexplorer.domain.model.Photo
import com.seonoh.bccard.photoexplorer.domain.repository.FavoriteRepository
import com.seonoh.bccard.photoexplorer.domain.repository.PhotoRepository
import com.seonoh.bccard.photoexplorer.ui.navigation.PhotoDetail
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PhotoDetailViewModel @Inject constructor(
    private val repository: PhotoRepository,
    private val favoriteRepository: FavoriteRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val photoId: String = savedStateHandle.toRoute<PhotoDetail>().photoId

    private val _uiState = MutableStateFlow<PhotoDetailUiState>(PhotoDetailUiState.Loading)
    val uiState: StateFlow<PhotoDetailUiState> = _uiState.asStateFlow()

    val isFavorite: StateFlow<Boolean> = favoriteRepository.observeFavoriteIds()
        .map { it.contains(photoId) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false,
        )

    init {
        loadDetail()
    }

    fun loadDetail() {
        viewModelScope.launch {
            _uiState.value = PhotoDetailUiState.Loading
            try {
                val photo = repository.getPhotoDetail(photoId)
                _uiState.value = PhotoDetailUiState.Success(photo)

                viewModelScope.launch {
                    try {
                        repository.trackDownload(photoId)
                    } catch (_: Exception) {

                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = PhotoDetailUiState.Error(ApiErrorMapper.toUserMessage(e))
            }
        }
    }

    fun toggleFavorite() {
        val photo = (uiState.value as? PhotoDetailUiState.Success)?.photo ?: return
        viewModelScope.launch {
            if (isFavorite.value) {
                favoriteRepository.remove(photo.id)
            } else {
                favoriteRepository.add(photo)
            }
        }
    }
}

sealed interface PhotoDetailUiState {
    data object Loading : PhotoDetailUiState
    data class Success(val photo: Photo) : PhotoDetailUiState
    data class Error(val message: String) : PhotoDetailUiState
}
