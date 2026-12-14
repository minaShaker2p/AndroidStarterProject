package com.android.starterproject.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

/**
 * Single Room database. Bump [version] and add a Migration whenever the schema changes;
 * exported schemas live in app/schemas and should be committed.
 */
@Database(
    entities = [PostEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun postDao(): PostDao

    companion object {
        const val NAME = "starter.db"
    }
}
