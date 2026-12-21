package com.example.gymtracker.ui

/**
 * Built-in routines are app content, not database rows. Hiding one is a
 * preference so the routine stays gone after a restart or a sync; restoring is
 * just clearing the hidden-id set.
 */
data class BuiltInRoutine(
    val id: String,
    val name: String,
    val exercises: List<String>
)

object RoutineCatalog {
    val presets: List<BuiltInRoutine> = listOf(
        BuiltInRoutine("torso-completo", "Torso completo", listOf("Press de banca", "Jalón al pecho", "Press de hombros")),
        BuiltInRoutine("piernas-gluteos", "Piernas y glúteos", listOf("Sentadilla con barra", "Prensa de piernas", "Hip thrust")),
        BuiltInRoutine("espalda-brazos", "Espalda y brazos", listOf("Peso muerto", "Jalón al pecho", "Curl de bíceps")),
        BuiltInRoutine("empuje", "Empuje: pecho, hombros y tríceps", listOf("Press de banca inclinado", "Elevaciones laterales", "Press francés")),
        BuiltInRoutine("jalar", "Jalar: espalda y bíceps", listOf("Dominadas", "Remo sentado", "Curl con barra")),
        BuiltInRoutine("piernas-completo", "Piernas completo", listOf("Sentadilla búlgara", "Peso muerto rumano", "Elevación de gemelos"))
    )

    fun visible(hiddenIds: Set<String>): List<BuiltInRoutine> =
        presets.filter { it.id !in hiddenIds }

    fun hide(hiddenIds: Set<String>, routine: BuiltInRoutine): Set<String> =
        hiddenIds + routine.id

    fun restoreAll(): Set<String> = emptySet()
}