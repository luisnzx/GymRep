package com.example.gymtracker.ui

import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.gymtracker.entities.WorkoutSetEntity
import kotlinx.coroutines.launch

@Composable
fun ReportShareDialog(
    visible: Boolean,
    onDismiss: () -> Unit,
    sessionSets: List<WorkoutSetEntity>,
    allSets: List<WorkoutSetEntity>,
    machineNames: Map<Long, String>,
    title: String,
    weekStart: Long,
    onResult: (String) -> Unit
) {
    if (!visible) return
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    var mode by remember(visible) { mutableStateOf("Sesión") }
    var message by remember(visible) { mutableStateOf<String?>(null) }
    val report = if (mode == "Semana") {
        buildWeeklyReport(allSets, machineNames, weekStart)
    } else {
        buildSessionReport(sessionSets, machineNames, title)
    }
    val bitmap = remember(report) { ReportRenderer.render(report, machineNames) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(localized("Compartir resumen"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Sesión" to "Sesión", "Semana" to "Semana").forEach { (value, label) ->
                FilterChip(
                    selected = mode == value,
                    onClick = { mode = value; message = null },
                    label = { Text(localized(label)) }
                )
            }
        }
        ReportPreviewCard(report, machineNames)
        message?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                val uri = ReportRenderer.saveToGallery(context, bitmap, report.title)
                message = uri?.let { localized("Guardado en Pictures/GymTracker.") }
                    ?: localized("No se pudo guardar la imagen.")
                onResult(message ?: "")
            }, modifier = Modifier.weight(1f)) { Text(localized("Guardar")) }
            TextButton(onClick = {
                ReportRenderer.share(
                    context,
                    bitmap,
                    report.title,
                    localized("%s\n%s · %s series · %.1f kg de volumen", formatDate(report.date), report.title, report.totalSets, report.totalVolumeKg / 1000.0)
                )
                message = localized("Abriendo la app de compartir.")
                onResult(message ?: "")
            }, modifier = Modifier.weight(1f)) { Text(localized("Compartir")) }
        }
        TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text(localized("Cerrar")) }
    }
}

@Composable
fun ReportPreviewCard(report: ShareReport, machineNames: Map<Long, String>) {
    val dateText = androidx.compose.ui.platform.LocalContext.current.let {
        java.text.SimpleDateFormat("d MMMM yyyy", java.util.Locale("es", "ES")).format(java.util.Date(report.date))
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black, MaterialTheme.shapes.large)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("GYMTRACKER", style = MaterialTheme.typography.labelSmall, color = Color(0xFF9A9A92))
        Text(report.title.uppercase(), style = MaterialTheme.typography.headlineSmall, color = Color(0xFFF2F2F2), fontWeight = FontWeight.Black)
        Text(dateText.uppercase(), style = MaterialTheme.typography.labelMedium, color = Color(0xFF9A9A92))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ReportMetric("VOLÚMINO", "%.0f kg".format(report.totalVolumeKg / 1000.0), Modifier.weight(1f))
            ReportMetric("SERIES", report.totalSets.toString(), Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ReportMetric("DÍAS", report.workoutDays.toString(), Modifier.weight(1f))
            ReportMetric("DURACIÓN", if (report.durationMinutes >= 60) "${report.durationMinutes / 60} h ${report.durationMinutes % 60} min" else "${report.durationMinutes} min", Modifier.weight(1f))
        }
        Text("EJERCICIOS", style = MaterialTheme.typography.labelSmall, color = Color(0xFF9A9A92))
        report.exercises.take(5).forEach { Text("• $it", style = MaterialTheme.typography.bodySmall, color = Color(0xFFF2F2F2)) }
        if (report.exercises.size > 5) Text("+${report.exercises.size - 5} más", style = MaterialTheme.typography.bodySmall, color = Color(0xFF9A9A92))
        Text("PRs: ${report.prs}", style = MaterialTheme.typography.bodySmall, color = Color(0xFFF2F2F2))
        MiniMaps(report)
    }
}

@Composable
private fun ReportMetric(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFF9A9A92))
        Text(value, style = MaterialTheme.typography.titleLarge, color = Color(0xFFF2F2F2), fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun MiniMaps(report: ShareReport) {
    Canvas(Modifier.fillMaxWidth().height(190.dp)) {
        val artFront = muscleMapArt("male", false)
        val artRear = muscleMapArt("male", true)
        if (artFront != null && artRear != null) {
            drawMiniMap(artFront.silhouette, Offset(70f, 160f), 360f, 420f)
            drawMiniMap(artRear.silhouette, Offset(650f, 160f), 360f, 420f)
        }
        // Keep the report semantically labelled for TalkBack even though this is
        // decorative artwork inside a card.
        drawCircle(Color.Transparent, radius = 1f, center = Offset(0f, 0f))
    }
}

private fun parsePathData(pathData: String): Path =
    PathParser().parsePathString(pathData).toPath(Path())

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawMiniMap(pathData: String, left: Offset, width: Float, height: Float) {
    val path = parsePathData(pathData)
    val scale = kotlin.math.min(width / 100f, height / 178f)
    withTransform({
        scale(scale, scale)
        translate(left.x / scale, left.y / scale)
    }) {
        drawPath(path, Color(0xFF1C1C1C))
        drawPath(path, Color(0xFFF2F2F2), style = Stroke(width = 2f))
    }
}