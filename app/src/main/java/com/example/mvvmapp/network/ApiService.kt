package com.example.mvvmapp.network

import com.example.mvvmapp.model.Post
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {

    /**
     * Fetches paginated posts from JSONPlaceholder.
     * _start = offset (page * pageSize)
     * _limit = number of items per page
     */
    @GET("posts")
    suspend fun getPosts(
        @Query("_start") start: Int,
        @Query("_limit") limit: Int
    ): Response<List<Post>>
}
