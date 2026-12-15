package com.spoilershield.app.database

import android.content.Context
import androidx.room.Room

object DatabaseProvider {

    @Volatile
    private var INSTANCE: SpoilerShieldDatabase? = null

    fun getDatabase(context: Context): SpoilerShieldDatabase {
        return INSTANCE ?: synchronized(this) {
            val instance = Room.databaseBuilder(
                context.applicationContext,
                SpoilerShieldDatabase::class.java,
                "spoiler_shield_database"
            )
                .fallbackToDestructiveMigration(true)
                .build()

            INSTANCE = instance

            instance
        }
    }
}