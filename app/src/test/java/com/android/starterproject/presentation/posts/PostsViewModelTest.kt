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
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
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
    fun `refreshes on creation and exposes posts without error`() = runTest {
        val viewModel = createViewModel()

        viewModel.uiState.test {
            val state = awaitState { it.posts.isNotEmpty() && !it.isRefreshing }

            assertEquals(posts, state.posts)
            assertNull(state.error)
            cancelAndIgnoreRemainingEvents()
        }
        coVerify(exactly = 1) { repository.refreshPosts() }
    }

    @Test
    fun `failed refresh exposes the error`() = runTest {
        val viewModel = createViewModel(
            cached = emptyList(),
            refreshResult = AppResult.Failure(AppError.Network),
        )

        viewModel.uiState.test {
            val state = awaitState { it.error != null }

            assertEquals(AppError.Network, state.error)
            assertFalse(state.isRefreshing)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `onErrorShown clears the error`() = runTest {
        val viewModel = createViewModel(refreshResult = AppResult.Failure(AppError.Http(500)))

        viewModel.uiState.test {
            awaitState { it.error != null }

            viewModel.onErrorShown()

            assertNull(awaitState { it.error == null }.error)
            cancelAndIgnoreRemainingEvents()
        }
    }

    /** Skips intermediate emissions (the state is built from several flows) until [predicate]. */
    private suspend fun ReceiveTurbine<PostsUiState>.awaitState(
        predicate: (PostsUiState) -> Boolean,
    ): PostsUiState {
        while (true) {
            val item = awaitItem()
            if (predicate(item)) return item
        }
    }
}
