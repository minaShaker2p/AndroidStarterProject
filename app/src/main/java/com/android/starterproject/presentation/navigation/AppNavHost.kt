package com.android.starterproject.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.android.starterproject.presentation.postdetail.PostDetailScreen
import com.android.starterproject.presentation.posts.PostsScreen

/** The app's navigation graph. Register new screens here. */
@Composable
fun AppNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = PostsRoute,
        modifier = modifier,
    ) {
        composable<PostsRoute> {
            PostsScreen(onPostClick = { id -> navController.navigate(PostDetailRoute(id)) })
        }
        composable<PostDetailRoute> {
            PostDetailScreen(onBack = { navController.popBackStack() })
        }
    }
}
