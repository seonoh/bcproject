package com.seonoh.bccard.photoexplorer.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PhotoDto(
    @SerialName("id") val id: String,
    @SerialName("description") val description: String? = null,
    @SerialName("alt_description") val altDescription: String? = null,
    @SerialName("width") val width: Int,
    @SerialName("height") val height: Int,
    @SerialName("color") val color: String? = null,
    @SerialName("blur_hash") val blurHash: String? = null,
    @SerialName("likes") val likes: Int = 0,
    @SerialName("liked_by_user") val likedByUser: Boolean = false,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
    @SerialName("urls") val urls: PhotoUrlsDto,
    @SerialName("user") val user: UserDto,
    @SerialName("links") val links: PhotoLinksDto? = null,
)

@Serializable
data class PhotoLinksDto(
    @SerialName("self") val self: String? = null,
    @SerialName("html") val html: String? = null,
    @SerialName("download") val download: String? = null,
    @SerialName("download_location") val downloadLocation: String? = null,
)
