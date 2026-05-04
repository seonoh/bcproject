package com.seonoh.bccard.photoexplorer.ui.list

import androidx.paging.PagingData
import app.cash.turbine.test
import com.seonoh.bccard.photoexplorer.domain.model.Photo
import com.seonoh.bccard.photoexplorer.domain.model.PhotoUrls
import com.seonoh.bccard.photoexplorer.domain.model.User
import com.seonoh.bccard.photoexplorer.domain.repository.FavoriteRepository
import com.seonoh.bccard.photoexplorer.domain.repository.PhotoRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PhotoListViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var photoRepository: PhotoRepository
    private lateinit var favoriteRepository: FavoriteRepository
    private lateinit var viewModel: PhotoListViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        photoRepository = mockk()
        favoriteRepository = mockk()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // 즐겨찾기에 없는 사진 토글 시 add가 호출되는지 검증
    @Test
    fun `toggleFavorite calls add when photo is not favorite`() = runTest {
        // Given
        val photo = createTestPhoto("1")
        every { photoRepository.getPhotos() } returns flowOf(PagingData.empty())
        every { favoriteRepository.observeFavoriteIds() } returns flowOf(emptySet())
        coEvery { favoriteRepository.add(photo) } returns Unit

        viewModel = PhotoListViewModel(photoRepository, favoriteRepository)
        testDispatcher.scheduler.advanceUntilIdle()

        // When
        viewModel.toggleFavorite(photo)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        coVerify { favoriteRepository.add(photo) }
        coVerify(exactly = 0) { favoriteRepository.remove(any()) }
    }

    // 이미 즐겨찾기된 사진 토글 시 remove가 호출되는지 검증
    @Test
    fun `toggleFavorite calls remove when photo is favorite`() = runTest {
        // Given
        val photo = createTestPhoto("1")
        every { photoRepository.getPhotos() } returns flowOf(PagingData.empty())
        every { favoriteRepository.observeFavoriteIds() } returns flowOf(setOf("1"))
        coEvery { favoriteRepository.remove("1") } returns Unit

        viewModel = PhotoListViewModel(photoRepository, favoriteRepository)

        // Trigger collection by accessing the StateFlow value multiple times
        viewModel.favoriteIds.test {
            awaitItem() // initial empty
            testDispatcher.scheduler.advanceUntilIdle()
            awaitItem() // updated value with "1"

            // When
            viewModel.toggleFavorite(photo)
            testDispatcher.scheduler.advanceUntilIdle()

            // Then
            coVerify { favoriteRepository.remove("1") }
            coVerify(exactly = 0) { favoriteRepository.add(any()) }
            cancelAndIgnoreRemainingEvents()
        }
    }

    // Repository에서 방출된 즐겨찾기 ID가 StateFlow에 정확히 반영되는지 검증
    @Test
    fun `favoriteIds emits correct values from repository`() = runTest {
        // Given
        val favoriteIds = setOf("1", "2", "3")
        every { photoRepository.getPhotos() } returns flowOf(PagingData.empty())
        every { favoriteRepository.observeFavoriteIds() } returns flowOf(favoriteIds)

        // When
        viewModel = PhotoListViewModel(photoRepository, favoriteRepository)

        // Then
        viewModel.favoriteIds.test {
            // Skip the initial empty value
            assertEquals(emptySet<String>(), awaitItem())
            testDispatcher.scheduler.advanceUntilIdle()
            assertEquals(favoriteIds, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    // ViewModel 초기화 시 favoriteIds가 빈 Set으로 시작하는지 검증
    @Test
    fun `favoriteIds starts with empty set`() = runTest {
        // Given
        every { photoRepository.getPhotos() } returns flowOf(PagingData.empty())
        every { favoriteRepository.observeFavoriteIds() } returns flowOf(emptySet())

        // When
        viewModel = PhotoListViewModel(photoRepository, favoriteRepository)

        // Then
        assertEquals(emptySet<String>(), viewModel.favoriteIds.value)
    }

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
