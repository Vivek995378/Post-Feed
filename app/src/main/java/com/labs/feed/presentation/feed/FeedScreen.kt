package com.labs.feed.presentation.feed

import android.util.Log
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import com.labs.feed.R
import com.labs.feed.presentation.feed.components.*
import com.labs.feed.utils.Dimens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    viewModel: FeedViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val commentDialogState by viewModel.commentDialogState.collectAsState()
    val listState = rememberLazyListState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.post_feed)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (val state = uiState) {
                is FeedUiState.Loading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                is FeedUiState.Success -> {
                    var isRefreshing by remember { mutableStateOf(false) }

                    PullToRefreshBox(
                        isRefreshing = isRefreshing,
                        onRefresh = {
                            isRefreshing = true
                            viewModel.loadPosts(refresh = true)
                        },
                        modifier = Modifier.fillMaxSize()
                    ) {
                        LaunchedEffect(state.posts) {
                            isRefreshing = false
                        }

                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(vertical = Dimens.spacingSmall),
                            flingBehavior = ScrollableDefaults.flingBehavior()
                        ) {
                            items(
                                count = state.posts.size,
                                key = { index -> state.posts[index].id }
                            ) { index ->
                                val post = state.posts[index]
                                PostItem(
                                    post = post,
                                    onLikeClick = { viewModel.toggleLike(post.id) },
                                    onCommentClick = { viewModel.showCommentDialog(post.id) },
                                    listState = listState,
                                    modifier = Modifier.animateItem()
                                )
                            }

                            if (state.isLoadingMore) {
                                item(key = "loading_indicator") {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(Dimens.paddingLarge),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator()
                                    }
                                }
                            }
                        }
                    }

                    LaunchedEffect(state.posts.size) {
                        var lastTriggerPosition = -1

                        snapshotFlow {
                            val layoutInfo = listState.layoutInfo
                            val lastVisibleItem = layoutInfo.visibleItemsInfo.lastOrNull()
                            val lastIndex = lastVisibleItem?.index ?: -1
                            lastIndex
                        }.collect { lastVisibleIndex ->
                            val totalItems = state.posts.size
                            val currentlyLoading = state.isLoadingMore

                            val triggerOffset = 2
                            val currentTriggerPosition = totalItems - triggerOffset

                            val shouldTrigger = lastVisibleIndex >= currentTriggerPosition &&
                                    currentTriggerPosition > lastTriggerPosition &&
                                    totalItems > 0

                            Log.d(
                                "FeedScreen",
                                "Scroll - lastVisible: $lastVisibleIndex, total: $totalItems, triggerPos: $currentTriggerPosition, loading: $currentlyLoading, shouldTrigger: $shouldTrigger, lastTrigger: $lastTriggerPosition"
                            )

                            if (shouldTrigger && !currentlyLoading) {
                                lastTriggerPosition = currentTriggerPosition
                                Log.d(
                                    "FeedScreen",
                                    "Triggering loadPosts at position $lastVisibleIndex (trigger: $currentTriggerPosition)"
                                )
                                viewModel.loadPosts()
                            }
                        }
                    }
                }

                is FeedUiState.Error -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(Dimens.spacingMedium))
                        Button(onClick = { viewModel.loadPosts(refresh = true) }) {
                            Text(stringResource(R.string.retry))
                        }
                    }
                }
            }
        }

        if (commentDialogState.isVisible) {
            CommentDialog(
                isLoading = commentDialogState.isLoading,
                onDismiss = { viewModel.hideCommentDialog() },
                onSubmit = { content -> viewModel.addComment(content) }
            )
        }
    }
}
