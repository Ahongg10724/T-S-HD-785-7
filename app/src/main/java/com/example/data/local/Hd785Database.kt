package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [TroubleshootingCodeEntity::class],
    version = 1,
    exportSchema = false
)
abstract class Hd785Database : RoomDatabase() {
    abstract fun troubleshootingDao(): TroubleshootingDao

    companion object {
        @Volatile
        private var INSTANCE: Hd785Database? = null

        fun getInstance(context: Context): Hd785Database {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    Hd785Database::class.java,
                    "hd785_7_diagnostics.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
