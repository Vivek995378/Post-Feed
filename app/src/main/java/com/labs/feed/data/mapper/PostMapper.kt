package com.labs.feed.data.mapper

import com.labs.feed.data.local.entity.CommentEntity
import com.labs.feed.data.local.entity.PostEntity
import com.labs.feed.data.remote.dto.CommentDto
import com.labs.feed.data.remote.dto.PostDto
import com.labs.feed.domain.model.Comment
import com.labs.feed.domain.model.Post
import com.labs.feed.domain.model.PostType
import com.labs.feed.domain.model.User
import java.text.SimpleDateFormat
import java.util.*

fun PostDto.toEntity(pageIndex: Int): PostEntity {
    return PostEntity(
        id = this.id,
        userId = this.user.id,
        userName = this.user.name,
        userAvatarUrl = this.user.avatarUrl,
        type = PostType.valueOf(this.type),
        content = this.content,
        mediaUrl = this.mediaUrl,
        likeCount = this.likeCount,
        commentCount = this.commentCount,
        isLiked = this.isLiked,
        timestamp = System.currentTimeMillis(),
        orderIndex = pageIndex
    )
}

fun PostEntity.toDomain(comments: List<Comment> = emptyList()): Post {
    return Post(
        id = this.id,
        user = User(
            id = this.userId,
            name = this.userName,
            avatarUrl = this.userAvatarUrl
        ),
        type = this.type,
        content = this.content,
        mediaUrl = this.mediaUrl,
        likeCount = this.likeCount,
        commentCount = this.commentCount + comments.size,
        isLiked = this.isLiked,
        timestamp = Date(this.timestamp),
        comments = comments
    )
}

fun CommentDto.toEntity(postId: String): CommentEntity {
    return CommentEntity(
        id = this.id,
        postId = postId,
        userId = this.userId,
        userName = this.userName,
        content = this.content,
        timestamp = parseTimestamp(this.timestamp)
    )
}

fun CommentEntity.toDomain(): Comment {
    return Comment(
        id = this.id,
        userId = this.userId,
        userName = this.userName,
        content = this.content,
        timestamp = Date(this.timestamp)
    )
}

private fun parseTimestamp(timestamp: String): Long {
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        sdf.parse(timestamp)?.time ?: System.currentTimeMillis()
    } catch (e: Exception) {
        System.currentTimeMillis()
    }
}
