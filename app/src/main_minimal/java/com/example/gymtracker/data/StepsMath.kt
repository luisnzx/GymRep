package com.example.gymtracker.data

import java.text.NumberFormat
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale

/**
 * Pure helpers for the Steps card: goal progress, Spanish number formatting,
 * 7-day aggregation and the distance/calorie estimates. Keeping them free of
 * Android and Health Connect lets the logic be unit tested without a device.
 */
object StepsMath {
    const val DEFAULT_GOAL = 8_000L
    val GOALS = listOf(6_000L, 8_000L, 10_000L)

    private val esFormat = NumberFormat.getIntegerInstance(Locale("es", "ES"))
    private val WEEKDAY_LABELS = listOf("L", "M", "X", "J", "V", "S", "D")

    /** Fraction of the daily goal completed, clamped to 0..1. */
    fun goalProgress(steps: Long, goal: Long): Float =
        if (goal <= 0L) 0f else (steps.toDouble() / goal).coerceIn(0.0, 1.0).toFloat()

    /** Steps still needed, never negative. */
    fun remaining(steps: Long, goal: Long): Long = (goal - steps).coerceAtLeast(0L)

    /** Spanish grouping, e.g. 6420 -> "6.420". */
    fun formatSteps(value: Long): String = esFormat.format(value)

    /** Spanish weekday initial: L M X J V S D. */
    fun dayLabel(date: LocalDate): String = WEEKDAY_LABELS[date.dayOfWeek.value - 1]

    data class WeekSummary(
        val today: Long,
        val weekTotal: Long,
        val goal: Long,
        val progress: Float,
        val remaining: Long,
        val maxSteps: Long,
        val days: List<DaySteps>
    )

    /**
     * Aggregates the last seven days (oldest first) against [goal].
     * The last entry is treated as today.
     */
    fun summarizeWeek(days: List<DaySteps>, goal: Long = DEFAULT_GOAL): WeekSummary {
        val today = days.lastOrNull()?.steps ?: 0L
        return WeekSummary(
            today = today,
            weekTotal = days.sumOf { it.steps },
            goal = goal,
            progress = goalProgress(today, goal),
            remaining = remaining(today, goal),
            maxSteps = maxOf(goal, days.maxOfOrNull { it.steps } ?: 0L),
            days = days
        )
    }

    /** Rough step length: 0.75 m per step. */
    fun estimateDistanceKm(steps: Long): Double = steps * 0.75 / 1000.0

    /**
     * Walking cost estimate: ~0.5 kcal per kg per km, falling back to 70 kg.
     * Display-only, not a measured energy expenditure.
     */
    fun estimateCalories(steps: Long, weightKg: Double?): Double {
        val weight = weightKg ?: 70.0
        return 0.5 * weight * estimateDistanceKm(steps)
    }

    // ------------------------------------------------------------------
    // Monthly history
    // ------------------------------------------------------------------

    /** Every calendar day of a month, oldest first, zeros included. */
    fun daysInMonth(year: Int, month: Int): List<LocalDate> {
        require(month in 1..12) { "month must be 1..12, was $month" }
        require(year in 1..9999) { "year out of range: $year" }
        val length = YearMonth.of(year, month).lengthOfMonth()
        return (1..length).map { LocalDate.of(year, month, it) }
    }

    /** One entry per calendar day of the month, filling missing days with zero. */
    fun monthDays(
        year: Int,
        month: Int,
        stepsByDay: Map<LocalDate, Long>,
        goal: Long = DEFAULT_GOAL
    ): MonthSummary = summarizeMonth(
        daysInMonth(year, month).map { DaySteps(it, stepsByDay[it] ?: 0L) },
        goal
    )

    /** A dense month summary. [days] should cover the whole month; unsorted input is sorted. */
    fun summarizeMonth(days: List<DaySteps>, goal: Long = DEFAULT_GOAL): MonthSummary {
        val ordered = days.sortedBy { it.date }
        val total = ordered.sumOf { it.steps }
        val best = ordered.maxByOrNull { it.steps }
        return MonthSummary(
            year = ordered.firstOrNull()?.date?.year ?: LocalDate.now().year,
            month = ordered.firstOrNull()?.date?.monthValue ?: LocalDate.now().monthValue,
            goal = goal,
            days = ordered,
            totalSteps = total,
            dailyAverage = if (ordered.isEmpty()) 0.0 else total.toDouble() / ordered.size,
            bestDay = best,
            daysGoalMet = ordered.count { it.steps >= goal },
            bestDaySteps = best?.steps ?: 0L
        )
    }

    data class MonthSummary(
        val year: Int,
        val month: Int,
        val goal: Long,
        val days: List<DaySteps>,
        val totalSteps: Long,
        val dailyAverage: Double,
        val bestDay: DaySteps?,
        val daysGoalMet: Int,
        val bestDaySteps: Long
    ) {
        val daysInMonth: Int get() = days.size
        val progress: Float get() = goalProgress(dailyAverage.toLong(), goal)
        val hasData: Boolean get() = days.any { it.steps > 0L }
    }

    /** A month reference, immutable so the 7 días | Mes toggle cannot drift. */
    data class MonthRef(val year: Int, val month: Int) {
        init {
            require(month in 1..12) { "month must be 1..12, was $month" }
        }
    }

    fun monthOf(date: LocalDate): MonthRef = MonthRef(date.year, date.monthValue)

    fun currentMonthRef(anchor: LocalDate = LocalDate.now()): MonthRef = monthOf(anchor)

    /** Shifts [ref] by [delta] months, clamped to [minBackMonths] behind the anchor and never past it. */
    fun shiftMonth(
        ref: MonthRef,
        delta: Int,
        anchor: LocalDate = LocalDate.now(),
        minBackMonths: Int = 24
    ): MonthRef {
        require(minBackMonths >= 0) { "minBackMonths must be >= 0" }
        val anchorMonth = YearMonth.from(anchor)
        val floor = anchorMonth.minusMonths(minBackMonths.toLong())
        val target = YearMonth.of(ref.year, ref.month).plusMonths(delta.toLong())
        val safe = target.coerceIn(floor, anchorMonth)
        return MonthRef(safe.year, safe.monthValue)
    }

    /** True when [ref] is the anchor month, i.e. the next-month control must be disabled. */
    fun isCurrentMonth(ref: MonthRef, anchor: LocalDate = LocalDate.now()): Boolean =
        ref.year == anchor.year && ref.month == anchor.monthValue

    /** One cell of a Monday-first calendar grid. [inMonth] false = belongs to an adjacent month. */
    data class CalendarCell(val date: LocalDate, val inMonth: Boolean)

    /**
     * Builds a Monday-first grid of [weeks] weeks (6 by default) covering
     * [year]/[month]. Leading and trailing cells belong to adjacent months and
     * keep their real date so tapping one never lands on a wrong day.
     */
    fun calendarCells(year: Int, month: Int, weeks: Int = 6): List<CalendarCell> {
        require(weeks in 1..8) { "weeks must be 1..8, was $weeks" }
        val first = LocalDate.of(year, month, 1)
        // Monday-first: Monday = 1 ... Sunday = 7.
        val offset = first.dayOfWeek.value - 1
        val cursor = first.minusDays(offset.toLong())
        return (0 until weeks * 7).map { index ->
            val date = cursor.plusDays(index.toLong())
            CalendarCell(date, date.year == year && date.monthValue == month)
        }
    }

    /** Weekday initial for a calendar cell, same L M X J V S D scale as the 7-day row. */
    fun weekdayShort(date: LocalDate): String = dayLabel(date)
}