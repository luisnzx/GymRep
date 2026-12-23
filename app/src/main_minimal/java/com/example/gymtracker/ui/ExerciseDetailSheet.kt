package com.example.gymtracker.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gymtracker.entities.WorkoutSetEntity
import com.example.gymtracker.entities.parseRepsPerSet
import com.example.gymtracker.entities.volumeKg

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseDetailSheet(
    detail: ExerciseDetail,
    sets: List<WorkoutSetEntity>,
    onClose: () -> Unit,
    onLog: () -> Unit,
    onShare: () -> Unit
) {
    var selectedIndex by remember(detail.points) { mutableIntStateOf(if (detail.points.isEmpty()) -1 else 0) }
    val selected = detail.points.getOrNull(selectedIndex) ?: detail.bestSet?.let {
        ExercisePoint(
            date = it.date,
            bestWeightKg = it.weightKg,
            bestReps = it.reps,
            bestE1rmKg = it.e1rmKg,
            volumeKg = it.volumeKg,
            sets = 1
        )
    }

    ModalBottomSheet(onDismissRequest = onClose) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .clipToBounds()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(detail.name ?: localized("Ejercicio"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                Text(
                    if (detail.sessions <= 1) localized("Solo tienes %s sesión registrada.", detail.sessions)
                        else localized("%s sesiones registradas.", detail.sessions),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onClose) { Icon(Icons.Default.Close, contentDescription = localized("Cerrar")) }
        }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DetailStat(localized("Mejor serie"), if (detail.bestSet == null) "—" else "${detail.bestSet!!.weightKg} kg × ${detail.bestSet!!.reps}", Modifier.weight(1f))
            DetailStat(localized("1RM estimado"), if (detail.bestSet == null) "—" else formatKg(detail.bestSet!!.e1rmKg), Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DetailStat(localized("Volumen"), formatKg(detail.points.sumOf { it.volumeKg }), Modifier.weight(1f))
            DetailStat(localized("Series"), detail.points.sumOf { it.sets }.toString(), Modifier.weight(1f))
        }

        if (detail.points.size < 2) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(localized("Poco histórico para una curva"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        if (detail.points.isEmpty()) localized("Aún no hay series para este ejercicio. Registra tu primera serie para empezar.")
                        else localized("Hay %s sesión. Registra otra para ver la evolución de 1RM y volumen.", detail.points.size),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (showsTrendCharts(detail.points)) {
            Text(localized("Estimado 1RM"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            TrendChart(
                points = detail.points,
                value = { it.bestE1rmKg },
                color = MaterialTheme.colorScheme.primary,
                onPoint = { selectedIndex = it }
            )
            Text(localized("Volumen por sesión"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            TrendChart(
                points = detail.points,
                value = { it.volumeKg.toDouble() },
                color = MaterialTheme.colorScheme.secondary,
                onPoint = { selectedIndex = it }
            )
        }
        selected?.let { point ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(formatDate(point.date), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    Text(
                        localized("1RM: %s · Volumen: %s", formatKg(point.bestE1rmKg), formatKg(point.volumeKg)),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        localized("%s kg × %s reps · %s series", point.bestWeightKg, point.bestReps, point.sets),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        detail.bestSet?.let { best ->
            Card(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(localized("Mejor serie histórica"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${best.weightKg} kg × ${best.reps}", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
                    Text(formatDate(best.date), style = MaterialTheme.typography.bodyMedium)
                    Text(localized("Estimado 1RM: %s · Volumen: %s", formatKg(best.e1rmKg), formatKg(best.volumeKg)), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Button(
            onClick = onLog,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(LocalLayoutConfig.current.buttonRadius)
        ) { Text(localized("Registrar serie")) }
        OutlinedShareButton(onClick = onShare) { Text(localized("Compartir resumen")) }
        Spacer(Modifier.navigationBarsPadding())
        Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun DetailStat(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier.heightIn(min = 76.dp), shape = MaterialTheme.shapes.extraLarge) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
            Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 2)
        }
    }
}

@Composable
private fun OutlinedShareButton(onClick: () -> Unit, content: @Composable () -> Unit) {
    TextButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) { content() }
}

@Composable
private fun ChartTooltip(date: Long, primary: String, secondary: String) {
    Card(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(formatDate(date), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            Text(primary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(secondary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/**
 * Charts need at least two points to draw a trend. With 0 or 1 sessions the
 * sheet shows only the compact empty-state card instead of two large empty grids.
 */
internal fun showsTrendCharts(points: List<ExercisePoint>): Boolean = points.size >= 2

@Composable
private fun TrendChart(
    points: List<ExercisePoint>,
    value: (ExercisePoint) -> Double,
    color: Color,
    onPoint: (Int) -> Unit
) {
    var tapped by remember(points) { mutableIntStateOf(-1) }
    if (points.isNotEmpty() && (tapped < 0 || tapped >= points.size)) tapped = 0
    val selected = points.getOrNull(tapped)
    val values = remember(points) { points.map(value) }
    val gridColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.18f)
    val selectedDot = MaterialTheme.colorScheme.onPrimary

    Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .pointerInput(points) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        if (points.size >= 2) {
                            val fraction = (down.position.x / size.width).coerceIn(0f, 1f)
                            val target = (points.first().date + (points.last().date - points.first().date) * fraction).toLong()
                            var best = 0
                            var bestDistance = Long.MAX_VALUE
                            points.forEachIndexed { index, point ->
                                val distance = kotlin.math.abs(point.date - target)
                                if (distance < bestDistance) {
                                    bestDistance = distance
                                    best = index
                                }
                            }
                            tapped = best
                            onPoint(best)
                        }
                    }
                }
                .semantics { contentDescription = localized("Gráfico de evolución") }
    ) {
            if (points.isEmpty()) return@Canvas
            val left = 16f
            val right = size.width - 12f
            val top = 12f
            val bottom = size.height - 28f
            val minX = points.first().date
            val maxX = points.last().date.coerceAtLeast(minX + 1)
            val values = points.map(value)
            val maxY = (values.maxOrNull() ?: 0.0).coerceAtLeast(1.0)
            val minY = (values.minOrNull() ?: 0.0).coerceAtLeast(0.0)
            val range = (maxY - minY).coerceAtLeast(1.0)

            fun x(date: Long): Float = left + ((date - minX).toFloat() / (maxX - minX)) * (right - left)
            fun y(value: Double): Float = bottom - (((value - minY) / range) * (bottom - top)).toFloat()

            val grid = gridColor
            for (index in 0..4) {
                val yPos = bottom - (bottom - top) * index / 4f
                drawLine(grid, Offset(left, yPos), Offset(right, yPos), 1f)
            }

            if (points.size == 1) {
                drawCircle(color, radius = 6f, center = Offset(x(points.first().date), y(values.first())))
                return@Canvas
            }

            val line = Path()
            points.forEachIndexed { index, point ->
                val px = x(point.date)
                val py = y(values[index])
                if (index == 0) line.moveTo(px, py) else line.lineTo(px, py)
            }
            val area = Path().apply {
                moveTo(x(points.first().date), bottom)
                points.forEachIndexed { index, point -> lineTo(x(point.date), y(values[index])) }
                lineTo(x(points.last().date), bottom)
                close()
            }
            drawPath(area, color.copy(alpha = 0.12f))
            drawPath(line, color, style = Stroke(width = 3f))
            points.forEachIndexed { index, point ->
                val isSelected = index == tapped
                drawCircle(if (isSelected) selectedDot else color, radius = if (isSelected) 6f else 3.5f, center = Offset(x(point.date), y(values[index])))
            }
        }
}

private fun bestReps(set: WorkoutSetEntity): Int =
    parseRepsPerSet(set.repsPerSetCsv).maxOrNull()?.takeIf { it > 0 } ?: set.reps?.takeIf { it > 0 } ?: 1