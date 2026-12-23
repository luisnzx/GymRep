package com.example.gymtracker.licenses

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LicenseCatalogTest {
    @Test
    fun includesEveryPackagedLicenseAndNotice() {
        val ids = LicenseCatalog.ids()
        assertTrue(ids.contains("notice"))
        assertTrue(ids.contains("apache_2_0"))
        assertTrue(ids.contains("bsd_3_clause"))
        assertTrue(ids.contains("ofl_1_1"))
        assertEquals(4, LicenseCatalog.entries.size)
    }

    @Test
    fun doesNotListRemovedVoskJnaComponents() {
        val ids = LicenseCatalog.ids()
        assertFalse(ids.any { it.contains("vosk", ignoreCase = true) })
        assertFalse(ids.any { it.contains("jna", ignoreCase = true) })
    }
}