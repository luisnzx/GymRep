package com.example.gymtracker.ui

import com.example.gymtracker.entities.MachineEntity
import com.example.gymtracker.entities.WorkoutSetEntity
import com.example.gymtracker.entities.volumeKg
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Muscle groups shown by the Progress body map.
 *
 * The app stores machines without a muscle list (they are created from exercise
 * names), so the mapping lives here as pure data. It is testable and keeps the
 * heatmap free of Compose dependencies.
 */
enum class Muscle(val key: String, val es: String, val en: String, val example: String) {
    CHEST("chest", "Pecho", "Chest", "Press de banca"),
    LAT("lat", "Dorsal ancho", "Latissimus", "Jalón al pecho"),
    TRAP("trap", "Trapecio", "Traps", "Encogimientos"),
    DELFRONT("delfront", "Hombro anterior", "Front delt", "Press de hombros"),
    DELLAT("dellat", "Hombro lateral", "Side delt", "Elevaciones laterales"),
    DELREAR("delrear", "Hombro posterior", "Rear delt", "Pájaros"),
    BICEPS("biceps", "Bíceps", "Biceps", "Curl de bíceps"),
    TRICEPS("triceps", "Tríceps", "Triceps", "Extensión de tríceps"),
    FOREARM("forearm", "Antebrazo", "Forearms", "Curl martillo"),
    QUAD("quad", "Cuádriceps", "Quads", "Prensa de piernas"),
    HAM("ham", "Isquios", "Hamstrings", "Peso muerto rumano"),
    GLUTES("glutes", "Glúteos", "Glutes", "Hip thrust"),
    ADDUCTORS("add", "Aductores", "Adductors", "Aductores en máquina"),
    ABDUCTORS("abd", "Abductores", "Abductors", "Abductores en máquina"),
    CALVES("calves", "Pantorrillas", "Calves", "Gemelos en prensa"),
    ABS("abs", "Abdominales", "Abs", "Plancha"),
    OBLIQUES("obl", "Oblicuos", "Obliques", "Russian twist"),
    LOWER_BACK("lowback", "Lumbar y erectores", "Lower back", "Extensión lumbar en máquina")
}

/** Matches the app's exercise/machine names. Order matters: specific cases first. */
fun musclesForExercise(name: String): List<Muscle> {
    val n = name.trim().lowercase()
    return when {
        n.contains("búlgara") || n.contains("bulgara") -> listOf(Muscle.QUAD, Muscle.GLUTES, Muscle.ADDUCTORS)
        n.contains("zancada") || n.contains("lunge") -> listOf(Muscle.QUAD, Muscle.GLUTES, Muscle.HAM)
        (n.contains("prensa") || n.contains("leg press")) && !n.contains("gemelo") && !n.contains("calf") -> listOf(Muscle.QUAD, Muscle.GLUTES)
        n.contains("hack") -> listOf(Muscle.QUAD, Muscle.GLUTES)
        n.contains("rumano") || n.contains("romanian") -> listOf(Muscle.HAM, Muscle.GLUTES, Muscle.LOWER_BACK)
        n.contains("sentadilla") || n.contains("squat") -> listOf(Muscle.QUAD, Muscle.GLUTES)
        n.contains("femoral") || n.contains("leg curl") ->
            if (n.contains("sentado") || n.contains("seated")) listOf(Muscle.HAM) else listOf(Muscle.HAM, Muscle.GLUTES)
        n.contains("extensión de cuádriceps") || n.contains("leg extension") -> listOf(Muscle.QUAD)
        n.contains("aductor") -> listOf(Muscle.ADDUCTORS)
        n.contains("abductor") -> listOf(Muscle.ABDUCTORS)
        n.contains("gemelo") || n.contains("calf") -> listOf(Muscle.CALVES)
        n.contains("peso muerto") || n.contains("deadlift") -> listOf(Muscle.HAM, Muscle.GLUTES, Muscle.LOWER_BACK)
        n.contains("hip thrust") || n.contains("puente de glúteo") -> listOf(Muscle.GLUTES, Muscle.HAM)
        n.contains("patada de glúteo") -> listOf(Muscle.GLUTES)
        n.contains("pecho") || n.contains("bench") || n.contains("pec deck") || n.contains("apertura") ||
            n.contains("cruce") || n.contains("press de banca") || n.contains("press inclinado") ||
            n.contains("press declinado") || (n.contains("press") && (n.contains("mancuerna") || n.contains("polea"))) ->
            if (n.contains("flexion") || n.contains("push-up")) listOf(Muscle.CHEST, Muscle.TRICEPS, Muscle.DELFRONT)
            else listOf(Muscle.CHEST, Muscle.TRICEPS)
        n.contains("jalón") || n.contains("jalon") || n.contains("pulldown") || n.contains("pull over") ||
            n.contains("pullover") || n.contains("remo") || n.contains("row") || n.contains("dominada") ||
            n.contains("pull-up") -> listOf(Muscle.LAT, Muscle.BICEPS)
        n.contains("encogim") || n.contains("shrug") -> listOf(Muscle.TRAP)
        n.contains("t-bar") || n.contains("tbar") -> listOf(Muscle.LAT, Muscle.TRAP, Muscle.BICEPS)
        n.contains("extensión lumbar") || n.contains("back extension") -> listOf(Muscle.LOWER_BACK, Muscle.TRAP)
        n.contains("press de hombros") || n.contains("shoulder press") -> listOf(Muscle.DELFRONT, Muscle.TRICEPS)
        n.contains("elevación lateral") || n.contains("lateral raise") -> listOf(Muscle.DELLAT)
        n.contains("elevación frontal") || n.contains("front raise") -> listOf(Muscle.DELFRONT)
        n.contains("pájaros") || n.contains("rear delt") || n.contains("face pull") -> listOf(Muscle.DELREAR, Muscle.TRAP)
        n.contains("curl") ->
            if (n.contains("martillo") || n.contains("hammer")) listOf(Muscle.BICEPS, Muscle.FOREARM)
            else if (n.contains("concentrado")) listOf(Muscle.BICEPS)
            else listOf(Muscle.BICEPS)
        n.contains("tríceps") || n.contains("triceps") || n.contains("fondos") || n.contains("dip") -> listOf(Muscle.TRICEPS)
        n.contains("plancha") || n.contains("plank") -> listOf(Muscle.ABS, Muscle.LOWER_BACK)
        n.contains("crunch") -> listOf(Muscle.ABS)
        n.contains("elevación de piernas") || n.contains("leg raise") -> listOf(Muscle.ABS, Muscle.LOWER_BACK)
        n.contains("russian twist") || n.contains("russian") -> listOf(Muscle.OBLIQUES, Muscle.ABS)
        n.contains("ab wheel") || n.contains("ab-wheel") -> listOf(Muscle.ABS, Muscle.LOWER_BACK)
        n.contains("burpee") -> listOf(Muscle.QUAD, Muscle.CHEST, Muscle.ABS, Muscle.DELFRONT)
        n.contains("cuerda") || n.contains("jump rope") -> listOf(Muscle.CALVES, Muscle.QUAD, Muscle.ABS)
        n.contains("mountain climber") -> listOf(Muscle.ABS, Muscle.QUAD, Muscle.DELLAT)
        n.contains("kettlebell swing") || n.contains("swing") -> listOf(Muscle.HAM, Muscle.GLUTES, Muscle.LOWER_BACK)
        else -> emptyList()
    }
}

fun musclesFor(machine: MachineEntity): List<Muscle> {
    val stored = machine.muscleGroups.mapNotNull { muscleByKey(it) }
    return if (stored.isNotEmpty()) stored else musclesForExercise(machine.name)
}

fun muscleByKey(key: String): Muscle? =
    Muscle.values().firstOrNull {
        it.key == key || it.es.equals(key, ignoreCase = true) || it.en.equals(key, ignoreCase = true)
    }

/**
 * Display name for a muscle bucket. The analytics layer also uses the coarse
 * "full" bucket (whole-body sessions), which must not be rendered as the bare
 * string "Full": it gets the proper "Cuerpo completo" / "Full body" label.
 */
fun muscleLabel(key: String, english: Boolean): String {
    muscleByKey(key)?.let { return if (english) it.en else it.es }
    return when (key.trim().lowercase()) {
        "full" -> if (english) "Full body" else "Cuerpo completo"
        else -> key.replaceFirstChar { it.uppercase() }
    }
}

private const val DAY_MS = 86_400_000L

private data class Acc(val volumeKg: Long, val sets: Int, val lastDate: Long)

data class MuscleVolume(
    val muscle: Muscle,
    val volumeKg: Long,
    val sets: Int,
    val lastDate: Long?
) {
    val daysSinceLast: Long?
        get() = lastDate?.let { (System.currentTimeMillis() - it) / DAY_MS }?.toLong()
}

data class HeatSnapshot(
    val windowDays: Int,
    val muscles: Map<Muscle, MuscleVolume>,
    val totalVolumeKg: Long,
    val totalSets: Int,
    val lastDate: Long?
) {
    val maxVolume: Long get() = muscles.values.maxOfOrNull { it.volumeKg } ?: 0L
    val trainedCount: Int get() = muscles.values.count { it.sets > 0 }
}

fun muscleSnapshot(
    sets: List<WorkoutSetEntity>,
    machines: Map<Long, MachineEntity>,
    windowDays: Int,
    now: Long = System.currentTimeMillis()
): HeatSnapshot {
    val safeWindow = if (windowDays > 0) windowDays else 1
    val since = now - safeWindow * DAY_MS
    val acc = HashMap<Muscle, Acc>()
    sets.forEach { set ->
        if (set.date < since) return@forEach
        val machine = machines[set.machineId] ?: return@forEach
        val volume = set.volumeKg()
        musclesFor(machine).forEach { muscle ->
            val current = acc[muscle]
            acc[muscle] = if (current == null) {
                Acc(volume, 1, set.date)
            } else {
                Acc(current.volumeKg + volume, current.sets + 1, maxOf(current.lastDate, set.date))
            }
        }
    }
    val muscles = Muscle.values().associateWith { muscle ->
        val current = acc[muscle]
        MuscleVolume(muscle, current?.volumeKg ?: 0L, current?.sets ?: 0, current?.lastDate)
    }
    return HeatSnapshot(
        windowDays = safeWindow,
        muscles = muscles,
        totalVolumeKg = muscles.values.sumOf { it.volumeKg },
        totalSets = muscles.values.sumOf { it.sets },
        lastDate = muscles.values.mapNotNull { it.lastDate }.maxOrNull()
    )
}

enum class GoalKey { GAIN, LOSE_FAT, MAINTAIN, ENDURANCE, UNKNOWN }

fun goalKey(goal: String?): GoalKey = when {
    goal == null -> GoalKey.UNKNOWN
    goal.contains("grasa", true) || goal.contains("fat", true) || goal.contains("perder", true) -> GoalKey.LOSE_FAT
    goal.contains("manten", true) || goal.contains("maintain", true) -> GoalKey.MAINTAIN
    goal.contains("resistencia", true) || goal.contains("endurance", true) || goal.contains("cardio", true) || goal == "endurance" -> GoalKey.ENDURANCE
    goal.contains("weight_loss", true) || goal.contains("lose weight", true) || goal.contains("lose fat", true) || goal.contains("cut", true) -> GoalKey.LOSE_FAT
    goal.contains("fuerza", true) || goal.contains("muscle", true) || goal.contains("masa", true) || goal == "muscle" || goal == "strength" || goal.contains("build muscle", true) -> GoalKey.GAIN
    else -> GoalKey.UNKNOWN
}

data class Recommendation(
    val muscle: Muscle,
    val volumeKg: Long,
    val sets: Int,
    val neglected: Boolean
)

/**
 * Picks up to three groups the user should train next for the current goal.
 * Ranking is relative to the busiest group in the same window, so a brand-new
 * user with one exercise still gets a hint instead of an empty list.
 */
fun recommendations(snapshot: HeatSnapshot, goal: GoalKey): List<Recommendation> {
    val trained = snapshot.muscles.values.filter { it.sets > 0 }.sortedByDescending { it.volumeKg }
    if (trained.isEmpty()) return Muscle.values().take(3).map {
        Recommendation(it, 0L, 0, neglected = false)
    }
    val peak = trained.first().volumeKg.coerceAtLeast(1L)
    val neglected = trained.filter { it.volumeKg * 4 < peak }
        .sortedBy { it.volumeKg }
        .take(3)
    return if (neglected.isEmpty()) {
        trained.takeLast(1).map { Recommendation(it.muscle, it.volumeKg, it.sets, neglected = false) }
    } else {
        neglected.map { Recommendation(it.muscle, it.volumeKg, it.sets, neglected = true) }
    }
}

fun localDateFromMillis(millis: Long, zone: ZoneId = ZoneId.systemDefault()): LocalDate =
    Instant.ofEpochMilli(millis).atZone(zone).toLocalDate()