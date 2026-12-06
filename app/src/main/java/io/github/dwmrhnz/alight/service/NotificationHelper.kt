package io.github.dwmrhnz.alight.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import io.github.dwmrhnz.alight.MainActivity
import io.github.dwmrhnz.alight.R
import io.github.dwmrhnz.alight.domain.AlertStage
import java.util.Locale
import kotlin.math.roundToInt

class NotificationHelper(context: Context) {

    private val appContext = context.applicationContext
    private val notificationManager =
        appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    fun ensureChannelsCreated() {
        val ongoingChannel = NotificationChannel(
            CHANNEL_TRACKING_ONGOING,
            "Active Tracking",
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            setSound(null, null)
            enableVibration(false)
            setShowBadge(false)
        }

        val alertChannel = NotificationChannel(
            CHANNEL_ALERT_ACTIVE,
            "Station Arrival Alert",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            setSound(null, null)
            enableVibration(false)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }

        notificationManager.createNotificationChannel(ongoingChannel)
        notificationManager.createNotificationChannel(alertChannel)
    }

    fun buildTrackingNotification(
        stationName: String,
        stationCode: String,
        distanceMeters: Double?,
        stage: AlertStage,
        isAlertActive: Boolean,
        stopPendingIntent: PendingIntent,
        mutePendingIntent: PendingIntent,
    ): Notification {
        val channelId = if (isAlertActive) CHANNEL_ALERT_ACTIVE else CHANNEL_TRACKING_ONGOING

        val title = if (isAlertActive) {
            "Mendekati $stationName ($stationCode)!"
        } else {
            "Menuju $stationName ($stationCode)"
        }

        val distanceText = formatDistance(distanceMeters)
        val stageText = formatStageLabel(stage, isAlertActive)
        val contentText = "$distanceText \u2022 $stageText"

        val openAppIntent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            appContext,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val builder = NotificationCompat.Builder(appContext, channelId)
            .setSmallIcon(R.drawable.ic_notification_alight)
            .setContentTitle(title)
            .setContentText(contentText)
            .setContentIntent(contentPendingIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(!isAlertActive)
            .setCategory(NotificationCompat.CATEGORY_NAVIGATION)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)

        if (isAlertActive) {
            builder.addAction(0, "Mute Alert", mutePendingIntent)
        }
        builder.addAction(0, "Stop", stopPendingIntent)

        return builder.build()
    }

    private fun formatDistance(distanceMeters: Double?): String = when {
        distanceMeters == null || !distanceMeters.isFinite() -> "Mencari sinyal GPS..."
        distanceMeters >= 1_000.0 -> String.format(Locale.US, "%.1f km tersisa", distanceMeters / 1_000.0)
        else -> "${distanceMeters.roundToInt()} m tersisa"
    }

    private fun formatStageLabel(stage: AlertStage, isAlertActive: Boolean): String = when (stage) {
        AlertStage.IDLE -> "Siaga"
        AlertStage.TRACKING -> "Memantau lokasi"
        AlertStage.STAGE_1_EARLY_WARNING ->
            if (isAlertActive) "Peringatan awal aktif" else "Peringatan awal (dibisukan)"
        AlertStage.STAGE_2_FINAL_ALARM ->
            if (isAlertActive) "Alarm tiba aktif" else "Alarm tiba (dibisukan)"
    }

    companion object {
        const val NOTIFICATION_ID = 2001
        const val CHANNEL_TRACKING_ONGOING = "alight_tracking_ongoing"
        const val CHANNEL_ALERT_ACTIVE = "alight_alert_active"
        const val ACTION_STOP_TRACKING = "io.github.dwmrhnz.alight.action.STOP_TRACKING"
        const val ACTION_MUTE_ALERT = "io.github.dwmrhnz.alight.action.MUTE_ALERT"
    }
}
