package com.seonoh.bccard.photoexplorer.data.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.seonoh.bccard.photoexplorer.data.mapper.toDomain
import com.seonoh.bccard.photoexplorer.data.network.UnsplashApi
import com.seonoh.bccard.photoexplorer.domain.model.Photo
import retrofit2.HttpException
import java.io.IOException

class PhotoPagingSource(
    private val api: UnsplashApi,
) : PagingSource<Int, Photo>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Photo> {
        val page = params.key ?: STARTING_PAGE
        return try {
            val photos = api.getPhotos(page = page, perPage = params.loadSize)
                .map { it.toDomain() }
            LoadResult.Page(
                data = photos,
                prevKey = if (page == STARTING_PAGE) null else page - 1,
                nextKey = if (photos.isEmpty()) null else page + 1,
            )
        } catch (e: IOException) {
            LoadResult.Error(e)
        } catch (e: HttpException) {
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, Photo>): Int? {
        val anchor = state.anchorPosition ?: return null
        val closestPage = state.closestPageToPosition(anchor) ?: return null
        return closestPage.prevKey?.plus(1) ?: closestPage.nextKey?.minus(1)
    }

    companion object {
        private const val STARTING_PAGE = 1
    }
}
