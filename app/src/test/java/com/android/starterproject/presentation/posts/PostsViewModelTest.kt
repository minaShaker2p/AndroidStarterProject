package com.android.starterproject.presentation.posts

import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import com.android.starterproject.domain.model.Post
import com.android.starterproject.domain.repository.PostRepository
import com.android.starterproject.domain.result.AppError
import com.android.starterproject.domain.result.AppResult
import com.android.starterproject.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class PostsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val posts = listOf(Post(1, 1, "title", "body"))
    private val repository = mockk<PostRepository>()

    private fun createViewModel(
        cached: List<Post> = posts,
        refreshResult: AppResult<Unit> = AppResult.Success(Unit),
    ): PostsViewModel {
        every { repository.observePosts() } returns flowOf(cached)
        coEvery { repository.refreshPosts() } returns refreshResult
        return PostsViewModel(repository)
    }

    @Test
    fun `shows content after a successful refresh`() = runTest {
        val viewModel = createViewModel()

        viewModel.uiState.test {
            val state = awaitState<PostsUiState.Content> { !it.isRefreshing }

            assertEquals(posts, state.posts)
            cancelAndIgnoreRemainingEvents()
        }
        coVerify(exactly = 1) { repository.refreshPosts() }
    }

    @Test
    fun `shows empty when refresh succeeds with no posts`() = runTest {
        val viewModel = createViewModel(cached = emptyList())

        viewModel.uiState.test {
            awaitState<PostsUiState.Empty>()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `shows error when refresh fails and nothing is cached`() = runTest {
        val viewModel = createViewModel(
            cached = emptyList(),
            refreshResult = AppResult.Failure(AppError.Network),
        )

        viewModel.uiState.test {
            val state = awaitState<PostsUiState.Error>()

            assertEquals(AppError.Network, state.error)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `keeps cached content and exposes a message when refresh fails`() = runTest {
        val viewModel = createViewModel(refreshResult = AppResult.Failure(AppError.Http(500)))

        viewModel.uiState.test {
            val failed = awaitState<PostsUiState.Content> { it.userMessage != null }
            assertEquals(posts, failed.posts)
            assertEquals(AppError.Http(500), failed.userMessage)

            viewModel.onUserMessageShown()

            val shown = awaitState<PostsUiState.Content> { it.userMessage == null }
            assertEquals(posts, shown.posts)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `retry after an error recovers to content`() = runTest {
        // A MutableStateFlow stands in for Room: a successful refresh writes into it.
        val database = MutableStateFlow(emptyList<Post>())
        every { repository.observePosts() } returns database
        coEvery { repository.refreshPosts() } returns AppResult.Failure(AppError.Network)
        val viewModel = PostsViewModel(repository)

        viewModel.uiState.test {
            awaitState<PostsUiState.Error>()

            coEvery { repository.refreshPosts() } coAnswers {
                database.value = posts
                AppResult.Success(Unit)
            }
            viewModel.refresh()

            assertEquals(posts, awaitState<PostsUiState.Content>().posts)
            cancelAndIgnoreRemainingEvents()
        }
    }

    /** Skips earlier emissions (the state is built from several flows) until the wanted type. */
    private suspend inline fun <reified S : PostsUiState> ReceiveTurbine<PostsUiState>.awaitState(
        predicate: (S) -> Boolean = { true },
    ): S {
        while (true) {
            val item = awaitItem()
            if (item is S && predicate(item)) return item
        }
    }
}
