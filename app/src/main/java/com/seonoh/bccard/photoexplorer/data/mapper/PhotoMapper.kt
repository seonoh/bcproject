package com.seonoh.bccard.photoexplorer.data.mapper

import com.seonoh.bccard.photoexplorer.data.dto.PhotoDto
import com.seonoh.bccard.photoexplorer.data.dto.PhotoUrlsDto
import com.seonoh.bccard.photoexplorer.data.dto.UserDto
import com.seonoh.bccard.photoexplorer.domain.model.Photo
import com.seonoh.bccard.photoexplorer.domain.model.PhotoUrls
import com.seonoh.bccard.photoexplorer.domain.model.User

fun PhotoDto.toDomain(): Photo = Photo(
    id = id,
    description = description,
    altDescription = altDescription,
    urls = urls.toDomain(),
    user = user.toDomain(),
    width = width,
    height = height,
    color = color,
    likes = likes,
)

fun PhotoUrlsDto.toDomain(): PhotoUrls = PhotoUrls(
    raw = raw,
    full = full,
    regular = regular,
    small = small,
    thumb = thumb,
)

fun UserDto.toDomain(): User = User(
    id = id,
    username = username,
    name = name,
    profileImageUrl = profileImage?.medium ?: profileImage?.small,
)
