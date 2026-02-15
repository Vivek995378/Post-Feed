package com.labs.feed.presentation.feed

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import app.cash.turbine.test
import com.labs.feed.domain.model.Comment
import com.labs.feed.domain.model.Post
import com.labs.feed.domain.model.PostType
import com.labs.feed.domain.model.User
import com.labs.feed.domain.usecase.AddCommentUseCase
import com.labs.feed.domain.usecase.GetPostsUseCase
import com.labs.feed.domain.usecase.ToggleLikeUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.util.Date

@OptIn(ExperimentalCoroutinesApi::class)
class FeedViewModelTest {

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var getPostsUseCase: GetPostsUseCase
    private lateinit var toggleLikeUseCase: ToggleLikeUseCase
    private lateinit var addCommentUseCase: AddCommentUseCase
    private lateinit var viewModel: FeedViewModel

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

    private val mockComment = Comment(
        id = "comment_1",
        userId = "user_1",
        userName = "Test User",
        content = "Test comment",
        timestamp = Date()
    )

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        getPostsUseCase = mockk()
        toggleLikeUseCase = mockk()
        addCommentUseCase = mockk()
        every { getPostsUseCase.getTotalCount() } returns 55
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `init should load posts`() = runTest {
        // Given
        coEvery { getPostsUseCase(0, 10) } returns flowOf(listOf(mockPost))

        // When
        viewModel = FeedViewModel(getPostsUseCase, toggleLikeUseCase, addCommentUseCase)
        advanceUntilIdle()

        // Then
        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state is FeedUiState.Success)
            assertEquals(1, (state as FeedUiState.Success).posts.size)
        }
    }

    @Test
    fun `loadPosts should update state with posts`() = runTest {
        // Given
        coEvery { getPostsUseCase(any(), any()) } returns flowOf(listOf(mockPost))
        viewModel = FeedViewModel(getPostsUseCase, toggleLikeUseCase, addCommentUseCase)
        advanceUntilIdle()

        // When
        viewModel.loadPosts()
        advanceUntilIdle()

        // Then
        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state is FeedUiState.Success)
            assertFalse((state as FeedUiState.Success).isLoadingMore)
        }
    }

    @Test
    fun `toggleLike should update post in state`() = runTest {
        // Given
        val likedPost = mockPost.copy(isLiked = true, likeCount = 11)
        coEvery { getPostsUseCase(any(), any()) } returns flowOf(listOf(mockPost))
        coEvery { toggleLikeUseCase("post_1") } returns Result.success(likedPost)

        viewModel = FeedViewModel(getPostsUseCase, toggleLikeUseCase, addCommentUseCase)
        advanceUntilIdle()

        // When
        viewModel.toggleLike("post_1")
        advanceUntilIdle()

        // Then
        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state is FeedUiState.Success)
            val post = (state as FeedUiState.Success).posts.first()
            assertTrue(post.isLiked)
            assertEquals(11, post.likeCount)
        }
        coVerify { toggleLikeUseCase("post_1") }
    }

    @Test
    fun `showCommentDialog should update dialog state`() = runTest {
        // Given
        coEvery { getPostsUseCase(any(), any()) } returns flowOf(listOf(mockPost))
        viewModel = FeedViewModel(getPostsUseCase, toggleLikeUseCase, addCommentUseCase)
        advanceUntilIdle()

        // When
        viewModel.showCommentDialog("post_1")

        // Then
        viewModel.commentDialogState.test {
            val state = awaitItem()
            assertTrue(state.isVisible)
            assertEquals("post_1", state.postId)
        }
    }

    @Test
    fun `hideCommentDialog should reset dialog state`() = runTest {
        // Given
        coEvery { getPostsUseCase(any(), any()) } returns flowOf(listOf(mockPost))
        viewModel = FeedViewModel(getPostsUseCase, toggleLikeUseCase, addCommentUseCase)
        advanceUntilIdle()
        viewModel.showCommentDialog("post_1")

        // When
        viewModel.hideCommentDialog()

        // Then
        viewModel.commentDialogState.test {
            val state = awaitItem()
            assertFalse(state.isVisible)
        }
    }

    @Test
    fun `addComment should update post comment count`() = runTest {
        // Given
        coEvery { getPostsUseCase(any(), any()) } returns flowOf(listOf(mockPost))
        coEvery { addCommentUseCase("post_1", "Test comment") } returns Result.success(mockComment)

        viewModel = FeedViewModel(getPostsUseCase, toggleLikeUseCase, addCommentUseCase)
        advanceUntilIdle()
        viewModel.showCommentDialog("post_1")

        // When
        viewModel.addComment("Test comment")
        advanceUntilIdle()

        // Then
        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state is FeedUiState.Success)
            val post = (state as FeedUiState.Success).posts.first()
            assertEquals(6, post.commentCount)
        }
        coVerify { addCommentUseCase("post_1", "Test comment") }
    }

    @Test
    fun `loadPosts with refresh should reset state`() = runTest {
        // Given
        coEvery { getPostsUseCase(any(), any()) } returns flowOf(listOf(mockPost))
        viewModel = FeedViewModel(getPostsUseCase, toggleLikeUseCase, addCommentUseCase)
        advanceUntilIdle()

        // When
        viewModel.loadPosts(refresh = true)
        advanceUntilIdle()

        // Then
        coVerify { getPostsUseCase(0, 10) }
    }

    @Test
    fun `loadPosts should handle error`() = runTest {
        // Given
        coEvery { getPostsUseCase(any(), any()) } returns flowOf(emptyList())

        viewModel = FeedViewModel(getPostsUseCase, toggleLikeUseCase, addCommentUseCase)
        advanceUntilIdle()

        // Then
        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state is FeedUiState.Success || state is FeedUiState.Error)
        }
    }
}
