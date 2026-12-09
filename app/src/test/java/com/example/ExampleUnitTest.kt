package com.example

import com.example.data.local.Hd785SeedData
import com.example.data.model.SeverityLevel
import com.example.data.model.SystemCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `seed dataset contains unique valid HD785-7 troubleshooting codes`() {
        val codes = Hd785SeedData.codes
        assertTrue("Expected at least 45 HD785-7 codes", codes.size >= 45)

        val uniqueCodes = codes.map { it.code }.toSet()
        assertEquals("Duplicate error codes found in seed dataset", codes.size, uniqueCodes.size)

        codes.forEach { entry ->
            assertTrue("Blank code", entry.code.isNotBlank())
            assertTrue("Blank title for ${entry.code}", entry.title.isNotBlank())
            assertTrue("Blank Indonesian title for ${entry.code}", entry.titleId.isNotBlank())
            assertTrue("Blank description for ${entry.code}", entry.description.isNotBlank())
            assertTrue("Blank symptoms for ${entry.code}", entry.symptoms.isNotBlank())
            assertTrue("Blank probableCauses for ${entry.code}", entry.probableCauses.isNotBlank())
            assertTrue("Blank troubleshootingSteps for ${entry.code}", entry.troubleshootingSteps.isNotBlank())
        }
    }

    @Test
    fun `all system categories and severity levels are represented`() {
        val categoriesPresent = Hd785SeedData.codes.map { it.systemCategory }.toSet()
        SystemCategory.entries.forEach { category ->
            assertTrue("Missing category ${category.dbKey}", categoriesPresent.contains(category.dbKey))
        }

        val severitiesPresent = Hd785SeedData.codes.map { it.severity }.toSet()
        assertTrue(severitiesPresent.contains(SeverityLevel.CRITICAL.dbKey))
        assertTrue(severitiesPresent.contains(SeverityLevel.WARNING.dbKey))
        assertTrue(severitiesPresent.contains(SeverityLevel.CAUTION.dbKey))
    }
}
