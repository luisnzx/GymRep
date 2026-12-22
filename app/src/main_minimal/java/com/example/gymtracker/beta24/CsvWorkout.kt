package com.example.gymtracker.beta24

import com.example.gymtracker.entities.SetType
import com.example.gymtracker.entities.WorkoutSetEntity
import com.example.gymtracker.entities.parseRepsPerSet
import com.example.gymtracker.entities.setTypes
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

/**
 * CSV workhorse: RFC 4180 quoting, GymTracker export, Hevy/Strong import mapping
 * and a dry-run preview with an idempotent duplicate guard.
 */
object CsvWorkout {

    const val MIME = "text/csv"
    const val HEADER = "date,machine,exercise,setIndex,setType,weightKg,reps,note"

    data class DraftRow(
        val dateMillis: Long,
        val machine: String,
        val exercise: String,
        val setIndex: Int,
        val setType: SetType,
        val weightKg: Double,
        val reps: Int,
        val note: String?
    )

    data class ImportPreview(
        val rows: List<DraftRow>,
        val sessions: Int,
        val sets: Int,
        val skipped: Int,
        val duplicates: Int,
        val convertedFromLbs: Boolean
    )

    private val LBS_TO_KG = 0.45359237

    private val DATE_FORMATS = listOf(
        DateTimeFormatter.ISO_INSTANT,
        DateTimeFormatter.ISO_LOCAL_DATE,
        DateTimeFormatter.ofPattern("yyyy/MM/dd"),
        DateTimeFormatter.ofPattern("dd/MM/yyyy"),
        DateTimeFormatter.ofPattern("MM/dd/yyyy"),
        DateTimeFormatter.ofPattern("dd-MM-yyyy"),
        DateTimeFormatter.ofPattern("yyyyMMdd")
    )

    fun parseDate(raw: String): Long? {
        val text = raw.trim()
        if (text.isEmpty()) return null
        DATE_FORMATS.forEach { formatter ->
            runCatching {
                return when (formatter) {
                    DateTimeFormatter.ISO_INSTANT -> Instant.parse(text).toEpochMilli()
                    DateTimeFormatter.ISO_LOCAL_DATE -> LocalDate.parse(text, formatter).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
                    else -> LocalDateTime.parse(text, formatter).toInstant(ZoneOffset.UTC).toEpochMilli()
                }
            }.onSuccess { return it }
        }
        // Epoch millis / seconds.
        text.toLongOrNull()?.let { return if (it > 100_000_000_000L) it else it * 1000 }
        return null
    }

    fun parseSetType(raw: String?): SetType {
        val tag = (raw ?: "").trim().uppercase()
        return when {
            tag in setOf("NORMAL", "WORKING", "REGULAR", "NORMAL SET") -> SetType.NORMAL
            tag in setOf("WARMUP", "WARM UP", "CALENTAMIENTO", "CALENTAMIENTO SET") -> SetType.WARMUP
            tag in setOf("DROP", "DROP SET", "DESCENDENTE", "REST PEND") -> SetType.DROP
            tag in setOf("FAILURE", "FAIL", "FALLO", "AMRAP") -> SetType.FAILURE
            else -> SetType.NORMAL
        }
    }

    private fun headerIndex(headers: List<String>, aliases: List<String>): Int =
        headers.indexOfFirst { h ->
            val norm = h.trim().lowercase().replace(" ", "_").replace("-", "_")
            aliases.any { norm == it || norm.contains(it) }
        }

    private fun mapHeaders(headers: List<String>): Map<String, Int> {
        val normalized = headers.map { it.trim().lowercase().replace(" ", "_").replace("-", "_") }
        fun find(vararg aliases: String): Int? {
            val wanted = aliases.map { it.replace(" ", "_") }
            val idx = normalized.indexOfFirst { h -> wanted.any { w -> h == w || h.contains(w) } }
            return if (idx >= 0) idx else null
        }
        val lbs = normalized.any { it.contains("lbs") || it == "lb" || it == "pounds" }
        return mapOf(
            "date" to (find("start_time", "date", "timestamp", "time", "day") ?: -1),
            "machine" to (find("machine", "equipment", "exercise_machine") ?: -1),
            "exercise" to (find("exercise_title", "exercise", "exercise_name", "name", "title") ?: -1),
            "setIndex" to (find("set_order", "set_index", "set", "step", "set_number") ?: -1),
            "setType" to (find("set_type", "type", "settype") ?: -1),
            "weightKg" to (find("weight_kg", "weight", "weight_kg_lbs") ?: -1),
            "reps" to (find("reps", "rep", "replications") ?: -1),
            "note" to (find("notes", "note", "comments", "comment") ?: -1)
        )
    }

    /**
     * Parses a CSV file. Returns a preview with skipped rows counted, optional
     * lbs conversion, and duplicates already present in [existingKeys].
     */
    fun parse(
        text: String,
        existingKeys: Set<String> = emptySet(),
        fallbackMachine: String = "Machine"
    ): ImportPreview {
        val records = parseRecords(text)
        if (records.isEmpty()) return ImportPreview(emptyList(), 0, 0, 0, 0, false)

        val header = records.first().map { it.trim() }
        val idx = mapHeaders(header)
        val lbs = header.any { h -> val n = h.trim().lowercase().replace(" ", "_"); n.contains("lbs") || n == "lb" || n == "pounds" }

        val rows = mutableListOf<DraftRow>()
        var skipped = 0
        var duplicates = 0
        val seen = LinkedHashSet<String>(existingKeys)

        for (record in records.drop(1)) {
            if (record.all { it.isBlank() }) continue
            fun field(name: String): String? {
                val i = idx[name] ?: -1
                return if (i in 0 until record.size) record[i] else null
            }
            val date = field("date")?.let(::parseDate)
            val exercise = field("exercise")?.takeIf { it.isNotBlank() } ?: field("machine")?.takeIf { it.isNotBlank() }
            val machine = field("machine")?.takeIf { it.isNotBlank() } ?: exercise ?: fallbackMachine
            if (date == null || exercise == null) {
                skipped++
                continue
            }
            val weightRaw = field("weightKg")?.trim().orEmpty()
            val weight = weightRaw.toDoubleOrNull() ?: 0.0
            val finalWeight = if (lbs) weight * LBS_TO_KG else weight
            val reps = field("reps")?.trim()?.toIntOrNull() ?: 0
            val setIndex = field("setIndex")?.trim()?.toIntOrNull() ?: 0
            val type = parseSetType(field("setType"))
            val note = field("note")?.trim()?.takeIf { it.isNotEmpty() }

            val key = keyOf(date, machine, exercise, setIndex, finalWeight, reps, type)
            if (!seen.add(key)) {
                duplicates++
                continue
            }
            rows += DraftRow(date, machine, exercise, setIndex, type, finalWeight, reps, note)
        }

        val sessions = rows.map { it.dateMillis }.distinct().size
        return ImportPreview(rows, sessions, rows.size, skipped, duplicates, lbs)
    }

    fun keyOf(
        dateMillis: Long,
        machine: String,
        exercise: String,
        setIndex: Int,
        weightKg: Double,
        reps: Int,
        type: SetType
    ): String = listOfNotNull(
        dateMillis,
        machine.trim().lowercase(),
        exercise.trim().lowercase(),
        if (setIndex > 0) setIndex else null,
        weightKg.roundTo(2),
        reps,
        type.name
    ).joinToString("|")

    private fun Double.roundTo(dp: Int): String = String.format(java.util.Locale.ROOT, "%.${dp}f", this)

    fun export(sets: List<WorkoutSetEntity>, machineNames: Map<Long, String>): String {
        val sb = StringBuilder(HEADER).append('\n')
        sets.sortedWith(compareBy({ it.date }, { it.machineId })).forEach { set ->
            val machine = machineNames[set.machineId] ?: "Machine"
            val types = set.setTypes()
            val repsPerSet = com.example.gymtracker.entities.parseRepsPerSet(set.repsPerSetCsv)
            types.forEachIndexed { index, type ->
                val reps = if (repsPerSet.size == types.size) repsPerSet[index] else (set.reps ?: 0)
                val note = if (types.size == 1) set.note.orEmpty() else ""
                sb.append(
                    listOf(
                        set.date.toString(),
                        escape(machine),
                        escape(machine),
                        (index + 1).toString(),
                        escape(type.name),
                        formatWeight(set.weightKg.toDouble()),
                        reps.toString(),
                        escape(note)
                    ).joinToString(",")
                ).append('\n')
            }
        }
        return sb.toString()
    }

    private fun formatWeight(weight: Double): String =
        if (weight == weight.toLong().toDouble()) weight.toLong().toString() else String.format(java.util.Locale.ROOT, "%.2f", weight)

    fun escape(value: String): String =
        if (value.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) {
            "\"" + value.replace("\"", "\"\"") + "\""
        } else value

    /** RFC 4180 parser: quotes, escaped quotes, embedded commas/newlines, CRLF. */
    fun parseRecords(text: String): List<List<String>> {
        val records = mutableListOf<List<String>>()
        val record = mutableListOf<String>()
        val field = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < text.length) {
            val c = text[i]
            if (inQuotes) {
                when {
                    c == '"' && i + 1 < text.length && text[i + 1] == '"' -> { field.append('"'); i += 2 }
                    c == '"' -> { inQuotes = false; i++ }
                    else -> { field.append(c); i++ }
                }
            } else when {
                c == '"' -> { inQuotes = true; i++ }
                c == ',' -> { record.add(field.toString()); field.setLength(0); i++ }
                c == Char(10) -> { record.add(field.toString()); field.setLength(0); records.add(record.toList()); record.clear(); i++ }
                c == Char(13) -> { if (i + 1 < text.length && text[i + 1] == Char(10)) i++; i++ }
                else -> { field.append(c); i++ }
            }
        }
        if (field.isNotEmpty() || record.isNotEmpty()) {
            record.add(field.toString())
            records.add(record)
        }
        return records
    }
}
