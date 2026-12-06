package io.github.dwmrhnz.alight.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.dwmrhnz.alight.ui.theme.AlightSpacing
import io.github.dwmrhnz.alight.ui.theme.AlightTheme
import io.github.dwmrhnz.alight.ui.theme.MonoCodeTextStyle
import java.util.Locale
import kotlin.math.roundToInt

private const val LOCATION_LABEL = "Precise \u2022 While using the app"

internal fun formatRadius(meters: Int): String =
    if (meters >= 1000) String.format(Locale.US, "%.1f km", meters / 1000f) else "$meters m"

@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    snackbarHostState: SnackbarHostState,
    onBackClick: () -> Unit,
    onStage1RadiusChange: (Int) -> Unit,
    onStage2RadiusChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    isLocationGranted: Boolean = false,
    onRequestLocationClick: () -> Unit = {},
    isNotificationGranted: Boolean = false,
    onRequestNotificationClick: () -> Unit = {},
    isBatteryUnrestricted: Boolean = false,
    onRequestBatteryClick: () -> Unit = {},
) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(bottom = AlightSpacing.gutterXl),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = AlightSpacing.gutterSm, end = AlightSpacing.pageMargin)
                    .heightIn(min = 56.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBackClick, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Spacer(Modifier.width(AlightSpacing.gutterSm))
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            Column(
                modifier = Modifier.padding(horizontal = AlightSpacing.pageMargin),
                verticalArrangement = Arrangement.spacedBy(AlightSpacing.section),
            ) {
                SectionCard(title = "Alert radius") {
                    RadiusSlider(
                        title = "Stage 1 \u00b7 Early warning",
                        valueMeters = uiState.stage1RadiusMeters,
                        min = SettingsViewModel.STAGE1_MIN,
                        max = SettingsViewModel.STAGE1_MAX,
                        onCommit = onStage1RadiusChange,
                    )
                    RadiusSlider(
                        title = "Stage 2 \u00b7 Final wake-up alarm",
                        valueMeters = uiState.stage2RadiusMeters,
                        min = SettingsViewModel.STAGE2_MIN,
                        max = SettingsViewModel.STAGE2_MAX,
                        onCommit = onStage2RadiusChange,
                    )
                    if (uiState.autoAdjustedNote != null) {
                        Text(
                            text = uiState.autoAdjustedNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = AlightTheme.extendedColors.warningAccent,
                            modifier = Modifier.padding(horizontal = AlightSpacing.gutterLg)
                                .padding(bottom = AlightSpacing.gutterMd),
                        )
                    }
                }

                SectionCard(title = "System & permissions") {
                    PermissionRow(
                        title = "Location",
                        label = LOCATION_LABEL,
                        statusText = if (isLocationGranted) "Granted" else "Required",
                        ok = isLocationGranted,
                        onClick = onRequestLocationClick,
                    )
                    PermissionRow(
                        title = "Notifications",
                        label = "Foreground service & alert notifications",
                        statusText = if (isNotificationGranted) "Granted" else "Required",
                        ok = isNotificationGranted,
                        onClick = onRequestNotificationClick,
                    )
                    PermissionRow(
                        title = "Battery optimization",
                        label = "One UI Unrestricted background access",
                        statusText = if (isBatteryUnrestricted) "Unrestricted" else "Optimized",
                        ok = isBatteryUnrestricted,
                        onClick = onRequestBatteryClick,
                    )
                }

                SectionCard(title = "About") {
                    Column(
                        modifier = Modifier.padding(AlightSpacing.gutterLg),
                        verticalArrangement = Arrangement.spacedBy(AlightSpacing.gutterXs),
                    ) {
                        Text(
                            text = "Alight v1.0",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "100% Offline \u2022 GNU GPL-3.0",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(AlightSpacing.gutterSm)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column { content() }
        }
    }
}

@Composable
private fun RadiusSlider(
    title: String,
    valueMeters: Int,
    min: Int,
    max: Int,
    onCommit: (Int) -> Unit,
) {
    var dragging by remember(valueMeters) { mutableFloatStateOf(valueMeters.toFloat()) }
    val steps = (max - min) / 100 - 1
    Column(modifier = Modifier.padding(horizontal = AlightSpacing.gutterLg, vertical = AlightSpacing.gutterSm)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = formatRadius(dragging.roundToInt()),
                style = MonoCodeTextStyle,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Slider(
            value = dragging,
            onValueChange = { dragging = it },
            onValueChangeFinished = { onCommit(dragging.roundToInt()) },
            valueRange = min.toFloat()..max.toFloat(),
            steps = steps,
            modifier = Modifier.heightIn(min = 48.dp),
        )
    }
}

@Composable
private fun PermissionRow(
    title: String,
    label: String,
    statusText: String,
    ok: Boolean,
    onClick: () -> Unit,
) {
    Surface(onClick = onClick, color = MaterialTheme.colorScheme.surfaceContainer) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(horizontal = AlightSpacing.gutterLg, vertical = AlightSpacing.gutterMd),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(AlightSpacing.gutterMd))
            StatusBadge(text = statusText, ok = ok)
        }
    }
}

@Composable
private fun StatusBadge(text: String, ok: Boolean) {
    val warn = AlightTheme.extendedColors
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = CircleShape,
        color = if (ok) scheme.primaryContainer else warn.warningContainer,
        border = BorderStroke(1.dp, if (ok) scheme.primary else warn.warningBorder),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = if (ok) scheme.onPrimaryContainer else warn.onWarningContainer,
            modifier = Modifier.padding(horizontal = AlightSpacing.gutterMd, vertical = AlightSpacing.gutterXs),
        )
    }
}
