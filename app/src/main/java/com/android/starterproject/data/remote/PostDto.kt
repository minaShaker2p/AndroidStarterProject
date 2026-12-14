package com.android.starterproject.data.remote

import com.google.gson.annotations.SerializedName

/** Network model for a post. Keep DTOs in the data layer and map them to domain models. */
data class PostDto(
    @SerializedName("id") val id: Int,
    @SerializedName("userId") val userId: Int,
    @SerializedName("title") val title: String,
    @SerializedName("body") val body: String,
)
