package com.seonoh.bccard.photoexplorer.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.navigation.toRoute
import app.cash.turbine.test
import com.seonoh.bccard.photoexplorer.domain.model.Photo
import com.seonoh.bccard.photoexplorer.domain.model.PhotoUrls
import com.seonoh.bccard.photoexplorer.domain.model.User
import com.seonoh.bccard.photoexplorer.domain.repository.FavoriteRepository
import com.seonoh.bccard.photoexplorer.domain.repository.PhotoRepository
import com.seonoh.bccard.photoexplorer.ui.navigation.PhotoDetail
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class PhotoDetailViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var photoRepository: PhotoRepository
    private lateinit var favoriteRepository: FavoriteRepository
    private lateinit var savedStateHandle: SavedStateHandle

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        photoRepository = mockk()
        favoriteRepository = mockk()
        savedStateHandle = mockk(relaxed = true)

        // Mock the toRoute extension function
        mockkStatic("androidx.navigation.SavedStateHandleKt")
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun setupSavedStateHandle(photoId: String) {
        every { savedStateHandle.toRoute<PhotoDetail>() } returns PhotoDetail(photoId)
    }

    // 초기화 시 사진 상세 정보를 성공적으로 로딩하여 Success 상태가 되는지 검증
    @Test
    fun `init loads photo detail successfully`() = runTest {
        // Given
        val photoId = "test_id"
        val photo = createTestPhoto(photoId)
        setupSavedStateHandle(photoId)
        coEvery { photoRepository.getPhotoDetail(photoId) } returns photo
        every { favoriteRepository.observeFavoriteIds() } returns flowOf(emptySet())

        // When
        val viewModel = PhotoDetailViewModel(photoRepository, favoriteRepository, savedStateHandle)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state is PhotoDetailUiState.Success)
            assertEquals(photo, (state as PhotoDetailUiState.Success).photo)
            cancelAndIgnoreRemainingEvents()
        }
    }

    // ViewModel 생성 직후 초기 상태가 Loading인지 검증
    @Test
    fun `init starts with Loading state`() = runTest {
        // Given
        val photoId = "test_id"
        setupSavedStateHandle(photoId)
        coEvery { photoRepository.getPhotoDetail(photoId) } coAnswers {
            kotlinx.coroutines.delay(1000)
            createTestPhoto(photoId)
        }
        every { favoriteRepository.observeFavoriteIds() } returns flowOf(emptySet())

        // When
        val viewModel = PhotoDetailViewModel(photoRepository, favoriteRepository, savedStateHandle)

        // Then
        assertEquals(PhotoDetailUiState.Loading, viewModel.uiState.value)
    }

    // API 호출 실패 시 Error 상태로 전이되고 에러 메시지가 올바른지 검증
    @Test
    fun `init loads photo detail with error state`() = runTest {
        // Given
        val photoId = "test_id"
        setupSavedStateHandle(photoId)
        coEvery { photoRepository.getPhotoDetail(photoId) } throws IOException()
        every { favoriteRepository.observeFavoriteIds() } returns flowOf(emptySet())

        // When
        val viewModel = PhotoDetailViewModel(photoRepository, favoriteRepository, savedStateHandle)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state is PhotoDetailUiState.Error)
            assertEquals("네트워크 오류가 발생했습니다. 잠시 후 다시 시도해주세요", (state as PhotoDetailUiState.Error).message)
            cancelAndIgnoreRemainingEvents()
        }
    }

    // 재시도(loadDetail) 호출 시 Loading → Success 상태 전이 검증
    @Test
    fun `loadDetail transitions from Loading to Success`() = runTest {
        // Given
        val photoId = "test_id"
        val photo = createTestPhoto(photoId)
        setupSavedStateHandle(photoId)
        coEvery { photoRepository.getPhotoDetail(photoId) } returns photo
        every { favoriteRepository.observeFavoriteIds() } returns flowOf(emptySet())

        val viewModel = PhotoDetailViewModel(photoRepository, favoriteRepository, savedStateHandle)
        testDispatcher.scheduler.advanceUntilIdle()

        // When
        viewModel.uiState.test {
            // Skip initial Success state from init
            awaitItem()

            viewModel.loadDetail()

            val loadingState = awaitItem()
            assertEquals(PhotoDetailUiState.Loading, loadingState)

            testDispatcher.scheduler.advanceUntilIdle()

            val successState = awaitItem()
            assertTrue(successState is PhotoDetailUiState.Success)
            assertEquals(photo, (successState as PhotoDetailUiState.Success).photo)
            cancelAndIgnoreRemainingEvents()
        }
    }

    // 재시도(loadDetail) 중 예외 발생 시 Loading → Error 상태 전이 검증
    @Test
    fun `loadDetail transitions from Loading to Error on exception`() = runTest {
        // Given
        val photoId = "test_id"
        setupSavedStateHandle(photoId)
        coEvery { photoRepository.getPhotoDetail(photoId) } returns createTestPhoto(photoId) andThenThrows IOException()
        every { favoriteRepository.observeFavoriteIds() } returns flowOf(emptySet())

        val viewModel = PhotoDetailViewModel(photoRepository, favoriteRepository, savedStateHandle)
        testDispatcher.scheduler.advanceUntilIdle()

        // When
        viewModel.uiState.test {
            // Skip initial Success state
            awaitItem()

            viewModel.loadDetail()

            val loadingState = awaitItem()
            assertEquals(PhotoDetailUiState.Loading, loadingState)

            testDispatcher.scheduler.advanceUntilIdle()

            val errorState = awaitItem()
            assertTrue(errorState is PhotoDetailUiState.Error)
            cancelAndIgnoreRemainingEvents()
        }
    }

    // 즐겨찾기에 없는 사진에서 토글 시 add가 호출되는지 검증
    @Test
    fun `toggleFavorite adds photo when not favorite`() = runTest {
        // Given
        val photoId = "test_id"
        val photo = createTestPhoto(photoId)
        setupSavedStateHandle(photoId)
        coEvery { photoRepository.getPhotoDetail(photoId) } returns photo
        every { favoriteRepository.observeFavoriteIds() } returns flowOf(emptySet())
        coEvery { favoriteRepository.add(photo) } returns Unit

        val viewModel = PhotoDetailViewModel(photoRepository, favoriteRepository, savedStateHandle)
        testDispatcher.scheduler.advanceUntilIdle()

        // When
        viewModel.toggleFavorite()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        coVerify { favoriteRepository.add(photo) }
    }

    // 이미 즐겨찾기된 사진에서 토글 시 remove가 호출되는지 검증
    @Test
    fun `toggleFavorite removes photo when favorite`() = runTest {
        // Given
        val photoId = "test_id"
        val photo = createTestPhoto(photoId)
        setupSavedStateHandle(photoId)
        coEvery { photoRepository.getPhotoDetail(photoId) } returns photo
        every { favoriteRepository.observeFavoriteIds() } returns flowOf(setOf(photoId))
        coEvery { favoriteRepository.remove(photoId) } returns Unit

        val viewModel = PhotoDetailViewModel(photoRepository, favoriteRepository, savedStateHandle)

        // Trigger collection by using test on isFavorite
        viewModel.isFavorite.test {
            awaitItem() // initial false
            testDispatcher.scheduler.advanceUntilIdle()
            awaitItem() // updated true

            // When
            viewModel.toggleFavorite()
            testDispatcher.scheduler.advanceUntilIdle()

            // Then
            coVerify { favoriteRepository.remove(photoId) }
            cancelAndIgnoreRemainingEvents()
        }
    }

    // Loading 상태에서 토글 시 아무 동작도 하지 않는지 검증 (사진 데이터 미확보)
    @Test
    fun `toggleFavorite does nothing when state is Loading`() = runTest {
        // Given
        val photoId = "test_id"
        setupSavedStateHandle(photoId)
        coEvery { photoRepository.getPhotoDetail(photoId) } coAnswers {
            kotlinx.coroutines.delay(10000)
            createTestPhoto(photoId)
        }
        every { favoriteRepository.observeFavoriteIds() } returns flowOf(emptySet())

        val viewModel = PhotoDetailViewModel(photoRepository, favoriteRepository, savedStateHandle)

        // When
        viewModel.toggleFavorite()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        coVerify(exactly = 0) { favoriteRepository.add(any()) }
        coVerify(exactly = 0) { favoriteRepository.remove(any()) }
    }

    // Error 상태에서 토글 시 아무 동작도 하지 않는지 검증 (사진 데이터 미확보)
    @Test
    fun `toggleFavorite does nothing when state is Error`() = runTest {
        // Given
        val photoId = "test_id"
        setupSavedStateHandle(photoId)
        coEvery { photoRepository.getPhotoDetail(photoId) } throws IOException()
        every { favoriteRepository.observeFavoriteIds() } returns flowOf(emptySet())

        val viewModel = PhotoDetailViewModel(photoRepository, favoriteRepository, savedStateHandle)
        testDispatcher.scheduler.advanceUntilIdle()

        // When
        viewModel.toggleFavorite()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        coVerify(exactly = 0) { favoriteRepository.add(any()) }
        coVerify(exactly = 0) { favoriteRepository.remove(any()) }
    }

    // Repository의 즐겨찾기 ID 변경이 isFavorite StateFlow에 정확히 반영되는지 검증
    @Test
    fun `isFavorite emits correct values from repository`() = runTest {
        // Given
        val photoId = "test_id"
        val photo = createTestPhoto(photoId)
        setupSavedStateHandle(photoId)
        coEvery { photoRepository.getPhotoDetail(photoId) } returns photo
        every { favoriteRepository.observeFavoriteIds() } returns flowOf(setOf(photoId))

        // When
        val viewModel = PhotoDetailViewModel(photoRepository, favoriteRepository, savedStateHandle)

        // Then
        viewModel.isFavorite.test {
            // Skip initial value
            assertEquals(false, awaitItem())
            testDispatcher.scheduler.advanceUntilIdle()
            assertEquals(true, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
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
