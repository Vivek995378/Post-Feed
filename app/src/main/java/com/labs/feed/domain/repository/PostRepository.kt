package com.labs.feed.domain.repository

import com.labs.feed.domain.model.Post
import com.labs.feed.domain.model.Comment
import kotlinx.coroutines.flow.Flow

interface PostRepository {
    fun getPosts(page: Int, pageSize: Int): Flow<List<Post>>
    suspend fun toggleLike(postId: String): Result<Post>
    suspend fun addComment(postId: String, content: String): Result<Comment>
    suspend fun getComments(postId: String): Flow<List<Comment>>
}
