package io.github.dwmrhnz.alight

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.dwmrhnz.alight.data.model.Station
import io.github.dwmrhnz.alight.data.model.UserSettings
import io.github.dwmrhnz.alight.service.GeofenceTrackingService
import io.github.dwmrhnz.alight.ui.home.HomeScreen
import io.github.dwmrhnz.alight.ui.home.HomeViewModel
import io.github.dwmrhnz.alight.ui.permissions.createAppDetailsIntent
import io.github.dwmrhnz.alight.ui.permissions.createBatteryOptimizationIntent
import io.github.dwmrhnz.alight.ui.permissions.findActivity
import io.github.dwmrhnz.alight.ui.permissions.readSystemPermissionState
import io.github.dwmrhnz.alight.ui.permissions.startActivitySafely
import io.github.dwmrhnz.alight.ui.settings.SettingsScreen
import io.github.dwmrhnz.alight.ui.settings.SettingsViewModel
import io.github.dwmrhnz.alight.ui.theme.AlightTheme
import io.github.dwmrhnz.alight.ui.tracking.TrackingScreen
import io.github.dwmrhnz.alight.ui.tracking.TrackingViewModel
import kotlinx.coroutines.launch

enum class AlightScreen { Home, Settings, Tracking }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
        )
        val container = (application as AlightApp).container
        setContent {
            AlightTheme {
                AlightAppRoot(container)
            }
        }
    }
}

private fun hasLocationPermission(context: Context): Boolean {
    val fine = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION,
    ) == PackageManager.PERMISSION_GRANTED
    val coarse = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_COARSE_LOCATION,
    ) == PackageManager.PERMISSION_GRANTED
    return fine || coarse
}

@Composable
fun AlightAppRoot(container: AppContainer) {
    val context = LocalContext.current
    var screen by rememberSaveable {
        mutableStateOf(
            if (GeofenceTrackingService.trackingState.value.isTracking) {
                AlightScreen.Tracking
            } else {
                AlightScreen.Home
            },
        )
    }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val homeViewModel: HomeViewModel = viewModel(
        factory = HomeViewModel.factory(container.stationRepository, container.settingsRepository),
    )
    val settingsViewModel: SettingsViewModel = viewModel(
        factory = SettingsViewModel.factory(container.settingsRepository),
    )
    val trackingViewModel: TrackingViewModel = viewModel(
        factory = TrackingViewModel.factory(context),
    )
    val homeState by homeViewModel.uiState.collectAsStateWithLifecycle()
    val settingsState by settingsViewModel.uiState.collectAsStateWithLifecycle()
    val trackingState by trackingViewModel.uiState.collectAsStateWithLifecycle()
    val userSettings by container.settingsRepository.settingsFlow.collectAsStateWithLifecycle(
        initialValue = UserSettings(),
    )

    var permissionState by remember { mutableStateOf(readSystemPermissionState(context)) }
    val refreshPermissions = { permissionState = readSystemPermissionState(context) }
    var pendingStation by remember { mutableStateOf<Station?>(null) }
    var wasTracking by remember { mutableStateOf(trackingState.isTracking) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        refreshPermissions()
        if (GeofenceTrackingService.trackingState.value.isTracking && screen != AlightScreen.Tracking) {
            screen = AlightScreen.Tracking
        }
    }

    LaunchedEffect(trackingState.isTracking) {
        if (trackingState.isTracking) {
            wasTracking = true
        } else if (wasTracking && screen == AlightScreen.Tracking) {
            wasTracking = false
            screen = AlightScreen.Home
        }
    }

    fun openAppDetails() = startActivitySafely(context, createAppDetailsIntent(context))

    fun promptOpenSettings(message: String) {
        scope.launch {
            val result = snackbarHostState.showSnackbar(message, actionLabel = "Open Settings")
            if (result == SnackbarResult.ActionPerformed) openAppDetails()
        }
    }

    fun isPermanentlyDenied(permission: String): Boolean {
        val activity = context.findActivity() ?: return false
        return !ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)
    }

    fun startStationTracking(station: Station) {
        GeofenceTrackingService.startTracking(context, station, userSettings)
        screen = AlightScreen.Tracking
    }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        refreshPermissions()
        val stationToStart = pendingStation
        pendingStation = null

        if (stationToStart != null) {
            if (hasLocationPermission(context)) {
                startStationTracking(stationToStart)
            } else if (isPermanentlyDenied(Manifest.permission.ACCESS_FINE_LOCATION)) {
                promptOpenSettings("Location permission is required to start tracking.")
            } else {
                scope.launch {
                    snackbarHostState.showSnackbar("Location permission is required to start tracking.")
                }
            }
        } else if (!readSystemPermissionState(context).isLocationGranted &&
            isPermanentlyDenied(Manifest.permission.ACCESS_FINE_LOCATION)
        ) {
            promptOpenSettings("Location permission is blocked. Enable it in App info.")
        }
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        refreshPermissions()
        if (!granted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            isPermanentlyDenied(Manifest.permission.POST_NOTIFICATIONS)
        ) {
            promptOpenSettings("Notification permission is blocked. Enable it in App info.")
        }
    }

    val onStationClick: (Station) -> Unit = { station ->
        if (hasLocationPermission(context)) {
            startStationTracking(station)
        } else {
            pendingStation = station
            locationLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                ),
            )
        }
    }

    val onLocationClick = {
        if (permissionState.isLocationGranted) {
            openAppDetails()
        } else {
            pendingStation = null
            locationLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                ),
            )
        }
    }

    val onNotificationClick = {
        when {
            permissionState.isNotificationGranted -> openAppDetails()
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ->
                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            else -> openAppDetails()
        }
    }

    val onBatteryClick = {
        if (permissionState.isBatteryUnrestricted) {
            openAppDetails()
        } else {
            startActivitySafely(context, createBatteryOptimizationIntent(context))
        }
    }

    BackHandler(enabled = screen == AlightScreen.Settings) { screen = AlightScreen.Home }
    BackHandler(enabled = screen == AlightScreen.Tracking) {
        context.findActivity()?.moveTaskToBack(true)
    }

    when (screen) {
        AlightScreen.Home -> HomeScreen(
            uiState = homeState,
            snackbarHostState = snackbarHostState,
            onSearchQueryChange = homeViewModel::onSearchQueryChange,
            onLineSelected = homeViewModel::onLineSelected,
            onToggleFavorite = homeViewModel::onToggleFavorite,
            onStationClick = onStationClick,
            onSettingsClick = { screen = AlightScreen.Settings },
            showBatteryBanner = !permissionState.isBatteryUnrestricted,
            onBatteryBannerClick = onBatteryClick,
            activeTrackingLabel = if (trackingState.isTracking) {
                "${trackingState.stationCode.orEmpty()} - ${trackingState.stationName.orEmpty()}"
            } else {
                null
            },
            onTrackingBarClick = { screen = AlightScreen.Tracking },
        )

        AlightScreen.Settings -> SettingsScreen(
            uiState = settingsState,
            snackbarHostState = snackbarHostState,
            onBackClick = { screen = AlightScreen.Home },
            onStage1RadiusChange = settingsViewModel::onStage1RadiusChange,
            onStage2RadiusChange = settingsViewModel::onStage2RadiusChange,
            isLocationGranted = permissionState.isLocationGranted,
            onRequestLocationClick = onLocationClick,
            isNotificationGranted = permissionState.isNotificationGranted,
            onRequestNotificationClick = onNotificationClick,
            isBatteryUnrestricted = permissionState.isBatteryUnrestricted,
            onRequestBatteryClick = onBatteryClick,
        )

        AlightScreen.Tracking -> TrackingScreen(
            state = trackingState,
            onStopTracking = trackingViewModel::onStopTracking,
            onMuteAlert = trackingViewModel::onMuteAlert,
            onTestVibration = trackingViewModel::onTestVibration,
        )
    }
}
