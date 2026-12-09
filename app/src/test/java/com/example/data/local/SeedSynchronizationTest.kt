package com.example.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SeedSynchronizationTest {

    private lateinit var database: Hd785Database
    private lateinit var dao: TroubleshootingDao

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext<Context>(),
            Hd785Database::class.java
        ).allowMainThreadQueries().build()
        dao = database.troubleshootingDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun synchronizationPreservesUserOwnedFieldsWhenSeedContentChanges() = runBlocking {
        val original = sampleCode()
        dao.insertAll(listOf(original))
        val stored = dao.getCodeByCode(original.code)!!
        dao.updateBookmark(stored.id, true)
        dao.updateTechNotes(stored.id, "Technician note must survive")
        dao.markViewed(stored.id, 123456L)

        val revisedSeed = original.copy(
            title = "Revised manual title",
            description = "Revised source-controlled description",
            manualReference = "Shop Manual",
            serialApplicability = "30001 and up",
            relatedInformation = "Source-linked information"
        )
        dao.synchronizeSeed(listOf(revisedSeed), 1)

        val actual = dao.getCodeByCode(original.code)!!
        assertEquals(stored.id, actual.id)
        assertEquals("Revised manual title", actual.title)
        assertEquals("Revised source-controlled description", actual.description)
        assertEquals("Shop Manual", actual.manualReference)
        assertEquals("30001 and up", actual.serialApplicability)
        assertEquals("Source-linked information", actual.relatedInformation)
        assertTrue(actual.isBookmarked)
        assertEquals("Technician note must survive", actual.techNotes)
        assertEquals(123456L, actual.lastViewedAt)
        assertEquals(1, dao.getSeedVersion(TroubleshootingDao.SEED_VERSION_KEY))
    }

    @Test
    fun synchronizationInsertsNewCodesWithoutDeletingLocalRows() = runBlocking {
        val localOnly = sampleCode().copy(code = "LOCAL-ONLY")
        val seedCode = sampleCode().copy(code = "SEED-NEW")
        dao.insertAll(listOf(localOnly))

        dao.synchronizeSeed(listOf(seedCode), 1)

        assertEquals(2, dao.getCount())
        assertNotEquals(null, dao.getCodeByCode("LOCAL-ONLY"))
        assertNotEquals(null, dao.getCodeByCode("SEED-NEW"))
    }

    @Test
    fun synchronizationRollsBackCodeChangesWhenSeedMetadataWriteFails() = runBlocking {
        val original = sampleCode()
        dao.insertAll(listOf(original))
        dao.putSeedMetadata(
            SeedMetadataEntity(
                key = TroubleshootingDao.SEED_VERSION_KEY,
                version = 7
            )
        )

        // Fail at the final metadata write, after code updates/inserts have run.
        database.openHelper.writableDatabase.execSQL(
            """
            CREATE TRIGGER fail_seed_metadata_insert
            BEFORE INSERT ON seed_metadata
            BEGIN
                SELECT RAISE(ABORT, 'forced metadata write failure');
            END
            """.trimIndent()
        )

        val revisedExisting = original.copy(
            title = "This update must roll back",
            description = "This description must roll back"
        )
        val newSeed = sampleCode().copy(code = "SEED-ROLLBACK-NEW")

        var failure: Exception? = null
        try {
            dao.synchronizeSeed(listOf(revisedExisting, newSeed), 8)
        } catch (exception: Exception) {
            failure = exception
        }

        assertNotEquals(
            "Synchronization must fail when the metadata trigger aborts the write",
            null,
            failure
        )

        // Neither the earlier update nor the insert may survive the failed transaction.
        val unchanged = dao.getCodeByCode(original.code)!!
        assertEquals(original.title, unchanged.title)
        assertEquals(original.description, unchanged.description)
        assertEquals(null, dao.getCodeByCode("SEED-ROLLBACK-NEW"))

        // The previous seed version must remain intact; version 8 must not be committed.
        assertEquals(
            7,
            dao.getSeedVersion(TroubleshootingDao.SEED_VERSION_KEY)
        )
        assertEquals(1, dao.getCount())
    }

    @Test
    fun repeatedSynchronizationDoesNotDuplicateCodes() = runBlocking {
        val seedCode = sampleCode()
        dao.synchronizeSeed(listOf(seedCode), 1)
        dao.synchronizeSeed(listOf(seedCode.copy(title = "Updated")), 1)

        assertEquals(1, dao.getCount())
        assertEquals("Updated", dao.getCodeByCode(seedCode.code)?.title)
    }

    private fun sampleCode() = TroubleshootingCodeEntity(
        code = "TEST-001",
        actionCode = "E01",
        systemCategory = "ENGINE",
        controllerName = "Engine Controller",
        severity = "WARNING",
        title = "Test title",
        titleId = "Judul tes",
        description = "Test description",
        symptoms = "",
        probableCauses = "Test cause",
        troubleshootingSteps = "Test steps"
    )
}
