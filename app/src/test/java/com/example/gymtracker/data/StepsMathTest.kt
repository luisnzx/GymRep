package com.example.gymtracker.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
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

    // ------------------------------------------------------------------
    // Monthly history
    // ------------------------------------------------------------------

    @Test
    fun `days in month covers exactly the month and respects leap years`() {
        assertEquals(31, StepsMath.daysInMonth(2026, 1).size)
        assertEquals(28, StepsMath.daysInMonth(2026, 2).size)
        assertEquals(29, StepsMath.daysInMonth(2024, 2).size)
        assertEquals(31, StepsMath.daysInMonth(2026, 12).size)

        val days = StepsMath.daysInMonth(2026, 2)
        assertEquals(LocalDate.of(2026, 2, 1), days.first())
        assertEquals(LocalDate.of(2026, 2, 28), days.last())
        assertTrue(days.all { it.year == 2026 && it.monthValue == 2 })
        assertTrue(days.zipWithNext().all { (a, b) -> b.minusDays(1) == a })
    }

    @Test
    fun `month days fill missing dates with zero and keep every day`() {
        val march = LocalDate.of(2026, 3, 1)
        val byDay = mapOf(
            march to 5_000L,
            march.plusDays(4) to 9_000L,
            march.plusDays(10) to 12_000L
        )
        val summary = StepsMath.monthDays(2026, 3, byDay, 8_000L)

        assertEquals(31, summary.daysInMonth)
        assertEquals(31, summary.days.size)
        assertEquals(26_000L, summary.totalSteps)
        assertEquals(26_000.0 / 31.0, summary.dailyAverage, 0.0001)
        assertEquals(12_000L, summary.bestDaySteps)
        assertEquals(march.plusDays(10), summary.bestDay?.date)
        assertEquals(2, summary.daysGoalMet) // 9.000 and 12.000 meet 8.000
        assertEquals(0L, summary.days.first { it.date == march.plusDays(1) }.steps)
        assertTrue(summary.hasData)
    }

    @Test
    fun `summarize month sorts, sums and picks the first best day`() {
        val a = LocalDate.of(2026, 5, 20)
        val b = LocalDate.of(2026, 5, 3)
        val c = LocalDate.of(2026, 5, 11)
        val summary = StepsMath.summarizeMonth(
            listOf(DaySteps(a, 3_000L), DaySteps(b, 10_000L), DaySteps(c, 10_000L)),
            8_000L
        )

        assertEquals(23_000L, summary.totalSteps)
        assertEquals(23_000.0 / 3.0, summary.dailyAverage, 0.0001)
        assertEquals(listOf(b, c, a), summary.days.map { it.date })
        assertEquals(b, summary.bestDay?.date) // maxByOrNull keeps the first maximum
        assertEquals(2, summary.daysGoalMet)
        assertEquals(10_000L, summary.bestDaySteps)
    }

    @Test
    fun `summarize month on empty input is a safe zero`() {
        val summary = StepsMath.summarizeMonth(emptyList(), 8_000L)
        assertEquals(0L, summary.totalSteps)
        assertEquals(0.0, summary.dailyAverage, 0.0)
        assertEquals(0, summary.daysGoalMet)
        assertEquals(0L, summary.bestDaySteps)
        assertNull(summary.bestDay)
        assertFalse(summary.hasData)
    }

    @Test
    fun `shift month never goes past the current month`() {
        val anchor = LocalDate.of(2026, 12, 22)
        val current = StepsMath.currentMonthRef(anchor)
        assertTrue(StepsMath.isCurrentMonth(current, anchor))

        assertEquals(current, StepsMath.shiftMonth(current, 1, anchor))
        assertEquals(current, StepsMath.shiftMonth(current, 99, anchor))
        assertEquals(StepsMath.MonthRef(2026, 11), StepsMath.shiftMonth(current, -1, anchor))
        assertEquals(StepsMath.MonthRef(2026, 1), StepsMath.shiftMonth(current, -11, anchor))
    }

    @Test
    fun `shift month honours the back window floor`() {
        val anchor = LocalDate.of(2026, 12, 22)
        val floored = StepsMath.shiftMonth(StepsMath.MonthRef(2020, 1), -120, anchor, minBackMonths = 3)
        assertEquals(StepsMath.MonthRef(2026, 9), floored)
        // And the forward clamp still wins over the floor.
        assertEquals(StepsMath.MonthRef(2026, 12), StepsMath.shiftMonth(floored, 1000, anchor, minBackMonths = 3))
    }

    @Test
    fun `calendar grid is monday first with real adjacent-month dates`() {
        val first = LocalDate.of(2026, 3, 1)
        val expectedFirst = first.minusDays((first.dayOfWeek.value - 1).toLong())
        val leading = first.dayOfWeek.value - 1

        val cells = StepsMath.calendarCells(2026, 3)
        assertEquals(42, cells.size)
        assertEquals(expectedFirst, cells.first().date)
        assertEquals(1, cells.first().date.dayOfWeek.value) // Monday
        assertEquals(leading, cells.take(leading).count { !it.inMonth })
        assertEquals(31, cells.count { it.inMonth })

        val inMonth = cells.filter { it.inMonth }
        assertEquals(StepsMath.daysInMonth(2026, 3), inMonth.map { it.date })
        // The grid is a continuous 42-day run and the in-month run is contiguous.
        cells.zipWithNext().forEach { (a, b) -> assertEquals(b.date.minusDays(1), a.date) }
        inMonth.zipWithNext().forEach { (a, b) -> assertEquals(b.date.minusDays(1), a.date) }
        val wednesday = LocalDate.of(2026, 3, 4)
        assertTrue(cells.first { it.date == wednesday }.inMonth)
    }

    @Test
    fun `calendar grid handles a long month that starts on a Monday`() {
        // Pick a real 31-day month in 2026-2027 that starts on a Monday so the
        // expectation is derived from the calendar, not hardcoded by eye.
        val target = generateSequence(LocalDate.of(2026, 1, 1)) { it.plusMonths(1) }
            .first { it.lengthOfMonth() == 31 && it.dayOfWeek.value == 1 }

        val cells = StepsMath.calendarCells(target.year, target.monthValue)
        assertEquals(42, cells.size)
        assertEquals(target, cells.first().date)
        assertEquals(31, cells.count { it.inMonth })
        assertTrue(cells.take(31).all { it.inMonth }) // the month occupies the first 31 cells
        assertEquals(11, cells.count { !it.inMonth })
        assertEquals(StepsMath.daysInMonth(target.year, target.monthValue), cells.filter { it.inMonth }.map { it.date })
    }
}