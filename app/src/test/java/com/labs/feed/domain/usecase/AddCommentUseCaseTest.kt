package com.labs.feed.domain.usecase

import com.labs.feed.domain.model.Comment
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

class AddCommentUseCaseTest {

    private lateinit var postRepository: PostRepository
    private lateinit var addCommentUseCase: AddCommentUseCase

    private val mockComment = Comment(
        id = "comment_1",
        userId = "user_1",
        userName = "Test User",
        content = "Test comment",
        timestamp = Date()
    )

    @Before
    fun setup() {
        postRepository = mockk()
        addCommentUseCase = AddCommentUseCase(postRepository)
    }

    @Test
    fun `invoke should add comment successfully`() = runTest {
        // Given
        val postId = "post_1"
        val content = "Test comment"
        coEvery { postRepository.addComment(postId, content) } returns Result.success(mockComment)

        // When
        val result = addCommentUseCase(postId, content)

        // Then
        assertTrue(result.isSuccess)
        assertEquals(mockComment, result.getOrNull())
        coVerify { postRepository.addComment(postId, content) }
    }

    @Test
    fun `invoke should return failure when repository fails`() = runTest {
        // Given
        val exception = Exception("Failed to add comment")
        coEvery { postRepository.addComment(any(), any()) } returns Result.failure(exception)

        // When
        val result = addCommentUseCase("post_1", "Test")

        // Then
        assertTrue(result.isFailure)
        assertEquals(exception.message, result.exceptionOrNull()?.message)
    }

    @Test
    fun `invoke should call repository with correct parameters`() = runTest {
        // Given
        val postId = "test_post_123"
        val content = "This is a test comment"
        coEvery { postRepository.addComment(postId, content) } returns Result.success(mockComment)

        // When
        addCommentUseCase(postId, content)

        // Then
        coVerify { postRepository.addComment(postId, content) }
    }
}
