package com.labs.feed.data.repository

import com.labs.feed.data.local.dao.CommentDao
import com.labs.feed.data.local.dao.PostDao
import com.labs.feed.data.local.entity.CommentEntity
import com.labs.feed.data.mapper.toDomain
import com.labs.feed.data.mapper.toEntity
import com.labs.feed.data.remote.api.PostApi
import com.labs.feed.domain.model.Comment
import com.labs.feed.domain.model.Post
import com.labs.feed.domain.repository.PostRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import java.util.UUID
import javax.inject.Inject

class PostRepositoryImpl @Inject constructor(
    private val postApi: PostApi,
    private val postDao: PostDao,
    private val commentDao: CommentDao
) : PostRepository {

    private var totalCount = 0
    private var fetchedCount = 0

    fun getTotalCount(): Int = totalCount

    override fun getPosts(page: Int, pageSize: Int): Flow<List<Post>> = flow {
        try {
            if (fetchedCount < totalCount || totalCount == 0) {
                val response = postApi.getPosts(page, pageSize)

                if (response.success) {
                    totalCount = response.totalCount
                    val postDtos = response.data.posts

                    if (postDtos.isNotEmpty()) {
                        val postEntities = postDtos.mapIndexed { index, dto ->
                            val postId = "${dto.id}_page$page"
                            val pageIndex = page * pageSize + index
                            dto.toEntity(pageIndex).copy(id = postId)
                        }

                        postDao.insertPosts(postEntities)
                        fetchedCount += postDtos.size
                    }
                }
            }

            val postsFromDb = postDao.getPosts(Int.MAX_VALUE, 0).first()

            val posts = postsFromDb.map { entity ->
                val comments = commentDao.getCommentsByPostId(entity.id)
                    .first()
                    .map { it.toDomain() }
                entity.toDomain(comments)
            }

            emit(posts)
        } catch (e: Exception) {
            val postsFromDb = postDao.getPosts(Int.MAX_VALUE, 0).first()
            val posts = postsFromDb.map { entity ->
                val comments = commentDao.getCommentsByPostId(entity.id)
                    .first()
                    .map { it.toDomain() }
                entity.toDomain(comments)
            }
            emit(posts)
        }
    }

    override suspend fun toggleLike(postId: String): Result<Post> {
        return try {
            val post = postDao.getPostById(postId)
            if (post != null) {
                val updatedPost = if (post.isLiked) {
                    post.copy(
                        isLiked = false,
                        likeCount = post.likeCount - 1
                    )
                } else {
                    post.copy(
                        isLiked = true,
                        likeCount = post.likeCount + 1
                    )
                }
                postDao.updatePost(updatedPost)

                val comments = commentDao.getCommentsByPostId(postId).first().map { it.toDomain() }
                Result.success(updatedPost.toDomain(comments))
            } else {
                Result.failure(Exception("Post not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun addComment(postId: String, content: String): Result<Comment> {
        return try {
            val post = postDao.getPostById(postId)
            if (post != null) {
                val newComment = CommentEntity(
                    id = UUID.randomUUID().toString(),
                    postId = postId,
                    userId = "current_user",
                    userName = "Current User",
                    content = content,
                    timestamp = System.currentTimeMillis()
                )

                commentDao.insertComment(newComment)

                Result.success(newComment.toDomain())
            } else {
                Result.failure(Exception("Post not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getComments(postId: String): Flow<List<Comment>> = flow {
        val comments = commentDao.getCommentsByPostId(postId).first().map { it.toDomain() }
        emit(comments)
    }
}
