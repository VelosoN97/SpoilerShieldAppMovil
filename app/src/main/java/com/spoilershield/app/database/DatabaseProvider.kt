
package com.spoilershield.app.database

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object DatabaseProvider {

    @Volatile
    private var INSTANCE: SpoilerShieldDatabase? = null

    // Migración de versión 2 a 3
    private val MIGRATION_2_3 = object : Migration(2, 3) {

        override fun migrate(database: SupportSQLiteDatabase) {

            database.execSQL(
                "ALTER TABLE protected_media ADD COLUMN originalTitle TEXT"
            )
        }
    }

    // Migración de versión 3 a 4
    private val MIGRATION_3_4 = object : Migration(3, 4) {

        override fun migrate(database: SupportSQLiteDatabase) {

            database.execSQL(
                "ALTER TABLE protected_media ADD COLUMN alternativeTitles TEXT"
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
                .addMigrations(
                    MIGRATION_2_3,
                    MIGRATION_3_4
                )
                .build()

            INSTANCE = instance

            instance
        }
    }
}
