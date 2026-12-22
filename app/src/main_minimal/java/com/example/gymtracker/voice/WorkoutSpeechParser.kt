package com.example.gymtracker.voice

import com.example.gymtracker.entities.SetType

import java.text.Normalizer
import java.util.Locale

data class ParsedSet(
    val exercise: String,
    val weightKg: Int,
    val repsPerSet: List<Int>,
    val setType: String = SetType.NORMAL.tag
) {
    val sets: Int get() = repsPerSet.size
}

data class VoiceParseResult(
    val raw: String,
    val entries: List<ParsedSet>,
    val routineName: String?,
    val complete: Boolean,
    val message: String
)

/**
 * Parses free-form Spanish workout phrases into concrete sets.
 *
 * The parser is intentionally pure and deterministic so it can be unit tested without
 * an emulator. It understands the common spoken forms:
 *  - "press de banca 80 kilos 10 repeticiones 3 series"
 *  - "sentadilla 60kg 8 reps 3 sets"
 *  - "80 10 3" (when the current exercise is known)
 *  - "torso completo: press de banca 80 10 3, jalon al pecho 60 10 3"
 */
object WorkoutSpeechParser {
    private data class NumberToken(val value: Int, val start: Int, val end: Int)
    private data class Match(val name: String, val start: Int, val end: Int)

    private val stopWords = setOf("de", "del", "la", "las", "el", "los", "en", "con", "y", "al")

    private val smallNumbers = mapOf(
        "cero" to 0, "uno" to 1, "una" to 1, "dos" to 2, "tres" to 3, "cuatro" to 4,
        "cinco" to 5, "seis" to 6, "siete" to 7, "ocho" to 8, "nueve" to 9,
        "diez" to 10, "once" to 11, "doce" to 12, "trece" to 13, "catorce" to 14,
        "quince" to 15, "dieciseis" to 16, "diecisiete" to 17, "dieciocho" to 18,
        "diecinueve" to 19, "veinte" to 20
    )

    private val veinteNumbers = mapOf(
        "veintiuno" to 21, "veintidos" to 22, "veintitres" to 23, "veinticuatro" to 24,
        "veinticinco" to 25, "veintiseis" to 26, "veintisiete" to 27, "veintiocho" to 28,
        "veintinueve" to 29
    )

    private val tens = mapOf(
        "treinta" to 30, "cuarenta" to 40, "cincuenta" to 50, "sesenta" to 60,
        "setenta" to 70, "ochenta" to 80, "noventa" to 90, "cien" to 100, "ciento" to 100
    )

    private val weightUnits = setOf("kg", "kilo", "kilos", "peso", "pesos")
    private val repUnits = setOf("rep", "reps", "repeticion", "repeticiones")
    private val setUnits = setOf("serie", "series", "set", "sets")

    fun parse(
        text: String,
        machines: List<String>,
        routines: List<Pair<String, List<String>>>,
        currentMachine: String? = null
    ): VoiceParseResult {
        val normalized = normalize(text)
        if (normalized.isBlank()) {
            return result(text, emptyList(), null, false, "No escuché nada. Inténtalo otra vez.")
        }

        val candidates = (machines + listOfNotNull(currentMachine)).distinct()
        val matches = findMatches(normalized, candidates, currentMachine)
        val routineName = findRoutine(normalized, routines)

        val entries = if (matches.isEmpty()) {
            if (currentMachine != null) listOf(parseEntry(normalized, currentMachine))
            else emptyList()
        } else {
            matches.mapIndexed { index, match ->
                val end = if (index < matches.lastIndex) matches[index + 1].start else normalized.length
                parseEntry(normalized.substring(match.start, end), match.name)
            }
        }

        val complete = entries.isNotEmpty() && entries.all { it.repsPerSet.isNotEmpty() && it.repsPerSet.all { r -> r > 0 } }
        val message = when {
            !complete ->
                "No entendí bien los datos. Di algo como: press de banca 80 kilos 10 repeticiones 3 series."
            entries.size == 1 ->
                "Guardado: ${entries.first().exercise}, ${entries.first().weightKg} kg, ${entries.first().sets} series."
            else ->
                "Guardados ${entries.size} ejercicios" + if (routineName != null) " de $routineName" else "."
        }

        return VoiceParseResult(text, entries, routineName, complete, message)
    }

    private fun result(
        raw: String,
        entries: List<ParsedSet>,
        routineName: String?,
        complete: Boolean,
        message: String
    ) = VoiceParseResult(raw, entries, routineName, complete, message)

    private fun parseEntry(slice: String, exercise: String): ParsedSet {
        val tokens = slice.split(" ").filter { it.isNotEmpty() }
        val numbers = extractNumbers(tokens)
        if (numbers.isEmpty()) return ParsedSet(exercise, 0, emptyList())

        val separator = tokens.indexOfFirst { it == "por" || it == "x" }
        if (separator >= 0) {
            val before = numbers.filter { it.end <= separator }
            val after = numbers.filter { it.start > separator }
            if (before.isNotEmpty() && after.isNotEmpty()) {
                val weight = before.last().value
                val reps = after.first().value
                val sets = (numbers.indexOfFirst { it.end < tokens.size && tokens[it.end] in setUnits }
                    .takeIf { it >= 0 }
                    ?.let { numbers[it].value } ?: 3).coerceIn(1, 20)
                return ParsedSet(exercise, weight, List(sets) { reps })
            }
        }

        val weightIndex = numbers.indexOfFirst { it.end < tokens.size && tokens[it.end] in weightUnits }
        val repsIndex = numbers.indexOfFirst { it.end < tokens.size && tokens[it.end] in repUnits }
        val setsIndex = numbers.indexOfFirst { it.end < tokens.size && tokens[it.end] in setUnits }

        val explicitWeight = weightIndex.takeIf { it >= 0 }?.let { numbers[it].value }
        val explicitReps = repsIndex.takeIf { it >= 0 }?.let { numbers[it].value }
        val explicitSets = setsIndex.takeIf { it >= 0 }?.let { numbers[it].value }

        val hasUnits = weightIndex >= 0 || repsIndex >= 0 || setsIndex >= 0
        val used = setOfNotNull(weightIndex, repsIndex, setsIndex)
        val rest = numbers.filterIndexed { index, _ -> index !in used }

        return when {
            !hasUnits -> parseBareNumbers(numbers, exercise)
            explicitSets != null -> {
                val sets = explicitSets.coerceIn(1, 20)
                val candidates = rest.map { it.value }
                val reps = when {
                    explicitReps != null && candidates.size == sets -> candidates
                    explicitReps != null -> List(sets) { explicitReps }
                    candidates.size == sets -> candidates
                    candidates.size == 1 && candidates[0] <= 50 -> List(sets) { candidates.first() }
                    candidates.size == 1 && candidates[0] > 50 ->
                        return ParsedSet(exercise, candidates.first(), emptyList())
                    candidates.isEmpty() -> return ParsedSet(exercise, explicitWeight ?: 0, emptyList())
                    else -> List(sets) { candidates.first() }
                }
                ParsedSet(exercise, explicitWeight ?: 0, reps)
            }

            explicitReps != null -> {
                ParsedSet(exercise, explicitWeight ?: 0, List(3) { explicitReps })
            }

            else -> {
                // A weight was mentioned without reps/sets units.
                val sets = 3
                val reps = when {
                    rest.size >= 2 -> {
                        val last = rest.last().value.coerceIn(1, 20)
                        val middle = rest.dropLast(1).map { it.value }
                        if (middle.size == last) middle else List(last) { middle.lastOrNull() ?: 10 }
                    }
                    rest.size == 1 -> List(3) { rest.first().value }
                    else -> return ParsedSet(exercise, explicitWeight ?: 0, emptyList())
                }
                ParsedSet(exercise, explicitWeight ?: 0, reps)
            }
        }
    }

    private fun parseBareNumbers(numbers: List<NumberToken>, exercise: String): ParsedSet {
        return when {
            numbers.size >= 3 -> {
                val weight = numbers.first().value
                val sets = numbers.last().value.coerceIn(1, 20)
                val middle = numbers.subList(1, numbers.size - 1).map { it.value }
                val reps = if (middle.size == sets) middle else List(sets) { middle.lastOrNull() ?: 10 }
                ParsedSet(exercise, weight, reps)
            }
            numbers.size == 2 -> ParsedSet(exercise, numbers[0].value, List(3) { numbers[1].value })
            numbers.size == 1 -> ParsedSet(exercise, 0, List(3) { numbers[0].value })
            else -> ParsedSet(exercise, 0, emptyList())
        }
    }

    private fun extractNumbers(tokens: List<String>): List<NumberToken> {
        val out = mutableListOf<NumberToken>()
        var i = 0
        while (i < tokens.size) {
            val token = tokens[i]
            when {
                token.toIntOrNull() != null -> {
                    out += NumberToken(token.toInt(), i, i + 1)
                    i++
                }
                token in veinteNumbers -> {
                    out += NumberToken(veinteNumbers[token]!!, i, i + 1)
                    i++
                }
                token in tens -> {
                    var value = tens[token]!!
                    var j = i + 1
                    if (j + 1 < tokens.size && tokens[j] == "y" && tokens[j + 1] in smallNumbers) {
                        value += smallNumbers[tokens[j + 1]]!!
                        j += 2
                    } else if (j < tokens.size && tokens[j] in smallNumbers && smallNumbers[tokens[j]]!! > 0) {
                        // "treinta y cinco" is handled above; this catches tens followed by a unit without "y".
                        value += smallNumbers[tokens[j]]!!
                        j += 1
                    }
                    out += NumberToken(value, i, j)
                    i = j
                }
                token in smallNumbers -> {
                    out += NumberToken(smallNumbers[token]!!, i, i + 1)
                    i++
                }
                else -> i++
            }
        }
        return out
    }

    private fun findMatches(text: String, names: List<String>, preferred: String?): List<Match> {
        val candidates = mutableListOf<Triple<String, String, Regex>>()
        names.distinct().forEach { name ->
            val normalized = normalize(name)
            val aliases = linkedSetOf(normalized)
            val stripped = normalized.split(" ").filter { it !in stopWords }.joinToString(" ")
            if (stripped != normalized) aliases.add(stripped)
            if (normalized.contains(" ")) aliases.add(normalized.split(" ").first())
            aliases.forEach { alias ->
                val pattern = Regex.escape(alias).replace("\\ ", "\\s+")
                candidates.add(Triple(alias, name, Regex(pattern)))
            }
        }

        val found = mutableListOf<Match>()
        candidates.forEach { (_, canonical, regex) ->
            regex.findAll(text).forEach { m ->
                found.add(Match(canonical, m.range.first, m.range.last + 1))
            }
        }

        val chosen = mutableListOf<Match>()
        found
            .sortedWith(compareByDescending<Match> { it.end - it.start }.thenBy { it.start })
            .forEach { match ->
                if (chosen.none { it.start < match.end && match.start < it.end }) {
                    val sameSpan = chosen.filter { it.start == match.start && it.end == match.end }
                    if (sameSpan.isNotEmpty() && preferred != null) {
                        val idx = chosen.indexOfFirst { it.start == match.start && it.end == match.end }
                        if (sameSpan.any { it.name == preferred }) {
                            // keep the existing preferred match
                        } else if (match.name == preferred) {
                            chosen[idx] = match
                        }
                    } else {
                        chosen.add(match)
                    }
                }
            }
        return chosen.sortedBy { it.start }
    }

    private fun findRoutine(text: String, routines: List<Pair<String, List<String>>>): String? {
        val names = routines.map { it.first }.distinct()
        val matches = findMatches(text, names, null)
        return matches.firstOrNull()?.name
    }

    private fun normalize(input: String): String {
        val folded = Normalizer.normalize(input, Normalizer.Form.NFD)
            .replace(Regex("\\p{M}+"), "")
        return folded.lowercase(Locale.ROOT)
            .replace(Regex("[^a-z0-9]+"), " ")
            .trim()
            .replace(Regex("(?<=\\d)(?=[a-z])|(?<=[a-z])(?=\\d)"), " ")
            .replace(Regex("\\s+"), " ")
    }
}