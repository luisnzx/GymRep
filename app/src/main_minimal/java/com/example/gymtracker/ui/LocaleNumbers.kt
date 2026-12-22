package com.example.gymtracker.ui

import java.text.NumberFormat
import java.util.Locale

/**
 * Single source of truth for user-facing numbers.
 *
 * English and Spanish must never mix conventions ("3,600 kg" next to "6.848 steps"
 * or "5.14 km" next to "15.376"). Every screen that shows kg, steps, km or kcal
 * goes through here so the locale decides grouping and the decimal separator.
 */
object LocaleNumbers {

    private val formats = java.util.concurrent.ConcurrentHashMap<Pair<Locale, Int>, NumberFormat>()

    /** Integer with locale grouping: 6848 -> "6.848" (es-ES) / "6,848" (en-US). */
    fun integer(locale: Locale, value: Long): String =
        NumberFormat.getIntegerInstance(locale).format(value)

    /** Decimal with locale grouping and up to [maxDigits] fraction digits. */
    fun decimal(locale: Locale, value: Double, maxDigits: Int): String {
        val formatter = formats.computeIfAbsent(locale to maxDigits) {
            NumberFormat.getNumberInstance(locale).apply {
                setGroupingUsed(true)
                setMinimumFractionDigits(0)
                setMaximumFractionDigits(maxDigits)
            }
        }
        return formatter.format(value)
    }

    /** Weight: whole kilos without decimals, half kilos with one. */
    fun kg(locale: Locale, kg: Double): String {
        val digits = if (kg % 1.0 == 0.0) 0 else 1
        return "${decimal(locale, kg, digits)} kg"
    }

    /** Step count: integer with locale grouping. */
    fun steps(locale: Locale, steps: Long): String = integer(locale, steps)

    /** Distance: two decimals, locale separators ("5,14 km" / "5.14 km"). */
    fun distanceKm(locale: Locale, km: Double): String = "${decimal(locale, km, 2)} km"

    /** Energy: integer with locale grouping. */
    fun kcal(locale: Locale, kcal: Long): String = "${integer(locale, kcal)} kcal"

    /** Percentage without decimals. */
    fun percent(locale: Locale, value: Double): String = "${decimal(locale, value, 0)}%"

    /** True when the value is a whole number (used to pick decimals). */
    fun isWhole(value: Double): Boolean = value % 1.0 == 0.0 && !value.isInfinite() && !value.isNaN()
}