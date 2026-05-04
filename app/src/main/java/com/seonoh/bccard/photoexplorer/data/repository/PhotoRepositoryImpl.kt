package com.seonoh.bccard.photoexplorer.data.repository

import com.seonoh.bccard.photoexplorer.data.mapper.toDomain
import com.seonoh.bccard.photoexplorer.data.network.UnsplashApi
import com.seonoh.bccard.photoexplorer.domain.model.Photo
import com.seonoh.bccard.photoexplorer.domain.repository.PhotoRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PhotoRepositoryImpl @Inject constructor(
    private val api: UnsplashApi,
) : PhotoRepository {

    override suspend fun getPhotos(page: Int, perPage: Int): List<Photo> {
        return api.getPhotos(page = page, perPage = perPage).map { it.toDomain() }
    }
}
