package com.labs.feed.data.remote.api

import com.labs.feed.data.remote.dto.ApiResponse
import retrofit2.http.GET

interface PostApi {
    @GET("2305f392-8413-43c9-bd3c-2223e17d1183")
    suspend fun getPosts(
        @retrofit2.http.Query("page") page: Int,
        @retrofit2.http.Query("pageSize") pageSize: Int
    ): ApiResponse
}
