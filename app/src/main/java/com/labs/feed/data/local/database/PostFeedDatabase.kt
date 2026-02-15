package com.labs.feed.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.labs.feed.data.local.dao.CommentDao
import com.labs.feed.data.local.dao.PostDao
import com.labs.feed.data.local.entity.CommentEntity
import com.labs.feed.data.local.entity.PostEntity

@Database(
    entities = [PostEntity::class, CommentEntity::class],
    version = 4,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class PostFeedDatabase : RoomDatabase() {
    abstract fun postDao(): PostDao
    abstract fun commentDao(): CommentDao
}
