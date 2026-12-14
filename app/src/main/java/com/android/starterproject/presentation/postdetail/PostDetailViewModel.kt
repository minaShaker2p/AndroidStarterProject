package com.android.starterproject.presentation.postdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.android.starterproject.domain.model.Post
import com.android.starterproject.domain.repository.PostRepository
import com.android.starterproject.presentation.navigation.PostDetailRoute
import com.android.starterproject.presentation.util.STOP_TIMEOUT_MILLIS
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/** [post] is null once loaded means "not found"; [isLoading] covers the first emission. */
data class PostDetailUiState(
    val post: Post? = null,
    val isLoading: Boolean = true,
)

@HiltViewModel
class PostDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    repository: PostRepository,
) : ViewModel() {

    // Navigation arguments arrive through the type-safe route.
    private val postId = savedStateHandle.toRoute<PostDetailRoute>().id

    val uiState: StateFlow<PostDetailUiState> = repository.observePost(postId)
        .map { post -> PostDetailUiState(post = post, isLoading = false) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = PostDetailUiState(),
        )
}
