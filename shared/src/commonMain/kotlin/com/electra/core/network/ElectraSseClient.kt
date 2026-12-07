package com.electra.core.network

import io.ktor.client.HttpClient
import io.ktor.client.plugins.sse.sse
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.KSerializer

/**
 * Raw Server-Sent Event frame emitted by the backend stream.
 */
internal data class ElectraSseEvent(
    val id: String?,
    val event: String?,
    val data: String?,
)

/**
 * Internal SSE contract so repositories depend on an abstraction (DIP), never directly on Ktor.
 */
internal interface ElectraSseClient {
    fun observeEvents(path: String): Flow<ElectraSseEvent>
    fun <T> observeDecodedEvents(path: String, deserializer: KSerializer<T>): Flow<T>
}

/**
 * Ktor-backed implementation of [ElectraSseClient].
 */
internal class KtorSseClient(
    private val httpClient: HttpClient,
) : ElectraSseClient {

    override fun observeEvents(path: String): Flow<ElectraSseEvent> = flow {
        httpClient.sse(urlString = path) {
            incoming.collect { serverEvent ->
                emit(
                    ElectraSseEvent(
                        id = serverEvent.id,
                        event = serverEvent.event,
                        data = serverEvent.data,
                    )
                )
            }
        }
    }

    override fun <T> observeDecodedEvents(
        path: String,
        deserializer: KSerializer<T>,
    ): Flow<T> = flow {
        observeEvents(path).collect { sseEvent ->
            val payload = sseEvent.data?.takeIf { it.isNotBlank() } ?: return@collect
            emit(ElectraJson.decodeFromString(deserializer, payload))
        }
    }
}
