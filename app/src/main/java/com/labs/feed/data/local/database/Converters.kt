package com.labs.feed.data.local.database

import androidx.room.TypeConverter
import com.labs.feed.domain.model.PostType

class Converters {
    @TypeConverter
    fun fromPostType(value: PostType): String {
        return value.name
    }

    @TypeConverter
    fun toPostType(value: String): PostType {
        return PostType.valueOf(value)
    }
}
