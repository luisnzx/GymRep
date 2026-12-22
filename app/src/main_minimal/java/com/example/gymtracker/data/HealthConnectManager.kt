package com.example.gymtracker.data

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.time.TimeRangeFilter
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class DaySteps(val date: LocalDate, val steps: Long)

sealed interface HealthState {
    data object Unavailable : HealthState
    data object NoPermission : HealthState
    data object Ready : HealthState
    data class Error(val message: String) : HealthState
}

object HealthConnectManager {
    val stepsPermission: String = HealthPermission.getReadPermission(StepsRecord::class)

    /** Why Health Connect is unusable, so the UI can explain it instead of saying "not available". */
    enum class Availability { AVAILABLE, NOT_INSTALLED, TOO_OLD, UNSUPPORTED, UNKNOWN }

    fun availability(context: Context): Availability =
        if (HealthConnectClient.getSdkStatus(context) == HealthConnectClient.SDK_AVAILABLE) {
            Availability.AVAILABLE
        } else {
            // The client library only guarantees SDK_AVAILABLE here; any other
            // status means the feature is not usable on this device.
            Availability.NOT_INSTALLED
        }

    fun isAvailable(context: Context): Boolean = availability(context) == Availability.AVAILABLE

    fun client(context: Context): HealthConnectClient? =
        if (isAvailable(context)) HealthConnectClient.getOrCreate(context) else null

    /** Reads one aggregate value per day for the last [days] days, today included. */
    suspend fun recentDays(client: HealthConnectClient, days: Int): List<DaySteps> {
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        return (days - 1 downTo 0).map { offset ->
            val day = today.minusDays(offset.toLong())
            val start = day.atStartOfDay(zone).toInstant()
            val end = if (offset == 0) Instant.now() else day.plusDays(1).atStartOfDay(zone).toInstant()
            val response = client.aggregate(
                AggregateRequest(
                    metrics = setOf(StepsRecord.COUNT_TOTAL),
                    timeRangeFilter = TimeRangeFilter.between(start, end)
                )
            )
            DaySteps(day, response[StepsRecord.COUNT_TOTAL] ?: 0L)
        }
    }

    /**
         * Reads one aggregate value per day for every day in [start, end] (both
         * inclusive, local dates). Uses the same per-day aggregate as [recentDays]
         * so behaviour and units cannot drift between the 7-day and the month views.
         * Days in the future or more than a year back are clamped.
         */
        suspend fun daysInRange(client: HealthConnectClient, start: LocalDate, end: LocalDate): List<DaySteps> {
            val zone = ZoneId.systemDefault()
            val first = maxOf(start, LocalDate.now(zone).minusYears(1))
            val last = minOf(end, LocalDate.now(zone))
            if (last.isBefore(first)) return emptyList()
            val result = ArrayList<DaySteps>(last.lengthOfMonth())
            var day = first
            while (!day.isAfter(last)) {
                val dayStart = day.atStartOfDay(zone).toInstant()
                val dayEnd = day.plusDays(1).atStartOfDay(zone).toInstant()
                val response = client.aggregate(
                    AggregateRequest(
                        metrics = setOf(StepsRecord.COUNT_TOTAL),
                        timeRangeFilter = TimeRangeFilter.between(dayStart, dayEnd)
                    )
                )
                result += DaySteps(day, response[StepsRecord.COUNT_TOTAL] ?: 0L)
                day = day.plusDays(1)
            }
            return result
        }

        /**
         * Very rough walking cost: ~0.5 kcal per kg per km, with a 0.75 m step.
         * This is an estimate for display, not a measured energy expenditure.
         */
        fun walkingCalories(steps: Long, weightKg: Double?): Double {
            val weight = weightKg ?: 70.0
            val distanceKm = steps * 0.75 / 1000.0
            return 0.5 * weight * distanceKm
        }
    }
