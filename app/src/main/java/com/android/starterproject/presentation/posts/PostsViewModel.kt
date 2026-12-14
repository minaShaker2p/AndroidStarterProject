package com.android.starterproject.presentation.posts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.starterproject.domain.repository.PostRepository
import com.android.starterproject.domain.result.AppError
import com.android.starterproject.domain.result.AppResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PostsViewModel @Inject constructor(
    private val repository: PostRepository,
) : ViewModel() {

    private val isRefreshing = MutableStateFlow(false)
    private val error = MutableStateFlow<AppError?>(null)

    /** Posts come from the database; refresh status and errors are layered on top. */
    val uiState: StateFlow<PostsUiState> = combine(
        repository.observePosts(),
        isRefreshing,
        error,
    ) { posts, refreshing, error ->
        PostsUiState(posts = posts, isRefreshing = refreshing, error = error)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = PostsUiState(isRefreshing = true),
    )

    init {
        refresh()
    }

    fun refresh() {
        if (isRefreshing.value) return
        viewModelScope.launch {
            isRefreshing.value = true
            when (val result = repository.refreshPosts()) {
                is AppResult.Success -> error.value = null
                is AppResult.Failure -> error.value = result.error
            }
            isRefreshing.value = false
        }
    }

    fun onErrorShown() {
        error.value = null
    }

    private companion object {
        /** Keeps the flow alive across configuration changes without leaking when backgrounded. */
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
