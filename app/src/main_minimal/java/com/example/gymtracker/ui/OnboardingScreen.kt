package com.example.gymtracker.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gymtracker.ui.theme.GymAppTheme
import com.example.gymtracker.data.SyncManager
import com.example.gymtracker.database.GymTrackerDatabase
import com.example.gymtracker.entities.UserEntity
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull



/**
 * First-run plan intake and the same flow for editing an existing plan.
 *
 * New users arrive here when onboardingCompleted is false. Existing users can open
 * the same flow from Perfil with editing = true and pre-selected values.
 */
@Composable
fun OnboardingScreen(
    database: GymTrackerDatabase,
    initial: UserEntity,
    editing: Boolean = false,
        darkTheme: Boolean,
        designTheme: DesignTheme,
        onThemeChange: (Boolean) -> Unit,
    onComplete: (UserEntity) -> Unit,
    syncManager: SyncManager? = null
) {
    val scope = rememberCoroutineScope()
    val dao = remember(database) { database.userDao() }

    var step by remember { mutableIntStateOf(0) }
        var goal by remember(initial, editing) {
            mutableStateOf(if (editing) FitnessGoal.from(initial.fitnessGoal) else null)
        }
        var experience by remember(initial, editing) {
            mutableStateOf(if (editing) ExperienceLevel.fromKey(initial.experienceLevel) else null)
        }
        var days by remember(initial) { mutableStateOf(initial.daysPerWeek.coerceIn(2, 6)) }
        var minutes by remember(initial) { mutableStateOf(initial.sessionMinutes.coerceIn(20, 120)) }
        var sex by remember(initial, editing) {
            mutableStateOf(if (editing) initial.sex ?: "" else "")
        }
        var weight by remember(initial, editing) {
            mutableStateOf(if (editing) initial.weightKg?.toString().orEmpty() else "")
        }
        var height by remember(initial, editing) {
            mutableStateOf(if (editing) initial.heightCm?.toString().orEmpty() else "")
        }
        var age by remember(initial, editing) {
            mutableStateOf(if (editing) initial.age?.toString().orEmpty() else "")
        }
        var acceptHealth by remember(initial, editing) {
            mutableStateOf(if (editing) (initial.healthConsentAt ?: 0L) > 0L else false)
        }
        var saving by remember { mutableStateOf(false) }
        var error by remember { mutableStateOf<String?>(null) }

        val parsedWeight = weight.toDoubleOrNull()
        val parsedHeight = height.toIntOrNull()
        val parsedAge = age.toIntOrNull()
        val bodyError = when {
            sex.isNotBlank() && sex !in setOf("male", "female", "other") ->
                localized("Selecciona un sexo válido.")
            weight.isNotBlank() && (parsedWeight == null || parsedWeight < 30.0 || parsedWeight > 300.0) ->
                localized("El peso debe estar entre 30 y 300 kg.")
            height.isNotBlank() && (parsedHeight == null || parsedHeight < 120 || parsedHeight > 230) ->
                localized("La altura debe estar entre 120 y 230 cm.")
            age.isNotBlank() && (parsedAge == null || parsedAge < 16 || parsedAge > 120) ->
                localized("La edad debe ser de 16 a 120 años.")
            (sex.isNotBlank() || weight.isNotBlank() || height.isNotBlank() || age.isNotBlank()) && !acceptHealth ->
                localized("Acepta el consentimiento para guardar tus datos de salud.")
            else -> null
        }

        val canContinue = when (step) {
            0 -> goal != null && !saving
            1 -> sex.isNotBlank() && bodyError == null && !saving
            2 -> experience != null && !saving
            else -> goal != null && experience != null && !saving
        }

        fun finish() {
            val selectedGoal = goal ?: return
            val selectedExperience = experience ?: return
            saving = true
            error = null
            scope.launch {
                try {
                    val saveHealth = acceptHealth &&
                        (sex.isNotBlank() || weight.isNotBlank() || height.isNotBlank() || age.isNotBlank())
                    val updated = initial.copy(
                        fitnessGoal = selectedGoal.key,
                        experienceLevel = selectedExperience.key,
                        daysPerWeek = days,
                        sessionMinutes = minutes,
                        sex = if (saveHealth) sex else null,
                        weightKg = if (saveHealth) parsedWeight else null,
                        heightCm = if (saveHealth) parsedHeight else null,
                        age = if (saveHealth) parsedAge else null,
                        healthConsentAt = if (saveHealth) System.currentTimeMillis() else 0L,
                        onboardingCompleted = true
                    )
                    val saved = runCatching { dao.updateUser(updated) }.isSuccess
                    if (saved) {
                        onComplete(updated)
                        if (syncManager != null) {
                            scope.launch {
                                val result = withTimeoutOrNull(20_000L) { syncManager.pushProfile(updated.id) }
                                if (result?.error != null) {
                                    error = "Guardado en este teléfono, pero no se pudo sincronizar: ${result.error}"
                                }
                            }
                        }
                    } else {
                        error = localized("No se pudo guardar el plan. Inténtalo de nuevo.")
                    }
                } catch (e: Exception) {
                    error = "No se pudo guardar: ${e.message}"
                } finally {
                    saving = false
                }
            }
        }

    GymAppTheme(darkTheme, designTheme) {
            Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                OnboardingTopBar(
                    step = step,
                    editing = editing,
                    onThemeChange = onThemeChange,
                    onBack = { if (step > 0) step -= 1 }
                )
            },
            bottomBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (error != null) {
                        Text(
                            text = error!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    Button(
                        onClick = {
                                                    if (step == 3) finish() else step += 1
                                                },
                        enabled = canContinue,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                    ) {
                        if (saving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.5.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(localized("Guardando..."))
                        } else {
                            Text(
                                text = when {
                                                                    step == 3 && editing -> "Guardar cambios"
                                                                    step == 3 -> "Empezar a entrenar"
                                                                    else -> "Continuar"
                                                                },
                                                                fontSize = 16.sp
                                                            )
                                                        }
                                                    }
                                                    if (step == 3) {
                                                        Text(
                                                            text = "Puedes cambiar esto después desde Perfil.",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            modifier = Modifier.fillMaxWidth(),
                                                            textAlign = TextAlign.Center
                                                        )
                                                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Text(
                    text = if (editing) "EDITAR PLAN" else "ONBOARDING",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${step + 1} / 4",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = when (step) {
                                                    0 -> "Empieza por aquí"
                                                    1 -> "Un poco más"
                                                    2 -> "Otro paso"
                                                    else -> "Último paso"
                                                },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                LinearProgressIndicator(
                    progress = { (step + 1) / 4f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                )

                Box {
                    Text(
                        text = "0${step + 1}",
                        style = androidx.compose.ui.text.TextStyle(
                            fontFamily = PlanDisplayFont,
                            fontSize = 150.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.07f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .align(Alignment.TopEnd)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = when (step) {
                                                            0 -> "¿Qué quieres lograr?"
                                                            1 -> "¿Cuál es tu cuerpo?"
                                                            2 -> "¿Qué nivel tienes?"
                                                            else -> "¿Cómo vas a entrenar?"
                                                        },
                            style = androidx.compose.ui.text.TextStyle(
                                fontFamily = PlanDisplayFont,
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Black,
                                lineHeight = 38.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                        Text(
                            text = when (step) {
                                                            0 -> "Elige un objetivo. Se usa para ideas y foco, no para fijar tus cargas."
                                                            1 -> "Añade sexo, peso, altura y edad para el estimador y el mapa muscular. Necesitas 16 años o más."
                                                            2 -> "Nos ayuda a no empujarte demasiado rápido al principio."
                                                            else -> "Días y duración para sugerirte una estructura realista."
                                                        },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                AnimatedContent(
                    targetState = step,
                    transitionSpec = {
                        (fadeIn(tween(180)) + slideInVertically { it }) togetherWith
                            (fadeOut(tween(120)) + slideOutVertically { -it })
                    },
                    label = "onboarding-step"
                ) { target ->
                    when (target) {
                        0 -> GoalStep(
                                                    selected = goal,
                                                    onSelect = { goal = it }
                                                )
                                                1 -> BodyStep(
                                                    sex = sex,
                                                    onSexChange = { sex = it },
                                                    weight = weight,
                                                    onWeightChange = { weight = it },
                                                    height = height,
                                                    onHeightChange = { height = it },
                                                    age = age,
                                                    onAgeChange = { age = it },
                                                    acceptHealth = acceptHealth,
                                                    onAcceptHealthChange = { acceptHealth = it },
                                                    error = bodyError
                                                )
                                                2 -> ExperienceStep(
                                                    selected = experience,
                                                    onSelect = { experience = it }
                                                )
                                                else -> RhythmStep(
                            days = days,
                            onDaysChange = { days = it },
                            minutes = minutes,
                            onMinutesChange = { minutes = it },
                            plan = UserPlan(
                                goal = goal ?: FitnessGoal.MUSCLE,
                                experience = experience,
                                daysPerWeek = days,
                                sessionMinutes = minutes
                            )
                        )
                    }
                }

                Text(
                    text = if (editing) "Estos datos solo ajustan sugerencias y pantalla de inicio." else "Tu plan se guarda en este teléfono. Con cuenta de Google también se sincroniza el plan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun OnboardingTopBar(
    step: Int,
    editing: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(top = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (step > 0) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Atrás")
            }
        } else {
            Spacer(Modifier.size(48.dp))
        }
        Text(
            text = if (editing) "Editar" else "Completar perfil",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            TextButton(
                onClick = { onThemeChange(false) },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(localized("Claro"), style = MaterialTheme.typography.labelSmall)
            }
            TextButton(
                onClick = { onThemeChange(true) },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(localized("Oscuro"), style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun GoalStep(
    selected: FitnessGoal?,
    onSelect: (FitnessGoal) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(localized("01 · OBJETIVO"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        FitnessGoal.entries.forEachIndexed { index, goal ->
            val isSelected = goal == selected
            val container by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                label = "goal-card"
            )
            val content by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                label = "goal-content"
            )
            Card(
                onClick = { onSelect(goal) },
                colors = CardDefaults.cardColors(containerColor = container),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        border = BorderStroke(1.dp, if (isSelected) Color.Transparent else MaterialTheme.colorScheme.outlineVariant),
                        shape = RoundedCornerShape(20.dp)
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "0${index + 1}",
                        style = MaterialTheme.typography.labelSmall,
                        color = content.copy(alpha = 0.6f),
                        modifier = Modifier.width(30.dp)
                    )
                    Icon(goal.icon, contentDescription = null, tint = content, modifier = Modifier.size(26.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(goal.label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = content)
                        Text(goal.hint, style = MaterialTheme.typography.bodySmall, color = content.copy(alpha = 0.72f))
                    }
                    RadioDot(selected = isSelected, color = content)
                }
            }
        }
    }
}

@Composable
private fun ExperienceStep(
    selected: ExperienceLevel?,
    onSelect: (ExperienceLevel) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(localized("03 · EXPERIENCIA"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        ExperienceLevel.entries.forEachIndexed { index, level ->
            val isSelected = level == selected
            val container by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                label = "experience-card"
            )
            val content by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                label = "experience-content"
            )
            Card(
                onClick = { onSelect(level) },
                colors = CardDefaults.cardColors(containerColor = container),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        border = BorderStroke(1.dp, if (isSelected) Color.Transparent else MaterialTheme.colorScheme.outlineVariant),
                        shape = RoundedCornerShape(20.dp)
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "0${index + 1}",
                        style = MaterialTheme.typography.labelSmall,
                        color = content.copy(alpha = 0.6f),
                        modifier = Modifier.width(30.dp)
                    )
                    Column(Modifier.weight(1f)) {
                        Text(level.label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = content)
                        Text(level.detail, style = MaterialTheme.typography.bodySmall, color = content.copy(alpha = 0.72f))
                    }
                    RadioDot(selected = isSelected, color = content)
                }
            }
        }
    }
}

@Composable
private fun BodyStep(
    sex: String,
    onSexChange: (String) -> Unit,
    weight: String,
    onWeightChange: (String) -> Unit,
    height: String,
    onHeightChange: (String) -> Unit,
    age: String,
    onAgeChange: (String) -> Unit,
    acceptHealth: Boolean,
    onAcceptHealthChange: (Boolean) -> Unit,
    error: String?
) {
    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Text(localized("02 · TU CUERPO"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text(
            text = localized("Añade sexo, peso, altura y edad para el estimador y el mapa muscular. Necesitas 16 años o más."),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(localized("Sexo"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("male" to "Hombre", "female" to "Mujer", "other" to "Otro").forEach { (value, label) ->
                val selected = sex == value
                val container = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                val content = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .background(container, RoundedCornerShape(16.dp))
                        .border(
                            border = BorderStroke(1.dp, if (selected) Color.Transparent else MaterialTheme.colorScheme.outlineVariant),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSexChange(value) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = content)
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(localized("Peso y altura"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BodyField(
                    value = weight,
                    onValueChange = onWeightChange,
                    label = localized("Peso (kg)"),
                    modifier = Modifier.weight(1f),
                    keyboardType = KeyboardType.Decimal
                )
                BodyField(
                    value = height,
                    onValueChange = onHeightChange,
                    label = localized("Altura (cm)"),
                    modifier = Modifier.weight(1f),
                    keyboardType = KeyboardType.Number
                )
            }
            BodyField(
                value = age,
                onValueChange = onAgeChange,
                label = localized("Edad (años)"),
                keyboardType = KeyboardType.Number
            )
        }

        if (error != null) {
            Text(error!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }

        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .border(
                        width = 1.5.dp,
                        color = if (acceptHealth) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                        shape = CircleShape
                    )
                    .background(if (acceptHealth) MaterialTheme.colorScheme.primary else Color.Transparent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (acceptHealth) {
                    Text("✓", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(localized("Acepto el uso de mis datos de salud"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    text = localized("Peso, altura, edad y sexo se usan para el estimador y el mapa muscular. Solo se sincronizan con tu consentimiento y puedes retirarlo en Perfil."),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(checked = acceptHealth, onCheckedChange = onAcceptHealthChange)
        }
    }
}

@Composable
private fun BodyField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun RhythmStep(
    days: Int,
    onDaysChange: (Int) -> Unit,
    minutes: Int,
    onMinutesChange: (Int) -> Unit,
    plan: UserPlan
) {
    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Text(localized("04 · RITMO"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(localized("Días por semana"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (2..6).forEach { day ->
                    val selected = day == days
                    val container = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                    val content = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(60.dp)
                            .background(container, RoundedCornerShape(16.dp))
                            .border(
                                border = BorderStroke(1.dp, if (selected) Color.Transparent else MaterialTheme.colorScheme.outlineVariant),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onDaysChange(day) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$day",
                            style = androidx.compose.ui.text.TextStyle(
                                fontFamily = PlanDisplayFont,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Black,
                                color = content
                            )
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(localized("Duración por sesión"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(30, 45, 60, 90).forEach { value ->
                    val selected = value == minutes
                    val container = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                    val content = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(60.dp)
                            .background(container, RoundedCornerShape(16.dp))
                            .border(
                                border = BorderStroke(1.dp, if (selected) Color.Transparent else MaterialTheme.colorScheme.outlineVariant),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onMinutesChange(value) },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$value",
                                style = androidx.compose.ui.text.TextStyle(
                                    fontFamily = PlanDisplayFont,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Black,
                                    color = content
                                )
                            )
                            Text(localized("min"), style = MaterialTheme.typography.labelSmall, color = content.copy(alpha = 0.7f))
                        }
                    }
                }
            }
        }

        Text(
            text = "Así queda tu plan",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )
        Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "TU PLAN",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${days} días · ${minutes} min",
                            style = androidx.compose.ui.text.TextStyle(
                                fontFamily = PlanDisplayFont,
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                        Text(
                            text = buildString {
                                append(plan.goal.label)
                                plan.experience?.let { append(" · ${it.label}") }
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                        Text(
                            text = suggestedSplit(days),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = planFocus(plan),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f)
                        )
                        Text(
                            text = planExperienceNote(plan.experience),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
    }
}

@Composable
private fun RadioDot(selected: Boolean, color: Color) {
    Box(
        modifier = Modifier
            .size(24.dp)
            .border(
                width = 1.6.dp,
                color = if (selected) color else color.copy(alpha = 0.35f),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(color, CircleShape)
            )
        }
    }
}