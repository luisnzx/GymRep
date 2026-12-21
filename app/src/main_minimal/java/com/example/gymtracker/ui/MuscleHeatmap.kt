package com.example.gymtracker.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathNode
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.gymtracker.entities.WorkoutSetEntity
import com.example.gymtracker.entities.volumeKg
import kotlin.math.min

/**
 * Discrete ramp for the heatmap. These five tones are a data legend, not a
 * screen palette: untrained is neutral, then blue, green, amber and red.
 */
internal object HeatTone {
    val Untrained = Color(0xFF2B2E25)
    val Low = Color(0xFF2F6FB5)
    val Medium = Color(0xFF4C9A5A)
    val High = Color(0xFFC08A2E)
    val Peak = Color(0xFFB8462F)
}

enum class MuscleMapMode { VOLUME, RECOVERY }

private fun recoveryColor(status: RecoveryStatus?): Color = when (status) {
    RecoveryStatus.RECOVERED -> HeatTone.Medium
    RecoveryStatus.RECOVERING -> HeatTone.High
    RecoveryStatus.FATIGUED -> HeatTone.Peak
    null, RecoveryStatus.NO_RECORD -> HeatTone.Untrained
}

internal fun heatLevel(volumeKg: Long, maxVolume: Long): Int {
    if (volumeKg <= 0L || maxVolume <= 0L) return 0
    val ratio = volumeKg.toDouble() / maxVolume.toDouble()
    return when {
        ratio >= 0.80 -> 4
        ratio >= 0.60 -> 3
        ratio >= 0.40 -> 2
        else -> 1
    }
}

private data class MuscleArt(
    val path: Path,
    val polygon: List<Offset>
)

private data class MuscleRegions(
    val silhouette: Path,
    val silhouettePolygon: List<Offset>,
    val muscles: Map<Muscle, MuscleArt>
)

private data class ArtTransform(
    val scale: Float,
    val left: Float,
    val top: Float
) {
    fun toArt(x: Float, y: Float): Offset = Offset((x - left) / scale, (y - top) / scale)
}

private const val ART_WIDTH = 100f
private const val ART_HEIGHT = 178f
private const val ART_PADDING = 8f
private const val MIN_SCALE = 0.01f
private const val MAX_SCALE = 100f

private fun artTransform(width: Float, height: Float): ArtTransform {
    val w = if (width.isFinite() && width > 0f) width else 1f
    val h = if (height.isFinite() && height > 0f) height else 1f
    val raw = min((w - ART_PADDING * 2f) / ART_WIDTH, (h - ART_PADDING * 2f) / ART_HEIGHT)
    val scale = if (raw.isFinite()) raw.coerceIn(MIN_SCALE, MAX_SCALE) else MIN_SCALE
    return ArtTransform(scale, (w - ART_WIDTH * scale) / 2f, (h - ART_HEIGHT * scale) / 2f)
}

private fun parsePath(pathData: String): Path =
    PathParser().parsePathString(pathData).toPath(Path())

/** Exposed for the share-card renderer, which needs the same path data as the map. */
internal fun parseArtPath(pathData: String): Path = parsePath(pathData)

/**
 * Flatten the path into a polyline so hit-testing does not depend on a
 * Path.contains overload that is not present in the Compose version this app
 * compiles against. Cubic segments get 16 samples.
 */
private fun pathToPolygon(pathData: String): List<Offset> {
    val nodes = PathParser().parsePathString(pathData).toNodes()
    val points = ArrayList<Offset>(512)
    var current = Offset.Zero

    for (node in nodes) {
        when (node) {
            is PathNode.MoveTo -> {
                current = Offset(node.x, node.y)
                points.add(current)
            }
            is PathNode.LineTo -> {
                current = Offset(node.x, node.y)
                points.add(current)
            }
            is PathNode.CurveTo -> {
                val p0 = current
                val c1 = Offset(node.x1, node.y1)
                val c2 = Offset(node.x2, node.y2)
                val p3 = Offset(node.x3, node.y3)
                for (i in 1..16) {
                    val t = i / 16f
                    val u = 1f - t
                    current = Offset(
                        u * u * u * p0.x + 3f * u * u * t * c1.x +
                            3f * u * t * t * c2.x + t * t * t * p3.x,
                        u * u * u * p0.y + 3f * u * u * t * c1.y +
                            3f * u * t * t * c2.y + t * t * t * p3.y
                    )
                    points.add(current)
                }
            }
            is PathNode.Close -> Unit
            else -> Unit
        }
    }
    return points
}

private fun pathContains(polygon: List<Offset>, point: Offset): Boolean {
    var inside = false
    var previous = polygon.lastIndex
    for (i in polygon.indices) {
        val p = polygon[i]
        val q = polygon[previous]
        if ((p.y > point.y) != (q.y > point.y)) {
            val crossX = (q.x - p.x) * (point.y - p.y) / (q.y - p.y) + p.x
            if (point.x < crossX) inside = !inside
        }
        previous = i
    }
    return inside
}

private fun parseRegions(art: MuscleMapArt.ViewArt): MuscleRegions {
    val muscles = LinkedHashMap<Muscle, MuscleArt>()
    for ((key, pathData) in art.muscles) {
        val muscle = runCatching { Muscle.valueOf(key) }.getOrNull() ?: continue
        val path = parsePath(pathData)
        muscles[muscle] = MuscleArt(path, pathToPolygon(pathData))
    }
    val silhouette = parsePath(art.silhouette)
    return MuscleRegions(silhouette, pathToPolygon(art.silhouette), muscles)
}

@Composable
private fun rememberMuscleRegions(sex: String, back: Boolean): MuscleRegions? {
    val art = muscleMapArt(sex, back) ?: return null
    return remember(sex, back) { parseRegions(art) }
}

/**
 * Hit-test the real muscle paths. The tap is converted from canvas pixels to
 * the normalized 100 x 178 artwork space, then Path.contains is used so concave
 * shapes and gaps between muscles cannot select the wrong group.
 */
internal fun muscleAt(
    sex: String,
    back: Boolean,
    offset: Offset,
    width: Float,
    height: Float
): Muscle? {
    val art = muscleMapArt(sex, back) ?: return null
    val regions = parseRegions(art)
    val transform = artTransform(width, height)
    val point = transform.toArt(offset.x, offset.y)
    return regions.muscles.entries.firstOrNull { pathContains(it.value.polygon, point) }?.key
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
    onWindowChange: (Int) -> Unit,
    showSexPrompt: Boolean = false,
    onSelectSex: ((String) -> Unit)? = null,
    mode: MuscleMapMode = MuscleMapMode.VOLUME,
    onModeChange: (MuscleMapMode) -> Unit = {},
    recovery: Map<Muscle, MuscleRecovery> = emptyMap(),
    period: PeriodComparison? = null
) {
    val regions = rememberMuscleRegions(sex, back)
    val currentOnSelect by rememberUpdatedState(onSelect)
    val max = snapshot.maxVolume.coerceAtLeast(1L)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
        period?.let {
            Text(
                localized("Comparación: %s", formatVolumeDelta(it)),
                style = MaterialTheme.typography.bodySmall,
                color = if (it.deltaKg >= 0L) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = mode == MuscleMapMode.VOLUME,
                onClick = { onModeChange(MuscleMapMode.VOLUME) },
                label = { Text(localized("Volumen"), style = MaterialTheme.typography.labelSmall) },
                modifier = Modifier.weight(1f)
            )
            FilterChip(
                selected = mode == MuscleMapMode.RECOVERY,
                onClick = { onModeChange(MuscleMapMode.RECOVERY) },
                label = { Text(localized("Recuperación"), style = MaterialTheme.typography.labelSmall) },
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SexFilter(sex, onSexChange, Modifier.weight(1f))
            ViewFilter(back, onBackChange, Modifier.weight(1f))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = windowDays == 7,
                onClick = { onWindowChange(7) },
                label = { Text(localized("7 días"), style = MaterialTheme.typography.labelSmall) },
                modifier = Modifier.weight(1f)
            )
            FilterChip(
                selected = windowDays == 30,
                onClick = { onWindowChange(30) },
                label = { Text(localized("30 días"), style = MaterialTheme.typography.labelSmall) },
                modifier = Modifier.weight(1f)
            )
        }

        if (showSexPrompt && sex !in setOf("male", "female")) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                tonalElevation = 0.dp
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = localized("Selecciona tu sexo para ver tu mapa muscular"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = localized("Tu mapa se adapta a tu cuerpo. Puedes cambiarlo después desde Perfil."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    SexFilter(
                        selected = sex,
                        onSelect = { selected ->
                            onSexChange(selected)
                            onSelectSex?.invoke(selected)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        } else {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(330.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color.Black)
                .pointerInput(sex, back, regions) {
                    detectTapGestures { offset ->
                        val bodyRegions = regions ?: return@detectTapGestures
                        val transform = artTransform(size.width.toFloat(), size.height.toFloat())
                        val point = transform.toArt(offset.x, offset.y)
                        val hit = bodyRegions.muscles.entries.firstOrNull { pathContains(it.value.polygon, point) }?.key
                        if (hit != null) currentOnSelect(hit)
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
            val bodyRegions = regions ?: return@Canvas
            if (size.width <= 0f || size.height <= 0f) return@Canvas
            val active = selected

            val canvasTransform = artTransform(size.width, size.height)
            withTransform({
                scale(canvasTransform.scale, canvasTransform.scale)
                translate(canvasTransform.left, canvasTransform.top)
            }) {
                drawPath(bodyRegions.silhouette, Color(0xFF171915))

                bodyRegions.muscles.forEach { (muscle, art) ->
                    val recoveryEntry = recovery[muscle]
                    val color = if (mode == MuscleMapMode.RECOVERY) {
                        recoveryColor(recoveryEntry?.status)
                    } else {
                        val volume = snapshot.muscles[muscle]?.volumeKg ?: 0L
                        when (heatLevel(volume, max)) {
                            0 -> HeatTone.Untrained
                            1 -> HeatTone.Low
                            2 -> HeatTone.Medium
                            3 -> HeatTone.High
                            else -> HeatTone.Peak
                        }
                    }
                    drawPath(art.path, color)
                    drawPath(art.path, Color(0xFF0B0C09), style = Stroke(width = 1f))
                }

                drawPath(bodyRegions.silhouette, Color(0xFF3A3D35), style = Stroke(width = 1.2f))

                active?.let { muscle ->
                    bodyRegions.muscles[muscle]?.let { art ->
                        drawPath(art.path, Color.White.copy(alpha = 0.10f), style = Stroke(width = 10f))
                        drawPath(art.path, Color.White, style = Stroke(width = 2.5f))
                    }
                }
            }
        }
        }

        Text(
            if (mode == MuscleMapMode.RECOVERY)
                localized("Modo recuperación: verde = listo, ámbar = en recuperación, rojo = fatigado/reciente, gris = sin registro.")
            else
                localized("Toca un músculo del mapa para ver series, volumen y último registro. El color va de sin datos (neutro) a muy entrenado (rojo)."),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        selected?.let { muscle ->
            val data = snapshot.muscles[muscle]
            val recoveryData = recovery[muscle]
            val days = data?.daysSinceLast
            if (data != null) {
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
                        recoveryData?.let { entry ->
                            Text(
                                localized("%s · %s", hoursSinceText(entry.hoursSince), recoveryLabel(entry.status)),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = when (entry.status) {
                                    RecoveryStatus.RECOVERED -> MaterialTheme.colorScheme.primary
                                    RecoveryStatus.RECOVERING -> MaterialTheme.colorScheme.secondary
                                    RecoveryStatus.FATIGUED -> MaterialTheme.colorScheme.error
                                    RecoveryStatus.NO_RECORD -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            listOf(0 to "Sin datos", 1 to "Bajo", 2 to "Medio", 3 to "Alto", 4 to "Muy alto").forEach { (level, label) ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        Modifier.size(10.dp).clip(CircleShape).background(
                            if (level == 0) HeatTone.Untrained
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

@Composable
private fun SexFilter(
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf("male" to "Hombre", "female" to "Mujer").forEach { (value, label) ->
            FilterChip(
                selected = selected == value,
                onClick = { onSelect(value) },
                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ViewFilter(
    selected: Boolean,
    onSelect: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        FilterChip(
            selected = !selected,
            onClick = { onSelect(false) },
            label = { Text(localized("Frente"), style = MaterialTheme.typography.labelSmall) },
            modifier = Modifier.weight(1f)
        )
        FilterChip(
            selected = selected,
            onClick = { onSelect(true) },
            label = { Text(localized("Espalda"), style = MaterialTheme.typography.labelSmall) },
            modifier = Modifier.weight(1f)
        )
    }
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