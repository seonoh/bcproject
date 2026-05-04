package com.seonoh.bccard.photoexplorer.data.paging

import androidx.paging.PagingSource
import com.seonoh.bccard.photoexplorer.data.dto.PhotoDto
import com.seonoh.bccard.photoexplorer.data.dto.PhotoUrlsDto
import com.seonoh.bccard.photoexplorer.data.dto.UserDto
import com.seonoh.bccard.photoexplorer.data.network.UnsplashApi
import com.seonoh.bccard.photoexplorer.domain.model.Photo
import com.seonoh.bccard.photoexplorer.domain.model.PhotoUrls
import com.seonoh.bccard.photoexplorer.domain.model.User
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class PhotoPagingSourceTest {

    private lateinit var api: UnsplashApi
    private lateinit var pagingSource: PhotoPagingSource

    @Before
    fun setup() {
        api = mockk()
        pagingSource = PhotoPagingSource(api)
    }

    // API 호출 성공 시 데이터와 올바른 페이지 키를 포함한 Page 반환 검증
    @Test
    fun `load returns Page with data when api call is successful`() = runTest {
        // Given
        val photos = listOf(
            createTestPhotoDto("1"),
            createTestPhotoDto("2"),
            createTestPhotoDto("3")
        )
        coEvery { api.getPhotos(page = 1, perPage = any()) } returns photos

        val params = PagingSource.LoadParams.Refresh<Int>(
            key = null,
            loadSize = 10,
            placeholdersEnabled = false
        )

        // When
        val result = pagingSource.load(params) as PagingSource.LoadResult.Page

        // Then
        assertTrue(result is PagingSource.LoadResult.Page)
        assertEquals(3, result.data.size)
        assertEquals("1", result.data[0].id)
        assertEquals("2", result.data[1].id)
        assertEquals("3", result.data[2].id)
        assertNull(result.prevKey)
        assertEquals(2, result.nextKey)
    }

    // 첫 번째 페이지 로딩 시 prevKey가 null인지 검증
    @Test
    fun `load returns Page with null prevKey when loading first page`() = runTest {
        // Given
        val photos = listOf(createTestPhotoDto("1"))
        coEvery { api.getPhotos(page = 1, perPage = any()) } returns photos

        val params = PagingSource.LoadParams.Refresh<Int>(
            key = null,
            loadSize = 10,
            placeholdersEnabled = false
        )

        // When
        val result = pagingSource.load(params) as PagingSource.LoadResult.Page

        // Then
        assertNull(result.prevKey)
    }

    // 2페이지 이후 로딩 시 prevKey가 이전 페이지 번호를 가리키는지 검증
    @Test
    fun `load returns Page with prevKey when loading page 2 or later`() = runTest {
        // Given
        val photos = listOf(createTestPhotoDto("1"))
        coEvery { api.getPhotos(page = 2, perPage = any()) } returns photos

        val params = PagingSource.LoadParams.Refresh<Int>(
            key = 2,
            loadSize = 10,
            placeholdersEnabled = false
        )

        // When
        val result = pagingSource.load(params) as PagingSource.LoadResult.Page

        // Then
        assertEquals(1, result.prevKey)
    }

    // API 응답이 빈 리스트일 때 nextKey가 null(마지막 페이지)인지 검증
    @Test
    fun `load returns Page with null nextKey when response is empty`() = runTest {
        // Given
        coEvery { api.getPhotos(page = 1, perPage = any()) } returns emptyList()

        val params = PagingSource.LoadParams.Refresh<Int>(
            key = null,
            loadSize = 10,
            placeholdersEnabled = false
        )

        // When
        val result = pagingSource.load(params) as PagingSource.LoadResult.Page

        // Then
        assertNull(result.nextKey)
    }

    // API 응답에 데이터가 있을 때 nextKey가 다음 페이지를 가리키는지 검증
    @Test
    fun `load returns Page with nextKey when response has data`() = runTest {
        // Given
        val photos = listOf(createTestPhotoDto("1"))
        coEvery { api.getPhotos(page = 1, perPage = any()) } returns photos

        val params = PagingSource.LoadParams.Refresh<Int>(
            key = null,
            loadSize = 10,
            placeholdersEnabled = false
        )

        // When
        val result = pagingSource.load(params) as PagingSource.LoadResult.Page

        // Then
        assertEquals(2, result.nextKey)
    }

    // 네트워크 오류(IOException) 발생 시 Error 결과 반환 검증
    @Test
    fun `load returns Error when IOException occurs`() = runTest {
        // Given
        val exception = IOException("Network error")
        coEvery { api.getPhotos(page = any(), perPage = any()) } throws exception

        val params = PagingSource.LoadParams.Refresh<Int>(
            key = null,
            loadSize = 10,
            placeholdersEnabled = false
        )

        // When
        val result = pagingSource.load(params) as PagingSource.LoadResult.Error

        // Then
        assertTrue(result is PagingSource.LoadResult.Error)
        assertEquals(exception, result.throwable)
    }

    // HTTP 오류(HttpException) 발생 시 Error 결과 반환 검증
    @Test
    fun `load returns Error when HttpException occurs`() = runTest {
        // Given
        val exception = HttpException(Response.error<Any>(500, "".toResponseBody()))
        coEvery { api.getPhotos(page = any(), perPage = any()) } throws exception

        val params = PagingSource.LoadParams.Refresh<Int>(
            key = null,
            loadSize = 10,
            placeholdersEnabled = false
        )

        // When
        val result = pagingSource.load(params) as PagingSource.LoadResult.Error

        // Then
        assertTrue(result is PagingSource.LoadResult.Error)
        assertEquals(exception, result.throwable)
    }

    // params key로 전달된 페이지 번호가 API 호출에 정확히 전달되는지 검증
    @Test
    fun `load uses correct page number from params key`() = runTest {
        // Given
        val photos = listOf(createTestPhotoDto("1"))
        coEvery { api.getPhotos(page = 3, perPage = any()) } returns photos

        val params = PagingSource.LoadParams.Refresh<Int>(
            key = 3,
            loadSize = 10,
            placeholdersEnabled = false
        )

        // When
        val result = pagingSource.load(params) as PagingSource.LoadResult.Page

        // Then
        assertEquals(2, result.prevKey)
        assertEquals(4, result.nextKey)
    }

    // Append(다음 페이지 로딩) 시나리오에서 키 계산이 올바른지 검증
    @Test
    fun `load with Append params works correctly`() = runTest {
        // Given
        val photos = listOf(createTestPhotoDto("1"))
        coEvery { api.getPhotos(page = 2, perPage = any()) } returns photos

        val params = PagingSource.LoadParams.Append<Int>(
            key = 2,
            loadSize = 10,
            placeholdersEnabled = false
        )

        // When
        val result = pagingSource.load(params) as PagingSource.LoadResult.Page

        // Then
        assertEquals(1, result.prevKey)
        assertEquals(3, result.nextKey)
    }

    // Prepend(이전 페이지 로딩) 시나리오에서 키 계산이 올바른지 검증
    @Test
    fun `load with Prepend params works correctly`() = runTest {
        // Given
        val photos = listOf(createTestPhotoDto("1"))
        coEvery { api.getPhotos(page = 2, perPage = any()) } returns photos

        val params = PagingSource.LoadParams.Prepend<Int>(
            key = 2,
            loadSize = 10,
            placeholdersEnabled = false
        )

        // When
        val result = pagingSource.load(params) as PagingSource.LoadResult.Page

        // Then
        assertEquals(1, result.prevKey)
        assertEquals(3, result.nextKey)
    }

    // anchorPosition이 유효할 때 올바른 refreshKey를 계산하는지 검증
    @Test
    fun `getRefreshKey returns correct page when anchorPosition is available`() {
        // Given
        val pages = listOf(
            PagingSource.LoadResult.Page(
                data = listOf(createTestPhoto("1")),
                prevKey = null,
                nextKey = 2
            )
        )

        val state = androidx.paging.PagingState(
            pages = pages,
            anchorPosition = 0,
            config = androidx.paging.PagingConfig(pageSize = 10),
            leadingPlaceholderCount = 0
        )

        // When
        val refreshKey = pagingSource.getRefreshKey(state)

        // Then - when prevKey is null, it uses nextKey - 1
        assertEquals(1, refreshKey)
    }

    // anchorPosition이 null일 때 refreshKey가 null을 반환하는지 검증
    @Test
    fun `getRefreshKey returns null when anchorPosition is null`() {
        // Given
        val state = androidx.paging.PagingState<Int, Photo>(
            pages = emptyList(),
            anchorPosition = null,
            config = androidx.paging.PagingConfig(pageSize = 10),
            leadingPlaceholderCount = 0
        )

        // When
        val refreshKey = pagingSource.getRefreshKey(state)

        // Then
        assertNull(refreshKey)
    }

    // closestPage가 null일 때 refreshKey가 null을 반환하는지 검증
    @Test
    fun `getRefreshKey returns null when closestPage is null`() {
        // Given
        val state = androidx.paging.PagingState<Int, Photo>(
            pages = emptyList(),
            anchorPosition = 0,
            config = androidx.paging.PagingConfig(pageSize = 10),
            leadingPlaceholderCount = 0
        )

        // When
        val refreshKey = pagingSource.getRefreshKey(state)

        // Then
        assertNull(refreshKey)
    }

    private fun createTestPhotoDto(id: String) = PhotoDto(
        id = id,
        description = "Test photo",
        altDescription = "Alt description",
        width = 1000,
        height = 800,
        color = "#FFFFFF",
        blurHash = null,
        likes = 100,
        likedByUser = false,
        createdAt = null,
        updatedAt = null,
        urls = PhotoUrlsDto(
            raw = "raw_url",
            full = "full_url",
            regular = "regular_url",
            small = "small_url",
            thumb = "thumb_url"
        ),
        user = UserDto(
            id = "user_$id",
            username = "username",
            name = "User Name",
            firstName = null,
            lastName = null,
            bio = null,
            profileImage = null
        ),
        links = null,
        views = null,
        downloads = null,
        exif = null,
        location = null,
        tags = null
    )

    private fun createTestPhoto(id: String) = Photo(
        id = id,
        description = "Test photo",
        altDescription = "Alt description",
        urls = PhotoUrls(
            raw = "raw_url",
            full = "full_url",
            regular = "regular_url",
            small = "small_url",
            thumb = "thumb_url"
        ),
        user = User(
            id = "user_$id",
            username = "username",
            name = "User Name",
            profileImageUrl = "profile_url"
        ),
        width = 1000,
        height = 800,
        color = "#FFFFFF",
        likes = 100
    )
}
