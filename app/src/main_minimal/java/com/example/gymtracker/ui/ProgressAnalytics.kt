package com.example.gymtracker.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.gymtracker.entities.WorkoutSetEntity
import com.example.gymtracker.entities.isWarmup
import com.example.gymtracker.entities.volumeKg
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private const val DAY_MS = 86_400_000L

data class WeekVolume(
    val weekStart: Long,
    val volumeKg: Long,
    val setCount: Int
)

data class ProgressPoint(
    val date: Long,
    val bestWeightKg: Int,
    val volumeKg: Long,
    val bestE1rmKg: Double
)

/** Epley: weight × (1 + reps/30). The usual estimate for a set taken near failure. */
fun e1rmKg(weightKg: Int, reps: Int): Double {
    if (weightKg <= 0 || reps <= 0) return 0.0
    return weightKg * (1.0 + reps / 30.0)
}

fun getWeekStart(timestampMillis: Long = System.currentTimeMillis()): Long {
    val calendar = Calendar.getInstance()
    calendar.timeInMillis = timestampMillis
    val daysFromMonday = (calendar.get(Calendar.DAY_OF_WEEK) + 5) % 7
    calendar.add(Calendar.DAY_OF_YEAR, -daysFromMonday)
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)
    return calendar.timeInMillis
}

fun weeklyVolumes(sets: List<WorkoutSetEntity>, weeks: Int = 8, now: Long = System.currentTimeMillis()): List<WeekVolume> {
    val thisWeek = getWeekStart(now)
    val start = thisWeek - (weeks - 1) * 7L * DAY_MS
    return (0 until weeks).map { index ->
        val weekStart = start + index * 7L * DAY_MS
        val weekEnd = weekStart + 7L * DAY_MS
        val weekSets = sets.filter { it.date >= weekStart && it.date < weekEnd }
        WeekVolume(
            weekStart = weekStart,
            volumeKg = weekSets.sumOf { it.volumeKg() },
            setCount = weekSets.size
        )
    }
}

fun exerciseProgress(sets: List<WorkoutSetEntity>): List<ProgressPoint> {
    return sets
        .groupBy { it.date / DAY_MS }
        .map { (day, daySets) ->
            val working = daySets.filterNot { it.isWarmup() }
            ProgressPoint(
                date = day * DAY_MS,
                bestWeightKg = working.maxOfOrNull { it.weightKg } ?: 0,
                volumeKg = daySets.sumOf { it.volumeKg() },
                bestE1rmKg = working.maxOfOrNull { e1rmKg(it.weightKg, it.reps ?: 1) } ?: 0.0
            )
        }
        .sortedBy { it.date }
}

private fun appLocale(): Locale = if (com.example.gymtracker.ui.AppLanguageState.english) Locale.ENGLISH else Locale("es", "ES")

fun formatKg(value: Long): String =
    String.format(appLocale(), "%,d kg", value)

fun formatKg(value: Double): String =
    String.format(appLocale(), "%,.1f kg", value)

fun pointsInWindow(points: List<ProgressPoint>, days: Int, now: Long = System.currentTimeMillis()): List<ProgressPoint> {
    if (days <= 0) return points
    val start = now - days * DAY_MS
    return points.filter { it.date >= start }
}

/** Improvement in kilograms from the first to the last point, or null when there is nothing to compare. */
fun improvementKg(points: List<ProgressPoint>): Double? {
    if (points.size < 2) return null
    return (points.last().bestWeightKg - points.first().bestWeightKg).toDouble()
}

fun formatDate(timestampMillis: Long): String =
    SimpleDateFormat("d MMM yyyy", Locale("es", "ES")).format(Date(timestampMillis))

fun formatShortDate(timestampMillis: Long): String =
    SimpleDateFormat("d MMM", Locale("es", "ES")).format(Date(timestampMillis))

@Composable
fun WeeklyVolumeChart(data: List<WeekVolume>, modifier: Modifier = Modifier) {
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val barColor = MaterialTheme.colorScheme.primary

    Canvas(
        modifier
            .fillMaxWidth()
            .height(190.dp)
            .semantics { contentDescription = "Volumen entrenado por semana de las últimas 8 semanas" }
    ) {
        if (data.isEmpty()) return@Canvas
        val bottom = size.height - 8f
        val top = 8f
        val plotHeight = bottom - top
        val maxVolume = (data.maxOfOrNull { it.volumeKg } ?: 0L).coerceAtLeast(1L)
        val slot = size.width / data.size
        val barWidth = minOf(slot * 0.58f, 34f)

        for (index in 0..3) {
            val y = bottom - plotHeight * index / 3f
            drawLine(gridColor, Offset(0f, y), Offset(size.width, y), 1f)
        }

        data.forEachIndexed { index, week ->
            val x = slot * index + (slot - barWidth) / 2f
            val height = if (week.volumeKg > 0) plotHeight * (week.volumeKg.toFloat() / maxVolume.toFloat()) else 0f
            val color = if (index == data.lastIndex) barColor else barColor.copy(alpha = 0.45f)
            if (height > 1f) {
                drawRoundRect(
                    color = color,
                    topLeft = Offset(x, bottom - height),
                    size = Size(barWidth, height),
                    cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                )
            }
        }
    }
}

@Composable
fun ExerciseProgressChart(
    points: List<ProgressPoint>,
    modifier: Modifier = Modifier,
    onPointIndex: ((Int) -> Unit)? = null
) {
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val lineColor = MaterialTheme.colorScheme.primary

    Canvas(
        modifier
            .fillMaxWidth()
            .height(190.dp)
            .pointerInput(points) {
                if (onPointIndex == null || points.size < 2) return@pointerInput
                detectTapGestures { offset ->
                    val minX = points.first().date
                    val maxX = points.last().date.coerceAtLeast(minX + 7 * DAY_MS)
                    val fraction = ((offset.x - 12f) / (size.width - 20f)).coerceIn(0f, 1f)
                    val target = minX + (maxX - minX) * fraction
                    var best = 0
                    var bestDistance = Float.MAX_VALUE
                    points.forEachIndexed { index, point ->
                        val distance = kotlin.math.abs(point.date - target)
                        if (distance < bestDistance) {
                            bestDistance = distance
                            best = index
                        }
                    }
                    onPointIndex(best)
                }
            }
            .semantics { contentDescription = "Evolución del mejor peso de este ejercicio" }
    ) {
        if (points.isEmpty()) return@Canvas
        val left = 12f
        val right = size.width - 8f
        val top = 8f
        val bottom = size.height - 8f
        val minX = points.first().date
        val maxX = points.last().date.coerceAtLeast(minX + 7 * DAY_MS)
        val maxY = (points.maxOfOrNull { it.bestWeightKg } ?: 1).coerceAtLeast(1)

        fun x(date: Long): Float =
            left + ((date - minX).toFloat() / (maxX - minX)) * (right - left)

        fun y(weight: Int): Float =
            bottom - (weight.toFloat() / maxY) * (bottom - top)

        for (index in 0..4) {
            val yPos = bottom - (bottom - top) * index / 4f
            drawLine(gridColor, Offset(left, yPos), Offset(right, yPos), 1f)
        }

        if (points.size == 1) {
            drawCircle(lineColor, radius = 5f, center = Offset(x(points.first().date), y(points.first().bestWeightKg)))
            return@Canvas
        }

        val linePath = Path()
        points.forEachIndexed { index, point ->
            val px = x(point.date)
            val py = y(point.bestWeightKg)
            if (index == 0) linePath.moveTo(px, py) else linePath.lineTo(px, py)
        }
        val areaPath = Path().apply {
            moveTo(x(points.first().date), bottom)
            points.forEach { lineTo(x(it.date), y(it.bestWeightKg)) }
            lineTo(x(points.last().date), bottom)
            close()
        }
        drawPath(areaPath, lineColor.copy(alpha = 0.12f))
        drawPath(linePath, lineColor, style = Stroke(width = 3f))
        points.forEach { point ->
            drawCircle(lineColor, radius = 3f, center = Offset(x(point.date), y(point.bestWeightKg)))
        }
    }
}