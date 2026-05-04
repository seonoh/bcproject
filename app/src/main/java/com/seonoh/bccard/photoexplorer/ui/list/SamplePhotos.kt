package com.seonoh.bccard.photoexplorer.ui.list

import com.seonoh.bccard.photoexplorer.domain.model.Photo
import com.seonoh.bccard.photoexplorer.domain.model.PhotoUrls
import com.seonoh.bccard.photoexplorer.domain.model.User

internal object SamplePhotos {
    val list: List<Photo> = listOf(
        sample("p1", 1080, 1620, "#3b5998", "Lee Chanho", "chanho", 124, "여름의 도시 야경"),
        sample("p2", 1080, 1080, "#cccccc", "Mina Park", "minapark", 87, null),
        sample("p3", 1080, 1350, "#f0a04b", "Daniel Kim", "dan_kim", 230, "가을 단풍"),
        sample("p4", 1080, 720, "#1d3557", null, "lonely_traveler", 45, "Solo trip"),
        sample("p5", 1080, 1440, "#264653", "Jisoo P", "jisoo_p", 312, "한강 풍경"),
        sample("p6", 1080, 1080, "#e9c46a", "Hong Seol", "hong_seol", 18, null),
    )

    private fun sample(
        id: String,
        width: Int,
        height: Int,
        color: String,
        userName: String?,
        username: String,
        likes: Int,
        description: String?,
    ): Photo = Photo(
        id = id,
        description = description,
        altDescription = description,
        urls = PhotoUrls(
            raw = "https://images.unsplash.com/$id-raw",
            full = "https://images.unsplash.com/$id-full",
            regular = "https://images.unsplash.com/$id-regular",
            small = "https://images.unsplash.com/$id-small",
            thumb = "https://images.unsplash.com/$id-thumb",
        ),
        user = User(
            id = "user_$id",
            username = username,
            name = userName,
            profileImageUrl = null,
        ),
        width = width,
        height = height,
        color = color,
        likes = likes,
    )
}
