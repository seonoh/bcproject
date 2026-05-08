package com.seonoh.bccard.photoexplorer.domain.repository

import androidx.paging.PagingData
import com.seonoh.bccard.photoexplorer.domain.model.Photo
import kotlinx.coroutines.flow.Flow

interface PhotoRepository {

    fun getPhotos(): Flow<PagingData<Photo>>

    suspend fun getPhotoDetail(id: String): Photo

    suspend fun trackDownload(id: String)
}
