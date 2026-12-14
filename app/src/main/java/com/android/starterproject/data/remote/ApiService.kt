package com.android.starterproject.data.remote

import retrofit2.http.GET
import retrofit2.http.Path

/** Retrofit interface. Sample endpoints against the placeholder API; replace per project. */
interface ApiService {

    @GET("posts")
    suspend fun getPosts(): List<PostDto>

    @GET("posts/{id}")
    suspend fun getPost(@Path("id") id: Int): PostDto
}
