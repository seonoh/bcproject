package com.seonoh.bccard.photoexplorer.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
data object PhotoList

@Serializable
data class PhotoDetail(val photoId: String)

@Serializable
data object Favorites
