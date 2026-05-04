package com.seonoh.bccard.photoexplorer.domain.repository

import com.seonoh.bccard.photoexplorer.domain.model.Photo

interface PhotoRepository {

    suspend fun getPhotos(page: Int, perPage: Int): List<Photo>
}
