package com.labs.feed.domain.usecase

import com.labs.feed.domain.model.Post
import com.labs.feed.domain.repository.PostRepository
import javax.inject.Inject

class ToggleLikeUseCase @Inject constructor(
    private val repository: PostRepository
) {
    suspend operator fun invoke(postId: String): Result<Post> {
        return repository.toggleLike(postId)
    }
}
