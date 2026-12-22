package com.example.gymtracker.voice

import com.example.gymtracker.ui.AppLanguage
import com.example.gymtracker.ui.LocalAppLanguage
import com.example.gymtracker.ui.LocalLayoutConfig
import com.example.gymtracker.ui.localized

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat

/** Records a spoken set, parses it with [VoiceParser] and returns a draft for review. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceLogDialog(
    machines: List<String>,
    routines: List<Pair<String, List<String>>>,
    currentExercise: String?,
    previous: PreviousSet? = null,
    onDismiss: (List<ParsedSet>?) -> Unit
) {
    val english = LocalAppLanguage.current == AppLanguage.ENGLISH
    val context = LocalContext.current

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var listening by remember { mutableStateOf(false) }
    var preparing by remember { mutableStateOf(false) }
    var partial by remember { mutableStateOf("") }
    var finalTranscript by remember { mutableStateOf("") }
    var draft by remember { mutableStateOf<VoiceDraft?>(null) }
    var alternates by remember { mutableStateOf<List<String>>(emptyList()) }
    var error by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("") }
    var level by remember { mutableFloatStateOf(0f) }
    var recognizer by remember { mutableStateOf<AndroidSpeechRecognizer?>(null) }

    var editExercise by remember { mutableStateOf("") }
    var editWeight by remember { mutableStateOf("") }
    var editReps by remember { mutableStateOf("") }
    var editSetType by remember { mutableStateOf(VoiceSetType.NORMAL) }

    val language = if (english) "en-US" else "es-ES"
    val biasing = buildList {
        if (!currentExercise.isNullOrBlank()) add(currentExercise)
        add("kg"); add("kilos"); add("kilo"); add("reps"); add("repeticiones")
        add("series"); add("sets"); add("calentamiento"); add("fallo"); add("drop")
        add("por"); add("igual"); add("sube"); add("baja")
        machines.take(20).forEach { add(it) }
    }.distinct()

    fun parse(candidates: List<String>) {
        val result = parseCandidates(candidates, machines, routines, currentExercise, previous)
        val chosen = result.drafts.firstOrNull()
        if (chosen != null) {
            draft = chosen
            editExercise = chosen.exercise
            editWeight = chosen.weightKg?.toString().orEmpty()
            editReps = chosen.repsPerSet?.joinToString(",").orEmpty()
            editSetType = chosen.setType
            alternates = chosen.alternates
        } else {
            draft = null
        }
        status = result.message
    }

    fun acceptTranscript(text: String, hypotheses: List<VoiceHypothesis> = emptyList()) {
        finalTranscript = text
        partial = ""
        val candidates = if (hypotheses.isEmpty()) listOf(text) else hypotheses.map { it.text }.filter { it.isNotBlank() }
        parse(candidates)
        if (draft == null) {
            error = if (english) "I didn't catch that. Try again or type it."
            else "No entendí eso. Reintenta o escribe el dato."
        }
    }

    fun startListening() {
        if (listening || preparing) return
        error = ""
        status = if (english) "Listening…" else "Escuchando…"
        preparing = true
        val r = AndroidSpeechRecognizer(
            context = context,
            language = language,
            biasingStrings = biasing,
            english = english,
            preferOffline = false,
            callbacks = object : SpeechCallbacks {
                override fun onPartial(text: String) {
                    partial = text
                    status = if (english) "Listening…" else "Escuchando…"
                }

                override fun onFinal(hypotheses: List<VoiceHypothesis>) {
                    listening = false
                    level = 0f
                    partial = ""
                    acceptTranscript(hypotheses.firstOrNull()?.text.orEmpty(), hypotheses)
                }

                override fun onError(code: Int, message: String) {
                    listening = false
                    level = 0f
                    partial = ""
                    error = message
                    status = ""
                }
            }
        )
        preparing = false
        recognizer = r
        if (!r.start()) {
            listening = false
            if (error.isEmpty()) error = if (english) "Could not start listening." else "No pude iniciar la escucha."
        } else {
            listening = true
        }
    }

    fun stopListening() {
        recognizer?.stopListening()
        listening = false
    }

    fun releaseRecognizer() {
        recognizer?.cancel()
        recognizer?.destroy()
        recognizer = null
    }

    DisposableEffect(Unit) {
        onDispose { releaseRecognizer() }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
        if (granted) startListening() else error = if (english) "Microphone permission is required." else "Se necesita permiso de micrófono."
    }

    Dialog(onDismissRequest = {
        releaseRecognizer()
        onDismiss(null)
    }) {
        Card(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(localized("Entrenar por voz"), style = MaterialTheme.typography.titleLarge)

                if (!hasPermission) {
                    Text(localized("Para usar tu voz la app necesita permiso de micrófono."))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { permissionLauncher.launch(Manifest.permission.RECORD_AUDIO) }) {
                            Text(localized("Permitir micrófono"))
                        }
                        TextButton(onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(
                                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                        Uri.parse("package:${context.packageName}")
                                    )
                                )
                            }
                        }) { Text(localized("Ajustes")) }
                    }
                } else {
                    if (preparing) {
                        Text(localized("Preparando micrófono…"), style = MaterialTheme.typography.bodySmall)
                    }

                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = { if (listening) stopListening() else startListening() },
                            enabled = !preparing,
                            shape = RoundedCornerShape(LocalLayoutConfig.current.buttonRadius)
                        ) {
                            Text(if (listening) localized("Terminar") else localized("Empezar a hablar"))
                        }
                        if (listening) {
                            Text(localized("● Escuchando"), color = MaterialTheme.colorScheme.primary)
                        }
                    }

                    if (listening) {
                        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(localized("Nivel:"), style = MaterialTheme.typography.labelSmall)
                            LinearProgressIndicator(
                                progress = { level },
                                modifier = Modifier.weight(1f).height(8.dp)
                            )
                        }
                    }

                    Text(
                        text = if (listening) {
                            localized("Di algo como: 80 por 8. Si ya está abierto el ejercicio, no hace falta nombrarlo.")
                        } else {
                            localized("Ej.: 80 por 8 · 3 series de 10 con 60 · igual que la anterior")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = if (partial.isNotEmpty()) partial else finalTranscript,
                        onValueChange = { newValue ->
                            finalTranscript = newValue
                            parse(listOf(newValue))
                        },
                        label = { Text(localized("Lo que dijiste")) },
                        modifier = Modifier.fillMaxWidth().heightIn(max = 120.dp)
                    )

                    val current = draft
                    if (current != null) {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(localized("Revisa antes de guardar"), style = MaterialTheme.typography.titleSmall)

                                OutlinedTextField(
                                    value = editExercise,
                                    onValueChange = { editExercise = it },
                                    label = { Text(localized("Ejercicio")) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedTextField(
                                        value = editWeight,
                                        onValueChange = { editWeight = it },
                                        label = { Text(localized("kg")) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    listOf(-5.0, -2.5, 2.5, 5.0).forEach { delta ->
                                        TextButton(onClick = {
                                            val currentValue = editWeight.toDoubleOrNull()
                                            editWeight = (if (currentValue == null) 0.0 else currentValue + delta).toString()
                                        }) { Text(if (delta > 0) "+${delta.toInt()} kg" else "${delta.toInt()} kg") }
                                    }
                                }
                                OutlinedTextField(
                                    value = editReps,
                                    onValueChange = { editReps = it },
                                    label = { Text(localized("Series × reps (ej. 3,8,8)")) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    VoiceSetType.entries.forEach { type ->
                                        val selected = editSetType == type
                                        val label = when (type) {
                                            VoiceSetType.NORMAL -> localized("Normal")
                                            VoiceSetType.WARMUP -> localized("W")
                                            VoiceSetType.DROP -> localized("D")
                                            VoiceSetType.FAILURE -> localized("F")
                                        }
                                        FilterChip(
                                            selected = selected,
                                            onClick = { editSetType = type },
                                            label = { Text(label) }
                                        )
                                    }
                                }
                                Text(
                                    text = "Raw: ${finalTranscript.ifBlank { partial }}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (alternates.isNotEmpty()) {
                                    Text(localized("Otras interpretaciones:"), style = MaterialTheme.typography.labelSmall)
                                    alternates.take(3).forEach { alt ->
                                        TextButton(onClick = {
                                            val parts = alt.split("|")
                                            if (parts.isNotEmpty()) editExercise = parts[0]
                                            if (parts.size > 1) editWeight = parts[1]
                                            if (parts.size > 2) editReps = parts[2]
                                        }) { Text(alt) }
                                    }
                                }
                                current.flags.forEach { flag ->
                                    Text("⚠ $flag", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }

                    if (status.isNotEmpty()) {
                        Text(status, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (error.isNotEmpty()) {
                        Text(error, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { startListening() }) { Text(localized("Reintentar")) }
                            TextButton(onClick = {
                                finalTranscript = ""
                                draft = null
                                error = ""
                            }) { Text(localized("Limpiar")) }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Button(
                            onClick = {
                                val weight = editWeight.toDoubleOrNull()
                                val reps = editReps.split(",").mapNotNull { it.trim().toIntOrNull() }
                                val valid = weight != null && weight > 0 && reps.isNotEmpty() && reps.all { it > 0 } && editExercise.isNotBlank()
                                if (!valid) {
                                    error = if (english) "Weight, exercise and at least one positive rep are required."
                                    else "Peso, ejercicio y al menos una repetición positiva son obligatorios."
                                    return@Button
                                }
                                val weightInt = weight?.toInt() ?: return@Button
                                val parsed = ParsedSet(
                                    exercise = editExercise.trim(),
                                    weightKg = weightInt,
                                    repsPerSet = reps,
                                    setType = editSetType.name
                                )
                                releaseRecognizer()
                                onDismiss(listOf(parsed))
                            },
                            enabled = draft != null
                        ) { Text(localized("Aplicar")) }
                        TextButton(onClick = {
                            releaseRecognizer()
                            onDismiss(null)
                        }) { Text(localized("Cancelar")) }
                    }
                }
            }
        }
    }
}