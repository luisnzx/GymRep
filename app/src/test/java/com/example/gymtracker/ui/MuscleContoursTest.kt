package com.example.gymtracker.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.PathNode
import androidx.compose.ui.graphics.vector.PathParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Regression tests for multi-subpath SVG muscles (glutes = two lobes, quads,
 * shins, etc.). Flattening every subpath into one list made the rebuilt Path
 * bridge the lobes with a straight line that got filled across the body.
 */
class MuscleContoursTest {

    private fun moveToCount(pathData: String): Int =
        PathParser().parsePathString(pathData).toNodes().count { it is PathNode.MoveTo }

    @Test
    fun multiSubpathKeepsContoursSeparate() {
        val two = "M10,10 L20,10 L20,20 Z M40,10 L50,10 L50,20 Z"
        val contours = pathToContours(two)
        assertEquals(2, contours.size)
        assertTrue(pathContains(contours[0], Offset(15f, 15f)))
        assertTrue(pathContains(contours[1], Offset(45f, 15f)))
        // the gap between the lobes is not inside either contour
        assertFalse(contours.any { pathContains(it, Offset(30f, 15f)) })
        // a closed subpath must not merge with the next M
        val closed = "M5,5 L15,5 L15,15 Z M25,5 L35,5 L35,15 Z"
        assertEquals(2, pathToContours(closed).size)
    }

    @Test
    fun everyRealMuscleContoursMatchMoveToCommands() {
        for (sex in listOf("male", "female")) {
            for (back in listOf(false, true)) {
                val art = muscleMapArt(sex, back) ?: continue
                val (silhouette, muscles) = regionContours(art)
                assertEquals(
                    "silhouette contour count $sex back=$back",
                    moveToCount(art.silhouette),
                    silhouette.size
                )
                for ((key, pathData) in art.muscles) {
                    val muscle = runCatching { Muscle.valueOf(key) }.getOrNull() ?: continue
                    assertEquals(
                        "$key contours $sex back=$back",
                        moveToCount(pathData),
                        muscles.getValue(muscle).size
                    )
                }
            }
        }
    }

    @Test
    fun glutesRearHasTwoSeparateLobesWithoutBridge() {
        val art = muscleMapArt("male", true) ?: return
        val (_, muscles) = regionContours(art)
        val lobes = muscles.getValue(Muscle.GLUTES)
        assertEquals(2, lobes.size)
        val gapX = (lobes[0].maxOf { it.x } + lobes[1].minOf { it.x }) / 2f
        val gapY = (lobes[0].minOf { it.y } + lobes[1].maxOf { it.y }) / 2f
        assertFalse("gap between glute lobes must not be GLUTES", lobes.any { pathContains(it, Offset(gapX, gapY)) })
    }

    @Test
    fun transformedSilhouetteFitsCanvasAndIsNonEmpty() {
        val art = muscleMapArt("male", false) ?: return
        val (silContours, _) = regionContours(art)
        val rect = artRect(360f, 420f)
        val points = silContours.flatten().map { transformPoint(it, rect) }
        val minX = points.minOf { it.x }; val maxX = points.maxOf { it.x }
        val minY = points.minOf { it.y }; val maxY = points.maxOf { it.y }
        assertTrue("silhouette off-canvas left: $minX", minX >= -1f)
        assertTrue("silhouette off-canvas right: $maxX", maxX <= 361f)
        assertTrue("silhouette off-canvas top: $minY", minY >= -1f)
        assertTrue("silhouette off-canvas bottom: $maxY", maxY <= 421f)
        val w = maxX - minX; val h = maxY - minY
        assertTrue("silhouette too small: ${w}x$h", w > 100f && h > 150f)
        silContours.forEach { contour ->
            assertTrue("contour too small: ${contour.size} pts", contour.size > 3)
        }
    }

    @Test
    fun englishStringsForDeltaAndSets() {
        val previous = AppLanguageState.english
        AppLanguageState.english = true
        try {
            val delta = formatVolumeDelta(PeriodComparison(windowDays = 7, currentVolumeKg = 1000L, previousVolumeKg = 640L, deltaKg = 360L, deltaPercent = 36.0))
            assertTrue("delta should use English suffix: $delta", delta.contains("vs previous period"))
            assertFalse("delta must not leak Spanish: $delta", delta.contains("período"))
            assertEquals("1 set", localized("1 serie"))
            assertEquals("2 sets", localized("%s series", "2"))
        } finally {
            AppLanguageState.english = previous
        }
    }

    @Test
    fun glutesIsBackOnlyInTheArtwork() {
        // The source SVG has no glutes paths in any front view, so Front must
        // not render/select GLUTES; a "Glutes" chip on Front would be a stale
        // selection, which the UI clears on view/sex change.
        for (sex in listOf("male", "female")) {
            val (_, muscles) = regionContours(muscleMapArt(sex, false)!!)
            assertFalse("$sex front must not contain GLUTES", muscles.containsKey(Muscle.GLUTES))
        }
    }
}