package com.example.gymtracker.voice
import com.example.gymtracker.ui.LocalAppLanguage
import com.example.gymtracker.ui.AppLanguage
import com.example.gymtracker.ui.localized
import com.example.gymtracker.ui.translate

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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Records a spoken workout, parses it and hands the entries back to the caller. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceLogDialog(
    machines: List<String>,
    routines: List<Pair<String, List<String>>>,
    currentExercise: String?,
    onDismiss: (List<ParsedSet>?) -> Unit
) {
    val english = LocalAppLanguage.current == AppLanguage.ENGLISH
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var autoStarted by remember { mutableStateOf(false) }
    var preparing by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf(0f) }
    var listening by remember { mutableStateOf(false) }
    var transcript by remember { mutableStateOf("") }
    var entries by remember { mutableStateOf<List<ParsedSet>>(emptyList()) }
    var status by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var lastSpeechAt by remember { mutableStateOf(System.currentTimeMillis()) }
    var silentHint by remember { mutableStateOf("") }
    var level by remember { mutableFloatStateOf(0f) }

    fun parseCurrent(): List<ParsedSet> {
        val parsed = WorkoutSpeechParser.parse(transcript, machines, routines, currentExercise)
        return if (parsed.complete) parsed.entries else emptyList()
    }

    fun applyParsed(parsed: VoiceParseResult, source: String) {
        val usable = parsed.entries.filter { it.repsPerSet.isNotEmpty() }
        entries = usable
        status = when {
            source.isBlank() -> ""
            parsed.complete -> "Listo. Revisa lo que entendí."
            usable.isNotEmpty() -> "Parcial: ${parsed.message}"
            else -> parsed.message
        }
    }

    fun acceptTranscript(text: String) {
        transcript = text
        applyParsed(WorkoutSpeechParser.parse(text, machines, routines, currentExercise), text)
    }

    fun startListening() {
        if (listening || preparing) return
        error = ""
        silentHint = ""
        level = 0f
        lastSpeechAt = System.currentTimeMillis()
        preparing = true
        status = "Preparando modelo de voz…"
        scope.launch {
            val result = VoiceStt.ensureModel(context) { pct ->
                scope.launch { progress = pct / 100f }
            }
            preparing = false
            result.onSuccess {
                listening = true
                status = "Habla ahora…"
                VoiceStt.start(
                    context = context,
                    onPartial = { text ->
                        scope.launch {
                            if (text.isNotBlank()) {
                                transcript = text
                                status = "Escuchando…"
                                lastSpeechAt = System.currentTimeMillis()
                                silentHint = ""
                            }
                        }
                    },
                    onFinal = { text ->
                        scope.launch {
                            listening = false
                            level = 0f
                            silentHint = ""
                            acceptTranscript(text)
                            if (entries.isEmpty()) status = translate("No entendí los datos. Repite o corrige el texto.", english)
                        }
                    },
                    onError = { message ->
                        scope.launch {
                            listening = false
                            level = 0f
                            error = message
                            status = ""
                        }
                    },
                    onLevel = { value ->
                        scope.launch { level = value }
                    }
                )
            }.onFailure { e ->
                status = "No pude cargar el modelo de voz."
                error = e.message ?: ""
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
        if (granted) {
            if (!autoStarted) {
                autoStarted = true
                startListening()
            }
        } else {
            status = "Sin permiso de micrófono no se puede escuchar."
        }
    }

    LaunchedEffect(hasPermission) {
        if (hasPermission && !autoStarted) {
            autoStarted = true
            startListening()
        }
    }

    LaunchedEffect(listening) {
        if (!listening) {
            silentHint = ""
            return@LaunchedEffect
        }
        while (true) {
            delay(2000)
            if (!listening) break
            if (System.currentTimeMillis() - lastSpeechAt > 8000) {
                silentHint = if (level <= 0.005f) {
                    "No estoy captando audio. Revisa que el micrófono esté activo en los ajustes rápidos y que la app tenga permiso."
                } else {
                    "Todavía no te entiendo. Habla más cerca o más fuerte (modelo español)."
                }
            }
        }
    }

    Dialog(onDismissRequest = {
        VoiceStt.stop()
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
                            val intent = Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.parse("package:${context.packageName}")
                            )
                            runCatching { context.startActivity(intent) }
                        }) {
                            Text(localized("Ajustes"))
                        }
                    }
                } else {
                    if (preparing) {
                        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                        Text(localized("Descargando modelo de voz… %s", "${(progress * 100).toInt()}%"))
                    }
                    Text(localized("Modelo: español (offline)"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Button(onClick = {
                            if (listening) {
                                val text = VoiceStt.stop()
                                listening = false
                                level = 0f
                                acceptTranscript(text)
                                if (entries.isEmpty()) status = translate("No entendí los datos. Repite o corrige el texto.", english)
                            } else {
                                startListening()
                            }
                        }, enabled = !preparing) {
                            Text(if (listening) localized("Terminar") else localized("Empezar a hablar"))
                        }
                        Spacer(Modifier.width(8.dp))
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
                            Text("${(level * 100).toInt()}%", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    if (silentHint.isNotEmpty()) {
                        Text(silentHint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }

                    OutlinedTextField(
                        value = transcript,
                        onValueChange = { newValue ->
                            transcript = newValue
                            val parsed = WorkoutSpeechParser.parse(newValue, machines, routines, currentExercise)
                            applyParsed(parsed, newValue)
                        },
                        label = { Text(localized("Lo que dijiste")) },
                        placeholder = { Text(localized("Ej. press de banca 80 kilos 10 repeticiones 3 series")) },
                        modifier = Modifier.fillMaxWidth().heightIn(max = 140.dp)
                    )

                    if (entries.isNotEmpty()) {
                        Text(localized("He entendido:"), style = MaterialTheme.typography.titleSmall)
                        entries.forEach { entry ->
                            androidx.compose.material3.Card(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(entry.exercise, style = MaterialTheme.typography.titleSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
                                    Text(
                                        "${entry.weightKg} kg · ${entry.sets} series · reps: ${entry.repsPerSet.joinToString(", ")}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    if (status.isNotEmpty()) {
                        Text(status, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (error.isNotEmpty()) {
                        Text(error, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        if (entries.isNotEmpty()) {
                            Button(onClick = {
                                VoiceStt.stop()
                                onDismiss(entries)
                            }) { Text(localized("Usar resultado")) }
                        }
                        TextButton(onClick = {
                            VoiceStt.stop()
                            onDismiss(null)
                        }) { Text("Cancelar") }
                        if (transcript.isNotBlank()) {
                            TextButton(onClick = { acceptTranscript(transcript) }) { Text(localized("Reanalizar")) }
                        }
                    }

                    Spacer(Modifier.height(4.dp))
                    Text(
                        localized("Prueba: “press de banca 80 kilos 10 repeticiones 3 series”."),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}