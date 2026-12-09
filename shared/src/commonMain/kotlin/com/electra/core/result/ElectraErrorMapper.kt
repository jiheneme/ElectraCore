package com.electra.core.result

import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ResponseException
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException

/**
 * Maps infrastructure and serialization exceptions to domain-level [ElectraError] values.
 * Kept internal so Ktor and kotlinx.serialization types never leak to host apps.
 */
internal fun Throwable.toElectraError(): ElectraError = when (this) {
    is ResponseException -> ElectraError.Server(
        statusCode = response.status.value,
        message = message ?: response.status.description,
    )

    is SerializationException -> ElectraError.Serialization(
        message = message ?: "Serialization error",
    )

    is HttpRequestTimeoutException, is IOException -> ElectraError.Network(
        message = message ?: "Network error",
    )

    else -> ElectraError.Unknown(
        message = message ?: "Unexpected error",
    )
}
