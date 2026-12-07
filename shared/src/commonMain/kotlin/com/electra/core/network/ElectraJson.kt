package com.electra.core.network

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json

/**
 * Shared JSON serializer configured for resilient backend decoding.
 */
@OptIn(ExperimentalSerializationApi::class)
internal val ElectraJson: Json = Json {
    ignoreUnknownKeys = true
    isLenient = true
    explicitNulls = false
    encodeDefaults = true
}
