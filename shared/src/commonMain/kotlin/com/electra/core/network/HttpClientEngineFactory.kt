package com.electra.core.network

import io.ktor.client.engine.HttpClientEngine

/**
 * Platform-specific HTTP engine (Darwin/NSURLSession on iOS, OkHttp on Android).
 */
internal expect fun createPlatformHttpEngine(): HttpClientEngine
