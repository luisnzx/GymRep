package com.example.gymtracker.ui.theme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.gymtracker.R
import com.example.gymtracker.ui.DesignTheme

internal val RepDisplayFont = FontFamily.SansSerif
internal val RepTextFont = FontFamily.SansSerif
internal val RepMonoFont = FontFamily(Font(R.font.jetbrainsmono))

internal val RepOrange = Color(0xFFFF6B35)
internal val RepLime = Color(0xFFD8FF3E)
internal val RepBone = Color(0xFFF2EDE4)
internal val RepInk = Color(0xFF0B0C09)
internal val RepSurfaceDark = Color(0xFF12140E)
internal val RepSurface2Dark = Color(0xFF1B1D17)
internal val RepMutedDark = Color(0xFF8E9184)

internal val RepTypography = Typography(
    displayLarge = TextStyle(fontFamily = RepDisplayFont, fontSize = 46.sp, fontWeight = FontWeight.Black, letterSpacing = (-1).sp),
    headlineLarge = TextStyle(fontFamily = RepDisplayFont, fontSize = 36.sp, fontWeight = FontWeight.Black),
    headlineMedium = TextStyle(fontFamily = RepDisplayFont, fontSize = 28.sp, fontWeight = FontWeight.Black),
    titleLarge = TextStyle(fontFamily = RepTextFont, fontSize = 24.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontFamily = RepTextFont, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, fontFeatureSettings = "tnum"),
    titleSmall = TextStyle(fontFamily = RepTextFont, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, fontFeatureSettings = "tnum"),
    bodyLarge = TextStyle(fontFamily = RepTextFont, fontSize = 16.sp),
    bodyMedium = TextStyle(fontFamily = RepTextFont, fontSize = 14.sp, fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontFamily = RepTextFont, fontSize = 12.sp, fontWeight = FontWeight.Medium, fontFeatureSettings = "tnum"),
    labelLarge = TextStyle(fontFamily = RepTextFont, fontSize = 14.sp, fontWeight = FontWeight.Bold),
    labelMedium = TextStyle(fontFamily = RepTextFont, fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
    labelSmall = TextStyle(fontFamily = RepTextFont, fontSize = 11.sp, fontWeight = FontWeight.Medium, fontFeatureSettings = "tnum")
)

@Composable
fun GymAppTheme(
    darkTheme: Boolean,
    design: DesignTheme = DesignTheme.CARMESI,
    content: @Composable () -> Unit
) {
    val tokens = remember(design) { buildThemeTokens(design) }

    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("gym_tracker", android.content.Context.MODE_PRIVATE) }
    val layoutConfig = remember { mutableStateOf(com.example.gymtracker.ui.LayoutConfig.load(prefs)) }
    DisposableEffect(prefs) {
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
            layoutConfig.value = com.example.gymtracker.ui.LayoutConfig.load(prefs)
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    androidx.compose.runtime.CompositionLocalProvider(
        com.example.gymtracker.ui.LocalLayoutConfig provides layoutConfig.value
    ) {
        androidx.compose.material3.MaterialTheme(
            colorScheme = if (darkTheme) tokens.dark else tokens.light,
            typography = tokens.typography,
            shapes = tokens.shapes,
            content = content
        )
    }
}

