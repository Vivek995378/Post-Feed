package com.labs.feed.presentation.feed

import com.labs.feed.domain.model.Post

sealed class FeedUiState {
    object Loading : FeedUiState()
    data class Success(val posts: List<Post>, val isLoadingMore: Boolean = false) : FeedUiState()
    data class Error(val message: String) : FeedUiState()
}

data class CommentDialogState(
    val isVisible: Boolean = false,
    val postId: String? = null,
    val isLoading: Boolean = false
)
