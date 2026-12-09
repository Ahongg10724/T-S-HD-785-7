package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.Hd785Database
import com.example.data.local.Hd785SeedData
import com.example.data.model.SeverityLevel
import com.example.data.model.SystemCategory
import com.example.data.repository.TroubleshootingRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ExampleRobolectricTest {

    private lateinit var database: Hd785Database
    private lateinit var repository: TroubleshootingRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, Hd785Database::class.java)
            .allowMainThreadQueries()
            .build()
        repository = TroubleshootingRepository(database.troubleshootingDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("HD785-7 Diag", appName)
    }

    @Test
    fun `offline database seeds all HD785-7 codes and searches accurately`() = runTest {
        repository.ensureSeeded()
        val allCodes = repository.searchCodes("", null, null).first()
        assertEquals(Hd785SeedData.codes.size, allCodes.size)
        assertTrue(allCodes.size >= 45)

        // Exact code search puts CA415 first
        val oilResults = repository.searchCodes("CA415", null, null).first()
        assertTrue(oilResults.isNotEmpty())
        assertEquals("CA415", oilResults.first().code)

        // Indonesian keyword search works offline
        val indoResults = repository.searchCodes("retarder", null, null).first()
        assertTrue(indoResults.any { it.code == "DK10KA" })

        // Category + Severity filter
        val criticalTrans = repository.searchCodes(
            query = "",
            categoryDbKey = SystemCategory.TRANSMISSION.dbKey,
            severityDbKey = SeverityLevel.CRITICAL.dbKey
        ).first()
        assertTrue(criticalTrans.any { it.code == "15SALH" })
        assertTrue(criticalTrans.all { it.systemCategory == SystemCategory.TRANSMISSION.dbKey })
    }

    @Test
    fun `bookmarks and offline technician notes persist in Room`() = runTest {
        repository.ensureSeeded()
        val target = repository.searchCodes("DW45KA", null, null).first().first()

        repository.setBookmark(target.id, true)
        repository.saveTechNotes(target.id, "DT-785-04: Sensor coil measured 780 ohm, connector cleaned")
        repository.markViewed(target.id)

        val bookmarked = repository.observeBookmarkedCodes().first()
        assertEquals(1, bookmarked.size)
        assertEquals("DW45KA", bookmarked.first().code)
        assertTrue(bookmarked.first().techNotes.contains("DT-785-04"))

        val recent = repository.observeRecentlyViewedCodes().first()
        assertEquals(1, recent.size)
        assertEquals("DW45KA", recent.first().code)
    }
}
