package com.example.gymtracker.voice

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.core.content.ContextCompat

data class VoiceHypothesis(val text: String, val confidence: Float?)

interface SpeechCallbacks {
    fun onPartial(text: String)
    fun onFinal(hypotheses: List<VoiceHypothesis>)
    fun onError(code: Int, message: String)
}

/**
 * Thin native Android SpeechRecognizer wrapper.
 *
 * Lifecycle rules:
 *  - created and started on the main thread only (the composable calls it there);
 *  - destroyed from DisposableEffect / dialog dismissal, never leaked;
 *  - ERROR_RECOGNIZER_BUSY is mapped to a retryable message instead of a crash.
 *
 * Recognition rules:
 *  - FREE_FORM language model, partial results, up to 5 hypotheses (not just [0]);
 *  - locale-specific biasing strings (API 33+) so exercise names and gym units
 *    survive noisy-gym ASR;
 *  - offline preference is opt-in and never forced (an absent offline pack must
 *    not break the feature).
 */
class AndroidSpeechRecognizer(
    private val context: Context,
    private val language: String,
    private val biasingStrings: List<String>,
    private val english: Boolean,
    private val preferOffline: Boolean = false,
    private val callbacks: SpeechCallbacks
) {
    companion object {
        fun message(code: Int, english: Boolean): String = when (code) {
            SpeechRecognizer.ERROR_AUDIO -> msg(english, "Error de audio. Revisa el micrófono.", "Audio error. Check your microphone.")
            SpeechRecognizer.ERROR_CLIENT -> msg(english, "Reconocedor no disponible. Intenta de nuevo.", "Recognizer unavailable. Try again.")
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> msg(english, "Falta permiso de micrófono.", "Microphone permission missing.")
            SpeechRecognizer.ERROR_NETWORK -> msg(english, "Sin red para reconocer. Revisa tu conexión.", "No network for recognition. Check your connection.")
            SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> msg(english, "La red tardó demasiado. Intenta otra vez.", "Network timed out. Try again.")
            SpeechRecognizer.ERROR_NO_MATCH -> msg(english, "No entendí eso. Repite más cerca del móvil.", "Didn't catch that. Repeat closer to the phone.")
            SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> msg(english, "El reconocedor está ocupado. Espera un segundo.", "Recognizer busy. Wait a second.")
            SpeechRecognizer.ERROR_SERVER -> msg(english, "Servicio de voz no disponible. Intenta luego.", "Voice service unavailable. Try later.")
            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> msg(english, "Se agotó el tiempo. Di la serie de nuevo.", "Timed out. Say the set again.")
            SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED -> msg(english, "Idioma no soportado para voz.", "Voice language not supported.")
            SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE -> msg(english, "Paquete de idioma no descargado. Abre ajustes de voz.", "Language pack not downloaded. Open voice settings.")
            else -> msg(english, "Error de voz (código $code). Intenta de nuevo.", "Voice error ($code). Try again.")
        }

        private fun msg(english: Boolean, es: String, en: String): String = if (english) en else es
    }

    private val mainHandler = android.os.Handler(android.os.Looper.getMainLooper())
    private var recognizer: SpeechRecognizer? = null

    fun isAvailable(): Boolean = SpeechRecognizer.isRecognitionAvailable(context)

    fun start(): Boolean {
        if (android.os.Looper.myLooper() != android.os.Looper.getMainLooper()) {
            callbacks.onError(SpeechRecognizer.ERROR_CLIENT, message(SpeechRecognizer.ERROR_CLIENT, english))
            return false
        }
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED
        ) {
            callbacks.onError(
                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS,
                message(SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS, english)
            )
            return false
        }
        if (!isAvailable()) {
            callbacks.onError(SpeechRecognizer.ERROR_CLIENT, message(SpeechRecognizer.ERROR_CLIENT, english))
            return false
        }
        val created = SpeechRecognizer.createSpeechRecognizer(context)
        recognizer = created
        created.setRecognitionListener(listener)
        val started = try {
            val result = created.startListening(buildIntent())
            result as? Boolean ?: true
        } catch (t: Throwable) {
            false
        }
        if (!started) {
            callbacks.onError(SpeechRecognizer.ERROR_CLIENT, message(SpeechRecognizer.ERROR_CLIENT, english))
            destroy()
        }
        return started
    }

    fun stopListening() {
        runCatching { recognizer?.stopListening() }
    }

    fun cancel() {
        runCatching { recognizer?.cancel() }
    }

    fun destroy() {
        runCatching { recognizer?.destroy() }
        recognizer = null
    }

    private fun buildIntent(): Intent {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, language)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
            putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, preferOffline)
            // OEM recognizers may ignore these; they only trim silence tails.
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 1200L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 400L)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && biasingStrings.isNotEmpty()) {
                putExtra(RecognizerIntent.EXTRA_BIASING_STRINGS, biasingStrings.toTypedArray())
            }
        }
        return intent
    }

    private val listener = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) = Unit
        override fun onBeginningOfSpeech() = Unit
        override fun onRmsChanged(rmsdB: Float) = Unit
        override fun onBufferReceived(buffer: ByteArray?) = Unit
        override fun onEndOfSpeech() = Unit
        override fun onError(error: Int) {
            mainHandler.post { callbacks.onError(error, message(error, english)) }
        }

        override fun onResults(results: Bundle?) {
            val transcripts = results?.getStringArrayList("results").orEmpty()
            val confidences = results?.getFloatArray("confidences")
            val hypotheses = transcripts.mapIndexed { index, text ->
                VoiceHypothesis(
                    text = text,
                    confidence = confidences?.getOrNull(index)
                )
            }
            mainHandler.post { callbacks.onFinal(hypotheses) }
        }

        override fun onPartialResults(partialResults: Bundle?) {
            val transcripts = partialResults?.getStringArrayList("results").orEmpty()
            val first = transcripts.firstOrNull().orEmpty()
            if (first.isNotBlank()) mainHandler.post { callbacks.onPartial(first) }
        }

        override fun onEvent(eventType: Int, params: Bundle?) = Unit
    }
}