package com.example.gymtracker.voice

import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.zip.ZipInputStream

/**
 * Thrown when an archive is malformed or tries to escape its destination.
 * Callers must not fall back to an unverified remote download for this.
 */
class UnsafeArchiveException(message: String) : Exception(message)

/**
 * Extracts Vosk model archives with hard path/size limits.
 *
 * The archive is untrusted input (it can come from the network), so every entry
 * is validated before anything is written:
 *  - no absolute paths, drive letters, backslashes or "."/".." segments;
 *  - the resolved parent must stay strictly inside [dest];
 *  - a maximum number of entries, per-file size and total uncompressed size,
 *    enforced while streaming (not from the central directory, which can lie).
 */
object ArchiveExtractor {
    const val MAX_ENTRIES = 2000
    const val MAX_FILE_BYTES = 256L * 1024 * 1024
    const val MAX_TOTAL_BYTES = 512L * 1024 * 1024
    const val MAX_DOWNLOAD_BYTES = 256L * 1024 * 1024

    /**
     * Extracts [input] into [dest], dropping the first path component of every
     * entry (the archive's top-level model folder).
     *
     * @param maxEntries/maxFileBytes/maxTotalBytes default to the production
     *   caps; tests pass small values to exercise the limits.
     */
    @Throws(UnsafeArchiveException::class)
    fun extract(
        input: InputStream,
        dest: File,
        onProgress: (Int) -> Unit = {},
        maxEntries: Int = MAX_ENTRIES,
        maxFileBytes: Long = MAX_FILE_BYTES,
        maxTotalBytes: Long = MAX_TOTAL_BYTES,
    ) {
        val destRoot = dest.canonicalFile
        if (!destRoot.isDirectory && !destRoot.mkdirs()) {
            throw IllegalStateException("No se pudo crear el directorio de destino: ${destRoot.absolutePath}")
        }

        var entryCount = 0
        var totalBytes = 0L

        ZipInputStream(input).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                entryCount++
                if (entryCount > maxEntries) {
                    throw UnsafeArchiveException("El archivo contiene más de $maxEntries entradas.")
                }

                if (!entry.isDirectory) {
                    val name = entry.name
                    val parts = name.split('/', '\\')
                    val hasDriveLetter = parts.size > 1 && parts[0].length == 2 && parts[0][1] == ':'
                    val unsafe = name.startsWith("/") || hasDriveLetter ||
                        parts.any { it.isEmpty() || it == "." || it == ".." }
                    if (unsafe) {
                        throw UnsafeArchiveException("Ruta no permitida en el archivo: $name")
                    }

                    val relative = parts.drop(1).joinToString("/")
                    if (relative.isEmpty()) {
                        zis.closeEntry()
                        entry = zis.nextEntry
                        continue
                    }

                    val target = File(destRoot, relative)
                    val parent = target.parentFile?.canonicalFile
                        ?: throw UnsafeArchiveException("Ruta no permitida en el archivo: $name")
                    if (parent != destRoot && !parent.path.startsWith(destRoot.path + File.separator)) {
                        throw UnsafeArchiveException("La entrada intenta salir del directorio de destino: $name")
                    }
                    parent.mkdirs()

                    var copied = 0L
                    try {
                        FileOutputStream(target).use { out ->
                            val buffer = ByteArray(16 * 1024)
                            while (true) {
                                val read = zis.read(buffer)
                                if (read == -1) break
                                copied += read
                                totalBytes += read
                                if (copied > maxFileBytes) {
                                    throw UnsafeArchiveException("La entrada \"$name\" supera el tamaño máximo de $maxFileBytes bytes.")
                                }
                                if (totalBytes > maxTotalBytes) {
                                    throw UnsafeArchiveException("El archivo supera el tamaño total máximo de $maxTotalBytes bytes.")
                                }
                                out.write(buffer, 0, read)
                            }
                        }
                    } catch (e: Throwable) {
                        // No dejar archivos a medias si se falla por tamaño o ruta.
                        target.delete()
                        throw e
                    }
                }

                zis.closeEntry()
                entry = zis.nextEntry
            }
        }
        onProgress(100)
    }

    /**
     * Downloads [url] (HTTPS only, no redirects), verifies the pinned SHA-256 and
     * extracts it to [dest]. The temporary archive is always deleted.
     *
     * [sha256] must be a pinned hash of the exact remote artifact; when it is
     * null the download is refused instead of extracting unverified bytes.
     */
    @Throws(UnsafeArchiveException::class)
    fun downloadAndExtract(
        url: String,
        zipFile: File,
        dest: File,
        onProgress: (Int) -> Unit = {},
        sha256: String?,
        maxDownloadBytes: Long = MAX_DOWNLOAD_BYTES,
    ) {
        if (!url.startsWith("https://")) {
            throw UnsafeArchiveException("Solo se admite una descarga HTTPS.")
        }
        val expected = sha256?.lowercase()
            ?: throw UnsafeArchiveException("No hay SHA-256 fijado para esta descarga; se deshabilita para no extraer un archivo no verificado.")

        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            instanceFollowRedirects = false // no redirects: the URL is pinned
            connectTimeout = 20_000
            readTimeout = 90_000
            setRequestProperty("Accept-Encoding", "identity")
        }
        try {
            val code = connection.responseCode
            if (code !in 200..299) throw IllegalStateException("Descarga falló (HTTP $code)")

            val declared = connection.contentLengthLong
            if (declared > maxDownloadBytes) {
                throw UnsafeArchiveException("El archivo supera el límite de descarga de $maxDownloadBytes bytes.")
            }

            val digest = MessageDigest.getInstance("SHA-256")
            var done = 0L
            zipFile.outputStream().use { out ->
                val input = connection.inputStream
                val buffer = ByteArray(16 * 1024)
                while (true) {
                    val read = input.read(buffer)
                    if (read == -1) break
                    done += read
                    if (done > maxDownloadBytes) {
                        throw UnsafeArchiveException("La descarga superó el límite de $maxDownloadBytes bytes.")
                    }
                    digest.update(buffer, 0, read)
                    out.write(buffer, 0, read)
                }
            }
            if (declared > 0 && done != declared) {
                throw IllegalStateException("Descarga incompleta: $done de $declared bytes.")
            }

            val actual = digest.digest().joinToString("") { "%02x".format(it.toInt() and 0xff) }
            if (!actual.equals(expected, ignoreCase = true)) {
                throw UnsafeArchiveException("El SHA-256 del archivo descargado no coincide con el esperado; no se extrae.")
            }

            extract(zipFile.inputStream().buffered(), dest, onProgress)
        } finally {
            connection.disconnect()
            zipFile.delete()
        }
    }
}