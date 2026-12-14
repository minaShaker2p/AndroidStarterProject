package com.android.starterproject.presentation.posts

import com.android.starterproject.domain.model.Post
import com.android.starterproject.domain.result.AppError

/**
 * What the posts screen is showing. Exactly one of these at a time, so the screen never has to
 * guess its mode from a combination of flags.
 */
sealed interface PostsUiState {

    /** First load, nothing cached yet. */
    data object Loading : PostsUiState

    /**
     * Posts to show. [isRefreshing] is true while a background refresh is running.
     * [userMessage] is a failed refresh to tell the user about while the cached list stays on
     * screen; clear it with [PostsViewModel.onUserMessageShown].
     */
    data class Content(
        val posts: List<Post>,
        val isRefreshing: Boolean = false,
        val userMessage: AppError? = null,
    ) : PostsUiState

    /** Loaded successfully, but there are no posts. */
    data object Empty : PostsUiState

    /** Nothing cached and the refresh failed. */
    data class Error(val error: AppError) : PostsUiState
}
