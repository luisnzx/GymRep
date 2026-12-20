package com.example.gymtracker.voice

import android.content.Context
import android.Manifest
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Build
import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.vosk.Model
import org.vosk.Recognizer
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.util.zip.ZipInputStream
import kotlin.math.sqrt

/**
 * Thin wrapper around the Vosk Android SDK with a bundled Spanish model.
 *
 * The model is downloaded once on first use and kept in filesDir. Recognition runs
 * off the main thread; all callbacks are plain strings and the caller hops to the
 * main thread for Compose state.
 *
 * Uses a direct AudioRecord with AudioSource.MIC instead of Vosk's SpeechService:
 * some devices deliver silence with AudioSource.VOICE_RECOGNITION, and this also
 * releases the microphone properly when a session ends.
 */
object VoiceStt {
    private const val MODEL_NAME = "vosk-model-small-es-0.42"
    private const val MODEL_URL = "https://alphacephei.com/vosk/models/$MODEL_NAME.zip"
    private const val SAMPLE_RATE = 16000

    @Volatile private var model: Model? = null

    private val mainHandler = Handler(Looper.getMainLooper())
    private val lock = Any()

    @Volatile private var record: AudioRecord? = null
    @Volatile private var reader: Thread? = null
    @Volatile private var running = false
    @Volatile private var lastPartial = ""

    private class Session(
        val onPartial: (String) -> Unit,
        val onFinal: (String) -> Unit,
        val onError: (String) -> Unit,
        val onLevel: (Float) -> Unit
    )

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
        context: Context,
        onPartial: (String) -> Unit,
        onFinal: (String) -> Unit,
        onError: (String) -> Unit,
        onLevel: (Float) -> Unit
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
            context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED
        ) {
            mainHandler.post { onError("Se necesita permiso de micrófono.") }
            return
        }
        val session = Session(onPartial, onFinal, onError, onLevel)
        synchronized(lock) {
            if (running) {
                mainHandler.post { session.onError("Ya hay una grabación en curso.") }
                return
            }
            val m = model
            if (m == null) {
                mainHandler.post { session.onError("El modelo de voz no está listo.") }
                return
            }
            val recognizer = try {
                Recognizer(m, SAMPLE_RATE.toFloat())
            } catch (e: Exception) {
                mainHandler.post { session.onError(e.message ?: "No se pudo iniciar el reconocedor.") }
                return
            }
            val minBuffer = AudioRecord.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            if (minBuffer <= 0) {
                runCatching { recognizer.close() }
                mainHandler.post { session.onError("No se pudo inicializar el micrófono.") }
                return
            }
            val bufferSize = maxOf(minBuffer, 4096)
            val recorder = try {
                AudioRecord(
                    MediaRecorder.AudioSource.MIC,
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    bufferSize
                )
            } catch (e: Exception) {
                runCatching { recognizer.close() }
                mainHandler.post { session.onError("No se pudo abrir el micrófono.") }
                return
            }
            if (recorder.state != AudioRecord.STATE_INITIALIZED) {
                recorder.release()
                runCatching { recognizer.close() }
                mainHandler.post { session.onError("El micrófono está en uso o no está disponible.") }
                return
            }

            record = recorder
            running = true
            lastPartial = ""

            val data = ShortArray(bufferSize / 2)
            val thread = Thread {
                try {
                    recorder.startRecording()
                    while (running) {
                        val read = recorder.read(data, 0, data.size)
                        when {
                            read > 0 -> {
                                mainHandler.post { session.onLevel(rms(data, read)) }
                                if (recognizer.acceptWaveForm(data, read)) {
                                    val text = extract(recognizer.getFinalResult())
                                    synchronized(lock) {
                                        running = false
                                        releaseRecordLocked()
                                    }
                                    mainHandler.post { session.onFinal(text) }
                                    return@Thread
                                }
                                val partial = extract(recognizer.getPartialResult())
                                if (partial != lastPartial) {
                                    lastPartial = partial
                                    mainHandler.post { session.onPartial(partial) }
                                }
                            }
                            else -> throw IllegalStateException("Error leyendo audio ($read)")
                        }
                    }
                } catch (e: Exception) {
                    synchronized(lock) {
                        running = false
                        releaseRecordLocked()
                    }
                    mainHandler.post { session.onError(e.message ?: "Error de micrófono") }
                } finally {
                    synchronized(lock) {
                        if (reader === Thread.currentThread()) reader = null
                    }
                }
            }
            reader = thread
            thread.start()
        }
    }

    /** Stops the current session and returns the last partial transcript (may be empty). */
    fun stop(): String {
        val text = lastPartial
        val threadToJoin = synchronized(lock) {
            running = false
            reader
        }
        try { record?.stop() } catch (_: Exception) {}
        if (threadToJoin != null && threadToJoin !== Thread.currentThread()) {
            try { threadToJoin.join(1500) } catch (_: InterruptedException) { Thread.currentThread().interrupt() }
        }
        synchronized(lock) { releaseRecordLocked() }
        return text
    }

    private fun releaseRecordLocked() {
        record?.let {
            runCatching { it.stop() }
            runCatching { it.release() }
        }
        record = null
    }

    private fun rms(samples: ShortArray, count: Int): Float {
        if (count <= 0) return 0f
        var sum = 0.0
        for (i in 0 until count) {
            val v = samples[i] / 32767.0
            sum += v * v
        }
        return sqrt(sum / count).toFloat().coerceIn(0f, 1f)
    }

    private fun extract(hypothesis: String?): String {
        if (hypothesis.isNullOrBlank()) return ""
        return runCatching { JSONObject(hypothesis).optString("text").trim() }.getOrDefault("")
    }
}