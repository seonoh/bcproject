package com.seonoh.bccard.photoexplorer.domain.model

data class Photo(
    val id: String,
    val description: String?,
    val altDescription: String?,
    val urls: PhotoUrls,
    val user: User,
    val width: Int,
    val height: Int,
    val color: String?,
    val likes: Int,
    val views: Int? = null,
    val downloads: Int? = null,
    val exif: Exif? = null,
    val location: Location? = null,
    val tags: List<String> = emptyList(),
)
