
package com.spoilershield.app.database

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object DatabaseProvider {

    @Volatile
    private var INSTANCE: SpoilerShieldDatabase? = null

    // Migración de la versión 2 a la versión 3.
    private val MIGRATION_2_3 = object : Migration(2, 3) {

        override fun migrate(database: SupportSQLiteDatabase) {

            database.execSQL(
                "ALTER TABLE protected_media ADD COLUMN originalTitle TEXT"
            )
        }
    }

    fun getDatabase(context: Context): SpoilerShieldDatabase {

        return INSTANCE ?: synchronized(this) {

            val instance = Room.databaseBuilder(
                context.applicationContext,
                SpoilerShieldDatabase::class.java,
                "spoiler_shield_database"
            )
                .addMigrations(MIGRATION_2_3)
                .build()

            INSTANCE = instance

            instance
        }
    }
}