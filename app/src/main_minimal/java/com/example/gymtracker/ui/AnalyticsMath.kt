package com.example.gymtracker.ui

import com.example.gymtracker.entities.MachineEntity
import com.example.gymtracker.entities.WorkoutSetEntity
import com.example.gymtracker.entities.isWarmup
import com.example.gymtracker.entities.parseRepsPerSet
import com.example.gymtracker.entities.totalReps
import com.example.gymtracker.entities.volumeKg
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Pure analytics for the Progreso tab. Keeping the math here (instead of inside
 * composables) makes the recovery states, 1RM curves, period deltas and share
 * reports testable without an emulator or a device.
 */

private const val DAY_MS = 86_400_000L

data class BestSet(
    val weightKg: Int,
    val reps: Int,
    val date: Long,
    val e1rmKg: Double,
    val volumeKg: Long
)

data class ExercisePoint(
    val date: Long,
    val bestWeightKg: Int,
    val bestReps: Int,
    val bestE1rmKg: Double,
    val volumeKg: Long,
    val sets: Int
)

data class ExerciseDetail(
    val machineId: Long,
    val name: String?,
    val points: List<ExercisePoint>,
    val bestSet: BestSet?,
    val sessions: Int
)

private fun bestReps(set: WorkoutSetEntity): Int {
    val perSet = parseRepsPerSet(set.repsPerSetCsv)
    return perSet.maxOrNull()?.takeIf { it > 0 } ?: set.reps?.takeIf { it > 0 } ?: 1
}

private fun bestSetOf(set: WorkoutSetEntity): BestSet {
    val reps = bestReps(set)
    return BestSet(
        weightKg = set.weightKg,
        reps = reps,
        date = set.date,
        e1rmKg = e1rmKg(set.weightKg, reps),
        volumeKg = set.volumeKg()
    )
}

/**
 * One point per training day: the heaviest set of that day and the total volume
 * of every set logged for the machine that day.
 */
fun exerciseDetail(
    sets: List<WorkoutSetEntity>,
    machineId: Long,
    name: String? = null,
    now: Long = System.currentTimeMillis()
): ExerciseDetail {
    val machineSets = sets
        .filter { it.machineId == machineId && it.date <= now }
        .filterNot { it.isWarmup() } // warm-ups never set a best or a 1RM
        .sortedBy { it.date }

    val byDay = machineSets.groupBy { it.date / DAY_MS }
    val points = byDay.entries.map { (day, daySets) ->
        val best = daySets.maxByOrNull { it.weightKg * bestReps(it) }!!
        pointsForDay(day * DAY_MS, best, daySets.sumOf { it.volumeKg() }, daySets.sumOf { it.setsCompleted })
    }.sortedBy { it.date }

    val best = machineSets.maxByOrNull { it.weightKg * bestReps(it) }
    return ExerciseDetail(
        machineId = machineId,
        name = name,
        points = points,
        bestSet = best?.let(::bestSetOf),
        sessions = points.size
    )
}

private fun pointsForDay(
    date: Long,
    best: WorkoutSetEntity,
    volumeKg: Long,
    sets: Int
): ExercisePoint {
    val reps = bestReps(best)
    return ExercisePoint(
        date = date,
        bestWeightKg = best.weightKg,
        bestReps = reps,
        bestE1rmKg = e1rmKg(best.weightKg, reps),
        volumeKg = volumeKg,
        sets = sets
    )
}

fun volumeBySession(sets: List<WorkoutSetEntity>, machineId: Long): List<ExercisePoint> =
    exerciseDetail(sets, machineId).points

/** Per-muscle recovery based on the most recent set for the group. */
enum class RecoveryStatus { NO_RECORD, FATIGUED, RECOVERING, RECOVERED }

data class MuscleRecovery(
    val muscle: Muscle,
    val volumeKg: Long,
    val sets: Int,
    val lastDate: Long?,
    val hoursSince: Double?,
    val status: RecoveryStatus
)

private data class RecoveryAcc(val volumeKg: Long, val sets: Int, val lastDate: Long)

fun recoverySnapshot(
    sets: List<WorkoutSetEntity>,
    machines: Map<Long, MachineEntity>,
    now: Long = System.currentTimeMillis()
): Map<Muscle, MuscleRecovery> {
    val acc = HashMap<Muscle, RecoveryAcc>()
    sets.forEach { set ->
        val machine = machines[set.machineId] ?: return@forEach
        musclesFor(machine).forEach { muscle ->
            val current = acc[muscle]
            acc[muscle] = if (current == null) {
                RecoveryAcc(set.volumeKg(), 1, set.date)
            } else {
                RecoveryAcc(
                    current.volumeKg + set.volumeKg(),
                    current.sets + 1,
                    maxOf(current.lastDate, set.date)
                )
            }
        }
    }
    return Muscle.values().associateWith { muscle ->
        val current = acc[muscle]
        val last = current?.lastDate
        val hours = last?.let { (now - it) / 3_600_000.0 }
        MuscleRecovery(
            muscle = muscle,
            volumeKg = current?.volumeKg ?: 0L,
            sets = current?.sets ?: 0,
            lastDate = last,
            hoursSince = hours,
            status = recoveryStatus(hours)
        )
    }
}

fun recoveryStatus(hoursSince: Double?): RecoveryStatus = when {
    hoursSince == null -> RecoveryStatus.NO_RECORD
    hoursSince <= 12.0 -> RecoveryStatus.FATIGUED
    hoursSince <= 72.0 -> RecoveryStatus.RECOVERING
    else -> RecoveryStatus.RECOVERED
}

fun recoveryLabel(status: RecoveryStatus): String = when (status) {
    RecoveryStatus.NO_RECORD -> tr("Sin registro")
    RecoveryStatus.FATIGUED -> tr("Fatigado / entrenado hace poco")
    RecoveryStatus.RECOVERING -> tr("En recuperación")
    RecoveryStatus.RECOVERED -> tr("Listo para entrenar")
}

fun hoursSinceText(hoursSince: Double?): String = when {
    hoursSince == null -> tr("Sin registro")
    hoursSince < 2.0 -> tr("Hace menos de 2 h")
    hoursSince < 24.0 -> tr("Hace %d h", hoursSince.toInt())
    hoursSince < 48.0 -> tr("Hace %d día", (hoursSince / 24).toInt())
    else -> tr("Hace %d días", (hoursSince / 24).toInt())
}

data class PeriodComparison(
    val windowDays: Int,
    val currentVolumeKg: Long,
    val previousVolumeKg: Long,
    val deltaKg: Long,
    val deltaPercent: Double?
)

fun comparePeriod(current: HeatSnapshot, previous: HeatSnapshot): PeriodComparison {
    val delta = current.totalVolumeKg - previous.totalVolumeKg
    val percent = if (previous.totalVolumeKg > 0L) {
        delta.toDouble() / previous.totalVolumeKg.toDouble() * 100.0
    } else {
        null
    }
    return PeriodComparison(
        windowDays = current.windowDays,
        currentVolumeKg = current.totalVolumeKg,
        previousVolumeKg = previous.totalVolumeKg,
        deltaKg = delta,
        deltaPercent = percent
    )
}

fun formatVolumeDelta(comparison: PeriodComparison): String {
    val prefix = if (comparison.deltaKg >= 0L) "+" else ""
    val amount = prefix + com.example.gymtracker.ui.formatKg(kotlin.math.abs(comparison.deltaKg))
    val suffix = tr("vs período anterior")
    return if (comparison.deltaPercent == null) {
        "$amount $suffix"
    } else {
        "$amount (${String.format(java.util.Locale.US, "%+.1f", comparison.deltaPercent)}%) $suffix"
    }
}

data class ShareReport(
    val title: String,
    val date: Long,
    val totalVolumeKg: Long,
    val totalSets: Int,
    val workoutDays: Int,
    val durationMinutes: Int,
    val prs: Int,
    val exercises: List<String>
)

private fun durationMinutes(sets: List<WorkoutSetEntity>): Int {
    if (sets.isEmpty()) return 0
    val byDay = sets.groupBy { Instant.ofEpochMilli(it.date).atZone(ZoneId.systemDefault()).toLocalDate() }
    return byDay.entries.sumOf { (_, daySets) ->
        val start = daySets.minOf { it.date }
        val end = daySets.maxOf { it.date }
        val minutes = ((end - start) / 60_000L).toInt()
        if (minutes < 15) 15 else minutes
    }
}

fun buildSessionReport(
    sets: List<WorkoutSetEntity>,
    machineNames: Map<Long, String>,
    title: String,
    now: Long = System.currentTimeMillis()
): ShareReport {
    val valid = sets.filter { it.date <= now }
    return ShareReport(
        title = title,
        date = now,
        totalVolumeKg = valid.sumOf { it.volumeKg() },
        totalSets = valid.sumOf { it.setsCompleted },
        workoutDays = valid.map { it.date / DAY_MS }.distinct().size,
        durationMinutes = durationMinutes(valid),
        prs = valid.count { it.isPersonalRecord },
        exercises = valid.map { machineNames[it.machineId] ?: "Ejercicio" }.distinct()
    )
}

fun buildWeeklyReport(
    sets: List<WorkoutSetEntity>,
    machineNames: Map<Long, String>,
    weekStart: Long,
    now: Long = System.currentTimeMillis()
): ShareReport {
    val weekEnd = weekStart + 7L * DAY_MS
    val valid = sets.filter { it.date >= weekStart && it.date < now }
    return ShareReport(
        title = "Resumen semanal",
        date = weekStart,
        totalVolumeKg = valid.sumOf { it.volumeKg() },
        totalSets = valid.sumOf { it.setsCompleted },
        workoutDays = valid.map { it.date / DAY_MS }.distinct().size,
        durationMinutes = durationMinutes(valid),
        prs = valid.count { it.isPersonalRecord },
        exercises = valid.map { machineNames[it.machineId] ?: "Ejercicio" }.distinct()
    )
}