package com.example.gymtracker.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gymtracker.R
import com.example.gymtracker.entities.UserEntity

enum class FitnessGoal(val key: String, val label: String, val hint: String, val icon: ImageVector) {
    MUSCLE("muscle", "Ganar músculo", "Fuerza y tamaño", Icons.Filled.FitnessCenter),
    FAT_LOSS("fat_loss", "Perder grasa", "Quemar y definir", Icons.Filled.LocalFireDepartment),
    MAINTAIN("maintain", "Mantener", "Consistencia", Icons.Filled.Balance),
    ENDURANCE("endurance", "Resistencia", "Cardio y fuerza", Icons.Filled.DirectionsRun);

    companion object {
        private val aliases = mapOf(
            "build muscle" to MUSCLE,
            "aumentar músculo" to MUSCLE,
            "aumentar fuerza" to MUSCLE,
            "hipertrofia" to MUSCLE,
            "lose fat" to FAT_LOSS,
            "perder grasa" to FAT_LOSS,
            "cut" to FAT_LOSS,
            "maintain" to MAINTAIN,
            "mantener" to MAINTAIN,
            "endurance" to ENDURANCE,
            "resistencia" to ENDURANCE
        )

        fun from(value: String?): FitnessGoal {
            if (value.isNullOrBlank()) return MUSCLE
            val normalized = value.trim().lowercase()
            return entries.firstOrNull { it.key == normalized || it.label.lowercase() == normalized }
                ?: aliases[normalized]
                ?: MUSCLE
        }
    }
}

enum class ExperienceLevel(val key: String, val label: String, val detail: String) {
    BEGINNER("beginner", "Principiante", "0-6 meses"),
    INTERMEDIATE("intermediate", "Intermedio", "6 meses - 2 años"),
    ADVANCED("advanced", "Avanzado", "2 años o más");

    companion object {
        fun fromKey(value: String?): ExperienceLevel? =
            entries.firstOrNull { it.key == value }

        fun from(value: String?): ExperienceLevel = fromKey(value) ?: INTERMEDIATE
    }
}

data class UserPlan(
    val goal: FitnessGoal,
    val experience: ExperienceLevel?,
    val daysPerWeek: Int,
    val sessionMinutes: Int
) {
    companion object {
        fun from(user: UserEntity?): UserPlan {
            if (user == null) return UserPlan(FitnessGoal.MUSCLE, null, 3, 60)
            return UserPlan(
                goal = FitnessGoal.from(user.fitnessGoal),
                experience = ExperienceLevel.fromKey(user.experienceLevel),
                daysPerWeek = user.daysPerWeek.coerceIn(2, 6),
                sessionMinutes = user.sessionMinutes.coerceIn(20, 120)
            )
        }
    }
}

fun suggestedSplit(days: Int): String = when (days) {
    2 -> "Full body · 2 días"
    3 -> "Torso / Pierna / Full body"
    4 -> "Push / Pull / Legs / Full body"
    5 -> "Push / Pull / Legs / Push / Pull"
    else -> "Push / Pull / Legs / Push / Pull / Legs"
}

fun planFocus(plan: UserPlan): String = when (plan.goal) {
    FitnessGoal.MUSCLE -> "Progresa con peso o repeticiones cuando completes todas las series en rango."
    FitnessGoal.FAT_LOSS -> "La fuerza mantiene músculo; el déficit y el cardio hacen el resto."
    FitnessGoal.MAINTAIN -> "Mantén loads y constancia; revisa el plan cada 6-8 semanas."
    FitnessGoal.ENDURANCE -> "Más repeticiones y descansos cortos; añade cardio fuera de pesas."
}

fun planExperienceNote(experience: ExperienceLevel?): String = when (experience) {
    ExperienceLevel.BEGINNER -> "Empieza con 2 series por ejercicio y sube de a poco."
    ExperienceLevel.ADVANCED -> "Puedes usar volumen más alto y más variaciones."
    else -> "Equilibra volumen y recuperación; registra cada serie."
}

val PlanDisplayFont = FontFamily(Font(R.font.anton))

@Composable
fun PlanOverviewCard(
    plan: UserPlan,
    modifier: Modifier = Modifier,
    onEdit: (() -> Unit)? = null
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                                    text = localized("TU PLAN"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.weight(1f))
                                if (onEdit != null) {
                                    TextButton(onClick = onEdit) { Text(localized("Editar")) }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = localized("%s días · %s min", plan.daysPerWeek, plan.sessionMinutes),
                                style = TextStyle(
                                    fontFamily = PlanDisplayFont,
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = buildString {
                                    append(localized(plan.goal.label))
                                    plan.experience?.let { append(" · "); append(localized(it.label)) }
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = localized(suggestedSplit(plan.daysPerWeek)),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = localized(planFocus(plan)),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = localized(planExperienceNote(plan.experience)),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
        }
    }
}