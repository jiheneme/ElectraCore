package com.electra.core.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.logging.SIMPLE
import io.ktor.client.plugins.sse.SSE
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlin.time.Duration.Companion.seconds

public data class ElectraNetworkConfig(
    val baseUrl: String,
    val enableLogging: Boolean = false,
    val requestTimeoutMillis: Long = 30_000L,
    val connectTimeoutMillis: Long = 15_000L,
    val sseReconnectionTimeSeconds: Long = 3L,
)

/**
 * Factory creating a Ktor HttpClient preconfigured with:
 * - Native platform engine (Darwin/NSURLSession on iOS)
 * - JSON ContentNegotiation (kotlinx.serialization)
 * - Server-Sent Events (SSE) for real-time backend streams
 * - Timeouts and optional logging
 */
internal object ElectraHttpClientFactory {

    internal fun create(
        config: ElectraNetworkConfig,
        engine: HttpClientEngine = createPlatformHttpEngine(),
    ): HttpClient = HttpClient(engine) {
        expectSuccess = true

        install(ContentNegotiation) {
            json(ElectraJson)
        }

        install(SSE) {
            reconnectionTime = config.sseReconnectionTimeSeconds.seconds
            showCommentEvents()
            showRetryEvents()
        }

        install(HttpTimeout) {
            requestTimeoutMillis = config.requestTimeoutMillis
            connectTimeoutMillis = config.connectTimeoutMillis
        }

        if (config.enableLogging) {
            install(Logging) {
                logger = Logger.SIMPLE
                level = LogLevel.INFO
            }
        }

        defaultRequest {
            url(config.baseUrl)
            contentType(ContentType.Application.Json)
        }
    }
}
