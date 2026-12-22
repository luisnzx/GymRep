package com.example.gymtracker.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.min

/**
 * Rasterizes the exact artwork geometry the Compose Canvas draws — the same
 * flattened polygons produced from the same path data, through the same
 * [MuscleMapPalette] colours and the same 100x178 fit/centring transform — on a
 * grid, and asserts on the resulting pixels.
 *
 * This is the pixel-level proof that the map is not a black slab: anatomy covers
 * real area, untrained regions are graphite rather than black, and trained
 * regions take heat colours that differ from the base body.
 */
class MuscleMapRasterTest {

    private val GRID_W = 200
    private val GRID_H = 356
    private val PADDING = 8f

    private data class Raster(val counts: Map<Int, Int>, val map: MuscleMapToneSet)

    private fun toArgb(color: Color): Int {
        val a = (color.alpha.coerceIn(0f, 1f) * 255).toInt()
        val r = (color.red.coerceIn(0f, 1f) * 255).toInt()
        val g = (color.green.coerceIn(0f, 1f) * 255).toInt()
        val b = (color.blue.coerceIn(0f, 1f) * 255).toInt()
        return (a shl 24) or (r shl 16) or (g shl 8) or b
    }

    private fun contains(polygon: List<Offset>, point: Offset): Boolean {
        var inside = false
        var j = polygon.lastIndex
        for (i in polygon.indices) {
            val p = polygon[i]
            val q = polygon[j]
            if ((p.y > point.y) != (q.y > point.y)) {
                val crossX = (q.x - p.x) * (point.y - p.y) / (q.y - p.y) + p.x
                if (point.x < crossX) inside = !inside
            }
            j = i
        }
        return inside
    }

    private fun render(art: MuscleMapArt.ViewArt, snapshot: HeatSnapshot, dark: Boolean): Raster {
        val map = MuscleMapPalette.forDark(dark)
        val (silhouette, muscles) = regionPolygons(art)
        // Use the production transform so the test cannot drift from the canvas.
        val rect = artRect(GRID_W.toFloat(), GRID_H.toFloat())
        val scale = rect.scale
        val left = rect.left
        val top = rect.top
        val max = snapshot.maxVolume.coerceAtLeast(1L)
        val counts = HashMap<Int, Int>()

        for (gy in 0 until GRID_H) {
            for (gx in 0 until GRID_W) {
                // Grid pixels -> artwork space (100 x 178).
                val point = Offset(
                    ((gx + 0.5f) - left) / scale,
                    ((gy + 0.5f) - top) / scale
                )
                val color = when {
                    !contains(silhouette, point) -> map.container
                    else -> {
                        val muscle = muscles.entries.firstOrNull { contains(it.value, point) }?.key
                        if (muscle == null) map.silhouetteFill
                        else map.forLevel(heatLevel(snapshot.muscles[muscle]?.volumeKg ?: 0L, max))
                    }
                }
                val argb = toArgb(color)
                counts[argb] = (counts[argb] ?: 0) + 1
            }
        }
        return Raster(counts, map)
    }

    private fun Raster.pixels(color: Color): Int = counts[toArgb(color)] ?: 0

    private fun snapshotOf(vararg volumes: Pair<Muscle, Long>): HeatSnapshot {
        val muscles = Muscle.values().associateWith { muscle ->
            val volume = volumes.firstOrNull { it.first == muscle }?.second ?: 0L
            MuscleVolume(muscle, volume, if (volume > 0L) 3 else 0, null)
        }
        return HeatSnapshot(
            windowDays = 7,
            muscles = muscles,
            totalVolumeKg = muscles.values.sumOf { it.volumeKg },
            totalSets = muscles.values.sumOf { it.sets },
            lastDate = null
        )
    }

    private val trained = snapshotOf(
        Muscle.QUAD to 120_000L,
        Muscle.GLUTES to 90_000L,
        Muscle.CHEST to 60_000L
    )

    private val untrained = snapshotOf()

    @Test
    fun `every muscle key resolves to a region and the silhouette is a real polygon`() {
        for (art in listOf(MuscleMapArt.maleFront, MuscleMapArt.maleRear, MuscleMapArt.femaleFront, MuscleMapArt.femaleRear)) {
            val (silhouette, muscles) = regionPolygons(art)
            assertTrue("silhouette too small (${silhouette.size} points)", silhouette.size > 300)
            assertEquals("muscle count for ${art.muscles.size} paths", art.muscles.size, muscles.size)
            muscles.values.forEach { polygon ->
                assertTrue("muscle polygon too small (${polygon.size} points)", polygon.size > 60)
            }
        }
    }

    @Test
    fun `map resolves to a figure for every stored sex and both views`() {
        val combos = listOf("male", "female", "other", "", "unknown")
            .flatMap { sex -> listOf(false, true).map { back -> sex to back } }
        for ((sex, back) in combos) {
            val art = muscleMapArt(sex, back)
            if (art == null) {
                fail("art missing for sex=$sex back=$back")
                continue
            }
            val (silhouette, muscles) = regionPolygons(art)
            assertTrue("silhouette too small for sex=$sex back=$back (${silhouette.size})", silhouette.size > 300)
            // Every authored path must map to a muscle group; the exact count
            // differs per art (12 for male front, more in other views).
            assertEquals("path/muscle mismatch for sex=$sex back=$back", art.muscles.size, muscles.size)
            assertTrue("no muscles for sex=$sex back=$back", muscles.size > 0)
            // The drawn paths are built from these polygons, so every group must
            // be non-degenerate or the canvas would paint an empty body.
            muscles.forEach { (muscle, poly) ->
                assertTrue("muscle polygon too small for $muscle ($poly.size)", poly.size > 60)
            }
        }
    }

    @Test
    fun `production artRect keeps the figure inside the canvas`() {
        listOf(200f to 356f, 360f to 320f, 1080f to 1080f, 120f to 160f, 480f to 900f).forEach { (w, h) ->
            val r = artRect(w, h)
            assertTrue("scale must be positive for ${w}x$h", r.scale > 0f)
            val right = r.left + 100f * r.scale
            val bottom = r.top + 178f * r.scale
            assertTrue("left inside for ${w}x$h: ${r.left}", r.left >= -0.5f)
            assertTrue("top inside for ${w}x$h: ${r.top}", r.top >= -0.5f)
            assertTrue("right inside for ${w}x$h: $right", right <= w + 0.5f)
            assertTrue("bottom inside for ${w}x$h: $bottom", bottom <= h + 0.5f)
        }
    }

    @Test
    fun `zero data renders graphite anatomy, never a black slab`() {
        val raster = render(MuscleMapArt.maleFront, untrained, dark = true)
        val silhouettePixels = raster.pixels(raster.map.silhouetteFill)
        val untrainedPixels = raster.pixels(raster.map.untrained)
        val containerPixels = raster.pixels(raster.map.container)

        // Muscles are painted over the silhouette, so the base shows through the
        // gaps between them; both must be visible and neither may be the field.
        assertTrue("base silhouette too small ($silhouettePixels)", silhouettePixels > 1_000)
        assertTrue("untrained muscle tones too small ($untrainedPixels)", untrainedPixels > 5_000)
        assertTrue("body must be smaller than the canvas ($containerPixels)", containerPixels < GRID_W * GRID_H - 10_000)
        assertNotEquals("silhouette equals the container colour", toArgb(raster.map.container), toArgb(raster.map.silhouetteFill))

        val luminance = MuscleMapPalette.relativeLuminance(raster.map.silhouetteFill)
        assertTrue("silhouette too dark to read ($luminance)", luminance > 0.07)
        val delta = MuscleMapPalette.luminanceDelta(raster.map.silhouetteFill, raster.map.container)
        assertTrue("base body must separate from the field (delta $delta)", delta > 0.06)

        listOf(raster.map.low, raster.map.medium, raster.map.high, raster.map.peak).forEach { color ->
            assertEquals("untrained map contains a heat colour", 0, raster.pixels(color))
        }
    }

    @Test
    fun `trained muscles take heat colours over a visible base body`() {
        val raster = render(MuscleMapArt.maleFront, trained, dark = true)
        val silhouettePixels = raster.pixels(raster.map.silhouetteFill)
        val untrainedPixels = raster.pixels(raster.map.untrained)
        val heatPixels = listOf(raster.map.low, raster.map.medium, raster.map.high, raster.map.peak)
            .sumOf { raster.pixels(it) }

        assertTrue("trained heat pixels missing ($heatPixels)", heatPixels > 2_000)
        assertTrue("heat should cover a meaningful share of the body ($heatPixels of $silhouettePixels)", heatPixels > silhouettePixels / 10)
        assertTrue("untrained muscle tones missing ($untrainedPixels)", untrainedPixels > 500)
        // Training must change the render, not just the palette constants.
        assertNotEquals("trained and untrained renders identical", 0, heatPixels)
    }

    @Test
    fun `light palette keeps a light body on a light container`() {
        val raster = render(MuscleMapArt.maleRear, trained, dark = false)
        val delta = MuscleMapPalette.luminanceDelta(raster.map.silhouetteFill, raster.map.container)
        assertTrue("light body must contrast with the container (delta $delta)", delta > MuscleMapPalette.MIN_BASE_LUMINANCE_DELTA)
        assertTrue("light silhouette must be bright", MuscleMapPalette.relativeLuminance(raster.map.silhouetteFill) > 0.8)
        assertTrue("light container must be light", MuscleMapPalette.relativeLuminance(raster.map.container) > 0.7)
        val heat = raster.pixels(raster.map.peak) + raster.pixels(raster.map.high)
        assertTrue("light trained heat pixels missing ($heat)", heat > 1_000)
    }
}