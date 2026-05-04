package com.seonoh.bccard.photoexplorer.di

import com.seonoh.bccard.photoexplorer.data.repository.FavoriteRepositoryImpl
import com.seonoh.bccard.photoexplorer.data.repository.PhotoRepositoryImpl
import com.seonoh.bccard.photoexplorer.domain.repository.FavoriteRepository
import com.seonoh.bccard.photoexplorer.domain.repository.PhotoRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindPhotoRepository(impl: PhotoRepositoryImpl): PhotoRepository

    @Binds
    @Singleton
    abstract fun bindFavoriteRepository(impl: FavoriteRepositoryImpl): FavoriteRepository
}
