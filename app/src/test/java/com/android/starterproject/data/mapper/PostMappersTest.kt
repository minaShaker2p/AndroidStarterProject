package com.android.starterproject.data.mapper

import com.android.starterproject.data.local.PostEntity
import com.android.starterproject.data.remote.PostDto
import com.android.starterproject.domain.model.Post
import org.junit.Assert.assertEquals
import org.junit.Test

class PostMappersTest {

    @Test
    fun `dto maps to entity`() {
        val dto = PostDto(id = 1, userId = 2, title = "title", body = "body")

        assertEquals(PostEntity(id = 1, userId = 2, title = "title", body = "body"), dto.toEntity())
    }

    @Test
    fun `entity maps to domain`() {
        val entity = PostEntity(id = 1, userId = 2, title = "title", body = "body")

        assertEquals(Post(id = 1, userId = 2, title = "title", body = "body"), entity.toDomain())
    }
}
