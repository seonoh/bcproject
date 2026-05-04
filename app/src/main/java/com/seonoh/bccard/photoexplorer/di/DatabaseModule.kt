package com.seonoh.bccard.photoexplorer.di

import android.content.Context
import androidx.room.Room
import com.seonoh.bccard.photoexplorer.data.local.AppDatabase
import com.seonoh.bccard.photoexplorer.data.local.dao.FavoriteDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context,
    ): AppDatabase = Room.databaseBuilder(
        context,
        AppDatabase::class.java,
        DATABASE_NAME,
    ).build()

    @Provides
    fun provideFavoriteDao(database: AppDatabase): FavoriteDao =
        database.favoriteDao()

    private const val DATABASE_NAME = "photo_explorer.db"
}
