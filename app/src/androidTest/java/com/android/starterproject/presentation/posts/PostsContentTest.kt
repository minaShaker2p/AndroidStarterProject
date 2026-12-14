package com.android.starterproject.presentation.posts

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.android.starterproject.domain.model.Post
import com.android.starterproject.domain.result.AppError
import com.android.starterproject.presentation.theme.AppTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/** UI tests drive the stateless [PostsContent], so no Hilt or network is involved. */
class PostsContentTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val posts = listOf(Post(1, 1, "First post", "Body one"), Post(2, 1, "Second post", "Body two"))

    @Test
    fun showsPosts_andReportsClickedId() {
        var clickedId: Int? = null
        composeRule.setContent {
            AppTheme {
                PostsContent(PostsUiState(posts = posts), { clickedId = it }, {}, {})
            }
        }

        composeRule.onNodeWithText("First post").assertIsDisplayed()
        composeRule.onNodeWithText("Second post").performClick()

        assertEquals(2, clickedId)
    }

    @Test
    fun showsErrorAndRetry_whenNoPostsAndRefreshFailed() {
        var retried = false
        composeRule.setContent {
            AppTheme {
                PostsContent(PostsUiState(error = AppError.Network), {}, { retried = true }, {})
            }
        }

        composeRule.onNodeWithText("No connection. Check your internet and try again.").assertIsDisplayed()
        composeRule.onNodeWithText("Retry").performClick()

        assertEquals(true, retried)
    }

    @Test
    fun showsEmptyState_whenNothingToShowAndNotRefreshing() {
        composeRule.setContent {
            AppTheme { PostsContent(PostsUiState(), {}, {}, {}) }
        }

        composeRule.onNodeWithText("No posts yet").assertIsDisplayed()
    }
}
