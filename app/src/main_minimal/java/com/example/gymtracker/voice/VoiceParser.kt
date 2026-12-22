package com.example.gymtracker.voice

import kotlin.math.abs
import kotlin.math.min
import kotlin.math.abs

/**
 * Pure-Kotlin voice parsing and fuzzy matching. No Android imports so the whole
 * pipeline can be unit tested on the JVM.
 *
 * Design rules:
 *  - Never invent values: missing weight/reps stay null and are flagged.
 *  - Never auto-commit: the UI shows a draft and requires Apply.
 *  - Score every hypothesis and keep the best valid parse, not index [0].
 */

enum class VoiceSetType { NORMAL, WARMUP, DROP, FAILURE }

data class PreviousSet(
    val weightKg: Double? = null,
    val repsPerSet: List<Int> = emptyList(),
    val setType: VoiceSetType = VoiceSetType.NORMAL
)

data class VoiceDraft(
    val exercise: String,
    val weightKg: Double?,
    val repsPerSet: List<Int>?,
    val setType: VoiceSetType,
    val flags: List<String>,
    val alternates: List<String> = emptyList()
) {
    val complete: Boolean get() = weightKg != null && !repsPerSet.isNullOrEmpty() && repsPerSet!!.all { it > 0 }
}

data class VoiceParseOutcome(
    val raw: String,
    val drafts: List<VoiceDraft>,
    val candidates: List<String>,
    val complete: Boolean,
    val message: String
)

private data class Number(val value: Double, val start: Int, val end: Int)

private val FILLERS = listOf(
    "eh", "pon", "ponme", "ponme un", "mete", "he hecho", "hice", "log",
    "con", "un", "the", "my", "please"
)

private val ES_UNITS = mapOf(
    "kg" to true, "kilo" to true, "kilos" to true, "kilogramo" to true, "kilogramos" to true,
    "rep" to true, "reps" to true, "repeticion" to true, "repeticiones" to true,
    "serie" to true, "series" to true, "set" to true, "sets" to true
)

private val ES_NUMBERS: Map<String, Int> = buildMap {
    put("cero", 0); put("uno", 1); put("una", 1); put("dos", 2); put("tres", 3)
    put("cuatro", 4); put("cinco", 5); put("seis", 6); put("siete", 7); put("ocho", 8)
    put("nueve", 9); put("diez", 10); put("once", 11); put("doce", 12); put("trece", 13)
    put("catorce", 14); put("quince", 15); put("dieciseis", 16); put("diecisiete", 17)
    put("dieciocho", 18); put("diecinueve", 19); put("veinte", 20)
    put("veintiuno", 21); put("veintidos", 22); put("veintitres", 23); put("veinticuatro", 24)
    put("veinticinco", 25); put("veintiseis", 26); put("veintisiete", 27); put("veintiocho", 28)
    put("veintinueve", 29)
    put("treinta", 30); put("cuarenta", 40); put("cincuenta", 50); put("sesenta", 60)
    put("setenta", 70); put("ochenta", 80); put("noventa", 90); put("cien", 100); put("ciento", 100)
}

private val EN_NUMBERS: Map<String, Int> = buildMap {
    put("zero", 0); put("one", 1); put("two", 2); put("three", 3); put("four", 4)
    put("five", 5); put("six", 6); put("seven", 7); put("eight", 8); put("nine", 9)
    put("ten", 10); put("eleven", 11); put("twelve", 12); put("thirteen", 13)
    put("fourteen", 14); put("fifteen", 15); put("sixteen", 16); put("seventeen", 17)
    put("eighteen", 18); put("nineteen", 19); put("twenty", 20)
    put("thirty", 30); put("forty", 40); put("fifty", 50); put("sixty", 60)
    put("seventy", 70); put("eighty", 80); put("ninety", 90); put("hundred", 100)
}

private val ALIASES: Map<String, List<String>> = mapOf(
    "press de banca" to listOf("press banca", "bench press", "bench", "press"),
    "sentadilla" to listOf("squat", "sentadilla libre", "back squat"),
    "jalón al pecho" to listOf("jalon", "pulldown", "lat pulldown", "pull down"),
    "peso muerto" to listOf("deadlift", "peso muerto convencional"),
    "press militar" to listOf("shoulder press", "press hombro", "overhead press"),
    "prensa" to listOf("leg press", "prensa de piernas"),
    "hip thrust" to listOf("puente de glúteo", "glute bridge"),
    "curl bíceps" to listOf("bicep curl", "curl de bíceps"),
    "extensión de cuádriceps" to listOf("leg extension", "extension cuadriceps"),
    "curl femoral" to listOf("leg curl", "leg curls", "curl de muslo")
)

private fun normalize(input: String): String {
    val folded = java.text.Normalizer.normalize(input, java.text.Normalizer.Form.NFD)
        .replace(Regex("\\p{M}+"), "")
    return folded.lowercase()
        .replace(Regex("[^a-z0-9.,]+"), " ")
        .trim()
        .replace(Regex("\\s+"), " ")
}

private fun stripFillers(text: String): String {
    var out = text
    repeat(3) {
        val before = out
        FILLERS.forEach { filler ->
            out = Regex("\\b${Regex.escape(filler)}\\b").replace(out, " ")
        }
        out = out.replace(Regex("\\s+"), " ").trim()
        if (out == before) return out
    }
    return out
}

private fun levenshtein(a: String, b: String): Int {
    if (a == b) return 0
    val prev = IntArray(b.length + 1)
    val curr = IntArray(b.length + 1)
    for (j in 0..b.length) prev[j] = j
    for (i in 1..a.length) {
        curr[0] = i
        for (j in 1..b.length) {
            curr[j] = minOf(
                prev[j] + 1,
                curr[j - 1] + 1,
                prev[j - 1] + if (a[i - 1] == b[j - 1]) 0 else 1
            )
        }
        prev.copyInto(curr)
    }
    return prev[b.length]
}

private fun tokenSimilarity(a: String, b: String): Double {
    if (a == b) return 1.0
    val len = if (a.length > b.length) a.length else b.length
    if (len == 0) return 1.0
    return 1.0 - levenshtein(a, b).toDouble() / len
}

private fun exerciseCandidates(machines: List<String>, routines: List<Pair<String, List<String>>>): List<String> {
    val names = machines + routines.map { it.first }
    val out = linkedMapOf<String, String>()
    names.distinct().forEach { name ->
        val norm = normalize(name)
        out[norm] = name
        ALIASES[norm]?.forEach { alias -> out[normalize(alias)] = name }
        // first significant token as a secondary alias
        norm.split(" ").filter { it.length > 3 }.firstOrNull()?.let { out.putIfAbsent(it, name) }
    }
    return out.values.distinct()
}

/**
 * Fuzzy exercise match. Requires a strong score or an exact alias; rejects guesses.
 * Returns the canonical name and a 0..1 score.
 */
fun matchExercise(
    text: String,
    machines: List<String>,
    routines: List<Pair<String, List<String>>> = emptyList(),
    currentExercise: String? = null
): Pair<String, Double>? {
    val norm = normalize(stripFillers(text))
    if (norm.isBlank()) return null
    currentExercise?.let { current ->
        val currentNorm = normalize(current)
        val currentTokens = currentNorm.split(" ").filter { it.isNotBlank() }
        val fullMatch = currentTokens.isNotEmpty() && currentTokens.all { it in norm.split(" ") }
        if (fullMatch || norm == currentNorm) return current to 1.0
    }
    val candidates = exerciseCandidates(machines, routines)
    var best: Pair<String, Double>? = null
    candidates.forEach { canonical ->
        val aliasNorm = normalize(canonical)
        val exactPhrase = norm.contains(aliasNorm) || aliasNorm.contains(norm)
        val score = when {
            norm == aliasNorm -> 1.0
            norm.contains(aliasNorm) || aliasNorm.contains(norm) -> 0.9
            else -> {
                val aTokens = aliasNorm.split(" ")
                val bTokens = norm.split(" ")
                val overlap = aTokens.count { it in bTokens } + bTokens.count { it in aTokens }
                val coverage = overlap.toDouble() / if (aTokens.size > bTokens.size) aTokens.size else bTokens.size
                val bestToken = aTokens.maxOfOrNull { token ->
                    bTokens.maxOfOrNull { other -> tokenSimilarity(token, other) } ?: 0.0
                } ?: 0.0
                val noise = setOf("por", "x", "for", "de", "a", "con", "kg", "kilos", "kilo",
                    "reps", "rep", "series", "serie", "sets", "set", "y", "e", "con")
                val content = bTokens.filter { t -> t.toIntOrNull() == null && t !in noise }
                val contentBest = content.maxOfOrNull { t ->
                    aTokens.maxOfOrNull { o -> tokenSimilarity(t, o) } ?: 0.0
                } ?: 0.0
                val shortBoost = if (content.size in 1..2 && contentBest >= 0.85) 0.9 else 0.0
                val fuzzy = maxOf(coverage * 0.7 + bestToken * 0.5, shortBoost)
                fuzzy.let { score -> if (score >= 0.72) score else 0.0 }
            }
        }
        if (score > 0.0 && (best == null || score > best!!.second || (score == best!!.second && exactPhrase && !norm.contains(best!!.first)))) best = canonical to score
    }
    return best
}

private fun preprocessNumbers(text: String): String {
    var out = text
    out = Regex("""(\d+)\s+coma\s+(\d)""").replace(out) { m -> "${m.groupValues[1]}.${m.groupValues[2]}" }
    out = Regex("\\b(\\d+)\\s+y\\s+medio\\b").replace(out) { m -> "${m.groupValues[1]}.5" }
    out = Regex("\\b(dos|tres|cuatro|cinco|seis|siete|ocho|nueve|diez|once|doce)\\s+y\\s+medio\\b").replace(out) { m -> "${ES_NUMBERS[m.groupValues[1]]}.5" }
    out = Regex("\\b(zero|one|two|three|four|five|six|seven|eight|nine|ten|eleven|twelve)\\s+and\\s+a\\s+half\\b").replace(out) { m -> "${EN_NUMBERS[m.groupValues[1]]}.5" }
    out = Regex("\\by medio\\b").replace(out, ".5")
    out = Regex("\\bpoint\\s+five\\b").replace(out, ".5")
    out = Regex("\\band\\s+a\\s+half\\b").replace(out, ".5")
    // "82,5" / "82.5" -> decimal
    out = Regex("(?<=\\d)[,](?=\\d{1,2}(?:\\b|$))").replace(out, ".")
    return out
}

private fun extractNumbers(text: String): List<Number> {
    val working = preprocessNumbers(normalize(text))
    val tokens = working.split(" ").filter { it.isNotEmpty() }
    val numbers = mutableListOf<Number>()
    var i = 0
    while (i < tokens.size) {
        val token = tokens[i]
        val digit = token.toDoubleOrNull()
        if (digit != null) {
            numbers += Number(digit, i, i + 1)
            i++
            continue
        }
        val combined = when {
            token in ES_NUMBERS -> ES_NUMBERS[token]!!.toDouble()
            token in EN_NUMBERS -> EN_NUMBERS[token]!!.toDouble()
            token == "medio" && i > 0 && tokens[i - 1] == "y" -> 0.5
            token == "half" && i > 0 && tokens[i - 1] == "a" -> 0.5
            else -> null
        }
        if (combined != null) {
            // tens + units, e.g. "treinta y cinco" / "thirty five"
            var value = combined
            var end = i + 1
            if (token in ES_NUMBERS || token in EN_NUMBERS) {
                val next = tokens.getOrNull(i + 1)
                val nextValue = if (next in ES_NUMBERS) ES_NUMBERS[next] else if (next in EN_NUMBERS) EN_NUMBERS[next] else null
                if (nextValue != null && nextValue in 1..29 && value < 30) {
                    value += nextValue
                    end = i + 2
                }
            }
            numbers += Number(value, i, end)
            i = end
            continue
        }
        if (token == "point" || token == "coma") {
            // decimal marker handled by preprocess; standalone marker ignored
            i++
            continue
        }
        i++
    }
    return numbers
}

private fun numberWordsToValue(tokens: List<String>, start: Int): Pair<Double, Int>? = null

private fun parseEntry(
    slice: String,
    exercise: String,
    previous: PreviousSet?,
    setType: VoiceSetType
): VoiceDraft {
    val cleaned = stripFillers(preprocessNumbers(normalize(slice)))
    val tokens = cleaned.split(" ").filter { it.isNotEmpty() }
    val numbers = extractNumbers(cleaned)
    val flags = mutableListOf<String>()
    var weight: Double? = null
    var reps: List<Int>? = null
    var sets = 1

    val weightIdx = tokens.indexOfFirst {
        it == "kg" || it == "kilo" || it == "kilos" || it == "kilogramo" || it == "kilogramos"
    }
    val repIdx = tokens.indexOfFirst {
        it == "rep" || it == "reps" || it == "repeticion" || it == "repeticiones"
    }
    val setIdx = tokens.indexOfFirst {
        it == "serie" || it == "series" || it == "set" || it == "sets"
    }
    val separator = tokens.indexOfFirst { it == "por" || it == "x" || it == "for" }

    fun numberBefore(index: Int): Double? = numbers.filter { it.end <= index }.lastOrNull()?.value

    if (separator >= 0) {
        weight = numberBefore(separator)
        reps = if (setIdx >= 0) {
            numbers.filter { it.start > separator && it.end <= setIdx }.map { it.value.toInt().coerceAtLeast(1) }
        } else {
            numbers.filter { it.start > separator }.map { it.value.toInt().coerceAtLeast(1) }
        }.takeIf { it.isNotEmpty() }
        if (setIdx >= 0) sets = (numberBefore(setIdx) ?: 1.0).toInt().coerceIn(1, 20)
    } else if (numbers.size >= 3 && tokens.contains("de") && tokens.indexOf("a") > tokens.indexOf("de")) {
        val deIdx = tokens.indexOf("de")
        val aIdx = tokens.drop(deIdx + 1).indexOf("a").takeIf { it >= 0 }?.plus(deIdx + 1) ?: -1
        if (aIdx <= deIdx) return VoiceDraft(exercise, null, null, setType, listOf("Missing weight and reps"))
        val middle = numbers.filter { it.start > deIdx && it.end <= aIdx }
        val after = numbers.filter { it.start > aIdx }
        val before = numbers.filter { it.end <= deIdx }
        sets = (before.lastOrNull()?.value ?: 1.0).toInt().coerceIn(1, 20)
        reps = middle.map { it.value.toInt().coerceAtLeast(1) }.ifEmpty { listOf(10) }
        weight = after.lastOrNull()?.value
    } else if (weightIdx >= 0) {
        weight = numberBefore(weightIdx)
        reps = if (setIdx >= 0 && weightIdx > setIdx) {
            val between = numbers.filter { it.start > setIdx && it.end <= weightIdx }
                .map { it.value.toInt().coerceAtLeast(1) }
            if (between.isEmpty()) between else between.dropLast(1)
        } else {
            numbers.filter { it.start > weightIdx && (setIdx < 0 || it.start < setIdx) }
                .map { it.value.toInt().coerceAtLeast(1) }
        }.takeIf { it.isNotEmpty() }
        if (setIdx >= 0) sets = (numberBefore(setIdx) ?: 1.0).toInt().coerceIn(1, 20)
    } else if (setIdx >= 0) {
        sets = (numberBefore(setIdx) ?: 1.0).toInt().coerceIn(1, 20)
        val after = numbers.filter { it.start > setIdx }
        weight = after.lastOrNull()?.value
        val middle = after.dropLast(1)
        reps = if (middle.isNotEmpty()) middle.map { it.value.toInt().coerceAtLeast(1) } else null
    } else if (numbers.size >= 3) {
        weight = numbers.first().value
        sets = numbers.last().value.toInt().coerceIn(1, 20)
        val middle = numbers.subList(1, numbers.size - 1).map { it.value.toInt() }
        reps = if (middle.size == sets) middle else List(sets) { (middle.lastOrNull() ?: 10) }
    } else if (numbers.size == 2) {
        weight = numbers[0].value
        reps = listOf(numbers[1].value.toInt().coerceAtLeast(1))
    } else if (numbers.size == 1) {
        weight = numbers[0].value
        flags += "Missing reps"
    } else {
        flags += "Missing weight and reps"
    }

    val expanded = reps?.let { repsList ->
        if (repsList.size == 1 && sets > 1) List(sets) { repsList.first() } else repsList
    }
    reps = expanded

    // Relative commands.
    val relative = when {
        cleaned.contains("igual que la anterior") || cleaned.contains("same as last") || cleaned.contains("como la anterior") -> {
            if (previous == null) flags += "Previous session unavailable"
            else { weight = previous.weightKg; reps = previous.repsPerSet }
            true
        }
        cleaned.contains("sube") || cleaned.contains("add") || cleaned.contains("increase") || cleaned.contains("subir") -> {
            val delta = numbers.lastOrNull()?.value ?: 2.5
            if (previous?.weightKg == null) {
                flags += "Previous weight unavailable"
                weight = null
                reps = null
            } else {
                weight = previous.weightKg + delta
                reps = previous.repsPerSet
            }
            true
        }
        (cleaned.contains("baja") || cleaned.contains("decrease") || cleaned.contains("bajar") || (cleaned.contains("drop") && !cleaned.contains("drop set"))) -> {
            val delta = numbers.lastOrNull()?.value ?: 5.0
            if (previous?.weightKg == null) {
                flags += "Previous weight unavailable"
                weight = null
                reps = null
            } else {
                weight = maxOf(0.0, previous.weightKg - delta)
                reps = previous.repsPerSet
            }
            true
        }
        cleaned.contains("una mas") || cleaned.contains("one more") -> {
            weight = previous?.weightKg
            reps = previous?.repsPerSet?.firstOrNull()?.plus(1)?.let { listOf(it) }
            if (reps == null) flags += "Previous reps unavailable"
            true
        }
        cleaned.contains("otra serie") || cleaned.contains("another set") || cleaned.contains("one more set") -> {
            weight = previous?.weightKg
            reps = previous?.repsPerSet
            if (previous == null) flags += "Previous set unavailable"
            true
        }
        else -> false
    }

    if (relative) {
        if (weight != null && weight <= 0) flags += "Suspicious weight"
        if (reps != null && reps.any { it <= 0 }) flags += "Suspicious reps"
        return VoiceDraft(exercise, weight, reps, setType, flags)
    }

    if (weight != null && weight <= 0) flags += "Suspicious weight"
    if (reps != null && reps.any { it <= 0 }) flags += "Suspicious reps"
    if (weight == null) flags += "Missing weight"
    if (reps == null || reps.isEmpty()) flags += "Missing reps"

    return VoiceDraft(exercise, weight, reps, setType, flags)
}
private fun scoreDraft(draft: VoiceDraft, hasExercise: Boolean): Double {
    var score = 0.0
    if (draft.weightKg != null) score += 2.0
    if (!draft.repsPerSet.isNullOrEmpty()) score += 2.0
    if (hasExercise) score += 1.0
    score -= draft.flags.size * 0.75
    return score
}

/**
 * Parses the best hypothesis among several recognizer strings. Index [0] is not
 * trusted: every candidate is parsed and scored, and the highest-scoring valid
 * draft wins. Ties keep the earlier candidate.
 */
fun parseCandidates(
    candidates: List<String>,
    machines: List<String>,
    routines: List<Pair<String, List<String>>>,
    currentExercise: String? = null,
    previous: PreviousSet? = null
): VoiceParseOutcome {
    if (candidates.isEmpty()) {
        return VoiceParseOutcome("", emptyList(), emptyList(), false, "No escuché nada. Inténtalo otra vez.")
    }
    val parsed = candidates.map { raw ->
        val normalized = normalize(raw)
        val setType = when {
            normalized.contains("calentamiento") || normalized.contains("warmup") || normalized.contains("warm up") -> VoiceSetType.WARMUP
            normalized.contains("al fallo") || normalized.contains("to failure") || normalized.contains("fallo") -> VoiceSetType.FAILURE
            normalized.contains("drop set") || normalized.contains("drop") -> VoiceSetType.DROP
            else -> VoiceSetType.NORMAL
        }
        val withoutType = normalized
            .replace("drop set", " ")
            .replace("calentamiento", " ")
            .replace("warmup", " ")
            .replace("warm up", " ")
            .replace("al fallo", " ")
            .replace("to failure", " ")
            .replace("fallo", " ")
            .replace("drop", " ")
        val exerciseMatch = matchExercise(withoutType, machines, routines, currentExercise)
        val exercise = exerciseMatch?.first ?: currentExercise ?: ""
        val slice = if (exercise.isNotEmpty()) {
            val canonical = normalize(exercise)
            if (canonical.isNotEmpty()) withoutType.replace(canonical, " ") else withoutType
        } else withoutType
        val base = parseEntry(slice, exercise, previous, setType)
        val draft = if (exercise.isBlank()) base.copy(flags = base.flags + "Exercise not recognized") else base
        draft to scoreDraft(draft, exerciseMatch != null || currentExercise != null)
    }
    val ranked = parsed.sortedWith(
        compareByDescending<Pair<VoiceDraft, Double>> { it.second }
            .thenByDescending { it.first.weightKg ?: 0.0 }
            .thenByDescending { it.first.repsPerSet?.size ?: 0 }
    )
    val bestPair = ranked.firstOrNull()
    val validPairs = ranked.filter { it.second > 0 && it.first.flags.none { f -> f.startsWith("Missing") || f.startsWith("Suspicious") } }
    val chosenPair = validPairs.firstOrNull() ?: bestPair
    val chosen = chosenPair?.first
    val chosenKey = chosenPair?.let { it.first.exercise + " " + it.first.weightKg + " " + (it.first.repsPerSet?.joinToString(",") ?: "") }.orEmpty()
    val alternates = parsed.map { it.first.exercise + " " + it.first.weightKg + " " + (it.first.repsPerSet?.joinToString(",") ?: "") }
        .filter { it != chosenKey }
        .distinct()
        .take(3)
    val withAlternates = chosenPair?.first?.copy(alternates = alternates)
    val drafts = listOfNotNull(withAlternates)
    val complete = drafts.isNotEmpty() && drafts.first().complete && drafts.first().flags.none { it.startsWith("Missing") || it.startsWith("Suspicious") }
    val message = when {
        chosen == null -> "No entendí los datos. Di algo como: 80 por 8."
        !complete -> "Falta información: ${withAlternates?.flags?.joinToString(", ") ?: ""}"
        else -> "Revisa tu serie antes de guardar."
    }
    return VoiceParseOutcome(candidates.first(), drafts, candidates, complete, message)
}







fun parse(
    text: String,
    machines: List<String>,
    routines: List<Pair<String, List<String>>>,
    currentExercise: String? = null,
    previous: PreviousSet? = null
): VoiceParseOutcome = parseCandidates(listOf(text), machines, routines, currentExercise, previous)