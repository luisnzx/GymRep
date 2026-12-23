package com.example.gymtracker.beta24

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.example.gymtracker.database.GymTrackerDatabase
import com.example.gymtracker.entities.BodyMeasurementEntity
import com.example.gymtracker.entities.SetType
import com.example.gymtracker.entities.WorkoutSetEntity
import com.example.gymtracker.entities.parseRepsPerSet
import com.example.gymtracker.entities.setTypes
import com.example.gymtracker.ui.LocaleNumbers
import com.example.gymtracker.ui.LocalLayoutConfig
import com.example.gymtracker.ui.appLocale
import com.example.gymtracker.ui.contentColorFor
import com.example.gymtracker.ui.localized
import com.example.gymtracker.ui.muscleLabel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * beta.24 progress tools: effective weekly sets (warm-up excluded), PR/plateau
 * signals, body measurements with a 7-day average, and CSV export/import with a
 * dry-run preview. All math lives in the pure objects next to this file.
 */
@Composable
fun Beta24ProgressCard(
    database: GymTrackerDatabase,
    userId: Long,
    machineNames: Map<Long, String>,
    allSets: List<WorkoutSetEntity>,
    now: Long = System.currentTimeMillis()
) {
    var measurementsRefresh by remember { mutableStateOf(0) }
    val measurements by produceState<List<BodyMeasurementEntity>>(
        initialValue = emptyList(),
        database,
        userId,
        measurementsRefresh
    ) {
        value = database.bodyMeasurementDao().getMeasurements(userId)
    }
    var showAdd by remember { mutableStateOf(false) }
    var showImportMenu by remember { mutableStateOf(false) }
    var importMessage by remember { mutableStateOf("") }
    var pendingImport by remember { mutableStateOf<CsvWorkout.ImportPreview?>(null) }
    var showImportPreview by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val exportWorkouts = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        scope.launch {
            val csv = CsvWorkout.export(allSets, machineNames)
            runCatching {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { it.write(csv.toByteArray(Charsets.UTF_8)) }
                }
            }
        }
    }

    val exportMeasurements = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        scope.launch {
            val csv = measurementsCsv(measurements)
            runCatching {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { it.write(csv.toByteArray(Charsets.UTF_8)) }
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        scope.launch {
            val text = withContext(Dispatchers.IO) {
                val input = context.contentResolver.openInputStream(uri)
                if (input == null) "" else input.use { it.bufferedReader().readText() }
            }
            val existing = buildSet<String> {
                allSets.forEach { set ->
                    val name = machineNames[set.machineId] ?: return@forEach
                    set.setTypes().forEachIndexed { index, type ->
                        val reps = parseRepsPerSet(set.repsPerSetCsv).getOrElse(index) { set.reps ?: 0 }
                        add(CsvWorkout.keyOf(set.date, name, name, index + 1, set.weightKg.toDouble(), reps, type))
                    }
                }
            }
            val preview = CsvWorkout.parse(text, existing)
            if (preview.rows.isEmpty()) {
                importMessage = "No se han encontrado filas importables."
            } else {
                pendingImport = preview
                showImportPreview = true
            }
        }
    }

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(localized("Entrenamiento y medidas"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                TextButton(onClick = { showImportMenu = true }) { Text("CSV") }
            }

            EffectiveSetsBlock(allSets, machineNames, now)

            PrPlateauBlock(allSets, machineNames, now)

            BodyMeasurementsBlock(
                measurements = measurements,
                now = now,
                onAdd = { showAdd = true },
                onDelete = { measurement ->
                    scope.launch { database.bodyMeasurementDao().deleteMeasurement(measurement); measurementsRefresh++ }
                }
            )

            Text(
                importMessage,
                style = MaterialTheme.typography.bodySmall,
                color = if (importMessage.startsWith("OK")) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )

            if (showAdd) {
                BodyMeasurementDialog(
                    onDismiss = { showAdd = false },
                    onSave = { reading ->
                        scope.launch {
                            database.bodyMeasurementDao().insertMeasurement(
                                BodyMeasurementEntity(
                                    userId = userId,
                                    dateMillis = reading.first,
                                    weightKg = reading.second,
                                    note = null
                                )
                            )
                        }
                        showAdd = false
                    }
                )
            }

            if (showImportPreview && pendingImport != null) {
                ImportPreviewDialog(
                    preview = pendingImport!!,
                    onDismiss = { showImportPreview = false },
                    onConfirm = {
                        val preview = pendingImport ?: return@ImportPreviewDialog
                        scope.launch {
                            val nameToId = machineNames.entries.associate { (id, name) -> name.trim().lowercase() to id }
                            var inserted = 0
                            var skippedMachine = 0
                            withContext(Dispatchers.IO) {
                                preview.rows.forEach { row ->
                                    val id = nameToId[row.machine.trim().lowercase()] ?: run {
                                        skippedMachine++
                                        return@forEach
                                    }
                                    database.workoutSetDao().insertWorkoutSet(
                                        WorkoutSetEntity(
                                            userId = userId,
                                            machineId = id,
                                            weightKg = row.weightKg.toInt(),
                                            reps = row.reps,
                                            setsCompleted = 1,
                                            date = row.dateMillis,
                                            setType = row.setType.tag,
                                            setTypesCsv = row.setType.tag,
                                            note = row.note ?: "",
                                            repsPerSetCsv = row.reps.toString()
                                        )
                                    )
                                    inserted++
                                }
                            }
                            importMessage = if (skippedMachine == 0) localized("OK: %s series importadas", inserted.toString()) else localized("OK: %s series importadas, %s omitidas (máquina no encontrada)", inserted.toString(), skippedMachine.toString())
                            showImportPreview = false
                            pendingImport = null
                        }
                    }
                )
            }
        }
    }

    if (showImportMenu) {
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = {
                    showImportMenu = false
                    exportWorkouts.launch("gymtracker_workouts_${System.currentTimeMillis()}.csv")
                }) { Text("Export workouts CSV") }
                TextButton(onClick = {
                    showImportMenu = false
                    exportMeasurements.launch("gymtracker_measurements_${System.currentTimeMillis()}.csv")
                }) { Text("Export measurements CSV") }
                TextButton(onClick = {
                    showImportMenu = false
                    importLauncher.launch(arrayOf("text/plain", "text/csv", "text/comma-separated-values", "application/csv"))
                }) { Text("Import CSV (preview first)") }
            }
        }
    }
}

@Composable
private fun EffectiveSetsBlock(
    allSets: List<WorkoutSetEntity>,
    machineNames: Map<Long, String>,
    now: Long
) {
    val english = appLocale().language == "en"
    val counts = remember(allSets, now) {
        EffectiveSets.byMuscle(
            allSets,
            { machineId ->
                val name = machineNames[machineId].orEmpty()
                if (name.contains("press", ignoreCase = true) || name.contains("pec", ignoreCase = true)) listOf("chest")
                else if (name.contains("back", ignoreCase = true) || name.contains("lat", ignoreCase = true) || name.contains("row", ignoreCase = true)) listOf("back")
                else if (name.contains("leg", ignoreCase = true) || name.contains("curl", ignoreCase = true) || name.contains("extension", ignoreCase = true)) listOf("legs")
                else if (name.contains("shoulder", ignoreCase = true)) listOf("shoulders")
                else listOf("full")
            },
            now
        )
    }
    val top = counts.entries.sortedByDescending { it.value }.take(6)
    Text(localized("Series efectivas · 7 días (sin calentamiento)"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
    if (top.isEmpty()) {
        Text(localized("Sin series en los últimos 7 días."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        return
    }
    val max = top.maxOf { it.value }.coerceAtLeast(1)
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        top.forEach { (muscle, sets) ->
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        muscleDisplay(muscle, english),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(" $sets", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clipToBounds()
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(3.dp))
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(sets.toFloat() / max)
                            .fillMaxHeight()
                            .clipToBounds()
                            .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(3.dp))
                    )
                }
            }
        }
        val avg = remember(allSets, now) { EffectiveSets.weeklyAverage30Days(allSets, { listOf("full") }, now) }
        Text(
            localized("Media semanal 30 días: %s", avg.entries.joinToString(" · ") { "${muscleDisplay(it.key, english)} ${LocaleNumbers.decimal(appLocale(), it.value, 1)}" }.ifEmpty { "—" }),
            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PrPlateauBlock(allSets: List<WorkoutSetEntity>, machineNames: Map<Long, String>, now: Long) {
    val analysis = remember(allSets, now) {
        PrEngine.analyze(allSets, { machineId -> machineNames[machineId].orEmpty() }, now)
    }
    val plateaus = analysis.plateaus
    val newPrs = analysis.newPrs
    if (plateaus.isEmpty() && newPrs.isEmpty()) return
    Text(localized("PR y mesetas"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
    plateaus.take(3).forEach { plateau ->
        Text(
            localized("• %s: sin mejora en %s sesiones", plateau.exercise, plateau.stalledSessions.toString()),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error
        )
    }
    newPrs.take(3).forEach { name ->
        Text(
            localized("• Nuevo PR: %s", name),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun BodyMeasurementsBlock(
    measurements: List<BodyMeasurementEntity>,
    now: Long,
    onAdd: () -> Unit,
    onDelete: (BodyMeasurementEntity) -> Unit
) {
    val readings = remember(measurements) {
        measurements.map {
            BodyStats.Reading(
                dateMillis = it.dateMillis,
                weightKg = it.weightKg,
                waistCm = it.waistCm,
                chestCm = it.chestCm,
                armCm = it.armCm,
                thighCm = it.thighCm,
                note = it.note
            )
        }
    }
    val latest = remember(readings, now) { BodyStats.latest(readings, now) }
    val avg7 = remember(readings, now) { BodyStats.movingAverageWeight(readings, now, 7) }
    val delta = remember(readings, now) { BodyStats.deltaVsDaysAgo(readings, now, 7) }
    val trend = remember(readings, now) { BodyStats.dailyTrend(readings, now, 14) }
    val dateFormat = remember(appLocale()) { SimpleDateFormat("dd/MM/yyyy", appLocale()) }

    Text(localized("Peso y medidas"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f)) {
            Text(localized("Peso actual"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(if (latest?.weightKg != null) LocaleNumbers.kg(appLocale(), latest.weightKg!!) else "—", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        Column(Modifier.weight(1f)) {
            Text(localized("Media 7 días"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(if (avg7 != null) LocaleNumbers.kg(appLocale(), avg7) else "—", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        Column(Modifier.weight(1f)) {
            Text(localized("vs 7 días"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(if (delta != null) "${if (delta >= 0) "+" else ""}${LocaleNumbers.decimal(appLocale(), delta, 1)} kg" else "—", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }

    if (trend.size > 1) {
        val maxW = (trend.maxOf { it.second } * 1.1f).toDouble().coerceAtLeast(1.0)
        val minW = (trend.minOf { it.second } * 0.9f).toDouble().coerceAtLeast(1.0)
        val range = (maxW - minW).coerceAtLeast(1.0)
        Row(Modifier.fillMaxWidth().height(72.dp), horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.Bottom) {
            trend.forEach { (_, weight) ->
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight(((weight - minW) / range).toFloat().coerceIn(0.08f, 1f))
                        .clipToBounds()
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.75f), RoundedCornerShape(3.dp))
                )
            }
        }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Button(
            onClick = onAdd,
            modifier = Modifier.weight(1f),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = contentColorFor(MaterialTheme.colorScheme.primary)
            ),
            shape = RoundedCornerShape(LocalLayoutConfig.current.buttonRadius)
        ) { localized("Añadir medición") }
        TextButton(onClick = { if (measurements.isNotEmpty()) onDelete(measurements.first()) }, enabled = measurements.isNotEmpty()) { localized("Borrar última") }
    }
    if (measurements.isNotEmpty()) {
        Text(
            localized("Última: %s", dateFormat.format(Date(measurements.first().dateMillis))) +
                if (measurements.first().note.isNullOrBlank()) "" else " · ${measurements.first().note}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun BodyMeasurementDialog(onDismiss: () -> Unit, onSave: (Pair<Long, Double?>) -> Unit) {
    var weight by remember { mutableStateOf("") }
    val parsed = weight.replace(',', '.').toDoubleOrNull()
    val valid = parsed != null && parsed > 0
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(localized("Nuevo peso")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                OutlinedTextField(
                    value = weight,
                    onValueChange = { weight = it.filter { c -> c.isDigit() || c == '.' || c == ',' } },
                    label = { Text(localized("Peso (kg)")) },
                    placeholder = { Text(localized("0,0")) },
                    singleLine = true,
                    isError = weight.isNotBlank() && !valid,
                    supportingText = if (weight.isNotBlank() && !valid) {
                        { Text(localized("Introduce un peso mayor que 0"), color = MaterialTheme.colorScheme.error) }
                    } else null
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(System.currentTimeMillis() to parsed!!) },
                enabled = valid,
                shape = RoundedCornerShape(LocalLayoutConfig.current.buttonRadius)
            ) { localized("Guardar") }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(LocalLayoutConfig.current.buttonRadius)
            ) { localized("Cancelar") }
        }
    )
}

@Composable
private fun ImportPreviewDialog(
    preview: CsvWorkout.ImportPreview,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { localized("Importar CSV") },
        text = {
            Column {
                localized("Sesiones: %s", preview.sessions.toString())
                localized("Series: %s", preview.sets.toString())
                localized("Omitidas: %s", preview.skipped.toString())
                localized("Duplicados: %s", preview.duplicates.toString())
                if (preview.convertedFromLbs) localized("Peso convertido de lbs a kg")
                Text(localized("Se insertarán solo las series nuevas."), style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = RoundedCornerShape(LocalLayoutConfig.current.buttonRadius)
            ) { localized("Importar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { localized("Cancelar") } }
    )
}

private fun muscleDisplay(key: String, english: Boolean): String = muscleLabel(key, english)

private fun measurementsCsv(readings: List<BodyMeasurementEntity>): String {
    val sb = StringBuilder("dateMillis,weightKg,waistCm,chestCm,armCm,thighCm,note\n")
    readings.sortedBy { it.dateMillis }.forEach { r ->
        sb.append(listOf(
            r.dateMillis.toString(),
            r.weightKg?.toString() ?: "",
            r.waistCm?.toString() ?: "",
            r.chestCm?.toString() ?: "",
            r.armCm?.toString() ?: "",
            r.thighCm?.toString() ?: "",
            r.note?.replace("\n", " ") ?: ""
        ).joinToString(",") { CsvWorkout.escape(it) }
        ).append('\n')
    }
    return sb.toString()
}

/** Kept referenced so the CSV export path stays tied to the same utility object. */
internal fun unusedExportHelper(): File? = null