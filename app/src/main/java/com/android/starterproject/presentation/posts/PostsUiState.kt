package com.android.starterproject.presentation.posts

import com.android.starterproject.domain.model.Post
import com.android.starterproject.domain.result.AppError

/**
 * Everything the posts screen needs to draw itself. The screen is a pure function of this state.
 *
 * - [isRefreshing] true while a network refresh is in flight.
 * - [error] the last refresh failure, or null. Cleared by [PostsViewModel.onErrorShown].
 */
data class PostsUiState(
    val posts: List<Post> = emptyList(),
    val isRefreshing: Boolean = false,
    val error: AppError? = null,
)
