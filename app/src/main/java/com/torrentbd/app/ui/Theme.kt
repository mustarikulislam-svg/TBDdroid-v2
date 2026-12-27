package com.torrentbd.app.ui

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.torrentbd.app.R

/** Bundled Material 3 Expressive font families matching the web preview pixel-for-pixel. */
val DisplayFontFamily: FontFamily = FontFamily(
    Font(R.font.bricolage_grotesque_700, FontWeight.Bold),
    Font(R.font.bricolage_grotesque_800, FontWeight.ExtraBold),
)

val BodyFontFamily: FontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans_400, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans_500, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans_600, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_700, FontWeight.Bold),
)

/**
 * Material 3 Expressive numeric styling: keeps numbers vertically aligned using OpenType
 * tabular lining figures (`tnum`) on our bundled humanist sans/display faces instead of a
 * boxy monospace font.
 */
const val TabularNumerals: String = "tnum"

fun TextStyle.tnum(): TextStyle = copy(fontFeatureSettings = TabularNumerals)

@Immutable
data class SemanticColors(
    val success: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
)

private val LightSemanticColors = SemanticColors(
    success = Color(0xFF166534),
    successContainer = Color(0xFFDCFCE7),
    onSuccessContainer = Color(0xFF052E16),
    warning = Color(0xFF9A3412),
    warningContainer = Color(0xFFFFEDD5),
    onWarningContainer = Color(0xFF431407),
)

private val DarkSemanticColors = SemanticColors(
    success = Color(0xFF86EFAC),
    successContainer = Color(0xFF14532D),
    onSuccessContainer = Color(0xFFDCFCE7),
    warning = Color(0xFFFDBA74),
    warningContainer = Color(0xFF7C2D12),
    onWarningContainer = Color(0xFFFFEDD5),
)

val LocalSemanticColors = staticCompositionLocalOf { LightSemanticColors }

/** Switchable Material 3 Expressive tonal palettes — exact hex match with src/index.css. */
enum class ExpressivePalette(
    val displayName: String,
    val primarySwatch: Color,
    val secondarySwatch: Color,
    val containerSwatch: Color,
) {
    COBALT(
        displayName = "Cobalt",
        primarySwatch = Color(0xFF2948D6),
        secondarySwatch = Color(0xFFC45400),
        containerSwatch = Color(0xFFDDE2FF),
    ),
    BOTANICAL(
        displayName = "Botanical",
        primarySwatch = Color(0xFF3B691D),
        secondarySwatch = Color(0xFFB0433A),
        containerSwatch = Color(0xFFC3F19B),
    ),
    BERRY(
        displayName = "Berry",
        primarySwatch = Color(0xFFA4265D),
        secondarySwatch = Color(0xFF8F5C00),
        containerSwatch = Color(0xFFFFD8E6),
    ),
    OCHRE(
        displayName = "Ochre",
        primarySwatch = Color(0xFF8C5300),
        secondarySwatch = Color(0xFF29598D),
        containerSwatch = Color(0xFFFFDDBA),
    ),
}

// ---------------------------------------------------------------- Cobalt (default)

private val CobaltLight = lightColorScheme(
    primary = Color(0xFF2948D6),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDDE2FF),
    onPrimaryContainer = Color(0xFF071968),
    inversePrimary = Color(0xFFB6C4FF),
    secondary = Color(0xFF4E5980),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD8E1FF),
    onSecondaryContainer = Color(0xFF141D3C),
    tertiary = Color(0xFFC45400),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDCBE),
    onTertiaryContainer = Color(0xFF3C1600),
    background = Color(0xFFF7F6FC),
    onBackground = Color(0xFF181A24),
    surface = Color(0xFFF7F6FC),
    onSurface = Color(0xFF181A24),
    surfaceVariant = Color(0xFFE3E3EE),
    onSurfaceVariant = Color(0xFF4C5064),
    surfaceTint = Color(0xFF2948D6),
    inverseSurface = Color(0xFF2A2E3D),
    inverseOnSurface = Color(0xFFF1F0F8),
    surfaceDim = Color(0xFFDCDCE9),
    surfaceBright = Color(0xFFF7F6FC),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF1F0F8),
    surfaceContainer = Color(0xFFEAEAF4),
    surfaceContainerHigh = Color(0xFFE3E3EE),
    surfaceContainerHighest = Color(0xFFDCDCE9),
    outline = Color(0xFF777C94),
    outlineVariant = Color(0xFFC8CBE0),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    scrim = Color.Black,
)

private val CobaltDark = darkColorScheme(
    primary = Color(0xFFB6C4FF),
    onPrimary = Color(0xFF0F2482),
    primaryContainer = Color(0xFF1F39B0),
    onPrimaryContainer = Color(0xFFE3E8FF),
    inversePrimary = Color(0xFF2948D6),
    secondary = Color(0xFFBCC6EF),
    onSecondary = Color(0xFF222D52),
    secondaryContainer = Color(0xFF364168),
    onSecondaryContainer = Color(0xFFDDE3FF),
    tertiary = Color(0xFFFFB77C),
    onTertiary = Color(0xFF522000),
    tertiaryContainer = Color(0xFF7C3300),
    onTertiaryContainer = Color(0xFFFFDCBE),
    background = Color(0xFF10121B),
    onBackground = Color(0xFFE6E8F5),
    surface = Color(0xFF10121B),
    onSurface = Color(0xFFE6E8F5),
    surfaceVariant = Color(0xFF232839),
    onSurfaceVariant = Color(0xFFB3B8CF),
    surfaceTint = Color(0xFFB6C4FF),
    inverseSurface = Color(0xFFE6E8F5),
    inverseOnSurface = Color(0xFF232839),
    surfaceDim = Color(0xFF0B0D14),
    surfaceBright = Color(0xFF2E3347),
    surfaceContainerLowest = Color(0xFF0B0D14),
    surfaceContainerLow = Color(0xFF151824),
    surfaceContainer = Color(0xFF1A1E2C),
    surfaceContainerHigh = Color(0xFF232839),
    surfaceContainerHighest = Color(0xFF2E3347),
    outline = Color(0xFF7F85A1),
    outlineVariant = Color(0xFF34394F),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF7D131A),
    onErrorContainer = Color(0xFFFFDAD6),
    scrim = Color.Black,
)

// ---------------------------------------------------------------- Botanical

private val BotanicalLight = lightColorScheme(
    primary = Color(0xFF3B691D),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFC3F19B),
    onPrimaryContainer = Color(0xFF0F2102),
    inversePrimary = Color(0xFFA7D581),
    secondary = Color(0xFF586448),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDBE8C6),
    onSecondaryContainer = Color(0xFF17200B),
    tertiary = Color(0xFFB0433A),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDAD5),
    onTertiaryContainer = Color(0xFF3E0A07),
    background = Color(0xFFF8FAF3),
    onBackground = Color(0xFF181D14),
    surface = Color(0xFFF8FAF3),
    onSurface = Color(0xFF181D14),
    surfaceVariant = Color(0xFFE3E8DB),
    onSurfaceVariant = Color(0xFF4C5545),
    surfaceTint = Color(0xFF3B691D),
    inverseSurface = Color(0xFF2D3228),
    inverseOnSurface = Color(0xFFF2F5EC),
    surfaceDim = Color(0xFFDCE2D4),
    surfaceBright = Color(0xFFF8FAF3),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF2F5EC),
    surfaceContainer = Color(0xFFEBF0E4),
    surfaceContainerHigh = Color(0xFFE3E8DB),
    surfaceContainerHighest = Color(0xFFDCE2D4),
    outline = Color(0xFF76806E),
    outlineVariant = Color(0xFFC7D1BE),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    scrim = Color.Black,
)

private val BotanicalDark = darkColorScheme(
    primary = Color(0xFFA7D581),
    onPrimary = Color(0xFF1A3704),
    primaryContainer = Color(0xFF2B500F),
    onPrimaryContainer = Color(0xFFC9F7A1),
    inversePrimary = Color(0xFF3B691D),
    secondary = Color(0xFFBFCCAC),
    onSecondary = Color(0xFF2B351E),
    secondaryContainer = Color(0xFF414C33),
    onSecondaryContainer = Color(0xFFDBE8C6),
    tertiary = Color(0xFFFFB4AA),
    onTertiary = Color(0xFF5D1712),
    tertiaryContainer = Color(0xFF862A23),
    onTertiaryContainer = Color(0xFFFFDAD5),
    background = Color(0xFF10140D),
    onBackground = Color(0xFFE3E9DC),
    surface = Color(0xFF10140D),
    onSurface = Color(0xFFE3E9DC),
    surfaceVariant = Color(0xFF232B1F),
    onSurfaceVariant = Color(0xFFB3BCA9),
    surfaceTint = Color(0xFFA7D581),
    inverseSurface = Color(0xFFE3E9DC),
    inverseOnSurface = Color(0xFF232B1F),
    surfaceDim = Color(0xFF0B0E09),
    surfaceBright = Color(0xFF2E3729),
    surfaceContainerLowest = Color(0xFF0B0E09),
    surfaceContainerLow = Color(0xFF151A12),
    surfaceContainer = Color(0xFF1A2117),
    surfaceContainerHigh = Color(0xFF232B1F),
    surfaceContainerHighest = Color(0xFF2E3729),
    outline = Color(0xFF7F8975),
    outlineVariant = Color(0xFF343D2E),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF7D131A),
    onErrorContainer = Color(0xFFFFDAD6),
    scrim = Color.Black,
)

// ---------------------------------------------------------------- Berry

private val BerryLight = lightColorScheme(
    primary = Color(0xFFA4265D),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFD8E6),
    onPrimaryContainer = Color(0xFF3E001F),
    inversePrimary = Color(0xFFFFB0CC),
    secondary = Color(0xFF755662),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFD8E6),
    onSecondaryContainer = Color(0xFF2B151E),
    tertiary = Color(0xFF8F5C00),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDFA8),
    onTertiaryContainer = Color(0xFF2E1B00),
    background = Color(0xFFFCF5F8),
    onBackground = Color(0xFF22181C),
    surface = Color(0xFFFCF5F8),
    onSurface = Color(0xFF22181C),
    surfaceVariant = Color(0xFFEBD9E1),
    onSurfaceVariant = Color(0xFF5E4B53),
    surfaceTint = Color(0xFFA4265D),
    inverseSurface = Color(0xFF362C30),
    inverseOnSurface = Color(0xFFF7EEF2),
    surfaceDim = Color(0xFFE4D1DA),
    surfaceBright = Color(0xFFFCF5F8),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF7EEF2),
    surfaceContainer = Color(0xFFF1E6EB),
    surfaceContainerHigh = Color(0xFFEBD9E1),
    surfaceContainerHighest = Color(0xFFE4D1DA),
    outline = Color(0xFF8D7880),
    outlineVariant = Color(0xFFDAC5CE),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    scrim = Color.Black,
)

private val BerryDark = darkColorScheme(
    primary = Color(0xFFFFB0CC),
    onPrimary = Color(0xFF630031),
    primaryContainer = Color(0xFF861448),
    onPrimaryContainer = Color(0xFFFFD8E6),
    inversePrimary = Color(0xFFA4265D),
    secondary = Color(0xFFE2BDCB),
    onSecondary = Color(0xFF432934),
    secondaryContainer = Color(0xFF5B3F4A),
    onSecondaryContainer = Color(0xFFFFD8E6),
    tertiary = Color(0xFFF7C05B),
    onTertiary = Color(0xFF472C00),
    tertiaryContainer = Color(0xFF694200),
    onTertiaryContainer = Color(0xFFFFDFA8),
    background = Color(0xFF171013),
    onBackground = Color(0xFFF1DFE6),
    surface = Color(0xFF171013),
    onSurface = Color(0xFFF1DFE6),
    surfaceVariant = Color(0xFF2F2429),
    onSurfaceVariant = Color(0xFFC9B3BC),
    surfaceTint = Color(0xFFFFB0CC),
    inverseSurface = Color(0xFFF1DFE6),
    inverseOnSurface = Color(0xFF2F2429),
    surfaceDim = Color(0xFF110B0E),
    surfaceBright = Color(0xFF3B2F34),
    surfaceContainerLowest = Color(0xFF110B0E),
    surfaceContainerLow = Color(0xFF1D1519),
    surfaceContainer = Color(0xFF241B1F),
    surfaceContainerHigh = Color(0xFF2F2429),
    surfaceContainerHighest = Color(0xFF3B2F34),
    outline = Color(0xFF947E87),
    outlineVariant = Color(0xFF44343B),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF7D131A),
    onErrorContainer = Color(0xFFFFDAD6),
    scrim = Color.Black,
)

// ---------------------------------------------------------------- Ochre

private val OchreLight = lightColorScheme(
    primary = Color(0xFF8C5300),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDDBA),
    onPrimaryContainer = Color(0xFF2D1700),
    inversePrimary = Color(0xFFFFB969),
    secondary = Color(0xFF705B45),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFBDCC1),
    onSecondaryContainer = Color(0xFF271908),
    tertiary = Color(0xFF29598D),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFD1E4FF),
    onTertiaryContainer = Color(0xFF001D37),
    background = Color(0xFFFCF7F2),
    onBackground = Color(0xFF201A14),
    surface = Color(0xFFFCF7F2),
    onSurface = Color(0xFF201A14),
    surfaceVariant = Color(0xFFEAE0D6),
    onSurfaceVariant = Color(0xFF594F43),
    surfaceTint = Color(0xFF8C5300),
    inverseSurface = Color(0xFF372E28),
    inverseOnSurface = Color(0xFFF7F0E9),
    surfaceDim = Color(0xFFE3D8CC),
    surfaceBright = Color(0xFFFCF7F2),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF7F0E9),
    surfaceContainer = Color(0xFFF0E8DF),
    surfaceContainerHigh = Color(0xFFEAE0D6),
    surfaceContainerHighest = Color(0xFFE3D8CC),
    outline = Color(0xFF857869),
    outlineVariant = Color(0xFFD6C8B8),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    scrim = Color.Black,
)

private val OchreDark = darkColorScheme(
    primary = Color(0xFFFFB969),
    onPrimary = Color(0xFF4B2A00),
    primaryContainer = Color(0xFF6D4000),
    onPrimaryContainer = Color(0xFFFFDDBA),
    inversePrimary = Color(0xFF8C5300),
    secondary = Color(0xFFDEC2A7),
    onSecondary = Color(0xFF3F2E1A),
    secondaryContainer = Color(0xFF57442E),
    onSecondaryContainer = Color(0xFFFBDCC1),
    tertiary = Color(0xFF9FCAFF),
    onTertiary = Color(0xFF00315B),
    tertiaryContainer = Color(0xFF124578),
    onTertiaryContainer = Color(0xFFD1E4FF),
    background = Color(0xFF16120D),
    onBackground = Color(0xFFEDE1D4),
    surface = Color(0xFF16120D),
    onSurface = Color(0xFFEDE1D4),
    surfaceVariant = Color(0xFF2E261D),
    onSurfaceVariant = Color(0xFFC7B8A6),
    surfaceTint = Color(0xFFFFB969),
    inverseSurface = Color(0xFFEDE1D4),
    inverseOnSurface = Color(0xFF2E261D),
    surfaceDim = Color(0xFF100D09),
    surfaceBright = Color(0xFF3A3127),
    surfaceContainerLowest = Color(0xFF100D09),
    surfaceContainerLow = Color(0xFF1C1711),
    surfaceContainer = Color(0xFF231D16),
    surfaceContainerHigh = Color(0xFF2E261D),
    surfaceContainerHighest = Color(0xFF3A3127),
    outline = Color(0xFF908271),
    outlineVariant = Color(0xFF42382C),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF7D131A),
    onErrorContainer = Color(0xFFFFDAD6),
    scrim = Color.Black,
)

/** Generous, tactile corner scale for Material 3 Expressive surfaces. */
val TbdShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

val TbdPillShape = RoundedCornerShape(percent = 50)

val TbdHeroShape = RoundedCornerShape(
    topStart = 36.dp,
    topEnd = 36.dp,
    bottomEnd = 36.dp,
    bottomStart = 12.dp,
)

val TbdInnerShape = RoundedCornerShape(
    topStart = 22.dp,
    topEnd = 22.dp,
    bottomEnd = 22.dp,
    bottomStart = 8.dp,
)

private val BaseTypography = Typography()

private val TbdTypography = BaseTypography.copy(
    displayLarge = BaseTypography.displayLarge.copy(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.8).sp,
    ),
    displayMedium = BaseTypography.displayMedium.copy(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.6).sp,
    ),
    displaySmall = BaseTypography.displaySmall.copy(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.45).sp,
    ),
    headlineLarge = BaseTypography.headlineLarge.copy(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.4).sp,
    ),
    headlineMedium = BaseTypography.headlineMedium.copy(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.3).sp,
    ),
    headlineSmall = BaseTypography.headlineSmall.copy(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.25).sp,
    ),
    titleLarge = BaseTypography.titleLarge.copy(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.2).sp,
    ),
    titleMedium = BaseTypography.titleMedium.copy(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Bold,
    ),
    titleSmall = BaseTypography.titleSmall.copy(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.05.sp,
    ),
    bodyLarge = BaseTypography.bodyLarge.copy(
        fontFamily = BodyFontFamily,
    ),
    bodyMedium = BaseTypography.bodyMedium.copy(
        fontFamily = BodyFontFamily,
    ),
    bodySmall = BaseTypography.bodySmall.copy(
        fontFamily = BodyFontFamily,
    ),
    labelLarge = BaseTypography.labelLarge.copy(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.1.sp,
    ),
    labelMedium = BaseTypography.labelMedium.copy(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.SemiBold,
    ),
    labelSmall = BaseTypography.labelSmall.copy(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Medium,
    ),
)

private fun ColorScheme.toAmoled(): ColorScheme = copy(
    background = Color.Black,
    surface = Color.Black,
    surfaceDim = Color.Black,
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF0B0B0E),
    surfaceContainer = Color(0xFF121217),
    surfaceContainerHigh = Color(0xFF1A1A21),
    surfaceContainerHighest = Color(0xFF23232C),
    surfaceBright = Color(0xFF2B2B36),
)

@Composable
fun TbdTheme(
    dark: Boolean = isSystemInDarkTheme(),
    dynamic: Boolean = false,
    amoled: Boolean = false,
    palette: ExpressivePalette = ExpressivePalette.COBALT,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamic && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val base = if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            if (dark && amoled) base.toAmoled() else base
        }
        else -> {
            val base = when (palette) {
                ExpressivePalette.COBALT -> if (dark) CobaltDark else CobaltLight
                ExpressivePalette.BOTANICAL -> if (dark) BotanicalDark else BotanicalLight
                ExpressivePalette.BERRY -> if (dark) BerryDark else BerryLight
                ExpressivePalette.OCHRE -> if (dark) OchreDark else OchreLight
            }
            if (dark && amoled) base.toAmoled() else base
        }
    }
    val semantics = if (dark) DarkSemanticColors else LightSemanticColors

    CompositionLocalProvider(LocalSemanticColors provides semantics) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = TbdTypography,
            shapes = TbdShapes,
            content = content,
        )
    }
}
