package com.seonoh.bccard.photoexplorer.data.repository

import com.seonoh.bccard.photoexplorer.data.local.dao.FavoriteDao
import com.seonoh.bccard.photoexplorer.data.mapper.toDomain
import com.seonoh.bccard.photoexplorer.data.mapper.toFavoriteEntity
import com.seonoh.bccard.photoexplorer.domain.model.Photo
import com.seonoh.bccard.photoexplorer.domain.repository.FavoriteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FavoriteRepositoryImpl @Inject constructor(
    private val dao: FavoriteDao,
) : FavoriteRepository {

    override fun observeFavorites(): Flow<List<Photo>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeFavoriteIds(): Flow<Set<String>> =
        dao.observeIds().map { it.toSet() }

    override suspend fun isFavorite(id: String): Boolean = dao.exists(id)

    override suspend fun add(photo: Photo) {
        dao.insert(photo.toFavoriteEntity())
    }

    override suspend fun remove(id: String) {
        dao.deleteById(id)
    }
}
