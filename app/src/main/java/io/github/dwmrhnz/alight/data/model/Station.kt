package io.github.dwmrhnz.alight.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Station(
    val id: String,
    val code: String,
    val name: String,
    val lineIds: List<String>,
    val latitude: Double,
    val longitude: Double,
)
