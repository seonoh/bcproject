package com.seonoh.bccard.photoexplorer.domain.model

data class Exif(
    val make: String?,
    val model: String?,
    val exposureTime: String?,
    val aperture: String?,
    val focalLength: String?,
    val iso: Int?,
) {
    val isEmpty: Boolean
        get() = make == null && model == null && exposureTime == null &&
                aperture == null && focalLength == null && iso == null
}
