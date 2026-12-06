package io.github.dwmrhnz.alight.ui.tracking

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BluetoothAudio
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.dwmrhnz.alight.audio.AudioOutputRoute
import io.github.dwmrhnz.alight.audio.AudioOutputStatus
import io.github.dwmrhnz.alight.domain.AlertStage
import io.github.dwmrhnz.alight.service.TrackingState
import io.github.dwmrhnz.alight.ui.components.StationCodeBadge
import io.github.dwmrhnz.alight.ui.components.WarningBanner
import io.github.dwmrhnz.alight.ui.permissions.startActivitySafely
import io.github.dwmrhnz.alight.ui.settings.formatRadius
import io.github.dwmrhnz.alight.ui.theme.AlightSpacing
import io.github.dwmrhnz.alight.ui.theme.AlightTheme
import io.github.dwmrhnz.alight.ui.theme.MonoCodeTextStyle
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun TrackingScreen(
    state: TrackingState,
    onStopTracking: () -> Unit,
    onMuteAlert: () -> Unit,
    onTestAlert: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = AlightSpacing.pageMargin),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(AlightSpacing.section),
            ) {
                Spacer(Modifier.height(AlightSpacing.gutterLg))
                StationHeader(state)
                StageStatus(state)
                if (!state.isLocationProviderEnabled) {
                    WarningBanner(
                        text = "Location is turned off",
                        subtext = "Turn on GPS so Alight can track your position",
                        onClick = {
                            startActivitySafely(context, Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
                        },
                    )
                }
                DistancePanel(state)
                SignalPanel(state)
                AudioRoutePanel(state.audioOutputStatus)
            }

            Column(
                modifier = Modifier.padding(vertical = AlightSpacing.gutterLg),
                verticalArrangement = Arrangement.spacedBy(AlightSpacing.gutterMd),
            ) {
                if (state.isAlertActive) {
                    Button(
                        onClick = onMuteAlert,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AlightTheme.extendedColors.warningAccent,
                            contentColor = AlightTheme.extendedColors.warningContainer,
                        ),
                    ) {
                        Text("Mute / Dismiss Alert", style = MaterialTheme.typography.titleMedium)
                    }
                } else {
                    OutlinedButton(
                        onClick = onTestAlert,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    ) {
                        Text(
                            text = AudioOutputUiFormatter.testButtonLabel(state.audioOutputStatus),
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                }
                Button(
                    onClick = onStopTracking,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    ),
                ) {
                    Text("Stop Tracking", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

/** Kept so existing callers passing [onTestVibration] keep compiling without modifying MainActivity. */
@Composable
fun TrackingScreen(
    state: TrackingState,
    onStopTracking: () -> Unit,
    onMuteAlert: () -> Unit,
    modifier: Modifier = Modifier,
    onTestVibration: () -> Unit,
) {
    TrackingScreen(
        state = state,
        onStopTracking = onStopTracking,
        onMuteAlert = onMuteAlert,
        onTestAlert = onTestVibration,
        modifier = modifier,
    )
}

@Composable
private fun StationHeader(state: TrackingState) {
    Column(verticalArrangement = Arrangement.spacedBy(AlightSpacing.gutterSm)) {
        Text(
            text = "Destination",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            StationCodeBadge(state.stationCode.orEmpty())
            Spacer(Modifier.width(AlightSpacing.gutterMd))
            Text(
                text = state.stationName.orEmpty(),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun StageStatus(state: TrackingState) {
    val scheme = MaterialTheme.colorScheme
    val warning = AlightTheme.extendedColors
    val (label, accent) = when (state.alertStage) {
        AlertStage.TRACKING -> "Tracking Active" to scheme.primary
        AlertStage.STAGE_1_EARLY_WARNING -> "Early Warning \u2014 Prepare to Alight" to warning.warningAccent
        AlertStage.STAGE_2_FINAL_ALARM -> "Final Alarm \u2014 Arriving Soon!" to scheme.error
        AlertStage.IDLE -> "Starting\u2026" to scheme.onSurfaceVariant
    }
    val showMuted = state.isMuted &&
        (state.alertStage == AlertStage.STAGE_1_EARLY_WARNING ||
            state.alertStage == AlertStage.STAGE_2_FINAL_ALARM)

    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            shape = CircleShape,
            color = accent.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, accent),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = accent,
                modifier = Modifier.padding(horizontal = AlightSpacing.gutterLg, vertical = AlightSpacing.gutterSm),
            )
        }
        if (showMuted) {
            Spacer(Modifier.width(AlightSpacing.gutterSm))
            Surface(
                shape = CircleShape,
                color = scheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, scheme.outlineVariant),
            ) {
                Text(
                    text = "Muted",
                    style = MaterialTheme.typography.labelMedium,
                    color = scheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = AlightSpacing.gutterMd, vertical = AlightSpacing.gutterXs),
                )
            }
        }
    }
}

@Composable
private fun DistancePanel(state: TrackingState) {
    val distance = state.distanceMeters
    val text = when {
        distance == null || !distance.isFinite() -> "-- m"
        distance >= 1_000.0 -> String.format(Locale.US, "%.2f km", distance / 1_000.0)
        else -> "${distance.roundToInt()} m"
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AlightSpacing.gutterXl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AlightSpacing.gutterSm),
        ) {
            Text(
                text = text,
                style = MonoCodeTextStyle.copy(fontSize = 52.sp, lineHeight = 60.sp, letterSpacing = 0.sp),
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
            Text(
                text = if (distance == null) "Acquiring GPS signal..." else "remaining",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "Stage 1: ${formatRadius(state.stage1RadiusMeters)} \u2022 Stage 2: ${formatRadius(state.stage2RadiusMeters)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SignalPanel(state: TrackingState) {
    val accuracy = state.accuracyMeters?.let { "\u00b1${it.roundToInt()} m" } ?: "--"
    val provider = when (state.provider) {
        "gps" -> "GPS"
        "network" -> "Network"
        null -> "--"
        else -> state.provider
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AlightSpacing.gutterLg),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            SignalItem("Accuracy", accuracy)
            SignalItem("Provider", provider)
            SignalItem("Polling", state.pollingTier.name)
        }
    }
}

@Composable
private fun SignalItem(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(AlightSpacing.gutterXs)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MonoCodeTextStyle,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun AudioRoutePanel(status: AudioOutputStatus) {
    val scheme = MaterialTheme.colorScheme
    val warning = AlightTheme.extendedColors
    val isPrivate = status.isPrivateOutputConnected

    val containerColor = if (isPrivate) scheme.surfaceContainer else warning.warningContainer
    val borderColor = if (isPrivate) scheme.primary.copy(alpha = 0.5f) else warning.warningBorder
    val iconTint = if (isPrivate) scheme.primary else warning.warningAccent
    val titleColor = if (isPrivate) scheme.primary else warning.onWarningContainer
    val subtitleColor = if (isPrivate) scheme.onSurfaceVariant else warning.onWarningContainer
    val subtitle = if (isPrivate) {
        "Private audio and vibration active"
    } else {
        "Speaker muted to prevent leaks"
    }
    val icon = when (status.route) {
        AudioOutputRoute.USB_DAC -> Icons.Rounded.Usb
        AudioOutputRoute.WIRED_HEADSET -> Icons.Rounded.Headphones
        AudioOutputRoute.BLUETOOTH -> Icons.Rounded.BluetoothAudio
        AudioOutputRoute.NONE -> Icons.Rounded.Vibration
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
        shape = MaterialTheme.shapes.large,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(horizontal = AlightSpacing.gutterLg, vertical = AlightSpacing.gutterMd),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(AlightSpacing.gutterMd))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(AlightSpacing.gutterXs),
            ) {
                Text(
                    text = AudioOutputUiFormatter.formatStatusLabel(status),
                    style = MaterialTheme.typography.titleSmall,
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = subtitleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
