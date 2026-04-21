package com.example.mvvmapp.repository

import com.example.mvvmapp.model.Post
import com.example.mvvmapp.model.Resource
import com.example.mvvmapp.network.RetrofitClient

class PostRepository {

    private val apiService = RetrofitClient.apiService

    suspend fun getPosts(page: Int, pageSize: Int): Resource<List<Post>> {
        return try {
            val start = page * pageSize
            val response = apiService.getPosts(start = start, limit = pageSize)

            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    Resource.Success(body)
                } else {
                    Resource.Error("Empty response body")
                }
            } else {
                Resource.Error("Error: ${response.code()} - ${response.message()}")
            }
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Unknown error occurred")
        }
    }
}
