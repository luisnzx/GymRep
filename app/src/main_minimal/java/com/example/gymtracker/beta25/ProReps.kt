package com.example.gymtracker.beta25

import com.example.gymtracker.entities.SetType
import com.example.gymtracker.entities.WorkoutSetEntity
import com.example.gymtracker.entities.isWarmup
import com.example.gymtracker.entities.parseRepsPerSet

/**
 * Optional rep ranges and the progression hint they drive.
 *
 * Rules:
 *  - Only working sets count; WARMUP rows are ignored.
 *  - When every working set reaches [TargetRange.max] the hint is "+2.5 kg".
 *  - When every working set is inside the range but below max, hold (null).
 *  - When any working set is below [TargetRange.min], the hint is "-1 rep".
 *  - No target or no working sets means no hint.
 */
object ProReps {

    data class TargetRange(val min: Int? = null, val max: Int? = null) {
        val isEmpty: Boolean get() = min == null && max == null
    }

    fun workingReps(set: WorkoutSetEntity): List<Int> {
        if (set.isWarmup()) return emptyList()
        val perSet = parseRepsPerSet(set.repsPerSetCsv)
        return if (perSet.size == set.setsCompleted && perSet.isNotEmpty()) perSet else listOfNotNull(set.reps)
    }

    fun hint(repsPerSet: List<Int>, target: TargetRange?): String? {
        if (target == null || target.isEmpty) return null
        val max = target.max ?: return null
        val min = target.min
        if (repsPerSet.isEmpty()) return null
        val allAtOrAboveMax = repsPerSet.all { it >= max }
        if (allAtOrAboveMax) return "+2.5 kg"
        val allWithin = repsPerSet.all { it >= (min ?: 0) }
        return if (allWithin) null else "-1 rep"
    }

    fun hintForSet(set: WorkoutSetEntity, target: TargetRange?): String? =
        hint(workingReps(set), target)
}