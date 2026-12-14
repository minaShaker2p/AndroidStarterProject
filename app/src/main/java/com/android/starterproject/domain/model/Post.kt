package com.android.starterproject.domain.model

/** Domain model: what the rest of the app knows about a post. No framework or library types. */
data class Post(
    val id: Int,
    val userId: Int,
    val title: String,
    val body: String,
)
