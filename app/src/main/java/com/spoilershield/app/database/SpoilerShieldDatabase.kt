package com.spoilershield.app.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [ProtectedMediaEntity::class],
    version = 2,
    exportSchema = false
)

abstract class SpoilerShieldDatabase : RoomDatabase() {
    abstract fun protectedMediaDao(): ProtectedMediaDao
}