package com.seonoh.bccard.photoexplorer.domain.model

data class User(
    val id: String,
    val username: String,
    val name: String?,
    val profileImageUrl: String?,
)
