package com.example.gymtracker.ui

import com.example.gymtracker.entities.WorkoutSetEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * CSV backup/restore format:
 * date,machine,weightKg,reps,sets,repsPerSet,isPersonalRecord
 * Dates are epoch millis so the file survives timezone changes.
 */
object BackupCsv {

    const val MIME = "text/csv"
    const val HEADER = "date,machine,weightKg,reps,sets,repsPerSet,isPersonalRecord"

    fun headerLine(): String = HEADER

    fun escape(value: String): String =
        if (value.contains(',') || value.contains('"') || value.contains('\n')) {
            "\"" + value.replace("\"", "\"\"") + "\""
        } else value

    fun row(set: WorkoutSetEntity, machineName: String): String = listOf(
        set.date.toString(),
        escape(machineName),
        set.weightKg.toString(),
        (set.reps ?: 0).toString(),
        set.setsCompleted.toString(),
        escape(set.repsPerSetCsv),
        if (set.isPersonalRecord) "1" else "0"
    ).joinToString(",")

    fun document(sets: List<WorkoutSetEntity>, machineNames: Map<Long, String>): String {
        val sb = StringBuilder()
        sb.append(HEADER).append('\n')
        sets.sortedBy { it.date }.forEach { set ->
            sb.append(row(set, machineNames[set.machineId] ?: "Ejercicio")).append('\n')
        }
        return sb.toString()
    }

    /** Returns null when the line is not a valid data row. */
    fun parseLine(line: String): WorkoutSetRow? {
        val parts = splitCsv(line) ?: return null
        if (parts.size < 6) return null
        val date = parts[0].toLongOrNull() ?: return null
        val weight = parts[2].toIntOrNull() ?: return null
        val reps = parts[3].toIntOrNull() ?: 0
        val sets = parts[4].toIntOrNull() ?: 1
        if (weight < 0 || sets < 1) return null
        return WorkoutSetRow(
            date = date,
            machine = parts[1],
            weightKg = weight,
            reps = reps,
            setsCompleted = sets,
            repsPerSetCsv = parts[5],
            isPersonalRecord = parts.getOrNull(6) == "1"
        )
    }

    private fun splitCsv(line: String): List<String>? {
        val out = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            when {
                inQuotes -> {
                    if (c == '"') {
                        if (i + 1 < line.length && line[i + 1] == '"') { current.append('"'); i++ }
                        else inQuotes = false
                    } else current.append(c)
                }
                c == '"' -> inQuotes = true
                c == ',' -> { out.add(current.toString()); current.clear() }
                else -> current.append(c)
            }
            i++
        }
        out.add(current.toString())
        return out
    }

    data class WorkoutSetRow(
        val date: Long,
        val machine: String,
        val weightKg: Int,
        val reps: Int,
        val setsCompleted: Int,
        val repsPerSetCsv: String,
        val isPersonalRecord: Boolean
    )

    fun dateLabel(millis: Long): String = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(millis))
}
