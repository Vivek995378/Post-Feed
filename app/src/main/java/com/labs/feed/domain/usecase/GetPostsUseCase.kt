package com.labs.feed.domain.usecase

import com.labs.feed.data.repository.PostRepositoryImpl
import com.labs.feed.domain.model.Post
import com.labs.feed.domain.repository.PostRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetPostsUseCase @Inject constructor(
    private val repository: PostRepository
) {
    operator fun invoke(page: Int = 0, pageSize: Int = 10): Flow<List<Post>> {
        return repository.getPosts(page, pageSize)
    }

    fun getTotalCount(): Int {
        return (repository as? PostRepositoryImpl)?.getTotalCount() ?: 0
    }
}
