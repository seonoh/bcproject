package com.seonoh.bccard.photoexplorer.data.repository

import app.cash.turbine.test
import com.seonoh.bccard.photoexplorer.data.local.dao.FavoriteDao
import com.seonoh.bccard.photoexplorer.data.local.entity.FavoriteEntity
import com.seonoh.bccard.photoexplorer.domain.model.Photo
import com.seonoh.bccard.photoexplorer.domain.model.PhotoUrls
import com.seonoh.bccard.photoexplorer.domain.model.User
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FavoriteRepositoryImplTest {

    private lateinit var dao: FavoriteDao
    private lateinit var repository: FavoriteRepositoryImpl

    @Before
    fun setup() {
        dao = mockk()
        repository = FavoriteRepositoryImpl(dao)
    }

    // DAO에서 반환된 Entity 리스트가 도메인 모델로 정상 변환되는지 검증
    @Test
    fun `observeFavorites returns mapped domain models from dao`() = runTest {
        // Given
        val entities = listOf(
            createTestFavoriteEntity("1"),
            createTestFavoriteEntity("2")
        )
        every { dao.observeAll() } returns flowOf(entities)

        // When & Then
        repository.observeFavorites().test {
            val photos = awaitItem()
            assertEquals(2, photos.size)
            assertEquals("1", photos[0].id)
            assertEquals("2", photos[1].id)
            awaitComplete()
        }
    }

    // DAO가 빈 리스트를 반환할 때 빈 리스트가 전달되는지 검증
    @Test
    fun `observeFavorites returns empty list when dao returns empty`() = runTest {
        // Given
        every { dao.observeAll() } returns flowOf(emptyList())

        // When & Then
        repository.observeFavorites().test {
            val photos = awaitItem()
            assertTrue(photos.isEmpty())
            awaitComplete()
        }
    }

    // DAO의 ID 리스트가 Set으로 정상 변환되는지 검증
    @Test
    fun `observeFavoriteIds returns set of IDs from dao`() = runTest {
        // Given
        val ids = listOf("1", "2", "3")
        every { dao.observeIds() } returns flowOf(ids)

        // When & Then
        repository.observeFavoriteIds().test {
            val idSet = awaitItem()
            assertEquals(setOf("1", "2", "3"), idSet)
            awaitComplete()
        }
    }

    // DAO가 빈 ID 리스트를 반환할 때 빈 Set이 전달되는지 검증
    @Test
    fun `observeFavoriteIds returns empty set when dao returns empty`() = runTest {
        // Given
        every { dao.observeIds() } returns flowOf(emptyList())

        // When & Then
        repository.observeFavoriteIds().test {
            val idSet = awaitItem()
            assertTrue(idSet.isEmpty())
            awaitComplete()
        }
    }

    // 즐겨찾기에 존재하는 사진 ID 조회 시 true 반환 검증
    @Test
    fun `isFavorite returns true when photo exists in dao`() = runTest {
        // Given
        val photoId = "test_id"
        coEvery { dao.exists(photoId) } returns true

        // When
        val result = repository.isFavorite(photoId)

        // Then
        assertTrue(result)
        coVerify { dao.exists(photoId) }
    }

    // 즐겨찾기에 없는 사진 ID 조회 시 false 반환 검증
    @Test
    fun `isFavorite returns false when photo does not exist in dao`() = runTest {
        // Given
        val photoId = "test_id"
        coEvery { dao.exists(photoId) } returns false

        // When
        val result = repository.isFavorite(photoId)

        // Then
        assertFalse(result)
        coVerify { dao.exists(photoId) }
    }

    // 즐겨찾기 추가 시 DAO insert가 올바른 Entity로 호출되는지 검증
    @Test
    fun `add inserts photo entity into dao`() = runTest {
        // Given
        val photo = createTestPhoto("1")
        coEvery { dao.insert(any()) } returns Unit

        // When
        repository.add(photo)

        // Then
        coVerify { dao.insert(match { it.id == "1" }) }
    }

    // 즐겨찾기 삭제 시 DAO deleteById가 정확한 ID로 호출되는지 검증
    @Test
    fun `remove deletes photo by id from dao`() = runTest {
        // Given
        val photoId = "test_id"
        coEvery { dao.deleteById(photoId) } returns Unit

        // When
        repository.remove(photoId)

        // Then
        coVerify { dao.deleteById(photoId) }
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

    private fun createTestFavoriteEntity(id: String) = FavoriteEntity(
        id = id,
        description = "Test photo",
        altDescription = "Alt description",
        urlSmall = "small_url",
        urlRegular = "regular_url",
        width = 1000,
        height = 800,
        color = "#FFFFFF",
        likes = 100,
        userName = "User Name",
        userUsername = "username",
        userProfileImageUrl = "profile_url",
        favoritedAt = System.currentTimeMillis()
    )
}
