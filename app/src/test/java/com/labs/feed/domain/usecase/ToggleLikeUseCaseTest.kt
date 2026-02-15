package com.labs.feed.domain.usecase

import com.labs.feed.domain.model.Post
import com.labs.feed.domain.model.PostType
import com.labs.feed.domain.model.User
import com.labs.feed.domain.repository.PostRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.Date

class ToggleLikeUseCaseTest {

    private lateinit var postRepository: PostRepository
    private lateinit var toggleLikeUseCase: ToggleLikeUseCase

    private val mockUser = User(
        id = "user_1",
        name = "Test User",
        avatarUrl = "https://example.com/avatar.jpg"
    )

    private val mockPost = Post(
        id = "post_1",
        user = mockUser,
        type = PostType.TEXT,
        content = "Test content",
        mediaUrl = null,
        likeCount = 10,
        commentCount = 5,
        isLiked = false,
        timestamp = Date(),
        comments = emptyList()
    )

    @Before
    fun setup() {
        postRepository = mockk()
        toggleLikeUseCase = ToggleLikeUseCase(postRepository)
    }

    @Test
    fun `invoke should toggle like successfully`() = runTest {
        // Given
        val likedPost = mockPost.copy(isLiked = true, likeCount = 11)
        coEvery { postRepository.toggleLike("post_1") } returns Result.success(likedPost)

        // When
        val result = toggleLikeUseCase("post_1")

        // Then
        assertTrue(result.isSuccess)
        assertEquals(likedPost, result.getOrNull())
        coVerify { postRepository.toggleLike("post_1") }
    }

    @Test
    fun `invoke should return failure when repository fails`() = runTest {
        // Given
        val exception = Exception("Failed to toggle like")
        coEvery { postRepository.toggleLike("post_1") } returns Result.failure(exception)

        // When
        val result = toggleLikeUseCase("post_1")

        // Then
        assertTrue(result.isFailure)
        assertEquals(exception.message, result.exceptionOrNull()?.message)
    }

    @Test
    fun `invoke should call repository with correct postId`() = runTest {
        // Given
        val postId = "test_post_123"
        coEvery { postRepository.toggleLike(postId) } returns Result.success(mockPost)

        // When
        toggleLikeUseCase(postId)

        // Then
        coVerify { postRepository.toggleLike(postId) }
    }
}
