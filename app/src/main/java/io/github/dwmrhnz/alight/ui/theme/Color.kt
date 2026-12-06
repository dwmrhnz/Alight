package io.github.dwmrhnz.alight.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Dark (OLED) palette
internal val DarkPrimary = Color(0xFF8ED5FF)
internal val DarkOnPrimary = Color(0xFF00354A)
internal val DarkPrimaryContainer = Color(0xFF004C69)
internal val DarkOnPrimaryContainer = Color(0xFFC4E7FF)
internal val DarkSecondary = Color(0xFFA4CCE6)
internal val DarkOnSecondary = Color(0xFF023449)
internal val DarkSecondaryContainer = Color(0xFF214B61)
internal val DarkOnSecondaryContainer = Color(0xFFC4E7FF)
internal val DarkTertiary = Color(0xFFFFC176)
internal val DarkOnTertiary = Color(0xFF472A00)
internal val DarkTertiaryContainer = Color(0xFF653E00)
internal val DarkOnTertiaryContainer = Color(0xFFFFDDB8)
internal val DarkError = Color(0xFFFFB4AB)
internal val DarkOnError = Color(0xFF690005)
internal val DarkErrorContainer = Color(0xFF93000A)
internal val DarkOnErrorContainer = Color(0xFFFFDAD6)
internal val DarkBackground = Color(0xFF080B0E)
internal val DarkOnBackground = Color(0xFFE6EBF0)
internal val DarkSurface = Color(0xFF080B0E)
internal val DarkSurfaceDim = Color(0xFF050709)
internal val DarkSurfaceBright = Color(0xFF252B2E)
internal val DarkSurfaceContainerLowest = Color(0xFF050709)
internal val DarkSurfaceContainerLow = Color(0xFF101418)
internal val DarkSurfaceContainer = Color(0xFF161B20)
internal val DarkSurfaceContainerHigh = Color(0xFF1E242A)
internal val DarkSurfaceContainerHighest = Color(0xFF282F36)
internal val DarkOnSurface = Color(0xFFE6EBF0)
internal val DarkSurfaceVariant = Color(0xFF282F36)
internal val DarkOnSurfaceVariant = Color(0xFFB4BEC6)
internal val DarkOutline = Color(0xFF7E8890)
internal val DarkOutlineVariant = Color(0xFF2C333A)
internal val DarkInverseSurface = Color(0xFFE6EBF0)
internal val DarkInverseOnSurface = Color(0xFF171C20)
internal val DarkInversePrimary = Color(0xFF00668A)

// Light palette
internal val LightPrimary = Color(0xFF00668A)
internal val LightOnPrimary = Color(0xFFFFFFFF)
internal val LightPrimaryContainer = Color(0xFF38BDF8)
internal val LightOnPrimaryContainer = Color(0xFF004965)
internal val LightSecondary = Color(0xFF3B6379)
internal val LightOnSecondary = Color(0xFFFFFFFF)
internal val LightSecondaryContainer = Color(0xFFBDE5FF)
internal val LightOnSecondaryContainer = Color(0xFF40677E)
internal val LightTertiary = Color(0xFF855300)
internal val LightOnTertiary = Color(0xFFFFFFFF)
internal val LightTertiaryContainer = Color(0xFFF1A02B)
internal val LightOnTertiaryContainer = Color(0xFF613B00)
internal val LightError = Color(0xFFBA1A1A)
internal val LightOnError = Color(0xFFFFFFFF)
internal val LightErrorContainer = Color(0xFFFFDAD6)
internal val LightOnErrorContainer = Color(0xFF93000A)
internal val LightBackground = Color(0xFFF5FAFF)
internal val LightOnBackground = Color(0xFF171C20)
internal val LightSurface = Color(0xFFF5FAFF)
internal val LightSurfaceDim = Color(0xFFD6DBDF)
internal val LightSurfaceBright = Color(0xFFF5FAFF)
internal val LightSurfaceContainerLowest = Color(0xFFFFFFFF)
internal val LightSurfaceContainerLow = Color(0xFFEFF4F9)
internal val LightSurfaceContainer = Color(0xFFEAEEF3)
internal val LightSurfaceContainerHigh = Color(0xFFE4E9EE)
internal val LightSurfaceContainerHighest = Color(0xFFDEE3E8)
internal val LightOnSurface = Color(0xFF171C20)
internal val LightSurfaceVariant = Color(0xFFD9E4ED)
internal val LightOnSurfaceVariant = Color(0xFF3E484F)
internal val LightOutline = Color(0xFF6E7980)
internal val LightOutlineVariant = Color(0xFFBDC8D1)
internal val LightInverseSurface = Color(0xFF2C3135)
internal val LightInverseOnSurface = Color(0xFFEDF1F6)
internal val LightInversePrimary = Color(0xFF7BD0FF)

// Semantic warning (battery optimization etc.), constant across modes
val WarningAccent = Color(0xFFFFB960)
val WarningContainer = Color(0xFF2A1A04)
val OnWarningContainer = Color(0xFFFFDDB8)
val WarningBorder = Color(0xFF653E00)

internal val AlightDarkColorScheme: ColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    inverseSurface = DarkInverseSurface,
    inverseOnSurface = DarkInverseOnSurface,
    inversePrimary = DarkInversePrimary,
    surfaceDim = DarkSurfaceDim,
    surfaceBright = DarkSurfaceBright,
    surfaceContainerLowest = DarkSurfaceContainerLowest,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceContainerHighest,
)

internal val AlightLightColorScheme: ColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    error = LightError,
    onError = LightOnError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    inverseSurface = LightInverseSurface,
    inverseOnSurface = LightInverseOnSurface,
    inversePrimary = LightInversePrimary,
    surfaceDim = LightSurfaceDim,
    surfaceBright = LightSurfaceBright,
    surfaceContainerLowest = LightSurfaceContainerLowest,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = LightSurfaceContainerHighest,
)

/** Parses `#RRGGBB` / `#AARRGGBB`; returns [fallback] instead of throwing on bad input. */
fun parseHexColor(hex: String, fallback: Color): Color {
    val trimmed = hex.trim()
    if (!trimmed.startsWith("#")) return fallback
    return try {
        Color(android.graphics.Color.parseColor(trimmed))
    } catch (_: IllegalArgumentException) {
        fallback
    }
}
