package com.labs.feed.presentation.feed.components

import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.PlayerView
import com.labs.feed.presentation.util.VideoPlayerManager
import com.labs.feed.utils.Dimens
import kotlinx.coroutines.delay

@OptIn(UnstableApi::class)
@Composable
fun VideoPostContent(
    videoUrl: String,
    postId: String,
    listState: LazyListState,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val exoPlayer = remember(videoUrl) {
        val httpDataSourceFactory = DefaultHttpDataSource.Factory()
            .setAllowCrossProtocolRedirects(true)

        val mediaSourceFactory = DefaultMediaSourceFactory(context)
            .setDataSourceFactory(httpDataSourceFactory)

        ExoPlayer.Builder(context)
            .setMediaSourceFactory(mediaSourceFactory)
            .build()
            .apply {
                setMediaItem(MediaItem.fromUri(videoUrl))
                prepare()
                repeatMode = Player.REPEAT_MODE_ONE
                volume = 1f
            }
    }

    var isVisible by remember { mutableStateOf(false) }

    LaunchedEffect(listState, postId) {
        snapshotFlow {
            val layoutInfo = listState.layoutInfo
            val visibleItems = layoutInfo.visibleItemsInfo

            val thisItem = visibleItems.find { itemInfo ->
                itemInfo.key == postId
            }

            if (thisItem != null) {
                val itemTop = thisItem.offset
                val itemBottom = thisItem.offset + thisItem.size
                val viewportTop = layoutInfo.viewportStartOffset
                val viewportBottom = layoutInfo.viewportEndOffset

                val visibleHeight = minOf(itemBottom, viewportBottom) - maxOf(itemTop, viewportTop)
                val itemHeight = thisItem.size

                if (itemHeight > 0) {
                    val visibilityPercentage = visibleHeight.toFloat() / itemHeight.toFloat()
                    visibilityPercentage > 0.5f
                } else {
                    false
                }
            } else {
                false
            }
        }.collect { visible ->
            isVisible = visible
        }
    }

    LaunchedEffect(isVisible) {
        if (isVisible) {
            delay(100)
            VideoPlayerManager.setCurrentPlayer(exoPlayer, postId)
            exoPlayer.playWhenReady = true
        } else {
            exoPlayer.playWhenReady = false
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            VideoPlayerManager.releasePlayer(postId)
            exoPlayer.release()
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(Dimens.videoHeight)
            .background(MaterialTheme.colorScheme.surface)
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    useController = true
                    controllerAutoShow = false
                }
            },
            modifier = Modifier.fillMaxSize(),
            update = { playerView ->
                playerView.player = exoPlayer
            }
        )
    }
}
