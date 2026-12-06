package io.github.dwmrhnz.alight.data.model

import kotlinx.serialization.Serializable

@Serializable
data class TransitLine(
    val id: String,
    val name: String,
    val colorHex: String,
)
