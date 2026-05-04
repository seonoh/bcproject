package com.seonoh.bccard.photoexplorer.domain.model

data class Location(
    val name: String?,
    val city: String?,
    val country: String?,
) {
    val isEmpty: Boolean
        get() = name == null && city == null && country == null

    val display: String
        get() = listOfNotNull(name, city, country).distinct().joinToString(", ")
}
