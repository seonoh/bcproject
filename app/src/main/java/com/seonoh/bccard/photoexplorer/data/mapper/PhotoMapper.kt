package com.seonoh.bccard.photoexplorer.data.mapper

import com.seonoh.bccard.photoexplorer.data.dto.ExifDto
import com.seonoh.bccard.photoexplorer.data.dto.LocationDto
import com.seonoh.bccard.photoexplorer.data.dto.PhotoDto
import com.seonoh.bccard.photoexplorer.data.dto.PhotoUrlsDto
import com.seonoh.bccard.photoexplorer.data.dto.UserDto
import com.seonoh.bccard.photoexplorer.domain.model.Exif
import com.seonoh.bccard.photoexplorer.domain.model.Location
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
    views = views,
    downloads = downloads,
    exif = exif?.toDomain()?.takeUnless { it.isEmpty },
    location = location?.toDomain()?.takeUnless { it.isEmpty },
    tags = tags?.map { it.title }.orEmpty(),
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

fun ExifDto.toDomain(): Exif = Exif(
    make = make,
    model = model,
    exposureTime = exposureTime,
    aperture = aperture,
    focalLength = focalLength,
    iso = iso,
)

fun LocationDto.toDomain(): Location = Location(
    name = name,
    city = city,
    country = country,
)
