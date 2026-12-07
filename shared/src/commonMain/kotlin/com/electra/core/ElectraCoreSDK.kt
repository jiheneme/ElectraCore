package com.electra.core

import com.electra.core.async.DefaultElectraDispatcherProvider
import com.electra.core.async.ElectraDispatcherProvider
import com.electra.core.network.ElectraHttpClientFactory
import com.electra.core.network.ElectraNetworkConfig
import com.electra.core.network.ElectraSseClient
import com.electra.core.network.KtorSseClient
import io.ktor.client.HttpClient

/**
 * Public facade for the ElectraCore KMP library.
 * Keeps Ktor, serialization, and coroutine infrastructure strictly internal
 * so host apps only interact with domain contracts.
 */
public class ElectraCoreSDK internal constructor(
    public val config: ElectraNetworkConfig,
    internal val dispatchers: ElectraDispatcherProvider,
    internal val httpClient: HttpClient,
    internal val sseClient: ElectraSseClient,
) {
    public constructor(config: ElectraNetworkConfig) : this(
        config = config,
        dispatchers = DefaultElectraDispatcherProvider,
        httpClient = ElectraHttpClientFactory.create(config),
    )

    internal constructor(
        config: ElectraNetworkConfig,
        dispatchers: ElectraDispatcherProvider,
        httpClient: HttpClient,
    ) : this(
        config = config,
        dispatchers = dispatchers,
        httpClient = httpClient,
        sseClient = KtorSseClient(httpClient),
    )

    public fun close() {
        httpClient.close()
    }
}
