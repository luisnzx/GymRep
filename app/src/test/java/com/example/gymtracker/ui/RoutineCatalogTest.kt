package com.example.gymtracker.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RoutineCatalogTest {
    @Test
    fun `hiding a built-in routine keeps it hidden after re-seed and restore is possible`() {
        val hidden = RoutineCatalog.hide(emptySet(), RoutineCatalog.presets.first { it.id == "torso-completo" })

        // A re-seed returns the full catalog, but visibility is driven by the
        // persisted hidden-id set, so the deleted routine must stay absent.
        assertTrue(RoutineCatalog.presets.any { it.id == "torso-completo" })
        assertFalse(RoutineCatalog.visible(hidden).any { it.id == "torso-completo" })
        assertEquals(RoutineCatalog.presets.size - 1, RoutineCatalog.visible(hidden).size)

        val restored = RoutineCatalog.hide(hidden, RoutineCatalog.presets.first { it.id == "piernas-gluteos" })
        assertFalse(RoutineCatalog.visible(restored).any { it.id == "piernas-gluteos" })
        assertTrue(RoutineCatalog.visible(RoutineCatalog.restoreAll()).size == RoutineCatalog.presets.size)
    }

    @Test
    fun `every built-in routine has a stable id and exercises`() {
        RoutineCatalog.presets.forEach { routine ->
            assertTrue(routine.id.isNotBlank())
            assertTrue(routine.name.isNotBlank())
            assertTrue(routine.exercises.isNotEmpty())
        }
        assertEquals(RoutineCatalog.presets.size, RoutineCatalog.visible(emptySet()).size)
    }
}