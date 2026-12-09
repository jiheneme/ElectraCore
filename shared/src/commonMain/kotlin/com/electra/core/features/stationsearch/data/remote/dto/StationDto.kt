package com.electra.core.features.stationsearch.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class StationDto(
    val id: String,
    val name: String,
    val operatorName: String,
    val isElectra: Boolean,
    val isRecommended: Boolean,
    val pricePerKwhEur: Double,
    val travelTimeMinutes: Int,
    val distanceKm: Double,
    val maxPowerKw: Int,
    val reliabilityPercent: Int,
    val availableConnectors: Int,
    val totalConnectors: Int,
    val acceptedPayments: List<String>,
)
