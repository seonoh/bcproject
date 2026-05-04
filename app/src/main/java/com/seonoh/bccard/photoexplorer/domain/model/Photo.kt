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
)
