package com.example.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * Builds a real on-disk SQLite database using the v1 table definition,
 * inserts user-owned values, then opens it through Room v2 and executes
 * the production MIGRATION_1_2.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class DatabaseMigrationTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val databaseName = "hd785_v1_migration_test.db"
    private var roomDatabase: Hd785Database? = null

    @After
    fun tearDown() {
        roomDatabase?.close()
        context.deleteDatabase(databaseName)
    }

    @Test
    fun migratesRealV1DatabaseAndPreservesUserData() = runBlocking {
        context.deleteDatabase(databaseName)
        createVersion1Database()

        roomDatabase = Room.databaseBuilder(
            context,
            Hd785Database::class.java,
            databaseName
        )
            .addMigrations(Hd785Database.MIGRATION_1_2)
            .build()

        val dao = roomDatabase!!.troubleshootingDao()
        val migrated = dao.getCodeByCode("MIGRATION-001")

        assertNotNull("Existing v1 row must survive migration", migrated)
        assertEquals(41, migrated!!.id)
        assertEquals(true, migrated.isBookmarked)
        assertEquals("Keep this technician note", migrated.techNotes)
        assertEquals(987654321L, migrated.lastViewedAt)

        // New v2 metadata columns must exist and use the migration defaults.
        assertEquals("", migrated.manualReference)
        assertEquals("", migrated.serialApplicability)
        assertEquals("", migrated.relatedInformation)

        assertEquals(
            0,
            dao.getSeedVersion(TroubleshootingDao.SEED_VERSION_KEY)
        )
        assertEquals(1, dao.getCount())
    }

    private fun createVersion1Database() {
        val helper = object : SQLiteOpenHelper(context, databaseName, null, 1) {
            override fun onCreate(db: SQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS troubleshooting_codes (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        code TEXT NOT NULL,
                        actionCode TEXT NOT NULL,
                        systemCategory TEXT NOT NULL,
                        controllerName TEXT NOT NULL,
                        severity TEXT NOT NULL,
                        title TEXT NOT NULL,
                        titleId TEXT NOT NULL,
                        description TEXT NOT NULL,
                        symptoms TEXT NOT NULL,
                        probableCauses TEXT NOT NULL,
                        troubleshootingSteps TEXT NOT NULL,
                        isBookmarked INTEGER NOT NULL,
                        techNotes TEXT NOT NULL,
                        lastViewedAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_troubleshooting_codes_code ON troubleshooting_codes(code)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_troubleshooting_codes_systemCategory ON troubleshooting_codes(systemCategory)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_troubleshooting_codes_severity ON troubleshooting_codes(severity)"
                )
                db.execSQL(
                    """
                    INSERT INTO troubleshooting_codes (
                        id, code, actionCode, systemCategory, controllerName,
                        severity, title, titleId, description, symptoms,
                        probableCauses, troubleshootingSteps, isBookmarked,
                        techNotes, lastViewedAt
                    ) VALUES (
                        41, 'MIGRATION-001', 'E01', 'ENGINE', 'Engine Controller',
                        'WARNING', 'Old title', 'Judul lama', 'Old description',
                        'Old symptom', 'Old cause', 'Old steps', 1,
                        'Keep this technician note', 987654321
                    )
                    """.trimIndent()
                )
            }

            override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
                error("Test fixture must start at v1; unexpected upgrade $oldVersion->$newVersion")
            }
        }
        helper.writableDatabase
        helper.close()
    }
}
