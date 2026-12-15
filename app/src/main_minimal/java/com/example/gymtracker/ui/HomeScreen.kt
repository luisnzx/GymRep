package com.example.gymtracker.ui

import android.content.Intent
import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gymtracker.R
import com.example.gymtracker.database.GymTrackerDatabase
import com.example.gymtracker.entities.MachineEntity
import com.example.gymtracker.entities.UserEntity
import com.example.gymtracker.entities.WorkoutSetEntity
import kotlinx.coroutines.launch
import java.util.Base64
import java.util.Calendar
import java.util.UUID

private data class ExerciseSeed(val name: String, val category: String, val drawable: Int, val description: String)

private val exerciseSeeds = listOf(
    ExerciseSeed("Sentadilla con barra", "Piernas", R.drawable.squat, "Piernas y glúteos"),
    ExerciseSeed("Sentadilla búlgara", "Piernas", R.drawable.squat, "Cuádriceps y estabilidad"),
    ExerciseSeed("Zancadas", "Piernas", R.drawable.squat, "Piernas y glúteos"),
    ExerciseSeed("Prensa de piernas", "Piernas", R.drawable.leg_press, "Cuádriceps y glúteos"),
    ExerciseSeed("Hack squat en máquina", "Piernas", R.drawable.machine_hack_squat, "Máquina · cuádriceps y glúteos"),
    ExerciseSeed("Sentadilla en Smith", "Piernas", R.drawable.machine_smith_squat, "Máquina Smith · cuádriceps y glúteos"),
    ExerciseSeed("Curl femoral", "Piernas", R.drawable.leg_curl, "Isquios y glúteos"),
    ExerciseSeed("Curl femoral sentado", "Piernas", R.drawable.machine_seated_curl, "Máquina · isquiotibiales"),
    ExerciseSeed("Extensión de cuádriceps", "Piernas", R.drawable.machine_leg_extension, "Máquina · cuádriceps"),
    ExerciseSeed("Aductores en máquina", "Piernas", R.drawable.machine_adductor, "Máquina · cara interna del muslo"),
    ExerciseSeed("Abductores en máquina", "Piernas", R.drawable.machine_abductor, "Máquina · glúteo medio"),
    ExerciseSeed("Gemelos en prensa", "Piernas", R.drawable.machine_standing_calf, "Máquina de prensa · pantorrillas"),
    ExerciseSeed("Gemelos sentado con mancuerna", "Piernas", R.drawable.machine_seated_calf, "Mancuerna · sóleo y pantorrillas"),
    ExerciseSeed("Peso muerto", "Espalda", R.drawable.deadlift, "Espalda baja y femoral"),
    ExerciseSeed("Peso muerto rumano", "Espalda", R.drawable.deadlift, "Isquios y glúteos"),
    ExerciseSeed("Hip thrust", "Glúteos", R.drawable.hip_thrust, "Glúteos e isquios"),
    ExerciseSeed("Puente de glúteos", "Glúteos", R.drawable.hip_thrust, "Glúteos"),
    ExerciseSeed("Patada de glúteo", "Glúteos", R.drawable.hip_thrust, "Glúteo máximo"),
    ExerciseSeed("Press de banca", "Pecho", R.drawable.bench_press, "Pecho y tríceps"),
    ExerciseSeed("Press de pecho en máquina", "Pecho", R.drawable.machine_chest_press, "Máquina · pecho y tríceps"),
    ExerciseSeed("Press inclinado en máquina", "Pecho", R.drawable.machine_incline_press, "Máquina · pecho superior"),
    ExerciseSeed("Pec deck", "Pecho", R.drawable.machine_pec_deck, "Máquina · aislamiento de pecho"),
    ExerciseSeed("Press declinado en máquina", "Pecho", R.drawable.machine_decline_press, "Máquina · pecho inferior"),
    ExerciseSeed("Press de banca inclinado", "Pecho", R.drawable.bench_press, "Pecho superior"),
    ExerciseSeed("Press con mancuernas", "Pecho", R.drawable.bench_press, "Pecho completo"),
    ExerciseSeed("Aperturas con mancuernas", "Pecho", R.drawable.bench_press, "Pectoral"),
    ExerciseSeed("Cruce de poleas", "Pecho", R.drawable.cable_crossover, "Pectoral completo"),
    ExerciseSeed("Flexiones", "Pecho", R.drawable.bench_press, "Pecho, hombros y tríceps"),
    ExerciseSeed("Jalón al pecho", "Espalda", R.drawable.lat_pulldown, "Dorsales y bíceps"),
    ExerciseSeed("Jalón agarre neutro", "Espalda", R.drawable.machine_neutral_pulldown, "Polea · dorsales y bíceps"),
    ExerciseSeed("Remo con mancuernas y pecho apoyado", "Espalda", R.drawable.machine_chest_supported_row, "Mancuernas y banco · espalda media"),
    ExerciseSeed("Remo T en máquina", "Espalda", R.drawable.machine_tbar_row, "Máquina · dorsales y trapecio"),
    ExerciseSeed("Remo bajo en polea", "Espalda", R.drawable.machine_cable_row, "Polea · espalda media"),
    ExerciseSeed("Jalón supino en polea", "Espalda", R.drawable.machine_reverse_pulldown, "Polea · dorsales y bíceps"),
    ExerciseSeed("Pullover en máquina", "Espalda", R.drawable.machine_pullover, "Máquina · dorsales"),
    ExerciseSeed("Extensión lumbar en máquina", "Espalda", R.drawable.machine_back_extension, "Máquina · zona lumbar"),
    ExerciseSeed("Remo con barra", "Espalda", R.drawable.deadlift, "Espalda media"),
    ExerciseSeed("Remo sentado", "Espalda", R.drawable.lat_pulldown, "Espalda baja y dorsal"),
    ExerciseSeed("Dominadas", "Espalda", R.drawable.lat_pulldown, "Dorsales y bíceps"),
    ExerciseSeed("Pull over", "Espalda", R.drawable.lat_pulldown, "Dorsales"),
    ExerciseSeed("Encogimientos", "Espalda", R.drawable.shoulder_press, "Trapecios"),
    ExerciseSeed("Press de hombros", "Hombros", R.drawable.shoulder_press, "Hombros y tríceps"),
    ExerciseSeed("Elevaciones laterales", "Hombros", R.drawable.shoulder_press, "Hombro lateral"),
    ExerciseSeed("Elevaciones frontales", "Hombros", R.drawable.shoulder_press, "Hombro anterior"),
    ExerciseSeed("Pájaros", "Hombros", R.drawable.shoulder_press, "Hombro posterior"),
    ExerciseSeed("Face pull", "Hombros", R.drawable.cable_crossover, "Hombro posterior y trapecio"),
    ExerciseSeed("Curl de bíceps", "Brazos", R.drawable.bicep_curl, "Bíceps"),
    ExerciseSeed("Curl martillo", "Brazos", R.drawable.bicep_curl, "Bíceps y antebrazo"),
    ExerciseSeed("Curl concentrado", "Brazos", R.drawable.bicep_curl, "Pico del bíceps"),
    ExerciseSeed("Curl con barra", "Brazos", R.drawable.bicep_curl, "Bíceps completo"),
    ExerciseSeed("Extensión de tríceps", "Brazos", R.drawable.tricep_pushdown, "Tríceps"),
    ExerciseSeed("Fondos", "Brazos", R.drawable.tricep_pushdown, "Tríceps y pecho"),
    ExerciseSeed("Press francés", "Brazos", R.drawable.tricep_pushdown, "Tríceps largo"),
    ExerciseSeed("Patada de tríceps", "Brazos", R.drawable.tricep_pushdown, "Tríceps"),
    ExerciseSeed("Plancha", "Core", R.drawable.squat, "Abdominales y estabilidad"),
    ExerciseSeed("Crunch", "Core", R.drawable.squat, "Abdominal superior"),
    ExerciseSeed("Elevación de piernas", "Core", R.drawable.squat, "Abdominal inferior"),
    ExerciseSeed("Russian twist", "Core", R.drawable.squat, "Oblicuos"),
    ExerciseSeed("Ab wheel", "Core", R.drawable.squat, "Core completo"),
    ExerciseSeed("Burpees", "Cardio", R.drawable.squat, "Cuerpo completo"),
    ExerciseSeed("Saltar a la cuerda", "Cardio", R.drawable.squat, "Resistencia cardiovascular"),
    ExerciseSeed("Mountain climbers", "Cardio", R.drawable.squat, "Core y cardiovascular"),
    ExerciseSeed("Kettlebell swing", "Cardio", R.drawable.deadlift, "Cadena posterior y cardio")
)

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
fun GymAppTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    val light = androidx.compose.material3.lightColorScheme(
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
    val dark = androidx.compose.material3.darkColorScheme(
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
    androidx.compose.material3.MaterialTheme(
        colorScheme = if (darkTheme) dark else light,
        typography = RepTypography,
        content = content
    )
}

@Composable
fun HomeScreen(
    database: GymTrackerDatabase,
    userId: Long,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("gym_tracker", Context.MODE_PRIVATE) }
    var darkTheme by remember { mutableStateOf(prefs.getBoolean("dark_theme", true)) }
    var tab by remember { mutableIntStateOf(0) }
    val currentUser by produceState<UserEntity?>(initialValue = null, database, userId) {
        value = database.userDao().getUserById(userId)
    }
    val userName = currentUser?.name?.takeIf { it.isNotBlank() } ?: "Tú"

    GymAppTheme(darkTheme) {
        Scaffold(bottomBar = {
            NavigationBar {
                NavigationBarItem(selected = tab == 0, onClick = { tab = 0 }, icon = { Icon(Icons.Default.Home, null) }, label = { Text("Inicio", fontSize = 10.sp, maxLines = 1, softWrap = false) })
                NavigationBarItem(selected = tab == 1, onClick = { tab = 1 }, icon = { Icon(Icons.Default.FitnessCenter, null) }, label = { Text("Ejercicios", fontSize = 10.sp, maxLines = 1, softWrap = false) })
                NavigationBarItem(selected = tab == 2, onClick = { tab = 2 }, icon = { Icon(Icons.Default.CalendarMonth, null) }, label = { Text("Rutinas", fontSize = 10.sp, maxLines = 1, softWrap = false) })
                NavigationBarItem(selected = tab == 3, onClick = { tab = 3 }, icon = { Icon(Icons.Default.BarChart, null) }, label = { Text("Progreso", fontSize = 10.sp, maxLines = 1, softWrap = false) })
                NavigationBarItem(selected = tab == 4, onClick = { tab = 4 }, icon = { Icon(Icons.Default.EmojiEvents, null) }, label = { Text("Ranked", fontSize = 10.sp, maxLines = 1, softWrap = false) })
                NavigationBarItem(selected = tab == 5, onClick = { tab = 5 }, icon = { Icon(Icons.Default.Person, null) }, label = { Text("Perfil", fontSize = 10.sp, maxLines = 1, softWrap = false) })
            }
        }) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                when (tab) {
                    0 -> HomeTab(database, userId, userName)
                    1 -> ExercisesTab(database, userId, userName)
                    2 -> RoutinesTab(database, userId, userName)
                    3 -> ProgressTab(database, userId)
                    4 -> RankedTab(database, prefs, userId, userName)
                    5 -> ProfileTab(database, darkTheme, prefs, userId, userName, onLogout) { enabled -> darkTheme = enabled }
                }
            }
        }
    }
}

@Composable
private fun HomeTab(
    database: GymTrackerDatabase,
    userId: Long,
    userName: String
) {
    val machines by database.machineDao().getAllMachines().observeAsState(emptyList())
    var selectedMachine by remember { mutableStateOf<MachineEntity?>(null) }
    var sessionCount by remember { mutableIntStateOf(0) }
    var bestWeight by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        val current = database.machineDao().getAllMachines().value.orEmpty()
        exerciseSeeds.forEachIndexed { index, exercise ->
            if (current.none { it.name == exercise.name }) {
                database.machineDao().insertMachine(MachineEntity(name = exercise.name, category = exercise.category, iconName = exercise.drawable.toString(), sortOrder = index))
            }
        }
    }

    LaunchedEffect(machines) {
        var records = 0
        var best = 0
        machines.forEach { machine ->
            val sets = database.workoutSetDao().getWorkoutSetsForMachine(userId, machine.id)
            records += sets.size
            best = maxOf(best, sets.maxOfOrNull { it.weightKg } ?: 0)
        }
        sessionCount = records
        bestWeight = best
    }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Text("Buen entrenamiento", style = androidx.compose.material3.MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("Tu sesión está lista", style = androidx.compose.material3.MaterialTheme.typography.bodyMedium, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item {
            Card(
                onClick = {
                    val machine = machines.firstOrNull()
                    if (machine != null) selectedMachine = machine
                },
                colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.primary),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(18.dp)
            ) {
                Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.PlayArrow, null, tint = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(34.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Rutina rápida", color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                        Text("Empieza el primer ejercicio", color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary, style = androidx.compose.material3.MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Card(modifier = Modifier.weight(1f), shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)) {
                    Column(Modifier.padding(14.dp)) {
                        Text("Ejercicios", style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${machines.size}", style = androidx.compose.material3.MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    }
                }
                Card(modifier = Modifier.weight(1f), shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)) {
                    Column(Modifier.padding(14.dp)) {
                        Text("Registros", style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("$sessionCount", style = androidx.compose.material3.MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        if (bestWeight > 0) Text("Mejor $bestWeight kg", style = androidx.compose.material3.MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        item { Text("Ejercicios destacados", style = androidx.compose.material3.MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) }
        items(exerciseSeeds.take(6)) { exercise ->
            val machine = machines.firstOrNull { it.name == exercise.name }
            Card(onClick = { if (machine != null) selectedMachine = machine }, modifier = Modifier.fillMaxWidth(), shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Image(painterResource(exercise.drawable), null, modifier = Modifier.size(82.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(10.dp)), contentScale = ContentScale.Fit)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(exercise.name, fontWeight = FontWeight.SemiBold)
                        Text(exercise.category + " · " + exercise.description, style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }

    selectedMachine?.let { machine ->
        WorkoutDialog(database, machine, machines, userId, userName) { selectedMachine = null }
    }
}

@Composable
private fun ExercisesTab(
    database: GymTrackerDatabase,
    userId: Long,
    userName: String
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
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Ejercicios", style = androidx.compose.material3.MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold) }
        item { LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) { items(categories) { name -> FilterChip(selected = category == name, onClick = { category = name }, label = { Text(name) }) } } }
        items(visible) { exercise ->
            Card(onClick = { selected = exercise }, modifier = Modifier.fillMaxWidth(), shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)) {
                Row(Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                    Image(painterResource(exercise.drawable), null, modifier = Modifier.size(104.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(10.dp)), contentScale = ContentScale.Fit)
                    Spacer(Modifier.width(12.dp)); Column(Modifier.weight(1f)) {
                        Text(exercise.name, fontWeight = FontWeight.SemiBold)
                        Text(exercise.description, style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(exercise.category, style = androidx.compose.material3.MaterialTheme.typography.labelMedium, color = androidx.compose.material3.MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
    selected?.let { exercise ->
        val machine = machines.firstOrNull { it.name == exercise.name }
        if (machine != null) WorkoutDialog(database, machine, machines, userId, userName) { selected = null }
    }
}

@Composable
private fun RoutinesTab(
    database: GymTrackerDatabase,
    userId: Long,
    userName: String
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
            Text("Mis rutinas", style = androidx.compose.material3.MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("Crea entrenamientos para tus días", style = androidx.compose.material3.MaterialTheme.typography.bodyMedium, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            Button(onClick = {
                nameInput = ""
                exerciseSearch = ""
                exerciseCategory = "Todas"
                selectedExerciseNames = emptyList()
                showCreate = true
            }, modifier = Modifier.fillMaxWidth()) { Text("Crear rutina") }
        }
        item { Text("Rutinas predeterminadas", style = androidx.compose.material3.MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) }
        items(presetRoutines) { routine ->
            Card(modifier = Modifier.fillMaxWidth(), shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(routine.first, style = androidx.compose.material3.MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text("${routine.second.size} ejercicios · 3 series", style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = androidx.compose.material3.MaterialTheme.colorScheme.primary)
                    }
                    Spacer(Modifier.height(10.dp))
                    routine.second.forEach { exerciseName ->
                        val exercise = exerciseSeeds.firstOrNull { it.name == exerciseName }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (exercise != null) {
                                Image(painterResource(exercise.drawable), exercise.name, modifier = Modifier.size(36.dp).clip(RoundedCornerShape(6.dp)), contentScale = ContentScale.Fit)
                                Spacer(Modifier.width(8.dp))
                            }
                            Text(exerciseName, style = androidx.compose.material3.MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { activeRoutine = routine }, modifier = Modifier.weight(1f)) {
                            Text("Ver rutina")
                        }
                        Button(onClick = { sessionRoutine = routine }, modifier = Modifier.weight(1f)) {
                            Text("Empezar")
                        }
                    }
                }
            }
        }
        if (customRoutines.isNotEmpty()) {
            item { Text("Tus rutinas", style = androidx.compose.material3.MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) }
            items(customRoutines) { routine ->
                Card(modifier = Modifier.fillMaxWidth(), shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        Text(routine.first, style = androidx.compose.material3.MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("${routine.second.size} ejercicios · 3 series", style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(8.dp))
                        routine.second.forEach { exerciseName ->
                            val exercise = exerciseSeeds.firstOrNull { it.name == exerciseName }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (exercise != null) {
                                    Image(painterResource(exercise.drawable), exercise.name, modifier = Modifier.size(36.dp).clip(RoundedCornerShape(6.dp)), contentScale = ContentScale.Fit)
                                    Spacer(Modifier.width(8.dp))
                                }
                                Text(exerciseName)
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { activeRoutine = routine }, modifier = Modifier.weight(1f)) { Text("Ver rutina") }
                            Button(onClick = { sessionRoutine = routine }, modifier = Modifier.weight(1f)) { Text("Empezar") }
                        }
                        TextButton(onClick = {
                            val updated = customRoutines.filterNot { it == routine }
                            customRoutines = updated
                            saveCustomRoutines(updated)
                        }) { Text("Eliminar rutina") }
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
                }) { Text("Guardar") }
            },
            dismissButton = { TextButton(onClick = { showCreate = false }) { Text("Cancelar") } },
            title = { Text("Nueva rutina") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = nameInput, onValueChange = { nameInput = it }, label = { Text("Nombre del día") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = exerciseSearch, onValueChange = { exerciseSearch = it }, label = { Text("Buscar ejercicio") }, singleLine = true, modifier = Modifier.fillMaxWidth())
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
                                Image(painterResource(exercise.drawable), exercise.name, modifier = Modifier.size(48.dp).clip(RoundedCornerShape(7.dp)), contentScale = ContentScale.Fit)
                                Spacer(Modifier.width(8.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(exercise.name, fontWeight = FontWeight.Medium)
                                    Text("${exercise.category} · ${exercise.description}", style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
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
                TextButton(onClick = { activeRoutine = null }) { Text("Cerrar") }
            },
            title = { Text(routine.first) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    routine.second.forEach { exerciseName ->
                        val exercise = exerciseSeeds.firstOrNull { it.name == exerciseName }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (exercise != null) {
                                Image(painterResource(exercise.drawable), exercise.name, modifier = Modifier.size(42.dp).clip(RoundedCornerShape(6.dp)), contentScale = ContentScale.Fit)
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
        RoutineSessionDialog(database, routine, machines, userId, userName) { sessionRoutine = null }
    }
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
            set.weightKg.toLong() * (set.reps ?: 1).toLong() * set.setsCompleted.toLong()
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
                score = exerciseSets.sumOf { it.weightKg.toLong() * (it.reps ?: 1).toLong() * it.setsCompleted.toLong() },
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
            Text("Ranked", style = androidx.compose.material3.MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("Ligas, escuadras y marcas semanales", style = androidx.compose.material3.MaterialTheme.typography.bodyMedium, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item {
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = currentTier.color, modifier = Modifier.size(36.dp))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("TU RANGO", style = androidx.compose.material3.MaterialTheme.typography.labelSmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(currentTier.name, style = androidx.compose.material3.MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = currentTier.color)
                        }
                        Spacer(Modifier.weight(1f))
                        Text("${currentPlayer.score} RP", fontWeight = FontWeight.Bold)
                    }
                    Box(Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant)) {
                        Box(Modifier.fillMaxWidth(rankProgress).height(8.dp).clip(CircleShape).background(currentTier.color))
                    }
                    Text(
                        if (nextTier == null) "Rango máximo alcanzado" else "Siguiente: ${nextTier.name} · faltan ${nextTier.minimumScore - currentPlayer.score} RP",
                        style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text("RP = peso × repeticiones × series registradas desde el lunes.", style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                    Button(onClick = {
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "Mi rango semanal de GymTracker: $ownRankCode")
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Compartir rango"))
                    }, modifier = Modifier.fillMaxWidth()) { Text("Compartir mi rango y máquinas") }
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Mis grupos", modifier = Modifier.weight(1f), style = androidx.compose.material3.MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                OutlinedButton(onClick = { groupNameInput = ""; showCreateGroup = true }) { Text("Crear grupo") }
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
                            putExtra(Intent.EXTRA_TEXT, "Únete a mi grupo de GymTracker: $invite")
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Invitar al grupo"))
                    }) { Text("Invitar") }
                }
            }
            item {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Añadir amigo o unirse a un grupo", fontWeight = FontWeight.SemiBold)
                        Text("Pega el código de rango de un amigo o la invitación del grupo.", style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                        OutlinedTextField(value = sharedCode, onValueChange = { sharedCode = it }, label = { Text("Código de GymTracker") }, minLines = 2, modifier = Modifier.fillMaxWidth())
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
                                    imported == null -> statusMessage = "El código no es válido."
                                    imported.weekStart != weekStart -> statusMessage = "Ese código es de otra semana; pide uno actualizado."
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
                        }, modifier = Modifier.fillMaxWidth()) { Text("Añadir") }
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
                        Text(tier.name, color = tier.color, style = androidx.compose.material3.MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        if (entry.machines.isNotEmpty()) {
                            Text("Máquinas destacadas", style = androidx.compose.material3.MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                            entry.machines.forEach { machine ->
                                val position = machineRank(players, userName, machine.name)
                                Text(
                                    "${machine.name} · #${position.rank} de ${position.total} · mejor ${machine.bestWeight} kg",
                                    style = androidx.compose.material3.MaterialTheme.typography.bodySmall
                                )
                            }
                        } else {
                            Text("Aún no compartió máquinas esta semana.", style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            item { TextButton(onClick = { persistGroups(groups.filterNot { it.id == selectedGroup.id }) }) { Text("Eliminar grupo") } }
        } else {
            item {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Crea tu escuadra", style = androidx.compose.material3.MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("Comparte la invitación y carga los códigos de rango de tus amigos para ver sus ligas y máquinas.", style = androidx.compose.material3.MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
        item {
            Text("Las ligas suben con el volumen semanal. Los grupos se comparten por código; no hay sincronización automática.", style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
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
                }) { Text("Crear") }
            },
            dismissButton = { TextButton(onClick = { showCreateGroup = false }) { Text("Cancelar") } },
            title = { Text("Nuevo grupo") },
            text = {
                OutlinedTextField(value = groupNameInput, onValueChange = { groupNameInput = it }, label = { Text("Nombre del grupo") }, singleLine = true, modifier = Modifier.fillMaxWidth())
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
    var sessionCount by remember { mutableIntStateOf(0) }
    var bestWeight by remember { mutableIntStateOf(0) }
    var totalSets by remember { mutableIntStateOf(0) }

    LaunchedEffect(machines) {
        var records = 0
        var best = 0
        var sets = 0
        machines.forEach { machine ->
            val machineSets = database.workoutSetDao().getWorkoutSetsForMachine(userId, machine.id)
            records += machineSets.size
            sets += machineSets.sumOf { it.setsCompleted }
            best = maxOf(best, machineSets.maxOfOrNull { it.weightKg } ?: 0)
        }
        sessionCount = records
        totalSets = sets
        bestWeight = best
    }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Progreso", style = androidx.compose.material3.MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold) }
        item {
            Card(modifier = Modifier.fillMaxWidth(), shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Actividad", style = androidx.compose.material3.MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("$sessionCount registros", style = androidx.compose.material3.MaterialTheme.typography.headlineSmall)
                    Text("$totalSets series completadas", style = androidx.compose.material3.MaterialTheme.typography.bodyMedium)
                    Text("Mejor peso registrado: $bestWeight kg", color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        item {
            Card(modifier = Modifier.fillMaxWidth(), shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Siguientes pasos", style = androidx.compose.material3.MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("1. Elige un ejercicio")
                    Text("2. Registra peso, repeticiones y series")
                    Text("3. Revisa tu mejor peso aquí")
                }
            }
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
    onThemeChange: (Boolean) -> Unit
) {
    var user by remember { mutableStateOf<UserEntity?>(null) }
    var name by remember(user) { mutableStateOf(user?.name ?: "") }
    var weight by remember(user) { mutableStateOf(user?.weightKg?.toString() ?: "") }
    var height by remember(user) { mutableStateOf(user?.heightCm?.toString() ?: "") }
    var goal by remember(user) { mutableStateOf(user?.fitnessGoal ?: "Aumentar fuerza") }
    var saving by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    LaunchedEffect(userId) {
        user = database.userDao().getUserById(userId)
    }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Text("Perfil", style = androidx.compose.material3.MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold) }
        item {
            Card(modifier = Modifier.fillMaxWidth(), shape = androidx.compose.foundation.shape.RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(painterResource(R.drawable.profile_reference), null, modifier = Modifier.size(120.dp).clip(CircleShape), contentScale = ContentScale.Crop)
                    Spacer(Modifier.height(12.dp))
                    Text("Hola, ${user?.name ?: userName}", style = androidx.compose.material3.MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(
                        if (user?.provider == "google") "Cuenta de Google" else "Correo electrónico",
                        style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(user?.email ?: "", style = androidx.compose.material3.MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = weight, onValueChange = { weight = it }, label = { Text("Peso corporal kg") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = height, onValueChange = { height = it }, label = { Text("Altura cm") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = goal, onValueChange = { goal = it }, label = { Text("Objetivo") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = {
                            val current = user
                            if (current != null) {
                                scope.launch {
                                    saving = true
                                    database.userDao().updateUser(
                                        current.copy(
                                            name = name.trim().ifBlank { current.name },
                                            weightKg = weight.toDoubleOrNull(),
                                            heightCm = height.toIntOrNull(),
                                            fitnessGoal = goal.ifBlank { "Aumentar fuerza" }
                                        )
                                    )
                                    saving = false
                                    message = "Cambios guardados."
                                }
                            }
                        },
                        enabled = user != null && !saving,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (saving) "Guardando..." else "Guardar cambios")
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
                    Text("Cuenta", fontWeight = FontWeight.SemiBold)
                    Text("Cerrar sesión para volver a la pantalla de acceso. Tus datos quedan guardados en esta cuenta.", style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("Tus series y rutinas personales quedan asociados a esta cuenta. Con la copia de seguridad de Android activada, Google puede guardarlos y restauarlos al reinstalar la app.", style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                                        TextButton(onClick = onLogout) {
                        Text("Cerrar sesión", color = androidx.compose.material3.MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
        item {
            Card(modifier = Modifier.fillMaxWidth(), shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Apariencia", fontWeight = FontWeight.SemiBold)
                    Text("El modo oscuro es el look por defecto. Puedes volver al claro cuando quieras.", style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !darkTheme,
                            onClick = {
                                onThemeChange(false)
                                prefs.edit().putBoolean("dark_theme", false).apply()
                            },
                            label = { Text("Claro") }
                        )
                        FilterChip(
                            selected = darkTheme,
                            onClick = {
                                onThemeChange(true)
                                prefs.edit().putBoolean("dark_theme", true).apply()
                            },
                            label = { Text("Oscuro") }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RoutineSessionDialog(
    database: GymTrackerDatabase,
    routine: Pair<String, List<String>>,
    machines: List<MachineEntity>,
    userId: Long,
    userName: String,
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
    var reps by remember { mutableStateOf("10") }
    var sets by remember { mutableStateOf("3") }
    var saved by remember { mutableStateOf(false) }
    var savedEntry by remember { mutableStateOf<WorkoutSetEntity?>(null) }
    var baseSets by remember { mutableStateOf<List<WorkoutSetEntity>>(emptyList()) }
    var saving by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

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
            val previousSet = database.workoutSetDao().getWorkoutSetsForMachine(userId, machine.id).firstOrNull()
            previousWeight = previousSet?.weightKg ?: 0
            weight = previousSet?.weightKg?.toString() ?: "60"
        }
    }

    val enteredWeight = weight.toIntOrNull() ?: 0
    val enteredReps = reps.toIntOrNull() ?: 0
    val enteredSets = sets.toIntOrNull() ?: 1
    val validEntry = enteredWeight >= 0 && enteredReps >= 1 && enteredSets >= 1
    val previewEntry = if (validEntry) {
        WorkoutSetEntity(
            userId = userId,
            machineId = machine?.id ?: 0L,
            weightKg = enteredWeight,
            reps = enteredReps,
            setsCompleted = enteredSets,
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
        group == null -> "Sin grupo: crea una escuadra en Ranked para comparar."
        friendScores.isEmpty() -> "Añade amigos en Ranked para ver tu posición."
        position.total <= 1 -> "Todavía no hay más gente con este ejercicio."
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
                machine == null -> TextButton(onClick = onClose) { Text("Cerrar") }
                saved -> TextButton(onClick = {
                    if (exerciseIndex < routine.second.lastIndex) exerciseIndex++ else onClose()
                }) {
                    Text(if (exerciseIndex < routine.second.lastIndex) "Siguiente ejercicio" else "Finalizar rutina")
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
                            database.workoutSetDao().insertWorkoutSet(entry)
                            savedEntry = entry
                            statusMessage = when {
                                latestWeight == null -> "Primer registro guardado. Se usará como referencia."
                                enteredWeight > latestWeight -> "¡Subiste peso! +${enteredWeight - latestWeight} kg respecto al último entrenamiento."
                                enteredWeight < latestWeight -> "Guardado. Bajaste ${latestWeight - enteredWeight} kg respecto al último entrenamiento."
                                else -> "Guardado. Mantuviste el peso del último entrenamiento."
                            }
                            saving = false
                            saved = true
                        }
                    }
                ) { Text(if (saving) "Guardando..." else "Guardar ejercicio") }
            }
        },
        dismissButton = { TextButton(onClick = onClose) { Text("Salir") } },
        title = { Text("${routine.first} · ${exerciseIndex + 1}/${routine.second.size}") },
        text = {
            if (machine == null) {
                Text(if (machines.isEmpty()) "Cargando ejercicios..." else "No se encontró ${exerciseName ?: "el ejercicio"} en el catálogo.")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(machine.name, fontWeight = FontWeight.SemiBold)
                    Text(
                        if (previousWeight > 0) "Último peso registrado: $previousWeight kg" else "Todavía no hay un peso anterior para este ejercicio.",
                        style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = weight,
                        onValueChange = { weight = it },
                        label = { Text("Peso usado (kg)") },
                        singleLine = true,
                        enabled = !saved,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = reps,
                        onValueChange = { reps = it },
                        label = { Text("Repeticiones") },
                        singleLine = true,
                        enabled = !saved,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = sets,
                        onValueChange = { sets = it },
                        label = { Text("Series") },
                        singleLine = true,
                        enabled = !saved,
                        modifier = Modifier.fillMaxWidth()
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
                            Text(
                                "TU POSICIÓN EN ESTA MÁQUINA",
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
}

@Composable
private fun WorkoutDialog(
    database: GymTrackerDatabase,
    machine: MachineEntity,
    machines: List<MachineEntity>,
    userId: Long,
    userName: String,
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
    var reps by remember { mutableStateOf("10") }
    var sets by remember { mutableStateOf("3") }
    var savedEntry by remember { mutableStateOf<WorkoutSetEntity?>(null) }
    var baseSets by remember { mutableStateOf<List<WorkoutSetEntity>>(emptyList()) }
    var saving by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(machine.id, weekStart) {
        baseSets = database.workoutSetDao()
            .getAllWorkoutSetsForUser(userId)
            .filter { it.date >= weekStart }
        savedEntry = null
        saving = false
    }

    val enteredWeight = weight.toIntOrNull() ?: 0
    val enteredReps = reps.toIntOrNull() ?: 0
    val enteredSets = sets.toIntOrNull() ?: 1
    val validEntry = enteredWeight >= 0 && enteredReps >= 1 && enteredSets >= 1
    val previewEntry = if (validEntry) {
        WorkoutSetEntity(
            userId = userId,
            machineId = machine.id,
            weightKg = enteredWeight,
            reps = enteredReps,
            setsCompleted = enteredSets,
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
        group == null -> "Sin grupo: crea una escuadra en Ranked para comparar."
        friendScores.isEmpty() -> "Añade amigos en Ranked para ver tu posición."
        position.total <= 1 -> "Todavía no hay más gente con este ejercicio."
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
                savedEntry != null -> TextButton(onClick = onClose) { Text("Cerrar") }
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
                    }
                ) { Text(if (saving) "Guardando..." else "Guardar") }
            }
        },
        dismissButton = { TextButton(onClick = onClose) { Text("Cancelar") } },
        title = { Text(machine.name) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = weight,
                    onValueChange = { weight = it },
                    label = { Text("Peso kg") },
                    enabled = savedEntry == null
                )
                OutlinedTextField(
                    value = reps,
                    onValueChange = { reps = it },
                    label = { Text("Repeticiones") },
                    enabled = savedEntry == null
                )
                OutlinedTextField(
                    value = sets,
                    onValueChange = { sets = it },
                    label = { Text("Series") },
                    enabled = savedEntry == null
                )
                if (savedEntry != null) {
                    Text(
                        "Guardado. Esta es tu posición en esta máquina.",
                        fontWeight = FontWeight.SemiBold,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.primary
                    )
                }
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            "TU POSICIÓN EN ESTA MÁQUINA",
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
}
