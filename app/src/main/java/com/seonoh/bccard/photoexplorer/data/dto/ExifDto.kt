package com.seonoh.bccard.photoexplorer.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ExifDto(
    @SerialName("make") val make: String? = null,
    @SerialName("model") val model: String? = null,
    @SerialName("exposure_time") val exposureTime: String? = null,
    @SerialName("aperture") val aperture: String? = null,
    @SerialName("focal_length") val focalLength: String? = null,
    @SerialName("iso") val iso: Int? = null,
)
