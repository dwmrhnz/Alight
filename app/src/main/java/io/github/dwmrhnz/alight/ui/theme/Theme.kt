package io.github.dwmrhnz.alight.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class AlightExtendedColors(
    val warningAccent: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val warningBorder: Color,
)

private val DefaultExtendedColors = AlightExtendedColors(
    warningAccent = WarningAccent,
    warningContainer = WarningContainer,
    onWarningContainer = OnWarningContainer,
    warningBorder = WarningBorder,
)

val LocalAlightColors = staticCompositionLocalOf { DefaultExtendedColors }

object AlightSpacing {
    val gutterXs = 4.dp
    val gutterSm = 8.dp
    val gutterMd = 12.dp
    val gutterLg = 16.dp
    val gutterXl = 24.dp
    val section = 20.dp
    val pageMargin = 16.dp
}

/** Dynamic Color is intentionally never used, to keep the OLED identity. */
@Composable
fun AlightTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) AlightDarkColorScheme else AlightLightColorScheme,
        typography = AlightTypography,
        shapes = AlightShapes,
    ) {
        CompositionLocalProvider(LocalAlightColors provides DefaultExtendedColors) {
            content()
        }
    }
}

object AlightTheme {
    val extendedColors: AlightExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalAlightColors.current
}
