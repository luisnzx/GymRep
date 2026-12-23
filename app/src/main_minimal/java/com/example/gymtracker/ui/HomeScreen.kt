package com.example.gymtracker.ui



import com.example.gymtracker.ui.theme.GymAppTheme

import com.example.gymtracker.ui.theme.RepDisplayFont

import com.example.gymtracker.ui.theme.RepTextFont

import com.example.gymtracker.ui.theme.RepMonoFont
import com.example.gymtracker.LegalUrls.DELETE_ACCOUNT_URL
import com.example.gymtracker.LegalUrls.PRIVACY_POLICY_URL
import com.example.gymtracker.LegalUrls.TERMS_URL
import com.example.gymtracker.licenses.LicenseCatalog



import coil.compose.AsyncImage

import androidx.compose.runtime.produceState

import kotlinx.coroutines.Dispatchers

import kotlinx.coroutines.withContext

import java.io.File



import android.content.Intent

import android.content.Context

import android.graphics.Bitmap

import android.graphics.Canvas

import android.net.Uri

import androidx.compose.foundation.Image

import androidx.compose.foundation.background

import androidx.compose.foundation.border

import androidx.compose.foundation.clickable

import androidx.compose.foundation.layout.Arrangement

import androidx.compose.foundation.layout.Box

import androidx.compose.foundation.layout.BoxWithConstraints

import androidx.compose.foundation.layout.ExperimentalLayoutApi

import androidx.compose.foundation.layout.FlowRow

import androidx.compose.foundation.layout.Column

import androidx.compose.foundation.layout.PaddingValues

import androidx.compose.foundation.layout.Row

import androidx.compose.foundation.layout.RowScope

import androidx.compose.foundation.layout.Spacer

import androidx.compose.foundation.layout.fillMaxSize

import androidx.compose.foundation.layout.fillMaxWidth

import androidx.compose.foundation.layout.height

import androidx.compose.foundation.layout.heightIn

import androidx.compose.foundation.layout.navigationBarsPadding

import androidx.compose.foundation.layout.padding

import androidx.compose.foundation.layout.size

import androidx.compose.foundation.layout.width

import androidx.compose.foundation.layout.systemBarsPadding

import androidx.compose.foundation.rememberScrollState

import androidx.compose.foundation.verticalScroll

import androidx.compose.foundation.lazy.LazyColumn

import androidx.compose.foundation.lazy.LazyRow

import androidx.compose.foundation.lazy.items

import androidx.compose.foundation.lazy.itemsIndexed

import androidx.compose.foundation.shape.CircleShape

import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.foundation.text.BasicTextField

import androidx.compose.foundation.text.KeyboardOptions

import androidx.compose.ui.graphics.Brush

import androidx.compose.material.icons.Icons

import androidx.compose.material.icons.filled.BarChart

import androidx.compose.material.icons.filled.CalendarMonth

import androidx.compose.material.icons.filled.FitnessCenter

import androidx.compose.material.icons.filled.Home

import androidx.compose.material.icons.filled.EmojiEvents

import androidx.compose.material.icons.filled.Edit

import androidx.compose.material.icons.filled.Person

import androidx.compose.material.icons.filled.PlayArrow

import androidx.compose.material.icons.filled.Mic

import androidx.compose.material.icons.filled.Timer

import androidx.compose.material3.AlertDialog

import androidx.compose.material3.BottomSheetDefaults

import androidx.compose.material3.Button

import androidx.compose.material3.ButtonDefaults

import androidx.compose.material3.Card

import androidx.compose.material3.CardDefaults

import androidx.compose.material3.CircularProgressIndicator

import androidx.compose.material3.FilterChip

import androidx.compose.material3.FilterChipDefaults

import androidx.compose.material3.FilledTonalButton

import androidx.compose.material3.HorizontalDivider

import androidx.compose.material3.Icon

import androidx.compose.material3.IconButton

import androidx.compose.material3.ExperimentalMaterial3Api

import androidx.compose.material3.ModalBottomSheet

import androidx.compose.material3.LinearProgressIndicator

import androidx.compose.material3.MaterialTheme

import androidx.compose.material3.NavigationBar

import androidx.compose.material3.NavigationBarItem

import androidx.compose.material3.NavigationBarItemDefaults

import androidx.compose.material3.Scaffold

import androidx.compose.material3.Surface

import androidx.compose.material3.Switch

import androidx.compose.material3.Text

import androidx.compose.material3.TextButton

import androidx.core.content.ContextCompat

import androidx.compose.material3.Typography

import androidx.compose.material3.rememberModalBottomSheetState

import androidx.compose.material.icons.filled.Add

import androidx.compose.material.icons.filled.Check

import androidx.compose.material.icons.filled.Close

import androidx.compose.material.icons.filled.FitnessCenter

import androidx.compose.material.icons.filled.Info

import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft

import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight

import androidx.compose.material3.ColorScheme

import androidx.compose.animation.AnimatedVisibility

import androidx.compose.animation.expandVertically

import androidx.compose.animation.fadeIn

import androidx.compose.animation.fadeOut

import androidx.compose.animation.shrinkVertically

import androidx.compose.foundation.BorderStroke

import androidx.compose.material.icons.filled.KeyboardArrowDown

import androidx.compose.ui.draw.rotate

import androidx.compose.material.icons.filled.Remove

import androidx.compose.material.icons.filled.MoreVert

import androidx.compose.material3.DropdownMenu

import androidx.compose.material3.DropdownMenuItem

import androidx.compose.runtime.Composable

import androidx.compose.runtime.CompositionLocalProvider

import androidx.compose.runtime.LaunchedEffect

import androidx.compose.runtime.getValue

import androidx.compose.runtime.livedata.observeAsState

import androidx.compose.runtime.mutableIntStateOf

import androidx.compose.runtime.mutableStateOf

import androidx.compose.runtime.mutableLongStateOf

import androidx.compose.runtime.produceState

import androidx.compose.runtime.remember

import androidx.compose.runtime.rememberCoroutineScope

import androidx.compose.runtime.setValue

import androidx.compose.ui.Alignment

import androidx.compose.ui.Modifier

import androidx.compose.ui.draw.clip

import androidx.compose.ui.focus.onFocusChanged

import androidx.compose.ui.graphics.Color

import androidx.compose.ui.layout.ContentScale

import androidx.compose.ui.platform.LocalContext

import androidx.compose.ui.res.painterResource

import androidx.compose.ui.text.font.Font

import androidx.compose.ui.text.font.FontFamily

import androidx.compose.ui.text.font.FontWeight

import androidx.compose.ui.text.input.ImeAction

import androidx.compose.ui.text.input.KeyboardType

import androidx.compose.ui.text.style.TextAlign

import androidx.compose.ui.text.style.TextOverflow

import androidx.compose.ui.text.TextStyle

import androidx.compose.ui.unit.dp

import androidx.compose.ui.unit.sp

import com.example.gymtracker.R

import com.example.gymtracker.RestTimerService

import com.example.gymtracker.data.SyncManager

import com.example.gymtracker.data.HealthConnectManager

import com.example.gymtracker.data.HealthState

import com.example.gymtracker.data.HealthMath

import com.example.gymtracker.data.DaySteps

import com.example.gymtracker.data.StepsMath

import com.example.gymtracker.data.SyncState

import com.example.gymtracker.data.runSync

import com.example.gymtracker.voice.ParsedSet

import com.example.gymtracker.voice.VoiceLogDialog

import com.example.gymtracker.database.GymTrackerDatabase

import com.example.gymtracker.entities.MachineEntity

import com.example.gymtracker.entities.SetType

import com.example.gymtracker.entities.UserEntity

import com.example.gymtracker.entities.WorkoutSetEntity

import com.example.gymtracker.entities.isWarmup

import com.example.gymtracker.entities.totalReps

import com.example.gymtracker.entities.parseRepsPerSet

import com.example.gymtracker.entities.volumeKg

import androidx.activity.compose.rememberLauncherForActivityResult

import androidx.activity.result.contract.ActivityResultContracts

import androidx.health.connect.client.PermissionController

import java.io.InputStream

import java.io.OutputStream

import com.google.firebase.auth.FirebaseAuth

import kotlinx.coroutines.launch

import kotlinx.coroutines.withTimeout

import kotlinx.coroutines.withTimeoutOrNull

import java.text.SimpleDateFormat

import java.text.NumberFormat

import java.time.Instant

import java.time.LocalDate

import java.time.ZoneId

import java.time.format.DateTimeFormatter

import java.util.Base64

import java.util.Calendar

import java.util.Date

import java.util.Locale

import java.util.UUID



internal data class ExerciseSeed(val name: String, val category: String, val drawable: Int, val description: String)



internal val exerciseSeeds = listOf(

    ExerciseSeed("Sentadilla con barra", "Piernas", R.drawable.squat, "Piernas y glúteos"),

    ExerciseSeed("Sentadilla búlgara", "Piernas", R.drawable.bulgarian_split_squat, "Cuádriceps y estabilidad"),

    ExerciseSeed("Zancadas", "Piernas", R.drawable.dumbbell_lunge, "Piernas y glúteos"),

    ExerciseSeed("Prensa de piernas", "Piernas", R.drawable.leg_press, "Cuádriceps y glúteos"),

    ExerciseSeed("Hack squat en máquina", "Piernas", R.drawable.hack_squat_machine, "Máquina · cuádriceps y glúteos"),

    ExerciseSeed("Sentadilla en Smith", "Piernas", R.drawable.smith_machine_squat, "Máquina Smith · cuádriceps y glúteos"),

    ExerciseSeed("Curl femoral", "Piernas", R.drawable.leg_curl, "Isquios y glúteos"),

    ExerciseSeed("Curl femoral sentado", "Piernas", R.drawable.seated_leg_curl, "Máquina · isquiotibiales"),

    ExerciseSeed("Extensión de cuádriceps", "Piernas", R.drawable.machine_leg_extension, "Máquina · cuádriceps"),

    ExerciseSeed("Aductores en máquina", "Piernas", R.drawable.machine_adductor, "Máquina · cara interna del muslo"),

    ExerciseSeed("Abductores en máquina", "Piernas", R.drawable.machine_abductor, "Máquina · glúteo medio"),

    ExerciseSeed("Gemelos en prensa", "Piernas", R.drawable.machine_standing_calf, "Máquina de prensa · pantorrillas"),

    ExerciseSeed("Gemelos sentado con mancuerna", "Piernas", R.drawable.seated_calf_raise, "Mancuerna · sóleo y pantorrillas"),

    ExerciseSeed("Peso muerto", "Espalda", R.drawable.deadlift, "Espalda baja y femoral"),

    ExerciseSeed("Peso muerto rumano", "Espalda", R.drawable.romanian_deadlift, "Isquios y glúteos"),

    ExerciseSeed("Hip thrust", "Glúteos", R.drawable.hip_thrust, "Glúteos e isquios"),

    ExerciseSeed("Puente de glúteos", "Glúteos", R.drawable.glute_bridge, "Glúteos"),

    ExerciseSeed("Patada de glúteo", "Glúteos", R.drawable.glute_kickback, "Glúteo máximo"),

    ExerciseSeed("Press de banca", "Pecho", R.drawable.bench_press, "Pecho y tríceps"),

    ExerciseSeed("Press de pecho en máquina", "Pecho", R.drawable.machine_chest_press, "Máquina · pecho y tríceps"),

    ExerciseSeed("Press inclinado en máquina", "Pecho", R.drawable.machine_incline_press, "Máquina · pecho superior"),

    ExerciseSeed("Pec deck", "Pecho", R.drawable.machine_pec_deck, "Máquina · aislamiento de pecho"),

    ExerciseSeed("Press declinado en máquina", "Pecho", R.drawable.machine_decline_press, "Máquina · pecho inferior"),

    ExerciseSeed("Press de banca inclinado", "Pecho", R.drawable.incline_bench_press, "Pecho superior"),

    ExerciseSeed("Press con mancuernas", "Pecho", R.drawable.dumbbell_bench_press, "Pecho completo"),

    ExerciseSeed("Aperturas con mancuernas", "Pecho", R.drawable.dumbbell_fly, "Pectoral"),

    ExerciseSeed("Cruce de poleas", "Pecho", R.drawable.cable_crossover, "Pectoral completo"),

    ExerciseSeed("Flexiones", "Pecho", R.drawable.push_ups, "Pecho, hombros y tríceps"),

    ExerciseSeed("Jalón al pecho", "Espalda", R.drawable.lat_pulldown, "Dorsales y bíceps"),

    ExerciseSeed("Jalón agarre neutro", "Espalda", R.drawable.machine_neutral_pulldown, "Polea · dorsales y bíceps"),

    ExerciseSeed("Remo con mancuernas y pecho apoyado", "Espalda", R.drawable.dumbbell_row, "Mancuernas y banco · espalda media"),

    ExerciseSeed("Remo T en máquina", "Espalda", R.drawable.machine_tbar_row, "Máquina · dorsales y trapecio"),

    ExerciseSeed("Remo bajo en polea", "Espalda", R.drawable.machine_cable_row, "Polea · espalda media"),

    ExerciseSeed("Jalón supino en polea", "Espalda", R.drawable.machine_reverse_pulldown, "Polea · dorsales y bíceps"),

    ExerciseSeed("Pullover en máquina", "Espalda", R.drawable.machine_pullover, "Máquina · dorsales"),

    ExerciseSeed("Extensión lumbar en máquina", "Espalda", R.drawable.machine_back_extension, "Máquina · zona lumbar"),

    ExerciseSeed("Remo con barra", "Espalda", R.drawable.barbell_row, "Espalda media"),

    ExerciseSeed("Remo sentado", "Espalda", R.drawable.seated_row, "Espalda baja y dorsal"),

    ExerciseSeed("Dominadas", "Espalda", R.drawable.pull_ups, "Dorsales y bíceps"),

    ExerciseSeed("Pull over", "Espalda", R.drawable.cable_pullover, "Dorsales"),

    ExerciseSeed("Encogimientos", "Espalda", R.drawable.shrugs, "Trapecios"),

    ExerciseSeed("Press de hombros", "Hombros", R.drawable.shoulder_press, "Hombros y tríceps"),

    ExerciseSeed("Elevaciones laterales", "Hombros", R.drawable.lateral_raises, "Hombro lateral"),

    ExerciseSeed("Elevaciones frontales", "Hombros", R.drawable.front_raises, "Hombro anterior"),

    ExerciseSeed("Pájaros", "Hombros", R.drawable.rear_delt_fly, "Hombro posterior"),

    ExerciseSeed("Face pull", "Hombros", R.drawable.face_pull, "Hombro posterior y trapecio"),

    ExerciseSeed("Curl de bíceps", "Brazos", R.drawable.bicep_curl, "Bíceps"),

    ExerciseSeed("Curl martillo", "Brazos", R.drawable.hammer_curl, "Bíceps y antebrazo"),

    ExerciseSeed("Curl concentrado", "Brazos", R.drawable.concentrated_curl, "Pico del bíceps"),

    ExerciseSeed("Curl con barra", "Brazos", R.drawable.barbell_curl, "Bíceps completo"),

    ExerciseSeed("Extensión de tríceps", "Brazos", R.drawable.tricep_pushdown, "Tríceps"),

    ExerciseSeed("Fondos", "Brazos", R.drawable.triceps_dips, "Tríceps y pecho"),

    ExerciseSeed("Press francés", "Brazos", R.drawable.overhead_triceps_extension, "Tríceps largo"),

    ExerciseSeed("Patada de tríceps", "Brazos", R.drawable.triceps_kickback, "Tríceps"),

    ExerciseSeed("Plancha", "Core", R.drawable.plank, "Abdominales y estabilidad"),

    ExerciseSeed("Crunch", "Core", R.drawable.crunch, "Abdominal superior"),

    ExerciseSeed("Elevación de piernas", "Core", R.drawable.leg_raise, "Abdominal inferior"),

    ExerciseSeed("Russian twist", "Core", R.drawable.russian_twist, "Oblicuos"),

    ExerciseSeed("Ab wheel", "Core", R.drawable.ab_wheel, "Core completo"),

    ExerciseSeed("Burpees", "Cardio", R.drawable.burpees, "Cuerpo completo"),

    ExerciseSeed("Saltar a la cuerda", "Cardio", R.drawable.jump_rope, "Resistencia cardiovascular"),

    ExerciseSeed("Mountain climbers", "Cardio", R.drawable.mountain_climbers, "Core y cardiovascular"),

    ExerciseSeed("Kettlebell swing", "Cardio", R.drawable.kettlebell_swing, "Cadena posterior y cardio"),

)

private val quickStartRoutine = "Torso completo" to listOf("Press de banca", "Jalón al pecho", "Press de hombros")



@Composable

private fun TonalButton(

    onClick: () -> Unit,

    modifier: Modifier = Modifier,

    enabled: Boolean = true,

    content: @Composable RowScope.() -> Unit

) {

    Button(

        onClick = onClick,

        modifier = modifier,

        enabled = enabled,

        colors = ButtonDefaults.buttonColors(

            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,

            contentColor = MaterialTheme.colorScheme.onSurface

        ),

        content = content

    )

}



@Composable

private fun TonalInput(

    value: String,

    onValueChange: (String) -> Unit,

    label: String,

    modifier: Modifier = Modifier,

    singleLine: Boolean = true,

    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,

    enabled: Boolean = true,

    containerColor: Color? = null

) {

    val colorScheme = MaterialTheme.colorScheme

    Column(

        modifier = modifier

            .fillMaxWidth()

            .clip(RoundedCornerShape(16.dp))

            .background(containerColor ?: colorScheme.surfaceContainer)

            .padding(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 10.dp)

    ) {

        Text(

            text = label,

            style = MaterialTheme.typography.labelMedium,

            color = colorScheme.onSurfaceVariant

        )

        BasicTextField(

            value = value,

            onValueChange = onValueChange,

            singleLine = singleLine,

            enabled = enabled,

            textStyle = MaterialTheme.typography.bodyLarge.copy(color = colorScheme.onSurface),

            keyboardOptions = keyboardOptions,

            modifier = Modifier.fillMaxWidth(),

            decorationBox = { inner ->

                Box(

                    modifier = Modifier.fillMaxWidth().height(34.dp),

                    contentAlignment = Alignment.CenterStart

                ) {

                    inner()

                }

            }

        )

    }

}



private fun localizedPlateSummary(summary: String, english: Boolean): String =

    if (english) summary.replace(" por lado", " per side") else summary



/** Singular/plural for set counts, so "1 series" never renders in Spanish. */

private fun setsText(count: Int): String =

    if (count == 1) localized("1 serie") else localized("%s series", count.toString())



@Composable

private fun PillChip(

    label: String,

    selected: Boolean,

    onClick: () -> Unit,

    modifier: Modifier = Modifier

    ) {

        FilterChip(

        selected = selected,

        onClick = onClick,

label = { Text(label, maxLines = 1, softWrap = false) },

        shape = RoundedCornerShape(LocalLayoutConfig.current.buttonRadius),

        colors = FilterChipDefaults.filterChipColors(

            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,

            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,

            selectedContainerColor = MaterialTheme.colorScheme.primary,

            selectedLabelColor = MaterialTheme.colorScheme.onPrimary

        ),

        border = null,

        modifier = modifier

    )

}



@Composable

private fun ExerciseSelectRow(

    exercise: ExerciseSeed,

    checked: Boolean,

    onToggle: () -> Unit,

    modifier: Modifier = Modifier

) {

    val scheme = MaterialTheme.colorScheme

    Surface(

        modifier = modifier.fillMaxWidth().clickable(onClick = onToggle),

        shape = RoundedCornerShape(14.dp),

        color = if (checked) scheme.primaryContainer else scheme.surfaceContainerHighest,

        tonalElevation = 0.dp

    ) {

        Row(

            modifier = Modifier.padding(8.dp),

            verticalAlignment = Alignment.CenterVertically,

            horizontalArrangement = Arrangement.spacedBy(10.dp)

        ) {

            Image(

                painterResource(exercise.drawable),

                contentDescription = localized(exercise.name),

                modifier = Modifier.size(52.dp).clip(RoundedCornerShape(10.dp)),

                contentScale = ContentScale.Crop

            )

            Column(Modifier.weight(1f)) {

                Text(

                    text = localized(exercise.name),

                    style = MaterialTheme.typography.titleSmall,

                    fontWeight = FontWeight.SemiBold,

                    color = if (checked) scheme.onPrimaryContainer else scheme.onSurface

                )

                Text(

                    text = localized(exercise.description),

                    style = MaterialTheme.typography.bodySmall,

                    fontWeight = FontWeight.Normal,

                    color = if (checked) scheme.onPrimaryContainer.copy(alpha = 0.82f) else scheme.onSurfaceVariant,

                    maxLines = 2,

                    overflow = TextOverflow.Ellipsis

                )

            }

            Box(

                modifier = Modifier

                    .size(24.dp)

                    .clip(CircleShape)

                    .background(if (checked) scheme.primary else Color.Transparent)

                    .border(

                        width = 1.5.dp,

                        color = if (checked) scheme.primary else scheme.outlineVariant,

                        shape = CircleShape

                    ),

                contentAlignment = Alignment.Center

            ) {

                if (checked) {

                    Icon(

                        imageVector = Icons.Default.Check,

                        contentDescription = null,

                        tint = scheme.onPrimary,

                        modifier = Modifier.size(16.dp)

                    )

                }

            }

        }

    }

}



@Composable

private fun VoiceEntryCard(

    onVoice: () -> Unit,

    onVideo: () -> Unit,

    showVideo: Boolean,

    videoLabel: String = "",

    modifier: Modifier = Modifier

) {

    val scheme = MaterialTheme.colorScheme

    Surface(

        modifier = modifier.fillMaxWidth(),

        shape = RoundedCornerShape(16.dp),

        color = scheme.surfaceContainerHighest,

        tonalElevation = 0.dp

    ) {

        Row(

            modifier = Modifier.padding(12.dp),

            verticalAlignment = Alignment.CenterVertically,

            horizontalArrangement = Arrangement.spacedBy(12.dp)

        ) {

            Surface(

                            modifier = Modifier

                                .size(48.dp)

                                .clickable(onClick = onVoice),

                            shape = CircleShape,

                            color = scheme.primaryContainer

                        ) {

                            Box(

                                modifier = Modifier.fillMaxSize().padding(4.dp),

                                contentAlignment = Alignment.Center

                            ) {

                                Icon(

                                    imageVector = Icons.Default.Mic,

                                    contentDescription = localized("Entrenar por voz"),

                                    tint = scheme.primary,

                                    modifier = Modifier.size(22.dp)

                                )

                            }

                        }

                        Column(Modifier.weight(1f)) {

                            Text(

                                text = localized("Entrenar por voz"),

                                style = MaterialTheme.typography.titleSmall,

                                fontWeight = FontWeight.SemiBold,

                                color = scheme.onSurface

                            )

                            Text(

                                text = localized("Di el ejercicio, peso, reps y series"),

                                style = MaterialTheme.typography.bodySmall,

                                color = scheme.onSurfaceVariant

                            )

                        }

                        if (showVideo) {

                            IconButton(onClick = onVideo) {

                                Icon(

                                    imageVector = Icons.Default.PlayArrow,

                                    contentDescription = localized("Ver video: %s", videoLabel),

                                    tint = scheme.primary

                                )

                            }

                        }

        }

    }

}



@Composable

private fun ExerciseRow(

    exercise: ExerciseSeed,

    onClick: () -> Unit,

    onPlayVideo: (String) -> Unit,

    modifier: Modifier = Modifier

) {

    val colorScheme = MaterialTheme.colorScheme

    Card(

        modifier = modifier.fillMaxWidth().clickable(onClick = onClick),

        shape = RoundedCornerShape(16.dp),

        colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceContainer),

        border = null

    ) {

        Row(

            modifier = Modifier.padding(12.dp),

            verticalAlignment = Alignment.CenterVertically

        ) {

            Image(

                painterResource(exercise.drawable),

                contentDescription = localized(exercise.name),

                modifier = Modifier.size(64.dp).clip(RoundedCornerShape(14.dp)),

                contentScale = ContentScale.Crop

            )

            Spacer(Modifier.width(12.dp))

            Column(Modifier.weight(1f)) {

                Text(

                    text = localized(exercise.name),

                    style = MaterialTheme.typography.titleMedium,

                    fontWeight = FontWeight.SemiBold,

                    color = colorScheme.onSurface,

                    maxLines = 1,

                    overflow = TextOverflow.Ellipsis

                )

                Spacer(Modifier.height(2.dp))

                Text(

                    text = localized(exercise.category),

                    style = MaterialTheme.typography.bodySmall,

                    color = colorScheme.onSurfaceVariant,

                    maxLines = 1,

                    overflow = TextOverflow.Ellipsis

                )

            }

            if (exerciseVideos.containsKey(exercise.name)) {

                IconButton(onClick = { onPlayVideo(exercise.name) }) {

                    Icon(

                        Icons.Default.PlayArrow,

                        contentDescription = localized("Ver video: %s", exercise.name),

                        tint = colorScheme.primary

                    )

                }

            }

        }

    }

}



@Composable

private fun RoutineCard(

    routine: Pair<String, List<String>>,

    onView: () -> Unit,

    onStart: () -> Unit,

    onDelete: (() -> Unit)? = null

) {

    val colorScheme = MaterialTheme.colorScheme

    val config = LocalLayoutConfig.current

    val buttonShape = RoundedCornerShape(config.buttonRadius.value.dp)

    val showImages = config.routineCards == RoutineCardStyle.THUMBNAILS

    var menuOpen by remember { mutableStateOf(false) }



    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {

        Row(verticalAlignment = Alignment.CenterVertically) {

            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {

                Text(

                    text = localized(routine.first),

                    style = MaterialTheme.typography.titleLarge,

                    fontWeight = FontWeight.SemiBold,

                    color = colorScheme.onSurface

                )

                Text(

                    text = localized("%s ejercicios · %s series", routine.second.size, routine.second.size * 3),

                    style = MaterialTheme.typography.bodySmall,

                    fontWeight = FontWeight.Normal,

                    color = colorScheme.onSurfaceVariant

                )

            }

            if (onDelete != null) {

                Box {

                    IconButton(onClick = { menuOpen = true }) {

                        Icon(Icons.Default.MoreVert, contentDescription = localized("Más opciones"))

                    }

                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {

                        DropdownMenuItem(

                            text = { Text(localized("Eliminar rutina")) },

                            onClick = {

                                menuOpen = false

                                onDelete()

                            }

                        )

                    }

                }

            }

        }

        if (showImages) {

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                items(routine.second, key = { exerciseName -> exerciseName }, contentType = { "routineExercise" }) { exerciseName ->

                    val exercise = exerciseSeeds.firstOrNull { it.name == exerciseName }

                    if (exercise != null) {

                        Image(

                            painterResource(exercise.drawable),

                            contentDescription = localized(exercise.name),

                            modifier = Modifier.size(64.dp).clip(RoundedCornerShape(14.dp)),

                            contentScale = ContentScale.Crop

                        )

                    }

                }

            }

        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {

            routine.second.forEach { exerciseName ->

                Text(

                    text = localized(exerciseName),

                    style = MaterialTheme.typography.bodyMedium,

                    fontWeight = FontWeight.Normal,

                    color = colorScheme.onSurface

                )

            }

        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {

            Button(onClick = onView, modifier = Modifier.weight(1f), shape = buttonShape) {

                Text(localized("Ver rutina"))

            }

            Button(onClick = onStart, modifier = Modifier.weight(1f), shape = buttonShape) {

                Text(localized("Empezar"))

            }

        }

    }

}



@Composable

private fun navContentColor(selected: Boolean): Color =

    if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant



@Composable

fun HomeScreen(

    database: GymTrackerDatabase,

    userId: Long,

    onLogout: () -> Unit,

    onDeleteAccount: () -> Unit

) {

    val context = LocalContext.current

    val prefs = remember { context.getSharedPreferences("gym_tracker", Context.MODE_PRIVATE) }

        val syncManager = remember(database, prefs) { SyncManager(database, prefs) }

        var designTheme by remember { mutableStateOf(DesignTheme.fromPref(prefs.getString("design_theme", null))) }

                var darkTheme by remember { mutableStateOf(prefs.getBoolean("dark_theme", true)) }

        var appLanguage by remember { mutableStateOf(readAppLanguage(prefs)) }

        LaunchedEffect(appLanguage) { AppLanguageState.english = appLanguage == AppLanguage.ENGLISH }

        var tab by remember { mutableIntStateOf(0) }

    var layoutConfig by remember { mutableStateOf(LayoutConfig.load(prefs)) }

    var showPlanEditor by remember { mutableStateOf(false) }

        var profileVersion by remember { mutableIntStateOf(0) }

        val currentUser by produceState<UserEntity?>(initialValue = null, database, userId, profileVersion) {

            value = database.userDao().getUserById(userId)

        }

    val userName = currentUser?.name?.takeIf { it.isNotBlank() } ?: "Tú"



    LaunchedEffect(userId) {

        if (syncManager.isAvailable()) {

            syncManager.syncAll(userId, includeProfile = false)

        }

    }



    GymAppTheme(darkTheme, designTheme) {

        CompositionLocalProvider(LocalAppLanguage provides appLanguage) {

            if (showPlanEditor && currentUser != null) {

                OnboardingScreen(

                    database = database,

                    initial = currentUser!!,

                                        editing = true,

                                        darkTheme = darkTheme,

                                        designTheme = designTheme,

                                        onThemeChange = { enabled ->

                        prefs.edit().putBoolean("dark_theme", enabled).apply()

                        darkTheme = enabled

                    },

                    onComplete = {

                        profileVersion += 1

                        showPlanEditor = false

                    },

                    syncManager = syncManager

                )

            } else {

                val navItemColors = NavigationBarItemDefaults.colors(

                    selectedIconColor = MaterialTheme.colorScheme.primary,

                    selectedTextColor = MaterialTheme.colorScheme.primary,

                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,

                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,

                    indicatorColor = MaterialTheme.colorScheme.surfaceContainerHigh

                )

                CompositionLocalProvider(LocalLayoutConfig provides layoutConfig) {

                Scaffold(bottomBar = {

                    NavigationBar(

                        containerColor = Color(0xFF111114)

                    ) {

                        // Explicit tint/color alongside the item colors keeps labels legible

                        // on the dark bar in both selected and unselected states.

                        NavigationBarItem(selected = tab == 0, onClick = { tab = 0 }, icon = { Icon(Icons.Default.Home, null, tint = navContentColor(tab == 0)) }, label = { Text(localized("Inicio"), color = navContentColor(tab == 0), style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false) }, colors = navItemColors)

                        NavigationBarItem(selected = tab == 1, onClick = { tab = 1 }, icon = { Icon(Icons.Default.FitnessCenter, null, tint = navContentColor(tab == 1)) }, label = { Text(localized("Ejercicios"), color = navContentColor(tab == 1), style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false) }, colors = navItemColors)

                        NavigationBarItem(selected = tab == 2, onClick = { tab = 2 }, icon = { Icon(Icons.Default.CalendarMonth, null, tint = navContentColor(tab == 2)) }, label = { Text(localized("Rutinas"), color = navContentColor(tab == 2), style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false) }, colors = navItemColors)

                        NavigationBarItem(selected = tab == 3, onClick = { tab = 3 }, icon = { Icon(Icons.Default.BarChart, null, tint = navContentColor(tab == 3)) }, label = { Text(localized("Progreso"), color = navContentColor(tab == 3), style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false) }, colors = navItemColors)

                        NavigationBarItem(selected = tab == 4, onClick = { tab = 4 }, icon = { Icon(Icons.Default.Person, null, tint = navContentColor(tab == 4)) }, label = { Text(localized("Perfil"), color = navContentColor(tab == 4), style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false) }, colors = navItemColors)

                    }

                }) { padding ->

                    Box(Modifier.fillMaxSize().padding(padding)) {

                        when (tab) {

                            0 -> HomeTab(database, userId, userName, currentUser, syncManager, onEditPlan = { showPlanEditor = true }, onOpenProgress = { tab = 3 })

                                                        1 -> ExercisesTab(database, userId, userName, syncManager, onOpenProgress = { tab = 3 })

                                                        2 -> RoutinesTab(database, userId, userName, syncManager, onOpenProgress = { tab = 3 })

                            3 -> ProgressTab(database, prefs, userId, userName, onStartWorkout = { tab = 0 }, onOpenProfile = { tab = 4 }, syncManager = syncManager)

                            4 -> ProfileTab(database, darkTheme, prefs, userId, userName, onLogout, syncManager, onEditPlan = { showPlanEditor = true }, onDeleteAccount = onDeleteAccount, onLanguageChange = { appLanguage = it; prefs.edit().putString("app_language", it.code).apply() }, designTheme = designTheme, onThemeChange = { enabled -> darkTheme = enabled }, onDesignChange = { d -> designTheme = d; prefs.edit().putString("design_theme", d.pref).apply() },

                    onLayoutChange = { c -> layoutConfig = c; LayoutConfig.save(prefs, c) })

                        }

                    }

                }

                }

            }

        }

    }

}



@Composable

private fun ProgressEmptyState(onStartWorkout: () -> Unit) {

    Column(

        modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),

        horizontalAlignment = Alignment.CenterHorizontally,

        verticalArrangement = Arrangement.spacedBy(12.dp)

    ) {

        Box(

            modifier = Modifier.size(96.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant),

            contentAlignment = Alignment.Center

        ) {

            Icon(

                imageVector = Icons.Filled.FitnessCenter,

                contentDescription = null,

                modifier = Modifier.size(44.dp),

                tint = MaterialTheme.colorScheme.primary

            )

        }

        Text(localized("Todavía sin datos"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

        Text(

            localized("Registra tu primera serie para ver volumen, series y evolución."),

            style = MaterialTheme.typography.bodyMedium,

            color = MaterialTheme.colorScheme.onSurfaceVariant,

            textAlign = TextAlign.Center

        )

        Button(onClick = onStartWorkout, modifier = Modifier.fillMaxWidth()) {

            Text(localized("Empezar entrenamiento"))

        }

    }

}



@Composable

private fun HomeTab(

    database: GymTrackerDatabase,

    userId: Long,

    userName: String,

    user: UserEntity?,

    syncManager: SyncManager,

    onEditPlan: () -> Unit,

    onOpenProgress: () -> Unit

) {

    val plan = UserPlan.from(user)

    val machines by database.machineDao().getAllMachines().observeAsState(emptyList())

    var selectedMachine by remember { mutableStateOf<MachineEntity?>(null) }

    var quickRoutine by remember { mutableStateOf<Pair<String, List<String>>?>(null) }

    var allSets by remember { mutableStateOf<List<WorkoutSetEntity>>(emptyList()) }

    var videoExercise by remember { mutableStateOf<String?>(null) }

    val onPlayVideo = { name: String -> if (exerciseVideos.containsKey(name)) videoExercise = name }



    LaunchedEffect(Unit) {

        allSets = database.workoutSetDao().getAllWorkoutSetsForUser(userId)

    }



    LaunchedEffect(Unit) {

        val current = database.machineDao().getAllMachines().value.orEmpty()

        exerciseSeeds.forEachIndexed { index, exercise ->

            if (current.none { it.name == exercise.name }) {

                database.machineDao().insertMachine(MachineEntity(name = exercise.name, category = exercise.category, iconName = exercise.drawable.toString(), sortOrder = index))

            }

        }

    }



    val zone = ZoneId.systemDefault()

    val today = LocalDate.now()

    val todayStart = today.atStartOfDay(zone).toInstant().toEpochMilli()

    val weekStart = getWeekStartMillis()

    val todaySetsList = remember(allSets, todayStart) { allSets.filter { it.date >= todayStart } }

    val weekSetsList = remember(allSets, weekStart) { allSets.filter { it.date >= weekStart } }

    val todaySets = todaySetsList.size

    val weekSets = weekSetsList.size

    val weekVolume = remember(weekSetsList) { weekSetsList.sumOf { it.volumeKg() } }

    val lastDay = remember(allSets) {
        allSets.maxOfOrNull { it.date }?.let { Instant.ofEpochMilli(it).atZone(zone).toLocalDate() }
    }

    val lastSets = remember(allSets, lastDay) {
        allSets.filter {
            lastDay != null && Instant.ofEpochMilli(it.date).atZone(zone).toLocalDate() == lastDay
        }
    }

    val lastVolume = remember(lastSets) { lastSets.sumOf { it.volumeKg() } }

    val bestSet = remember(lastSets) { lastSets.maxByOrNull { it.weightKg * it.totalReps() } }

    val dateLocale = if (LocalAppLanguage.current == AppLanguage.ENGLISH) Locale.ENGLISH else Locale("es", "ES")

    // Date/number formatters are expensive and stable per language: build them once.
    val lastLabel = remember(lastDay, dateLocale) {
        lastDay?.let { DateTimeFormatter.ofPattern("d MMM", dateLocale).format(it) }
    }

    val fmt = remember(dateLocale) { NumberFormat.getIntegerInstance(dateLocale) }

    val dateLabel = remember(today, dateLocale) {
        DateTimeFormatter.ofPattern("d MMM", dateLocale).format(today)
    }



    val config = LocalLayoutConfig.current



    Box(Modifier.fillMaxSize()) {

        LazyColumn(

            modifier = Modifier.fillMaxSize(),

            contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 32.dp),

                    verticalArrangement = Arrangement.spacedBy(16.dp)

                ) {

                item {

                    Row(verticalAlignment = Alignment.CenterVertically) {

                        Text(

                            if (LocalAppLanguage.current == AppLanguage.ENGLISH) "Home" else "Inicio",

                            style = MaterialTheme.typography.titleLarge,

                            fontWeight = FontWeight.SemiBold,

                            color = MaterialTheme.colorScheme.onSurface

                        )

                        Spacer(Modifier.weight(1f))

                        Text(dateLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    }

                }

                if (config.isEnabled(HomeSection.TODAY_SESSION)) {

                    item {

                        StartWorkoutRow(

                            title = if (LocalAppLanguage.current == AppLanguage.ENGLISH) "Upper body" else "Tren superior",

                            meta = localized("~%s min · 9 series", plan.sessionMinutes)

                        ) { quickRoutine = quickStartRoutine }

                    }

                }

                if (config.isEnabled(HomeSection.TODAY_SESSION)) {

                    item {

                        val machineById = machines.associateBy { it.id }

                        val previewMachines = todaySetsList.map { machineById[it.machineId]?.name ?: localized(it.machineId.toString()) }.distinct().take(3)

                        val preview = previewMachines.ifEmpty { quickStartRoutine.second.map { localized(it) } }.joinToString(" · ")

                        PrimaryWorkoutCard(

                            title = localized(quickStartRoutine.first),

                            meta = "~%s min · 9 series".format(plan.sessionMinutes),

                            preview = preview,

                            onStart = { quickRoutine = quickStartRoutine },

                            onDetails = onOpenProgress

                        )

                    }

                }

                if (config.isEnabled(HomeSection.STATS_ROW)) {

                    item {

                        MetricStripRow(

                            setOne = localized("Series hoy"),

                            setTwo = localized("Volumen semana"),

                            setThree = localized("Ejercicios hoy"),

                            valueOne = todaySets.toString(),

                            valueTwo = fmt.format(weekVolume),

                            valueThree = todaySetsList.map { it.machineId }.distinct().size.toString()

                        )

                    }

                }

                if (config.isEnabled(HomeSection.PLAN)) {

                    item {

                        FlatDataRow(

                            title = localized("Tu plan"),

                            meta = localized("%s días · %s min", plan.daysPerWeek, plan.sessionMinutes),

                            sub = localized("%s · %s · %s", goalLabel(plan.goal), experienceLabel(plan.experience), localized(suggestedSplit(plan.daysPerWeek))),

                            onClick = onEditPlan

                        )

                    }

                }

                if (config.isEnabled(HomeSection.LAST_SESSION)) {

                    item {

                        FlatDataRow(

                            title = localized("Última sesión"),

                            meta = if (lastSets.isEmpty()) localized("Sin registros todavía") else localized("%s kg · %s series", fmt.format(lastVolume), lastSets.size),

                            trailing = if (bestSet != null) localized("Mejor: %s kg", bestSet.weightKg) else null,

                            onClick = onOpenProgress

                        )

                    }

                }

                if (config.isEnabled(HomeSection.FEATURED_EXERCISES)) {

                    item { FeaturedExerciseList(machines, { selectedMachine = it }, onPlayVideo) }

                }

    }

}



    quickRoutine?.let { routine ->

        RoutineSessionDialog(

                    database = database,

                    routine = routine,

                    machines = machines,

                    userId = userId,

                    userName = userName,

                    syncManager = syncManager,

                    onPlayVideo = onPlayVideo,

                    onClose = { quickRoutine = null },

                    onOpenProgress = onOpenProgress

                )

    }

    selectedMachine?.let { machine ->

        WorkoutDialog(

            database, machine, machines, userId, userName, syncManager,

            onPlayVideo = onPlayVideo,

            onClose = { selectedMachine = null },

            onOpenProgress = onOpenProgress

        )

    }

        videoExercise?.let { name ->

            ExerciseVideoOverlay(name) { videoExercise = null }

        }

    }



@Composable

@OptIn(ExperimentalMaterial3Api::class)

private fun ExercisesTab(

    database: GymTrackerDatabase,

    userId: Long,

    userName: String,

    syncManager: SyncManager,

    onOpenProgress: () -> Unit

) {

    LaunchedEffect(Unit) {

        val current = database.machineDao().getAllMachines().value.orEmpty()

        exerciseSeeds.forEachIndexed { index, exercise ->

            if (current.none { it.name == exercise.name }) {

                database.machineDao().insertMachine(MachineEntity(name = exercise.name, category = exercise.category, iconName = exercise.drawable.toString(), sortOrder = index))

            }

        }

    }

    var category by remember { mutableStateOf("Todas") }

    val categories = listOf("Todas") + exerciseSeeds.map { it.category }.distinct()

    val visible = if (category == "Todas") exerciseSeeds else exerciseSeeds.filter { it.category == category }

    var selected by remember { mutableStateOf<ExerciseSeed?>(null) }

    val machines by database.machineDao().getAllMachines().observeAsState(emptyList())

        var videoExercise by remember { mutableStateOf<String?>(null) }

        val onPlayVideo = { name: String -> if (exerciseVideos.containsKey(name)) videoExercise = name }

        LazyColumn(

            contentPadding = PaddingValues(16.dp),

            verticalArrangement = Arrangement.spacedBy(4.dp)

        ) {

            item {

                Text(localized("Ejercicios"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

            }

            item {

                LazyRow(

                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),

                    horizontalArrangement = Arrangement.spacedBy(8.dp)

                ) {

                    items(categories, key = { name -> name }, contentType = { "categoryChip" }) { name ->

                        PillChip(

                            label = localized(name),

                            selected = category == name,

                            onClick = { category = name }

                        )

                    }

                }

            }

            items(visible, key = { exercise -> exercise.name }, contentType = { "exerciseRow" }) { exercise ->

                ExerciseRow(

                    exercise = exercise,

                    onClick = { selected = exercise },

                    onPlayVideo = onPlayVideo

                )

            }

        }

    selected?.let { exercise ->

        val machine = machines.firstOrNull { it.name == exercise.name }

        if (machine != null) WorkoutDialog(

            database, machine, machines, userId, userName, syncManager,

            onPlayVideo = onPlayVideo,

            onClose = { selected = null },

            onOpenProgress = onOpenProgress

        )

            }

            videoExercise?.let { name ->

                ExerciseVideoOverlay(name) { videoExercise = null }

            }

        }



@Composable

@OptIn(ExperimentalMaterial3Api::class)

private fun RoutinesTab(

    database: GymTrackerDatabase,

    userId: Long,

    userName: String,

    syncManager: SyncManager,

    onOpenProgress: () -> Unit

) {

    LaunchedEffect(Unit) {

        val current = database.machineDao().getAllMachines().value.orEmpty()

        exerciseSeeds.forEachIndexed { index, exercise ->

            if (current.none { it.name == exercise.name }) {

                database.machineDao().insertMachine(MachineEntity(name = exercise.name, category = exercise.category, iconName = exercise.drawable.toString(), sortOrder = index))

            }

        }

    }

    val context = LocalContext.current

        val prefs = remember { context.getSharedPreferences("gym_tracker", Context.MODE_PRIVATE) }

        val scope = rememberCoroutineScope()

        var routineSyncError by remember { mutableStateOf<String?>(null) }

        var videoExercise by remember { mutableStateOf<String?>(null) }

        val onPlayVideo = { name: String -> if (exerciseVideos.containsKey(name)) videoExercise = name }

        fun loadCustomRoutines(): List<Pair<String, List<String>>> = prefs.getStringSet("custom_routines", emptySet()).orEmpty().mapNotNull { encoded ->

        val parts = encoded.split("\n", limit = 2)

        if (parts.size == 2) parts[0] to parts[1].split("|").filter { it.isNotBlank() } else null

    }.sortedBy { it.first }

    fun saveCustomRoutines(routines: List<Pair<String, List<String>>>) {

            prefs.edit().putStringSet("custom_routines", routines.map { (name, exercises) -> name + "\n" + exercises.joinToString("|") }.toSet()).apply()

        }



    var hiddenBuiltInRoutines by remember {

        mutableStateOf(prefs.getStringSet("hidden_builtin_routines", emptySet()) ?: emptySet())

    }

    fun saveHiddenBuiltInRoutines(ids: Set<String>) {

        hiddenBuiltInRoutines = ids

        prefs.edit().putStringSet("hidden_builtin_routines", ids).apply()

    }

    val presetRoutines = RoutineCatalog.visible(hiddenBuiltInRoutines)

        .map { it.name to it.exercises }

    var customRoutines by remember { mutableStateOf(loadCustomRoutines()) }

    fun persistRoutines(updated: List<Pair<String, List<String>>>) {

        customRoutines = updated

        saveCustomRoutines(updated)

        routineSyncError = null

        if (syncManager.isAvailable()) {

            scope.launch {

                val result = withTimeoutOrNull(20_000L) { syncManager.syncRoutines(userId, updated) }

                routineSyncError = when {

                    result == null -> localized("La sincronización de rutinas tardó demasiado.")

                    result.error != null -> result.error

                    else -> null

                }

            }

        }

    }

    var showCreate by remember { mutableStateOf(false) }

    var showBuiltIns by remember { mutableStateOf(false) }

    var pendingDeleteBuiltIn by remember { mutableStateOf<BuiltInRoutine?>(null) }

    fun hideBuiltIn(routine: BuiltInRoutine) {

        saveHiddenBuiltInRoutines(RoutineCatalog.hide(hiddenBuiltInRoutines, routine))

        pendingDeleteBuiltIn = null

    }

    var nameInput by remember { mutableStateOf("") }

    var exerciseSearch by remember { mutableStateOf("") }

    var exerciseCategory by remember { mutableStateOf("Todas") }

    var selectedExerciseNames by remember { mutableStateOf(emptyList<String>()) }

    val machines by database.machineDao().getAllMachines().observeAsState(emptyList())

    var activeRoutine by remember { mutableStateOf<Pair<String, List<String>>?>(null) }

    val routineSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var sessionRoutine by remember { mutableStateOf<Pair<String, List<String>>?>(null) }

    val exerciseCategories = listOf("Todas") + exerciseSeeds.map { it.category }.distinct()

    val visibleExercises = exerciseSeeds.filter { exercise ->

        (exerciseCategory == "Todas" || exercise.category == exerciseCategory) &&

            (exerciseSearch.isBlank() || exercise.name.contains(exerciseSearch, ignoreCase = true))

    }



    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {

        item {

            Text(localized("Mis rutinas"), style = androidx.compose.material3.MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

            Spacer(Modifier.height(8.dp))

            Button(onClick = {

                            nameInput = ""

                            exerciseSearch = ""

                            exerciseCategory = "Todas"

                            selectedExerciseNames = emptyList()

                            showCreate = true

                        }, modifier = Modifier.fillMaxWidth()) { Text(localized("Crear rutina")) }

                        routineSyncError?.let {

                            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)

                        }

        }

        item {

            Column(

                modifier = Modifier.fillMaxWidth(),

                verticalArrangement = Arrangement.spacedBy(8.dp)

            ) {

                val colors = MaterialTheme.colorScheme

                Surface(

                    modifier = Modifier

                        .fillMaxWidth()

                        .clickable { showBuiltIns = !showBuiltIns },

                    shape = MaterialTheme.shapes.medium,

                    color = colors.surfaceVariant,

                    tonalElevation = 0.dp,

                    border = BorderStroke(1.dp, colors.outlineVariant)

                ) {

                    Row(

                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),

                        verticalAlignment = Alignment.CenterVertically

                    ) {

                        Column(

                            modifier = Modifier.weight(1f),

                            verticalArrangement = Arrangement.spacedBy(2.dp)

                        ) {

                            Text(

                                localized("Rutinas de la app"),

                                style = MaterialTheme.typography.titleMedium,

                                fontWeight = FontWeight.SemiBold,

                                color = colors.onSurface

                            )

                            Text(

                                localized("%s rutinas predeterminadas", presetRoutines.size.toString()),

                                style = MaterialTheme.typography.bodySmall,

                                color = colors.onSurfaceVariant

                            )

                        }

                        Surface(

                            shape = CircleShape,

                            color = colors.primary

                        ) {

                            Text(

                                text = presetRoutines.size.toString(),

                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),

                                style = MaterialTheme.typography.labelLarge,

                                fontWeight = FontWeight.Bold,

                                color = colors.onPrimary

                            )

                        }

                        Spacer(Modifier.width(10.dp))

                        Text(

                            text = if (showBuiltIns) localized("Ocultar") else localized("Mostrar"),

                            style = MaterialTheme.typography.labelLarge,

                            color = colors.primary

                        )

                        Spacer(Modifier.width(4.dp))

                        Icon(

                            imageVector = Icons.Filled.KeyboardArrowDown,

                            contentDescription = if (showBuiltIns) localized("Ocultar rutinas") else localized("Mostrar rutinas"),

                            modifier = Modifier

                                .rotate(if (showBuiltIns) 180f else 0f)

                                .size(22.dp),

                            tint = colors.onSurfaceVariant

                        )

                    }

                }

                AnimatedVisibility(

                    visible = showBuiltIns,

                    enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),

                    exit = fadeOut() + shrinkVertically()

                ) {

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {

                        if (hiddenBuiltInRoutines.isNotEmpty()) {

                            TextButton(onClick = { saveHiddenBuiltInRoutines(RoutineCatalog.restoreAll()) }) {

                                Text(localized("Restaurar rutinas de la app"))

                            }

                        }

                        presetRoutines.forEach { routine ->

                            val builtIn = RoutineCatalog.presets.firstOrNull { it.name == routine.first }

                            RoutineCard(

                                routine = routine,

                                onView = { activeRoutine = routine },

                                onStart = { sessionRoutine = routine },

                                onDelete = builtIn?.let { { pendingDeleteBuiltIn = it } }

                            )

                        }

                    }

                }

            }

        }



        if (customRoutines.isNotEmpty()) {

            item { Text(localized("Tus rutinas"), style = androidx.compose.material3.MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) }

            items(customRoutines, key = { routine -> routine.first }, contentType = { "routineCard" }) { routine ->

                RoutineCard(

                    routine = routine,

                    onView = { activeRoutine = routine },

                    onStart = { sessionRoutine = routine },

                    onDelete = {

                        val updated = customRoutines.filterNot { it == routine }

                        persistRoutines(updated)

                    }

                )

            }

        }

    }



    pendingDeleteBuiltIn?.let { routine ->

        AlertDialog(

            onDismissRequest = { pendingDeleteBuiltIn = null },

            title = { Text(localized("Eliminar rutina de la app")) },

            text = { Text(localized("¿Quieres eliminar \"%s\"? No volverá hasta que la restaures.".format(routine.name))) },

            confirmButton = {

                TextButton(onClick = { hideBuiltIn(routine) }) { Text(localized("Eliminar")) }

            },

            dismissButton = {

                TextButton(onClick = { pendingDeleteBuiltIn = null }) { Text(localized("Cancelar")) }

            }

        )

    }



    if (showCreate) {

        ModalBottomSheet(

            onDismissRequest = { showCreate = false },

            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),

            dragHandle = { BottomSheetDefaults.DragHandle() },

            containerColor = MaterialTheme.colorScheme.surface,

            tonalElevation = 0.dp

        ) {

            Column(modifier = Modifier.fillMaxWidth().height(1000.dp)) {

                Column(

                    modifier = Modifier

                        .fillMaxWidth()

                        .weight(1f)

                        .verticalScroll(rememberScrollState())

                        .padding(horizontal = 20.dp, vertical = 8.dp),

                    verticalArrangement = Arrangement.spacedBy(12.dp)

                ) {

                    Row(verticalAlignment = Alignment.CenterVertically) {

                        Column(Modifier.weight(1f)) {

                            Text(

                                text = localized("Nueva rutina"),

                                style = MaterialTheme.typography.headlineSmall,

                                fontFamily = RepDisplayFont,

                                fontWeight = FontWeight.Black,

                                color = MaterialTheme.colorScheme.onSurface

                            )

                            Text(

                                text = localized("Nombra el día y elige los ejercicios."),

                                style = MaterialTheme.typography.bodySmall,

                                color = MaterialTheme.colorScheme.onSurfaceVariant

                            )

                        }

                        IconButton(onClick = { showCreate = false }) {

                            Icon(Icons.Default.Close, contentDescription = localized("Cerrar"))

                        }

                    }

                    TonalInput(

                        value = nameInput,

                        onValueChange = { nameInput = it },

                        label = localized("Nombre del día")

                    )

                    TonalInput(

                        value = exerciseSearch,

                        onValueChange = { exerciseSearch = it },

                        label = localized("Buscar ejercicio")

                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {

                        items(exerciseCategories, key = { categoryName -> categoryName }, contentType = { "exerciseCategoryChip" }) { categoryName ->

                            PillChip(

                                label = localized(categoryName),

                                selected = exerciseCategory == categoryName,

                                onClick = { exerciseCategory = categoryName }

                            )

                        }

                    }

                    Text(

                        text = localized("Seleccionados: %s", selectedExerciseNames.size),

                        style = MaterialTheme.typography.labelLarge,

                        color = MaterialTheme.colorScheme.onSurfaceVariant

                    )

                    LazyColumn(Modifier.heightIn(max = 320.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {

                        items(visibleExercises, key = { exercise -> exercise.name }, contentType = { "exerciseSelectRow" }) { exercise ->

                            val checked = exercise.name in selectedExerciseNames

                            ExerciseSelectRow(

                                exercise = exercise,

                                checked = checked,

                                onToggle = {

                                    selectedExerciseNames = if (checked) selectedExerciseNames - exercise.name else selectedExerciseNames + exercise.name

                                }

                            )

                        }

                    }

                }

                HorizontalDivider()

                Column(

                    modifier = Modifier

                        .fillMaxWidth()

                        .navigationBarsPadding()

                        .padding(horizontal = 16.dp, vertical = 12.dp),

                    verticalArrangement = Arrangement.spacedBy(8.dp)

                ) {

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                        FilledTonalButton(onClick = { showCreate = false }, modifier = Modifier.weight(1f)) { Text(localized("Cancelar")) }

                        Button(

                            onClick = {

                                val exercises = selectedExerciseNames

                                if (nameInput.trim().isNotEmpty() && exercises.isNotEmpty()) {

                                    val updated = customRoutines + (nameInput.trim() to exercises)

                                    persistRoutines(updated)

                                    showCreate = false

                                }

                            },

                            enabled = nameInput.isNotBlank() && selectedExerciseNames.isNotEmpty(),

                            modifier = Modifier.weight(1f)

                        ) { Text(localized("Guardar")) }

                    }

                }

            }

        }

    }



    activeRoutine?.let { routine ->

            ModalBottomSheet(

                onDismissRequest = { activeRoutine = null },

                sheetState = routineSheetState,

                dragHandle = { BottomSheetDefaults.DragHandle() },

                containerColor = MaterialTheme.colorScheme.surface,

                tonalElevation = 0.dp

            ) {

                Column(modifier = Modifier.fillMaxWidth()) {

                    Column(

                        modifier = Modifier

                            .fillMaxWidth()

                            .heightIn(max = 420.dp)

                            .verticalScroll(rememberScrollState())

                            .padding(horizontal = 20.dp, vertical = 8.dp),

                        verticalArrangement = Arrangement.spacedBy(8.dp)

                    ) {

                        Row(verticalAlignment = Alignment.CenterVertically) {

                            Column(Modifier.weight(1f)) {

                                Text(

                                    text = localized(routine.first),

                                    style = MaterialTheme.typography.headlineSmall,

                                    fontFamily = RepDisplayFont,

                                    fontWeight = FontWeight.Black,

                                    color = MaterialTheme.colorScheme.onSurface

                                )

                                Text(

                                    text = localized("%s ejercicios · 3 series cada uno", routine.second.size),

                                    style = MaterialTheme.typography.bodySmall,

                                    color = MaterialTheme.colorScheme.onSurfaceVariant

                                )

                            }

                            IconButton(onClick = { activeRoutine = null }) {

                                Icon(Icons.Default.Close, contentDescription = localized("Cerrar"))

                            }

                        }

                        HorizontalDivider()

                        routine.second.forEach { exerciseName ->

                            val exercise = exerciseSeeds.firstOrNull { it.name == exerciseName }

                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {

                                if (exercise != null) {

                                    Image(

                                        painterResource(exercise.drawable),

                                        localized(exercise.name),

                                        modifier = Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)),

                                        contentScale = ContentScale.Crop

                                    )

                                }

                                Text(

                                    text = localized("%s · 3 series", exerciseName),

                                    style = MaterialTheme.typography.bodyMedium,

                                    color = MaterialTheme.colorScheme.onSurface

                                )

                            }

                        }

                    }

                    HorizontalDivider()

                    Column(

                        modifier = Modifier

                            .fillMaxWidth()

                            .navigationBarsPadding()

                            .padding(horizontal = 16.dp, vertical = 12.dp)

                    ) {

                        FilledTonalButton(

                            onClick = { activeRoutine = null },

                            modifier = Modifier.fillMaxWidth(),

                            colors = ButtonDefaults.filledTonalButtonColors(

                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,

                                contentColor = MaterialTheme.colorScheme.onSurface

                            )

                        ) {

                            Text(localized("Cerrar"))

                        }

                    }

                }

            }

        }



    sessionRoutine?.let { routine ->

            RoutineSessionDialog(

            database, routine, machines, userId, userName, syncManager,

            onPlayVideo = onPlayVideo,

            onClose = { sessionRoutine = null },

            onOpenProgress = onOpenProgress

        )

        }

        videoExercise?.let { name ->

            ExerciseVideoOverlay(name) { videoExercise = null }

        }

    }



private fun openExerciseVideo(context: Context, exerciseName: String) {

    val query = Uri.encode("$exerciseName como hacer")

    val url = "https://www.youtube.com/results?search_query=$query"

    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))

    runCatching { context.startActivity(intent) }

}



private fun openWebUrl(context: Context, url: String) {

    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))

    runCatching { context.startActivity(intent) }

}



private data class MachinePerformance(val name: String, val score: Long, val bestWeight: Int)



private data class PlayerMachineScores(

    val name: String,

    val machines: Map<String, MachinePerformance>

)



private data class MachinePosition(

    val rank: Int,

    val total: Int,

    val score: Long,

    val bestWeight: Int

)



private fun weeklyMachineScores(

    sets: List<WorkoutSetEntity>,

    machineNames: Map<Long, String>

): Map<String, MachinePerformance> {

    val grouped = sets.groupBy { it.machineId }

    val result = LinkedHashMap<String, MachinePerformance>()

    for (entry in grouped.entries) {

        val machineId = entry.key

        val machineSets = entry.value

        val name = machineNames[machineId] ?: "Ejercicio $machineId"

        val score = machineSets.sumOf { set ->

            set.volumeKg()

        }

        val bestWeight = machineSets.maxOfOrNull { it.weightKg } ?: 0

        result[name] = MachinePerformance(name, score, bestWeight)

    }

    return result

}



private fun machineRank(

    players: List<PlayerMachineScores>,

    ownName: String,

    machineName: String

): MachinePosition {

    val entries = players.mapNotNull { player ->

        player.machines[machineName]?.let { player.name to it }

    }.toMutableList()

    if (entries.none { it.first == ownName }) {

        entries += ownName to MachinePerformance(machineName, 0L, 0)

    }

    val own = entries.first { it.first == ownName }.second

    val rank = 1 + entries.count { it.second.score > own.score }

    return MachinePosition(rank, entries.size, own.score, own.bestWeight)

}



private data class FriendScore(

    val name: String,

    val score: Long,

    val weekStart: Long,

    val machines: List<MachinePerformance> = emptyList()

)



private data class RankGroup(val id: String, val name: String, val memberCodes: List<String> = emptyList())



private data class RankedTier(val name: String, val minimumScore: Long, val color: Color)



private val rankedTiers = listOf(

    RankedTier("Hierro I", 0L, Color(0xFF737A80)),

    RankedTier("Hierro II", 10_000L, Color(0xFF737A80)),

    RankedTier("Hierro III", 20_000L, Color(0xFF737A80)),

    RankedTier("Bronce I", 30_000L, Color(0xFF9A6242)),

    RankedTier("Bronce II", 50_000L, Color(0xFF9A6242)),

    RankedTier("Bronce III", 70_000L, Color(0xFF9A6242)),

    RankedTier("Plata I", 100_000L, Color(0xFF7C8B99)),

    RankedTier("Plata II", 130_000L, Color(0xFF7C8B99)),

    RankedTier("Plata III", 160_000L, Color(0xFF7C8B99)),

    RankedTier("Oro I", 200_000L, Color(0xFFC39843)),

    RankedTier("Oro II", 250_000L, Color(0xFFC39843)),

    RankedTier("Oro III", 300_000L, Color(0xFFC39843)),

    RankedTier("Platino I", 360_000L, Color(0xFF3D9C93)),

    RankedTier("Platino II", 430_000L, Color(0xFF3D9C93)),

    RankedTier("Platino III", 500_000L, Color(0xFF3D9C93)),

    RankedTier("Diamante I", 580_000L, Color(0xFF4A83C3)),

    RankedTier("Diamante II", 680_000L, Color(0xFF4A83C3)),

    RankedTier("Diamante III", 780_000L, Color(0xFF4A83C3)),

    RankedTier("Titán I", 900_000L, Color(0xFF8A68B2)),

    RankedTier("Titán II", 1_050_000L, Color(0xFF8A68B2)),

    RankedTier("Titán III", 1_200_000L, Color(0xFF8A68B2)),

    RankedTier("Leyenda", 1_500_000L, Color(0xFFC65D4E))

)



private fun tierFor(score: Long): RankedTier = rankedTiers.last { score >= it.minimumScore }



private fun encodeRankText(value: String): String =

    Base64.getUrlEncoder().withoutPadding().encodeToString(value.toByteArray())



private fun decodeRankText(value: String): String =

    String(Base64.getUrlDecoder().decode(value), Charsets.UTF_8)



private fun getWeekStartMillis(): Long {

    val calendar = Calendar.getInstance()

    val daysFromMonday = (calendar.get(Calendar.DAY_OF_WEEK) + 5) % 7

    calendar.add(Calendar.DAY_OF_YEAR, -daysFromMonday)

    calendar.set(Calendar.HOUR_OF_DAY, 0)

    calendar.set(Calendar.MINUTE, 0)

    calendar.set(Calendar.SECOND, 0)

    calendar.set(Calendar.MILLISECOND, 0)

    return calendar.timeInMillis

}



private fun createRankCode(player: FriendScore): String {

    val encodedMachines = player.machines.take(5).joinToString(",") {

        "${encodeRankText(it.name)}:${it.score}:${it.bestWeight}"

    }

    return "GYMRANK2|${encodeRankText(player.name)}|${player.weekStart}|${player.score}|$encodedMachines"

}



private fun parseRankCode(code: String): FriendScore? {

    return runCatching {

        val markerIndex = code.indexOf("GYMRANK")

        require(markerIndex >= 0)

        val pastedCode = code.substring(markerIndex).trim().takeWhile { !it.isWhitespace() }

        val parts = pastedCode.split('|')

        require(parts[0] == "GYMRANK1" || parts[0] == "GYMRANK2")

        require(parts.size == if (parts[0] == "GYMRANK1") 4 else 5)

        val name = decodeRankText(parts[1]).trim()

        val weekStart = parts[2].toLong()

        val score = parts[3].toLong()

        require(name.isNotEmpty() && score >= 0L)

        val machineList = if (parts[0] == "GYMRANK2" && parts[4].isNotBlank()) {

            parts[4].split(',').mapNotNull { encodedMachine ->

                val machineParts = encodedMachine.split(':')

                if (machineParts.size != 3) return@mapNotNull null

                MachinePerformance(

                    name = decodeRankText(machineParts[0]),

                    score = machineParts[1].toLong(),

                    bestWeight = machineParts[2].toInt()

                )

            }

        } else emptyList()

        FriendScore(name, score, weekStart, machineList)

    }.getOrNull()

}



private fun readFriendScores(prefs: android.content.SharedPreferences): List<FriendScore> =

    prefs.getStringSet("ranked_friend_scores", emptySet()).orEmpty().mapNotNull(::parseRankCode)



private fun createGroupInviteCode(group: RankGroup): String =

    "GYMGROUP1|${encodeRankText(group.id)}|${encodeRankText(group.name)}"



private fun parseGroupInviteCode(text: String): RankGroup? = runCatching {

    val markerIndex = text.indexOf("GYMGROUP1|")

    require(markerIndex >= 0)

    val token = text.substring(markerIndex).trim().takeWhile { !it.isWhitespace() }

    val parts = token.split('|')

    require(parts.size == 3 && parts[0] == "GYMGROUP1")

    RankGroup(decodeRankText(parts[1]), decodeRankText(parts[2]))

}.getOrNull()



private fun encodeRankGroup(group: RankGroup): String =

    "GYMGROUP2|${encodeRankText(group.id)}|${encodeRankText(group.name)}|" +

        group.memberCodes.joinToString(",") { encodeRankText(it) }



private fun decodeRankGroup(encoded: String): RankGroup? = runCatching {

    val parts = encoded.split('|', limit = 4)

    require(parts.size == 4 && parts[0] == "GYMGROUP2")

    val memberCodes = if (parts[3].isBlank()) emptyList() else parts[3].split(',').map(::decodeRankText)

    RankGroup(decodeRankText(parts[1]), decodeRankText(parts[2]), memberCodes)

}.getOrNull()



private fun readRankGroups(prefs: android.content.SharedPreferences): List<RankGroup> =

    prefs.getStringSet("ranked_groups", emptySet()).orEmpty().mapNotNull(::decodeRankGroup)



@Composable

private fun RankedTab(

    database: GymTrackerDatabase,

    prefs: android.content.SharedPreferences,

    userId: Long,

    userName: String

) {

    val context = LocalContext.current

    val weekStart = remember { getWeekStartMillis() }

    val machines by database.machineDao().getAllMachines().observeAsState(emptyList())

    var currentPlayer by remember { mutableStateOf(FriendScore(userName, 0L, weekStart)) }

    var groups by remember { mutableStateOf(readRankGroups(prefs)) }

    var selectedGroupId by remember { mutableStateOf(groups.firstOrNull()?.id) }

    LaunchedEffect(selectedGroupId) {

        prefs.edit().putString("ranked_selected_group", selectedGroupId ?: "").apply()

    }

    var sharedCode by remember { mutableStateOf("") }

    var groupNameInput by remember { mutableStateOf("") }

    var showCreateGroup by remember { mutableStateOf(false) }

    var statusMessage by remember { mutableStateOf("") }



    fun persistGroups(updated: List<RankGroup>) {

        groups = updated

        prefs.edit().putStringSet("ranked_groups", updated.map(::encodeRankGroup).toSet()).apply()

        if (updated.none { it.id == selectedGroupId }) selectedGroupId = updated.firstOrNull()?.id

    }



    LaunchedEffect(database, weekStart, machines) {

        val weeklySets = database.workoutSetDao().getAllWorkoutSetsForUser(userId).filter { it.date >= weekStart }

        val machineNames = machines.associate { it.id to it.name }

        val allMachineScores = weeklySets.groupBy { it.machineId }.map { (machineId, exerciseSets) ->

            MachinePerformance(

                name = machineNames[machineId] ?: "Ejercicio $machineId",

                score = exerciseSets.sumOf { it.volumeKg() },

                bestWeight = exerciseSets.maxOfOrNull { it.weightKg } ?: 0

            )

        }.sortedByDescending { it.score }

        currentPlayer = FriendScore(

            name = userName,

            score = allMachineScores.sumOf { it.score },

            weekStart = weekStart,

            machines = allMachineScores.take(5)

        )

    }



    LaunchedEffect(Unit) {

        if (groups.isEmpty()) {

            val legacyFriends = readFriendScores(prefs)

            if (legacyFriends.isNotEmpty()) {

                val migrated = RankGroup(UUID.randomUUID().toString(), "Mis amigos", legacyFriends.map(::createRankCode))

                persistGroups(listOf(migrated))

                selectedGroupId = migrated.id

            }

        }

    }



    val selectedGroup = groups.firstOrNull { it.id == selectedGroupId }

    val ownRankCode = remember(currentPlayer) { createRankCode(currentPlayer) }

    val currentTier = tierFor(currentPlayer.score)

    val nextTier = rankedTiers.firstOrNull { it.minimumScore > currentPlayer.score }

    val rankProgress = if (nextTier == null) 1f else {

        ((currentPlayer.score - currentTier.minimumScore).toFloat() /

            (nextTier.minimumScore - currentTier.minimumScore).toFloat()).coerceIn(0f, 1f)

    }

    val leaderboard = (selectedGroup?.memberCodes.orEmpty().mapNotNull(::parseRankCode)

        .filter { it.weekStart == weekStart && it.name != userName } + currentPlayer)

        .sortedByDescending { it.score }

    val players = remember(leaderboard, userName) {

        leaderboard.map { player ->

            PlayerMachineScores(player.name, player.machines.associateBy { entry -> entry.name })

        }

    }



    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {

        item {

            Text(localized("Posiciones"), style = androidx.compose.material3.MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

            Text(localized("Ligas, escuadras y marcas semanales"), style = androidx.compose.material3.MaterialTheme.typography.bodyMedium, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)

        }

        item {

            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {

                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {

                    Row(verticalAlignment = Alignment.CenterVertically) {

                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = currentTier.color, modifier = Modifier.size(36.dp))

                        Spacer(Modifier.width(10.dp))

                        Column {

                            Text(localized("TU RANGO"), style = androidx.compose.material3.MaterialTheme.typography.labelSmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)

                            Text(localized(currentTier.name), style = androidx.compose.material3.MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = currentTier.color)

                        }

                        Spacer(Modifier.weight(1f))

                        Text("${currentPlayer.score} RP", fontWeight = FontWeight.Bold)

                    }

                    Box(Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant)) {

                        Box(Modifier.fillMaxWidth(rankProgress).height(8.dp).clip(CircleShape).background(currentTier.color))

                    }

                    Text(

                        if (nextTier == null) localized("Rango máximo alcanzado") else localized("Siguiente: %s · faltan %s RP", localized(nextTier.name), nextTier.minimumScore - currentPlayer.score),

                        style = androidx.compose.material3.MaterialTheme.typography.bodySmall,

                        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant

                    )

                    Text(localized("RP = peso × repeticiones × series registradas desde el lunes."), style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)

                    Button(onClick = {

                        val sendIntent = Intent(Intent.ACTION_SEND).apply {

                            type = "text/plain"

                            putExtra(Intent.EXTRA_TEXT, localized("Mi rango semanal de GymTracker: %s", ownRankCode))

                        }

                        context.startActivity(Intent.createChooser(sendIntent, localized("Compartir rango")))

                    }, modifier = Modifier.fillMaxWidth()) { Text(localized("Compartir mi rango y máquinas")) }

                }

            }

        }

        item {

            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {

                Text(localized("Mis grupos"), modifier = Modifier.weight(1f), style = androidx.compose.material3.MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)

                TonalButton(onClick = { groupNameInput = ""; showCreateGroup = true }) { Text(localized("Crear grupo")) }

            }

            if (groups.isNotEmpty()) {

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                    items(groups, key = { group -> group.id }, contentType = { "groupChip" }) { group ->

                        PillChip(label = group.name, selected = group.id == selectedGroupId, onClick = { selectedGroupId = group.id })

                    }

                }

            }

        }

        if (selectedGroup != null) {

            item {

                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {

                    Column(Modifier.weight(1f)) {

                        Text(selectedGroup.name, style = androidx.compose.material3.MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                        Text(localized("%s competidores · semana actual", leaderboard.size), style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)

                    }

                    TextButton(onClick = {

                        val invite = createGroupInviteCode(selectedGroup)

                        val sendIntent = Intent(Intent.ACTION_SEND).apply {

                            type = "text/plain"

                            putExtra(Intent.EXTRA_TEXT, localized("Únete a mi grupo de GymTracker: %s", invite))

                        }

                        context.startActivity(Intent.createChooser(sendIntent, localized("Invitar al grupo")))

                    }) { Text(localized("Invitar")) }

                }

            }

            item {

                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {

                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {

                        Text(localized("Añadir amigo o unirse a un grupo"), fontWeight = FontWeight.SemiBold)

                        Text(localized("Pega el código de rango de un amigo o la invitación del grupo."), style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)

                        TonalInput(value = sharedCode, onValueChange = { sharedCode = it }, label = localized("Código de GymTracker"))

                        Button(onClick = {

                            val invite = parseGroupInviteCode(sharedCode)

                            if (invite != null) {

                                val existing = groups.firstOrNull { it.id == invite.id }

                                val updated = if (existing == null) groups + invite else groups

                                persistGroups(updated)

                                selectedGroupId = invite.id

                                sharedCode = ""

                                statusMessage = localized("Grupo %s añadido. Importa los rangos de tus amigos para verlos.", invite.name)

                            } else {

                                val imported = parseRankCode(sharedCode)

                                when {

                                    imported == null -> statusMessage = localized("El código no es válido.")

                                    imported.weekStart != weekStart -> statusMessage = localized("Ese código es de otra semana; pide uno actualizado.")

                                    else -> {

                                        val target = selectedGroup

                                        val friendCode = createRankCode(imported)

                                        val updatedGroup = target.copy(

                                            memberCodes = target.memberCodes.filterNot { parseRankCode(it)?.name == imported.name } + friendCode

                                        )

                                        val updated = if (groups.any { it.id == target.id }) {

                                            groups.map { if (it.id == target.id) updatedGroup else it }

                                        } else groups + updatedGroup

                                        persistGroups(updated)

                                        selectedGroupId = target.id

                                        prefs.edit().putStringSet(

                                            "ranked_friend_scores",

                                            (readFriendScores(prefs).filterNot { it.name == imported.name } + imported)

                                                .map(::createRankCode).toSet()

                                        ).apply()

                                        sharedCode = ""

                                        statusMessage = localized("%s añadido a %s.", imported.name, target.name)

                                    }

                                }

                            }

                        }, modifier = Modifier.fillMaxWidth()) { Text(localized("Añadir")) }

                        if (statusMessage.isNotEmpty()) Text(statusMessage, style = androidx.compose.material3.MaterialTheme.typography.bodySmall)

                    }

                }

            }

            item { Text(localized("Clasificación · %s", selectedGroup.name), style = androidx.compose.material3.MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) }

            items(leaderboard, key = { entry -> entry.name }, contentType = { "leaderboardEntry" }) { entry ->

                val tier = tierFor(entry.score)

                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {

                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {

                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {

                            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = tier.color)

                            Spacer(Modifier.width(8.dp))

                            Text(entry.name, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)

                            Text("${entry.score} RP", fontWeight = FontWeight.Bold)

                        }

                        Text(localized(tier.name), color = tier.color, style = androidx.compose.material3.MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)

                        if (entry.machines.isNotEmpty()) {

                            Text(localized("Máquinas destacadas"), style = androidx.compose.material3.MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)

                            entry.machines.forEach { machine ->

                                val position = machineRank(players, userName, machine.name)

                                Text(

                                    "${machine.name} · #${position.rank} de ${position.total} · mejor ${machine.bestWeight} kg",

                                    style = androidx.compose.material3.MaterialTheme.typography.bodySmall

                                )

                            }

                        } else {

                            Text(localized("Aún no compartió máquinas esta semana."), style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)

                        }

                    }

                }

            }

            item { TextButton(onClick = { persistGroups(groups.filterNot { it.id == selectedGroup.id }) }) { Text(localized("Eliminar grupo")) } }

        } else {

            item {

                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {

                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {

                        Text(localized("Crea tu escuadra"), style = androidx.compose.material3.MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)

                        Text(localized("Comparte la invitación y carga los códigos de rango de tus amigos para ver sus ligas y máquinas."), style = androidx.compose.material3.MaterialTheme.typography.bodyMedium)

                    }

                }

            }

        }

        item {

            Text(localized("Las ligas suben con el volumen semanal. Los grupos se comparten por código; no hay sincronización automática."), style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)

        }

    }



    if (showCreateGroup) {

        AlertDialog(

            onDismissRequest = { showCreateGroup = false },

            confirmButton = {

                TextButton(onClick = {

                    if (groupNameInput.isNotBlank()) {

                        val group = RankGroup(UUID.randomUUID().toString(), groupNameInput.trim())

                        persistGroups(groups + group)

                        selectedGroupId = group.id

                        showCreateGroup = false

                    }

                }) { Text(localized("Crear")) }

            },

            dismissButton = { TextButton(onClick = { showCreateGroup = false }) { Text(localized("Cancelar")) } },

            title = { Text(localized("Nuevo grupo")) },

            text = {

                TonalInput(value = groupNameInput, onValueChange = { groupNameInput = it }, label = localized("Nombre del grupo"))

            }

        )

    }

}



private class StepsStore {

    var weekDays by mutableStateOf<List<DaySteps>>(emptyList())

    var monthDays by mutableStateOf<List<DaySteps>>(emptyList())

    var healthState by mutableStateOf<HealthState>(HealthState.Unavailable)

    var healthLoading by mutableStateOf(false)

    var healthMessage by mutableStateOf("")

    var healthAvailability by mutableStateOf(HealthConnectManager.Availability.AVAILABLE)

    var stepGoal by mutableIntStateOf(8_000)

    var showMonth by mutableStateOf(false)

    var monthRef by mutableStateOf(StepsMath.currentMonthRef())

    var selectedDay by mutableStateOf<LocalDate?>(null)

    var hasLoaded by mutableStateOf(false)

    var loadedConsentAt by mutableLongStateOf(0L)

}





@Composable

private fun PrimaryWorkoutCard(

    title: String,

    meta: String,

    preview: String?,

    onStart: () -> Unit,

    onDetails: () -> Unit

) {

    val layout = LocalLayoutConfig.current

    val scheme = MaterialTheme.colorScheme

    Surface(

        color = scheme.surfaceVariant.copy(alpha = 0.45f),

        shape = RoundedCornerShape(layout.cardRadius),

        tonalElevation = 0.dp,

        modifier = Modifier.fillMaxWidth()

    ) {

        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {

            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, color = scheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)

            if (!preview.isNullOrBlank()) {

                Text(preview, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant, maxLines = 2)

            }

            Text(meta, style = MaterialTheme.typography.labelMedium, color = scheme.onSurfaceVariant)

            Button(

                onClick = onStart,

                shape = RoundedCornerShape(layout.buttonRadius),

                colors = ButtonDefaults.buttonColors(containerColor = scheme.primary),

                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)

            ) {

                Text(localized("Empezar"), fontWeight = FontWeight.SemiBold)

            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {

                TextButton(onClick = onDetails) { Text(localized("Ver detalles")) }

            }

        }

    }

}



@Composable

private fun MetricStripRow(

    setOne: String,

    setTwo: String,

    setThree: String,

    valueOne: String,

    valueTwo: String,

    valueThree: String

) {

    val layout = LocalLayoutConfig.current

    val scheme = MaterialTheme.colorScheme

    Surface(

        color = scheme.surfaceVariant.copy(alpha = 0.30f),

        shape = RoundedCornerShape(layout.cardRadius),

        tonalElevation = 0.dp,

        modifier = Modifier.fillMaxWidth()

    ) {

        Row(

            Modifier.fillMaxWidth().padding(vertical = 14.dp),

            horizontalArrangement = Arrangement.SpaceEvenly,

            verticalAlignment = Alignment.CenterVertically

        ) {

            metricCell(valueOne, setOne)

            Spacer(Modifier.width(1.dp).height(34.dp).background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)))

            metricCell(valueTwo, setTwo)

            Spacer(Modifier.width(1.dp).height(34.dp).background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)))

            metricCell(valueThree, setThree)

        }

    }

}



@Composable

private fun metricCell(value: String, label: String) {

    val scheme = MaterialTheme.colorScheme

    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {

        Text(value, style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum"), fontWeight = FontWeight.Bold, color = scheme.onSurface)

        Text(label, style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)

    }

}



@Composable

private fun StepsCard(

    user: UserEntity?,

    onOpenProfile: () -> Unit,

    store: StepsStore

) {

    val context = LocalContext.current

    val scope = rememberCoroutineScope()

    val colors = MaterialTheme.colorScheme

    val consent = (user?.healthConsentAt ?: 0L) > 0L

    val fmt = remember { NumberFormat.getIntegerInstance(Locale("es", "ES")) }

    val locale = if (LocalAppLanguage.current == AppLanguage.ENGLISH) Locale.ENGLISH else Locale("es", "ES")



    fun loadWeek() {

        scope.launch {

            store.healthLoading = true

            store.healthMessage = ""

            try {

                val client = HealthConnectManager.client(context)

                if (client == null) {

                    store.healthAvailability = HealthConnectManager.availability(context)

                    store.healthState = HealthState.Unavailable

                    store.weekDays = emptyList()

                } else {

                    store.healthAvailability = HealthConnectManager.Availability.AVAILABLE

                    val granted = client.permissionController.getGrantedPermissions()

                    if (HealthConnectManager.stepsPermission !in granted) {

                        store.healthState = HealthState.NoPermission

                    } else {

                        store.weekDays = withTimeout(15_000L) { HealthConnectManager.recentDays(client, 7) }

                        store.healthState = HealthState.Ready

                    }

                }

            } catch (e: Exception) {

                store.healthState = HealthState.Error(e.message ?: "No se pudo leer Health Connect")

                store.healthMessage = e.message ?: ""

            } finally {

                store.healthLoading = false

            }

        }

    }



    fun loadMonth(ref: StepsMath.MonthRef) {

        scope.launch {

            store.healthLoading = true

            store.healthMessage = ""

            try {

                val client = HealthConnectManager.client(context)

                if (client == null) {

                    store.healthAvailability = HealthConnectManager.availability(context)

                    store.healthState = HealthState.Unavailable

                    store.monthDays = emptyList()

                } else {

                    store.healthAvailability = HealthConnectManager.Availability.AVAILABLE

                    val granted = client.permissionController.getGrantedPermissions()

                    if (HealthConnectManager.stepsPermission !in granted) {

                        store.healthState = HealthState.NoPermission

                    } else {

                        val first = LocalDate.of(ref.year, ref.month, 1)

                        val last = first.plusDays(first.lengthOfMonth().toLong() - 1)

                        store.monthDays = withTimeout(20_000L) { HealthConnectManager.daysInRange(client, first, last) }

                        store.healthState = HealthState.Ready

                    }

                }

            } catch (e: Exception) {

                store.healthState = HealthState.Error(e.message ?: "No se pudo leer Health Connect")

                store.healthMessage = e.message ?: ""

            } finally {

                store.healthLoading = false

            }

        }

    }



    fun showWeek() {

        store.showMonth = false

        store.selectedDay = null

        loadWeek()

    }



    fun showMonth() {

        store.showMonth = true

        store.selectedDay = null

        store.monthRef = StepsMath.currentMonthRef()

        loadMonth(store.monthRef)

    }



    val permissionLauncher = rememberLauncherForActivityResult(

        ActivityResultContracts.RequestPermission()

    ) { granted ->

        if (granted) {

            loadWeek()

        } else {

            store.healthState = HealthState.NoPermission

        }

    }



    LaunchedEffect(user?.healthConsentAt, user?.weightKg) {

        val token = user?.healthConsentAt ?: 0L

        if (token == store.loadedConsentAt) return@LaunchedEffect

        if (consent) {

            if (store.showMonth) loadMonth(store.monthRef) else loadWeek()

            store.loadedConsentAt = token

            store.hasLoaded = true

        } else {

            store.healthState = HealthState.Unavailable

            store.weekDays = emptyList()

            store.monthDays = emptyList()

        }

    }



    val week = remember(store.weekDays, store.stepGoal) { StepsMath.summarizeWeek(store.weekDays, store.stepGoal.toLong()) }

    val monthSummary = remember(store.monthDays, store.stepGoal, store.monthRef) {

        StepsMath.summarizeMonth(store.monthDays, store.stepGoal.toLong())

    }

    val today = week.days.lastOrNull()

    val selectedDaySteps: DaySteps? = remember(store.selectedDay, store.weekDays, store.monthDays, store.showMonth, store.monthRef) {

        val pinned = store.selectedDay?.let { d -> (if (store.showMonth) store.monthDays else store.weekDays).firstOrNull { it.date == d } }

        pinned

            ?: if (store.showMonth) store.monthDays.lastOrNull { it.date.year == store.monthRef.year && it.date.monthValue == store.monthRef.month }

            else store.weekDays.lastOrNull()

    }



    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {

        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {

            Row(verticalAlignment = Alignment.CenterVertically) {

                Text(

                    text = localized("Pasos de hoy"),

                    style = MaterialTheme.typography.titleLarge,

                    fontWeight = FontWeight.SemiBold,

                    color = colors.onSurface,

                    modifier = Modifier.weight(1f)

                )

                TextButton(onClick = { if (store.showMonth) loadMonth(store.monthRef) else loadWeek() }, enabled = !store.healthLoading) {

                    Text(localized("Actualizar"), color = colors.primary)

                }

            }



            if (!consent) {

                Text(

                    text = localized("Para leer tus pasos necesitas consentimiento de datos de salud y permiso de Health Connect."),

                    style = MaterialTheme.typography.bodySmall,

                    color = colors.onSurfaceVariant

                )

                Button(onClick = onOpenProfile, modifier = Modifier.fillMaxWidth()) {

                    Text(localized("Aceptar en Perfil"))

                }

            } else when {

                store.healthLoading -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {

                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.5.dp, color = colors.primary)

                    Text(localized("Leyendo pasos de Health Connect..."), style = MaterialTheme.typography.bodySmall, color = colors.onSurface)

                }



                store.healthState is HealthState.NoPermission -> {

                    Text(localized("Todavía no has permitido leer tus pasos."), style = MaterialTheme.typography.bodySmall, color = colors.onSurface)

                    Button(onClick = { permissionLauncher.launch(HealthConnectManager.stepsPermission) }, modifier = Modifier.fillMaxWidth()) {

                        Text(localized("Conectar Health Connect"))

                    }

                }



                store.healthState is HealthState.Unavailable -> {

                    Text(

                        text = when (store.healthAvailability) {

                            HealthConnectManager.Availability.NOT_INSTALLED -> localized("Health Connect no está instalado. Ábrela o actívala en los ajustes del sistema para leer pasos.")

                            HealthConnectManager.Availability.TOO_OLD -> localized("Health Connect es demasiado antigua en este teléfono para leer pasos. Actualízala y reintenta.")

                            HealthConnectManager.Availability.UNSUPPORTED -> localized("Health Connect no es compatible con este teléfono.")

                            else -> localized("Health Connect no está disponible; no se pueden leer pasos.")

                        },

                        style = MaterialTheme.typography.bodySmall,

                        color = colors.onSurface

                    )

                    TextButton(onClick = { if (store.showMonth) loadMonth(store.monthRef) else loadWeek() }) { Text(localized("Reintentar")) }

                }



                store.healthState is HealthState.Error -> {

                    Text((store.healthState as HealthState.Error).message, style = MaterialTheme.typography.bodySmall, color = colors.error)

                    TextButton(onClick = { if (store.showMonth) loadMonth(store.monthRef) else loadWeek() }) { Text(localized("Reintentar")) }

                }



                store.healthState is HealthState.Ready -> {

                    val steps = today?.steps ?: 0L

                    val distanceKm = StepsMath.estimateDistanceKm(steps)

                    val kcal = StepsMath.estimateCalories(steps, user?.weightKg)

                    Row(verticalAlignment = Alignment.CenterVertically) {

                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {

                            Text(

                                text = "${LocaleNumbers.steps(locale, steps)} pasos",

                                style = MaterialTheme.typography.displaySmall,

                                fontWeight = FontWeight.Black,

                                color = colors.onSurface

                            )

                            Text(

                                text = localized("Meta: %s pasos", LocaleNumbers.steps(locale, store.stepGoal.toLong())),

                                style = MaterialTheme.typography.labelMedium,

                                color = colors.onSurfaceVariant

                            )

                            LinearProgressIndicator(

                                progress = { week.progress },

                                modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),

                                color = colors.primary,

                                trackColor = colors.surfaceVariant

                            )

                            Text(

                                text = localized("%s de la meta · %s restantes", LocaleNumbers.steps(locale, steps), LocaleNumbers.steps(locale, (store.stepGoal - steps).coerceAtLeast(0L))),

                                style = MaterialTheme.typography.bodySmall,

                                color = colors.onSurfaceVariant

                            )

                        }

                        Spacer(Modifier.width(14.dp))

                        Box(

                            modifier = Modifier.size(92.dp).clip(CircleShape).background(colors.surfaceVariant),

                            contentAlignment = Alignment.Center

                        ) {

                            CircularProgressIndicator(

                                progress = { week.progress },

                                modifier = Modifier.size(74.dp),

                                strokeWidth = 8.dp,

                                color = colors.primary,

                                trackColor = colors.surfaceVariant

                            )

                            Text(

                                text = "${(week.progress * 100).toInt()}%",

                                style = MaterialTheme.typography.labelLarge,

                                fontWeight = FontWeight.Bold,

                                color = colors.onSurface

                            )

                        }

                    }



                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                        StepMetric("Distancia", LocaleNumbers.distanceKm(locale, distanceKm), modifier = Modifier.weight(1f))

                        StepMetric("kcal", LocaleNumbers.kcal(locale, kcal.toLong()), modifier = Modifier.weight(1f))

                    }



                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                        FilterChip(

                            selected = !store.showMonth,

                            onClick = { showWeek() },

                            label = { Text(localized("7 días"), style = MaterialTheme.typography.labelSmall) },

                            modifier = Modifier.weight(1f)

                        )

                        FilterChip(

                            selected = store.showMonth,

                            onClick = { showMonth() },

                            label = { Text(localized("Mes"), style = MaterialTheme.typography.labelSmall) },

                            modifier = Modifier.weight(1f)

                        )

                    }



                    if (store.showMonth) {

                        MonthHeader(

                            ref = store.monthRef,

                            canGoBack = !StepsMath.isCurrentMonth(store.monthRef),

                            canGoForward = false,

                            onBack = { store.monthRef = StepsMath.shiftMonth(store.monthRef, -1); store.selectedDay = null; loadMonth(store.monthRef) },

                            onForward = {}

                        )

                        MonthSummary(summary = monthSummary, fmt = fmt)

                        MonthCalendar(

                            days = store.monthDays,

                            ref = store.monthRef,

                            selected = store.selectedDay,

                            onSelect = { store.selectedDay = it },

                            goal = store.stepGoal.toLong(),

                            colors = colors

                        )

                        Text(

                            text = localized("Toca un día del calendario para ver sus pasos, distancia y kcal."),

                            style = MaterialTheme.typography.bodySmall,

                            color = colors.onSurfaceVariant

                        )

                    } else {

                        Text(localized("Últimos 7 días"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = colors.onSurface)

                        StepsWeekChart(

                            days = store.weekDays,

                            goal = store.stepGoal.toLong(),

                            selected = store.selectedDay,

                            onSelect = { store.selectedDay = it },

                            primary = colors.primary,

                            onSurface = colors.onSurface,

                            onSurfaceVariant = colors.onSurfaceVariant

                        )

                        if (week.weekTotal == 0L) {

                            Text(localized("Aún no hay pasos registrados esta semana."), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)

                        }

                    }



                    DayDetail(

                        day = selectedDaySteps,

                        goal = store.stepGoal.toLong(),

                        weightKg = user?.weightKg,

                        fmt = fmt,

                        colors = colors

                    )



                    Text(

                        text = localized("Los pasos y la caloria de caminata son estimaciones de Health Connect."),

                        style = MaterialTheme.typography.bodySmall,

                        color = colors.onSurfaceVariant

                    )

                }



                else -> Text(store.healthMessage.ifBlank { localized("No se pudo leer Health Connect.") }, style = MaterialTheme.typography.bodySmall, color = colors.error)

            }



            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                Text(localized("Meta diaria"), style = MaterialTheme.typography.labelLarge, color = colors.onSurface, modifier = Modifier.weight(1f))

                listOf(6_000, 8_000, 10_000).forEach { goal ->

                    PillChip(

                        label = fmt.format(goal),

                        selected = store.stepGoal == goal,

                        onClick = { store.stepGoal = goal }

                    )

                }

            }

        }

    }

}



/** Month title with previous/next controls; the next control is disabled on the current month. */

@Composable

private fun MonthHeader(

    ref: StepsMath.MonthRef,

    canGoBack: Boolean,

    canGoForward: Boolean,

    onBack: () -> Unit,

    onForward: () -> Unit

) {

    val colors = MaterialTheme.colorScheme

    val label = remember(ref.year, ref.month) {

        java.time.YearMonth.of(ref.year, ref.month).format(java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy", Locale("es", "ES")))

    }

    Row(verticalAlignment = Alignment.CenterVertically) {

        IconButton(onClick = onBack, enabled = canGoBack) {

            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = localized("Mes anterior"))

        }

        Text(label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = colors.onSurface, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)

        IconButton(onClick = onForward, enabled = canGoForward) {

            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = localized("Mes siguiente"))

        }

    }

}



@Composable

private fun MonthSummary(summary: StepsMath.MonthSummary, fmt: java.text.NumberFormat) {

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

        StepMetric("Total del mes", fmt.format(summary.totalSteps), modifier = Modifier.weight(1f))

        StepMetric("Media diaria", fmt.format(summary.dailyAverage.toLong()), modifier = Modifier.weight(1f))

    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

        StepMetric(

            "Mejor día",

            summary.bestDay?.let { "${fmt.format(it.steps)} · ${it.date.dayOfMonth}" } ?: "—",

            modifier = Modifier.weight(1f)

        )

        StepMetric("Días con meta", "${summary.daysGoalMet}/${summary.daysInMonth}", modifier = Modifier.weight(1f))

    }

}



@Composable

private fun MonthCalendar(

    days: List<DaySteps>,

    ref: StepsMath.MonthRef,

    selected: LocalDate?,

    onSelect: (LocalDate) -> Unit,

    goal: Long,

    colors: ColorScheme

) {

    val byDay = remember(days) { days.associate { it.date to it.steps } }

    val cells = remember(ref.year, ref.month) { StepsMath.calendarCells(ref.year, ref.month) }

    val fmt = remember { NumberFormat.getIntegerInstance(Locale("es", "ES")) }

    val weekdays = listOf("L", "M", "X", "J", "V", "S", "D")



    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {

        Row(Modifier.fillMaxWidth()) {

            weekdays.forEach { label ->

                Text(

                    label,

                    modifier = Modifier.weight(1f),

                    style = MaterialTheme.typography.labelSmall,

                    color = colors.onSurfaceVariant,

                    textAlign = TextAlign.Center

                )

            }

        }

        cells.chunked(7).forEach { row ->

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {

                row.forEach { cell ->

                    val steps = byDay[cell.date] ?: 0L

                    val isSelected = selected == cell.date

                    val met = steps >= goal

                    val background = when {

                        isSelected -> colors.primary

                        !cell.inMonth -> Color.Transparent

                        met -> colors.primary.copy(alpha = 0.18f)

                        else -> colors.onSurfaceVariant.copy(alpha = 0.10f)

                    }

                    val contentColor = when {

                        isSelected -> colors.onPrimary

                        !cell.inMonth -> colors.onSurfaceVariant.copy(alpha = 0.45f)

                        met -> colors.primary

                        else -> colors.onSurface

                    }

                    Box(

                        modifier = Modifier

                            .weight(1f)

                            .height(46.dp)

                            .clip(RoundedCornerShape(8.dp))

                            .background(background)

                            .clickable { onSelect(cell.date) },

                        contentAlignment = Alignment.Center

                    ) {

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {

                            Text("${cell.date.dayOfMonth}", style = MaterialTheme.typography.labelSmall, color = contentColor)

                            if (cell.inMonth) {

                                Text(

                                    fmt.format(steps),

                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),

                                    color = contentColor,

                                    maxLines = 1,

                                    softWrap = false

                                )

                            }

                        }

                    }

                }

            }

        }

    }

}



@Composable

private fun DayDetail(

    day: DaySteps?,

    goal: Long,

    weightKg: Double?,

    fmt: java.text.NumberFormat,

    colors: ColorScheme

) {

    val selected = day ?: return

    val distanceKm = StepsMath.estimateDistanceKm(selected.steps)

    val kcal = StepsMath.estimateCalories(selected.steps, weightKg)

    val fraction = StepsMath.goalProgress(selected.steps, goal)

    val locale = if (LocalAppLanguage.current == AppLanguage.ENGLISH) Locale.ENGLISH else Locale("es", "ES")

        val dateFormat = remember(locale) { java.time.format.DateTimeFormatter.ofPattern("d MMMM yyyy", locale) }

        Surface(shape = RoundedCornerShape(16.dp), color = colors.surfaceVariant, tonalElevation = 0.dp) {

            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {

                Text(

                    text = dateFormat.format(selected.date),

                style = MaterialTheme.typography.labelLarge,

                fontWeight = FontWeight.SemiBold,

                color = colors.onSurface

            )

            Text(

                text = localized("%s pasos · %s de la meta (%s%%)",

                    LocaleNumbers.steps(locale, selected.steps),

                    LocaleNumbers.steps(locale, selected.steps.coerceAtMost(goal)),

                    ((fraction * 100).toInt())),

                style = MaterialTheme.typography.bodyMedium,

                color = colors.onSurface

            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                StepMetric("Distancia", LocaleNumbers.distanceKm(locale, distanceKm), modifier = Modifier.weight(1f))

                StepMetric("kcal", LocaleNumbers.kcal(locale, kcal.toLong()), modifier = Modifier.weight(1f))

            }

            LinearProgressIndicator(

                progress = { fraction },

                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),

                color = colors.primary,

                trackColor = colors.onSurfaceVariant.copy(alpha = 0.25f)

            )

        }

    }

}



@Composable

private fun StepMetric(

    label: String,

    value: String,

    modifier: Modifier = Modifier

) {

    Surface(

        modifier = modifier,

        shape = RoundedCornerShape(14.dp),

        color = MaterialTheme.colorScheme.surfaceVariant

    ) {

        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {

            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)

        }

    }

}



@Composable

private fun StepsWeekChart(

    days: List<DaySteps>,

    goal: Long,

    selected: LocalDate?,

    onSelect: (LocalDate) -> Unit,

    primary: Color,

    onSurface: Color,

    onSurfaceVariant: Color

) {

    val max = maxOf(goal, days.maxOfOrNull { it.steps } ?: 0L)

    val labels = listOf("L", "M", "X", "J", "V", "S", "D")

    val fmt = remember { NumberFormat.getIntegerInstance(Locale("es", "ES")) }

    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {

        days.forEach { day ->

            val isToday = day == days.lastOrNull()

            val isSelected = selected == day.date

            val met = day.steps >= goal

            val height = ((day.steps.toDouble() / max.toDouble()) * 64).dp.coerceAtLeast(4.dp)

            Column(

                modifier = Modifier

                    .weight(1f)

                    .clickable { onSelect(day.date) },

                horizontalAlignment = Alignment.CenterHorizontally,

                verticalArrangement = Arrangement.spacedBy(4.dp)

            ) {

                Box(Modifier.fillMaxWidth().height(64.dp), contentAlignment = Alignment.BottomCenter) {

                    Box(

                        Modifier

                            .fillMaxWidth()

                            .height(height)

                            .clip(RoundedCornerShape(3.dp))

                            .background(

                                when {

                                    isSelected -> primary

                                    met -> primary.copy(alpha = 0.65f)

                                    else -> onSurfaceVariant.copy(alpha = 0.35f)

                                }

                            )

                    )

                }

                Text(

                    text = if (isToday) "${labels[(day.date.dayOfWeek.value - 1).coerceIn(0, 6)]} · Hoy" else labels[(day.date.dayOfWeek.value - 1).coerceIn(0, 6)],

                    style = MaterialTheme.typography.labelSmall,

                    color = if (isSelected) onSurface else onSurfaceVariant

                )

                Text(

                    text = fmt.format(day.steps),

                    style = MaterialTheme.typography.labelSmall,

                    color = if (isSelected) onSurface else onSurfaceVariant,

                    maxLines = 1

                )

            }

        }

    }

}



@Composable

@OptIn(ExperimentalMaterial3Api::class)

private fun ProgressTab(

    database: GymTrackerDatabase,

    prefs: android.content.SharedPreferences,

    userId: Long,

    userName: String,

    onStartWorkout: () -> Unit,

    onOpenProfile: () -> Unit,

    syncManager: SyncManager

) {

    var showRanked by remember { mutableStateOf(false) }

    val machines by database.machineDao().getAllMachines().observeAsState(emptyList())

    val allSets by produceState<List<WorkoutSetEntity>>(initialValue = emptyList(), database, userId) {

        value = database.workoutSetDao().getAllWorkoutSetsForUser(userId)

    }

    val machineNames = remember(machines) { machines.associate { it.id to it.name } }

    val totalVolume = remember(allSets) {

        allSets.sumOf { it.volumeKg() }

    }

    val sessionDays = remember(allSets) { allSets.map { it.date / 86_400_000L }.distinct().size }

    val totalSets = remember(allSets) { allSets.sumOf { it.setsCompleted } }

    val bestEntry = remember(allSets) {

        allSets.maxByOrNull { it.volumeKg() }

    }

    val bestWeight = remember(allSets) { allSets.maxOfOrNull { it.weightKg } ?: 0 }

    val bestRepsLabel = bestEntry?.let { entry ->

        if (entry.repsPerSetCsv.isNotBlank()) entry.repsPerSetCsv.replace(",", " / ")

        else "${entry.reps ?: 1} × ${entry.setsCompleted} series"

    } ?: ""

    val weeks = remember(allSets) { weeklyVolumes(allSets, 8) }

    val machineIds = remember(allSets) { allSets.map { it.machineId }.distinct().sorted() }

    var selectedId by remember(machineIds) { mutableStateOf(machineIds.firstOrNull() ?: -1L) }



    LaunchedEffect(machineIds) {

            if (selectedId !in machineIds) selectedId = machineIds.firstOrNull() ?: -1L

        }



        val user by produceState<UserEntity?>(null, database, userId) {

            value = database.userDao().getUserById(userId)

        }

        var bodyBack by remember { mutableStateOf(false) }

        var bodyWindow by remember { mutableIntStateOf(7) }

        var selectedMuscle by remember { mutableStateOf<Muscle?>(null) }

        val scope = rememberCoroutineScope()

        val userSex = user?.sex?.takeIf { it == "male" || it == "female" || it == "other" }

        var bodySex by remember(userSex) { mutableStateOf(userSex ?: "") }



        // A rear-only muscle (e.g. GLUTES) must not stay highlighted when

        // the user switches to the front view.

        LaunchedEffect(bodyBack, bodySex) { selectedMuscle = null }

        var showSexPrompt by remember(userSex) { mutableStateOf(userSex != "male" && userSex != "female") }

        fun saveSex(sex: String) {

            scope.launch {

                val current = user ?: return@launch

                database.userDao().updateUser(current.copy(sex = sex))

            }

        }

        val machinesById = remember(machines) { machines.associate { it.id to it } }

        val heat = remember(allSets, machinesById, bodyWindow) {

                    runCatching { muscleSnapshot(allSets, machinesById, bodyWindow) }

                        .getOrElse {

                            HeatSnapshot(

                                windowDays = bodyWindow,

                                muscles = emptyMap(),

                                totalVolumeKg = 0L,

                                totalSets = 0,

                                lastDate = null

                            )

                        }

                }

                val previousSets = remember(allSets, bodyWindow) {

                    val cutoff = System.currentTimeMillis() - bodyWindow * 86_400_000L

                    allSets.filter { it.date < cutoff }

                }

                val previousHeat = remember(previousSets, machinesById, bodyWindow) {

                    runCatching { muscleSnapshot(previousSets, machinesById, bodyWindow, System.currentTimeMillis()) }

                        .getOrElse {

                            HeatSnapshot(

                                windowDays = bodyWindow,

                                muscles = emptyMap(),

                                totalVolumeKg = 0L,

                                totalSets = 0,

                                lastDate = null

                            )

                        }

                }

                val period = remember(heat, previousHeat) { comparePeriod(heat, previousHeat) }

                val recovery = remember(allSets, machinesById) {

                    recoverySnapshot(allSets, machinesById, System.currentTimeMillis())

                }

                var mapMode by remember { mutableStateOf(MuscleMapMode.VOLUME) }

                var detailMachineId by remember { mutableStateOf<Long?>(null) }

                var logMachine by remember { mutableStateOf<MachineEntity?>(null) }

                var showReport by remember { mutableStateOf(false) }

                var reportSessionSets by remember { mutableStateOf<List<WorkoutSetEntity>>(emptyList()) }

                var reportTitle by remember { mutableStateOf("Resumen semanal") }

                var reportWeekStart by remember { mutableStateOf(getWeekStartMillis()) }

        val goal = remember(user?.fitnessGoal) { goalKey(user?.fitnessGoal) }

        val recs = remember(heat, goal) {

            runCatching { recommendations(heat, goal) }.getOrElse { emptyList() }

        }



    val selectedSets = remember(allSets, selectedId) {

        if (selectedId < 0) emptyList() else allSets.filter { it.machineId == selectedId }

    }

    val points = remember(selectedSets) { exerciseProgress(selectedSets) }

    var windowDays by remember { mutableIntStateOf(0) }

    var tappedIndex by remember(selectedId, windowDays) { mutableIntStateOf(-1) }

    val visiblePoints = remember(points, windowDays) { pointsInWindow(points, windowDays) }

    val tappedPoint = tappedIndex.takeIf { it in visiblePoints.indices }?.let { visiblePoints[it] }

    val visibleVolume = remember(visiblePoints) { visiblePoints.sumOf { it.volumeKg } }

    val selectedName = localized(machineNames[selectedId] ?: localized("Ejercicio"))

    val stepsStore = remember(user?.id, user?.healthConsentAt) { StepsStore() }



    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {

        item {

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {

                Text(

                    localized("Progreso"),

                    style = MaterialTheme.typography.headlineMedium,

                    fontWeight = FontWeight.Bold

                )

                Text(

                    localized("Volumen total, series y evolución de tus ejercicios."),

                    style = MaterialTheme.typography.bodySmall,

                    color = MaterialTheme.colorScheme.onSurfaceVariant

                )



            }

        }

        item(key = "steps-${user?.id ?: 0L}", contentType = "steps") {

            StepsCard(user = user, onOpenProfile = onOpenProfile, store = stepsStore)

        }

        item {

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

                                        MuscleBodyCard(

                                            snapshot = heat,

                                            sex = bodySex,

                                            onSexChange = { new ->

                                                bodySex = new

                                                showSexPrompt = false

                                                saveSex(new)

                                            },

                                            showSexPrompt = showSexPrompt,

                                            onSelectSex = { saveSex(it) },

                                            back = bodyBack,

                            onBackChange = { bodyBack = it },

                            selected = selectedMuscle,

                                                onSelect = { selectedMuscle = it },

                                                windowDays = bodyWindow,

                                                                                                onWindowChange = { bodyWindow = it },

                                                                                                mode = mapMode,

                                                                                                onModeChange = { mapMode = it },

                                                                                                recovery = recovery,

                                                                                                period = period

                                                                                            )

                        MuscleListFallback(heat)

                        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {

                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {

                                Text(localized("Siguiente paso"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)

                                Text(

                                    when (goal) {

                                        GoalKey.GAIN -> localized("Objetivo: ganar masa. Trabaja los grupos con menos volumen y añade 2–4 series.")

                                        GoalKey.LOSE_FAT -> localized("Objetivo: perder grasa. Mantén la fuerza con trabajo full-body y sube el cardio.")

                                        GoalKey.MAINTAIN -> localized("Objetivo: mantener. Una o dos series por grupo conservan el estímulo.")

                                        GoalKey.ENDURANCE -> localized("Objetivo: resistencia. Sube repeticiones y añade cardio regular.")

                                        GoalKey.UNKNOWN -> localized("Añade un objetivo en Perfil para ver recomendaciones ajustadas.")

                                    },

                                    style = MaterialTheme.typography.bodySmall,

                                    color = MaterialTheme.colorScheme.onSurfaceVariant

                                )

                                recs.forEach { rec ->

                                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {

                                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {

                                            Text(localized(rec.muscle.es), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)

                                            Text(

                                                if (rec.sets == 0) localized("Sin series en esta ventana.")

                                                else localized("%s · %s", formatKg(rec.volumeKg), setsLabel(rec.sets)),

                                                style = MaterialTheme.typography.bodySmall,

                                                color = MaterialTheme.colorScheme.onSurfaceVariant

                                            )

                                        }

                                        Text(

                                            when {

                                                rec.sets == 0 -> localized("Empezar")

                                                rec.neglected -> localized("Añadir volumen")

                                                else -> localized("Mantener")

                                            },

                                            style = MaterialTheme.typography.labelMedium,

                                            color = if (rec.neglected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant

                                        )

                                    }

                                }

                            }

                        }

                    }

                }

                if (allSets.isEmpty()) {

                    item {

                        ProgressEmptyState(onStartWorkout = onStartWorkout)

                    }

                } else {

        item {

            Card(

                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(20.dp),

                colors = androidx.compose.material3.CardDefaults.cardColors(

                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.primary

                )

            ) {

                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {

                    Text(localized("VOLUMEN TOTAL"),

                        style = androidx.compose.material3.MaterialTheme.typography.labelSmall,

                        color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary

                    )

                    Text(

                        formatKg(totalVolume),

                        style = androidx.compose.material3.MaterialTheme.typography.displaySmall,

                        fontWeight = FontWeight.Black,

                        color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary

                    )

                    Text(localized("peso × repeticiones × series de todos tus registros"),

                        style = androidx.compose.material3.MaterialTheme.typography.bodySmall,

                        color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary

                    )

                }

            }

        }

        item {

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {

                Card(modifier = Modifier.weight(1.15f), shape = RoundedCornerShape(16.dp)) {

                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {

                        Text(localized("Sesiones"), style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)

                        Text("$sessionDays", style = androidx.compose.material3.MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

                        Text(localized("días con registros"), style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)

                    }

                }

                Card(modifier = Modifier.weight(1f), shape = RoundedCornerShape(16.dp)) {

                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {

                        Text(localized("Series"), style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)

                        Text("$totalSets", style = androidx.compose.material3.MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

                        Text(localized("completadas"), style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)

                    }

                }

            }

        }

        item {

            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {

                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {

                    Row(verticalAlignment = Alignment.CenterVertically) {

                        Text(localized("Volumen semanal"),

                            modifier = Modifier.weight(1f),

                            style = androidx.compose.material3.MaterialTheme.typography.titleMedium,

                            fontWeight = FontWeight.SemiBold

                        )

                        Text(localized("8 semanas"), style = androidx.compose.material3.MaterialTheme.typography.labelMedium, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)

                    }

                    WeeklyVolumeChart(weeks)

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {

                        Text(

                            localized("Semana actual: %s", formatKg(weeks.last().volumeKg)),

                            style = androidx.compose.material3.MaterialTheme.typography.bodySmall,

                            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant

                        )

                        Text(

                            localized("8 semanas: %s", formatKg(weeks.sumOf { it.volumeKg })),

                            style = androidx.compose.material3.MaterialTheme.typography.bodySmall,

                            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant

                        )

                    }

                    Text(localized("La barra más alta es la semana con más volumen. La última es la semana en curso."),

                        style = androidx.compose.material3.MaterialTheme.typography.bodySmall,

                        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant

                    )

                }

            }

        }

        item {

            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {

                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {

                    Text(localized("Progreso por ejercicio"), style = androidx.compose.material3.MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                        items(machineIds, key = { id -> id }, contentType = { "machineChip" }) { id ->

                            PillChip(

                                label = localized(machineNames[id] ?: localized("Ejercicio")),

                                selected = id == selectedId,

                                onClick = { selectedId = id; detailMachineId = id }

                            )

                        }

                    }

                    Text(selectedName, style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)

                    if (visiblePoints.isEmpty()) {

                        Text(localized("Sin registros en este periodo."), style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)

                    } else {

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                            val windows = listOf(0 to localized("Todo"), 7 to localized("7 días"), 30 to localized("30 días"))

                            windows.forEach { (days, label) ->

                                PillChip(

                                    label = label,

                                    selected = windowDays == days,

                                    onClick = { windowDays = days; tappedIndex = -1 }

                                )

                            }

                        }

                        Text(localized("Mejor peso por día"), style = androidx.compose.material3.MaterialTheme.typography.labelSmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)

                        ExerciseProgressChart(visiblePoints, onPointIndex = { tappedIndex = it })

                        tappedPoint?.let { point ->

                            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {

                                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {

                                    Text(formatDate(point.date), style = androidx.compose.material3.MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)

                                    Text(localized("Mejor peso: %s kg · Volumen: %s", point.bestWeightKg, formatKg(point.volumeKg)), style = androidx.compose.material3.MaterialTheme.typography.bodySmall)

                                    Text(localized("Estimado 1RM: %s", formatKg(point.bestE1rmKg)), style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)

                                }

                            }

                        }

                        val improvement = improvementKg(visiblePoints)

                        Text(

                            if (improvement == null) localized("Único registro en este periodo.")

                            else if (improvement >= 0) "+${formatKg(improvement)} desde ${formatShortDate(visiblePoints.first().date)}"

                            else "${formatKg(kotlin.math.abs(improvement))} menos que en ${formatShortDate(visiblePoints.first().date)}",

                            style = androidx.compose.material3.MaterialTheme.typography.bodySmall,

                            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant

                        )

                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {

                            Column(Modifier.weight(1f)) {

                                Text(localized("Mejor peso"), style = androidx.compose.material3.MaterialTheme.typography.labelSmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)

                                Text("${visiblePoints.maxOfOrNull { it.bestWeightKg } ?: 0} kg", style = androidx.compose.material3.MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                            }

                            Column(Modifier.weight(1f)) {

                                Text(localized("Volumen"), style = androidx.compose.material3.MaterialTheme.typography.labelSmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)

                                Text(formatKg(visibleVolume), style = androidx.compose.material3.MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                            }

                            Column(Modifier.weight(1f)) {

                                Text(localized("Último registro"), style = androidx.compose.material3.MaterialTheme.typography.labelSmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)

                                Text(formatDate(visiblePoints.last().date), style = androidx.compose.material3.MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)

                            }

                        }

                    }

                }

            }

        }

        item {

            bestEntry?.let { entry ->

                Text(

                    localized(
                        "Mejor serie: %s kg · %s · mejor peso absoluto: %s kg",
                        entry.weightKg,
                        bestRepsLabel,
                        bestWeight
                    ),

                    style = androidx.compose.material3.MaterialTheme.typography.bodySmall,

                    color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant

                )

            }

        }

        item {

            val widgetContext = androidx.compose.ui.platform.LocalContext.current

            androidx.compose.runtime.LaunchedEffect(allSets) {

                com.example.gymtracker.HomeAppWidgetProvider.updateAll(widgetContext)

            }

            com.example.gymtracker.beta24.Beta24ProgressCard(

                database = database,

                userId = userId,

                machineNames = machineNames,

                allSets = allSets

            )

        }

    }

}



    detailMachineId?.let { id ->

                val exerciseSets = remember(id, allSets) { allSets.filter { it.machineId == id } }

                val exerciseName = localized(machineNames[id] ?: localized("Ejercicio"))

                val detail = remember(id, exerciseSets) { exerciseDetail(exerciseSets, id, exerciseName) }

                ExerciseDetailSheet(

                    detail = detail,

                    sets = exerciseSets,

                    onClose = { detailMachineId = null },

                    onLog = {

                        detailMachineId = null

                        logMachine = machines.firstOrNull { it.id == id }

                    },

                    onShare = {

                        reportSessionSets = exerciseSets

                        reportTitle = exerciseName

                        reportWeekStart = getWeekStartMillis()

                        showReport = true

                    }

                )

            }



            logMachine?.let { machine ->

                WorkoutDialog(

                    database = database,

                    machine = machine,

                    machines = machines,

                    userId = userId,

                    userName = userName,

                    syncManager = syncManager,

                    onPlayVideo = {},

                    onClose = { logMachine = null },

                    onOpenProgress = {}

                )

            }



            if (showReport) {

                ReportShareDialog(

                    visible = true,

                    onDismiss = { showReport = false },

                    sessionSets = reportSessionSets,

                    allSets = allSets,

                    machineNames = machineNames,

                    title = reportTitle,

                    weekStart = reportWeekStart,

                    onResult = {}

                )

            }



            if (showRanked) {

                ModalBottomSheet(onDismissRequest = { showRanked = false }) {

                    RankedTab(database, prefs, userId, userName)

                }

            }

        }



@Composable

@OptIn(ExperimentalLayoutApi::class)

private fun ProfileTab(



    database: GymTrackerDatabase,

    darkTheme: Boolean,

    prefs: android.content.SharedPreferences,

    userId: Long,

    userName: String,

    onLogout: () -> Unit,

    syncManager: SyncManager,

    onEditPlan: () -> Unit,

        onDeleteAccount: () -> Unit,

        onLanguageChange: (AppLanguage) -> Unit,

        onThemeChange: (Boolean) -> Unit,

    designTheme: DesignTheme,

    onDesignChange: (DesignTheme) -> Unit,

    onLayoutChange: (LayoutConfig) -> Unit = { }

    ) {

    var showDesign by remember { mutableStateOf(false) }

    var showRankedPrompts by remember(prefs) { mutableStateOf(prefs.getBoolean("ranked_prompts_enabled", true)) }
    var showRpeRir by remember(prefs) { mutableStateOf(prefs.getBoolean("show_rpe_rir", false)) }


    var layoutConfig by remember { mutableStateOf(LayoutConfig.load(prefs)) }

    val language = LocalAppLanguage.current

    var showDeleteDialog by remember { mutableStateOf(false) }

    var showConsentDialog by remember { mutableStateOf(false) }

    var showRevokeDialog by remember { mutableStateOf(false) }

    var showLicenses by remember { mutableStateOf(false) }
    var showFullLicenses by remember { mutableStateOf(false) }

    var user by remember { mutableStateOf<UserEntity?>(null) }

    var name by remember(user) { mutableStateOf(user?.name ?: "") }

    var weight by remember(user) { mutableStateOf(user?.weightKg?.toString() ?: "") }

    var height by remember(user) { mutableStateOf(user?.heightCm?.toString() ?: "") }

    var age by remember(user) { mutableStateOf(user?.age?.toString() ?: "") }

    var sex by remember(user) { mutableStateOf(user?.sex ?: "") }

    var activity by remember(user) { mutableStateOf(user?.activityLevel ?: "") }

    var goal by remember(user) { mutableStateOf(FitnessGoal.from(user?.fitnessGoal)?.key ?: "muscle") }

    var saving by remember { mutableStateOf(false) }

    var message by remember { mutableStateOf("") }

    var syncing by remember { mutableStateOf(false) }

        var syncMessage by remember { mutableStateOf<String?>(null) }

        // Surface a failure from a previous (automatic or manual) sync: the

        // manager persists it in prefs and the card never read it before.

        var syncError by remember { mutableStateOf(syncManager.lastError()) }

        var lastSync by remember { mutableStateOf(syncManager.lastSyncMillis()) }

        var dirty by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    val context = LocalContext.current



    fun isOnline(): Boolean {

        val connectivity = context.getSystemService(android.content.Context.CONNECTIVITY_SERVICE) as? android.net.ConnectivityManager

        val network = connectivity?.activeNetwork ?: return false

        val capabilities = connectivity.getNetworkCapabilities(network) ?: return false

        return capabilities.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)

    }

    fun doManualSync() {

        scope.launch {

            if (!syncManager.isAvailable()) {

                syncMessage = localized("La sincronización requiere una sesión de Firebase válida.")

                return@launch

            }

            if (!isOnline()) {

                syncMessage = localized("Pendiente de red (guardado en local)")

                return@launch

            }

            syncing = true

            syncMessage = null

            syncError = null

            val state = SyncState()

            val result = runSync(

                state,

                45_000L,

                block = { syncManager.syncAll(userId, includeProfile = true) },

                onTimeout = { localized("La sincronización tardó demasiado. Revisa tu conexión e inténtalo de nuevo.") },

                onError = { e ->

                    if (e is java.net.UnknownHostException || e is java.net.SocketTimeoutException) {

                        localized("Pendiente de red (guardado en local)")

                    } else {

                        e.message ?: localized("No se pudo sincronizar.")

                    }

                }

            )

            syncing = false

            val synced = result.value

            when {

                synced?.skipped == true -> {

                    // Nothing was written: never report success or stamp the time.

                    syncError = localized("No hay sesión de Firebase, así que la sincronización se omitió y nada se subió. Inicia sesión con Google e inténtalo de nuevo.")

                }

                synced != null && synced.ok -> {

                    syncMessage = localized("Sincronización completada (%s series nuevas, %s enviadas)", synced.pulledSets.toString(), synced.pushedSets.toString())

                    lastSync = syncManager.lastSyncMillis()

                    val fresh = database.userDao().getUserById(userId)

                    if (fresh != null) {

                        user = fresh

                        name = fresh.name

                        weight = fresh.weightKg?.toString() ?: ""

                        height = fresh.heightCm?.toString() ?: ""

                        age = fresh.age?.toString() ?: ""

                        sex = fresh.sex ?: ""

                        activity = fresh.activityLevel ?: ""

                        goal = fresh.fitnessGoal ?: goal

                        dirty = false

                    }

                }

                else -> {

                    syncError = synced?.error ?: result.error ?: localized("No se pudo sincronizar.")

                }

            }

        }

    }



    var backupMessage by remember { mutableStateOf("") }

    var healthDays by remember { mutableStateOf<List<DaySteps>>(emptyList()) }

    var healthState by remember { mutableStateOf<HealthState>(HealthState.Unavailable) }

    var healthLoading by remember { mutableStateOf(false) }

    var healthMessage by remember { mutableStateOf("") }

    var healthAvailability by remember { mutableStateOf(HealthConnectManager.Availability.AVAILABLE) }



    fun refreshHealth() {

        scope.launch {

            healthLoading = true

            healthMessage = ""

            try {

                val client = HealthConnectManager.client(context)

                if (client == null) {

                    healthAvailability = HealthConnectManager.availability(context)

                    healthState = HealthState.Unavailable

                } else {

                    healthAvailability = HealthConnectManager.Availability.AVAILABLE

                    val granted = client.permissionController.getGrantedPermissions()

                    if (HealthConnectManager.stepsPermission !in granted) {

                        healthState = HealthState.NoPermission

                    } else {

                        healthDays = HealthConnectManager.recentDays(client, 7)

                        healthState = HealthState.Ready

                    }

                }

            } catch (e: Exception) {

                healthState = HealthState.Error(e.message ?: "No se pudo leer Health Connect")

            } finally {

                healthLoading = false

            }

        }

    }



    val healthPermissionLauncher = rememberLauncherForActivityResult(

        PermissionController.createRequestPermissionResultContract()

    ) { granted ->

        if (HealthConnectManager.stepsPermission in granted) refreshHealth()

        else {

            healthState = HealthState.NoPermission

            healthMessage = localized("Sin permiso de lectura de pasos no se muestran datos.")

        }

    }



    LaunchedEffect(userId, user?.healthConsentAt) {

        if ((user?.healthConsentAt ?: 0L) > 0L) refreshHealth()

    }



    val exportJsonLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(BackupJson.MIME)) { uri ->

        if (uri == null) {

            backupMessage = "Exportación cancelada."

            return@rememberLauncherForActivityResult

        }

        scope.launch {

            try {

                val current = database.userDao().getUserById(userId) ?: error("Sin perfil")

                val machines = database.machineDao().getAllMachinesAsync()

                val sets = database.workoutSetDao().getAllWorkoutSetsForUser(userId)

                val text = BackupJson.document(current, machines, sets)

                val stream = context.contentResolver.openOutputStream(uri)

                if (stream == null) error(localized("No se pudo abrir el archivo"))

                stream.use { it.write(text.toByteArray(Charsets.UTF_8)) }

                backupMessage = "Copia JSON guardada con ${sets.size} series y ${machines.size} ejercicios."

            } catch (e: Exception) {

                backupMessage = "No se pudo exportar JSON: ${e.message}"

            }

        }

    }



    val importJsonLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->

        if (uri == null) return@rememberLauncherForActivityResult

        scope.launch {

            try {

                val text = context.contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) }

                    ?: error(localized("No se pudo leer el archivo"))

                val current = database.userDao().getUserById(userId) ?: error("Sin perfil")

                val result = BackupJson.import(text, database, current)

                val fresh = database.userDao().getUserById(userId)

                if (fresh != null) {

                    user = fresh

                    name = fresh.name

                    weight = fresh.weightKg?.toString() ?: ""

                    height = fresh.heightCm?.toString() ?: ""

                    age = fresh.age?.toString() ?: ""

                    sex = fresh.sex ?: ""

                    activity = fresh.activityLevel ?: ""

                    goal = fresh.fitnessGoal ?: goal

                    dirty = false

                }

                if (syncManager.isAvailable()) {

                    syncManager.pushPendingSets(userId)

                    syncManager.pushProfile(userId)

                }

                backupMessage = buildString {

                    append("${result.addedSets} series y ${result.addedMachines} ejercicios añadidos.")

                    if (result.profileUpdated) append(" Perfil actualizado.")

                    if (result.healthRestored) append(localized(" Datos de salud restaurados."))

                    if (result.skippedHealth) append(localized(" Salud no restaurada: falta consentimiento."))

                }

            } catch (e: Exception) {

                backupMessage = "No se pudo importar JSON: ${e.message}"

            }

        }

    }



    val photoLauncher = rememberLauncherForActivityResult(

        ActivityResultContracts.OpenDocument()

    ) { uri ->

        if (uri == null) return@rememberLauncherForActivityResult

        scope.launch {

            saving = true

            try {

                val current = database.userDao().getUserById(userId) ?: error("Sin perfil")

                val mime = context.contentResolver.getType(uri)

                if (mime == null || !mime.startsWith("image/")) error("La selección no es una imagen.")

                val dir = File(context.filesDir, "avatars").apply { mkdirs() }

                val ext = when (mime) {

                    "image/png" -> "png"

                    "image/webp" -> "webp"

                    "image/gif" -> "gif"

                    else -> "jpg"

                }

                val file = File(dir, "avatar_$userId.$ext")

                context.contentResolver.openInputStream(uri)?.use { input ->

                    file.outputStream().use { output -> input.copyTo(output) }

                } ?: error("No se pudo leer la imagen")

                val oldAvatar = current.avatarUrl

                val updated = current.copy(avatarUrl = file.absolutePath)

                database.userDao().updateUser(updated)

                if (oldAvatar != null && oldAvatar != file.absolutePath &&

                    !oldAvatar.startsWith("http://") && !oldAvatar.startsWith("https://")

                ) {

                    runCatching { File(oldAvatar).delete() }

                }

                user = updated

                dirty = false

                message = localized("Foto de perfil actualizada.")

            } catch (e: Exception) {

                message = "No se pudo actualizar la foto: ${e.message}"

            } finally {

                saving = false

            }

        }

    }



    fun clearAvatar() {

        val current = user ?: return

        scope.launch {

            saving = true

            try {

                val updated = current.copy(avatarUrl = null)

                database.userDao().updateUser(updated)

                user = updated

                dirty = false

                message = localized("Foto de perfil eliminada.")

            } catch (e: Exception) {

                message = "No se pudo quitar la foto: ${e.message}"

            } finally {

                saving = false

            }

        }

    }



    fun useAppIconAvatar() {

        val current = user ?: return

        scope.launch {

            saving = true

            try {

                val dir = File(context.filesDir, "avatars").apply { mkdirs() }

                // Versioned name: a fixed path would keep serving the previous

                // bitmap from Coil's disk cache after the icon is replaced.

                val version = runCatching {

                    context.packageManager.getPackageInfo(context.packageName, 0).versionCode

                }.getOrDefault(1)

                val file = File(dir, "avatar_appicon_v$version.webp")

                // Drop the legacy cached avatar so a stale angel can never show up.

                runCatching { File(dir, "avatar_appicon.webp").delete() }

                val drawable = ContextCompat.getDrawable(context, R.drawable.app_icon_avatar)

                    ?: error("No se pudo leer el icono")

                val avatarWidth = drawable.intrinsicWidth.takeIf { it > 0 } ?: 512

                val avatarHeight = drawable.intrinsicHeight.takeIf { it > 0 } ?: 512

                val bitmap = Bitmap.createBitmap(avatarWidth, avatarHeight, Bitmap.Config.ARGB_8888)

                val canvas = Canvas(bitmap)

                drawable.setBounds(0, 0, avatarWidth, avatarHeight)

                drawable.draw(canvas)

                val oldAvatar = current.avatarUrl

                val out = file.outputStream()

                try {

                    if (!bitmap.compress(Bitmap.CompressFormat.WEBP, 90, out)) {

                        error("No se pudo guardar el icono")

                    }

                } finally {

                    out.close()

                }

                val updated = current.copy(avatarUrl = file.absolutePath)

                database.userDao().updateUser(updated)

                if (oldAvatar != null && oldAvatar != file.absolutePath &&

                    !oldAvatar.startsWith("http://") && !oldAvatar.startsWith("https://")

                ) {

                    runCatching { File(oldAvatar).delete() }

                }

                user = updated

                dirty = false

                message = localized("Foto de perfil actualizada.")

            } catch (e: Exception) {

                message = "No se pudo usar el icono: ${e.message}"

            } finally {

                saving = false

            }

        }

    }



    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(BackupCsv.MIME)) { uri ->

        if (uri == null) {

            backupMessage = "Exportación cancelada."

            return@rememberLauncherForActivityResult

        }

        scope.launch {

            try {

                val sets = database.workoutSetDao().getAllWorkoutSetsForUser(userId)

                val names = database.machineDao().getAllMachinesAsync().associate { it.id to it.name }

                val text = BackupCsv.document(sets, names)

                val stream = context.contentResolver.openOutputStream(uri)

                if (stream == null) error(localized("No se pudo abrir el archivo"))

                stream.use { it.write(text.toByteArray(Charsets.UTF_8)) }

                backupMessage = "Copia guardada con ${sets.size} series."

            } catch (e: Exception) {

                backupMessage = "No se pudo exportar: ${e.message}"

            }

        }

    }



    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->

        if (uri == null) return@rememberLauncherForActivityResult

        scope.launch {

            try {

                val text = context.contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) }

                    ?: error(localized("No se pudo leer el archivo"))

                val names = database.machineDao().getAllMachinesAsync().associate { it.name to it.id }

                val seen = database.workoutSetDao().getAllWorkoutSetsForUser(userId)

                    .map { it.date to it.machineId to it.weightKg to it.repsPerSetCsv }.toHashSet()

                var added = 0

                text.lineSequence().drop(1).forEach { line ->

                    if (line.isBlank()) return@forEach

                    val row = BackupCsv.parseLine(line) ?: return@forEach

                    val machineId = names[row.machine] ?: return@forEach

                    val key = row.date to machineId to row.weightKg to row.repsPerSetCsv

                    if (key in seen) return@forEach

                    seen.add(key)

                    database.workoutSetDao().insertWorkoutSet(

                        WorkoutSetEntity(

                            userId = userId,

                            machineId = machineId,

                            weightKg = row.weightKg,

                            reps = row.reps.takeIf { it > 0 },

                            setsCompleted = row.setsCompleted,

                            repsPerSetCsv = row.repsPerSetCsv,

                            date = row.date,

                            isPersonalRecord = row.isPersonalRecord

                        )

                    )

                    added++

                }

                backupMessage = localized("%s series añadidas desde la copia.", added)

            } catch (e: Exception) {

                backupMessage = "No se pudo importar: ${e.message}"

            }

        }

    }



    LaunchedEffect(userId) {

        val current = database.userDao().getUserById(userId) ?: return@LaunchedEffect

        user = current

        // The app is for 16+. If an under-age account somehow has health data,

        // remove it instead of keeping it on the device or in Firestore.

        if (current.age != null && current.age < 16) {

            val cleared = current.copy(

                weightKg = null,

                heightCm = null,

                age = null,

                sex = null,

                activityLevel = null,

                healthConsentAt = 0L

            )

            database.userDao().updateUser(cleared)

            if (syncManager.isAvailable()) syncManager.pushProfile(userId)

        }

    }



    val currentUser = user

    val typedWeight = weight.toDoubleOrNull()

    val typedHeight = height.toIntOrNull()

    val typedAge = age.toIntOrNull()

    val healthTouched = currentUser == null ||

        weight != (currentUser?.weightKg?.toString() ?: "") ||

        height != (currentUser?.heightCm?.toString() ?: "") ||

        age != (currentUser?.age?.toString() ?: "") ||

        sex != (currentUser?.sex ?: "") ||

        activity != (currentUser?.activityLevel ?: "")

    val wantsHealth = typedWeight != null || typedHeight != null || typedAge != null ||

        sex.isNotBlank() || activity.isNotBlank()

    val hasHealthData = currentUser?.weightKg != null || currentUser?.heightCm != null ||

        currentUser?.age != null || currentUser?.sex != null || currentUser?.activityLevel != null

    val consentActive = (currentUser?.healthConsentAt ?: 0L) > 0L

    val needsConsent = !consentActive && (wantsHealth || hasHealthData)



    fun saveProfile(includeHealth: Boolean) {

        val current = user ?: return

        if (includeHealth) {

            if ((typedWeight != null || typedHeight != null) && typedAge == null) {

                message = localized("Introduce tu edad (16 o más) para guardar peso o altura.")

                return

            }

            if (typedAge != null && typedAge < 16) {

                message = localized("La app es para personas de 16 años o más. No se guardan datos de salud.")

                return

            }

        }

        scope.launch {

            saving = true

            try {

                val newWeight = if (includeHealth) typedWeight else current.weightKg

                val newHeight = if (includeHealth) typedHeight else current.heightCm

                val newAge = if (includeHealth) typedAge else current.age

                val newSex = if (includeHealth) sex.takeIf { it.isNotBlank() } else current.sex

                val newActivity = if (includeHealth) activity.takeIf { it.isNotBlank() } else current.activityLevel

                val allHealthCleared = includeHealth && newWeight == null && newHeight == null &&

                    newAge == null && newSex == null && newActivity == null

                val updated = current.copy(

                    name = name.trim().ifBlank { current.name },

                    weightKg = newWeight,

                    heightCm = newHeight,

                    age = newAge,

                    sex = newSex,

                    activityLevel = newActivity,

                    fitnessGoal = goal.ifBlank { "muscle" },

                    healthConsentAt = if (includeHealth && !allHealthCleared) System.currentTimeMillis() else 0L

                )

                database.userDao().updateUser(updated)

                user = updated

                name = updated.name

                weight = updated.weightKg?.toString() ?: ""

                height = updated.heightCm?.toString() ?: ""

                age = updated.age?.toString() ?: ""

                sex = updated.sex ?: ""

                activity = updated.activityLevel ?: ""

                goal = updated.fitnessGoal ?: goal

                dirty = false

                message = if (updated.healthConsentAt > 0L) {

                    localized("Cambios guardados con consentimiento de datos de salud.")

                } else {

                    localized("Cambios guardados. Datos de salud no guardados.")

                }

            } catch (e: Exception) {

                message = "No se pudo guardar: ${e.message}"

            } finally {

                saving = false

            }

            if (syncManager.isAvailable()) {

                scope.launch {

                    val result = withTimeoutOrNull(15_000) { syncManager.pushProfile(userId) }

                    if (result?.error != null) {

                        message = "Guardado en este teléfono, pero no se pudo sincronizar: ${result.error}"

                    }

                }

            }

        }

    }



    fun requestSave() {

        if (needsConsent) {

            showConsentDialog = true

        } else {

            saveProfile(includeHealth = consentActive && healthTouched)

        }

    }



    fun revokeHealthConsent() {

        val current = user ?: return

        scope.launch {

            saving = true

            try {

                val updated = current.copy(

                    weightKg = null,

                    heightCm = null,

                    age = null,

                    sex = null,

                    activityLevel = null,

                    healthConsentAt = 0L

                )

                database.userDao().updateUser(updated)

                user = updated

                weight = ""

                height = ""

                age = ""

                sex = ""

                activity = ""

                goal = updated.fitnessGoal ?: goal

                dirty = false

                message = localized("Consentimiento retirado. Datos de salud borrados del teléfono.")

            } catch (e: Exception) {

                message = "No se pudo retirar el consentimiento: ${e.message}"

            } finally {

                saving = false

            }

            if (syncManager.isAvailable()) {

                scope.launch {

                    val result = withTimeoutOrNull(15_000) { syncManager.pushProfile(userId) }

                    if (result?.error != null) {

                        message = "Consentimiento retirado en el teléfono, pero falló la sincronización: ${result.error}. Revisa tu conexión y pulsa de nuevo para borrar los datos del servidor."

                    }

                }

            }

        }

    }



    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {

        item {

            Text(localized("Perfil"), style = androidx.compose.material3.MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

        }

        item {

            PlanOverviewCard(

                plan = UserPlan.from(user),

                onEdit = onEditPlan

            )

        }

        item {

            Card(

                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(12.dp),

                onClick = { showDesign = true }

            ) {

                Row(

                    modifier = Modifier.padding(16.dp),

                    verticalAlignment = Alignment.CenterVertically,

                    horizontalArrangement = Arrangement.spacedBy(8.dp)

                ) {

                    Text(

                        text = localized("Diseño y estructura"),

                        style = MaterialTheme.typography.titleMedium,

                        fontWeight = FontWeight.SemiBold,

                        modifier = Modifier.weight(1f)

                    )

                    Text("⋮", style = MaterialTheme.typography.titleMedium)

                }

            }

        }

        item {

            if (showDesign) {

                DesignEditorSheet(

                    config = layoutConfig,

                    onConfigChange = { c -> LayoutConfig.save(prefs, c); layoutConfig = c; onLayoutChange(c) },

                    onDismiss = { showDesign = false }

                )

            }

        }



        item {

            Card(

                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(12.dp)

            ) {

                Row(

                    modifier = Modifier.padding(16.dp),

                    verticalAlignment = Alignment.CenterVertically,

                    horizontalArrangement = Arrangement.spacedBy(12.dp)

                ) {

                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {

                        Text(localized("Ranked / escuadras"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)

                        Text(localized("Mostrar avisos de grupo en la sesión de registro."),

                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    }

                    Switch(

                        checked = showRankedPrompts,

                        onCheckedChange = { checked ->

                            showRankedPrompts = checked

                            prefs.edit().putBoolean("ranked_prompts_enabled", checked).apply()

                        }

                    )

                }

            }

        }



        item {

            Card(

                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(12.dp)

            ) {

                Row(

                    modifier = Modifier.padding(16.dp),

                    verticalAlignment = Alignment.CenterVertically,

                    horizontalArrangement = Arrangement.spacedBy(12.dp)

                ) {

                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {

                        Text(localized("Show RPE/RIR"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)

                        Text(localized("Muestra RPE/RIR opcional en la sesión de registro (por defecto off)."),

                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    }

                    Switch(

                        checked = showRpeRir,

                        onCheckedChange = { checked ->

                            showRpeRir = checked

                            prefs.edit().putBoolean("show_rpe_rir", checked).apply()

                        }

                    )

                }

            }

        }



        if (!consentActive && (hasHealthData || weight.isNotBlank() || height.isNotBlank() || age.isNotBlank())) {

            item {

                Card(

                    modifier = Modifier.fillMaxWidth(),

                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)

                ) {

                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {

                        Text(localized("Datos de salud: falta tu consentimiento"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)

                        Text(localized("Peso, altura y edad son información relacionada con tu salud. La app solo los guarda o sincroniza con tu consentimiento explícito (art. 9.2.a RGPD). No se usan para publicidad. Puedes retirar el consentimiento cuando quieras."),

                            style = MaterialTheme.typography.bodySmall

                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                            TextButton(onClick = { showConsentDialog = true }) { Text(localized("Aceptar")) }

                            TextButton(onClick = { message = localized("No se han guardado datos de salud.") }) { Text(localized("Ahora no")) }

                        }

                    }

                }

            }

        }



        item {

            Card(modifier = Modifier.fillMaxWidth(), shape = androidx.compose.foundation.shape.RoundedCornerShape(18.dp)) {

                Column(Modifier.padding(16.dp)) {

                    val avatarUrl = user?.avatarUrl

                    val avatarModel = remember(avatarUrl) {

                        when {

                            avatarUrl == null -> null

                            avatarUrl.startsWith("http://") || avatarUrl.startsWith("https://") -> avatarUrl

                            File(avatarUrl).exists() -> File(avatarUrl)

                            else -> null

                        }

                    }

                    Column(

                        modifier = Modifier.fillMaxWidth(),

                        horizontalAlignment = Alignment.CenterHorizontally,

                        verticalArrangement = Arrangement.spacedBy(4.dp)

                    ) {

                        Box(modifier = Modifier.size(120.dp)) {

                            Box(

                                modifier = Modifier

                                    .align(Alignment.Center)

                                    .size(120.dp)

                                    .clip(CircleShape)

                                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),

                                contentAlignment = Alignment.Center

                            ) {

                                if (avatarModel != null) {

                                    AsyncImage(

                                        model = avatarModel,

                                        contentDescription = localized("Foto de perfil"),

                                        modifier = Modifier.fillMaxSize(),

                                        contentScale = ContentScale.Crop

                                    )

                                } else {

                                    Icon(

                                        imageVector = Icons.Default.Person,

                                        contentDescription = localized("Foto de perfil"),

                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,

                                        modifier = Modifier.size(48.dp)

                                    )

                                }

                            }

                            Surface(

                                modifier = Modifier

                                    .align(Alignment.BottomEnd)

                                    .size(40.dp),

                                shape = CircleShape,

                                color = MaterialTheme.colorScheme.primary,

                                shadowElevation = 2.dp

                            ) {

                                IconButton(onClick = { photoLauncher.launch(arrayOf("image/*")) }) {

                                    Icon(

                                        imageVector = Icons.Default.Edit,

                                        contentDescription = localized("Editar foto"),

                                        tint = MaterialTheme.colorScheme.onPrimary,

                                        modifier = Modifier.size(20.dp)

                                    )

                                }

                            }

                        }

                        Text(

                            text = localized("Hola, %s", user?.name ?: userName),

                            style = androidx.compose.material3.MaterialTheme.typography.titleLarge,

                            fontWeight = FontWeight.Bold

                        )

                        Text(

                            text = if (user?.provider == "google") localized("Cuenta de Google") else localized("Correo electrónico"),

                            style = androidx.compose.material3.MaterialTheme.typography.bodySmall,

                            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant

                        )

                        Text(user?.email ?: "", style = androidx.compose.material3.MaterialTheme.typography.bodySmall)

                        FlowRow(

                            horizontalArrangement = Arrangement.spacedBy(4.dp),

                            verticalArrangement = Arrangement.Center

                        ) {

                            TextButton(onClick = { photoLauncher.launch(arrayOf("image/*")) }) { Text(localized("Editar foto")) }

                            TextButton(onClick = { useAppIconAvatar() }) { Text(localized("Usar icono de la app")) }

                            if (avatarModel != null) {

                                TextButton(onClick = { clearAvatar() }) { Text(localized("Quitar foto")) }

                            }

                        }

                    }

                    Spacer(Modifier.height(12.dp))

                    TonalInput(

                        value = name,

                        onValueChange = { name = it; dirty = true },

                        label = localized("Nombre"),

                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh

                    )

                    Spacer(Modifier.height(8.dp))

                    TonalInput(

                        value = weight,

                        onValueChange = { weight = it; dirty = true },

                        label = localized("Peso corporal kg"),

                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh

                    )

                    Spacer(Modifier.height(8.dp))

                    TonalInput(

                        value = height,

                        onValueChange = { height = it; dirty = true },

                        label = localized("Altura cm"),

                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh

                    )

                    Spacer(Modifier.height(8.dp))

                    TonalInput(

                        value = age,

                        onValueChange = { age = it; dirty = true },

                        label = localized("Edad (16+)"),

                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),

                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh

                    )

                    Spacer(Modifier.height(8.dp))

                    Text(

                        text = localized("Sexo"),

                        style = MaterialTheme.typography.labelLarge,

                        fontWeight = FontWeight.Medium,

                        color = MaterialTheme.colorScheme.onSurface,

                        modifier = Modifier.fillMaxWidth()

                    )

                    FlowRow(

                        modifier = Modifier.fillMaxWidth(),

                        horizontalArrangement = Arrangement.spacedBy(8.dp),

                        verticalArrangement = Arrangement.spacedBy(8.dp)

                    ) {

                        PillChip(label = localized("Hombre"), selected = sex == "male", onClick = { sex = "male"; dirty = true })

                        PillChip(label = localized("Mujer"), selected = sex == "female", onClick = { sex = "female"; dirty = true })

                        PillChip(label = localized("Otro"), selected = sex == "other", onClick = { sex = "other"; dirty = true })

                    }

                    Text(

                        text = localized("Actividad diaria"),

                        style = MaterialTheme.typography.labelLarge,

                        fontWeight = FontWeight.Medium,

                        color = MaterialTheme.colorScheme.onSurface,

                        modifier = Modifier.fillMaxWidth()

                    )

                    FlowRow(

                        modifier = Modifier.fillMaxWidth(),

                        horizontalArrangement = Arrangement.spacedBy(8.dp),

                        verticalArrangement = Arrangement.spacedBy(8.dp)

                    ) {

                        PillChip(label = localized("Sedentaria"), selected = activity == "sedentary", onClick = { activity = "sedentary"; dirty = true })

                        PillChip(label = localized("Ligera"), selected = activity == "light", onClick = { activity = "light"; dirty = true })

                        PillChip(label = localized("Moderada"), selected = activity == "moderate", onClick = { activity = "moderate"; dirty = true })

                        PillChip(label = localized("Activa"), selected = activity == "active", onClick = { activity = "active"; dirty = true })

                    }

                    Spacer(Modifier.height(8.dp))

                    Text(

                        text = localized("Objetivo"),

                        style = MaterialTheme.typography.labelLarge,

                        fontWeight = FontWeight.Medium,

                        color = MaterialTheme.colorScheme.onSurface,

                        modifier = Modifier.fillMaxWidth()

                    )

                    FlowRow(

                        modifier = Modifier.fillMaxWidth(),

                        horizontalArrangement = Arrangement.spacedBy(8.dp),

                        verticalArrangement = Arrangement.spacedBy(8.dp)

                    ) {

                        PillChip(

                            label = localized("Ganar músculo"),

                            selected = goal == "muscle",

                            onClick = { goal = "muscle"; dirty = true }

                        )

                        PillChip(

                            label = localized("Perder peso"),

                            selected = goal == "weight_loss",

                            onClick = { goal = "weight_loss"; dirty = true }

                        )

                        PillChip(

                            label = localized("Mantener"),

                            selected = goal == "maintain",

                            onClick = { goal = "maintain"; dirty = true }

                        )

                        PillChip(

                            label = localized("Fuerza"),

                            selected = goal == "strength",

                            onClick = { goal = "strength"; dirty = true }

                        )

                        PillChip(

                            label = localized("Resistencia"),

                            selected = goal == "endurance",

                            onClick = { goal = "endurance"; dirty = true }

                        )

                    }

                    Spacer(Modifier.height(8.dp))

                    Button(

                        onClick = { requestSave() },

                        enabled = user != null && !saving,

                        shape = RoundedCornerShape(LocalLayoutConfig.current.buttonRadius),

                        modifier = Modifier.fillMaxWidth()

                    ) {

                        Text(

                            when {

                                saving -> localized("Guardando...")

                                needsConsent -> localized("Aceptar y guardar")

                                else -> localized("Guardar cambios")

                            }

                        )

                    }

                    if (message.isNotEmpty()) {

                        Text(message, style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.primary)

                    }

                }

            }

        }



        item {

            Card(modifier = Modifier.fillMaxWidth(), shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)) {

                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {

                    Text(localized("Salud y pasos"), fontWeight = FontWeight.SemiBold)

                    val current = user

                    if (!consentActive || current == null) {

                        Text(localized("Para ver el estimador necesitas consentimiento de datos de salud y peso, altura y edad. Los pasos se leen solo si autorizas Health Connect."),

                            style = MaterialTheme.typography.bodySmall

                        )

                    } else {

                        val estimates = HealthMath.estimates(current)

                        val fmt = NumberFormat.getIntegerInstance(Locale("es", "ES"))

                        Text(

                            estimates.bmi?.let { localized("IMC: %s", String.format(if (LocalAppLanguage.current == AppLanguage.ENGLISH) Locale.ENGLISH else Locale("es", "ES"), "%.1f", it)) } ?: localized("Añade peso y altura para ver el IMC."),

                            style = MaterialTheme.typography.titleMedium,

                            fontWeight = FontWeight.SemiBold

                        )

                        if (estimates.tdee != null) {

                            Text(localized("Gasto estimado: %s kcal/día", fmt.format(estimates.tdee)))

                            Text(localized("Objetivo: %s kcal/día", fmt.format(estimates.target ?: 0.0)))

                            Text(

                                localized("Proteína: %s–%s g/día", fmt.format(estimates.proteinMin ?: 0.0), fmt.format(estimates.proteinMax ?: 0.0))

                            )

                            Text(localized("Estimación con Mifflin-St Jeor y tu actividad; no es consejo médico."),

                                style = MaterialTheme.typography.bodySmall,

                                color = MaterialTheme.colorScheme.onSurfaceVariant

                            )

                        } else {

                            Text(localized("Completa edad (16+), peso y altura para ver el estimador."), style = MaterialTheme.typography.bodySmall)

                        }



                        when {

                            healthLoading -> Text(localized("Leyendo pasos de Health Connect..."), style = MaterialTheme.typography.bodySmall)

                                                        healthState is HealthState.Unavailable -> {

                                                            Text(

                                                                when (healthAvailability) {

                                                                    HealthConnectManager.Availability.NOT_INSTALLED -> localized("Health Connect no está instalado. Ábrela o actívala en los ajustes del sistema para leer pasos.")

                                                                    HealthConnectManager.Availability.TOO_OLD -> localized("Health Connect es demasiado antigua en este teléfono para leer pasos. Actualízala y reintenta.")

                                                                    HealthConnectManager.Availability.UNSUPPORTED -> localized("Health Connect no es compatible con este teléfono.")

                                                                    else -> localized("Health Connect no está disponible; no se pueden leer pasos.")

                                                                },

                                                                style = MaterialTheme.typography.bodySmall

                                                            )

                                                            TextButton(onClick = { refreshHealth() }) { Text(localized("Reintentar")) }

                                                        }

                                                        healthState is HealthState.NoPermission -> {

                                                            Text(localized("Todavía no has permitido leer tus pasos."), style = MaterialTheme.typography.bodySmall)

                                                            Button(onClick = { healthPermissionLauncher.launch(setOf(HealthConnectManager.stepsPermission)) }) {

                                                                Text(localized("Conectar Health Connect"))

                                                            }

                                                        }

                                                        healthState is HealthState.Error -> {

                                                            Text((healthState as HealthState.Error).message, style = MaterialTheme.typography.bodySmall,

                                                                color = MaterialTheme.colorScheme.error)

                                                            TextButton(onClick = { refreshHealth() }) { Text(localized("Reintentar")) }

                                                        }

                            healthState is HealthState.Ready -> {

                                val today = healthDays.lastOrNull()

                                val weekSteps = healthDays.sumOf { it.steps }

                                Text(localized("Hoy: %s pasos · 7 días: %s", fmt.format(today?.steps ?: 0L), fmt.format(weekSteps)))

                                Text(

                                    localized("Caminata estimada (7 días): %s kcal", fmt.format(HealthConnectManager.walkingCalories(weekSteps, current.weightKg).toLong())),

                                    fontWeight = FontWeight.SemiBold

                                )

                                StepsBars(healthDays)

                                Text(localized("Los pasos vienen de Health Connect. La caloria de caminata usa 0.75 m por paso y 0.5 kcal por kg y km; es una estimación."),

                                    style = MaterialTheme.typography.bodySmall,

                                    color = MaterialTheme.colorScheme.onSurfaceVariant

                                )

                                if (weekSteps == 0L) {

                                    Button(

                                        onClick = { healthPermissionLauncher.launch(setOf(HealthConnectManager.stepsPermission)) },

                                        modifier = Modifier.fillMaxWidth()

                                    ) {

                                        Text(localized("Conectar Health Connect"))

                                    }

                                }

                            }

                            else -> Text(healthMessage.ifBlank { localized("No se pudo leer Health Connect.") }, style = MaterialTheme.typography.bodySmall)

                        }

                    }

                }

            }

        }



        item {

            Card(modifier = Modifier.fillMaxWidth(), shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)) {

                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {

                    Text(localized("Privacidad y consentimiento"), fontWeight = FontWeight.SemiBold)

                    Text(localized("Peso, altura, edad, sexo y actividad son datos de salud. Se tratan con tu consentimiento explícito (art. 9.2.a RGPD) y solo se sincronizan si lo autorizas. Puedes retirar el consentimiento cuando quieras; si lo retiras, borramos estos datos del teléfono y de Firebase."),

                        style = MaterialTheme.typography.bodySmall

                    )

                    if (consentActive) {

                                            val consentAt = user?.healthConsentAt ?: 0L

                        val consentLocale = if (AppLanguageState.english) Locale.ENGLISH else Locale("es", "ES")

                        val consentFormat = remember(consentLocale) { SimpleDateFormat("d MMMM yyyy", consentLocale) }

                        val consentText = if (consentAt > 0) consentFormat.format(Date(consentAt)) else "—"

                        Text(localized("Consentimiento activo desde %s.", consentText), style = MaterialTheme.typography.bodySmall)

                    } else {

                        Text(localized("Sin consentimiento de datos de salud. No se guardan ni se sincronizan peso, altura, edad, sexo ni actividad."), style = MaterialTheme.typography.bodySmall)

                    }

                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.Center) {

                        TextButton(onClick = { showRevokeDialog = true }, enabled = consentActive) { Text(localized("Retirar consentimiento")) }

                        TextButton(onClick = { openWebUrl(context, PRIVACY_POLICY_URL) }) { Text(localized("Política de privacidad")) }

                        TextButton(onClick = { showLicenses = true }) { Text(localized("Licencias")) }

                    }

                }

            }

        }



        item {

            Card(modifier = Modifier.fillMaxWidth(), shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)) {

                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {

                    Text(localized("Copia de seguridad"), fontWeight = FontWeight.SemiBold)

                    Text(localized("Exporta todas tus series a un CSV para guardarlo o enviarlo, y restaura una copia anterior. Los duplicados exactos se ignoran."),

                        style = MaterialTheme.typography.bodySmall

                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                        Button(onClick = { exportLauncher.launch("gymtracker-backup-${SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())}.csv") }) { Text(localized("Exportar CSV")) }

                        TonalButton(onClick = { importLauncher.launch(arrayOf("text/csv")) }) { Text(localized("Importar CSV")) }

                    }

                    Spacer(Modifier.height(4.dp))

                    Text(localized("Copia completa (JSON)"), fontWeight = FontWeight.SemiBold)

                    Text(localized("Incluye perfil, ejercicios y series. Los datos de salud solo se incluyen si hay consentimiento."),

                        style = MaterialTheme.typography.bodySmall

                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                        Button(onClick = { exportJsonLauncher.launch("gymtracker-backup-${SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())}.json") }) { Text(localized("Exportar JSON")) }

                        TonalButton(onClick = { importJsonLauncher.launch(arrayOf("application/json")) }) { Text(localized("Importar JSON")) }

                    }

                    if (backupMessage.isNotEmpty()) {

                        Text(backupMessage, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)

                    }

                }

            }

        }



        item {

            Card(modifier = Modifier.fillMaxWidth(), shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)) {

                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {

                    Text(localized("Sincronización"), fontWeight = FontWeight.SemiBold)

                    val syncText = when {

                        syncManager.isAvailable() ->

                            localized("Tu cuenta de Google sincroniza tus series y perfil con Firebase.")

                        user?.let { it.provider == "google" && it.firebaseUid == null } == true ->

                            localized("Tu cuenta de Google no tiene una cuenta de Firebase existente. Para no crear usuarios, la sincronización está desactivada y tus datos son locales.")

                        else ->

                            localized("La sincronización requiere una sesión de Firebase válida. Tu cuenta de correo sigue siendo local.")

                    }

                    Text(

                        syncText,

                        style = MaterialTheme.typography.bodySmall,

                        color = MaterialTheme.colorScheme.onSurfaceVariant

                    )

                    if (!consentActive && hasHealthData) {

                        Text(localized("Tienes datos de salud sin consentimiento: la sincronización no los publicará. Acepta el consentimiento para incluirlos."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)

                    }

                    Text(

                        if (lastSync > 0) localized("Última sincronización: %s", SimpleDateFormat("d MMM, HH:mm", Locale("es", "ES")).format(Date(lastSync)))

                        else localized("Aún no hay sincronizaciones."),

                        style = MaterialTheme.typography.bodySmall,

                        color = MaterialTheme.colorScheme.onSurfaceVariant

                    )

                    Button(

                        onClick = { doManualSync() },

                        enabled = !syncing && !dirty,

                        modifier = Modifier.fillMaxWidth()

                    ) {

                        Text(if (syncing) localized("Sincronizando...") else localized("Sincronizar ahora"))

                    }

                    if (dirty) {

                        Text(localized("Guarda los cambios del perfil para poder sincronizar."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    }

                    syncError?.let {

                        Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)

                    }

                    syncMessage?.let {

                        Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)

                    }

                }

            }

        }



        item {

            Card(

                modifier = Modifier.fillMaxWidth(),

                shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),

                colors = androidx.compose.material3.CardDefaults.cardColors(

                    containerColor = MaterialTheme.colorScheme.errorContainer

                )

            ) {

                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {

                    Text(localized("Eliminar cuenta"), color = MaterialTheme.colorScheme.onErrorContainer, fontWeight = FontWeight.SemiBold)

                    Text(localized("Se borrarán tus series, tu plan, tus datos de salud y tu cuenta en este teléfono y, si usas Google, en Firebase. Esta acción no se puede deshacer."),

                        style = MaterialTheme.typography.bodySmall,

                        color = MaterialTheme.colorScheme.onErrorContainer

                    )

                    Button(

                        onClick = { showDeleteDialog = true },

                        colors = ButtonDefaults.buttonColors(

                            containerColor = MaterialTheme.colorScheme.error,

                            contentColor = MaterialTheme.colorScheme.onError

                        ),

                        modifier = Modifier.fillMaxWidth()

                    ) {

                        Text(localized("Eliminar cuenta"))

                    }

                }

            }

        }



        item {

            Card(modifier = Modifier.fillMaxWidth(), shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)) {

                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {

                    Text(localized("Cuenta"), fontWeight = FontWeight.SemiBold)

                    Text(localized("Cerrar sesión para volver a la pantalla de acceso. Tus datos quedan guardados en esta cuenta."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Text(localized("La copia de seguridad de Android está desactivada para proteger tus datos. Si cambias de teléfono, usa la sincronización opcional con Google."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    val accountId = FirebaseAuth.getInstance().currentUser?.uid

                    if (accountId != null) {

                        Text(localized("ID de cuenta (Google): %s", accountId), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    }

                    Text(localized("Política de privacidad, términos, licencias y solicitud de eliminación desde la web. La página web funciona sin tener la app instalada."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                        TextButton(onClick = { openWebUrl(context, PRIVACY_POLICY_URL) }) { Text(localized("Privacidad")) }

                        TextButton(onClick = { openWebUrl(context, TERMS_URL) }) { Text(localized("Términos")) }

                        TextButton(onClick = { showLicenses = true }) { Text(localized("Licencias")) }

                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                        TextButton(onClick = { openWebUrl(context, DELETE_ACCOUNT_URL) }) { Text(localized("Eliminar desde la web")) }

                        TextButton(onClick = onLogout) { Text(localized("Cerrar sesión"), color = MaterialTheme.colorScheme.error) }

                    }

                }

            }

        }



        item {

            Card(modifier = Modifier.fillMaxWidth(), shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)) {

                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {

                    Text(localized("Apariencia"), fontWeight = FontWeight.SemiBold)

                    Text(localized("El diseño se aplica en todas las pantallas y se guarda en tu teléfono."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                        PillChip(

                            label = localized("Claro"),

                            selected = !darkTheme,

                            onClick = {

                                onThemeChange(false)

                                prefs.edit().putBoolean("dark_theme", false).apply()

                            }

                        )

                        PillChip(

                            label = localized("Oscuro"),

                            selected = darkTheme,

                            onClick = {

                                onThemeChange(true)

                                prefs.edit().putBoolean("dark_theme", true).apply()

                            }

                        )

                    }

                }

            }

        }



        item {

            Card(modifier = Modifier.fillMaxWidth(), shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)) {

                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {

                    Text(localized("Diseño"), fontWeight = FontWeight.SemiBold)

                    Text(localized("Elige el look de la app. Se aplica en todas las pantallas y se guarda en tu teléfono."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    FlowRow(

                                            horizontalArrangement = Arrangement.spacedBy(8.dp),

                                            verticalArrangement = Arrangement.spacedBy(8.dp),

                                            maxItemsInEachRow = 3

                                        ) {

                                            DesignTheme.values().forEach { d ->

                                                FilterChip(

                                                    selected = designTheme == d,

                                                    onClick = { onDesignChange(d) },

                                                    leadingIcon = {

                                                        Box(Modifier.size(10.dp).clip(CircleShape).background(d.swatch))

                                                    },

                                                    label = { Text(localized(if (language == AppLanguage.ENGLISH) d.en else d.es)) },

            shape = RoundedCornerShape(LocalLayoutConfig.current.buttonRadius),
                                                    colors = FilterChipDefaults.filterChipColors(

                                                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,

                                                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant,

                                                        selectedContainerColor = MaterialTheme.colorScheme.primary,

                                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary

                                                    ),

                                                    border = null)

                                            }

                                        }

                }

            }

        }



        item {

            Card(modifier = Modifier.fillMaxWidth(), shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)) {

                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {

                    Text(localized("Idioma"), fontWeight = FontWeight.SemiBold)

                    Text(localized("Elige el idioma de la interfaz. Tus entrenamientos y datos no cambian."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                        PillChip(

                            label = localized("Español"),

                            selected = language == AppLanguage.SPANISH,

                            onClick = {

                                onLanguageChange(AppLanguage.SPANISH)

                                prefs.edit().putString("app_language", "es").apply()

                            }

                        )

                        PillChip(

                            label = localized("English"),

                            selected = language == AppLanguage.ENGLISH,

                            onClick = {

                                onLanguageChange(AppLanguage.ENGLISH)

                                prefs.edit().putString("app_language", "en").apply()

                            }

                        )

                    }

                }

            }

        }

    }



        if (showLicenses) {

            AlertDialog(

                onDismissRequest = { showLicenses = false },

                title = { Text(localized("Licencias y atribuciones")) },

                text = {

                    Box(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {

                            Text(localized("Vídeos y animaciones"), style = MaterialTheme.typography.titleSmall)

                            Text(localized("Animaciones de kiebak3r/exercise-tutorials, basadas en Open Exercises Dataset (Laurent Wu), licencia CC BY 4.0. La app atribuye la fuente en la overlay de cada vídeo."),

                                style = MaterialTheme.typography.bodySmall)

                            Text(localized("Imágenes"), style = MaterialTheme.typography.titleSmall)

                            Text(localized("Fotografías de Pexels (Pexels License, uso libre incluyendo comercial). Las 63 imágenes se han recortado y ajustado a 900×900; la lista detallada está en IMAGE_ATTRIBUTIONS.md del repositorio."),

                                style = MaterialTheme.typography.bodySmall)

                            Text(localized("Software"), style = MaterialTheme.typography.titleSmall)

                            Text(localized("Android/AndroidX, Room, Firebase, Kotlin, kotlinx.coroutines y Coil bajo licencias Apache 2.0 o BSD. Los servicios de Google se rigen por sus términos y políticas."),

                                style = MaterialTheme.typography.bodySmall)

                            Text(localized("GymTracker es una app independiente, no afiliada a Google, Firebase ni ningún gimnasio."),

                                style = MaterialTheme.typography.bodySmall)

                            Spacer(Modifier.height(6.dp))

                            TextButton(onClick = { showFullLicenses = true }) {

                                Text(localized("Ver textos completos de licencias"))

                            }

                        }

                    }

                },

                confirmButton = { TextButton(onClick = { showLicenses = false }) { Text(localized("Cerrar")) } }

            )

        }



    if (showFullLicenses) {

            AlertDialog(

                onDismissRequest = { showFullLicenses = false },

                title = { Text(localized("Licencias de código abierto")) },

                text = {

                    Column(

                        modifier = Modifier

                            .heightIn(max = 560.dp)

                            .verticalScroll(rememberScrollState()),

                        verticalArrangement = Arrangement.spacedBy(14.dp)

                    ) {

                        LicenseCatalog.entries.forEach { entry ->
                            when (entry.id) {
                                "notice" -> LicenseText(R.raw.notice, entry.title)
                                "apache_2_0" -> LicenseText(R.raw.apache_2_0, entry.title)
                                "bsd_3_clause" -> LicenseText(R.raw.bsd_3_clause, entry.title)
                                "ofl_1_1" -> LicenseText(R.raw.ofl_1_1, entry.title)
                            }
                        }

                    }

                },

                confirmButton = {

                    TextButton(onClick = { showFullLicenses = false }) { Text(localized("Cerrar")) }

                }

            )

        }



    if (showConsentDialog) {

        AlertDialog(

            onDismissRequest = { showConsentDialog = false },

            title = { Text(localized("Consentimiento para datos de salud")) },

            text = {

                Text(localized("Peso, altura, edad, sexo y nivel de actividad son información relacionada con tu salud. Si autorizas Health Connect, también leemos tus pasos en el teléfono para el resumen de actividad; no se guardan ni se sincronizan. Los usamos para configurar tu plan, registrar y analizar tus entrenamientos y, si lo autorizas, sincronizarlos. Base legal: tu consentimiento explícito (art. 9.2.a RGPD). No se usan para publicidad. Puedes retirar el consentimiento cuando quieras en Perfil → Privacidad y consentimiento; si lo retiras, borramos estos datos de este teléfono y reintentamos borrarlos de Firebase."))

            },

            confirmButton = {

                TextButton(onClick = {

                    showConsentDialog = false

                    saveProfile(includeHealth = true)

                }) { Text(localized("Aceptar y guardar")) }

            },

            dismissButton = {

                TextButton(onClick = {

                    showConsentDialog = false

                    message = localized("No se han guardado datos de salud.")

                }) { Text(localized("Ahora no")) }

            }

        )

    }



    if (showRevokeDialog) {

        AlertDialog(

            onDismissRequest = { showRevokeDialog = false },

            title = { Text(localized("Retirar consentimiento")) },

            text = {

                Text(localized("Se borrarán peso, altura, edad, sexo y nivel de actividad de este teléfono y se reintentará borrarlos de Firebase en el siguiente guardado o sincronización. La sincronización de datos de salud dejará de enviarlos. Esta acción no se puede deshacer; podrás volver a consentir más adelante."))

            },

            confirmButton = {

                TextButton(onClick = {

                    showRevokeDialog = false

                    revokeHealthConsent()

                }) { Text(localized("Retirar y borrar"), color = MaterialTheme.colorScheme.error) }

            },

            dismissButton = {

                TextButton(onClick = { showRevokeDialog = false }) { Text(localized("Cancelar")) }

            }

        )

    }



    if (showDeleteDialog) {

        AlertDialog(

            onDismissRequest = { showDeleteDialog = false },

            title = { Text(localized("Eliminar cuenta")) },

            text = {

                Text(localized("Se borrarán tus series, tu plan, tus datos de salud y tu cuenta. Esta acción no se puede deshacer."))

            },

            confirmButton = {

                TextButton(

                    onClick = {

                        showDeleteDialog = false

                        onDeleteAccount()

                    }

                ) { Text(localized("Eliminar"), color = MaterialTheme.colorScheme.error) }

            },

            dismissButton = {

                TextButton(onClick = { showDeleteDialog = false }) { Text(localized("Cancelar")) }

            }

        )

    }

}



            @Composable

            private fun StepsBars(days: List<DaySteps>, modifier: Modifier = Modifier) {

                val maxSteps = (days.maxOfOrNull { it.steps } ?: 0L).coerceAtLeast(1L)

                Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {

                    days.forEach { day ->

                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {

                            Box(

                                modifier = Modifier

                                    .fillMaxWidth()

                                    .height(72.dp)

                                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(4.dp)),

                                contentAlignment = Alignment.BottomCenter

                            ) {

                                Box(

                                    modifier = Modifier

                                        .fillMaxWidth()

                                        .height(((day.steps.toDouble() / maxSteps.toDouble()) * 72).dp)

                                        .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(4.dp))

                                )

                            }

                            Text(

                                text = day.date.dayOfMonth.toString(),

                                style = MaterialTheme.typography.labelSmall,

                                color = MaterialTheme.colorScheme.onSurfaceVariant

                            )

                        }

                    }

                }

            }



            @Composable

            private fun SeriesStepper(

                count: Int,

    enabled: Boolean,

    onCountChange: (Int) -> Unit,

    modifier: Modifier = Modifier

) {

    val scheme = MaterialTheme.colorScheme

    val shape = RoundedCornerShape(12.dp)

    Row(

        modifier = modifier

            .height(44.dp)

            .clip(shape)

            .background(scheme.surfaceVariant.copy(alpha = 0.5f), shape)

            .border(1.dp, scheme.outlineVariant, shape),

        verticalAlignment = Alignment.CenterVertically

    ) {

        IconButton(

            onClick = { onCountChange((count - 1).coerceAtLeast(1)) },

            enabled = enabled && count > 1,

            modifier = Modifier.size(40.dp)

        ) {

            Icon(Icons.Default.Remove, contentDescription = localized("Menos series"), modifier = Modifier.size(18.dp))

        }

        Text(

            text = count.toString(),

            modifier = Modifier.width(24.dp),

            textAlign = TextAlign.Center,

            style = MaterialTheme.typography.titleMedium,

            fontFamily = RepMonoFont,

            color = if (enabled) scheme.onSurface else scheme.onSurface.copy(alpha = 0.4f)

        )

        IconButton(

            onClick = { onCountChange((count + 1).coerceAtMost(20)) },

            enabled = enabled && count < 20,

            modifier = Modifier.size(40.dp)

        ) {

            Icon(Icons.Default.Add, contentDescription = localized("Más series"), modifier = Modifier.size(18.dp))

        }

    }

}



@Composable

private fun SeriesSlotsGrid(

    reps: List<String>,

    enabled: Boolean,

    onRepsChange: (List<String>) -> Unit,

    weightKg: Int = 0,

    setTypes: List<SetType> = emptyList(),

    onSetTypeChange: ((Int, SetType) -> Unit)? = null,

    modifier: Modifier = Modifier

) {

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {

            val maxWidth = maxWidth

                    val gap = if (com.example.gymtracker.ui.LocalLayoutConfig.current.isCompact) 8.dp else 10.dp

                    val perRow = 4

        val rows = reps.chunked(perRow)

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {

            rows.forEachIndexed { rowIndex, row ->

                val isLast = rowIndex == rows.lastIndex

                val slotWidth = if (isLast && row.size < perRow) {

                    (((maxWidth - gap * (perRow - 1)).value / perRow).coerceAtMost(88f)).dp

                } else {

                    ((maxWidth - gap * (row.size - 1)).value / row.size).dp

                }

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement = Arrangement.spacedBy(gap)

                ) {

                    row.forEachIndexed { colIndex, value ->

                        val index = rowIndex * perRow + colIndex

                        val slotType = setTypes.getOrNull(index) ?: SetType.NORMAL

                        SeriesSlot(

                            index = index,

                            value = value,

                            weightKg = weightKg,

                            enabled = enabled,

                            setType = slotType,

                            onSetTypeClick = onSetTypeChange?.let { callback ->

                                { callback(index, slotType) }

                            },

                            onValueChange = { newValue ->

                                onRepsChange(reps.mapIndexed { i, existing -> if (i == index) newValue else existing })

                            },

                            modifier = Modifier.width(slotWidth)

                        )

                    }

                }

            }

        }

    }

}



@Composable

private fun SeriesSlot(

    index: Int,

    value: String,

    weightKg: Int,

    enabled: Boolean,

    setType: SetType = SetType.NORMAL,

    onSetTypeClick: (() -> Unit)? = null,

    onValueChange: (String) -> Unit,

    modifier: Modifier = Modifier

) {

    val scheme = MaterialTheme.colorScheme

    var focused by remember { mutableStateOf(false) }

    val shape = RoundedCornerShape(com.example.gymtracker.ui.LocalLayoutConfig.current.cardRadius.value.dp)

    val backgroundColor = if (focused) scheme.primaryContainer else scheme.surfaceContainerHighest



    Box(

        modifier = modifier

            .height(100.dp)

            .clip(shape)

            .background(color = backgroundColor, shape = shape),

    ) {

        Column(

            modifier = Modifier.fillMaxSize(),

            horizontalAlignment = Alignment.CenterHorizontally,

            verticalArrangement = Arrangement.Center

        ) {

            Text(

                text = localized("Serie %s", index + 1),

                style = MaterialTheme.typography.labelSmall,

                color = if (focused) scheme.onPrimaryContainer else scheme.onSurfaceVariant

            )

            Spacer(Modifier.height(2.dp))

            BasicTextField(

                    value = value,

                    onValueChange = onValueChange,

                    singleLine = true,

                    enabled = enabled,

                    textStyle = MaterialTheme.typography.headlineSmall.copy(

                        fontFamily = RepTextFont,

                        fontWeight = FontWeight.SemiBold,

                        fontSize = 24.sp,

                        fontFeatureSettings = "tnum",

                        color = scheme.onSurface,

                        textAlign = TextAlign.Center

                    ),

                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),

                    modifier = Modifier

                        .fillMaxWidth()

                        .padding(start = 12.dp, top = 0.dp, end = 12.dp, bottom = 4.dp)

                        .onFocusChanged { focus -> focused = focus.isFocused }

                )

            if (weightKg > 0) {

                Text(

                    text = "$weightKg kg × $value",

                    style = MaterialTheme.typography.labelSmall,

                    color = scheme.onSurfaceVariant

                )

            }

        }

        // Set-type badge: blank for normal, W/D/F otherwise. Tapping cycles the type.

        Box(

            modifier = Modifier

                .align(Alignment.TopEnd)

                .padding(4.dp)

                .size(24.dp)

                .clip(RoundedCornerShape(6.dp))

                .clickable(enabled = enabled, onClick = { onSetTypeClick?.invoke() }),

            contentAlignment = Alignment.Center

        ) {

            if (setType != SetType.NORMAL) {

                Text(

                    text = setType.badge,

                    style = MaterialTheme.typography.labelSmall,

                    fontWeight = FontWeight.Bold,

                    color = if (enabled) scheme.primary else scheme.onSurfaceVariant

                )

            }

        }

    }

}



@Composable

@OptIn(ExperimentalMaterial3Api::class)

private fun RoutineSessionDialog(

    database: GymTrackerDatabase,

    routine: Pair<String, List<String>>,

    machines: List<MachineEntity>,

    userId: Long,

    userName: String,

    syncManager: SyncManager,

        onPlayVideo: (String) -> Unit,

        onClose: () -> Unit,

        onOpenProgress: () -> Unit

    ) {

        val context = LocalContext.current

        val prefs = remember { context.getSharedPreferences("gym_tracker", Context.MODE_PRIVATE) }

        val weekStart = remember { getWeekStartMillis() }

        val groups = remember(prefs) { readRankGroups(prefs) }

        val selectedGroupId = prefs.getString("ranked_selected_group", null)

        val group = remember(groups, selectedGroupId) {

            groups.firstOrNull { it.id == selectedGroupId } ?: groups.firstOrNull()

        }

        val friendScores = remember(group, weekStart, userName) {

            group?.memberCodes.orEmpty().mapNotNull(::parseRankCode)

                .filter { it.weekStart == weekStart && it.name != userName }

        }

        val machineNames = remember(machines) { machines.associate { it.id to it.name } }



        var exerciseIndex by remember(routine) { mutableIntStateOf(0) }

    val exerciseName = routine.second.getOrNull(exerciseIndex)

    val machine = machines.firstOrNull { it.name == exerciseName }

    var previousWeight by remember { mutableIntStateOf(-1) }

    var weight by remember { mutableStateOf("60") }

        var seriesCount by remember { mutableIntStateOf(3) }

        var repsPerSet by remember { mutableStateOf(listOf("10", "10", "10")) }

        var saved by remember { mutableStateOf(false) }

    var savedEntry by remember { mutableStateOf<WorkoutSetEntity?>(null) }

        var baseSets by remember { mutableStateOf<List<WorkoutSetEntity>>(emptyList()) }

        var sessionSets by remember { mutableStateOf<List<WorkoutSetEntity>>(emptyList()) }

        var previousBestByMachine by remember { mutableStateOf<Map<Long, Int>>(emptyMap()) }

        var showSummary by remember { mutableStateOf(false) }

        var saving by remember { mutableStateOf(false) }

        var statusMessage by remember { mutableStateOf("") }

        var voiceStatus by remember { mutableStateOf("") }

        var showVoice by remember { mutableStateOf(false) }

        var voiceSaved by remember { mutableStateOf<List<WorkoutSetEntity>>(emptyList()) }

        var showVoiceResult by remember { mutableStateOf(false) }

        val scope = rememberCoroutineScope()

        val restSeconds = remember { prefs.getInt("rest_seconds", 90) }

        val restRemaining by produceState<Int?>(null) { RestTimerService.remaining.collect { value = it } }



        fun applyVoiceEntries(result: List<ParsedSet>) {

                scope.launch {

                    val usable = result.filter { entry ->

                        entry.repsPerSet.isNotEmpty() && entry.repsPerSet.all { reps -> reps > 0 }

                    }

                    val entities = usable.mapNotNull { entry ->

                        val target = machines.firstOrNull { it.name == entry.exercise } ?: return@mapNotNull null

                        WorkoutSetEntity(

                            userId = userId,

                            machineId = target.id,

                            weightKg = entry.weightKg,

                            reps = entry.repsPerSet.firstOrNull() ?: 0,

                            setsCompleted = entry.sets,

                            repsPerSetCsv = entry.repsPerSet.joinToString(","),

                            setType = entry.setType,

                            date = System.currentTimeMillis()

                        )

                    }

                    if (entities.isEmpty()) {

                        voiceStatus = localized("No encontré series válidas. Repite el ejercicio, peso y reps.")

                        return@launch

                    }

                    val ids = entities.map { database.workoutSetDao().insertWorkoutSet(it) }

                    sessionSets = sessionSets + entities

                    baseSets = database.workoutSetDao().getAllWorkoutSetsForUser(userId).filter { it.date >= weekStart }

                    syncManager.pushPendingSets(userId)

                    if (entities.size == 1 && entities[0].machineId == machine?.id) {

                        val entry = usable.first()

                        weight = entry.weightKg.toString()

                        seriesCount = entry.sets

                        repsPerSet = entry.repsPerSet.map { it.toString() }

                        savedEntry = entities[0].copy(id = ids[0])

                        saved = true

                        voiceStatus = localized("Aplicado: %s · %s kg × %s", entry.exercise, entry.weightKg, entry.repsPerSet.joinToString(" / "))

                    } else {

                        voiceSaved = entities

                        showVoiceResult = true

                        voiceStatus = localized("Guardados %s ejercicios por voz.", entities.size)

                    }

                    val routineNames = routine.second

                    val lastPos = usable.mapNotNull { entry -> routineNames.indexOf(entry.exercise).takeIf { it >= exerciseIndex } }.maxOrNull()

                    val next = (lastPos?.plus(1) ?: exerciseIndex)

                    exerciseIndex = if (next < routine.second.size) next else routine.second.lastIndex

                }

            }



    LaunchedEffect(machine?.id, exerciseIndex, weekStart) {

        previousWeight = -1

        saved = false

        savedEntry = null

        saving = false

        statusMessage = ""

        if (machine != null) {

            baseSets = database.workoutSetDao()

                .getAllWorkoutSetsForUser(userId)

                .filter { it.date >= weekStart }

            previousBestByMachine = baseSets.groupBy { it.machineId }

                .mapValues { (_, sets) -> sets.maxOfOrNull { it.weightKg } ?: 0 }

            val previousSet = database.workoutSetDao().getWorkoutSetsForMachine(userId, machine.id).firstOrNull()

            previousWeight = previousSet?.weightKg ?: 0

            weight = previousSet?.weightKg?.toString() ?: "60"

            val lastReps = parseRepsPerSet(previousSet?.repsPerSetCsv)

            val count = (previousSet?.setsCompleted ?: 3).coerceIn(1, 8)

            seriesCount = count

            val fallback = previousSet?.reps ?: 10

            repsPerSet = if (lastReps.size == count && lastReps.all { it > 0 }) lastReps.map { it.toString() }

                         else List(count) { fallback.toString() }

        } else {

            repsPerSet = List(seriesCount.coerceAtLeast(1)) { "10" }

        }

    }



    fun currentRepsList(): List<String> {

        val count = seriesCount.coerceAtLeast(1)

        return if (count > repsPerSet.size) repsPerSet + List(count - repsPerSet.size) { "10" }

               else repsPerSet.take(count)

    }





    val enteredWeight = weight.toIntOrNull() ?: 0

    val enteredSets = seriesCount.coerceAtLeast(1)

    val currentReps = currentRepsList()

    val validReps = enteredSets >= 1 && currentReps.all { it.toIntOrNull()?.let { v -> v > 0 } ?: false }

    val validEntry = enteredWeight >= 0 && enteredSets >= 1 && validReps

    val previewEntry = if (validEntry) {

        WorkoutSetEntity(

            userId = userId,

            machineId = machine?.id ?: 0L,

            weightKg = enteredWeight,

            reps = currentReps.first().toIntOrNull() ?: 0,

            setsCompleted = enteredSets,

            repsPerSetCsv = currentReps.joinToString(","),

            date = System.currentTimeMillis()

        )

    } else null

    val currentEntry = if (saved) savedEntry else previewEntry

    val ownMachines = remember(baseSets, currentEntry, machineNames) {

        val allSets = if (currentEntry == null) baseSets else baseSets + currentEntry

        weeklyMachineScores(allSets, machineNames)

    }

    val players = remember(friendScores, ownMachines, userName) {

        friendScores.map { player ->

            PlayerMachineScores(player.name, player.machines.associateBy { entry -> entry.name })

        } + PlayerMachineScores(userName, ownMachines)

    }

    val position = remember(players, userName, machine?.name) {

        machineRank(players, userName, machine?.name ?: "")

    }

    val comparisonText = when {

        group == null -> localized("Sin grupo: crea una escuadra en Ranked para comparar.")

        friendScores.isEmpty() -> localized("Añade amigos en Ranked para ver tu posición.")

        position.total <= 1 -> localized("Todavía no hay más gente con este ejercicio.")

        else -> "#${position.rank} de ${position.total}"

    }

    val positionColor = if (position.rank == 1) {

        androidx.compose.material3.MaterialTheme.colorScheme.primary

    } else {

        androidx.compose.material3.MaterialTheme.colorScheme.onSurface

    }

    ModalBottomSheet(

        onDismissRequest = onClose,

        sheetState = rememberModalBottomSheetState(),

        dragHandle = { BottomSheetDefaults.DragHandle() }

    ) {

        Column(modifier = Modifier.fillMaxWidth()) {

            Column(

                modifier = Modifier

                    .fillMaxWidth()

                    .heightIn(max = 380.dp)

                    .verticalScroll(rememberScrollState())

                    .padding(horizontal = 20.dp, vertical = 8.dp),

                verticalArrangement = Arrangement.spacedBy(12.dp)

            ) {

                Row(verticalAlignment = Alignment.CenterVertically) {

                    Column(Modifier.weight(1f)) {

                        Text(

                            text = "${routine.first} · ${exerciseIndex + 1}/${routine.second.size}",

                            style = MaterialTheme.typography.labelMedium,

                            color = MaterialTheme.colorScheme.primary

                        )

                        Text(

                            text = localized(machine?.name ?: exerciseName ?: localized("Ejercicio")),

                            style = MaterialTheme.typography.headlineSmall,

                            fontFamily = RepDisplayFont,

                            fontWeight = FontWeight.Black,

                            color = MaterialTheme.colorScheme.onSurface

                        )

                    }

                    IconButton(onClick = onClose) {

                        Icon(Icons.Default.Close, contentDescription = localized("Cerrar"))

                    }

                }



                if (voiceStatus.isNotEmpty()) {

                    Text(voiceStatus, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)

                }



                VoiceEntryCard(

                    onVoice = { showVoice = true; voiceStatus = "" },

                    onVideo = { machine?.let { onPlayVideo(it.name) } },

                    showVideo = exerciseVideos.containsKey(machine?.name ?: ""),

                    videoLabel = machine?.name ?: ""

                )



                if (machine == null) {

                    Text(

                        if (machines.isEmpty()) localized("Cargando ejercicios...") else localized("No se encontró %s en el catálogo.", exerciseName ?: localized("el ejercicio")),

                        style = MaterialTheme.typography.bodyMedium,

                        color = MaterialTheme.colorScheme.error

                    )

                } else {

                    Text(

                        if (previousWeight > 0) localized("Último peso registrado: %s kg", previousWeight) else localized("Todavía no hay un peso anterior para este ejercicio."),

                        style = MaterialTheme.typography.bodySmall,

                        color = MaterialTheme.colorScheme.onSurfaceVariant

                    )



                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                        TonalInput(

                            value = weight,

                            onValueChange = { weight = it },

                            label = localized("Peso usado (kg)"),

                            enabled = !saved,

                            modifier = Modifier.weight(1f)

                        )

                        Row(

                            modifier = Modifier

                                .height(56.dp)

                                .clip(RoundedCornerShape(12.dp))

                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp)),

                            verticalAlignment = Alignment.CenterVertically

                        ) {

                            IconButton(

                                onClick = { weight = ((weight.toIntOrNull() ?: 0) - 5).coerceAtLeast(0).toString() },

                                enabled = !saved

                            ) {

                                Icon(Icons.Default.Remove, contentDescription = localized("Quitar 5 kg"))

                            }

                            IconButton(

                                onClick = { weight = ((weight.toIntOrNull() ?: 0) + 5).toString() },

                                enabled = !saved

                            ) {

                                Icon(Icons.Default.Add, contentDescription = localized("Añadir 5 kg"))

                            }

                        }

                    }



                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                        Text(localized("Series"), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                        Spacer(Modifier.width(8.dp))

                        SeriesStepper(

                            count = seriesCount,

                            enabled = !saved,

                            onCountChange = { seriesCount = it }

                        )

                    }

                    Spacer(Modifier.height(2.dp))

                    SeriesSlotsGrid(

                        reps = currentRepsList(),

                        enabled = !saved,

                        onRepsChange = { newList -> repsPerSet = newList },

                        weightKg = enteredWeight,

                        modifier = Modifier.fillMaxWidth()

                    )



                    if (statusMessage.isNotEmpty()) {

                        Text(

                            statusMessage,

                            fontWeight = if (saved) FontWeight.SemiBold else FontWeight.Normal,

                            color = if (saved && previousWeight >= 0 && (weight.toIntOrNull() ?: 0) > previousWeight) {

                                MaterialTheme.colorScheme.primary

                            } else {

                                MaterialTheme.colorScheme.onSurfaceVariant

                            }

                        )

                    }



                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {

                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {

                            val plan = TrainingMath.platePlan(enteredWeight)

                            Text(localized("Discos: %s", localizedPlateSummary(plan.summary, LocalAppLanguage.current == AppLanguage.ENGLISH)), style = MaterialTheme.typography.bodySmall)

                            val ramp = TrainingMath.warmUpRamp(enteredWeight)

                            if (ramp.isNotEmpty()) {

                                Text(localized("Calentamiento: ") + ramp.joinToString(" · ") { "${it.first} kg × ${it.second}" },

                                    style = MaterialTheme.typography.bodySmall

                                )

                            }

                            val suggestion = TrainingMath.suggestNextWeight(enteredWeight, currentReps.first().toIntOrNull() ?: 0)

                            Text(

                                if (suggestion != null) localized("Sugerencia: subir a %s kg", suggestion)

                                else localized("Sube cuando llegues a %s reps", TrainingMath.DEFAULT_TOP_REPS),

                                style = MaterialTheme.typography.bodySmall,

                                color = if (suggestion != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant

                            )

                        }

                    }



                    if (restRemaining != null) {

                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                            Text(localized("Descanso: %s", TrainingMath.formatDuration(restRemaining ?: 0)), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)

                            TextButton(onClick = { RestTimerService.stop(context) }) { Text(localized("Omitir")) }

                        }

                    } else {

                        FilledTonalButton(

                            onClick = { RestTimerService.start(context, restSeconds) },

                            shape = RoundedCornerShape(LocalLayoutConfig.current.buttonRadius.value.dp),

                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),

                            colors = ButtonDefaults.filledTonalButtonColors(

                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,

                                contentColor = MaterialTheme.colorScheme.onSurface

                            )

                        ) {

                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {

                                Icon(Icons.Default.Timer, contentDescription = null, modifier = Modifier.size(18.dp))

                                Text(localized("Poner descanso de %s s", restSeconds))

                            }

                        }

                    }



                    if (group == null) {

                        Surface(

                            modifier = Modifier.fillMaxWidth(),

                            shape = RoundedCornerShape(14.dp),

                            color = MaterialTheme.colorScheme.surfaceContainerLow,

                            tonalElevation = 0.dp

                        ) {

                            Row(

                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),

                                verticalAlignment = Alignment.CenterVertically,

                                horizontalArrangement = Arrangement.spacedBy(8.dp)

                            ) {

                                Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))

                                Text(

                                    text = localized("Sin grupo: crea una escuadra en Ranked para comparar."),

                                    style = MaterialTheme.typography.bodySmall,

                                    color = MaterialTheme.colorScheme.onSurfaceVariant,

                                    modifier = Modifier.weight(1f)

                                )

                                TextButton(onClick = onOpenProgress) { Text(localized("Ver Ranked")) }

                            }

                        }

                    } else {

                        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {

                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {

                                Text(localized("TU POSICIÓN EN ESTA MÁQUINA"),

                                    style = MaterialTheme.typography.labelSmall,

                                    color = MaterialTheme.colorScheme.onSurfaceVariant

                                )

                                Text(

                                    comparisonText,

                                    style = MaterialTheme.typography.titleMedium,

                                    fontWeight = FontWeight.Bold,

                                    color = positionColor

                                )

                                Text(

                                    "${position.score} RP · mejor ${position.bestWeight} kg",

                                    style = MaterialTheme.typography.bodySmall,

                                    color = MaterialTheme.colorScheme.onSurfaceVariant

                                )

                                Text(

                                    "Grupo: ${group.name}",

                                    style = MaterialTheme.typography.labelSmall,

                                    color = MaterialTheme.colorScheme.onSurfaceVariant

                                )

                            }

                        }

                    }

                }

            }



            HorizontalDivider()



            Column(

                modifier = Modifier

                    .fillMaxWidth()

                    .navigationBarsPadding()

                    .padding(horizontal = 16.dp, vertical = 12.dp),

                verticalArrangement = Arrangement.spacedBy(8.dp)

            ) {

                Button(

                    shape = RoundedCornerShape(LocalLayoutConfig.current.buttonRadius.value.dp),

                    onClick = {

                        if (machine == null) {

                            onClose()

                        } else if (saved) {

                            if (exerciseIndex < routine.second.lastIndex) exerciseIndex++ else showSummary = true

                        } else {

                            val entry = previewEntry ?: return@Button

                            saving = true

                            scope.launch {

                                val latestWeight = database.workoutSetDao()

                                    .getWorkoutSetsForMachine(userId, machine.id)

                                    .firstOrNull()?.weightKg

                                val insertedId = database.workoutSetDao().insertWorkoutSet(entry)

                                val savedWithId = entry.copy(id = insertedId)

                                savedEntry = savedWithId

                                sessionSets = sessionSets + savedWithId

                                statusMessage = when {

                                    latestWeight == null -> localized("Primer registro guardado. Volumen: %s kg.", entry.volumeKg())

                                    enteredWeight > latestWeight -> localized("¡Subiste peso! +%s kg · Volumen: %s kg.", enteredWeight - latestWeight, entry.volumeKg())

                                    enteredWeight < latestWeight -> localized("Guardado. Bajaste %s kg · Volumen: %s kg.", latestWeight - enteredWeight, entry.volumeKg())

                                    else -> localized("Guardado. Mantuviste el peso · Volumen: %s kg.", entry.volumeKg())

                                }

                                saving = false

                                saved = true

                                RestTimerService.start(context, restSeconds)

                            }

                            scope.launch { syncManager.pushPendingSets(userId) }

                        }

                    },

                    modifier = Modifier.fillMaxWidth(),

                    enabled = machine == null || saved || validEntry

                ) {

                    Text(

                        if (saving) localized("Guardando...")

                        else if (saved) if (exerciseIndex < routine.second.lastIndex) localized("Siguiente ejercicio") else localized("Ver resumen")

                        else if (machine == null) localized("Cerrar")

                        else localized("Guardar ejercicio")

                    )

                }

            }

        }

    }



    if (showSummary) {

                            val summary = buildSessionSummary(sessionSets, previousBestByMachine)

                            val summaryFmt = NumberFormat.getIntegerInstance(if (LocalAppLanguage.current == AppLanguage.ENGLISH) Locale.ENGLISH else Locale("es", "ES"))

                            AlertDialog(

                                onDismissRequest = { showSummary = false },

                                confirmButton = {

                                    TextButton(onClick = { showSummary = false; onClose() }) { Text(localized("Volver al inicio")) }

                                },

                                dismissButton = {

                                    TextButton(onClick = { showSummary = false }) { Text(localized("Seguir entrenando")) }

                                },

                                title = { Text(localized("Sesión completa")) },

                                text = {

                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {

                                        Text(localized(routine.first),

                                        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)

                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                                            Card(modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {

                                                Column(Modifier.padding(10.dp)) {

                                                    Text(localized("Volumen"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                                                    Text("${summaryFmt.format(summary.totalVolumeKg)} kg", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                                                }

                                            }

                                            Card(modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {

                                                Column(Modifier.padding(10.dp)) {

                                                    Text(localized("Series"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                                                    Text("${summary.totalSets}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                                                }

                                            }

                                            Card(modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {

                                                Column(Modifier.padding(10.dp)) {

                                                    Text(localized("Ejercicios"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                                                    Text("${summary.exerciseCount}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                                                }

                                            }

                                        }

                                        Text(localized("Mejor serie: %s kg", summary.bestWeightKg), style = MaterialTheme.typography.bodyMedium)

                                        if (summary.newRecordMachines.isNotEmpty()) {

                                            Text(localized("¡Nuevos récords!"),

                                                style = MaterialTheme.typography.labelLarge,

                                                color = MaterialTheme.colorScheme.primary,

                                                fontWeight = FontWeight.Bold

                                            )

                                        }

                                        Text(localized("Desglose"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)

                                        sessionSets.groupBy { it.machineId }.forEach { (machineId, machineSets) ->

                                            val isPR = machineId in summary.newRecordMachines

                                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {

                                                Column(Modifier.weight(1f)) {

                                                    Text(machineNames[machineId] ?: localized("Ejercicio"), style = MaterialTheme.typography.bodyMedium)

                                                    Text(

                                                        localized("%s series · %s kg", machineSets.sumOf { it.setsCompleted }, summaryFmt.format(machineSets.sumOf { it.volumeKg() })),

                                                        style = MaterialTheme.typography.bodySmall,

                                                        color = MaterialTheme.colorScheme.onSurfaceVariant

                                                    )

                                                }

                                                if (isPR) Text(localized("Nuevo récord"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)

                                            }

                                        }

                                    }

                                }

                            )

                        }



                        if (showVoice) {

                            VoiceLogDialog(

                                machines = machines.map { it.name },

                                routines = listOf(routine),

                                currentExercise = exerciseName,

                                onDismiss = { result ->

                                    showVoice = false

                                    if (result != null) applyVoiceEntries(result)

                                }

                            )

                        }



                        if (showVoiceResult) {

                            AlertDialog(

                                onDismissRequest = { showVoiceResult = false },

                                confirmButton = { TextButton(onClick = { showVoiceResult = false }) { Text(localized("Aceptar")) } },

                                dismissButton = {

                                    TextButton(onClick = {

                                        scope.launch {

                                            voiceSaved.forEach { database.workoutSetDao().deleteWorkoutSet(it) }

                                            baseSets = database.workoutSetDao().getAllWorkoutSetsForUser(userId).filter { it.date >= weekStart }

                                            voiceSaved = emptyList()

                                            showVoiceResult = false

                                            voiceStatus = localized("Deshecho por voz.")

                                        }

                                    }) { Text(localized("Deshacer")) }

                                },

                                title = { Text(localized("Guardado por voz")) },

                                text = {

                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {

                                        Text(localized("%s ejercicios guardados.", voiceSaved.size))

                                        voiceSaved.forEach { set ->

                                            Text(

                                                localized("• %s · %s kg · %s series", machineNames[set.machineId] ?: localized("Ejercicio"), set.weightKg, set.setsCompleted),

                                                style = MaterialTheme.typography.bodySmall

                                            )

                                        }

                                    }

                                }

                            )

                        }

                    }



@Composable

@OptIn(ExperimentalMaterial3Api::class)

private fun WorkoutDialog(

    database: GymTrackerDatabase,

    machine: MachineEntity,

    machines: List<MachineEntity>,

    userId: Long,

    userName: String,

    syncManager: SyncManager,

        onPlayVideo: (String) -> Unit,

        onClose: () -> Unit,

        onOpenProgress: () -> Unit

    ) {

        val context = LocalContext.current

        val prefs = remember { context.getSharedPreferences("gym_tracker", Context.MODE_PRIVATE) }

        val restSeconds = remember { prefs.getInt("rest_seconds", 90) }

        val weekStart = remember { getWeekStartMillis() }

        val groups = remember(prefs) { readRankGroups(prefs) }

        val selectedGroupId = prefs.getString("ranked_selected_group", null)

        val group = remember(groups, selectedGroupId) {

            groups.firstOrNull { it.id == selectedGroupId } ?: groups.firstOrNull()

        }

        val friendScores = remember(group, weekStart, userName) {

            group?.memberCodes.orEmpty().mapNotNull(::parseRankCode)

                .filter { it.weekStart == weekStart && it.name != userName }

        }

        val machineNames = remember(machines) { machines.associate { it.id to it.name } }



        var weight by remember { mutableStateOf("60") }

        var seriesCount by remember { mutableIntStateOf(3) }

        var repsPerSet by remember { mutableStateOf(listOf("10", "10", "10")) }

        var savedEntry by remember { mutableStateOf<WorkoutSetEntity?>(null) }

            var baseSets by remember { mutableStateOf<List<WorkoutSetEntity>>(emptyList()) }

            var saving by remember { mutableStateOf(false) }

            var voiceStatus by remember { mutableStateOf("") }

            var showVoice by remember { mutableStateOf(false) }

            var voiceSaved by remember { mutableStateOf<List<WorkoutSetEntity>>(emptyList()) }

            var showVoiceResult by remember { mutableStateOf(false) }

            val scope = rememberCoroutineScope()



            fun applyVoiceEntries(result: List<ParsedSet>) {

                scope.launch {

                    val usable = result.filter { entry ->

                        entry.repsPerSet.isNotEmpty() && entry.repsPerSet.all { reps -> reps > 0 }

                    }

                    val entities = usable.mapNotNull { entry ->

                        val target = machines.firstOrNull { it.name == entry.exercise } ?: return@mapNotNull null

                        WorkoutSetEntity(

                            userId = userId,

                            machineId = target.id,

                            weightKg = entry.weightKg,

                            reps = entry.repsPerSet.firstOrNull() ?: 0,

                            setsCompleted = entry.sets,

                            repsPerSetCsv = entry.repsPerSet.joinToString(","),

                            setType = entry.setType,

                            date = System.currentTimeMillis()

                        )

                    }

                    if (entities.isEmpty()) {

                        voiceStatus = localized("No encontré series válidas. Repite el ejercicio, peso y reps.")

                        return@launch

                    }

                    val ids = entities.map { database.workoutSetDao().insertWorkoutSet(it) }

                    baseSets = database.workoutSetDao().getAllWorkoutSetsForUser(userId).filter { it.date >= weekStart }

                    syncManager.pushPendingSets(userId)

                    if (entities.size == 1 && entities[0].machineId == machine?.id) {

                        val entry = usable.first()

                        weight = entry.weightKg.toString()

                        seriesCount = entry.sets

                        repsPerSet = entry.repsPerSet.map { it.toString() }

                        savedEntry = entities[0].copy(id = ids[0])

                        voiceStatus = localized("Aplicado: %s · %s kg × %s", entry.exercise, entry.weightKg, entry.repsPerSet.joinToString(" / "))

                    } else {

                        voiceSaved = entities

                        showVoiceResult = true

                        voiceStatus = localized("Guardados %s ejercicios por voz.", entities.size)

                    }

                }

            }



    LaunchedEffect(machine.id, weekStart) {

        baseSets = database.workoutSetDao()

            .getAllWorkoutSetsForUser(userId)

            .filter { it.date >= weekStart }

        savedEntry = null

        saving = false

    }



    fun currentRepsList(): List<String> {

        val count = seriesCount.coerceAtLeast(1)

        return if (count > repsPerSet.size) repsPerSet + List(count - repsPerSet.size) { "10" }

               else repsPerSet.take(count)

    }



    var setTypes by remember { mutableStateOf(List(3) { SetType.NORMAL }) }

    var exerciseNote by remember { mutableStateOf("") }



    fun currentSetTypes(): List<SetType> {

        val count = seriesCount.coerceAtLeast(1)

        return if (setTypes.size >= count) setTypes.take(count)

        else setTypes + List(count - setTypes.size) { SetType.NORMAL }

    }



    fun applyPrevious(source: WorkoutSetEntity) {

        val reps = parseRepsPerSet(source.repsPerSetCsv).ifEmpty { listOf(source.reps ?: 10) }

        val count = source.setsCompleted.coerceIn(1, 20)

        seriesCount = count

        repsPerSet = (reps.map { it.toString() } + List(count) { "10" }).take(count)

        weight = source.weightKg.toString()

        exerciseNote = source.note

        setTypes = List(count) { SetType.NORMAL }

    }



    val enteredWeight = weight.toIntOrNull() ?: 0

    val enteredSets = seriesCount.coerceAtLeast(1)

    val currentReps = currentRepsList()

    val activeSetTypes = currentSetTypes()

    val validReps = enteredSets >= 1 && currentReps.all { it.toIntOrNull()?.let { v -> v > 0 } ?: false }

    val validEntry = enteredWeight >= 0 && enteredSets >= 1 && validReps

    var rpe by remember { mutableStateOf<Int?>(null) }
    var rir by remember { mutableStateOf<Int?>(null) }
    val showRpeRir = remember { prefs.getBoolean("show_rpe_rir", false) }
    val previousSets = remember(baseSets, machine.id) {

        baseSets.filter { it.machineId == machine.id && it.date < System.currentTimeMillis() - 60_000 }

            .filterNot { it.isWarmup() }

            .sortedByDescending { it.date }

            .take(3)

    }

    val previousForReference = previousSets.firstOrNull()

    val previousLabel = previousForReference?.let { source ->

        val bestReps = parseRepsPerSet(source.repsPerSetCsv).maxOrNull() ?: source.reps ?: 0

        localized("Prev: %s kg × %s", source.weightKg, bestReps)

    } ?: ""

    val previousSuggestion = previousForReference?.let { source ->

        val bestReps = parseRepsPerSet(source.repsPerSetCsv).maxOrNull() ?: source.reps ?: 0

        TrainingMath.suggestNextWeight(source.weightKg, bestReps)

    }

    val previewEntry = if (validEntry) {

        WorkoutSetEntity(

            userId = userId,

            machineId = machine.id,

            weightKg = enteredWeight,

            reps = currentReps.first().toIntOrNull() ?: 0,

            setsCompleted = enteredSets,

            repsPerSetCsv = currentReps.joinToString(","),

            setType = activeSetTypes.firstOrNull()?.tag ?: SetType.NORMAL.tag,

            setTypesCsv = activeSetTypes.joinToString(",") { it.tag },

            note = exerciseNote,

            rpe = rpe,

            rir = rir,

            date = System.currentTimeMillis()

        )

    } else null

    val currentEntry = savedEntry ?: previewEntry

    val ownMachines = remember(baseSets, currentEntry, machineNames) {

        val allSets = if (currentEntry == null) baseSets else baseSets + currentEntry

        weeklyMachineScores(allSets, machineNames)

    }

    val players = remember(friendScores, ownMachines, userName) {

        friendScores.map { player ->

            PlayerMachineScores(player.name, player.machines.associateBy { entry -> entry.name })

        } + PlayerMachineScores(userName, ownMachines)

    }

    val position = remember(players, userName, machine.name) {

        machineRank(players, userName, machine.name)

    }

    val comparisonText = when {

        group == null -> localized("Sin grupo: crea una escuadra en Ranked para comparar.")

        friendScores.isEmpty() -> localized("Añade amigos en Ranked para ver tu posición.")

        position.total <= 1 -> localized("Todavía no hay más gente con este ejercicio.")

        else -> "#${position.rank} de ${position.total}"

    }

    val positionColor = if (position.rank == 1) {

        androidx.compose.material3.MaterialTheme.colorScheme.primary

    } else {

        androidx.compose.material3.MaterialTheme.colorScheme.onSurface

    }



    ModalBottomSheet(

        onDismissRequest = onClose,

        sheetState = rememberModalBottomSheetState(),

        dragHandle = { BottomSheetDefaults.DragHandle() },

        containerColor = MaterialTheme.colorScheme.surface,

        tonalElevation = 0.dp

    ) {

        Column(modifier = Modifier.fillMaxWidth().height(1000.dp)) {

            Column(

                modifier = Modifier

                    .fillMaxWidth()

                    .weight(1f)

                    .verticalScroll(rememberScrollState())

                    .padding(horizontal = 20.dp, vertical = 8.dp),

                verticalArrangement = Arrangement.spacedBy(12.dp)

            ) {

                Row(verticalAlignment = Alignment.CenterVertically) {

                    val thumbResId = remember(machine.iconName) {

                        machine.iconName.toIntOrNull()?.takeIf { id ->

                            runCatching { context.getDrawable(id) }.isSuccess

                        }

                    }

                    Box(

                        modifier = Modifier

                            .size(48.dp)

                            .clip(RoundedCornerShape(8.dp))

                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))

                            .clickable(onClick = { onPlayVideo(machine.name) }),

                        contentAlignment = Alignment.Center

                    ) {

                        if (thumbResId != null) {

                            Image(

                                painter = painterResource(thumbResId),

                                contentDescription = null,

                                modifier = Modifier.fillMaxSize(),

                                contentScale = ContentScale.Crop

                            )

                        } else {

                            Icon(

                                Icons.Filled.FitnessCenter,

                                contentDescription = localized("Guía del ejercicio"),

                                tint = MaterialTheme.colorScheme.onSurfaceVariant,

                                modifier = Modifier.size(24.dp)

                            )

                        }

                    }

                    Spacer(Modifier.width(10.dp))

                    Column(Modifier.weight(1f)) {

                        Text(

                            text = localized(machine.name),

                            style = MaterialTheme.typography.headlineSmall,

                            fontFamily = RepDisplayFont,

                            fontWeight = FontWeight.Black,

                            color = MaterialTheme.colorScheme.onSurface

                        )

                    }

                    IconButton(onClick = onClose) {

                        Icon(Icons.Default.Close, contentDescription = localized("Cerrar"))

                    }

                }



                if (voiceStatus.isNotEmpty()) {

                    Text(voiceStatus, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)

                }



                VoiceEntryCard(

                    onVoice = { showVoice = true; voiceStatus = "" },

                    onVideo = { onPlayVideo(machine.name) },

                    showVideo = exerciseVideos.containsKey(machine.name),

                    videoLabel = machine.name

                )



                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                    TonalInput(

                        value = weight,

                        onValueChange = { weight = it },

                        label = localized("Peso kg"),

                        modifier = Modifier.weight(1f)

                    )

                    Row(

                        modifier = Modifier

                            .height(56.dp)

                            .clip(RoundedCornerShape(12.dp))

                            .background(MaterialTheme.colorScheme.surfaceContainerHighest, RoundedCornerShape(12.dp)),

                        verticalAlignment = Alignment.CenterVertically

                    ) {

                        IconButton(

                            onClick = { weight = ((weight.toIntOrNull() ?: 0) - 5).coerceAtLeast(0).toString() },

                            enabled = savedEntry == null

                        ) {

                            Icon(Icons.Default.Remove, contentDescription = localized("Quitar 5 kg"))

                        }

                        IconButton(

                            onClick = { weight = ((weight.toIntOrNull() ?: 0) + 5).toString() },

                            enabled = savedEntry == null

                        ) {

                            Icon(Icons.Default.Add, contentDescription = localized("Añadir 5 kg"))

                        }

                    }

                }



                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                    Text(localized("Series"), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Spacer(Modifier.width(8.dp))

                    SeriesStepper(

                        count = seriesCount,

                        enabled = savedEntry == null,

                        onCountChange = { seriesCount = it }

                    )

                }

                Spacer(Modifier.height(2.dp))

                SeriesSlotsGrid(

                    reps = currentRepsList(),

                    enabled = savedEntry == null,

                    onRepsChange = { newList -> repsPerSet = newList },

                    setTypes = currentSetTypes(),

                    onSetTypeChange = { index, type ->

                        val updated = currentSetTypes().toMutableList()

                        updated[index] = type

                        setTypes = updated

                    }

                )




                if (showRpeRir) {

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {

                        Text(
                            text = localized("RPE / RIR (opcional)"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("RPE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            (6..10).forEach { value ->
                                FilterChip(
                                    selected = rpe == value,
                                    onClick = { rpe = if (rpe == value) null else value },
                                    label = { Text(value.toString(), style = MaterialTheme.typography.labelSmall) },
                                    shape = RoundedCornerShape(8.dp)
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("RIR", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            (0..4).forEach { value ->
                                FilterChip(
                                    selected = rir == value,
                                    onClick = { rir = if (rir == value) null else value },
                                    label = { Text(value.toString(), style = MaterialTheme.typography.labelSmall) },
                                    shape = RoundedCornerShape(8.dp)
                                )
                            }
                        }

                    }

                }

if (previousSets.isNotEmpty()) {

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {

                        Text(

                            text = previousLabel,

                            style = MaterialTheme.typography.labelSmall,

                            color = MaterialTheme.colorScheme.onSurfaceVariant,

                            modifier = Modifier.weight(1f)

                        )

                        previousSuggestion?.let { suggestion ->

                            TextButton(onClick = { weight = (enteredWeight + suggestion).toString() }) {

                                Text(localized("+%s kg", suggestion))

                            }

                        }

                        TextButton(onClick = { previousForReference?.let(::applyPrevious) }) {

                            Text(localized("Usar anterior"))

                        }

                    }

                }

                TonalInput(

                    value = exerciseNote,

                    onValueChange = { exerciseNote = it },

                    label = localized("Nota del ejercicio"),

                    modifier = Modifier.fillMaxWidth()

                )



                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {

                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {

                        val plan = TrainingMath.platePlan(enteredWeight)

                        Text(

                            localized("Discos: %s", localizedPlateSummary(plan.summary, LocalAppLanguage.current == AppLanguage.ENGLISH)),

                            style = MaterialTheme.typography.bodySmall

                        )

                        val ramp = TrainingMath.warmUpRamp(enteredWeight)

                        if (ramp.isNotEmpty()) {

                            Text(

                                localized("Calentamiento: ") + ramp.joinToString(" · ") { "${it.first} kg × ${it.second}" },

                                style = MaterialTheme.typography.bodySmall

                            )

                        }

                        val suggestion = TrainingMath.suggestNextWeight(enteredWeight, currentReps.first().toIntOrNull() ?: 0)

                        Text(

                            if (suggestion != null) localized("Sugerencia: subir a %s kg", suggestion)

                            else localized("Sube cuando llegues a %s reps", TrainingMath.DEFAULT_TOP_REPS),

                            style = MaterialTheme.typography.bodySmall,

                            color = if (suggestion != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant

                        )

                    }

                }



                if (savedEntry != null) {

                    savedEntry?.let { entry ->

                        Text(

                            localized("Guardado. Volumen: %s kg · %s series.", entry.volumeKg(), entry.setsCompleted),

                            fontWeight = FontWeight.SemiBold,

                            color = MaterialTheme.colorScheme.primary

                        )

                    }

                }



                if (group == null) {

                    Surface(

                        modifier = Modifier.fillMaxWidth(),

                        shape = RoundedCornerShape(14.dp),

                        color = MaterialTheme.colorScheme.surfaceContainerHighest,

                        tonalElevation = 0.dp

                    ) {

                        Row(

                            modifier = Modifier.padding(12.dp),

                            verticalAlignment = Alignment.CenterVertically,

                            horizontalArrangement = Arrangement.spacedBy(8.dp)

                        ) {

                            Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)

                            Text(

                                text = localized("Sin grupo: crea una escuadra en Ranked para comparar."),

                                style = MaterialTheme.typography.bodySmall,

                                color = MaterialTheme.colorScheme.onSurfaceVariant,

                                modifier = Modifier.weight(1f)

                            )

                            TextButton(onClick = onOpenProgress) { Text(localized("Ver Ranked")) }

                        }

                    }

                } else {

                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {

                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {

                            Text(

                                localized("TU POSICIÓN EN ESTA MÁQUINA"),

                                style = MaterialTheme.typography.labelSmall,

                                color = MaterialTheme.colorScheme.onSurfaceVariant

                            )

                            Text(

                                comparisonText,

                                style = MaterialTheme.typography.titleMedium,

                                fontWeight = FontWeight.Bold,

                                color = positionColor

                            )

                            Text(

                                "${position.score} RP · mejor ${position.bestWeight} kg",

                                style = MaterialTheme.typography.bodySmall,

                                color = MaterialTheme.colorScheme.onSurfaceVariant

                            )

                            Text(

                                "Grupo: ${group.name}",

                                style = MaterialTheme.typography.labelSmall,

                                color = MaterialTheme.colorScheme.onSurfaceVariant

                            )

                        }

                    }

                }

            }



            HorizontalDivider()

            Column(

                modifier = Modifier

                    .fillMaxWidth()

                    .navigationBarsPadding()

                    .padding(horizontal = 16.dp, vertical = 12.dp),

                verticalArrangement = Arrangement.spacedBy(8.dp)

            ) {

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                    FilledTonalButton(onClick = onClose, modifier = Modifier.weight(1f), shape = RoundedCornerShape(LocalLayoutConfig.current.buttonRadius)) { Text(localized("Cancelar")) }

                    Button(

                        shape = RoundedCornerShape(LocalLayoutConfig.current.buttonRadius),

                        onClick = {

                            if (savedEntry != null) {

                                onClose()

                            } else {

                                val entry = previewEntry ?: return@Button

                                saving = true

                                scope.launch {

                                    database.workoutSetDao().insertWorkoutSet(entry)

                                    savedEntry = entry

                                    saving = false

                                    RestTimerService.start(context, restSeconds)

                                }

                                scope.launch { syncManager.pushPendingSets(userId) }

                            }

                        },

                        enabled = savedEntry != null || (validEntry && !saving),

                        modifier = Modifier.weight(1f)

                    ) {

                        Text(

                            if (saving) localized("Guardando...")

                            else if (savedEntry != null) localized("Cerrar")

                            else localized("Guardar")

                        )

                    }

                }

            }

        }

    }



    if (showVoice) {

        VoiceLogDialog(

            machines = machines.map { it.name },

            routines = emptyList(),

            currentExercise = machine.name,

            onDismiss = { result ->

                showVoice = false

                if (result != null) applyVoiceEntries(result)

            }

        )

    }



    if (showVoiceResult) {

        AlertDialog(

            onDismissRequest = { showVoiceResult = false },

            confirmButton = { TextButton(onClick = { showVoiceResult = false }) { Text(localized("Aceptar")) } },

            dismissButton = {

                TextButton(onClick = {

                    scope.launch {

                        voiceSaved.forEach { database.workoutSetDao().deleteWorkoutSet(it) }

                        baseSets = database.workoutSetDao().getAllWorkoutSetsForUser(userId).filter { it.date >= weekStart }

                        voiceSaved = emptyList()

                        showVoiceResult = false

                        voiceStatus = localized("Deshecho por voz.")

                    }

                }) { Text(localized("Deshacer")) }

            },

            title = { Text(localized("Guardado por voz")) },

            text = {

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {

                    Text(localized("%s ejercicios guardados.", voiceSaved.size))

                    voiceSaved.forEach { set ->

                        Text(

                            localized("• %s · %s kg · %s series", machineNames[set.machineId] ?: localized("Ejercicio"), set.weightKg, set.setsCompleted),

                            style = MaterialTheme.typography.bodySmall

                        )

                    }

                }

            }

        )

    }

}





@Composable

private fun StartRowContent(title: String, meta: String) {

    val scheme = MaterialTheme.colorScheme

    Row(

        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),

        verticalAlignment = Alignment.CenterVertically,

        horizontalArrangement = Arrangement.spacedBy(12.dp)

    ) {

        Surface(shape = CircleShape, color = scheme.primaryContainer, modifier = Modifier.size(36.dp)) {

            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {

                Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = scheme.onPrimaryContainer, modifier = Modifier.size(20.dp))

            }

        }

        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {

            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = scheme.onSurface)

            Text(meta, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)

        }

        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = scheme.onSurfaceVariant, modifier = Modifier.size(20.dp))

    }

}



@Composable

private fun StartWorkoutRow(title: String, meta: String, onClick: () -> Unit) {

    val config = LocalLayoutConfig.current

    val shape = RoundedCornerShape(config.cardRadius.value.dp)

    val content: @Composable () -> Unit = { StartRowContent(title, meta) }

    when (config.cardStyle) {

        CardStyle.DIVIDER_LIST -> {

            Surface(modifier = Modifier.clickable(onClick = onClick), shape = shape, color = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp, border = null) { content() }

            HorizontalDivider()

        }

        CardStyle.OUTLINED -> Surface(

            onClick = onClick,

            shape = shape,

            color = MaterialTheme.colorScheme.surface,

            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),

            tonalElevation = 0.dp

        ) { content() }

        CardStyle.SURFACE -> Surface(

            onClick = onClick,

            shape = shape,

            color = MaterialTheme.colorScheme.surfaceContainerLow,

            tonalElevation = 0.dp,

            border = null

        ) { content() }

    }

}



@Composable

private fun StatsTilesRow(

    todayTitle: String,

    todaySeries: Int,

    todayExercises: Int,

    weekTitle: String,

    weekSeries: Int,

    weekVolume: String

) {

    val scheme = MaterialTheme.colorScheme

    val config = LocalLayoutConfig.current

    val shape = RoundedCornerShape(config.cardRadius.value.dp)

    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {

        listOf(

            todayTitle to "$todaySeries series · $todayExercises ejercicios",

            weekTitle to "$weekSeries series · $weekVolume kg"

        ).forEach { (label, value) ->

            Surface(

                modifier = Modifier.weight(1f).heightIn(min = 76.dp),

                shape = shape,

                color = scheme.surfaceContainerLow,

                tonalElevation = 0.dp,

                border = null

            ) {

                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {

                    Text(label, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)

                    Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = scheme.onSurface, maxLines = 2)

                }

            }

        }

    }

}



@Composable

private fun FlatDataRow(

    title: String,

    meta: String,

    sub: String? = null,

    trailing: String? = null,

    onClick: () -> Unit

) {

    val config = LocalLayoutConfig.current

    val scheme = MaterialTheme.colorScheme

    val shape = RoundedCornerShape(config.cardRadius.value.dp)

    val row: @Composable () -> Unit = {

        Row(

            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),

            verticalAlignment = Alignment.CenterVertically,

            horizontalArrangement = Arrangement.spacedBy(12.dp)

        ) {

            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {

                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = scheme.onSurface)

                Text(meta, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)

                if (sub != null) Text(sub, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)

            }

            if (trailing != null) {

                Text(trailing, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = scheme.primary)

            } else {

                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = scheme.onSurfaceVariant, modifier = Modifier.size(20.dp))

            }

        }

    }

    when (config.cardStyle) {

        CardStyle.DIVIDER_LIST -> {

            Surface(modifier = Modifier.clickable(onClick = onClick), shape = shape, color = scheme.surface, tonalElevation = 0.dp, border = null) { row() }

            HorizontalDivider()

        }

        CardStyle.OUTLINED -> Surface(

            onClick = onClick,

            shape = shape,

            color = scheme.surface,

            border = BorderStroke(1.dp, scheme.outlineVariant),

            tonalElevation = 0.dp

        ) { row() }

        CardStyle.SURFACE -> Surface(

            onClick = onClick,

            shape = shape,

            color = scheme.surfaceContainerLow,

            tonalElevation = 0.dp,

            border = null

        ) { row() }

    }

}



@Composable

private fun FeaturedExerciseList(

    machines: List<MachineEntity>,

    onSelect: (MachineEntity) -> Unit,

    onPlayVideo: (String) -> Unit

) {

    val scheme = MaterialTheme.colorScheme

    val config = LocalLayoutConfig.current

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {

        Text(localized("Ejercicios destacados"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = scheme.onSurface)

        exerciseSeeds.take(6).forEach { exercise ->

            val machine = machines.firstOrNull { it.name == exercise.name }

            Surface(

                onClick = { if (machine != null) onSelect(machine) },

                shape = RoundedCornerShape(config.cardRadius.value.dp),

                color = scheme.surface,

                tonalElevation = 0.dp,

                border = null

            ) {

                Row(

                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),

                    verticalAlignment = Alignment.CenterVertically,

                    horizontalArrangement = Arrangement.spacedBy(12.dp)

                ) {

                    Image(

                        painterResource(exercise.drawable),

                        contentDescription = localized(exercise.name),

                        modifier = Modifier.size(56.dp).clip(RoundedCornerShape(8.dp)),

                        contentScale = ContentScale.Crop

                    )

                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {

                            Text(localized(exercise.name), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = scheme.onSurface)

                            Text("${localized(exercise.category)} · ${localized(exercise.description)}", style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)

                        }

                    IconButton(onClick = { onPlayVideo(exercise.name) }, enabled = exerciseVideos.containsKey(exercise.name)) {

                        Icon(Icons.Filled.PlayArrow, contentDescription = localized(exercise.name), tint = scheme.primary, modifier = Modifier.size(20.dp))

                    }

                }

            }

        }

    }

}



private fun setsLabel(count: Int): String =

    if (count == 1) localized("1 serie") else localized("%s series", count)



private fun goalLabel(goal: FitnessGoal): String = localized(goal.label)



private fun experienceLabel(level: ExperienceLevel?): String = level?.let { localized(it.label) } ?: ""



@Composable

private fun LicenseText(rawRes: Int, title: String) {

    val context = LocalContext.current

    val text by produceState<String?>(initialValue = null, rawRes) {

        value = withContext(Dispatchers.IO) {

            context.resources.openRawResource(rawRes).bufferedReader().use { it.readText() }

        }

    }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {

        Text(title, style = MaterialTheme.typography.titleSmall)

        if (text == null) {

            Text(localized("Cargando..."), style = MaterialTheme.typography.bodySmall)

        } else {

            Text(text!!, style = MaterialTheme.typography.bodySmall)

        }

    }

}

