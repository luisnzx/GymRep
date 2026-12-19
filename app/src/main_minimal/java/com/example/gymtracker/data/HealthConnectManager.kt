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

    fun isAvailable(context: Context): Boolean =
        HealthConnectClient.getSdkStatus(context) == HealthConnectClient.SDK_AVAILABLE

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
     * Very rough walking cost: ~0.5 kcal per kg per km, with a 0.75 m step.
     * This is an estimate for display, not a measured energy expenditure.
     */
    fun walkingCalories(steps: Long, weightKg: Double?): Double {
        val weight = weightKg ?: 70.0
        val distanceKm = steps * 0.75 / 1000.0
        return 0.5 * weight * distanceKm
    }
}
