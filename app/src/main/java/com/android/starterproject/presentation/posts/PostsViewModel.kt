package com.android.starterproject.presentation.posts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.starterproject.domain.repository.PostRepository
import com.android.starterproject.domain.result.AppError
import com.android.starterproject.domain.result.AppResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PostsViewModel @Inject constructor(
    private val repository: PostRepository,
) : ViewModel() {

    /** Internal bookkeeping for the network refresh; the screen only sees [PostsUiState]. */
    private sealed interface RefreshStatus {
        data object Idle : RefreshStatus
        data object Refreshing : RefreshStatus
        data class Failed(val error: AppError) : RefreshStatus
    }

    // Starts as Refreshing so the very first state is Loading, never a flash of Empty.
    private val refreshStatus = MutableStateFlow<RefreshStatus>(RefreshStatus.Refreshing)
    private var refreshJob: Job? = null

    private val _errorEvents = Channel<AppError>(Channel.BUFFERED)

    /**
     * One-off failures to show transiently (a snackbar), emitted when a refresh fails while
     * cached posts are already on screen. Each error is delivered once.
     */
    val errorEvents: Flow<AppError> = _errorEvents.receiveAsFlow()

    /** The database is the source of truth; the refresh status decides the empty cases. */
    val uiState: StateFlow<PostsUiState> = combine(
        repository.observePosts(),
        refreshStatus,
    ) { posts, status ->
        when {
            posts.isNotEmpty() ->
                PostsUiState.Content(posts, isRefreshing = status is RefreshStatus.Refreshing)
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
                is AppResult.Failure -> {
                    if (repository.observePosts().first().isNotEmpty()) {
                        // Keep showing the cached list and tell the user once.
                        _errorEvents.send(result.error)
                        RefreshStatus.Idle
                    } else {
                        RefreshStatus.Failed(result.error)
                    }
                }
            }
        }
    }

    private companion object {
        /** Keeps the flow alive across configuration changes without leaking when backgrounded. */
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
