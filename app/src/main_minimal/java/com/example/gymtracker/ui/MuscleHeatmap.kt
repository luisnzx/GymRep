package com.example.gymtracker.ui

import android.util.Log

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.PathNode
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.gymtracker.BuildConfig
import com.example.gymtracker.entities.WorkoutSetEntity
import com.example.gymtracker.entities.volumeKg

enum class MuscleMapMode { VOLUME, RECOVERY }

private fun recoveryColor(status: RecoveryStatus?, map: MuscleMapToneSet): Color = when (status) {
    RecoveryStatus.RECOVERED -> map.medium
    RecoveryStatus.RECOVERING -> map.high
    RecoveryStatus.FATIGUED -> map.peak
    null, RecoveryStatus.NO_RECORD -> map.untrained
}

/** Singular/plural for set counts, so "1 series" never renders as "1 series". */
private fun setsLabel(count: Int): String = if (count == 1) localized("1 serie") else localized("%s series", count.toString())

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
    /** One list per SVG subpath; never flattened into a single contour. */
    val contours: List<List<Offset>>
)

private data class MuscleRegions(
    val silhouette: Path,
    val silhouetteContours: List<List<Offset>>,
    val muscles: Map<Muscle, MuscleArt>
)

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

internal fun pathContains(polygon: List<Offset>, point: Offset): Boolean {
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

/**
     * Build a Path from the flattened polygon so the drawn geometry is exactly
     * the geometry the raster test verifies, independent of how PathParser
     * interprets the original SVG commands.
     */
private fun polygonPath(poly: List<Offset>): Path {
    val path = Path()
    if (poly.isEmpty()) return path
    path.moveTo(poly.first().x, poly.first().y)
    for (i in 1 until poly.size) path.lineTo(poly[i].x, poly[i].y)
    path.close()
    return path
}

/**
 * Maps a flattened polygon (100 x 178 art space) into canvas coordinates with
 * the same transform the hit-test assumes, so what is drawn is exactly what
 * taps resolve against. Built per size and cached by drawWithCache.
 */
/** Art-space point -> canvas point, the exact inverse of the hit-test mapping. */
internal fun transformPoint(p: Offset, rect: ArtRect): Offset =
    Offset(p.x * rect.scale + rect.left, p.y * rect.scale + rect.top)

/** Builds one canvas-space Path for a single contour (no bridging, no withTransform). */
internal fun transformedContourPath(contour: List<Offset>, rect: ArtRect): Path {
    val path = Path()
    if (contour.isEmpty()) return path
    val first = transformPoint(contour.first(), rect)
    path.moveTo(first.x, first.y)
    for (i in 1 until contour.size) {
        val p = transformPoint(contour[i], rect)
        path.lineTo(p.x, p.y)
    }
    path.close()
    return path
}

/**
 * Flattens a path but keeps every SVG subpath separate: each `M`/`m` starts a
 * new contour and each `Z` closes it. Flattening a multi-subpath path into a
 * single list makes the next `lineTo` jump from the end of one lobe to the
 * start of the next, which fills a bridge across the body (the bogus triangles
 * between the glute lobes, quads and knees).
 */
internal fun pathToContours(pathData: String): List<List<Offset>> {
    val nodes = PathParser().parsePathString(pathData).toNodes()
    val contours = ArrayList<List<Offset>>()
    var current = ArrayList<Offset>()
    var pen = Offset.Zero

    fun flush() {
        if (current.isNotEmpty()) {
            contours.add(current)
            current = ArrayList<Offset>()
        }
    }

    for (node in nodes) {
        when (node) {
            is PathNode.MoveTo -> {
                flush()
                pen = Offset(node.x, node.y)
                current.add(pen)
            }
            is PathNode.LineTo -> {
                pen = Offset(node.x, node.y)
                current.add(pen)
            }
            is PathNode.CurveTo -> {
                val p0 = pen
                val c1 = Offset(node.x1, node.y1)
                val c2 = Offset(node.x2, node.y2)
                val p3 = Offset(node.x3, node.y3)
                for (i in 1..16) {
                    val t = i / 16f
                    val u = 1f - t
                    pen = Offset(
                        u * u * u * p0.x + 3f * u * u * t * c1.x +
                            3f * u * t * t * c2.x + t * t * t * p3.x,
                        u * u * u * p0.y + 3f * u * u * t * c1.y +
                            3f * u * t * t * c2.y + t * t * t * p3.y
                    )
                    current.add(pen)
                }
            }
            is PathNode.Close -> flush()
            else -> Unit
        }
    }
    flush()
    return contours
}

/** Builds one Path with a separate moveTo/lineTo/close per contour. */
private fun contoursPath(contours: List<List<Offset>>): Path {
    val path = Path()
    for (contour in contours) {
        if (contour.isEmpty()) continue
        path.moveTo(contour.first().x, contour.first().y)
        for (i in 1 until contour.size) path.lineTo(contour[i].x, contour[i].y)
        path.close()
    }
    return path
}

private fun boundsOf(poly: List<Offset>): String {
    if (poly.isEmpty()) return "empty"
    val minX = poly.minOf { it.x }; val minY = poly.minOf { it.y }
    val maxX = poly.maxOf { it.x }; val maxY = poly.maxOf { it.y }
    return "[$minX,$minY - $maxX,$maxY]"
}

private fun hex(color: Color): String = "#%08X".format(color.toArgb())

private fun parseRegions(art: MuscleMapArt.ViewArt): MuscleRegions {
    val (silhouetteContours, muscleContours) = regionContours(art)
    val muscles = LinkedHashMap<Muscle, MuscleArt>()
    for ((key, pathData) in art.muscles) {
        val muscle = runCatching { Muscle.valueOf(key) }.getOrNull() ?: continue
        val contours = muscleContours.getValue(muscle)
        muscles[muscle] = MuscleArt(contoursPath(contours), contours)
    }
    return MuscleRegions(contoursPath(silhouetteContours), silhouetteContours, muscles)
}

/**
 * Flattened silhouette and muscle outlines in normalized art space.
 *
 * Exposed for tests: it proves every region parses into a non-degenerate
 * polygon and that the silhouette is present, which is exactly the invariant
 * that failed when the map rendered as a solid black slab.
 */
/**
 * Per-subpath contours. This is what the Canvas and the hit-test must use:
 * a single flat list would bridge separate subpaths when rebuilt as a Path.
 */
internal fun regionContours(art: MuscleMapArt.ViewArt): Pair<List<List<Offset>>, Map<Muscle, List<List<Offset>>>> {
    val muscles = LinkedHashMap<Muscle, List<List<Offset>>>()
    for ((key, pathData) in art.muscles) {
        val muscle = runCatching { Muscle.valueOf(key) }.getOrNull() ?: continue
        muscles[muscle] = pathToContours(pathData)
    }
    return pathToContours(art.silhouette) to muscles
}

/** Flat view for raster tests only; the Canvas and hit-test never use it. */
internal fun regionPolygons(art: MuscleMapArt.ViewArt): Pair<List<Offset>, Map<Muscle, List<Offset>>> {
    val (silhouette, muscles) = regionContours(art)
    fun flat(contours: List<List<Offset>>): List<Offset> = contours.flatten()
    return flat(silhouette) to muscles.mapValues { flat(it.value) }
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
    val rect = artRect(width, height)
        val point = rect.toArt(offset.x, offset.y)
    return regions.muscles.entries.firstOrNull { (_, art) -> art.contours.any { pathContains(it, point) } }?.key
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
    // Always draw a figure. If the stored sex is not male/female (or is unset)
    // the map falls back to the male front instead of being replaced by the sex
    // picker, which previously left the Progress tab with no skeleton at all.
    val mapSex = if (sex == "female") "female" else "male"
    val regions = rememberMuscleRegions(mapSex, back) ?: rememberMuscleRegions("male", back)
        val currentOnSelect by rememberUpdatedState(onSelect)
        val max = snapshot.maxVolume.coerceAtLeast(1L)
        val map = MuscleMapPalette.forDark(isSystemInDarkTheme())
    val debugLog = remember { arrayOf<Any>(0L, "") }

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
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(420.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(map.container)
                .pointerInput(sex, back, regions) {
                    detectTapGestures { offset ->
                        val bodyRegions = regions ?: return@detectTapGestures
                        val rect = artRect(size.width.toFloat(), size.height.toFloat())
                        val point = rect.toArt(offset.x, offset.y)
                        val hit = bodyRegions.muscles.entries.firstOrNull { (_, art) -> art.contours.any { pathContains(it, point) } }?.key
                        if (hit != null) currentOnSelect(hit)
                    }
                }
                .semantics {
                    contentDescription = localized(
                        "Mapa muscular %s, vista %s. Toca un músculo para ver sus series y volumen.",
                        if (mapSex == "female") localized("femenino") else localized("masculino"),
                        if (back) localized("posterior") else localized("frontal")
                    )
                }
        ) {
            val bodyRegions = regions ?: return@Canvas
            if (size.width <= 0f || size.height <= 0f) return@Canvas
            val active = selected

            // One rect, shared by drawing and hit-testing. artRect() scales
            // from the available space, so the body always fits and can never
            // be pushed off-screen by an odd measurement.
            val canvasRect = artRect(size.width, size.height)
            if (canvasRect.scale <= 0f) return@Canvas
            if (BuildConfig.DEBUG) {
                val now = System.currentTimeMillis()
                val sig = "$mapSex|$back|${size.width}x${size.height}"
                val lastSig = debugLog[1] as? String
                val lastAt = debugLog[0] as? Long ?: 0L
                if (lastSig != sig || now - lastAt > 5000L) {
                    debugLog[0] = now
                    debugLog[1] = sig
                    Log.d(
                        "MuscleMapDebug",
                        "canvas=${size.width}x${size.height} rect(scale=${canvasRect.scale}, left=${canvasRect.left}, top=${canvasRect.top}) " +
                            "sex=$mapSex back=$back silhouetteContours=${bodyRegions.silhouetteContours.size} " +
                            "muscles=${bodyRegions.muscles.size} silBounds=${boundsOf(bodyRegions.silhouetteContours.flatten())} " +
                            "silColor=${hex(map.silhouetteFill)} edgeColor=${hex(map.silhouetteEdge)} " +
                            "container=${hex(map.container)} stroke=1.5f"
                    )
                }
            }
            // Explicit art->canvas transform (same mapping the hit-test uses),
            // built per contour so no subpath bridges. No withTransform: that
            // combination blanked the map in beta.13/beta.15.
            val rect = artRect(size.width, size.height)
            val silhouettePaths = bodyRegions.silhouetteContours.map { transformedContourPath(it, rect) }
            val musclePaths = bodyRegions.muscles.mapValues { (_, art) -> art.contours.map { transformedContourPath(it, rect) } }
            try {
                silhouettePaths.forEach { drawPath(it, map.silhouetteFill) }
                silhouettePaths.forEach { drawPath(it, map.silhouetteEdge, style = Stroke(width = 1.5f)) }
                musclePaths.forEach { (muscle, contours) ->
                    val color = if (mode == MuscleMapMode.RECOVERY) {
                        recoveryColor(recovery[muscle]?.status, map)
                    } else {
                        val volume = snapshot.muscles[muscle]?.volumeKg ?: 0L
                        map.forLevel(heatLevel(volume, max))
                    }
                    contours.forEach { contour ->
                        drawPath(contour, color)
                        drawPath(contour, map.container, style = Stroke(width = 1f))
                    }
                }
                silhouettePaths.forEach { drawPath(it, map.silhouetteEdge, style = Stroke(width = 1.5f)) }
                active?.let { muscle ->
                    musclePaths[muscle]?.forEach { contour ->
                        drawPath(contour, Color.White.copy(alpha = 0.12f), style = Stroke(width = 12f))
                        drawPath(contour, Color.White, style = Stroke(width = 2.5f))
                    }
                }
            } catch (t: Throwable) {
                if (BuildConfig.DEBUG) Log.d("MuscleMapDebug", "drawException", t)
                throw t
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
                            localized("%s · %s · Último registro: %s",
                                                            formatKg(data.volumeKg), setsLabel(data.sets),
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
                                Modifier.size(10.dp).clip(CircleShape).background(map.forLevel(level))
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
        listOf("male" to localized("Hombre"), "female" to localized("Mujer")).forEach { (value, label) ->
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
                Text(localized("%s · %s", formatKg(entry.volumeKg), setsLabel(entry.sets)),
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