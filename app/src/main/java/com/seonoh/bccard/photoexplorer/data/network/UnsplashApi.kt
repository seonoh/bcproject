package com.seonoh.bccard.photoexplorer.data.network

import com.seonoh.bccard.photoexplorer.data.dto.PhotoDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface UnsplashApi {

    @GET("photos")
    suspend fun getPhotos(
        @Query("page") page: Int,
        @Query("per_page") perPage: Int,
    ): List<PhotoDto>

    @GET("photos/{id}")
    suspend fun getPhotoDetail(
        @Path("id") id: String,
    ): PhotoDto

    @GET("photos/{id}/download")
    suspend fun trackDownload(
        @Path("id") id: String,
    )
}
