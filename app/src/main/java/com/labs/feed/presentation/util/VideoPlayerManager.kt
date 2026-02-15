package com.labs.feed.presentation.util

import androidx.media3.exoplayer.ExoPlayer

object VideoPlayerManager {
    private var currentPlayer: ExoPlayer? = null
    private var currentPostId: String? = null

    fun setCurrentPlayer(player: ExoPlayer, postId: String) {
        if (currentPostId != postId) {
            pauseCurrentPlayer()
            currentPlayer = player
            currentPostId = postId
        }
    }

    fun pauseCurrentPlayer() {
        currentPlayer?.playWhenReady = false
    }

    fun releasePlayer(postId: String) {
        if (currentPostId == postId) {
            currentPlayer = null
            currentPostId = null
        }
    }
}
