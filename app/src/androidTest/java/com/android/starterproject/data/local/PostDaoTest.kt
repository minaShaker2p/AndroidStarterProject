package com.android.starterproject.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Runs against a real (in-memory) SQLite database on a device or emulator. */
@RunWith(AndroidJUnit4::class)
class PostDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var dao: PostDao

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java,
        ).build()
        dao = database.postDao()
    }

    @After
    fun tearDown() = database.close()

    @Test
    fun upsertAll_then_observePosts_returnsPostsOrderedById() = runTest {
        dao.upsertAll(listOf(PostEntity(2, 1, "b", "b"), PostEntity(1, 1, "a", "a")))

        assertEquals(listOf(1, 2), dao.observePosts().first().map { it.id })
    }

    @Test
    fun upsertAll_replacesExistingRow() = runTest {
        dao.upsertAll(listOf(PostEntity(1, 1, "old", "old")))
        dao.upsertAll(listOf(PostEntity(1, 1, "new", "new")))

        assertEquals("new", dao.observePost(1).first()?.title)
    }

    @Test
    fun observePost_returnsNullWhenMissing() = runTest {
        assertNull(dao.observePost(42).first())
    }

    @Test
    fun clear_removesAllRows() = runTest {
        dao.upsertAll(listOf(PostEntity(1, 1, "a", "a")))

        dao.clear()

        assertEquals(emptyList<PostEntity>(), dao.observePosts().first())
    }
}
