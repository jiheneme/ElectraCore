package com.electra.core.features.stationsearch.data.mapper

import com.electra.core.features.stationsearch.data.remote.dto.StationDto
import com.electra.core.features.stationsearch.domain.model.ChargingStation
import com.electra.core.features.stationsearch.domain.model.PaymentMethod

internal fun StationDto.toDomain(): ChargingStation = ChargingStation(
    id = id,
    name = name,
    operatorName = operatorName,
    isElectra = isElectra,
    isRecommended = isRecommended,
    pricePerKwhEur = pricePerKwhEur,
    travelTimeMinutes = travelTimeMinutes,
    distanceKm = distanceKm,
    maxPowerKw = maxPowerKw,
    reliabilityPercent = reliabilityPercent,
    availableConnectors = availableConnectors,
    totalConnectors = totalConnectors,
    acceptedPayments = acceptedPayments.mapNotNull(::mapPaymentMethod).toSet(),
)

private fun mapPaymentMethod(raw: String): PaymentMethod? = when (raw.uppercase()) {
    "CREDIT_CARD" -> PaymentMethod.CREDIT_CARD
    "APP" -> PaymentMethod.APP
    "CHARGING_CARD" -> PaymentMethod.CHARGING_CARD
    "AUTOCHARGE" -> PaymentMethod.AUTOCHARGE
    else -> null
}
