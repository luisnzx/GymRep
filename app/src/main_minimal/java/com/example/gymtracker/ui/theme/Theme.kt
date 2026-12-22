package com.example.gymtracker.ui.theme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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
    val light: androidx.compose.material3.ColorScheme
    val dark: androidx.compose.material3.ColorScheme
    val typography: Typography
    val shapes: androidx.compose.material3.Shapes
    when (design) {
        DesignTheme.CARMESI -> {
            // Editorial crimson / chrome / black: 1dp hairline borders, 4-10dp
            // radii, condensed micro-labels and oversized numerals. No orange.
            light = androidx.compose.material3.lightColorScheme(
                primary = Color(0xFFD41111),
                onPrimary = Color(0xFFF5F5F5),
                primaryContainer = Color(0xFFF7DEDB),
                onPrimaryContainer = Color(0xFF3A0505),
                secondary = Color(0xFF5B6159),
                onSecondary = Color(0xFFF2F2F2),
                secondaryContainer = Color(0xFFE3E6E1),
                onSecondaryContainer = Color(0xFF1C201B),
                tertiary = Color(0xFF8A8F88),
                onTertiary = Color(0xFF1A1C18),
                background = Color(0xFFF2F2F2),
                onBackground = Color(0xFF0B0B0B),
                surface = Color(0xFFFFFFFF),
                onSurface = Color(0xFF0B0B0B),
                surfaceVariant = Color(0xFFE9E9E9),
                onSurfaceVariant = Color(0xFF4A4E48),
                surfaceContainerLow = Color(0xFFFAFAFA),
                surfaceContainerHigh = Color(0xFFF0F0F0),
                outline = Color(0xFF2A2A2A),
                outlineVariant = Color(0xFFD0D0D0),
                error = Color(0xFFB3261E),
                onError = Color(0xFFFFF7F1),
                errorContainer = Color(0xFFFDDCDE),
                onErrorContainer = Color(0xFF410E0B)
            )
            dark = androidx.compose.material3.darkColorScheme(
                primary = Color(0xFFD41111),
                onPrimary = Color(0xFFF5F5F5),
                primaryContainer = Color(0xFF2A0A0A),
                onPrimaryContainer = Color(0xFFFFD9D4),
                secondary = Color(0xFFB8C0BA),
                onSecondary = Color(0xFF0B0B0B),
                secondaryContainer = Color(0xFF1E211D),
                onSecondaryContainer = Color(0xFFDDE2DB),
                tertiary = Color(0xFF8A8F88),
                onTertiary = Color(0xFF0B0B0B),
                tertiaryContainer = Color(0xFF2A2D28),
                onTertiaryContainer = Color(0xFFE6E9E3),
                background = Color(0xFF000000),
                onBackground = Color(0xFFF2F4F2),
                surface = Color(0xFF0E0E0E),
                onSurface = Color(0xFFF2F4F2),
                surfaceVariant = Color(0xFF141414),
                onSurfaceVariant = Color(0xFFB8C0BA),
                surfaceContainerLow = Color(0xFF121212),
                surfaceContainerHigh = Color(0xFF1A1A1A),
                outline = Color(0xFF2A2A2A),
                outlineVariant = Color(0xFF3A3D3A),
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
                primary = Color(0xFFD4FF3A),
                onPrimary = Color(0xFF0D0D0F),
                primaryContainer = Color(0xFF2B301C),
                onPrimaryContainer = Color(0xFFE8FF7A),
                secondary = Color(0xFFFF8A5C),
                onSecondary = Color(0xFF3E1107),
                secondaryContainer = Color(0xFF4A2418),
                onSecondaryContainer = Color(0xFFFFDACD),
                tertiary = Color(0xFFA9B8A2),
                onTertiary = Color(0xFF10201A),
                tertiaryContainer = Color(0xFF262C26),
                onTertiaryContainer = Color(0xFFCDEBD8),
                background = Color(0xFF0D0D0F),
                onBackground = Color(0xFFE8EAE6),
                surface = Color(0xFF161619),
                onSurface = Color(0xFFE8EAE6),
                surfaceVariant = Color(0xFF1F1F24),
                onSurfaceVariant = Color(0xFFA6ABB2),
                surfaceContainerLow = Color(0xFF1B1E22),
                surfaceContainer = Color(0xFF1F1F24),
                surfaceContainerHigh = Color(0xFF2A2F35),
                outline = Color(0xFF3A3F46),
                outlineVariant = Color(0xFF2E333A),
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
                titleSmall = TextStyle(fontFamily = RepTextFont, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, fontFeatureSettings = "tnum"),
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
                primary = Color(0xFFD4FF3A),
                onPrimary = Color(0xFF0D0D0F),
                primaryContainer = Color(0xFF2B301C),
                onPrimaryContainer = Color(0xFFE8FF7A),
                secondary = Color(0xFFFFFFFF),
                onSecondary = Color(0xFF0D0D0F),
                secondaryContainer = Color(0xFF1F1F24),
                onSecondaryContainer = Color(0xFFE8EAE6),
                tertiary = Color(0xFFA9B8A2),
                onTertiary = Color(0xFF10201A),
                tertiaryContainer = Color(0xFF262C26),
                onTertiaryContainer = Color(0xFFCDEBD8),
                background = Color(0xFF0D0D0F),
                onBackground = Color(0xFFE8EAE6),
                surface = Color(0xFF161619),
                onSurface = Color(0xFFE8EAE6),
                surfaceVariant = Color(0xFF1F1F24),
                onSurfaceVariant = Color(0xFFA6ABB2),
                surfaceContainerLow = Color(0xFF1B1E22),
                surfaceContainer = Color(0xFF1F1F24),
                surfaceContainerHigh = Color(0xFF2A2F35),
                outline = Color(0xFF3A3F46),
                outlineVariant = Color(0xFF2E333A),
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
                titleSmall = TextStyle(fontFamily = RepTextFont, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
                bodyLarge = TextStyle(fontFamily = RepTextFont, fontSize = 16.sp),
                bodyMedium = TextStyle(fontFamily = RepTextFont, fontSize = 14.sp),
                bodySmall = TextStyle(fontFamily = RepTextFont, fontSize = 11.sp, letterSpacing = 0.4.sp),
                labelLarge = TextStyle(fontFamily = RepTextFont, fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                labelMedium = TextStyle(fontFamily = RepTextFont, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
                labelSmall = TextStyle(fontFamily = RepTextFont, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp)
            )
            shapes = androidx.compose.material3.Shapes(
                small = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
                medium = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
                large = androidx.compose.foundation.shape.RoundedCornerShape(20.dp)
            )
        }

        DesignTheme.OBSIDIANA -> {
            val obsidianBlack = Color(0xFF000000)
            val obsidianSurface = Color(0xFF0A0A0A)
            val obsidianSurface2 = Color(0xFF121212)
            val obsidianBorder = Color(0xFF202020)
            val obsidianBone = Color(0xFFF2F2F2)
            val obsidianText = Color(0xFFF5F5F5)
            val obsidianMuted = Color(0xFF8E8E8E)
            val obsidianCrimson = Color(0xFFD94A4A)
            light = androidx.compose.material3.darkColorScheme(
                primary = obsidianBone,
                onPrimary = obsidianBlack,
                primaryContainer = obsidianBorder,
                onPrimaryContainer = obsidianBone,
                secondary = obsidianMuted,
                onSecondary = obsidianText,
                secondaryContainer = obsidianSurface2,
                onSecondaryContainer = obsidianText,
                tertiary = obsidianMuted,
                onTertiary = obsidianText,
                tertiaryContainer = obsidianSurface2,
                onTertiaryContainer = obsidianText,
                background = obsidianBlack,
                onBackground = obsidianText,
                surface = obsidianSurface,
                onSurface = obsidianText,
                surfaceVariant = obsidianSurface2,
                onSurfaceVariant = obsidianMuted,
                surfaceContainerLow = obsidianSurface2,
                surfaceContainer = obsidianSurface2,
                surfaceContainerHigh = obsidianBorder,
                outline = obsidianBorder,
                outlineVariant = obsidianBorder,
                error = obsidianCrimson,
                onError = obsidianBlack,
                errorContainer = Color(0xFF3A1A1A),
                onErrorContainer = obsidianCrimson
            )
            dark = androidx.compose.material3.darkColorScheme(
                primary = obsidianBone,
                onPrimary = obsidianBlack,
                primaryContainer = obsidianBorder,
                onPrimaryContainer = obsidianBone,
                secondary = obsidianMuted,
                onSecondary = obsidianText,
                secondaryContainer = obsidianSurface2,
                onSecondaryContainer = obsidianText,
                tertiary = obsidianMuted,
                onTertiary = obsidianText,
                tertiaryContainer = obsidianSurface2,
                onTertiaryContainer = obsidianText,
                background = obsidianBlack,
                onBackground = obsidianText,
                surface = obsidianSurface,
                onSurface = obsidianText,
                surfaceVariant = obsidianSurface2,
                onSurfaceVariant = obsidianMuted,
                surfaceContainerLow = obsidianSurface2,
                surfaceContainer = obsidianSurface2,
                surfaceContainerHigh = obsidianBorder,
                outline = obsidianBorder,
                outlineVariant = obsidianBorder,
                error = obsidianCrimson,
                onError = obsidianBlack,
                errorContainer = Color(0xFF3A1A1A),
                onErrorContainer = obsidianCrimson
            )
            typography = RepTypography
            shapes = androidx.compose.material3.Shapes(
                small = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
                medium = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
                large = androidx.compose.foundation.shape.RoundedCornerShape(20.dp)
            )
        }
    }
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
            colorScheme = if (darkTheme) dark else light,
            typography = typography,
            shapes = shapes,
            content = content
        )
    }
}

