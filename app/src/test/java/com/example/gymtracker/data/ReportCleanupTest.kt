package com.example.gymtracker.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class ReportCleanupTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun png(ageMillis: Long): File {
        val file = File(tempFolder.newFolder("reports"), "old-report.png")
        file.writeBytes(byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47))
        file.setLastModified(System.currentTimeMillis() - ageMillis)
        return file
    }

    @Test
    fun `recent report is kept`() {
        val file = png(60_000L)
        assertFalse(ReportCleanup.isStaleReport(file))
    }

    @Test
    fun `old report is stale`() {
        val file = png(25L * 60 * 60 * 1000L)
        assertTrue(ReportCleanup.isStaleReport(file))
    }

    @Test
    fun `boundary is not stale`() {
        val file = png(24L * 60 * 60 * 1000L - 60_000L)
        assertFalse(ReportCleanup.isStaleReport(file))
    }

    @Test
    fun `prune removes only stale pngs`() {
        val dir = tempFolder.newFolder("reports")
        val stale = File(dir, "1700000000000-report.png").apply {
            writeBytes(byteArrayOf(0))
            setLastModified(System.currentTimeMillis() - 48L * 60 * 60 * 1000L)
        }
        val fresh = File(dir, "1700000001000-report.png").apply {
            writeBytes(byteArrayOf(0))
            setLastModified(System.currentTimeMillis() - 1_000L)
        }
        val notPng = File(dir, "notes.txt").apply { writeBytes("x".toByteArray()) }

        assertEquals(1, ReportCleanup.pruneStaleReports(dir))

        assertFalse(stale.exists())
        assertTrue(fresh.exists())
        assertTrue(notPng.exists())
    }

    @Test
    fun `prune tolerates missing directory`() {
        assertEquals(0, ReportCleanup.pruneStaleReports(File(tempFolder.root, "nope")))
    }

    @Test
    fun `prune tolerates non-directory path`() {
        val file = File(tempFolder.root, "file.txt").apply { writeBytes("x".toByteArray()) }
        assertEquals(0, ReportCleanup.pruneStaleReports(file))
    }
}