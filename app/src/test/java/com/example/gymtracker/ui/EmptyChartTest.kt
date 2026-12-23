package com.example.gymtracker.ui

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EmptyChartTest {
    private fun point(dayOffset: Int) = ExercisePoint(
        date = System.currentTimeMillis() + dayOffset * 86_400_000L,
        bestWeightKg = 40,
        bestReps = 5,
        bestE1rmKg = 48.0,
        volumeKg = 400L,
        sets = 3
    )

    @Test
    fun noHistoryShowsNoCharts() {
        assertFalse(showsTrendCharts(emptyList()))
    }

    @Test
    fun singleSessionShowsNoCharts() {
        assertFalse(showsTrendCharts(listOf(point(0))))
    }

    @Test
    fun twoSessionsShowCharts() {
        assertTrue(showsTrendCharts(listOf(point(0), point(1))))
    }

    @Test
    fun manySessionsShowCharts() {
        assertTrue(showsTrendCharts(List(10) { index -> point(index) }))
    }
}