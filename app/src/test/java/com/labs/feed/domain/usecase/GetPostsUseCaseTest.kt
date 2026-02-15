package com.labs.feed.domain.usecase

import app.cash.turbine.test
import com.labs.feed.domain.model.Post
import com.labs.feed.domain.model.PostType
import com.labs.feed.domain.model.User
import com.labs.feed.domain.repository.PostRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.util.Date

class GetPostsUseCaseTest {

    private lateinit var postRepository: PostRepository
    private lateinit var getPostsUseCase: GetPostsUseCase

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
        getPostsUseCase = GetPostsUseCase(postRepository)
    }

    @Test
    fun `invoke should return posts from repository`() = runTest {
        // Given
        val posts = listOf(mockPost)
        coEvery { postRepository.getPosts(0, 10) } returns flowOf(posts)

        // When
        val result = getPostsUseCase(0, 10)

        // Then
        result.test {
            assertEquals(posts, awaitItem())
            awaitComplete()
        }
        coVerify { postRepository.getPosts(0, 10) }
    }

    @Test
    fun `invoke should return empty list when no posts`() = runTest {
        // Given
        coEvery { postRepository.getPosts(0, 10) } returns flowOf(emptyList())

        // When
        val result = getPostsUseCase(0, 10)

        // Then
        result.test {
            assertEquals(emptyList<Post>(), awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `invoke should pass correct page and pageSize to repository`() = runTest {
        // Given
        val page = 2
        val pageSize = 20
        coEvery { postRepository.getPosts(page, pageSize) } returns flowOf(emptyList())

        // When
        getPostsUseCase(page, pageSize).test {
            awaitItem()
            awaitComplete()
        }

        // Then
        coVerify { postRepository.getPosts(page, pageSize) }
    }
}
