package com.android.starterproject.data.repository

import com.android.starterproject.data.local.PostDao
import com.android.starterproject.data.mapper.toDomain
import com.android.starterproject.data.mapper.toEntity
import com.android.starterproject.data.remote.ApiService
import com.android.starterproject.domain.model.Post
import com.android.starterproject.domain.repository.PostRepository
import com.android.starterproject.domain.result.AppError
import com.android.starterproject.domain.result.AppResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class PostRepositoryImpl @Inject constructor(
    private val api: ApiService,
    private val dao: PostDao,
) : PostRepository {

    override fun observePosts(): Flow<List<Post>> =
        dao.observePosts().map { entities -> entities.map { it.toDomain() } }

    override fun observePost(id: Int): Flow<Post?> =
        dao.observePost(id).map { it?.toDomain() }

    override suspend fun refreshPosts(): AppResult<Unit> =
        try {
            // Upsert keeps previously cached rows if the server drops one; clear first if the
            // API is the full truth for your data.
            dao.upsertAll(api.getPosts().map { it.toEntity() })
            AppResult.Success(Unit)
        } catch (e: CancellationException) {
            throw e // never swallow coroutine cancellation
        } catch (e: HttpException) {
            AppResult.Failure(AppError.Http(e.code()))
        } catch (e: IOException) {
            AppResult.Failure(AppError.Network)
        } catch (e: Exception) {
            AppResult.Failure(AppError.Unknown(e))
        }
}
