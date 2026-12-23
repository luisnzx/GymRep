package com.example.gymtracker.ui

import androidx.compose.ui.graphics.Color
import com.example.gymtracker.ui.theme.buildThemeTokens
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ContrastTest {
    @Test
    fun whiteAndBlackHaveMaximumContrast() {
        assertEquals(21f, contrastRatio(Color.White, Color.Black), 0.01f)
        assertEquals(21f, contrastRatio(Color.Black, Color.White), 0.01f)
    }

    @Test
    fun contentColorForUsesInkWithHigherContrast() {
        assertEquals(Color.Black, contentColorFor(Color.White))
        assertEquals(Color.White, contentColorFor(Color.Black))
        // Light backgrounds take black ink; dark backgrounds take white ink.
        assertEquals(Color.Black, contentColorFor(Color(0xFFF2F2F2)))
        assertEquals(Color.White, contentColorFor(Color(0xFFB03A20)))
        assertEquals(Color.White, contentColorFor(Color(0xFF1B1D17)))
    }

    @Test
    fun terracottaPrimaryKeepsReadableLabelInPaperLight() {
        // Regression: the previous Paper primary (0xFFD6492B) measured 4.09:1
        // with onPrimary, below the 4.5:1 floor for button labels.
        val ratio = contrastRatio(Color(0xFFB03A20), Color(0xFFFFF7F1))
        assertTrue("Paper primary/onPrimary = $ratio", ratio >= 4.5f)
    }

    @Test
    fun everyThemeRolePairMeetsWcagAa() {
        for (design in DesignTheme.entries) {
            for (dark in listOf(false, true)) {
                val tokens = buildThemeTokens(design)
                val scheme = if (dark) tokens.dark else tokens.light
                val pairs = listOf(
                    "primary/onPrimary" to (scheme.primary to scheme.onPrimary),
                    "surface/onSurface" to (scheme.surface to scheme.onSurface),
                    "primaryContainer/onPrimaryContainer" to (scheme.primaryContainer to scheme.onPrimaryContainer),
                    "surfaceVariant/onSurfaceVariant" to (scheme.surfaceVariant to scheme.onSurfaceVariant)
                )
                for ((label, pair) in pairs) {
                    val ratio = contrastRatio(pair.first, pair.second)
                    assertTrue(
                        "$design ${if (dark) "dark" else "light"} $label = %.2f".format(ratio) + " < 4.5:1",
                        ratio >= 4.5f
                    )
                }
            }
        }
    }

    @Test
    fun contentColorForNeverReturnsInvisibleInk() {
        val backgrounds = listOf(
            Color.White, Color.Black, Color(0xFFB03A20), Color(0xFFD41111),
            Color(0xFFD8FF3E), Color(0xFFF2F2F2), Color(0xFF161619), Color(0xFF1B1D17)
        )
        for (background in backgrounds) {
            val ink = contentColorFor(background)
            assertFalse("ink == background for $background", ink == background)
            assertTrue("low contrast on $background", contrastRatio(ink, background) >= 4.5f)
        }
    }
}