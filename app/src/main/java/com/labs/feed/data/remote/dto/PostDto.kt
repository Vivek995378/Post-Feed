package com.labs.feed.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ApiResponse(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("totalCount")
    val totalCount: Int,
    @SerializedName("data")
    val data: PostsData
)

data class PostsData(
    @SerializedName("posts")
    val posts: List<PostDto>
)

data class PostDto(
    @SerializedName("id")
    val id: String,
    @SerializedName("user")
    val user: UserDto,
    @SerializedName("type")
    val type: String,
    @SerializedName("content")
    val content: String,
    @SerializedName("mediaUrl")
    val mediaUrl: String?,
    @SerializedName("likeCount")
    val likeCount: Int,
    @SerializedName("commentCount")
    val commentCount: Int,
    @SerializedName("isLiked")
    val isLiked: Boolean,
    @SerializedName("timestamp")
    val timestamp: String,
    @SerializedName("comments")
    val comments: List<CommentDto>
)

data class UserDto(
    @SerializedName("id")
    val id: String,
    @SerializedName("name")
    val name: String,
    @SerializedName("avatarUrl")
    val avatarUrl: String?
)

data class CommentDto(
    @SerializedName("id")
    val id: String,
    @SerializedName("userId")
    val userId: String,
    @SerializedName("userName")
    val userName: String,
    @SerializedName("content")
    val content: String,
    @SerializedName("timestamp")
    val timestamp: String
)
