package io.github.dwmrhnz.alight.ui.tracking

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import io.github.dwmrhnz.alight.service.GeofenceTrackingService
import io.github.dwmrhnz.alight.service.TrackingState
import kotlinx.coroutines.flow.StateFlow

class TrackingViewModel(context: Context) : ViewModel() {

    private val appContext = context.applicationContext

    val uiState: StateFlow<TrackingState> = GeofenceTrackingService.trackingState

    fun onStopTracking() = GeofenceTrackingService.stopTracking(appContext)

    fun onMuteAlert() = GeofenceTrackingService.muteAlert(appContext)

    fun onTestAlert() = GeofenceTrackingService.testAlert(appContext)

    /** Kept so existing callers (e.g. MainActivity) keep compiling; delegates to [onTestAlert]. */
    fun onTestVibration() = onTestAlert()

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                TrackingViewModel(context) as T
        }
    }
}
