package com.example.gymtracker.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class StepsMathTest {

    @Test
    fun `goal progress is clamped`() {
        assertEquals(0f, StepsMath.goalProgress(0, 8_000), 0f)
        assertEquals(0.8125f, StepsMath.goalProgress(6_500, 8_000), 0.0001f)
        assertEquals(1f, StepsMath.goalProgress(12_000, 8_000), 0f)
        assertEquals(0f, StepsMath.goalProgress(1_000, 0), 0f)
    }

    @Test
    fun `remaining never negative`() {
        assertEquals(1_500L, StepsMath.remaining(6_500, 8_000))
        assertEquals(0L, StepsMath.remaining(9_000, 8_000))
    }

    @Test
    fun `spanish formatting groups thousands`() {
        assertEquals("6.420", StepsMath.formatSteps(6_420))
        assertEquals("8.000", StepsMath.formatSteps(8_000))
        assertEquals("0", StepsMath.formatSteps(0))
    }

    @Test
    fun `week labels use spanish weekdays`() {
        val monday = LocalDate.of(2026, 12, 21) // Monday
        assertEquals("L", StepsMath.dayLabel(monday))
        assertEquals("M", StepsMath.dayLabel(monday.plusDays(1)))
        assertEquals("X", StepsMath.dayLabel(monday.plusDays(2)))
        assertEquals("J", StepsMath.dayLabel(monday.plusDays(3)))
        assertEquals("S", StepsMath.dayLabel(monday.plusDays(5)))
        assertEquals("D", StepsMath.dayLabel(monday.plusDays(6)))
    }

    @Test
    fun `summarize week aggregates totals and today`() {
        val today = LocalDate.of(2026, 12, 21)
        val days = (0 until 7).map { offset ->
            DaySteps(today.minusDays((6 - offset).toLong()), listOf(0L, 1_000L, 2_000L, 3_000L, 4_000L, 5_000L, 7_000L)[offset])
        }
        val summary = StepsMath.summarizeWeek(days, 8_000L)

        assertEquals(22_000L, summary.weekTotal)
        assertEquals(7_000L, summary.today)
        assertEquals(8_000L, summary.goal)
        assertEquals(0.875f, summary.progress, 0.0001f)
        assertEquals(1_000L, summary.remaining)
        assertEquals(8_000L, summary.maxSteps)
        assertEquals(7, summary.days.size)
        assertEquals(today, summary.days.last().date)
    }

    @Test
    fun `summarize week defaults to eight thousand and handles empty list`() {
        val summary = StepsMath.summarizeWeek(emptyList())
        assertEquals(8_000L, summary.goal)
        assertEquals(0L, summary.weekTotal)
        assertEquals(0f, summary.progress, 0f)
        assertEquals(8_000L, summary.remaining)
    }

    @Test
    fun `distance and calorie estimates are consistent`() {
        assertEquals(4.815, StepsMath.estimateDistanceKm(6_420), 0.001)
        assertEquals(0.5 * 70.0 * StepsMath.estimateDistanceKm(6_420), StepsMath.estimateCalories(6_420, null), 0.001)
        assertEquals(StepsMath.estimateCalories(6_420, 90.0), 0.5 * 90.0 * StepsMath.estimateDistanceKm(6_420), 0.001)
        assertFalse(StepsMath.estimateCalories(0, 70.0) > 0.0)
    }
}