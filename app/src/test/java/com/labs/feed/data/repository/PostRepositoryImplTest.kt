package com.labs.feed.data.repository

import app.cash.turbine.test
import com.labs.feed.data.local.dao.CommentDao
import com.labs.feed.data.local.dao.PostDao
import com.labs.feed.data.local.entity.PostEntity
import com.labs.feed.data.remote.api.PostApi
import com.labs.feed.data.remote.dto.ApiResponse
import com.labs.feed.data.remote.dto.PostDto
import com.labs.feed.data.remote.dto.PostsData
import com.labs.feed.data.remote.dto.UserDto
import com.labs.feed.domain.model.PostType
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class PostRepositoryImplTest {

    private lateinit var postApi: PostApi
    private lateinit var postDao: PostDao
    private lateinit var commentDao: CommentDao
    private lateinit var repository: PostRepositoryImpl

    private val mockUserDto = UserDto(
        id = "user_1",
        name = "Test User",
        avatarUrl = "https://example.com/avatar.jpg"
    )

    private val mockPostDto = PostDto(
        id = "post_1",
        user = mockUserDto,
        type = "TEXT",
        content = "Test content",
        mediaUrl = null,
        likeCount = 10,
        commentCount = 5,
        isLiked = false,
        timestamp = "2026-02-14T08:15:00.000Z",
        comments = emptyList()
    )

    private val mockPostEntity = PostEntity(
        id = "post_1_page0",
        userId = "user_1",
        userName = "Test User",
        userAvatarUrl = "https://example.com/avatar.jpg",
        type = PostType.TEXT,
        content = "Test content",
        mediaUrl = null,
        likeCount = 10,
        commentCount = 5,
        isLiked = false,
        timestamp = 1739516100000L,
        orderIndex = 0
    )

    @Before
    fun setup() {
        postApi = mockk()
        postDao = mockk()
        commentDao = mockk()
        repository = PostRepositoryImpl(postApi, postDao, commentDao)
    }

    @Test
    fun `getPosts should fetch from API and save to database`() = runTest {
        val response = ApiResponse(
            success = true,
            totalCount = 55,
            data = PostsData(posts = listOf(mockPostDto))
        )
        coEvery { postApi.getPosts(0, 10) } returns response
        coEvery { postDao.insertPosts(any()) } returns Unit
        coEvery { postDao.getPosts(Int.MAX_VALUE, 0) } returns flowOf(listOf(mockPostEntity))
        coEvery { commentDao.getCommentsByPostId(any()) } returns flowOf(emptyList())

        val result = repository.getPosts(0, 10)

        result.test {
            val posts = awaitItem()
            assertEquals(1, posts.size)
            assertEquals("post_1", posts[0].id)
            awaitComplete()
        }
        coVerify { postApi.getPosts(0, 10) }
        coVerify { postDao.insertPosts(any()) }
    }

    @Test
    fun `toggleLike should update post in database`() = runTest {
        val postId = "post_1"
        coEvery { postDao.getPostById(postId) } returns mockPostEntity
        coEvery { postDao.updatePost(any()) } returns Unit
        coEvery { commentDao.getCommentsByPostId(postId) } returns flowOf(emptyList())

        val result = repository.toggleLike(postId)

        assertTrue(result.isSuccess)
        val updatedPost = result.getOrNull()
        assertTrue(updatedPost?.isLiked == true)
        assertEquals(11, updatedPost?.likeCount)
        coVerify { postDao.updatePost(any()) }
    }

    @Test
    fun `toggleLike should return failure when post not found`() = runTest {
        coEvery { postDao.getPostById(any()) } returns null

        val result = repository.toggleLike("non_existent")

        assertTrue(result.isFailure)
        assertEquals("Post not found", result.exceptionOrNull()?.message)
    }

    @Test
    fun `addComment should insert comment to database`() = runTest {
        val postId = "post_1"
        val content = "Test comment"
        coEvery { postDao.getPostById(postId) } returns mockPostEntity
        coEvery { commentDao.insertComment(any()) } returns Unit

        val result = repository.addComment(postId, content)

        assertTrue(result.isSuccess)
        val comment = result.getOrNull()
        assertEquals(content, comment?.content)
        assertEquals("current_user", comment?.userId)
        coVerify { commentDao.insertComment(any()) }
    }

    @Test
    fun `addComment should return failure when post not found`() = runTest {
        coEvery { postDao.getPostById(any()) } returns null

        val result = repository.addComment("non_existent", "Test")

        assertTrue(result.isFailure)
        assertEquals("Post not found", result.exceptionOrNull()?.message)
    }

    @Test
    fun `getPosts should return cached data on API error`() = runTest {
        coEvery { postApi.getPosts(any(), any()) } throws Exception("Network error")
        coEvery { postDao.getPosts(Int.MAX_VALUE, 0) } returns flowOf(listOf(mockPostEntity))
        coEvery { commentDao.getCommentsByPostId(any()) } returns flowOf(emptyList())

        val result = repository.getPosts(0, 10)

        result.test {
            val posts = awaitItem()
            assertEquals(1, posts.size)
            awaitComplete()
        }
    }
}
