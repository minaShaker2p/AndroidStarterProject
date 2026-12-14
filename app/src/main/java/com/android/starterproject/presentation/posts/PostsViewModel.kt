package com.android.starterproject.presentation.posts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.starterproject.domain.repository.PostRepository
import com.android.starterproject.domain.result.AppError
import com.android.starterproject.domain.result.AppResult
import com.android.starterproject.presentation.util.STOP_TIMEOUT_MILLIS
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PostsViewModel @Inject constructor(
    private val repository: PostRepository,
) : ViewModel() {

    // Starts as Refreshing so the very first state is Loading, never a flash of Empty.
    private val refreshStatus = MutableStateFlow<RefreshStatus>(RefreshStatus.Refreshing)
    private var refreshJob: Job? = null

    /** The database is the source of truth; the refresh status decides the empty cases. */
    val uiState: StateFlow<PostsUiState> = combine(
        repository.observePosts(),
        refreshStatus,
    ) { posts, status ->
        when {
            posts.isNotEmpty() -> PostsUiState.Content(
                posts = posts,
                isRefreshing = status is RefreshStatus.Refreshing,
                // A failed refresh keeps the cached list and adds a message on top.
                userMessage = (status as? RefreshStatus.Failed)?.error,
            )
            status is RefreshStatus.Refreshing -> PostsUiState.Loading
            status is RefreshStatus.Failed -> PostsUiState.Error(status.error)
            else -> PostsUiState.Empty
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = PostsUiState.Loading,
    )

    init {
        refresh()
    }

    fun refresh() {
        if (refreshJob?.isActive == true) return
        refreshJob = viewModelScope.launch {
            refreshStatus.value = RefreshStatus.Refreshing
            refreshStatus.value = when (val result = repository.refreshPosts()) {
                is AppResult.Success -> RefreshStatus.Idle
                is AppResult.Failure -> RefreshStatus.Failed(result.error)
            }
        }
    }

    /** Call once the screen has shown [PostsUiState.Content.userMessage]. */
    fun onUserMessageShown() {
        refreshStatus.update { if (it is RefreshStatus.Failed) RefreshStatus.Idle else it }
    }

    /** Internal bookkeeping for the network refresh; the screen only sees [PostsUiState]. */
    private sealed interface RefreshStatus {
        data object Idle : RefreshStatus
        data object Refreshing : RefreshStatus
        data class Failed(val error: AppError) : RefreshStatus
    }
}
