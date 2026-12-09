package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [TroubleshootingCodeEntity::class, SeedMetadataEntity::class],
    version = 2,
    exportSchema = false
)
abstract class Hd785Database : RoomDatabase() {
    abstract fun troubleshootingDao(): TroubleshootingDao

    companion object {
        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "ALTER TABLE troubleshooting_codes ADD COLUMN manualReference TEXT NOT NULL DEFAULT ''"
                )
                database.execSQL(
                    "ALTER TABLE troubleshooting_codes ADD COLUMN serialApplicability TEXT NOT NULL DEFAULT ''"
                )
                database.execSQL(
                    "ALTER TABLE troubleshooting_codes ADD COLUMN relatedInformation TEXT NOT NULL DEFAULT ''"
                )
                database.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS seed_metadata (
                        `key` TEXT NOT NULL,
                        version INTEGER NOT NULL,
                        PRIMARY KEY(`key`)
                    )
                    """.trimIndent()
                )
                database.execSQL(
                    "INSERT OR REPLACE INTO seed_metadata (`key`, version) VALUES ('hd785_seed', 0)"
                )
            }
        }

        @Volatile
        private var INSTANCE: Hd785Database? = null

        fun getInstance(context: Context): Hd785Database {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    Hd785Database::class.java,
                    "hd785_7_diagnostics.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
