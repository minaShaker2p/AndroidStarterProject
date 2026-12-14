package com.android.starterproject.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Database row for a post. Sample entity; replace per project. */
@Entity(tableName = "posts")
data class PostEntity(
    @PrimaryKey val id: Int,
    val userId: Int,
    val title: String,
    val body: String,
)
