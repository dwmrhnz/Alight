package io.github.dwmrhnz.alight.ui.permissions

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.core.content.ContextCompat

data class SystemPermissionState(
    val isLocationGranted: Boolean,
    val isNotificationGranted: Boolean,
    val isBatteryUnrestricted: Boolean,
)

fun readSystemPermissionState(context: Context): SystemPermissionState {
    val location = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION,
    ) == PackageManager.PERMISSION_GRANTED

    val notification = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
    } else {
        true
    }

    val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
    val battery = powerManager?.isIgnoringBatteryOptimizations(context.packageName) == true

    return SystemPermissionState(location, notification, battery)
}

fun createBatteryOptimizationIntent(context: Context): Intent =
    Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
        data = Uri.parse("package:${context.packageName}")
    }

fun createAppDetailsIntent(context: Context): Intent =
    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.fromParts("package", context.packageName, null)
    }

/** Launches [primary]; if the OEM blocks it, falls back to the App Info screen. */
fun startActivitySafely(context: Context, primary: Intent) {
    try {
        context.startActivity(primary)
    } catch (_: ActivityNotFoundException) {
        openAppDetails(context)
    } catch (_: SecurityException) {
        openAppDetails(context)
    }
}

private fun openAppDetails(context: Context) {
    try {
        context.startActivity(createAppDetailsIntent(context))
    } catch (_: ActivityNotFoundException) {
        // Nothing more we can do.
    }
}

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
