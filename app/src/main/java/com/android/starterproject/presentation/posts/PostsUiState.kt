package com.android.starterproject.presentation.posts

import com.android.starterproject.domain.model.Post
import com.android.starterproject.domain.result.AppError

/**
 * What the posts screen is showing. Exactly one of these at a time, so the screen never has to
 * guess its mode from a combination of flags.
 *
 * A refresh that fails while [Content] is on screen is not a state: the cached list stays put and
 * the failure is sent once through [PostsViewModel.errorEvents].
 */
sealed interface PostsUiState {

    /** First load, nothing cached yet. */
    data object Loading : PostsUiState

    /** Posts to show. [isRefreshing] is true while a background refresh is running. */
    data class Content(
        val posts: List<Post>,
        val isRefreshing: Boolean = false,
    ) : PostsUiState

    /** Loaded successfully, but there are no posts. */
    data object Empty : PostsUiState

    /** Nothing cached and the refresh failed. */
    data class Error(val error: AppError) : PostsUiState
}
