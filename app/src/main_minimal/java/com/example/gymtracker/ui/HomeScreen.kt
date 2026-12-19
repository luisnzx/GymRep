package com.example.gymtracker.ui

import android.content.Intent
import android.content.Context
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Typography
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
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
import com.example.gymtracker.voice.ParsedSet
import com.example.gymtracker.voice.VoiceLogDialog
import com.example.gymtracker.database.GymTrackerDatabase
import com.example.gymtracker.entities.MachineEntity
import com.example.gymtracker.entities.UserEntity
import com.example.gymtracker.entities.WorkoutSetEntity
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

private const val PRIVACY_POLICY_URL = "https://luisnzx.github.io/GymRep/privacy.html"
private const val TERMS_URL = "https://luisnzx.github.io/GymRep/terms.html"
private const val DELETE_ACCOUNT_URL = "https://luisnzx.github.io/GymRep/delete-account.html"
private const val LICENSES_URL = "https://luisnzx.github.io/GymRep/licenses.html"

private data class ExerciseSeed(val name: String, val category: String, val drawable: Int, val description: String)

private val exerciseSeeds = listOf(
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

private val RepDisplayFont = FontFamily(Font(R.font.anton))
private val RepTextFont = FontFamily(Font(R.font.manrope))
private val RepMonoFont = FontFamily(Font(R.font.jetbrainsmono))

private val RepOrange = Color(0xFFFF6B35)
private val RepLime = Color(0xFFD8FF3E)
private val RepBone = Color(0xFFF2EDE4)
private val RepInk = Color(0xFF0B0C09)
private val RepSurfaceDark = Color(0xFF12140E)
private val RepSurface2Dark = Color(0xFF1B1D17)
private val RepMutedDark = Color(0xFF8E9184)

private val RepTypography = Typography(
    displayLarge = TextStyle(fontFamily = RepDisplayFont, fontSize = 46.sp, fontWeight = FontWeight.Black, letterSpacing = (-1).sp),
    headlineLarge = TextStyle(fontFamily = RepDisplayFont, fontSize = 36.sp, fontWeight = FontWeight.Black),
    headlineMedium = TextStyle(fontFamily = RepDisplayFont, fontSize = 28.sp, fontWeight = FontWeight.Black),
    titleLarge = TextStyle(fontFamily = RepTextFont, fontSize = 24.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontFamily = RepTextFont, fontSize = 17.sp, fontWeight = FontWeight.SemiBold),
    titleSmall = TextStyle(fontFamily = RepTextFont, fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontFamily = RepTextFont, fontSize = 16.sp),
    bodyMedium = TextStyle(fontFamily = RepTextFont, fontSize = 14.sp),
    bodySmall = TextStyle(fontFamily = RepTextFont, fontSize = 12.sp),
    labelLarge = TextStyle(fontFamily = RepTextFont, fontSize = 14.sp, fontWeight = FontWeight.Bold),
    labelMedium = TextStyle(fontFamily = RepTextFont, fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
    labelSmall = TextStyle(fontFamily = RepTextFont, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
)

@Composable
fun GymAppTheme(
    darkTheme: Boolean,
    design: DesignTheme = DesignTheme.CLASSIC,
    content: @Composable () -> Unit
) {
    val light: androidx.compose.material3.ColorScheme
    val dark: androidx.compose.material3.ColorScheme
    val typography: Typography
    val shapes: androidx.compose.material3.Shapes
    when (design) {
        DesignTheme.CLASSIC -> {
            light = androidx.compose.material3.lightColorScheme(
                primary = RepOrange,
                onPrimary = RepInk,
                primaryContainer = Color(0xFFFFE0D2),
                onPrimaryContainer = Color(0xFF3A170C),
                secondary = RepLime,
                onSecondary = RepInk,
                secondaryContainer = Color(0xFFE9FFB0),
                onSecondaryContainer = Color(0xFF1B1D17),
                tertiary = RepLime,
                onTertiary = RepInk,
                background = RepBone,
                onBackground = RepInk,
                surface = Color(0xFFFBF8F1),
                onSurface = RepInk,
                surfaceVariant = Color(0xFFE8E2D6),
                onSurfaceVariant = Color(0xFF5E6255),
                surfaceContainerLow = Color(0xFFF1ECE1),
                outline = Color(0xFF8A8577),
                outlineVariant = Color(0xFFD8D2C4),
                error = Color(0xFFB3261E),
                onError = Color.White,
                errorContainer = Color(0xFFFDDCDE),
                onErrorContainer = Color(0xFF410E0B)
            )
            dark = androidx.compose.material3.darkColorScheme(
                primary = RepOrange,
                onPrimary = RepInk,
                primaryContainer = Color(0xFF3A170C),
                onPrimaryContainer = Color(0xFFFFDDD3),
                secondary = RepLime,
                onSecondary = RepInk,
                secondaryContainer = Color(0xFF35352B),
                onSecondaryContainer = Color(0xFFE5E2D1),
                tertiary = RepLime,
                onTertiary = RepInk,
                background = RepInk,
                onBackground = RepBone,
                surface = RepSurfaceDark,
                onSurface = RepBone,
                surfaceVariant = RepSurface2Dark,
                onSurfaceVariant = RepMutedDark,
                surfaceContainerLow = RepSurface2Dark,
                outline = Color(0xFF9A9E8E),
                outlineVariant = Color(0xFF2A2D24),
                error = Color(0xFFFFB4AB),
                onError = Color(0xFF690101),
                errorContainer = Color(0xFF93000A),
                onErrorContainer = Color(0xFFFFDAD6)
            )
            typography = RepTypography
            shapes = androidx.compose.material3.Shapes()
        }
        DesignTheme.ONYX -> {
            light = androidx.compose.material3.lightColorScheme(
                primary = Color(0xFF0B0C09),
                onPrimary = Color(0xFFD8FF3E),
                primaryContainer = Color(0xFFD8FF3E),
                onPrimaryContainer = Color(0xFF0B0C09),
                secondary = Color(0xFFE4572E),
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFFBE0D5),
                onSecondaryContainer = Color(0xFF3E1107),
                tertiary = Color(0xFF2F6B4F),
                onTertiary = Color.White,
                tertiaryContainer = Color(0xFFCDEBD8),
                onTertiaryContainer = Color(0xFF103722),
                background = Color(0xFFF4F1E9),
                onBackground = Color(0xFF14160F),
                surface = Color.White,
                onSurface = Color(0xFF14160F),
                surfaceVariant = Color(0xFFE7E3D8),
                onSurfaceVariant = Color(0xFF4C4F45),
                surfaceContainerLow = Color(0xFFF0EDE3),
                outline = Color(0xFF8A8D82),
                outlineVariant = Color(0xFFD9D6CA),
                error = Color(0xFFB3261E),
                onError = Color.White,
                errorContainer = Color(0xFFFDDCDE),
                onErrorContainer = Color(0xFF410E0B)
            )
            dark = androidx.compose.material3.darkColorScheme(
                primary = Color(0xFFD8FF3E),
                onPrimary = Color(0xFF0B0C09),
                primaryContainer = Color(0xFF353D14),
                onPrimaryContainer = Color(0xFFE4FF7A),
                secondary = Color(0xFFFF8A5C),
                onSecondary = Color(0xFF3E1107),
                secondaryContainer = Color(0xFF4A2418),
                onSecondaryContainer = Color(0xFFFFDACD),
                tertiary = Color(0xFF8FBF9E),
                onTertiary = Color(0xFF0E2A1A),
                tertiaryContainer = Color(0xFF1E3A28),
                onTertiaryContainer = Color(0xFFCDEBD8),
                background = Color(0xFF0B0C09),
                onBackground = Color(0xFFE9E6DA),
                surface = Color(0xFF12140F),
                onSurface = Color(0xFFE9E6DA),
                surfaceVariant = Color(0xFF1E2119),
                onSurfaceVariant = Color(0xFFA2A79A),
                surfaceContainerLow = Color(0xFF1C1F18),
                outline = Color(0xFF565B4C),
                outlineVariant = Color(0xFF2E3328),
                error = Color(0xFFFFB4AB),
                onError = Color(0xFF690101),
                errorContainer = Color(0xFF93000A),
                onErrorContainer = Color(0xFFFFDAD6)
            )
            typography = RepTypography
            shapes = androidx.compose.material3.Shapes(
                small = androidx.compose.foundation.shape.RoundedCornerShape(4.dp),
                medium = androidx.compose.foundation.shape.RoundedCornerShape(6.dp),
                large = androidx.compose.foundation.shape.RoundedCornerShape(10.dp)
            )
        }
        DesignTheme.PAPER -> {
            light = androidx.compose.material3.lightColorScheme(
                primary = Color(0xFFD6492B),
                onPrimary = Color(0xFFFFF7F1),
                primaryContainer = Color(0xFFFBE0D5),
                onPrimaryContainer = Color(0xFF3E1107),
                secondary = Color(0xFF2F6B4F),
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFCDEBD8),
                onSecondaryContainer = Color(0xFF103722),
                tertiary = Color(0xFFB07A2A),
                onTertiary = Color.White,
                tertiaryContainer = Color(0xFFF2DFC0),
                onTertiaryContainer = Color(0xFF3D2A0E),
                background = Color(0xFFF5EFE3),
                onBackground = Color(0xFF1C1812),
                surface = Color(0xFFFCFAF4),
                onSurface = Color(0xFF1C1812),
                surfaceVariant = Color(0xFFE9E1D0),
                onSurfaceVariant = Color(0xFF5C5648),
                surfaceContainerLow = Color(0xFFF0EADD),
                outline = Color(0xFF8B8474),
                outlineVariant = Color(0xFFD9D0BE),
                error = Color(0xFFB3261E),
                onError = Color.White,
                errorContainer = Color(0xFFFDDCDE),
                onErrorContainer = Color(0xFF410E0B)
            )
            dark = androidx.compose.material3.darkColorScheme(
                primary = Color(0xFFFF9B76),
                onPrimary = Color(0xFF3E1107),
                primaryContainer = Color(0xFF5A2116),
                onPrimaryContainer = Color(0xFFFFDDD0),
                secondary = Color(0xFF8FBF9E),
                onSecondary = Color(0xFF103722),
                secondaryContainer = Color(0xFF1E3A28),
                onSecondaryContainer = Color(0xFFCDEBD8),
                tertiary = Color(0xFFE3C58F),
                onTertiary = Color(0xFF3D2A0E),
                tertiaryContainer = Color(0xFF3D2F1B),
                onTertiaryContainer = Color(0xFFF2DFC0),
                background = Color(0xFF15120E),
                onBackground = Color(0xFFEDE6D8),
                surface = Color(0xFF1C1813),
                onSurface = Color(0xFFEDE6D8),
                surfaceVariant = Color(0xFF2B251D),
                onSurfaceVariant = Color(0xFFB6AD99),
                surfaceContainerLow = Color(0xFF262119),
                outline = Color(0xFF6E6657),
                outlineVariant = Color(0xFF352F26),
                error = Color(0xFFFFB4AB),
                onError = Color(0xFF690101),
                errorContainer = Color(0xFF93000A),
                onErrorContainer = Color(0xFFFFDAD6)
            )
            typography = Typography(
                displayLarge = TextStyle(fontFamily = FontFamily.Serif, fontSize = 44.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.5).sp),
                headlineLarge = TextStyle(fontFamily = FontFamily.Serif, fontSize = 34.sp, fontWeight = FontWeight.SemiBold),
                headlineMedium = TextStyle(fontFamily = FontFamily.Serif, fontSize = 26.sp, fontWeight = FontWeight.Medium),
                titleLarge = TextStyle(fontFamily = RepTextFont, fontSize = 24.sp, fontWeight = FontWeight.SemiBold),
                titleMedium = TextStyle(fontFamily = RepTextFont, fontSize = 17.sp, fontWeight = FontWeight.SemiBold),
                titleSmall = TextStyle(fontFamily = RepTextFont, fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
                bodyLarge = TextStyle(fontFamily = RepTextFont, fontSize = 16.sp),
                bodyMedium = TextStyle(fontFamily = RepTextFont, fontSize = 14.sp),
                bodySmall = TextStyle(fontFamily = RepTextFont, fontSize = 12.sp),
                labelLarge = TextStyle(fontFamily = RepTextFont, fontSize = 14.sp, fontWeight = FontWeight.Bold),
                labelMedium = TextStyle(fontFamily = RepTextFont, fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
                labelSmall = TextStyle(fontFamily = RepTextFont, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            )
            shapes = androidx.compose.material3.Shapes(
                small = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                medium = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
                large = androidx.compose.foundation.shape.RoundedCornerShape(28.dp)
            )
        }
        DesignTheme.MONO -> {
            light = androidx.compose.material3.lightColorScheme(
                primary = Color(0xFF000000),
                onPrimary = Color(0xFF00FF00),
                primaryContainer = Color(0xFF00FF00),
                onPrimaryContainer = Color(0xFF000000),
                secondary = Color(0xFF00FF00),
                onSecondary = Color(0xFF000000),
                secondaryContainer = Color(0xFFE5E5E5),
                onSecondaryContainer = Color(0xFF000000),
                tertiary = Color(0xFF000000),
                onTertiary = Color(0xFF00FF00),
                tertiaryContainer = Color(0xFF000000),
                onTertiaryContainer = Color(0xFF00FF00),
                background = Color(0xFFFFFFFF),
                onBackground = Color(0xFF000000),
                surface = Color(0xFFFFFFFF),
                onSurface = Color(0xFF000000),
                surfaceVariant = Color(0xFFF0F0F0),
                onSurfaceVariant = Color(0xFF4A4A4A),
                surfaceContainerLow = Color(0xF2F2F2),
                outline = Color(0xFF000000),
                outlineVariant = Color(0xFFBDBDBD),
                error = Color(0xFFB3261E),
                onError = Color(0xFFFFFFFF),
                errorContainer = Color(0xFFFDDCDE),
                onErrorContainer = Color(0xFF410E0B)
            )
            dark = androidx.compose.material3.darkColorScheme(
                primary = Color(0xFF00FF00),
                onPrimary = Color(0xFF000000),
                primaryContainer = Color(0xFF00FF00),
                onPrimaryContainer = Color(0xFF000000),
                secondary = Color(0xFFFFFFFF),
                onSecondary = Color(0xFF000000),
                secondaryContainer = Color(0xFF1F1F1F),
                onSecondaryContainer = Color(0xFFE5E5E5),
                tertiary = Color(0xFFFFFFFF),
                onTertiary = Color(0xFF000000),
                tertiaryContainer = Color(0xFF2B2B2B),
                onTertiaryContainer = Color(0xFFFFFFFF),
                background = Color(0xFF000000),
                onBackground = Color(0xFFFFFFFF),
                surface = Color(0xFF0A0A0A),
                onSurface = Color(0xFFFFFFFF),
                surfaceVariant = Color(0xFF1A1A1A),
                onSurfaceVariant = Color(0xFFA0A0A0),
                surfaceContainerLow = Color(0xFF141414),
                outline = Color(0xFF8A8A8A),
                outlineVariant = Color(0xFF333333),
                error = Color(0xFFFFB4AB),
                onError = Color(0xFF690101),
                errorContainer = Color(0xFF93000A),
                onErrorContainer = Color(0xFFFFDAD6)
            )
            typography = Typography(
                displayLarge = TextStyle(fontFamily = RepDisplayFont, fontSize = 46.sp, fontWeight = FontWeight.Black, letterSpacing = (-1).sp),
                headlineLarge = TextStyle(fontFamily = RepDisplayFont, fontSize = 36.sp, fontWeight = FontWeight.Black),
                headlineMedium = TextStyle(fontFamily = RepDisplayFont, fontSize = 28.sp, fontWeight = FontWeight.Black),
                titleLarge = TextStyle(fontFamily = RepTextFont, fontSize = 24.sp, fontWeight = FontWeight.Bold),
                titleMedium = TextStyle(fontFamily = RepTextFont, fontSize = 17.sp, fontWeight = FontWeight.Bold),
                titleSmall = TextStyle(fontFamily = RepMonoFont, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
                bodyLarge = TextStyle(fontFamily = RepTextFont, fontSize = 16.sp),
                bodyMedium = TextStyle(fontFamily = RepTextFont, fontSize = 14.sp),
                bodySmall = TextStyle(fontFamily = RepMonoFont, fontSize = 11.sp, letterSpacing = 0.4.sp),
                labelLarge = TextStyle(fontFamily = RepMonoFont, fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                labelMedium = TextStyle(fontFamily = RepMonoFont, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
                labelSmall = TextStyle(fontFamily = RepMonoFont, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp)
            )
            shapes = androidx.compose.material3.Shapes(
                small = androidx.compose.foundation.shape.RoundedCornerShape(0.dp),
                medium = androidx.compose.foundation.shape.RoundedCornerShape(2.dp),
                large = androidx.compose.foundation.shape.RoundedCornerShape(4.dp)
            )
        }
    }
    androidx.compose.material3.MaterialTheme(
        colorScheme = if (darkTheme) dark else light,
        typography = typography,
        shapes = shapes,
        content = content
    )
}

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
        var darkTheme by remember { mutableStateOf(prefs.getBoolean("dark_theme", true)) }
        var designTheme by remember { mutableStateOf(DesignTheme.fromPref(prefs.getString("design_theme", null))) }
        var appLanguage by remember { mutableStateOf(readAppLanguage(prefs)) }
        LaunchedEffect(appLanguage) { AppLanguageState.english = appLanguage == AppLanguage.ENGLISH }
        var tab by remember { mutableIntStateOf(0) }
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
                Scaffold(bottomBar = {
                    NavigationBar {
                        NavigationBarItem(selected = tab == 0, onClick = { tab = 0 }, icon = { Icon(Icons.Default.Home, null) }, label = { Text(localized("Inicio"), fontSize = 10.sp, maxLines = 1, softWrap = false) })
                        NavigationBarItem(selected = tab == 1, onClick = { tab = 1 }, icon = { Icon(Icons.Default.FitnessCenter, null) }, label = { Text(localized("Ejercicios"), fontSize = 10.sp, maxLines = 1, softWrap = false) })
                        NavigationBarItem(selected = tab == 2, onClick = { tab = 2 }, icon = { Icon(Icons.Default.CalendarMonth, null) }, label = { Text(localized("Rutinas"), fontSize = 10.sp, maxLines = 1, softWrap = false) })
                        NavigationBarItem(selected = tab == 3, onClick = { tab = 3 }, icon = { Icon(Icons.Default.BarChart, null) }, label = { Text(localized("Progreso"), fontSize = 10.sp, maxLines = 1, softWrap = false) })
                        NavigationBarItem(selected = tab == 4, onClick = { tab = 4 }, icon = { Icon(Icons.Default.EmojiEvents, null) }, label = { Text(if (LocalAppLanguage.current == AppLanguage.ENGLISH) localized("Ranked") else "Posiciones", fontSize = 10.sp, maxLines = 1, softWrap = false) })
                        NavigationBarItem(selected = tab == 5, onClick = { tab = 5 }, icon = { Icon(Icons.Default.Person, null) }, label = { Text(localized("Perfil"), fontSize = 10.sp, maxLines = 1, softWrap = false) })
                    }
                }) { padding ->
                    Box(Modifier.fillMaxSize().padding(padding)) {
                        when (tab) {
                            0 -> HomeTab(database, userId, userName, currentUser, syncManager)
                            1 -> ExercisesTab(database, userId, userName, syncManager)
                            2 -> RoutinesTab(database, userId, userName, syncManager)
                            3 -> ProgressTab(database, userId)
                            4 -> RankedTab(database, prefs, userId, userName)
                            5 -> ProfileTab(database, darkTheme, prefs, userId, userName, onLogout, syncManager, onEditPlan = { showPlanEditor = true }, onDeleteAccount = onDeleteAccount, onLanguageChange = { appLanguage = it; prefs.edit().putString("app_language", it.code).apply() }, designTheme = designTheme, onThemeChange = { enabled -> darkTheme = enabled }, onDesignChange = { d -> designTheme = d; prefs.edit().putString("design_theme", d.pref).apply() })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeTab(
    database: GymTrackerDatabase,
    userId: Long,
    userName: String,
    user: UserEntity?,
    syncManager: SyncManager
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
    val todaySetsList = allSets.filter { it.date >= todayStart }
    val weekSetsList = allSets.filter { it.date >= weekStart }
    val todaySets = todaySetsList.size
    val weekSets = weekSetsList.size
    val weekVolume = weekSetsList.sumOf { it.volumeKg() }
    val lastDay = allSets.maxOfOrNull { it.date }?.let { Instant.ofEpochMilli(it).atZone(zone).toLocalDate() }
    val lastSets = allSets.filter {
        lastDay != null && Instant.ofEpochMilli(it.date).atZone(zone).toLocalDate() == lastDay
    }
    val lastVolume = lastSets.sumOf { it.volumeKg() }
    val bestSet = lastSets.maxByOrNull { it.weightKg * it.totalReps() }
    val dateLocale = if (LocalAppLanguage.current == AppLanguage.ENGLISH) Locale.ENGLISH else Locale("es", "ES")
        val lastLabel = lastDay?.let { DateTimeFormatter.ofPattern("d MMM", dateLocale).format(it) }
        val fmt = NumberFormat.getIntegerInstance(dateLocale)

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
                    Text(localized("Buen entrenamiento"), style = androidx.compose.material3.MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text(localized("Tu sesión está lista"), style = androidx.compose.material3.MaterialTheme.typography.bodyMedium, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                }
                item {
                    PlanOverviewCard(plan = plan)
                }
                item {
                    Card(
                        onClick = { quickRoutine = quickStartRoutine },
                        colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.primary),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(localized("SESION DE HOY"),
                                    style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                                    color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                                )
                                Spacer(Modifier.weight(1f))
                                Text(localized("3 ejercicios"),
                                    style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                                    color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                                )
                            }
                            Text(
                                localized(quickStartRoutine.first),
                                                                style = TextStyle(
                                                                    fontFamily = RepDisplayFont,
                                                                    fontSize = 34.sp,
                                                                    fontWeight = FontWeight.Black,
                                                                    color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary
                                                                )
                                                            )
                                                            Text(
                                                                localized(quickStartRoutine.second.joinToString(" · ")),
                                style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                                color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier.size(48.dp).clip(androidx.compose.foundation.shape.CircleShape).background(androidx.compose.material3.MaterialTheme.colorScheme.onPrimary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.PlayArrow,
                                        null,
                                        tint = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(localized("Comenzar sesión"), color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                                    Text(
                                        localized("~%s min · 9 series", plan.sessionMinutes),
                                        color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
                                        style = androidx.compose.material3.MaterialTheme.typography.bodySmall
                                    )
                                }
                                Text(localized("→"), color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary, fontSize = 24.sp)
                            }
                        }
                    }
                }
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Card(modifier = Modifier.weight(1f), shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)) {
                            Column(Modifier.padding(14.dp)) {
                                Text(localized("Hoy"), style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(localized("%s series", todaySets), style = androidx.compose.material3.MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                                                                Text(localized("%s ejercicios", todaySetsList.map { it.machineId }.distinct().size), style = androidx.compose.material3.MaterialTheme.typography.bodySmall)
                            }
                        }
                        Card(modifier = Modifier.weight(1f), shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)) {
                            Column(Modifier.padding(14.dp)) {
                                Text(localized("Esta semana"), style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(localized("%s series", weekSets), style = androidx.compose.material3.MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                                Text("${fmt.format(weekVolume)} kg", style = androidx.compose.material3.MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(18.dp),
                        colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(localized("ÚLTIMA SESIÓN"), style = androidx.compose.material3.MaterialTheme.typography.labelSmall, color = androidx.compose.material3.MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.weight(1f))
                                Text(lastLabel ?: "—", style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(
                                if (lastSets.isEmpty()) localized("Todavía no hay sesiones. Empieza hoy.")
                                                                else localized("%s kg de volumen · %s series", fmt.format(lastVolume), lastSets.size),
                                                                style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                                                                fontWeight = FontWeight.SemiBold
                                                            )
                                                            if (bestSet != null) {
                                                                Text(
                                                                    localized("Mejor serie: %s kg · %s series", bestSet.weightKg, bestSet.setsCompleted),
                                    style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                                    color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
        item { Text(localized("Ejercicios destacados"), style = androidx.compose.material3.MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) }
        items(exerciseSeeds.take(6)) { exercise ->
                    val context = LocalContext.current
                    val machine = machines.firstOrNull { it.name == exercise.name }
            Card(onClick = { if (machine != null) selectedMachine = machine }, modifier = Modifier.fillMaxWidth(), shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Image(painterResource(exercise.drawable), null, modifier = Modifier.size(82.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(10.dp)), contentScale = ContentScale.Fit)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                                                Text(localized(exercise.name), fontWeight = FontWeight.SemiBold)
                                                                                                Text(localized(exercise.category) + " · " + localized(exercise.description), style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            if (exerciseVideos.containsKey(exercise.name)) {
                                                                                            IconButton(onClick = { onPlayVideo(exercise.name) }) {
                                                                                                Icon(Icons.Default.PlayArrow, contentDescription = "Ver video: ${exercise.name}", tint = androidx.compose.material3.MaterialTheme.colorScheme.primary)
                                                                                            }
                                                                                        }
                                        }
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
            onPlayVideo = onPlayVideo
        ) { quickRoutine = null }
    }
    selectedMachine?.let { machine ->
        WorkoutDialog(database, machine, machines, userId, userName, syncManager, onPlayVideo = onPlayVideo) { selectedMachine = null }
    }
        videoExercise?.let { name ->
            ExerciseVideoOverlay(name) { videoExercise = null }
        }
    }

@Composable
private fun ExercisesTab(
    database: GymTrackerDatabase,
    userId: Long,
    userName: String,
    syncManager: SyncManager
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
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text(localized("Ejercicios"), style = androidx.compose.material3.MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold) }
        item { LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) { items(categories) { name -> FilterChip(selected = category == name, onClick = { category = name }, label = { Text(localized(name)) }) } } }
        items(visible) { exercise ->
                    val context = LocalContext.current
                    Card(onClick = { selected = exercise }, modifier = Modifier.fillMaxWidth(), shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)) {
                Row(Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                    Image(painterResource(exercise.drawable), null, modifier = Modifier.size(104.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(10.dp)), contentScale = ContentScale.Fit)
                    Spacer(Modifier.width(12.dp)); Column(Modifier.weight(1f)) {
                        Text(localized(exercise.name), fontWeight = FontWeight.SemiBold)
                                                Text(localized(exercise.description), style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                                                Text(localized(exercise.category), style = androidx.compose.material3.MaterialTheme.typography.labelMedium, color = androidx.compose.material3.MaterialTheme.colorScheme.primary)
                                            }
                                            if (exerciseVideos.containsKey(exercise.name)) {
                                                                                            IconButton(onClick = { onPlayVideo(exercise.name) }) {
                                                                                                Icon(Icons.Default.PlayArrow, contentDescription = "Ver video: ${exercise.name}", tint = androidx.compose.material3.MaterialTheme.colorScheme.primary)
                                                                                            }
                                                                                        }
                                        }
            }
        }
    }
    selected?.let { exercise ->
        val machine = machines.firstOrNull { it.name == exercise.name }
        if (machine != null) WorkoutDialog(database, machine, machines, userId, userName, syncManager, onPlayVideo = onPlayVideo) { selected = null }
            }
            videoExercise?.let { name ->
                ExerciseVideoOverlay(name) { videoExercise = null }
            }
        }

@Composable
private fun RoutinesTab(
    database: GymTrackerDatabase,
    userId: Long,
    userName: String,
    syncManager: SyncManager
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
        var videoExercise by remember { mutableStateOf<String?>(null) }
        val onPlayVideo = { name: String -> if (exerciseVideos.containsKey(name)) videoExercise = name }
        fun loadCustomRoutines(): List<Pair<String, List<String>>> = prefs.getStringSet("custom_routines", emptySet()).orEmpty().mapNotNull { encoded ->
        val parts = encoded.split("\n", limit = 2)
        if (parts.size == 2) parts[0] to parts[1].split("|").filter { it.isNotBlank() } else null
    }.sortedBy { it.first }
    fun saveCustomRoutines(routines: List<Pair<String, List<String>>>) {
        prefs.edit().putStringSet("custom_routines", routines.map { (name, exercises) -> name + "\n" + exercises.joinToString("|") }.toSet()).apply()
    }

    val presetRoutines = listOf(
        "Torso completo" to listOf("Press de banca", "Jalón al pecho", "Press de hombros"),
        "Piernas y glúteos" to listOf("Sentadilla con barra", "Prensa de piernas", "Hip thrust"),
        "Espalda y brazos" to listOf("Peso muerto", "Jalón al pecho", "Curl de bíceps"),
        "Empuje: pecho, hombros y tríceps" to listOf("Press de banca inclinado", "Elevaciones laterales", "Press francés"),
        "Jalar: espalda y bíceps" to listOf("Dominadas", "Remo sentado", "Curl con barra"),
        "Piernas completo" to listOf("Sentadilla búlgara", "Peso muerto rumano", "Elevación de gemelos")
    )
    var customRoutines by remember { mutableStateOf(loadCustomRoutines()) }
    var showCreate by remember { mutableStateOf(false) }
    var nameInput by remember { mutableStateOf("") }
    var exerciseSearch by remember { mutableStateOf("") }
    var exerciseCategory by remember { mutableStateOf("Todas") }
    var selectedExerciseNames by remember { mutableStateOf(emptyList<String>()) }
    val machines by database.machineDao().getAllMachines().observeAsState(emptyList())
    var activeRoutine by remember { mutableStateOf<Pair<String, List<String>>?>(null) }
    var sessionRoutine by remember { mutableStateOf<Pair<String, List<String>>?>(null) }
    val exerciseCategories = listOf("Todas") + exerciseSeeds.map { it.category }.distinct()
    val visibleExercises = exerciseSeeds.filter { exercise ->
        (exerciseCategory == "Todas" || exercise.category == exerciseCategory) &&
            (exerciseSearch.isBlank() || exercise.name.contains(exerciseSearch, ignoreCase = true))
    }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text(localized("Mis rutinas"), style = androidx.compose.material3.MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(localized("Crea entrenamientos para tus días"), style = androidx.compose.material3.MaterialTheme.typography.bodyMedium, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            Button(onClick = {
                nameInput = ""
                exerciseSearch = ""
                exerciseCategory = "Todas"
                selectedExerciseNames = emptyList()
                showCreate = true
            }, modifier = Modifier.fillMaxWidth()) { Text(localized("Crear rutina")) }
        }
        item { Text(localized("Rutinas predeterminadas"), style = androidx.compose.material3.MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) }
        items(presetRoutines) { routine ->
            Card(modifier = Modifier.fillMaxWidth(), shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(localized(routine.first), style = androidx.compose.material3.MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(localized("%s ejercicios · 3 series", routine.second.size), style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = androidx.compose.material3.MaterialTheme.colorScheme.primary)
                    }
                    Spacer(Modifier.height(10.dp))
                    routine.second.forEach { exerciseName ->
                        val exercise = exerciseSeeds.firstOrNull { it.name == exerciseName }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (exercise != null) {
                                Image(painterResource(exercise.drawable), localized(exercise.name), modifier = Modifier.size(36.dp).clip(RoundedCornerShape(6.dp)), contentScale = ContentScale.Fit)
                                Spacer(Modifier.width(8.dp))
                            }
                            Text(localized(exerciseName), style = androidx.compose.material3.MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { activeRoutine = routine }, modifier = Modifier.weight(1f)) {
                            Text(localized("Ver rutina"))
                        }
                        Button(onClick = { sessionRoutine = routine }, modifier = Modifier.weight(1f)) {
                            Text(localized("Empezar"))
                        }
                    }
                }
            }
        }
        if (customRoutines.isNotEmpty()) {
            item { Text(localized("Tus rutinas"), style = androidx.compose.material3.MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) }
            items(customRoutines) { routine ->
                Card(modifier = Modifier.fillMaxWidth(), shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        Text(localized(routine.first), style = androidx.compose.material3.MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(localized("%s ejercicios · 3 series", routine.second.size), style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(8.dp))
                        routine.second.forEach { exerciseName ->
                            val exercise = exerciseSeeds.firstOrNull { it.name == exerciseName }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (exercise != null) {
                                    Image(painterResource(exercise.drawable), localized(exercise.name), modifier = Modifier.size(36.dp).clip(RoundedCornerShape(6.dp)), contentScale = ContentScale.Fit)
                                    Spacer(Modifier.width(8.dp))
                                }
                                Text(localized(exerciseName))
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { activeRoutine = routine }, modifier = Modifier.weight(1f)) { Text(localized("Ver rutina")) }
                            Button(onClick = { sessionRoutine = routine }, modifier = Modifier.weight(1f)) { Text(localized("Empezar")) }
                        }
                        TextButton(onClick = {
                            val updated = customRoutines.filterNot { it == routine }
                            customRoutines = updated
                            saveCustomRoutines(updated)
                        }) { Text(localized("Eliminar rutina")) }
                    }
                }
            }
        }
    }

    if (showCreate) {
        AlertDialog(
            onDismissRequest = { showCreate = false },
            confirmButton = {
                TextButton(
                    enabled = nameInput.isNotBlank() && selectedExerciseNames.isNotEmpty(),
                    onClick = {
                    val exercises = selectedExerciseNames
                    if (nameInput.trim().isNotEmpty() && exercises.isNotEmpty()) {
                        val updated = customRoutines + (nameInput.trim() to exercises)
                        customRoutines = updated
                        saveCustomRoutines(updated)
                        showCreate = false
                    }
                }) { Text(localized("Guardar")) }
            },
            dismissButton = { TextButton(onClick = { showCreate = false }) { Text(localized("Cancelar")) } },
            title = { Text(localized("Nueva rutina")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = nameInput, onValueChange = { nameInput = it }, label = { Text(localized("Nombre del día")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = exerciseSearch, onValueChange = { exerciseSearch = it }, label = { Text(localized("Buscar ejercicio")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(exerciseCategories) { categoryName ->
                            FilterChip(selected = exerciseCategory == categoryName, onClick = { exerciseCategory = categoryName }, label = { Text(categoryName) })
                        }
                    }
                    Text("Seleccionados: ${selectedExerciseNames.size}", style = androidx.compose.material3.MaterialTheme.typography.labelLarge)
                    LazyColumn(Modifier.heightIn(max = 300.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        items(visibleExercises) { exercise ->
                            val checked = exercise.name in selectedExerciseNames
                            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                                Image(painterResource(exercise.drawable), localized(exercise.name), modifier = Modifier.size(48.dp).clip(RoundedCornerShape(7.dp)), contentScale = ContentScale.Fit)
                                Spacer(Modifier.width(8.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(localized(exercise.name), fontWeight = FontWeight.Medium)
                                    Text(localized(exercise.category) + " · " + localized(exercise.description), style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Checkbox(checked = checked, onCheckedChange = { shouldSelect ->
                                    selectedExerciseNames = if (shouldSelect) selectedExerciseNames + exercise.name else selectedExerciseNames - exercise.name
                                })
                            }
                        }
                    }
                }
            }
        )
    }

    activeRoutine?.let { routine ->
        AlertDialog(
            onDismissRequest = { activeRoutine = null },
            confirmButton = {
                TextButton(onClick = { activeRoutine = null }) { Text(localized("Cerrar")) }
            },
            title = { Text(localized(routine.first)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    routine.second.forEach { exerciseName ->
                        val exercise = exerciseSeeds.firstOrNull { it.name == exerciseName }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (exercise != null) {
                                Image(painterResource(exercise.drawable), localized(exercise.name), modifier = Modifier.size(42.dp).clip(RoundedCornerShape(6.dp)), contentScale = ContentScale.Fit)
                                Spacer(Modifier.width(8.dp))
                            }
                            Text("$exerciseName · 3 series")
                        }
                    }
                }
            }
        )
    }

    sessionRoutine?.let { routine ->
            RoutineSessionDialog(database, routine, machines, userId, userName, syncManager, onPlayVideo = onPlayVideo) { sessionRoutine = null }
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
            Text(if (LocalAppLanguage.current == AppLanguage.ENGLISH) localized("Ranked") else "Posiciones", style = androidx.compose.material3.MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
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
                        context.startActivity(Intent.createChooser(sendIntent, "Compartir rango"))
                    }, modifier = Modifier.fillMaxWidth()) { Text(localized("Compartir mi rango y máquinas")) }
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(localized("Mis grupos"), modifier = Modifier.weight(1f), style = androidx.compose.material3.MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                OutlinedButton(onClick = { groupNameInput = ""; showCreateGroup = true }) { Text(localized("Crear grupo")) }
            }
            if (groups.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(groups) { group ->
                        FilterChip(selected = group.id == selectedGroupId, onClick = { selectedGroupId = group.id }, label = { Text(group.name) })
                    }
                }
            }
        }
        if (selectedGroup != null) {
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(selectedGroup.name, style = androidx.compose.material3.MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("${leaderboard.size} competidores · semana actual", style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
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
                        OutlinedTextField(value = sharedCode, onValueChange = { sharedCode = it }, label = { Text(localized("Código de GymTracker")) }, minLines = 2, modifier = Modifier.fillMaxWidth())
                        Button(onClick = {
                            val invite = parseGroupInviteCode(sharedCode)
                            if (invite != null) {
                                val existing = groups.firstOrNull { it.id == invite.id }
                                val updated = if (existing == null) groups + invite else groups
                                persistGroups(updated)
                                selectedGroupId = invite.id
                                sharedCode = ""
                                statusMessage = "Grupo ${invite.name} añadido. Importa los rangos de tus amigos para verlos."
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
                                        statusMessage = "${imported.name} añadido a ${target.name}."
                                    }
                                }
                            }
                        }, modifier = Modifier.fillMaxWidth()) { Text(localized("Añadir")) }
                        if (statusMessage.isNotEmpty()) Text(statusMessage, style = androidx.compose.material3.MaterialTheme.typography.bodySmall)
                    }
                }
            }
            item { Text("Clasificación · ${selectedGroup.name}", style = androidx.compose.material3.MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) }
            items(leaderboard) { entry ->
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
                OutlinedTextField(value = groupNameInput, onValueChange = { groupNameInput = it }, label = { Text(localized("Nombre del grupo")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        )
    }
}

@Composable
private fun ProgressTab(
    database: GymTrackerDatabase,
    userId: Long
) {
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
    val exerciseVolume = remember(selectedSets) {
        selectedSets.sumOf { it.volumeKg() }
    }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Text(localized("Progreso"), style = androidx.compose.material3.MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(localized("Volumen total, series y evolución de tus ejercicios."),
                style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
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
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                    )
                    Text(
                        formatKg(totalVolume),
                        style = androidx.compose.material3.MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Black,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary
                    )
                    Text(localized("peso × repeticiones × series de todos tus registros"),
                        style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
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
                    if (totalVolume == 0L) {
                        Text(localized("Registra una serie para ver el gráfico."), style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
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
        }
        item {
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(localized("Progreso por ejercicio"), style = androidx.compose.material3.MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    if (machineIds.isEmpty()) {
                        Text(localized("Aún no hay series registradas. Abre un ejercicio y guarda tu primera serie."), style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(machineIds) { id ->
                                FilterChip(
                                    selected = id == selectedId,
                                    onClick = { selectedId = id },
                                    label = { Text(localized(machineNames[id] ?: localized("Ejercicio")), maxLines = 1, softWrap = false) }
                                )
                            }
                        }
                        Text(selectedName, style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                        if (visiblePoints.isEmpty()) {
                            Text(localized("Sin registros en este periodo."), style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                val windows = listOf(0 to "Todo", 7 to "7 días", 30 to "30 días")
                                windows.forEach { (days, label) ->
                                    FilterChip(
                                        selected = windowDays == days,
                                        onClick = { windowDays = days; tappedIndex = -1 },
                                        label = { Text(label) }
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
        }
        item {
            Text(
                if (bestEntry == null) localized("Registra series para ver tu evolución.")
                else "Mejor serie: ${bestEntry.weightKg} kg · $bestRepsLabel · mejor peso absoluto: $bestWeight kg",
                style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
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
    onDesignChange: (DesignTheme) -> Unit
    ) {
    val language = LocalAppLanguage.current
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showConsentDialog by remember { mutableStateOf(false) }
    var showRevokeDialog by remember { mutableStateOf(false) }
    var showLicenses by remember { mutableStateOf(false) }
    var user by remember { mutableStateOf<UserEntity?>(null) }
    var name by remember(user) { mutableStateOf(user?.name ?: "") }
    var weight by remember(user) { mutableStateOf(user?.weightKg?.toString() ?: "") }
    var height by remember(user) { mutableStateOf(user?.heightCm?.toString() ?: "") }
    var age by remember(user) { mutableStateOf(user?.age?.toString() ?: "") }
    var sex by remember(user) { mutableStateOf(user?.sex ?: "") }
    var activity by remember(user) { mutableStateOf(user?.activityLevel ?: "") }
    var goal by remember(user) { mutableStateOf(user?.fitnessGoal ?: "Aumentar fuerza") }
    var saving by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var syncing by remember { mutableStateOf(false) }
    var syncMessage by remember { mutableStateOf<String?>(null) }
    var syncError by remember { mutableStateOf<String?>(null) }
    var dirty by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var backupMessage by remember { mutableStateOf("") }
    var healthDays by remember { mutableStateOf<List<DaySteps>>(emptyList()) }
    var healthState by remember { mutableStateOf<HealthState>(HealthState.Unavailable) }
    var healthLoading by remember { mutableStateOf(false) }
    var healthMessage by remember { mutableStateOf("") }

    fun refreshHealth() {
        scope.launch {
            healthLoading = true
            healthMessage = ""
            try {
                val client = HealthConnectManager.client(context)
                if (client == null) {
                    healthState = HealthState.Unavailable
                } else {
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
                    fitnessGoal = goal.ifBlank { "Aumentar fuerza" },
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
                Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(painterResource(R.drawable.profile_reference), null, modifier = Modifier.size(120.dp).clip(CircleShape), contentScale = ContentScale.Crop)
                    Spacer(Modifier.height(12.dp))
                    Text(localized("Hola, %s", user?.name ?: userName), style = androidx.compose.material3.MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(
                        if (user?.provider == "google") localized("Cuenta de Google") else localized("Correo electrónico"),
                        style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(user?.email ?: "", style = androidx.compose.material3.MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = name, onValueChange = { name = it; dirty = true }, label = { Text(localized("Nombre")) }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = weight, onValueChange = { weight = it; dirty = true }, label = { Text(localized("Peso corporal kg")) }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = height, onValueChange = { height = it; dirty = true }, label = { Text(localized("Altura cm")) }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = age,
                        onValueChange = { age = it; dirty = true },
                        label = { Text(localized("Edad (16+)")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(localized("Sexo"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Medium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = sex == "male",
                            onClick = { sex = "male"; dirty = true },
                            label = { Text(localized("Hombre")) }
                        )
                        FilterChip(
                            selected = sex == "female",
                            onClick = { sex = "female"; dirty = true },
                            label = { Text(localized("Mujer")) }
                        )
                        FilterChip(
                            selected = sex == "other",
                            onClick = { sex = "other"; dirty = true },
                            label = { Text(localized("Otro")) }
                        )
                    }
                    Text(localized("Actividad diaria"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Medium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = activity == "sedentary",
                            onClick = { activity = "sedentary"; dirty = true },
                            label = { Text(localized("Sedentaria")) }
                        )
                        FilterChip(
                            selected = activity == "light",
                            onClick = { activity = "light"; dirty = true },
                            label = { Text(localized("Ligera")) }
                        )
                        FilterChip(
                            selected = activity == "moderate",
                            onClick = { activity = "moderate"; dirty = true },
                            label = { Text(localized("Moderada")) }
                        )
                        FilterChip(
                            selected = activity == "active",
                            onClick = { activity = "active"; dirty = true },
                            label = { Text(localized("Activa")) }
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = goal, onValueChange = { goal = it; dirty = true }, label = { Text(localized("Objetivo")) }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { requestSave() },
                        enabled = user != null && !saving,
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
                            estimates.bmi?.let { "IMC: %.1f".format(it) } ?: localized("Añade peso y altura para ver el IMC."),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (estimates.tdee != null) {
                            Text("Gasto estimado: ${fmt.format(estimates.tdee)} kcal/día")
                            Text("Objetivo: ${fmt.format(estimates.target ?: 0.0)} kcal/día")
                            Text(
                                "Proteína: ${fmt.format(estimates.proteinMin ?: 0.0)}–${fmt.format(estimates.proteinMax ?: 0.0)} g/día"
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
                            healthState is HealthState.Unavailable -> Text(localized("Health Connect no está disponible en este teléfono; no se pueden leer pasos."),
                                style = MaterialTheme.typography.bodySmall
                            )
                            healthState is HealthState.NoPermission -> {
                                Text(localized("Todavía no has permitido leer tus pasos."), style = MaterialTheme.typography.bodySmall)
                                Button(onClick = { healthPermissionLauncher.launch(setOf(HealthConnectManager.stepsPermission)) }) {
                                    Text(localized("Permitir leer pasos"))
                                }
                            }
                            healthState is HealthState.Error -> Text(
                                (healthState as HealthState.Error).message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                            healthState is HealthState.Ready -> {
                                val today = healthDays.lastOrNull()
                                val weekSteps = healthDays.sumOf { it.steps }
                                Text("Hoy: ${fmt.format(today?.steps ?: 0L)} pasos · 7 días: ${fmt.format(weekSteps)}")
                                Text(
                                    "Caminata estimada: ${fmt.format(HealthConnectManager.walkingCalories(weekSteps, current.weightKg).toLong())} kcal",
                                    fontWeight = FontWeight.SemiBold
                                )
                                StepsBars(healthDays)
                                Text(localized("Los pasos vienen de Health Connect. La caloria de caminata usa 0.75 m por paso y 0.5 kcal por kg y km; es una estimación."),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            else -> Text(healthMessage.ifBlank { "No se pudo leer Health Connect." }, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Text(localized("Peso, altura, edad, sexo y actividad son datos de salud. Se guardan con tu consentimiento y puedes retirarlo cuando quieras."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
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
                        val consentText = if (consentAt > 0) SimpleDateFormat("d MMMM yyyy", Locale("es", "ES")).format(Date(consentAt)) else "—"
                        Text("Consentimiento activo desde $consentText.", style = MaterialTheme.typography.bodySmall)
                    } else {
                        Text(localized("Sin consentimiento de datos de salud. No se guardan ni se sincronizan peso, altura o edad."), style = MaterialTheme.typography.bodySmall)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                        OutlinedButton(onClick = { importLauncher.launch(arrayOf("text/csv")) }) { Text(localized("Importar CSV")) }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(localized("Copia completa (JSON)"), fontWeight = FontWeight.SemiBold)
                    Text(localized("Incluye perfil, ejercicios y series. Los datos de salud solo se incluyen si hay consentimiento."),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { exportJsonLauncher.launch("gymtracker-backup-${SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())}.json") }) { Text(localized("Exportar JSON")) }
                        OutlinedButton(onClick = { importJsonLauncher.launch(arrayOf("application/json")) }) { Text(localized("Importar JSON")) }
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
                    Text(
                                            if (syncManager.isAvailable()) localized("Tu cuenta de Google sincroniza tus series y perfil con Firebase.")
                                            else localized("La sincronización usa Firebase y requiere cuenta de Google. Tu cuenta de correo sigue siendo local."),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                    if (!consentActive && hasHealthData) {
                        Text(localized("Tienes datos de salud sin consentimiento: la sincronización no los publicará. Acepta el consentimiento para incluirlos."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                    }
                    val lastSync = syncManager.lastSyncMillis()
                    Text(
                        if (lastSync > 0) localized("Última sincronización: %s", SimpleDateFormat("d MMM, HH:mm", Locale("es", "ES")).format(Date(lastSync)))
                                                else localized("Aún no hay sincronizaciones."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = {
                            scope.launch {
                                if (!syncManager.isAvailable()) {
                                    syncMessage = localized("La sincronización requiere iniciar sesión con Google.")
                                    return@launch
                                }
                                syncing = true
                                syncMessage = null
                                syncError = null
                                val result = syncManager.syncAll(userId, includeProfile = true)
                                syncing = false
                                if (result.ok) {
                                    syncMessage = "Sincronización completada (${result.pulledSets} series nuevas, ${result.pushedSets} enviadas)."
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
                                } else {
                                    syncError = result.error
                                }
                            }
                        },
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
                    Text(localized("El modo oscuro es el look por defecto. Puedes volver al claro cuando quieras."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !darkTheme,
                            onClick = {
                                onThemeChange(false)
                                prefs.edit().putBoolean("dark_theme", false).apply()
                            },
                            label = { Text(localized("Claro")) }
                        )
                        FilterChip(
                            selected = darkTheme,
                            onClick = {
                                onThemeChange(true)
                                prefs.edit().putBoolean("dark_theme", true).apply()
                            },
                            label = { Text(localized("Oscuro")) }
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
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DesignTheme.values().forEach { d ->
                            FilterChip(
                                selected = designTheme == d,
                                onClick = { onDesignChange(d) },
                                label = { Text(localized(if (language == AppLanguage.ENGLISH) d.en else d.es)) }
                            )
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
                        FilterChip(
                            selected = language == AppLanguage.SPANISH,
                            onClick = {
                                onLanguageChange(AppLanguage.SPANISH)
                                prefs.edit().putString("app_language", "es").apply()
                            },
                            label = { Text(localized("Español")) }
                        )
                        FilterChip(
                            selected = language == AppLanguage.ENGLISH,
                            onClick = {
                                onLanguageChange(AppLanguage.ENGLISH)
                                prefs.edit().putString("app_language", "en").apply()
                            },
                            label = { Text(localized("English")) }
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
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { showLicenses = false }) { Text(localized("Cerrar")) } }
            )
        }

    if (showConsentDialog) {
        AlertDialog(
            onDismissRequest = { showConsentDialog = false },
            title = { Text(localized("Consentimiento para datos de salud")) },
            text = {
                Text(localized("Peso, altura y edad son información relacionada con tu salud. Los usamos para configurar tu plan, registrar y analizar tus entrenamientos y, si lo autorizas, sincronizarlos. Base legal: tu consentimiento explícito (art. 9.2.a RGPD). No se usan para publicidad. Puedes retirar el consentimiento cuando quieras en Perfil → Privacidad y consentimiento; si lo retiras, borramos estos datos de este teléfono y de Firebase."))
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
                Text(localized("Se borrarán peso, altura y edad de este teléfono y de Firebase. La sincronización de datos de salud dejará de enviarlos. Esta acción no se puede deshacer; podrás volver a consentir más adelante."))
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
            Icon(Icons.Default.Remove, contentDescription = "Menos series", modifier = Modifier.size(18.dp))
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
            Icon(Icons.Default.Add, contentDescription = "Más series", modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun SeriesSlotsGrid(
    reps: List<String>,
    enabled: Boolean,
    onRepsChange: (List<String>) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
            val maxWidth = maxWidth
                    val gap = 8.dp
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
                    horizontalArrangement = if (isLast && row.size < perRow) Arrangement.Center else Arrangement.spacedBy(gap)
                ) {
                    row.forEachIndexed { colIndex, value ->
                        val index = rowIndex * perRow + colIndex
                        SeriesSlot(
                            index = index,
                            value = value,
                            enabled = enabled,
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
    enabled: Boolean,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(14.dp)
    val borderColor = if (focused) scheme.primary else scheme.outlineVariant
    val backgroundColor = if (focused) scheme.primary.copy(alpha = 0.08f) else scheme.surfaceVariant.copy(alpha = 0.5f)

    Column(
        modifier = modifier
            .height(92.dp)
            .clip(shape)
            .background(color = backgroundColor, shape = shape)
            .border(1.dp, borderColor, shape),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Serie ${index + 1}",
            style = MaterialTheme.typography.labelSmall,
            color = if (focused) scheme.primary else scheme.onSurfaceVariant
        )
        Spacer(Modifier.height(2.dp))
        BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    enabled = enabled,
                    textStyle = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = RepDisplayFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 24.sp,
                        textAlign = TextAlign.Center
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp)
                        .onFocusChanged { focus -> focused = focus.isFocused }
                )
    }
}

@Composable
private fun RoutineSessionDialog(
    database: GymTrackerDatabase,
    routine: Pair<String, List<String>>,
    machines: List<MachineEntity>,
    userId: Long,
    userName: String,
    syncManager: SyncManager,
        onPlayVideo: (String) -> Unit,
        onClose: () -> Unit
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
                val entities = result.mapNotNull { entry ->
                    val target = machines.firstOrNull { it.name == entry.exercise } ?: return@mapNotNull null
                    WorkoutSetEntity(
                        userId = userId,
                        machineId = target.id,
                        weightKg = entry.weightKg,
                        reps = entry.repsPerSet.firstOrNull() ?: 0,
                        setsCompleted = entry.sets,
                        repsPerSetCsv = entry.repsPerSet.joinToString(","),
                        date = System.currentTimeMillis()
                    )
                }
                if (entities.isEmpty()) {
                    voiceStatus = localized("No encontré esos ejercicios en el catálogo.")
                    return@launch
                }
                entities.forEach { database.workoutSetDao().insertWorkoutSet(it) }
                sessionSets = sessionSets + entities
                baseSets = database.workoutSetDao().getAllWorkoutSetsForUser(userId).filter { it.date >= weekStart }
                syncManager.pushPendingSets(userId)
                val routineNames = routine.second
                val lastPos = result.mapNotNull { entry -> routineNames.indexOf(entry.exercise).takeIf { it >= exerciseIndex } }.maxOrNull()
                val next = (lastPos?.plus(1) ?: exerciseIndex)
                voiceStatus = "Guardados ${entities.size} ejercicios por voz."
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
                .mapValues { (_, sets) -> sets.maxOf { it.weightKg } }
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

    AlertDialog(
        onDismissRequest = onClose,
        confirmButton = {
            when {
                machine == null -> TextButton(onClick = onClose) { Text(localized("Cerrar")) }
                saved -> TextButton(onClick = {
                    if (exerciseIndex < routine.second.lastIndex) exerciseIndex++ else showSummary = true
                }) {
                    Text(if (exerciseIndex < routine.second.lastIndex) "Siguiente ejercicio" else "Ver resumen")
                }
                else -> TextButton(
                    enabled = validEntry && !saving,
                    onClick = {
                        val entry = previewEntry ?: return@TextButton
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
                                                            latestWeight == null -> "Primer registro guardado. Volumen: ${entry.volumeKg()} kg."
                                                            enteredWeight > latestWeight -> "¡Subiste peso! +${enteredWeight - latestWeight} kg · Volumen: ${entry.volumeKg()} kg."
                                                            enteredWeight < latestWeight -> "Guardado. Bajaste ${latestWeight - enteredWeight} kg · Volumen: ${entry.volumeKg()} kg."
                                                            else -> "Guardado. Mantuviste el peso · Volumen: ${entry.volumeKg()} kg."
                                                        }
                                                        saving = false
                                                        saved = true
                                                        RestTimerService.start(context, restSeconds)
                                                    }
                                                    scope.launch { syncManager.pushPendingSets(userId) }
                    }
                ) { Text(if (saving) "Guardando..." else "Guardar ejercicio") }
            }
        },
        dismissButton = { TextButton(onClick = onClose) { Text(localized("Salir")) } },
        title = { Text("${routine.first} · ${exerciseIndex + 1}/${routine.second.size}") },
        text = {
            if (machine == null) {
                Text(if (machines.isEmpty()) localized("Cargando ejercicios...") else localized("No se encontró %s en el catálogo.", exerciseName ?: localized("el ejercicio")))
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (voiceStatus.isNotEmpty()) {
                                        Text(voiceStatus, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        IconButton(onClick = { showVoice = true; voiceStatus = "" }) {
                                                                    Icon(Icons.Default.Mic, contentDescription = "Entrenar por voz")
                                                                }
                                                                if (exerciseVideos.containsKey(machine.name)) {
                                                                                                                                    IconButton(onClick = { onPlayVideo(machine.name) }) {
                                                                                                                                        Icon(Icons.Default.PlayArrow, contentDescription = "Ver video: ${machine.name}", tint = MaterialTheme.colorScheme.primary)
                                                                                                                                    }
                                                                                                                                }
                                                                Text(localized("Entrenar por voz"), style = MaterialTheme.typography.titleSmall)
                                                                Text(localized("Di el ejercicio, peso, reps y series"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                            }
                                                            Text(localized(machine.name), fontWeight = FontWeight.SemiBold)
                    Text(
                        if (previousWeight > 0) "Último peso registrado: $previousWeight kg" else localized("Todavía no hay un peso anterior para este ejercicio."),
                        style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = weight,
                        onValueChange = { weight = it },
                        label = { Text(localized("Peso usado (kg)")) },
                        singleLine = true,
                        enabled = !saved,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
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
                                            onRepsChange = { newList -> repsPerSet = newList }
                                        )
                    if (statusMessage.isNotEmpty()) {
                                            Text(
                                                statusMessage,
                                                fontWeight = if (saved) FontWeight.SemiBold else FontWeight.Normal,
                                                color = if (saved && previousWeight >= 0 && (weight.toIntOrNull() ?: 0) > previousWeight) {
                                                    androidx.compose.material3.MaterialTheme.colorScheme.primary
                                                } else {
                                                    androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                                                }
                                            )
                                        }
                                        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                Text(localized("HERRAMIENTAS DE SERIE"),
                                                    style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                                                    color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                val plan = TrainingMath.platePlan(enteredWeight)
                                                Text("Discos: ${plan.summary}", style = MaterialTheme.typography.bodySmall)
                                                val ramp = TrainingMath.warmUpRamp(enteredWeight)
                                                if (ramp.isNotEmpty()) {
                                                    Text(localized("Calentamiento: ") + ramp.joinToString(" · ") { "${it.first} kg × ${it.second}" },
                                                        style = MaterialTheme.typography.bodySmall
                                                    )
                                                }
                                                val suggestion = TrainingMath.suggestNextWeight(enteredWeight, currentReps.first().toIntOrNull() ?: 0)
                                                Text(
                                                    if (suggestion != null) localized("Sugerencia: subir a %s kg", suggestion)
                                                    else "Sube cuando llegues a ${TrainingMath.DEFAULT_TOP_REPS} reps",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = if (suggestion != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        if (restRemaining != null) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Text("Descanso: ${TrainingMath.formatDuration(restRemaining ?: 0)}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                                TextButton(onClick = { RestTimerService.stop(context) }) { Text(localized("Omitir")) }
                                            }
                                        } else {
                                            TextButton(onClick = { RestTimerService.start(context, restSeconds) }, contentPadding = PaddingValues(0.dp)) {
                                                Text("Poner descanso de ${restSeconds} s")
                                            }
                                        }
                                        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                Text(localized("TU POSICIÓN EN ESTA MÁQUINA"),
                                                    style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                                                    color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Text(
                                                    comparisonText,
                                                    style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = positionColor
                                                )
                                                Text(
                                                    "${position.score} RP · mejor ${position.bestWeight} kg",
                                                    style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                                                    color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                if (group != null) {
                                                    Text(
                                                        "Grupo: ${group.name}",
                                                        style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                                                        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        )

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
private fun WorkoutDialog(
    database: GymTrackerDatabase,
    machine: MachineEntity,
    machines: List<MachineEntity>,
    userId: Long,
    userName: String,
    syncManager: SyncManager,
        onPlayVideo: (String) -> Unit,
        onClose: () -> Unit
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
                    val entities = result.mapNotNull { entry ->
                        val target = machines.firstOrNull { it.name == entry.exercise } ?: return@mapNotNull null
                        WorkoutSetEntity(
                            userId = userId,
                            machineId = target.id,
                            weightKg = entry.weightKg,
                            reps = entry.repsPerSet.firstOrNull() ?: 0,
                            setsCompleted = entry.sets,
                            repsPerSetCsv = entry.repsPerSet.joinToString(","),
                            date = System.currentTimeMillis()
                        )
                    }
                    if (entities.isEmpty()) {
                        voiceStatus = localized("No encontré esos ejercicios en el catálogo.")
                        return@launch
                    }
                    val ids = entities.map { database.workoutSetDao().insertWorkoutSet(it) }
                    baseSets = database.workoutSetDao().getAllWorkoutSetsForUser(userId).filter { it.date >= weekStart }
                    syncManager.pushPendingSets(userId)
                    if (entities.size == 1 && entities[0].machineId == machine.id) {
                        val entry = result[0]
                        weight = entry.weightKg.toString()
                        seriesCount = entry.sets
                        repsPerSet = entry.repsPerSet.map { it.toString() }
                        savedEntry = entities[0].copy(id = ids[0])
                        voiceStatus = "Guardado por voz: ${entry.weightKg} kg, ${entry.sets} series."
                    } else {
                        voiceSaved = entities
                        showVoiceResult = true
                        voiceStatus = "Guardados ${entities.size} ejercicios por voz."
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

    val enteredWeight = weight.toIntOrNull() ?: 0
    val enteredSets = seriesCount.coerceAtLeast(1)
    val currentReps = currentRepsList()
    val validReps = enteredSets >= 1 && currentReps.all { it.toIntOrNull()?.let { v -> v > 0 } ?: false }
    val validEntry = enteredWeight >= 0 && enteredSets >= 1 && validReps
    val previewEntry = if (validEntry) {
        WorkoutSetEntity(
            userId = userId,
            machineId = machine.id,
            weightKg = enteredWeight,
            reps = currentReps.first().toIntOrNull() ?: 0,
            setsCompleted = enteredSets,
            repsPerSetCsv = currentReps.joinToString(","),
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

    AlertDialog(
        onDismissRequest = onClose,
        confirmButton = {
            when {
                savedEntry != null -> TextButton(onClick = onClose) { Text(localized("Cerrar")) }
                else -> TextButton(
                    enabled = validEntry && !saving,
                    onClick = {
                        val entry = previewEntry ?: return@TextButton
                        saving = true
                        scope.launch {
                                                    database.workoutSetDao().insertWorkoutSet(entry)
                                                    savedEntry = entry
                                                    saving = false
                                                }
                                                scope.launch { syncManager.pushPendingSets(userId) }
                    }
                ) { Text(if (saving) "Guardando..." else "Guardar") }
            }
        },
        dismissButton = { TextButton(onClick = onClose) { Text(localized("Cancelar")) } },
        title = { Text(localized(machine.name)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (voiceStatus.isNotEmpty()) {
                                    Text(voiceStatus, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    IconButton(onClick = { showVoice = true; voiceStatus = "" }) {
                                                                Icon(Icons.Default.Mic, contentDescription = "Entrenar por voz")
                                                            }
                                                            if (exerciseVideos.containsKey(machine.name)) {
                                                                                                                                IconButton(onClick = { onPlayVideo(machine.name) }) {
                                                                                                                                    Icon(Icons.Default.PlayArrow, contentDescription = "Ver video: ${machine.name}", tint = MaterialTheme.colorScheme.primary)
                                                                                                                                }
                                                                                                                            }
                                                            Text(localized("Entrenar por voz"), style = MaterialTheme.typography.titleSmall)
                                                            Text(localized("Di el ejercicio, peso, reps y series"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                        }
                                                        OutlinedTextField(
                                                            value = weight,
                                                            onValueChange = { weight = it },
                                                            label = { Text(localized("Peso kg")) },
                                                            enabled = savedEntry == null
                                                        )
                Row(verticalAlignment = Alignment.CenterVertically) {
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
                                    onRepsChange = { newList -> repsPerSet = newList }
                                )
if (savedEntry != null) {
                    savedEntry?.let { entry ->
                        Text(
                            "Guardado. Volumen: ${entry.volumeKg()} kg · ${entry.setsCompleted} series.",
                            fontWeight = FontWeight.SemiBold,
                            color = androidx.compose.material3.MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(localized("TU POSICIÓN EN ESTA MÁQUINA"),
                            style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            comparisonText,
                            style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = positionColor
                        )
                        Text(
                            "${position.score} RP · mejor ${position.bestWeight} kg",
                            style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (group != null) {
                            Text(
                                "Grupo: ${group.name}",
                                style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    )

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