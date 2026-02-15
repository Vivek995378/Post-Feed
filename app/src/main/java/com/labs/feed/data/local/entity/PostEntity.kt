package com.labs.feed.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.labs.feed.domain.model.PostType

@Entity(tableName = "posts")
data class PostEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val userName: String,
    val userAvatarUrl: String?,
    val type: PostType,
    val content: String,
    val mediaUrl: String?,
    val likeCount: Int,
    val commentCount: Int,
    val isLiked: Boolean,
    val timestamp: Long,
    val orderIndex: Int
)

@Entity(tableName = "comments")
data class CommentEntity(
    @PrimaryKey
    val id: String,
    val postId: String,
    val userId: String,
    val userName: String,
    val content: String,
    val timestamp: Long
)
