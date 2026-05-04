package com.seonoh.bccard.photoexplorer.domain.repository

import com.seonoh.bccard.photoexplorer.domain.model.Photo
import kotlinx.coroutines.flow.Flow

interface FavoriteRepository {

    fun observeFavorites(): Flow<List<Photo>>

    fun observeFavoriteIds(): Flow<Set<String>>

    suspend fun isFavorite(id: String): Boolean

    suspend fun add(photo: Photo)

    suspend fun remove(id: String)
}
