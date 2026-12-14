package com.android.starterproject.data.mapper

import com.android.starterproject.data.local.PostEntity
import com.android.starterproject.data.remote.PostDto
import com.android.starterproject.domain.model.Post

// DTO (network) -> Entity (database) -> Domain model. Each layer owns its own model so a change
// in the API or the schema never leaks into the UI.

fun PostDto.toEntity() = PostEntity(id = id, userId = userId, title = title, body = body)

fun PostEntity.toDomain() = Post(id = id, userId = userId, title = title, body = body)
