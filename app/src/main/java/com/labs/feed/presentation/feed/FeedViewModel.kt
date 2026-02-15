package com.labs.feed.presentation.feed

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.labs.feed.domain.model.Post
import com.labs.feed.domain.usecase.AddCommentUseCase
import com.labs.feed.domain.usecase.GetPostsUseCase
import com.labs.feed.domain.usecase.ToggleLikeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject

@HiltViewModel
class FeedViewModel @Inject constructor(
    private val getPostsUseCase: GetPostsUseCase,
    private val toggleLikeUseCase: ToggleLikeUseCase,
    private val addCommentUseCase: AddCommentUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<FeedUiState>(FeedUiState.Loading)
    val uiState: StateFlow<FeedUiState> = _uiState.asStateFlow()

    private val _commentDialogState = MutableStateFlow(CommentDialogState())
    val commentDialogState: StateFlow<CommentDialogState> = _commentDialogState.asStateFlow()

    private var currentPage = 0
    private val pageSize = 10
    private val allPosts = mutableListOf<Post>()
    private val isLoading = AtomicBoolean(false)
    private var hasReachedEnd = false
    private val loadMutex = Mutex()

    companion object {
        private const val TAG = "FeedViewModel"
    }

    init {
        loadPosts()
    }

    fun loadPosts(refresh: Boolean = false) {
        Log.d(
            TAG,
            "loadPosts called - refresh: $refresh, isLoading: ${isLoading.get()}, hasReachedEnd: $hasReachedEnd, currentPage: $currentPage, allPosts.size: ${allPosts.size}"
        )

        if (!isLoading.compareAndSet(false, true)) {
            Log.d(TAG, "loadPosts skipped - already loading")
            return
        }

        if (hasReachedEnd && !refresh) {
            Log.d(TAG, "loadPosts skipped - reached end")
            isLoading.set(false)
            return
        }

        val totalCount = getPostsUseCase.getTotalCount()
        if (!refresh && totalCount > 0 && allPosts.size >= totalCount) {
            Log.d(
                TAG,
                "loadPosts skipped - already have all posts (${allPosts.size} >= $totalCount)"
            )
            hasReachedEnd = true
            isLoading.set(false)
            return
        }

        Log.d(TAG, "loadPosts proceeding - fetching page $currentPage")

        viewModelScope.launch {
            try {
                if (refresh) {
                    currentPage = 0
                    allPosts.clear()
                    hasReachedEnd = false
                    _uiState.value = FeedUiState.Loading
                    Log.d(TAG, "Refresh - reset to page 0")
                } else {
                    val currentState = _uiState.value
                    if (currentState is FeedUiState.Success) {
                        _uiState.value =
                            FeedUiState.Success(allPosts.toList(), isLoadingMore = true)
                    }
                }

                getPostsUseCase(currentPage, pageSize)
                    .catch { e ->
                        Log.e(TAG, "Error loading posts: ${e.message}", e)
                        _uiState.value = FeedUiState.Error(e.message ?: "Unknown error")
                        isLoading.set(false)
                    }
                    .collect { posts ->
                        Log.d(TAG, "Received ${posts.size} posts from repository")

                        if (posts.isEmpty()) {
                            if (allPosts.isEmpty()) {
                                _uiState.value = FeedUiState.Error("No posts available")
                            }
                            hasReachedEnd = true
                            Log.d(TAG, "No posts received - reached end")
                        } else {
                            val previousSize = allPosts.size
                            allPosts.clear()
                            allPosts.addAll(posts)
                            currentPage++

                            Log.d(
                                TAG,
                                "Updated posts - previousSize: $previousSize, newSize: ${allPosts.size}, currentPage: $currentPage"
                            )

                            val totalCount = getPostsUseCase.getTotalCount()
                            if (totalCount > 0 && allPosts.size >= totalCount) {
                                hasReachedEnd = true
                                Log.d(
                                    TAG,
                                    "Reached end - allPosts.size (${allPosts.size}) >= totalCount ($totalCount)"
                                )
                            }

                            if (allPosts.size == previousSize) {
                                hasReachedEnd = true
                                Log.d(TAG, "Reached end - size didn't change")
                            }
                        }
                        _uiState.value =
                            FeedUiState.Success(allPosts.toList(), isLoadingMore = false)
                        isLoading.set(false)
                        Log.d(TAG, "loadPosts completed - isLoading set to false")
                    }
            } catch (e: Exception) {
                Log.e(TAG, "Exception in loadPosts: ${e.message}", e)
                _uiState.value = FeedUiState.Error(e.message ?: "Unknown error")
                isLoading.set(false)
            }
        }
    }

    fun toggleLike(postId: String) {
        viewModelScope.launch {
            toggleLikeUseCase(postId)
                .onSuccess { updatedPost ->
                    val currentState = _uiState.value
                    if (currentState is FeedUiState.Success) {
                        val updatedPosts = currentState.posts.map { post ->
                            if (post.id == postId) updatedPost else post
                        }
                        _uiState.value =
                            FeedUiState.Success(updatedPosts, currentState.isLoadingMore)
                        val index = allPosts.indexOfFirst { it.id == postId }
                        if (index != -1) {
                            allPosts[index] = updatedPost
                        }
                    }
                }
        }
    }

    fun showCommentDialog(postId: String) {
        _commentDialogState.update { it.copy(isVisible = true, postId = postId) }
    }

    fun hideCommentDialog() {
        _commentDialogState.update { CommentDialogState() }
    }

    fun addComment(content: String) {
        val postId = _commentDialogState.value.postId ?: return
        viewModelScope.launch {
            _commentDialogState.update { it.copy(isLoading = true) }
            addCommentUseCase(postId, content)
                .onSuccess {
                    val currentState = _uiState.value
                    if (currentState is FeedUiState.Success) {
                        val updatedPosts = currentState.posts.map { post ->
                            if (post.id == postId) {
                                post.copy(commentCount = post.commentCount + 1)
                            } else {
                                post
                            }
                        }
                        _uiState.value =
                            FeedUiState.Success(updatedPosts, currentState.isLoadingMore)

                        val index = allPosts.indexOfFirst { it.id == postId }
                        if (index != -1) {
                            allPosts[index] =
                                allPosts[index].copy(commentCount = allPosts[index].commentCount + 1)
                        }
                    }
                    hideCommentDialog()
                }
                .onFailure {
                    _commentDialogState.update { it.copy(isLoading = false) }
                }
        }
    }
}
