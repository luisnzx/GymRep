package com.example.gymtracker.ui

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LayoutConfigTest {
    @Test
    fun defaultIsEquilibradoSurfaceSoft() {
        val c = LayoutConfig.DEFAULT
        assertEquals(LayoutPreset.EQUILIBRADO, c.preset)
        assertEquals(CardStyle.SURFACE, c.cardStyle)
        assertEquals(CornerStyle.SOFT, c.corners)
        assertEquals(UiDensity.NORMAL, c.density)
        assertEquals(RoutineCardStyle.THUMBNAILS, c.routineCards)
        assertEquals(10.dp, c.cardRadius)
        assertEquals(10.dp, c.buttonRadius)
        assertEquals(8.dp, c.chipRadius)
        assertEquals(1f, c.densityScale, 0f)
        assertTrue(c.isEnabled(HomeSection.PLAN))
        assertEquals(HomeSection.entries.toList(), c.homeSections)
    }


    @Test
    fun equilibradoPresetMatchesDefaultWithThumbnails() {
        val c = LayoutConfig.fromPreset(LayoutPreset.EQUILIBRADO)
        assertEquals(LayoutConfig.DEFAULT, c)
        assertEquals(RoutineCardStyle.THUMBNAILS, c.routineCards)
    }

    @Test
    fun sectionFilteringFollowsEnabledSet() {
        val c = LayoutConfig.DEFAULT.copy(enabledSections = setOf(HomeSection.TODAY_SESSION, HomeSection.STATS_ROW))
        assertTrue(c.isEnabled(HomeSection.TODAY_SESSION))
        assertTrue(c.isEnabled(HomeSection.STATS_ROW))
        assertFalse(c.isEnabled(HomeSection.PLAN))
        assertFalse(c.isEnabled(HomeSection.LAST_SESSION))
        assertFalse(c.isEnabled(HomeSection.FEATURED_EXERCISES))
    }

    @Test
    fun compactoPresetIsOutlinedSharpAndDense() {
        val c = LayoutConfig.fromPreset(LayoutPreset.COMPACTO)
        assertEquals(LayoutPreset.COMPACTO, c.preset)
        assertEquals(CardStyle.OUTLINED, c.cardStyle)
        assertEquals(CornerStyle.SHARP, c.corners)
        assertEquals(6.dp, c.cardRadius)
        assertEquals(UiDensity.COMPACT, c.density)
        assertEquals(0.9f, c.densityScale, 0f)
        assertEquals(RoutineCardStyle.LIST, c.routineCards)
    }

    @Test
    fun enfoquePresetPutsTodayFirstAndHidesStats() {
        val c = LayoutConfig.fromPreset(LayoutPreset.ENFOQUE)
        assertEquals(listOf(HomeSection.TODAY_SESSION, HomeSection.PLAN, HomeSection.LAST_SESSION), c.homeSections)
        assertEquals(setOf(HomeSection.TODAY_SESSION, HomeSection.PLAN, HomeSection.LAST_SESSION), c.enabledSections)
        assertEquals(false, c.isEnabled(HomeSection.STATS_ROW))
        assertEquals(false, c.isEnabled(HomeSection.FEATURED_EXERCISES))
    }

    @Test
    fun formatKgFollowsAppLocale() {
        val previous = AppLanguageState.english
        try {
            AppLanguageState.english = true
            assertEquals("3,600 kg", formatKg(3600L))
            AppLanguageState.english = false
            assertEquals("3.600 kg", formatKg(3600L))
        } finally {
            AppLanguageState.english = previous
        }
    }
}

class HomeSectionOrderTest {
    @Test
    fun moveSectionRespectsBounds() {
        val c = LayoutConfig.DEFAULT
        val first = c.homeSections.first()
        assertEquals(c, c.moveSection(first, -1))          // already first: no-op
        assertEquals(c, c.moveSection(c.homeSections.last(), 1)) // already last: no-op
        val moved = c.moveSection(first, 1)
        assertEquals(c.homeSections[1], moved.homeSections[0])
        assertEquals(first, moved.homeSections[1])
        val back = moved.moveSection(first, -1)
        assertEquals(c.homeSections, back.homeSections)
    }
}
