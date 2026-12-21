package com.example.gymtracker.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.gymtracker.entities.MachineEntity
import com.example.gymtracker.entities.WorkoutSetEntity
import kotlin.math.min

/**
 * Discrete ramp for the heatmap. These five tones are a data legend, not a
 * screen palette: untrained is neutral, then cool, lime, amber and red.
 */
internal object HeatTone {
    val Untrained = Color(0xFF2B2E25)
    val Low = Color(0xFF3E5C6B)
    val Medium = Color(0xFF6F8F2E)
    val High = Color(0xFFB9862B)
    val Peak = Color(0xFFB8462F)
}

internal fun heatLevel(volumeKg: Long, maxVolume: Long): Int = when {
    volumeKg <= 0L -> 0
    maxVolume <= 0L -> 0
    volumeKg * 4 >= maxVolume -> 4
    volumeKg * 2 >= maxVolume -> 3
    volumeKg * 3 >= maxVolume -> 2
    else -> 1
}

private class Shape(
    val path: Path,
    val minX: Float,
    val minY: Float,
    val maxX: Float,
    val maxY: Float
) {
    val bounds: Rect get() = Rect(minX, minY, maxX, maxY)
}

private class Transform(val scale: Float, val left: Float, val top: Float)

private const val MIN_SCALE = 0.01f
private const val MAX_SCALE = 100f

private fun transformFor(width: Float, height: Float): Transform {
    val w = if (width.isFinite() && width > 0f) width else 1f
    val h = if (height.isFinite() && height > 0f) height else 1f
    val pad = 12f
    val raw = min((w - pad * 2f) / 100f, (h - pad * 2f) / 150f)
    val scale = if (raw.isFinite()) raw.coerceIn(MIN_SCALE, MAX_SCALE) else MIN_SCALE
    return Transform(scale, (w - 100f * scale) / 2f, (h - 150f * scale) / 2f)
}

/**
 * Body map in normalized coordinates (100 x 150) plus the pixel path used for
 * drawing. Coordinates are deliberately blocky: the map stays crisp at any size
 * and hit-testing stays cheap, unlike a raster or 3D model. Only muscles visible
 * in the chosen view are present.
 */
private fun bodyRegions(sex: String, back: Boolean, t: Transform): Map<Muscle, Shape> {
    fun x(v: Float): Float = t.left + v * t.scale
    fun y(v: Float): Float = t.top + v * t.scale
    fun emptyShape(): Shape = Shape(Path(), 0f, 0f, 0f, 0f)
    fun rect(x0: Float, y0: Float, w: Float, h: Float): Shape {
        if (!listOf(x0, y0, w, h).all { it.isFinite() } || w <= 0f || h <= 0f) return emptyShape()
        val path = Path().apply { addRect(Rect(x(x0), y(y0), x(x0 + w), y(y0 + h))) }
        return Shape(path, x0, y0, x0 + w, y0 + h)
    }
    fun poly(vararg points: Float): Shape {
        if (points.size < 4 || points.size % 2 != 0) return emptyShape()
        if (points.any { !it.isFinite() }) return emptyShape()
        val path = Path().apply {
            for (i in points.indices step 2) {
                val px = x(points[i])
                val py = y(points[i + 1])
                if (i == 0) moveTo(px, py) else lineTo(px, py)
            }
            close()
        }
        val xs = points.filterIndexed { index, _ -> index % 2 == 0 }
        val ys = points.filterIndexed { index, _ -> index % 2 == 1 }
        return Shape(
            path,
            xs.minOrNull() ?: 0f,
            ys.minOrNull() ?: 0f,
            xs.maxOrNull() ?: 0f,
            ys.maxOrNull() ?: 0f
        )
    }
    fun circle(cx: Float, cy: Float, r: Float): Shape {
        if (!listOf(cx, cy, r).all { it.isFinite() } || r <= 0f) return emptyShape()
        val path = Path().apply { addOval(Rect(x(cx - r), y(cy - r), x(cx + r), y(cy + r))) }
        return Shape(path, cx - r, cy - r, cx + r, cy + r)
    }
    fun block(vararg shapes: Shape): Shape {
        if (shapes.isEmpty()) return emptyShape()
        val valid = shapes.filter { it.bounds.width > 0f || it.bounds.height > 0f }
        if (valid.isEmpty()) return emptyShape()
        return Shape(
            Path().apply { valid.forEach { addPath(it.path) } },
            valid.minOf { it.minX }, valid.minOf { it.minY },
            valid.maxOf { it.maxX }, valid.maxOf { it.maxY }
        )
    }

    val male = sex != "female"
    val shoulder = if (male) 21f else 27f
    val shoulderR = if (male) 9f else 7.5f
    val hipLeft = if (male) 33f else 31f
    val hipRight = if (male) 67f else 69f
    val regions = linkedMapOf<Muscle, Shape>()

    regions[Muscle.TRAP] = poly(24f, 24f, 76f, 24f, 82f, 33f, 18f, 33f)
    regions[Muscle.DELFRONT] = if (back) block(circle(shoulder, 34f, shoulderR), circle(100f - shoulder, 34f, shoulderR))
    else block(circle(shoulder + 1f, 34f, shoulderR - 1f), circle(100f - shoulder - 1f, 34f, shoulderR - 1f))
    regions[Muscle.DELLAT] = block(rect(12f, 40f, 18f, 20f), rect(70f, 40f, 18f, 20f))
    regions[Muscle.CHEST] = if (back) Shape(Path(), 0f, 0f, 0f, 0f) else poly(34f, 30f, 66f, 30f, 70f, 50f, 30f, 50f)
    regions[Muscle.OBLIQUES] = block(rect(30f, 48f, 14f, 24f), rect(56f, 48f, 14f, 24f))
    regions[Muscle.ABS] = if (back) Shape(Path(), 0f, 0f, 0f, 0f) else rect(38f, 50f, 24f, 24f)
    regions[Muscle.LOWER_BACK] = if (back) rect(38f, 70f, 24f, 22f) else Shape(Path(), 0f, 0f, 0f, 0f)
    regions[Muscle.LAT] = if (back) block(rect(34f, 40f, 12f, 26f), rect(54f, 40f, 12f, 26f))
    else Shape(Path(), 0f, 0f, 0f, 0f)
    regions[Muscle.GLUTES] = if (back) rect(hipLeft, 86f, hipRight - hipLeft, 26f) else Shape(Path(), 0f, 0f, 0f, 0f)
    regions[Muscle.HAM] = if (back) block(
        rect(hipLeft + 2f, 108f, 12f, 30f),
        rect(86f - (hipLeft + 14f), 108f, 12f, 30f)
    ) else Shape(Path(), 0f, 0f, 0f, 0f)
    regions[Muscle.QUAD] = if (back) Shape(Path(), 0f, 0f, 0f, 0f) else block(
        rect(hipLeft + 1f, 100f, 14f, 28f),
        rect(85f - (hipLeft + 15f), 100f, 14f, 28f)
    )
    regions[Muscle.ADDUCTORS] = if (back) Shape(Path(), 0f, 0f, 0f, 0f) else rect(46f, 102f, 8f, 26f)
    regions[Muscle.ABDUCTORS] = if (back) Shape(Path(), 0f, 0f, 0f, 0f)
    else block(rect(24f, 86f, 14f, 18f), rect(62f, 86f, 14f, 18f))
    regions[Muscle.CALVES] = block(
        rect(hipLeft + 4f, 128f, 12f, 18f),
        rect(84f - (hipLeft + 16f), 128f, 12f, 18f)
    )
    regions[Muscle.BICEPS] = if (back) Shape(Path(), 0f, 0f, 0f, 0f) else block(rect(25f, 58f, 13f, 22f), rect(62f, 58f, 13f, 22f))
    regions[Muscle.TRICEPS] = if (back) block(rect(25f, 58f, 13f, 22f), rect(62f, 58f, 13f, 22f))
    else Shape(Path(), 0f, 0f, 0f, 0f)
    regions[Muscle.FOREARM] = block(rect(24f, 80f, 13f, 20f), rect(63f, 80f, 13f, 20f))

    return regions
}

internal fun muscleAt(sex: String, back: Boolean, offset: Offset, width: Float, height: Float): Muscle? {
    if (!width.isFinite() || !height.isFinite() || width <= 0f || height <= 0f) return null
    if (!offset.x.isFinite() || !offset.y.isFinite()) return null
    val t = transformFor(width, height)
    if (t.scale <= 0f || !t.scale.isFinite()) return null
    val regions = bodyRegions(sex, back, t)
    val nx = (offset.x - t.left) / t.scale
    val ny = (offset.y - t.top) / t.scale
    if (!nx.isFinite() || !ny.isFinite()) return null
    return regions.entries.firstOrNull { it.value.bounds.contains(Offset(nx, ny)) && it.value.bounds.width > 0f }?.key
}

/**
 * Body map for the Progress tab. Tapping a muscle selects it and shows volume,
 * set count and recency; the legend explains the colour scale.
 */
@Composable
fun MuscleBodyCard(
    snapshot: HeatSnapshot,
    sex: String,
    onSexChange: (String) -> Unit,
    back: Boolean,
    onBackChange: (Boolean) -> Unit,
    selected: Muscle?,
    onSelect: (Muscle) -> Unit,
    windowDays: Int,
    onWindowChange: (Int) -> Unit
) {
    var tapped by remember(selected) { mutableStateOf<Muscle?>(null) }
    val active = tapped ?: selected
    val dark = isSystemInDarkTheme()
    val max = snapshot.maxVolume.coerceAtLeast(1L)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                localized("Mapa muscular"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            Text(
                localized("%s días · volumen %s", snapshot.windowDays.toString(), formatKg(snapshot.totalVolumeKg)),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("male" to "Hombre", "female" to "Mujer").forEach { (option, label) ->
                val isSelected = sex == option
                Button(
                    onClick = { onSexChange(option) },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) {
                    Text(localized(label), style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
                }
            }
            Spacer(Modifier.weight(1f))
            listOf(false to "Frente", true to "Espalda").forEach { (isBack, label) ->
                val isSelected = back == isBack
                Button(
                    onClick = { onBackChange(isBack) },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) {
                    Text(localized(label), style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(7 to "7 días", 30 to "30 días").forEach { (days, label) ->
                val isSelected = windowDays == days
                Button(
                    onClick = { onWindowChange(days) },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) {
                    Text(localized(label), style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp))
                }
            }
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(330.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(if (dark) Color(0xFF14160F) else Color(0xFFFBF8F1))
                .pointerInput(sex, back) {
                    detectTapGestures { offset ->
                        val hit = muscleAt(sex, back, offset, size.width.toFloat(), size.height.toFloat())
                            ?: return@detectTapGestures
                        tapped = hit
                        onSelect(hit)
                    }
                }
                .semantics {
                    contentDescription = localized(
                        "Mapa muscular %s, vista %s. Toca un músculo para ver sus series y volumen.",
                        if (sex == "female") localized("femenino") else localized("masculino"),
                        if (back) localized("posterior") else localized("frontal")
                    )
                }
        ) {
            if (size.width <= 0f || size.height <= 0f) return@Canvas
            val t = transformFor(size.width.toFloat(), size.height.toFloat())
            val regions = bodyRegions(sex, back, t)

            val silhouette = Path().apply {
                addOval(Rect(t.left + 44f * t.scale, t.top + 6f * t.scale, t.left + 56f * t.scale, t.top + 26f * t.scale))
                addPath(rectPath(28f, 24f, 44f, 50f, t))
                addPath(rectPath(16f, 30f, 16f, 70f, t))
                addPath(rectPath(68f, 30f, 16f, 70f, t))
                addPath(rectPath(26f, 74f, 48f, 30f, t))
                addPath(rectPath(28f, 100f, 16f, 42f, t))
                addPath(rectPath(56f, 100f, 16f, 42f, t))
            }

            drawPath(silhouette, if (dark) Color(0xFF23261E) else Color(0xFFE7E3D8))

            regions.forEach { (muscle, shape) ->
                val volume = snapshot.muscles[muscle]?.volumeKg ?: 0L
                val color = when (heatLevel(volume, max)) {
                    0 -> if (dark) Color(0xFF2B2E25) else Color(0xFFDCD8CA)
                    1 -> HeatTone.Low
                    2 -> HeatTone.Medium
                    3 -> HeatTone.High
                    else -> HeatTone.Peak
                }
                drawPath(shape.path, color)
                if (active == muscle) {
                    drawPath(shape.path, Color.White, style = Stroke(width = 2f))
                }
            }

            drawPath(silhouette, if (dark) Color(0xFF8E9184) else Color(0xFF8A8577), style = Stroke(width = 1.5f))
        }

        Text(
            localized("Toca un músculo del mapa para ver series, volumen y último registro. El color va de sin datos (neutro) a muy entrenado (rojo)."),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        active?.let { muscle ->
            val data = snapshot.muscles[muscle]
            if (data != null) {
                val days = data.daysSinceLast
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceVariant, tonalElevation = 0.dp) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(localized(muscle.es), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(
                            localized("%s · %s series · Último registro: %s",
                                formatKg(data.volumeKg), data.sets.toString(),
                                data.lastDate?.let { formatDate(it) } ?: localized("ninguno")),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            when {
                                data.sets == 0 -> localized("Sin registros en esta ventana.")
                                days != null && days > 21 -> localized("En silencio desde hace %s días.", days.toString())
                                days != null && days > 7 -> localized("Último registro hace %s días.", days.toString())
                                else -> localized("Reciente: sigue trabajando este grupo.")
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            listOf(0 to "Sin datos", 1 to "Bajo", 2 to "Medio", 3 to "Alto", 4 to "Muy alto").forEach { (level, label) ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        Modifier.size(10.dp).clip(CircleShape).background(
                            if (level == 0) (if (dark) Color(0xFF2B2E25) else Color(0xFFDCD8CA))
                            else when (level) { 1 -> HeatTone.Low; 2 -> HeatTone.Medium; 3 -> HeatTone.High; else -> HeatTone.Peak }
                        )
                    )
                    Text(localized(label), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Text(
            localized("%d de %d grupos con series en esta ventana · volumen %s",
                snapshot.trainedCount, Muscle.values().size, formatKg(snapshot.totalVolumeKg)),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun rectPath(x0: Float, y0: Float, w: Float, h: Float, t: Transform): Path = Path().apply {
    addRect(Rect(t.left + x0 * t.scale, t.top + y0 * t.scale, t.left + (x0 + w) * t.scale, t.top + (y0 + h) * t.scale))
}

/** Text fallback: every trained group with its volume, usable by TalkBack and scanning. */
@Composable
fun MuscleListFallback(snapshot: HeatSnapshot) {
    val trained = snapshot.muscles.values.filter { it.sets > 0 }.sortedByDescending { it.volumeKg }
    if (trained.isEmpty()) {
        Text(localized("Sin series en esta ventana."), style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        trained.take(8).forEach { entry ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(localized(entry.muscle.es), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(localized("%s · %s series", formatKg(entry.volumeKg), entry.sets.toString()),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface)
            }
        }
        if (trained.size > 8) {
            Text(localized("+%d grupos más", (trained.size - 8).toString()), style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}