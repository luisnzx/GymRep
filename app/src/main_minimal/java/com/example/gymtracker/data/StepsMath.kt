package com.example.gymtracker.data

import java.text.NumberFormat
import java.time.LocalDate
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
}