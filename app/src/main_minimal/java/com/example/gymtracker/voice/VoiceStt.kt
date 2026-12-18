package com.example.gymtracker.voice

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.vosk.Model
import org.vosk.Recognizer
import org.vosk.android.RecognitionListener
import org.vosk.android.SpeechService
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.util.zip.ZipInputStream

/**
 * Thin wrapper around the Vosk Android SDK with a bundled Spanish model.
 *
 * The model is downloaded once on first use and kept in filesDir. Recognition runs
 * off the main thread; all callbacks are plain strings and the caller hops to the
 * main thread for Compose state.
 */
object VoiceStt {
    private const val MODEL_NAME = "vosk-model-small-es-0.42"
    private const val MODEL_URL = "https://alphacephei.com/vosk/models/$MODEL_NAME.zip"

    @Volatile private var model: Model? = null
    private var service: SpeechService? = null
    @Volatile private var lastPartial = ""

    suspend fun ensureModel(context: Context, onProgress: (Int) -> Unit): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val dir = File(context.filesDir, MODEL_NAME)
            if (!isModelReady(dir)) {
                val fromAssets = extractFromAssets(context, dir, onProgress).isSuccess
                if (!fromAssets) {
                    dir.deleteRecursively()
                    downloadAndUnzip(context, dir, onProgress)
                }
            }
            if (model == null) model = Model(dir.absolutePath)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun isModelReady(dir: File): Boolean =
        File(dir, "am/final.mdl").exists() || File(dir, "am/final").exists()

    private fun extractFromAssets(context: Context, dest: File, onProgress: (Int) -> Unit): Result<Unit> = runCatching {
        context.assets.open("voice/$MODEL_NAME.zip").use { input ->
            extractZip(input, dest, onProgress)
        }
    }

    private fun downloadAndUnzip(context: Context, dest: File, onProgress: (Int) -> Unit) {
        val zip = File(context.cacheDir, "$MODEL_NAME.zip")
        val connection = (java.net.URL(MODEL_URL).openConnection() as HttpURLConnection)
        connection.connectTimeout = 20000
        connection.readTimeout = 90000
        val code = connection.responseCode
        if (code !in 200..299) throw IllegalStateException("Descarga falló (HTTP $code)")

        val total = connection.contentLengthLong.takeIf { it > 0 } ?: -1L
        zip.outputStream().use { out ->
            val input = connection.inputStream
            val buffer = ByteArray(16 * 1024)
            var read: Int
            var done = 0L
            while (input.read(buffer).also { read = it } != -1) {
                out.write(buffer, 0, read)
                done += read
                if (total > 0) onProgress(((done * 100) / total).toInt().coerceIn(0, 100))
            }
        }
        connection.disconnect()

        extractZip(zip.inputStream().buffered(), dest, onProgress)
        zip.delete()
        if (!isModelReady(dest)) throw IllegalStateException("El modelo no se descargó correctamente")
        onProgress(100)
    }

    private fun extractZip(input: InputStream, dest: File, onProgress: (Int) -> Unit) {
        dest.mkdirs()
        ZipInputStream(input).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                if (!entry.isDirectory) {
                    val parts = entry.name.split('/')
                    if (parts.size > 1) {
                        val outFile = File(dest, parts.drop(1).joinToString("/"))
                        outFile.parentFile?.mkdirs()
                        FileOutputStream(outFile).use { out -> zis.copyTo(out, 16 * 1024) }
                    }
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }
        if (!isModelReady(dest)) throw IllegalStateException("El modelo no se descargó correctamente")
        onProgress(100)
    }

    fun start(
        onPartial: (String) -> Unit,
        onFinal: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val current = model
        if (current == null) {
            onError("El modelo de voz no está listo.")
            return
        }
        try {
            val recognizer = Recognizer(current, 16000.0f)
            val speechService = SpeechService(recognizer, 16000.0f)
            service = speechService
            lastPartial = ""
            speechService.startListening(object : RecognitionListener {
                override fun onFinalResult(hypothesis: String?) {
                    val text = extract(hypothesis)
                    shutdown()
                    onFinal(text)
                }

                override fun onResult(result: String) = Unit

                override fun onPartialResult(hypothesis: String?) {
                    lastPartial = extract(hypothesis)
                    onPartial(lastPartial)
                }

                override fun onError(e: Exception) {
                    shutdown()
                    onError(e.message ?: "Error de micrófono")
                }

                override fun onTimeout() {
                    val text = lastPartial
                    shutdown()
                    onFinal(text)
                }
            })
        } catch (e: Exception) {
            shutdown()
            onError(e.message ?: "No se pudo iniciar el micrófono")
        }
    }

    /** Stops the current session and returns the last partial transcript (may be empty). */
    fun stop(): String {
        val text = lastPartial
        shutdown()
        return text
    }

    private fun shutdown() {
        service?.let { runCatching { it.stop() } }
        service = null
    }

    private fun extract(hypothesis: String?): String {
        if (hypothesis.isNullOrBlank()) return ""
        return runCatching { JSONObject(hypothesis).optString("text").trim() }.getOrDefault("")
    }
}