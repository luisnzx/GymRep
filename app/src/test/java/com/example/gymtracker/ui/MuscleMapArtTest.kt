package com.example.gymtracker.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import kotlin.math.min
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MuscleMapArtTest {

    private fun bounds(points: List<Offset>): Rect {
        val xs = points.map { it.x }
        val ys = points.map { it.y }
        return Rect(xs.min(), ys.min(), xs.max(), ys.max())
    }

    private fun assertNonDegenerate(points: List<Offset>, label: String) {
        assertTrue("$label: expected a polygon, got ${points.size} points", points.size >= 3)
        val b = bounds(points)
        assertTrue("$label: width must be > 0, got ${b.right - b.left}", b.right - b.left > 0.5f)
        assertTrue("$label: height must be > 0, got ${b.bottom - b.top}", b.bottom - b.top > 0.5f)
    }

    private fun assertInsideArt(points: List<Offset>, label: String) {
        val b = bounds(points)
        assertTrue("$label: left ${b.left} must be >= 0", b.left >= -0.5f)
        assertTrue("$label: top ${b.top} must be >= 0", b.top >= -0.5f)
        assertTrue("$label: right ${b.right} must be <= 100", b.right <= 100.5f)
        assertTrue("$label: bottom ${b.bottom} must be <= 178", b.bottom <= 178.5f)
    }

    private fun checkView(sex: String, back: Boolean, minMuscles: Int) {
        val art = muscleMapArt(sex, back)
        assertNotNull("art for $sex/$back", art)
        val view = art ?: return
        val (silhouette, muscles) = regionPolygons(view)
        assertNonDegenerate(silhouette, "silhouette $sex/$back")
        assertInsideArt(silhouette, "silhouette $sex/$back")
        assertTrue(
            "$sex/$back: expected at least $minMuscles muscles, had ${muscles.size}",
            muscles.size >= minMuscles
        )
        muscles.forEach { (muscle, polygon) ->
            assertNonDegenerate(polygon, "$muscle in $sex/$back")
            assertInsideArt(polygon, "$muscle in $sex/$back")
        }
    }

    @Test
    fun `silhouette and every muscle parse into usable polygons`() {
        checkView("male", false, 12)
        checkView("male", true, 13)
        checkView("female", false, 12)
        checkView("female", true, 13)
    }

    @Test
    fun `muscle keys resolve to enum values and rear view has posterior groups`() {
        val front = muscleMapArt("male", false)!!
        assertTrue(front.muscles.keys.all { runCatching { Muscle.valueOf(it) }.isSuccess })
        val rear = muscleMapArt("male", true)!!
        assertTrue(rear.muscles.keys.all { runCatching { Muscle.valueOf(it) }.isSuccess })
        assertTrue(Muscle.GLUTES.name in rear.muscles.keys)
        assertTrue(Muscle.HAM.name in rear.muscles.keys)
        assertTrue(Muscle.LAT.name in rear.muscles.keys)
        assertTrue(Muscle.LOWER_BACK.name in rear.muscles.keys)
    }

    @Test
    fun `base silhouette is clearly brighter than its container`() {
        val dark = MuscleMapPalette.dark()
        assertTrue(
            "dark silhouette delta ${MuscleMapPalette.luminanceDelta(dark.silhouetteFill, dark.container)}",
            MuscleMapPalette.luminanceDelta(dark.silhouetteFill, dark.container) >=
                MuscleMapPalette.MIN_BASE_LUMINANCE_DELTA
        )
        assertTrue(
            "dark untrained delta ${MuscleMapPalette.luminanceDelta(dark.untrained, dark.container)}",
            MuscleMapPalette.luminanceDelta(dark.untrained, dark.container) >=
                MuscleMapPalette.MIN_BASE_LUMINANCE_DELTA
        )
        val light = MuscleMapPalette.light()
        assertTrue(
            "light silhouette delta ${MuscleMapPalette.luminanceDelta(light.silhouetteFill, light.container)}",
            MuscleMapPalette.luminanceDelta(light.silhouetteFill, light.container) >=
                MuscleMapPalette.MIN_BASE_LUMINANCE_DELTA
        )
    }

    @Test
    fun `art rect always fits the canvas`() {
        listOf(1f to 1f, 100f to 330f, 360f to 900f, 1200f to 1800f, 411f to 1200f).forEach { (w, h) ->
            val rect = artRect(w, h)
            assertTrue("scale for ${w}x$h", rect.scale > 0f)
            // Same clamping the helper applies, so tiny canvases scale the art
            // down instead of overflowing.
            val artW = min(MAP_ART_WIDTH * rect.scale, w)
            val artH = min(MAP_ART_HEIGHT * rect.scale, h)
            assertTrue("left for ${w}x$h", rect.left >= 0f)
            assertTrue("top for ${w}x$h", rect.top >= 0f)
            assertTrue("right for ${w}x$h", rect.left + artW <= w + 0.01f)
            assertTrue("bottom for ${w}x$h", rect.top + artH <= h + 0.01f)
        }
        listOf(0f to 0f, Float.NaN to 100f, 100f to Float.NaN).forEach { (w, h) ->
            val rect = artRect(w, h)
            assertTrue("finite scale for ${w}x$h", rect.scale.isFinite() && rect.scale > 0f)
        }
    }

    @Test
    fun `heat level maps volumes to the documented ramp`() {
        assertEquals(0, heatLevel(0L, 1000L))
        assertEquals(0, heatLevel(500L, 0L))
        assertEquals(1, heatLevel(100L, 1000L))
        assertEquals(2, heatLevel(450L, 1000L))
        assertEquals(3, heatLevel(650L, 1000L))
        assertEquals(4, heatLevel(900L, 1000L))
    }
}