package com.example.gymtracker.ui.theme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gymtracker.R
import com.example.gymtracker.ui.DesignTheme

internal val RepDisplayFont = FontFamily(Font(R.font.anton))
internal val RepTextFont = FontFamily(Font(R.font.manrope))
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
    titleMedium = TextStyle(fontFamily = RepTextFont, fontSize = 17.sp, fontWeight = FontWeight.SemiBold),
    titleSmall = TextStyle(fontFamily = RepTextFont, fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontFamily = RepTextFont, fontSize = 16.sp),
    bodyMedium = TextStyle(fontFamily = RepTextFont, fontSize = 14.sp, fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontFamily = RepTextFont, fontSize = 12.sp, fontWeight = FontWeight.Medium),
    labelLarge = TextStyle(fontFamily = RepTextFont, fontSize = 14.sp, fontWeight = FontWeight.Bold),
    labelMedium = TextStyle(fontFamily = RepTextFont, fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
    labelSmall = TextStyle(fontFamily = RepTextFont, fontSize = 11.sp, fontWeight = FontWeight.Medium)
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
                onSurfaceVariant = Color(0xFF4A4E42),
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

        DesignTheme.SAGE -> {
            light = androidx.compose.material3.lightColorScheme(
                primary = Color(0xFF2F6B4F),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFD6E6D8),
                onPrimaryContainer = Color(0xFF10251B),
                secondary = Color(0xFFB4643F),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFE4E7DA),
                                onSecondaryContainer = Color(0xFF2B352B),
                tertiary = Color(0xFF2F6B4F),
                onTertiary = Color(0xFFFFFFFF),
                tertiaryContainer = Color(0xFFD6E6D8),
                onTertiaryContainer = Color(0xFF10251B),
                background = Color(0xFFF4F1E8),
                onBackground = Color(0xFF10201A),
                surface = Color(0xFFFCFBF6),
                onSurface = Color(0xFF10201A),
                surfaceVariant = Color(0xFFE4E7DA),
                onSurfaceVariant = Color(0xFF556052),
                surfaceContainerLow = Color(0xFFEFEDE2),
                surfaceContainer = Color(0xFFE7E9DC),
                surfaceContainerHigh = Color(0xFFDFE3D5),
                outline = Color(0xFF6B7566),
                                outlineVariant = Color(0xFFC9CFC0),
                error = Color(0xFFB3261E),
                onError = Color(0xFFFFFFFF),
                errorContainer = Color(0xFFFDDCDE),
                onErrorContainer = Color(0xFF410E0B)
            )
            dark = androidx.compose.material3.darkColorScheme(
                primary = Color(0xFFA9DCB0),
                onPrimary = Color(0xFF0E1A12),
                primaryContainer = Color(0xFF1E3327),
                onPrimaryContainer = Color(0xFFCDEBD8),
                secondary = Color(0xFFE0A27E),
                onSecondary = Color(0xFF2A150D),
                secondaryContainer = Color(0xFF4A2C1E),
                onSecondaryContainer = Color(0xFFFFDACD),
                tertiary = Color(0xFFA9DCB0),
                onTertiary = Color(0xFF0E1A12),
                tertiaryContainer = Color(0xFF1E3327),
                onTertiaryContainer = Color(0xFFCDEBD8),
                background = Color(0xFF0E1411),
                onBackground = Color(0xFFE6ECE4),
                surface = Color(0xFF141C18),
                onSurface = Color(0xFFE6ECE4),
                surfaceVariant = Color(0xFF223026),
                onSurfaceVariant = Color(0xFFA8B2A4),
                surfaceContainerLow = Color(0xFF1B261F),
                surfaceContainer = Color(0xFF223026),
                surfaceContainerHigh = Color(0xFF2B3A2F),
                outline = Color(0xFF7C8C7C),
                outlineVariant = Color(0xFF2E3D31),
                error = Color(0xFFFFB4AB),
                onError = Color(0xFF690101),
                errorContainer = Color(0xFF93000A),
                onErrorContainer = Color(0xFFFFDAD6)
            )
            typography = Typography(
                displayLarge = TextStyle(fontFamily = RepDisplayFont, fontSize = 44.sp, fontWeight = FontWeight.Black, letterSpacing = (-0.8).sp),
                headlineLarge = TextStyle(fontFamily = RepDisplayFont, fontSize = 34.sp, fontWeight = FontWeight.Black, letterSpacing = (-0.4).sp),
                headlineMedium = TextStyle(fontFamily = RepDisplayFont, fontSize = 28.sp, fontWeight = FontWeight.Bold),
                titleLarge = TextStyle(fontFamily = RepTextFont, fontSize = 24.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.1).sp),
                titleMedium = TextStyle(fontFamily = RepTextFont, fontSize = 17.sp, fontWeight = FontWeight.SemiBold),
                titleSmall = TextStyle(fontFamily = RepTextFont, fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
                bodyLarge = TextStyle(fontFamily = RepTextFont, fontSize = 16.sp, lineHeight = 23.sp),
                bodyMedium = TextStyle(fontFamily = RepTextFont, fontSize = 14.sp, lineHeight = 21.sp),
                bodySmall = TextStyle(fontFamily = RepTextFont, fontSize = 12.sp, lineHeight = 18.sp),
                labelLarge = TextStyle(fontFamily = RepTextFont, fontSize = 14.sp, fontWeight = FontWeight.Bold),
                labelMedium = TextStyle(fontFamily = RepTextFont, fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
                labelSmall = TextStyle(fontFamily = RepMonoFont, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp)
            )
            shapes = androidx.compose.material3.Shapes(
                small = androidx.compose.foundation.shape.RoundedCornerShape(6.dp),
                medium = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                large = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
                extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(32.dp)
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

