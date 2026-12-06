package io.github.dwmrhnz.alight.data.model

data class UserSettings(
    val favoriteStationIds: Set<String> = emptySet(),
    val stage1RadiusMeters: Int = 1500,
    val stage2RadiusMeters: Int = 500,
)
