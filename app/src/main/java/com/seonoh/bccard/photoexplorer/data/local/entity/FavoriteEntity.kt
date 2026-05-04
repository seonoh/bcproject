package com.seonoh.bccard.photoexplorer.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val id: String,
    val description: String?,
    val altDescription: String?,
    val urlSmall: String,
    val urlRegular: String,
    val width: Int,
    val height: Int,
    val color: String?,
    val likes: Int,
    val userName: String?,
    val userUsername: String,
    val userProfileImageUrl: String?,
    val favoritedAt: Long,
)
