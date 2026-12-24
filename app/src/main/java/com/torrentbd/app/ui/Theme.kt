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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Switchable Material 3 Expressive tonal palettes. */
enum class ExpressivePalette(
    val displayName: String,
    val primarySwatch: Color,
    val secondarySwatch: Color,
    val containerSwatch: Color,
) {
    COBALT(
        displayName = "Cobalt",
        primarySwatch = Color(0xFF1E4EE0),
        secondarySwatch = Color(0xFFC24E00),
        containerSwatch = Color(0xFFDDE4FF),
    ),
    BOTANICAL(
        displayName = "Botanical",
        primarySwatch = Color(0xFF316610),
        secondarySwatch = Color(0xFF9C2E43),
        containerSwatch = Color(0xFFBDF296),
    ),
    BERRY(
        displayName = "Berry",
        primarySwatch = Color(0xFF9A1850),
        secondarySwatch = Color(0xFF7D5800),
        containerSwatch = Color(0xFFFFD8E6),
    ),
    OCHRE(
        displayName = "Ochre",
        primarySwatch = Color(0xFF9B4600),
        secondarySwatch = Color(0xFF28588A),
        containerSwatch = Color(0xFFFFDCC4),
    ),
}

// ---------------------------------------------------------------- Cobalt (default)

private val CobaltLight = lightColorScheme(
    primary = Color(0xFF1E4EE0),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDDE4FF),
    onPrimaryContainer = Color(0xFF001453),
    inversePrimary = Color(0xFFB6C5FF),
    secondary = Color(0xFF4F5D8C),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDBE2FA),
    onSecondaryContainer = Color(0xFF0B1A43),
    tertiary = Color(0xFFC24E00),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDBC9),
    onTertiaryContainer = Color(0xFF391200),
    background = Color(0xFFF8F9FF),
    onBackground = Color(0xFF141824),
    surface = Color(0xFFF8F9FF),
    onSurface = Color(0xFF141824),
    surfaceVariant = Color(0xFFE0E3F1),
    onSurfaceVariant = Color(0xFF44485A),
    surfaceTint = Color(0xFF1E4EE0),
    inverseSurface = Color(0xFF2A2E3D),
    inverseOnSurface = Color(0xFFF0F1FA),
    surfaceDim = Color(0xFFD6DAEA),
    surfaceBright = Color(0xFFF8F9FF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF1F3FC),
    surfaceContainer = Color(0xFFEBEEF8),
    surfaceContainerHigh = Color(0xFFE4E8F4),
    surfaceContainerHighest = Color(0xFFDDE2F0),
    outline = Color(0xFF74788C),
    outlineVariant = Color(0xFFC4C8DA),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    scrim = Color.Black,
)

private val CobaltDark = darkColorScheme(
    primary = Color(0xFFB6C5FF),
    onPrimary = Color(0xFF002482),
    primaryContainer = Color(0xFF0B37B7),
    onPrimaryContainer = Color(0xFFDDE4FF),
    inversePrimary = Color(0xFF1E4EE0),
    secondary = Color(0xFFB8C4EE),
    onSecondary = Color(0xFF212E5B),
    secondaryContainer = Color(0xFF384572),
    onSecondaryContainer = Color(0xFFDBE2FA),
    tertiary = Color(0xFFFFB68D),
    onTertiary = Color(0xFF5D2100),
    tertiaryContainer = Color(0xFF883200),
    onTertiaryContainer = Color(0xFFFFDBC9),
    background = Color(0xFF0E111A),
    onBackground = Color(0xFFE4E6F2),
    surface = Color(0xFF0E111A),
    onSurface = Color(0xFFE4E6F2),
    surfaceVariant = Color(0xFF44485A),
    onSurfaceVariant = Color(0xFFC4C8DA),
    surfaceTint = Color(0xFFB6C5FF),
    inverseSurface = Color(0xFFE4E6F2),
    inverseOnSurface = Color(0xFF2A2E3D),
    surfaceDim = Color(0xFF0E111A),
    surfaceBright = Color(0xFF343848),
    surfaceContainerLowest = Color(0xFF090C13),
    surfaceContainerLow = Color(0xFF151925),
    surfaceContainer = Color(0xFF1A1E2B),
    surfaceContainerHigh = Color(0xFF242938),
    surfaceContainerHighest = Color(0xFF2F3444),
    outline = Color(0xFF8D92A4),
    outlineVariant = Color(0xFF44485A),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    scrim = Color.Black,
)

// ---------------------------------------------------------------- Botanical

private val BotanicalLight = lightColorScheme(
    primary = Color(0xFF316610),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFBDF296),
    onPrimaryContainer = Color(0xFF0D2000),
    inversePrimary = Color(0xFFA2D57C),
    secondary = Color(0xFF54634A),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD7E8C9),
    onSecondaryContainer = Color(0xFF121F0B),
    tertiary = Color(0xFF9C2E43),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFD9DE),
    onTertiaryContainer = Color(0xFF3B0615),
    background = Color(0xFFF6FAF0),
    onBackground = Color(0xFF181D14),
    surface = Color(0xFFF6FAF0),
    onSurface = Color(0xFF181D14),
    surfaceVariant = Color(0xFFDFE5D6),
    onSurfaceVariant = Color(0xFF43493E),
    surfaceTint = Color(0xFF316610),
    inverseSurface = Color(0xFF2D3228),
    inverseOnSurface = Color(0xFFEEF2E7),
    surfaceDim = Color(0xFFD6DBC9),
    surfaceBright = Color(0xFFF6FAF0),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF0F4EA),
    surfaceContainer = Color(0xFFEAEFE4),
    surfaceContainerHigh = Color(0xFFE4E9DD),
    surfaceContainerHighest = Color(0xFFDEE3D7),
    outline = Color(0xFF73796C),
    outlineVariant = Color(0xFFC3C9BA),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    scrim = Color.Black,
)

private val BotanicalDark = darkColorScheme(
    primary = Color(0xFFA2D57C),
    onPrimary = Color(0xFF1B3700),
    primaryContainer = Color(0xFF254E08),
    onPrimaryContainer = Color(0xFFBDF296),
    inversePrimary = Color(0xFF316610),
    secondary = Color(0xFFBBCCAE),
    onSecondary = Color(0xFF26351E),
    secondaryContainer = Color(0xFF3C4B33),
    onSecondaryContainer = Color(0xFFD7E8C9),
    tertiary = Color(0xFFFFB2BE),
    onTertiary = Color(0xFF5D1122),
    tertiaryContainer = Color(0xFF7C1F31),
    onTertiaryContainer = Color(0xFFFFD9DE),
    background = Color(0xFF10150D),
    onBackground = Color(0xFFE1E5DA),
    surface = Color(0xFF10150D),
    onSurface = Color(0xFFE1E5DA),
    surfaceVariant = Color(0xFF43493E),
    onSurfaceVariant = Color(0xFFC3C9BA),
    surfaceTint = Color(0xFFA2D57C),
    inverseSurface = Color(0xFFE1E5DA),
    inverseOnSurface = Color(0xFF2D3228),
    surfaceDim = Color(0xFF10150D),
    surfaceBright = Color(0xFF353B31),
    surfaceContainerLowest = Color(0xFF0A0F08),
    surfaceContainerLow = Color(0xFF171D13),
    surfaceContainer = Color(0xFF1C2218),
    surfaceContainerHigh = Color(0xFF262D22),
    surfaceContainerHighest = Color(0xFF31382C),
    outline = Color(0xFF8D9385),
    outlineVariant = Color(0xFF43493E),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    scrim = Color.Black,
)

// ---------------------------------------------------------------- Berry

private val BerryLight = lightColorScheme(
    primary = Color(0xFF9A1850),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFD8E6),
    onPrimaryContainer = Color(0xFF3B001D),
    inversePrimary = Color(0xFFFFB0CE),
    secondary = Color(0xFF725560),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFED8E5),
    onSecondaryContainer = Color(0xFF29141C),
    tertiary = Color(0xFF7D5800),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDEA0),
    onTertiaryContainer = Color(0xFF271900),
    background = Color(0xFFFFF7F9),
    onBackground = Color(0xFF21181C),
    surface = Color(0xFFFFF7F9),
    onSurface = Color(0xFF21181C),
    surfaceVariant = Color(0xFFF0DCE4),
    onSurfaceVariant = Color(0xFF514349),
    surfaceTint = Color(0xFF9A1850),
    inverseSurface = Color(0xFF362C30),
    inverseOnSurface = Color(0xFFFCEDF2),
    surfaceDim = Color(0xFFE5D5DC),
    surfaceBright = Color(0xFFFFF7F9),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFBF1F5),
    surfaceContainer = Color(0xFFF5EBF0),
    surfaceContainerHigh = Color(0xFFEFE4EA),
    surfaceContainerHighest = Color(0xFFE9DFE4),
    outline = Color(0xFF837279),
    outlineVariant = Color(0xFFD4C0C8),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    scrim = Color.Black,
)

private val BerryDark = darkColorScheme(
    primary = Color(0xFFFFB0CE),
    onPrimary = Color(0xFF5F002B),
    primaryContainer = Color(0xFF7C0B3C),
    onPrimaryContainer = Color(0xFFFFD8E6),
    inversePrimary = Color(0xFF9A1850),
    secondary = Color(0xFFE1BBC8),
    onSecondary = Color(0xFF402832),
    secondaryContainer = Color(0xFF593D48),
    onSecondaryContainer = Color(0xFFFED8E5),
    tertiary = Color(0xFFF5C04F),
    onTertiary = Color(0xFF422C00),
    tertiaryContainer = Color(0xFF5F4100),
    onTertiaryContainer = Color(0xFFFFDEA0),
    background = Color(0xFF171014),
    onBackground = Color(0xFFEEE0E5),
    surface = Color(0xFF171014),
    onSurface = Color(0xFFEEE0E5),
    surfaceVariant = Color(0xFF514349),
    onSurfaceVariant = Color(0xFFD4C0C8),
    surfaceTint = Color(0xFFFFB0CE),
    inverseSurface = Color(0xFFEEE0E5),
    inverseOnSurface = Color(0xFF362C30),
    surfaceDim = Color(0xFF171014),
    surfaceBright = Color(0xFF3E353A),
    surfaceContainerLowest = Color(0xFF110B0E),
    surfaceContainerLow = Color(0xFF20181C),
    surfaceContainer = Color(0xFF261D22),
    surfaceContainerHigh = Color(0xFF30272C),
    surfaceContainerHighest = Color(0xFF3B3136),
    outline = Color(0xFF9C8B92),
    outlineVariant = Color(0xFF514349),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    scrim = Color.Black,
)

// ---------------------------------------------------------------- Ochre

private val OchreLight = lightColorScheme(
    primary = Color(0xFF9B4600),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDCC4),
    onPrimaryContainer = Color(0xFF331200),
    inversePrimary = Color(0xFFFFB786),
    secondary = Color(0xFF745848),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFDCC9),
    onSecondaryContainer = Color(0xFF2A160B),
    tertiary = Color(0xFF28588A),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFD2E4FF),
    onTertiaryContainer = Color(0xFF001C37),
    background = Color(0xFFFFF8F4),
    onBackground = Color(0xFF221914),
    surface = Color(0xFFFFF8F4),
    onSurface = Color(0xFF221914),
    surfaceVariant = Color(0xFFF3DDD0),
    onSurfaceVariant = Color(0xFF524339),
    surfaceTint = Color(0xFF9B4600),
    inverseSurface = Color(0xFF372E28),
    inverseOnSurface = Color(0xFFFCEEE6),
    surfaceDim = Color(0xFFE7D7CE),
    surfaceBright = Color(0xFFFFF8F4),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFDF1EA),
    surfaceContainer = Color(0xFFF7ECE5),
    surfaceContainerHigh = Color(0xFFF1E6DF),
    surfaceContainerHighest = Color(0xFFEBE0D9),
    outline = Color(0xFF847367),
    outlineVariant = Color(0xFFD6C2B5),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    scrim = Color.Black,
)

private val OchreDark = darkColorScheme(
    primary = Color(0xFFFFB786),
    onPrimary = Color(0xFF542200),
    primaryContainer = Color(0xFF763300),
    onPrimaryContainer = Color(0xFFFFDCC4),
    inversePrimary = Color(0xFF9B4600),
    secondary = Color(0xFFE4BFA9),
    onSecondary = Color(0xFF422A1C),
    secondaryContainer = Color(0xFF5B4031),
    onSecondaryContainer = Color(0xFFFFDCC9),
    tertiary = Color(0xFFA0C9FF),
    onTertiary = Color(0xFF00325B),
    tertiaryContainer = Color(0xFF064170),
    onTertiaryContainer = Color(0xFFD2E4FF),
    background = Color(0xFF17110D),
    onBackground = Color(0xFFF0DFD6),
    surface = Color(0xFF17110D),
    onSurface = Color(0xFFF0DFD6),
    surfaceVariant = Color(0xFF524339),
    onSurfaceVariant = Color(0xFFD6C2B5),
    surfaceTint = Color(0xFFFFB786),
    inverseSurface = Color(0xFFF0DFD6),
    inverseOnSurface = Color(0xFF372E28),
    surfaceDim = Color(0xFF17110D),
    surfaceBright = Color(0xFF3F3630),
    surfaceContainerLowest = Color(0xFF120C08),
    surfaceContainerLow = Color(0xFF201914),
    surfaceContainer = Color(0xFF251E19),
    surfaceContainerHigh = Color(0xFF302822),
    surfaceContainerHighest = Color(0xFF3B332C),
    outline = Color(0xFF9E8C7F),
    outlineVariant = Color(0xFF524339),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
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
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.8).sp,
    ),
    displayMedium = BaseTypography.displayMedium.copy(
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.6).sp,
    ),
    displaySmall = BaseTypography.displaySmall.copy(
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.45).sp,
    ),
    headlineLarge = BaseTypography.headlineLarge.copy(
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.4).sp,
    ),
    headlineMedium = BaseTypography.headlineMedium.copy(
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.3).sp,
    ),
    headlineSmall = BaseTypography.headlineSmall.copy(
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.25).sp,
    ),
    titleLarge = BaseTypography.titleLarge.copy(
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.2).sp,
    ),
    titleMedium = BaseTypography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    titleSmall = BaseTypography.titleSmall.copy(
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.05.sp,
    ),
    labelLarge = BaseTypography.labelLarge.copy(
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.1.sp,
    ),
    labelMedium = BaseTypography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
    labelSmall = BaseTypography.labelSmall.copy(fontWeight = FontWeight.Medium),
)

private fun ColorScheme.toAmoled(): ColorScheme = copy(
    background = Color.Black,
    surface = Color.Black,
    surfaceDim = Color.Black,
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF0A0C12),
    surfaceContainer = Color(0xFF10131C),
    surfaceContainerHigh = Color(0xFF171B26),
    surfaceContainerHighest = Color(0xFF1F2432),
    surfaceBright = Color(0xFF272D3D),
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

    MaterialTheme(
        colorScheme = colorScheme,
        typography = TbdTypography,
        shapes = TbdShapes,
        content = content,
    )
}
