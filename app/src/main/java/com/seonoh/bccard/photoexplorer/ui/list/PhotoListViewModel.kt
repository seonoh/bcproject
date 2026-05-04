package com.seonoh.bccard.photoexplorer.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.seonoh.bccard.photoexplorer.domain.model.Photo
import com.seonoh.bccard.photoexplorer.domain.repository.FavoriteRepository
import com.seonoh.bccard.photoexplorer.domain.repository.PhotoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PhotoListViewModel @Inject constructor(
    repository: PhotoRepository,
    private val favoriteRepository: FavoriteRepository,
) : ViewModel() {

    val photos: Flow<PagingData<Photo>> = repository.getPhotos()
        .cachedIn(viewModelScope)

    val favoriteIds: StateFlow<Set<String>> = favoriteRepository.observeFavoriteIds()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptySet(),
        )

    fun toggleFavorite(photo: Photo) {
        viewModelScope.launch {
            if (favoriteIds.value.contains(photo.id)) {
                favoriteRepository.remove(photo.id)
            } else {
                favoriteRepository.add(photo)
            }
        }
    }
}
