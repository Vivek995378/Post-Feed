package com.labs.feed.domain.usecase

import com.labs.feed.domain.model.Comment
import com.labs.feed.domain.repository.PostRepository
import javax.inject.Inject

class AddCommentUseCase @Inject constructor(
    private val repository: PostRepository
) {
    suspend operator fun invoke(postId: String, content: String): Result<Comment> {
        return repository.addComment(postId, content)
    }
}
