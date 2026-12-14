package com.android.starterproject.domain.repository

import com.android.starterproject.domain.model.Post
import com.android.starterproject.domain.result.AppResult
import kotlinx.coroutines.flow.Flow

/**
 * Single source of truth for posts. The local database is what the UI observes; [refreshPosts]
 * pulls fresh data from the network into it.
 */
interface PostRepository {

    fun observePosts(): Flow<List<Post>>

    fun observePost(id: Int): Flow<Post?>

    /** Fetches posts from the network and stores them locally. Never throws. */
    suspend fun refreshPosts(): AppResult<Unit>
}
