package com.seonoh.bccard.photoexplorer.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.seonoh.bccard.photoexplorer.core.network.RateLimitManager
import com.seonoh.bccard.photoexplorer.data.mapper.toDomain
import com.seonoh.bccard.photoexplorer.data.network.UnsplashApi
import com.seonoh.bccard.photoexplorer.data.paging.PhotoPagingSource
import com.seonoh.bccard.photoexplorer.domain.model.Photo
import com.seonoh.bccard.photoexplorer.domain.repository.PhotoRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PhotoRepositoryImpl @Inject constructor(
    private val api: UnsplashApi,
    private val rateLimitManager: RateLimitManager,
) : PhotoRepository {

    override fun getPhotos(): Flow<PagingData<Photo>> = Pager(
        config = PagingConfig(
            pageSize = PAGE_SIZE,
            initialLoadSize = PAGE_SIZE,
            enablePlaceholders = false,
        ),
        pagingSourceFactory = { PhotoPagingSource(api, rateLimitManager) },
    ).flow

    override suspend fun getPhotoDetail(id: String): Photo =
        api.getPhotoDetail(id).toDomain()

    override suspend fun trackDownload(id: String) {
        api.trackDownload(id)
    }

    companion object {
        private const val PAGE_SIZE = 30
    }
}
