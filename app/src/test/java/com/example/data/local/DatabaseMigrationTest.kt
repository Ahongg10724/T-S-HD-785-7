package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Creates the v1 database through a test-only Room v1 definition, inserts
 * user-owned data, closes it, and opens the same file through production Room v2.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class DatabaseMigrationTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val databaseName = "hd785_v1_migration_test.db"
    private var v1Database: V1Hd785Database? = null
    private var v2Database: Hd785Database? = null

    @After
    fun tearDown() {
        v1Database?.close()
        v2Database?.close()
        context.deleteDatabase(databaseName)
    }

    @Test
    fun migratesRoomV1DatabaseAndPreservesUserData() = runBlocking {
        context.deleteDatabase(databaseName)

        // Create and populate a genuine Room v1 database on disk.
        v1Database = Room.databaseBuilder(
            context,
            V1Hd785Database::class.java,
            databaseName
        ).build()

        v1Database!!.troubleshootingDao().insert(
            V1TroubleshootingCodeEntity(
                id = 41,
                code = "MIGRATION-001",
                actionCode = "E01",
                systemCategory = "ENGINE",
                controllerName = "Engine Controller",
                severity = "WARNING",
                title = "Old title",
                titleId = "Judul lama",
                description = "Old description",
                symptoms = "Old symptom",
                probableCauses = "Old cause",
                troubleshootingSteps = "Old steps",
                isBookmarked = true,
                techNotes = "Keep this technician note",
                lastViewedAt = 987654321L
            )
        )
        v1Database!!.close()
        v1Database = null

        // Open that exact file using the production Room v2 database and migration.
        v2Database = Room.databaseBuilder(
            context,
            Hd785Database::class.java,
            databaseName
        )
            .addMigrations(Hd785Database.MIGRATION_1_2)
            .build()

        val dao = v2Database!!.troubleshootingDao()
        val migrated = dao.getCodeByCode("MIGRATION-001")

        assertNotNull("Existing Room v1 row must survive migration", migrated)
        assertEquals(41, migrated!!.id)
        assertEquals(true, migrated.isBookmarked)
        assertEquals("Keep this technician note", migrated.techNotes)
        assertEquals(987654321L, migrated.lastViewedAt)

        // The v2-only columns must be added with the production migration defaults.
        assertEquals("", migrated.manualReference)
        assertEquals("", migrated.serialApplicability)
        assertEquals("", migrated.relatedInformation)

        assertEquals(
            0,
            dao.getSeedVersion(TroubleshootingDao.SEED_VERSION_KEY)
        )
        assertEquals(1, dao.getCount())
    }
}

/** Test-only schema matching the application's historical Room database v1. */
@Entity(
    tableName = "troubleshooting_codes",
    indices = [
        Index(value = ["code"], unique = true),
        Index(value = ["systemCategory"]),
        Index(value = ["severity"])
    ]
)
data class V1TroubleshootingCodeEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val code: String,
    val actionCode: String,
    val systemCategory: String,
    val controllerName: String,
    val severity: String,
    val title: String,
    val titleId: String,
    val description: String,
    val symptoms: String,
    val probableCauses: String,
    val troubleshootingSteps: String,
    val isBookmarked: Boolean = false,
    val techNotes: String = "",
    val lastViewedAt: Long = 0L
)

@Dao
interface V1TroubleshootingDao {
    @Insert
    suspend fun insert(code: V1TroubleshootingCodeEntity)
}

@Database(
    entities = [V1TroubleshootingCodeEntity::class],
    version = 1,
    exportSchema = false
)
abstract class V1Hd785Database : RoomDatabase() {
    abstract fun troubleshootingDao(): V1TroubleshootingDao
}
