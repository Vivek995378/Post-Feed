package com.labs.feed.di

import android.content.Context
import androidx.room.Room
import com.labs.feed.data.local.dao.CommentDao
import com.labs.feed.data.local.dao.PostDao
import com.labs.feed.data.local.database.PostFeedDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): PostFeedDatabase {
        return Room.databaseBuilder(
            context,
            PostFeedDatabase::class.java,
            "post_feed_db"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun providePostDao(database: PostFeedDatabase): PostDao {
        return database.postDao()
    }

    @Provides
    fun provideCommentDao(database: PostFeedDatabase): CommentDao {
        return database.commentDao()
    }
}
