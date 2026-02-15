package com.labs.feed.di

import com.labs.feed.data.local.dao.CommentDao
import com.labs.feed.data.local.dao.PostDao
import com.labs.feed.data.remote.api.PostApi
import com.labs.feed.data.repository.PostRepositoryImpl
import com.labs.feed.domain.repository.PostRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun providePostRepository(
        postApi: PostApi,
        postDao: PostDao,
        commentDao: CommentDao
    ): PostRepository {
        return PostRepositoryImpl(postApi, postDao, commentDao)
    }
}
