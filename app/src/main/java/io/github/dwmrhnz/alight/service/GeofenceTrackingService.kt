package io.github.dwmrhnz.alight.service

import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import io.github.dwmrhnz.alight.audio.AlertToneGenerator
import io.github.dwmrhnz.alight.audio.AlertToneProfile
import io.github.dwmrhnz.alight.audio.SmartAudioController
import io.github.dwmrhnz.alight.data.model.Station
import io.github.dwmrhnz.alight.data.model.UserSettings
import io.github.dwmrhnz.alight.domain.AlertStage
import io.github.dwmrhnz.alight.domain.AlertStageEvaluator
import io.github.dwmrhnz.alight.domain.DistanceCalculator
import io.github.dwmrhnz.alight.domain.PollingPolicy
import io.github.dwmrhnz.alight.domain.PollingTier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GeofenceTrackingService : Service() {

    private lateinit var locationTracker: LocationTracker
    private lateinit var notificationHelper: NotificationHelper
    private lateinit var notificationManager: NotificationManager
    private lateinit var smartAudioController: SmartAudioController

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var idleStopJob: Job? = null

    private var evaluator: AlertStageEvaluator? = null
    private var targetLat: Double = Double.NaN
    private var targetLon: Double = Double.NaN
    private var currentStage1RadiusMeters: Int = 0

    override fun onCreate() {
        super.onCreate()
        locationTracker = LocationTracker(this)
        notificationHelper = NotificationHelper(this)
        notificationManager = getSystemService(NotificationManager::class.java)
        smartAudioController = SmartAudioController(this, serviceScope)
        smartAudioController.start()
        serviceScope.launch {
            smartAudioController.outputStatus.collect { status ->
                _trackingState.update { it.copy(audioOutputStatus = status) }
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START_TRACKING -> handleStartTracking(intent)
            NotificationHelper.ACTION_MUTE_ALERT -> handleMuteAlert()
            NotificationHelper.ACTION_STOP_TRACKING -> handleStopTracking()
            ACTION_TEST_ALERT, ACTION_TEST_VIBRATION -> handleTestAlert()
            else -> if (!_trackingState.value.isTracking) stopSelf()
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        locationTracker.stop()
        smartAudioController.release()
        serviceScope.cancel()
        evaluator?.reset()
        evaluator = null
        _trackingState.value = TrackingState()
        super.onDestroy()
    }

    private fun handleStartTracking(intent: Intent) {
        val stationId = intent.getStringExtra(EXTRA_STATION_ID)
        val stationName = intent.getStringExtra(EXTRA_STATION_NAME)
        val stationCode = intent.getStringExtra(EXTRA_STATION_CODE)
        val hasCoords = intent.hasExtra(EXTRA_STATION_LAT) && intent.hasExtra(EXTRA_STATION_LON)
        val lat = intent.getDoubleExtra(EXTRA_STATION_LAT, Double.NaN)
        val lon = intent.getDoubleExtra(EXTRA_STATION_LON, Double.NaN)
        val stage1 = intent.getIntExtra(EXTRA_STAGE1_RADIUS_METERS, 0)
        val stage2 = intent.getIntExtra(EXTRA_STAGE2_RADIUS_METERS, 0)

        val valid = !stationId.isNullOrBlank() &&
            !stationName.isNullOrBlank() &&
            !stationCode.isNullOrBlank() &&
            hasCoords &&
            lat.isFinite() &&
            lon.isFinite() &&
            stage2 > 0 &&
            stage1 > stage2

        if (!valid) {
            stopSelf()
            return
        }

        idleStopJob?.cancel()
        idleStopJob = null
        locationTracker.stop()
        smartAudioController.stopAlert()

        notificationHelper.ensureChannelsCreated()

        targetLat = lat
        targetLon = lon
        currentStage1RadiusMeters = stage1
        evaluator = AlertStageEvaluator(stage1, stage2).apply { start() }

        val initialState = TrackingState(
            isTracking = true,
            stationId = stationId,
            stationName = stationName,
            stationCode = stationCode,
            stage1RadiusMeters = stage1,
            stage2RadiusMeters = stage2,
            isLocationProviderEnabled = locationTracker.isLocationProviderEnabled(),
            pollingTier = PollingTier.ACQUIRING,
            alertStage = AlertStage.TRACKING,
            isAlertActive = false,
            isMuted = false,
            audioOutputStatus = smartAudioController.outputStatus.value,
        )
        _trackingState.value = initialState

        val initialNotification = buildNotification(initialState)
        ServiceCompat.startForeground(
            this,
            NotificationHelper.NOTIFICATION_ID,
            initialNotification,
            ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION,
        )

        val initialPolling = PollingPolicy.resolve(distanceMeters = null, stage1RadiusMeters = stage1)
        locationTracker.start(
            config = initialPolling,
            onLocationFix = ::handleLocationFix,
            onProviderAvailabilityChanged = ::handleProviderAvailabilityChanged,
        )
    }

    private fun handleLocationFix(fix: LocationFix) {
        val currentEvaluator = evaluator ?: return
        if (!targetLat.isFinite() || !targetLon.isFinite()) return

        val distance = DistanceCalculator.distanceMeters(
            startLat = fix.latitude,
            startLon = fix.longitude,
            endLat = targetLat,
            endLon = targetLon,
        )
        val evalState = currentEvaluator.evaluate(distance, fix.accuracyMeters)
        val nextPolling = PollingPolicy.resolve(distance, currentStage1RadiusMeters)
        locationTracker.updatePollingConfig(nextPolling)

        val updated = _trackingState.value.copy(
            distanceMeters = distance,
            accuracyMeters = fix.accuracyMeters,
            provider = fix.provider,
            lastUpdateTimeMs = fix.timeMs,
            isLocationProviderEnabled = true,
            pollingTier = nextPolling.tier,
            alertStage = evalState.stage,
            isAlertActive = evalState.isAlertActive,
            isMuted = evalState.mutedStage == evalState.stage,
        )
        _trackingState.value = updated

        syncAlert(evalState.stage, evalState.isAlertActive)
        notificationManager.notify(NotificationHelper.NOTIFICATION_ID, buildNotification(updated))
    }

    private fun handleProviderAvailabilityChanged(enabled: Boolean) {
        if (!_trackingState.value.isTracking) return
        _trackingState.value = _trackingState.value.copy(isLocationProviderEnabled = enabled)
    }

    private fun handleMuteAlert() {
        val currentEvaluator = evaluator ?: return
        val evalState = currentEvaluator.muteCurrentAlert()
        smartAudioController.stopAlert()

        val updated = _trackingState.value.copy(
            alertStage = evalState.stage,
            isAlertActive = false,
            isMuted = evalState.mutedStage == evalState.stage,
        )
        _trackingState.value = updated
        notificationManager.notify(NotificationHelper.NOTIFICATION_ID, buildNotification(updated))
    }

    private fun handleStopTracking() {
        locationTracker.stop()
        smartAudioController.stopAlert()
        evaluator?.reset()
        evaluator = null
        _trackingState.value = TrackingState(audioOutputStatus = smartAudioController.outputStatus.value)
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun handleTestAlert() {
        smartAudioController.triggerTestAlert()
        if (_trackingState.value.isTracking) return
        // Not tracking: keep the service alive just long enough for the chime to finish,
        // since release() in onDestroy would cut it off.
        idleStopJob?.cancel()
        idleStopJob = serviceScope.launch {
            delay(TEST_ALERT_LINGER_MS)
            if (!_trackingState.value.isTracking) stopSelf()
        }
    }

    private fun syncAlert(stage: AlertStage, isAlertActive: Boolean) {
        when (stage) {
            AlertStage.STAGE_1_EARLY_WARNING, AlertStage.STAGE_2_FINAL_ALARM ->
                if (isAlertActive) {
                    smartAudioController.applyAlertStage(stage)
                } else {
                    smartAudioController.stopAlert()
                }
            AlertStage.IDLE, AlertStage.TRACKING -> smartAudioController.stopAlert()
        }
    }

    private fun buildNotification(state: TrackingState) = notificationHelper.buildTrackingNotification(
        stationName = state.stationName.orEmpty(),
        stationCode = state.stationCode.orEmpty(),
        distanceMeters = state.distanceMeters,
        stage = state.alertStage,
        isAlertActive = state.isAlertActive,
        stopPendingIntent = createServicePendingIntent(
            action = NotificationHelper.ACTION_STOP_TRACKING,
            requestCode = REQUEST_CODE_STOP,
        ),
        mutePendingIntent = createServicePendingIntent(
            action = NotificationHelper.ACTION_MUTE_ALERT,
            requestCode = REQUEST_CODE_MUTE,
        ),
    )

    private fun createServicePendingIntent(action: String, requestCode: Int): PendingIntent {
        val intent = Intent(this, GeofenceTrackingService::class.java).apply {
            this.action = action
        }
        return PendingIntent.getService(
            this,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    companion object {
        const val ACTION_START_TRACKING = "io.github.dwmrhnz.alight.action.START_TRACKING"
        const val ACTION_TEST_ALERT = "io.github.dwmrhnz.alight.action.TEST_ALERT"

        /** Legacy alias kept for older callers; handled exactly like [ACTION_TEST_ALERT]. */
        const val ACTION_TEST_VIBRATION = "io.github.dwmrhnz.alight.action.TEST_VIBRATION"

        private const val EXTRA_STATION_ID = "extra_station_id"
        private const val EXTRA_STATION_NAME = "extra_station_name"
        private const val EXTRA_STATION_CODE = "extra_station_code"
        private const val EXTRA_STATION_LAT = "extra_station_lat"
        private const val EXTRA_STATION_LON = "extra_station_lon"
        private const val EXTRA_STAGE1_RADIUS_METERS = "extra_stage1_radius_meters"
        private const val EXTRA_STAGE2_RADIUS_METERS = "extra_stage2_radius_meters"

        private const val REQUEST_CODE_STOP = 101
        private const val REQUEST_CODE_MUTE = 102
        private val TEST_ALERT_LINGER_MS =
            AlertToneGenerator.durationMs(AlertToneProfile.TEST_CHIME) + 500L

        private val _trackingState = MutableStateFlow(TrackingState())
        val trackingState: StateFlow<TrackingState> = _trackingState.asStateFlow()

        fun startTracking(context: Context, station: Station, settings: UserSettings) {
            val intent = Intent(context, GeofenceTrackingService::class.java).apply {
                action = ACTION_START_TRACKING
                putExtra(EXTRA_STATION_ID, station.id)
                putExtra(EXTRA_STATION_NAME, station.name)
                putExtra(EXTRA_STATION_CODE, station.code)
                putExtra(EXTRA_STATION_LAT, station.latitude)
                putExtra(EXTRA_STATION_LON, station.longitude)
                putExtra(EXTRA_STAGE1_RADIUS_METERS, settings.stage1RadiusMeters)
                putExtra(EXTRA_STAGE2_RADIUS_METERS, settings.stage2RadiusMeters)
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun stopTracking(context: Context) {
            if (!_trackingState.value.isTracking) return
            val intent = Intent(context, GeofenceTrackingService::class.java).apply {
                action = NotificationHelper.ACTION_STOP_TRACKING
            }
            context.startService(intent)
        }

        fun muteAlert(context: Context) {
            if (!_trackingState.value.isTracking) return
            val intent = Intent(context, GeofenceTrackingService::class.java).apply {
                action = NotificationHelper.ACTION_MUTE_ALERT
            }
            context.startService(intent)
        }

        fun testAlert(context: Context) {
            val intent = Intent(context, GeofenceTrackingService::class.java).apply {
                action = ACTION_TEST_ALERT
            }
            context.startService(intent)
        }

        /** Kept so existing UI keeps compiling; the test now covers tone and haptics. */
        fun testVibration(context: Context) = testAlert(context)
    }
}
