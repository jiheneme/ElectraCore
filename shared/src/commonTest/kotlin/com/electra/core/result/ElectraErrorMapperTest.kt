package com.electra.core.result

import com.electra.core.network.ElectraHttpClientFactory
import com.electra.core.network.ElectraNetworkConfig
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.get
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class ElectraErrorMapperTest {

    // Verifies that HTTP response exceptions map to ElectraError.Server with the status code.
    @Test
    fun mapsResponseExceptionToServerError() = runTest {
        val client = ElectraHttpClientFactory.create(
            config = ElectraNetworkConfig(baseUrl = "https://api.example.com"),
            engine = MockEngine {
                respond(
                    content = """{"error":"server failure"}""",
                    status = HttpStatusCode.InternalServerError,
                    headers = headersOf(HttpHeaders.ContentType, "application/json"),
                )
            },
        )

        val mapped = runCatching { client.get("/test") }.exceptionOrNull()?.toElectraError()
        client.close()

        val serverError = assertIs<ElectraError.Server>(mapped)
        assertEquals(500, serverError.statusCode)
    }

    // Verifies that serialization, IO, and generic exceptions map to their respective ElectraError cases.
    @Test
    fun mapsSerializationNetworkAndUnknownErrors() {
        assertIs<ElectraError.Serialization>(SerializationException("bad json").toElectraError())
        assertIs<ElectraError.Network>(IOException("timeout").toElectraError())
        assertIs<ElectraError.Unknown>(IllegalStateException("unexpected state").toElectraError())
    }
}
