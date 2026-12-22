package com.example.gymtracker.beta24

import com.example.gymtracker.entities.WorkoutSetEntity
import com.example.gymtracker.entities.isWarmup

/**
 * Pure PR + plateau engine.
 *
 * Rules:
 *  - WARMUP sets never contribute to a PR or a plateau.
 *  - A session is one calendar day (epoch day) per exercise.
 *  - PRs: max working weight, best reps at that weight, best estimated 1RM (Epley).
 *  - Plateau: [stalledSessions] consecutive sessions with no improvement in best e1RM.
 */
object PrEngine {

    data class Snapshot(
        val maxWeightKg: Double = 0.0,
        val bestRepsAtMax: Int = 0,
        val bestE1rmKg: Double = 0.0,
        val sessions: Int = 0,
        val lastWorkingDate: Long? = null
    )

    data class Plateau(
        val exercise: String,
        val stalledSessions: Int,
        val lastImprovementDaysAgo: Int?
    )

    data class Analysis(
        val snapshots: Map<String, Snapshot> = emptyMap(),
        val newPrs: List<String> = emptyList(),
        val plateaus: List<Plateau> = emptyList()
    )

    private const val DAY_MS = 86_400_000L
    private const val STALLED_SESSIONS = 3

    fun e1rmKg(weightKg: Double, reps: Int): Double {
        if (reps <= 0 || weightKg <= 0.0) return 0.0
        return weightKg * (1.0 + reps / 30.0)
    }

    fun isWorking(set: WorkoutSetEntity): Boolean = !set.isWarmup()

    private fun sessionKey(dateMillis: Long): Long = dateMillis / DAY_MS

    private class Acc {
        var maxWeight = 0.0
        var bestRepsAtMax = 0
        var bestE1rm = 0.0
        var sessions = 0
        var lastWorkingDate: Long? = null
        var previousBestE1rm = 0.0
        var improved = false
        var stalled = 0
        var lastImprovementDaysAgo: Int? = null
    }

    /** Snapshots per exercise, plus any PRs/plateaus observed in the trailing window. */
    fun analyze(
        sets: List<WorkoutSetEntity>,
        exerciseOf: (Long) -> String,
        now: Long,
        windowDays: Int = 90
    ): Analysis {
        val start = now - windowDays * DAY_MS
        val perExercise = LinkedHashMap<String, MutableList<WorkoutSetEntity>>()
        sets.forEach { set ->
            if (!isWorking(set)) return@forEach
            if (set.date < start || set.date > now) return@forEach
            val name = exerciseOf(set.machineId).ifBlank { "—" }
            perExercise.getOrPut(name) { mutableListOf() } += set
        }

        val snapshots = LinkedHashMap<String, Snapshot>()
        val newPrs = mutableListOf<String>()
        val plateaus = mutableListOf<Plateau>()

        perExercise.forEach { (name, rows) ->
            val bySession = rows.groupBy { sessionKey(it.date) }.toSortedMap()
            val acc = Acc()
            bySession.forEach { (day, sessionSets) ->
                val bestWeight = sessionSets.maxOf { it.weightKg.toDouble() }
                val bestReps = sessionSets.filter { it.weightKg.toDouble() == bestWeight }.maxOfOrNull { it.reps ?: 0 } ?: 0
                val bestE1rm = sessionSets.maxOf { e1rmKg(it.weightKg.toDouble(), it.reps ?: 0) }
                acc.sessions += 1
                acc.lastWorkingDate = sessionSets.maxOf { it.date }

                val improvedThisSession = bestE1rm > acc.previousBestE1rm + 0.01 ||
                    (bestWeight > acc.maxWeight) ||
                    (bestWeight == acc.maxWeight && bestReps > acc.bestRepsAtMax)

                if (improvedThisSession) {
                    acc.stalled = 0
                    acc.lastImprovementDaysAgo = 0
                } else {
                    acc.stalled += 1
                }
                val previousMax = acc.maxWeight
                if (bestE1rm > acc.bestE1rm) {
                    acc.bestE1rm = bestE1rm
                    acc.maxWeight = maxOf(acc.maxWeight, bestWeight)
                    acc.bestRepsAtMax = if (bestWeight >= previousMax - 0.001) bestReps else acc.bestRepsAtMax
                } else {
                    acc.maxWeight = maxOf(acc.maxWeight, bestWeight)
                    acc.bestRepsAtMax = maxOf(acc.bestRepsAtMax, bestReps)
                }
                acc.previousBestE1rm = maxOf(acc.previousBestE1rm, bestE1rm)
            }

            snapshots[name] = Snapshot(
                maxWeightKg = acc.maxWeight,
                bestRepsAtMax = acc.bestRepsAtMax,
                bestE1rmKg = acc.bestE1rm,
                sessions = acc.sessions,
                lastWorkingDate = acc.lastWorkingDate
            )

            if (acc.stalled >= STALLED_SESSIONS && acc.sessions >= STALLED_SESSIONS) {
                val last = acc.lastWorkingDate
                val daysAgo = last?.let { ((now - it) / DAY_MS).toInt().coerceAtLeast(0) }
                plateaus += Plateau(name, acc.stalled, daysAgo)
            }
        }

        // PRs whose best e1RM improved inside the window are surfaced as new PRs.
        val recent = now - 14 * DAY_MS
        sets.filter { isWorking(it) && it.date >= recent }.forEach { set ->
            val name = exerciseOf(set.machineId)
            val snap = snapshots[name] ?: return@forEach
            if (snap.bestE1rmKg >= e1rmKg(set.weightKg.toDouble(), set.reps ?: 0) - 0.01 &&
                snap.bestE1rmKg > 0.0
            ) {
                if (name !in newPrs) newPrs += name
            }
        }

        return Analysis(snapshots, newPrs, plateaus.sortedBy { it.stalledSessions })
    }

    /** True when [set] would beat the stored snapshot for its exercise. */
    fun beatsPrevious(set: WorkoutSetEntity, snapshot: Snapshot?): Boolean {
        if (snapshot == null || snapshot.sessions == 0) return true
        if (!isWorking(set)) return false
        val e1 = e1rmKg(set.weightKg.toDouble(), set.reps ?: 0)
        val beatsWeight = set.weightKg > snapshot.maxWeightKg + 0.001
        val beatsRepsAtWeight = set.weightKg >= snapshot.maxWeightKg - 0.001 &&
            (set.reps ?: 0) > snapshot.bestRepsAtMax
        val beatsE1rm = e1 > snapshot.bestE1rmKg + 0.01
        return beatsWeight || beatsRepsAtWeight || beatsE1rm
    }
}