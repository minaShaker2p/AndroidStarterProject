package com.android.starterproject.presentation.posts

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.android.starterproject.R
import com.android.starterproject.domain.model.Post
import com.android.starterproject.domain.result.AppError
import com.android.starterproject.presentation.theme.AppTheme
import com.android.starterproject.presentation.util.message

/** Stateful entry point: wires the ViewModel to the stateless [PostsContent]. */
@Composable
fun PostsScreen(
    onPostClick: (Int) -> Unit,
    viewModel: PostsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    PostsContent(
        state = state,
        onPostClick = onPostClick,
        onRefresh = viewModel::refresh,
        onErrorShown = viewModel::onErrorShown,
    )
}

/** Stateless UI: easy to preview and to test, because it only depends on its parameters. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostsContent(
    state: PostsUiState,
    onPostClick: (Int) -> Unit,
    onRefresh: () -> Unit,
    onErrorShown: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val errorMessage = state.error?.message()

    // With cached posts on screen, a failed refresh is a transient snackbar. With nothing to
    // show, the error fills the screen instead (see below).
    LaunchedEffect(state.error) {
        if (errorMessage != null && state.posts.isNotEmpty()) {
            snackbarHostState.showSnackbar(errorMessage)
            onErrorShown()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text(stringResource(R.string.posts_title)) }) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
        ) {
            when {
                state.posts.isNotEmpty() -> PostList(state.posts, onPostClick)
                errorMessage != null -> MessageWithRetry(errorMessage, onRetry = onRefresh)
                !state.isRefreshing -> MessageWithRetry(
                    stringResource(R.string.posts_empty),
                    onRetry = onRefresh,
                )
            }
        }
    }
}

@Composable
private fun PostList(posts: List<Post>, onPostClick: (Int) -> Unit) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(posts, key = { it.id }) { post ->
            ListItem(
                headlineContent = { Text(post.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                supportingContent = { Text(post.body, maxLines = 2, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.clickable { onPostClick(post.id) },
            )
            HorizontalDivider()
        }
    }
}

@Composable
private fun MessageWithRetry(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(message)
        Button(onClick = onRetry) { Text(stringResource(R.string.action_retry)) }
    }
}

private val previewPosts = listOf(
    Post(1, 1, "First post", "A short body for the first post."),
    Post(2, 1, "Second post", "Another body, this one a little longer than the first."),
)

@Preview(showBackground = true)
@Composable
private fun PostsContentPreview() {
    AppTheme(dynamicColor = false) {
        PostsContent(PostsUiState(posts = previewPosts), {}, {}, {})
    }
}

@Preview(showBackground = true)
@Composable
private fun PostsContentErrorPreview() {
    AppTheme(dynamicColor = false) {
        PostsContent(PostsUiState(error = AppError.Network), {}, {}, {})
    }
}
