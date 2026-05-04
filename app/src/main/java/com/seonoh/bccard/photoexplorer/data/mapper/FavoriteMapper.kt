package com.seonoh.bccard.photoexplorer.data.mapper

import com.seonoh.bccard.photoexplorer.data.local.entity.FavoriteEntity
import com.seonoh.bccard.photoexplorer.domain.model.Photo
import com.seonoh.bccard.photoexplorer.domain.model.PhotoUrls
import com.seonoh.bccard.photoexplorer.domain.model.User

fun FavoriteEntity.toDomain(): Photo = Photo(
    id = id,
    description = description,
    altDescription = altDescription,
    urls = PhotoUrls(
        raw = urlRegular,
        full = urlRegular,
        regular = urlRegular,
        small = urlSmall,
        thumb = urlSmall,
    ),
    user = User(
        id = "",
        username = userUsername,
        name = userName,
        profileImageUrl = userProfileImageUrl,
    ),
    width = width,
    height = height,
    color = color,
    likes = likes,
)

fun Photo.toFavoriteEntity(favoritedAt: Long = System.currentTimeMillis()): FavoriteEntity =
    FavoriteEntity(
        id = id,
        description = description,
        altDescription = altDescription,
        urlSmall = urls.small,
        urlRegular = urls.regular,
        width = width,
        height = height,
        color = color,
        likes = likes,
        userName = user.name,
        userUsername = user.username,
        userProfileImageUrl = user.profileImageUrl,
        favoritedAt = favoritedAt,
    )
