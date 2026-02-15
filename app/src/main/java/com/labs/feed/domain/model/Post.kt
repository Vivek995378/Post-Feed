package com.labs.feed.domain.model

import java.util.Date

data class Post(
    val id: String,
    val user: User,
    val type: PostType,
    val content: String,
    val mediaUrl: String? = null,
    val likeCount: Int = 0,
    val commentCount: Int = 0,
    val isLiked: Boolean = false,
    val timestamp: Date = Date(),
    val comments: List<Comment> = emptyList()
)

data class User(
    val id: String,
    val name: String,
    val avatarUrl: String? = null
)

enum class PostType {
    TEXT,
    IMAGE,
    VIDEO
}

data class Comment(
    val id: String,
    val userId: String,
    val userName: String,
    val content: String,
    val timestamp: Date = Date()
)
