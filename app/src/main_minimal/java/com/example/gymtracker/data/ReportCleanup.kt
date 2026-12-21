package com.example.gymtracker.data

import java.io.File

/**
 * Pure helpers for the temporary share PNGs kept in cache/reports.
 * Deliberately free of Android APIs so they can be unit-tested on the JVM.
 *
 * Invariant: a shared PNG must survive until the receiving app reads the
 * FileProvider URI, so only files older than the retention window are removed,
 * and never the file that is about to be shared.
 */
object ReportCleanup {
    private const val DEFAULT_MAX_AGE_MS = 24L * 60 * 60 * 1000L

    fun isStaleReport(
        file: File,
        now: Long = System.currentTimeMillis(),
        maxAgeMs: Long = DEFAULT_MAX_AGE_MS
    ): Boolean {
        if (!file.isFile) return false
        return now - file.lastModified() > maxAgeMs
    }

    fun pruneStaleReports(
        directory: File,
        now: Long = System.currentTimeMillis(),
        maxAgeMs: Long = DEFAULT_MAX_AGE_MS
    ): Int {
        if (!directory.isDirectory) return 0
        var removed = 0
        directory.listFiles()?.forEach { file ->
            if (file.isFile && file.name.endsWith(".png", ignoreCase = true) &&
                isStaleReport(file, now, maxAgeMs)
            ) {
                if (file.delete()) removed++
            }
        }
        return removed
    }
}