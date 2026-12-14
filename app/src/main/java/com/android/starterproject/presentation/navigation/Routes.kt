package com.android.starterproject.presentation.navigation

import kotlinx.serialization.Serializable

// Type-safe routes: a screen's arguments are the properties of its route class. Read them in a
// ViewModel with savedStateHandle.toRoute<...>().

@Serializable
data object PostsRoute

@Serializable
data class PostDetailRoute(val id: Int)
