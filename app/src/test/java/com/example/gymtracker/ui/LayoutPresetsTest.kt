package com.example.gymtracker.ui

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LayoutPresetsTest {
    @Test
    fun defaultMatchesOriginalEquilibradoTokens() {
        val c = LayoutConfig.DEFAULT
        assertEquals(LayoutPreset.EQUILIBRADO, c.preset)
        assertEquals(CardStyle.SURFACE, c.cardStyle)
        assertEquals(CornerStyle.SOFT, c.corners)
        assertEquals(UiDensity.NORMAL, c.density)
        assertEquals(RoutineCardStyle.THUMBNAILS, c.routineCards)
        assertEquals(
            listOf(HomeSection.PLAN, HomeSection.TODAY_SESSION, HomeSection.STATS_ROW, HomeSection.LAST_SESSION, HomeSection.FEATURED_EXERCISES),
            c.homeSections
        )
        assertEquals(HomeSection.entries.toSet(), c.enabledSections)
    }

    @Test
    fun equilibradoPresetIsTheDefault() {
        assertEquals(LayoutConfig.DEFAULT, LayoutConfig.fromPreset(LayoutPreset.EQUILIBRADO))
    }

    @Test
    fun editorialPresetIsDividerListSharpAndPlanTodayOnly() {
        val c = LayoutConfig.fromPreset(LayoutPreset.EDITORIAL)
        assertEquals(LayoutPreset.EDITORIAL, c.preset)
        assertEquals(CardStyle.DIVIDER_LIST, c.cardStyle)
        assertEquals(CornerStyle.SHARP, c.corners)
        assertEquals(0.dp, c.listRadius)
        assertEquals(UiDensity.NORMAL, c.density)
        assertEquals(RoutineCardStyle.LIST, c.routineCards)
        assertEquals(listOf(HomeSection.PLAN, HomeSection.TODAY_SESSION), c.homeSections)
        assertEquals(setOf(HomeSection.PLAN, HomeSection.TODAY_SESSION), c.enabledSections)
        assertFalse(c.isEnabled(HomeSection.STATS_ROW))
        assertFalse(c.isEnabled(HomeSection.LAST_SESSION))
        assertFalse(c.isEnabled(HomeSection.FEATURED_EXERCISES))
    }

    @Test
    fun compactPresetIsOutlinedSharpDenseStatsFirst() {
        val c = LayoutConfig.fromPreset(LayoutPreset.COMPACTO)
        assertEquals(LayoutPreset.COMPACTO, c.preset)
        assertEquals(CardStyle.OUTLINED, c.cardStyle)
        assertEquals(CornerStyle.SHARP, c.corners)
        assertEquals(6.dp, c.cardRadius)
        assertEquals(UiDensity.COMPACT, c.density)
        assertEquals(0.9f, c.densityScale, 0f)
        assertEquals(RoutineCardStyle.LIST, c.routineCards)
        assertEquals(
            listOf(HomeSection.TODAY_SESSION, HomeSection.STATS_ROW, HomeSection.LAST_SESSION),
            c.homeSections
        )
        assertEquals(setOf(HomeSection.TODAY_SESSION, HomeSection.STATS_ROW, HomeSection.LAST_SESSION), c.enabledSections)
        assertTrue(c.isEnabled(HomeSection.TODAY_SESSION))
        assertTrue(c.isEnabled(HomeSection.STATS_ROW))
        assertFalse(c.isEnabled(HomeSection.PLAN))
    }

    @Test
    fun focusPresetIsRoundedSurfaceHeroFirst() {
        val c = LayoutConfig.fromPreset(LayoutPreset.ENFOQUE)
        assertEquals(LayoutPreset.ENFOQUE, c.preset)
        assertEquals(CardStyle.SURFACE, c.cardStyle)
        assertEquals(CornerStyle.ROUNDED, c.corners)
        assertEquals(20.dp, c.cardRadius)
        assertEquals(UiDensity.NORMAL, c.density)
        assertEquals(RoutineCardStyle.THUMBNAILS, c.routineCards)
        assertEquals(
            listOf(HomeSection.TODAY_SESSION, HomeSection.PLAN, HomeSection.LAST_SESSION),
            c.homeSections
        )
        assertEquals(setOf(HomeSection.TODAY_SESSION, HomeSection.PLAN, HomeSection.LAST_SESSION), c.enabledSections)
        assertFalse(c.isEnabled(HomeSection.STATS_ROW))
        assertFalse(c.isEnabled(HomeSection.FEATURED_EXERCISES))
    }

    @Test
    fun fourPresetsAreStructurallyDistinct() {
        val presets = LayoutPreset.entries.map { LayoutConfig.fromPreset(it) }
        assertEquals(4, presets.distinct().size)
        for (i in presets.indices) {
            for (j in i + 1 until presets.size) {
                val a = presets[i]
                val b = presets[j]
                val differences = listOf(
                    a.cardStyle != b.cardStyle,
                    a.corners != b.corners,
                    a.density != b.density,
                    a.routineCards != b.routineCards,
                    a.homeSections != b.homeSections
                ).count { it }
                assertTrue("presets $i and $j differ in only $differences fields", differences >= 2)
            }
        }
    }

    @Test
    fun presetChangesArePersistedThroughTheSameKeys() {
        // save()/load() round-trip of the new enum id is covered by the store;
        // here we only prove the new preset has a stable persisted id.
        assertEquals("editorial", LayoutPreset.EDITORIAL.pref)
        assertEquals("compacto", LayoutPreset.COMPACTO.pref)
        assertEquals("enfoque", LayoutPreset.ENFOQUE.pref)
        assertEquals("equilibrado", LayoutPreset.EQUILIBRADO.pref)
    }

}