package com.seonoh.bccard.photoexplorer.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.seonoh.bccard.photoexplorer.domain.model.Photo
import com.seonoh.bccard.photoexplorer.domain.repository.PhotoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class PhotoListViewModel @Inject constructor(
    repository: PhotoRepository,
) : ViewModel() {

    val photos: Flow<PagingData<Photo>> = repository.getPhotos()
        .cachedIn(viewModelScope)
}
