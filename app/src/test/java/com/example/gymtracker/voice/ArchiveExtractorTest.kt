package com.example.gymtracker.voice

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayInputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class ArchiveExtractorTest {
    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun zip(vararg entries: Pair<String, ByteArray>): ByteArray {
        val out = java.io.ByteArrayOutputStream()
        ZipOutputStream(out).use { zos ->
            entries.forEach { (name, bytes) ->
                zos.putNextEntry(ZipEntry(name))
                zos.write(bytes)
                zos.closeEntry()
            }
        }
        return out.toByteArray()
    }

    private fun extract(zipBytes: ByteArray, dest: File, maxEntries: Int = 1000, maxFileBytes: Long = ArchiveExtractor.MAX_FILE_BYTES, maxTotalBytes: Long = ArchiveExtractor.MAX_TOTAL_BYTES) {
        ArchiveExtractor.extract(
            ByteArrayInputStream(zipBytes),
            dest,
            maxEntries = maxEntries,
            maxFileBytes = maxFileBytes,
            maxTotalBytes = maxTotalBytes,
        )
    }

    @Test
    fun `rejects parent traversal entry`() {
        val dest = tempFolder.newFolder("model")
        val payload = zip("vosk-model-small-es-0.42/../../escaped.txt" to "pwned".toByteArray())
        assertThrows(UnsafeArchiveException::class.java) {
            extract(payload, dest)
        }
        assertFalse(File(dest, "escaped.txt").exists())
        assertFalse(File(dest.parentFile, "escaped.txt").exists())
    }

    @Test
    fun `rejects absolute path entry`() {
        val dest = tempFolder.newFolder("model")
        val payload = zip("/absolute.txt" to "pwned".toByteArray())
        assertThrows(UnsafeArchiveException::class.java) { extract(payload, dest) }
        assertFalse(File(tempFolder.root, "absolute.txt").exists())
    }

    @Test
    fun `rejects backslash traversal entry`() {
        val dest = tempFolder.newFolder("model")
        val payload = zip("vosk-model-small-es-0.42/..\\..\\escaped.txt" to "pwned".toByteArray())
        assertThrows(UnsafeArchiveException::class.java) { extract(payload, dest) }
        assertFalse(File(dest.parentFile, "escaped.txt").exists())
    }

    @Test
    fun `rejects dot segment entry`() {
        val dest = tempFolder.newFolder("model")
        val payload = zip("vosk-model-small-es-0.42/./nested.txt" to "pwned".toByteArray())
        assertThrows(UnsafeArchiveException::class.java) { extract(payload, dest) }
        assertFalse(File(dest, "nested.txt").exists())
    }

    @Test
    fun `rejects archive with too many entries`() {
        val dest = tempFolder.newFolder("model")
        val entries = (1..11).mapIndexed { i, _ -> "vosk-model-small-es-0.42/f$i.txt" to "x".toByteArray() }
        val payload = zip(*entries.toTypedArray())
        assertThrows(UnsafeArchiveException::class.java) {
            extract(payload, dest, maxEntries = 10)
        }
    }

    @Test
    fun `rejects oversized individual file`() {
        val dest = tempFolder.newFolder("model")
        val big = ByteArray(4096) { 1 }
        val payload = zip("vosk-model-small-es-0.42/big.bin" to big)
        assertThrows(UnsafeArchiveException::class.java) {
            extract(payload, dest, maxFileBytes = 1024, maxTotalBytes = 100_000)
        }
        assertFalse(File(dest, "big.bin").exists())
    }

    @Test
    fun `rejects archive whose total uncompressed size exceeds the cap`() {
        val dest = tempFolder.newFolder("model")
        val chunk = ByteArray(1500) { 2 }
        val payload = zip(
            "vosk-model-small-es-0.42/a.bin" to chunk,
            "vosk-model-small-es-0.42/b.bin" to chunk,
        )
        assertThrows(UnsafeArchiveException::class.java) {
            extract(payload, dest, maxFileBytes = 4096, maxTotalBytes = 2048)
        }
    }

    @Test
    fun `extracts a normal archive below the destination and drops the top folder`() {
        val dest = tempFolder.newFolder("model")
        val payload = zip(
            "vosk-model-small-es-0.42/" to ByteArray(0),
            "vosk-model-small-es-0.42/am/final.mdl" to "MODEL".toByteArray(),
            "vosk-model-small-es-0.42/ivector/online_cmvn.conf" to "CONF".toByteArray(),
        )
        extract(payload, dest)
        assertEquals("MODEL", File(dest, "am/final.mdl").readText())
        assertEquals("CONF", File(dest, "ivector/online_cmvn.conf").readText())
        assertFalse(File(dest, "vosk-model-small-es-0.42").exists())
    }
}