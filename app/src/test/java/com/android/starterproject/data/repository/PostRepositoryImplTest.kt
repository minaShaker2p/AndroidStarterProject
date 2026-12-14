package com.android.starterproject.data.repository

import com.android.starterproject.data.local.PostDao
import com.android.starterproject.data.local.PostEntity
import com.android.starterproject.data.remote.ApiService
import com.android.starterproject.data.remote.PostDto
import com.android.starterproject.domain.model.Post
import com.android.starterproject.domain.result.AppError
import com.android.starterproject.domain.result.AppResult
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class PostRepositoryImplTest {

    private val api = mockk<ApiService>()
    private val dao = mockk<PostDao>(relaxed = true)
    private val repository = PostRepositoryImpl(api, dao)

    @Test
    fun `observePosts maps entities to domain models`() = runTest {
        every { dao.observePosts() } returns flowOf(listOf(PostEntity(1, 2, "t", "b")))

        assertEquals(listOf(Post(1, 2, "t", "b")), repository.observePosts().first())
    }

    @Test
    fun `refresh stores network posts in the database`() = runTest {
        coEvery { api.getPosts() } returns listOf(PostDto(1, 2, "t", "b"))

        val result = repository.refreshPosts()

        assertEquals(AppResult.Success(Unit), result)
        coVerify { dao.upsertAll(listOf(PostEntity(1, 2, "t", "b"))) }
    }

    @Test
    fun `refresh maps IOException to Network error`() = runTest {
        coEvery { api.getPosts() } throws IOException("offline")

        assertEquals(AppResult.Failure(AppError.Network), repository.refreshPosts())
    }

    @Test
    fun `refresh maps HttpException to Http error with status code`() = runTest {
        val response = Response.error<List<PostDto>>(503, "".toResponseBody(null))
        coEvery { api.getPosts() } throws HttpException(response)

        assertEquals(AppResult.Failure(AppError.Http(503)), repository.refreshPosts())
    }

    @Test
    fun `refresh maps unexpected exceptions to Unknown error`() = runTest {
        coEvery { api.getPosts() } throws IllegalStateException("boom")

        val result = repository.refreshPosts()

        assertTrue(result is AppResult.Failure && result.error is AppError.Unknown)
    }
}
