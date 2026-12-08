package com.electra.core.network

import io.ktor.client.call.body
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.request.get
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ElectraHttpClientFactoryTest {

    @Serializable
    private data class MockResource(
        val id: String,
        val active: Boolean,
    )

    // Verifies that the configured HttpClient resolves the base URL and decodes JSON responses via ContentNegotiation.
    @Test
    fun getDecodesJsonResponseWithBaseUrl() = runTest {
        var requestedUrl = ""
        val mockEngine = MockEngine { request ->
            requestedUrl = request.url.toString()
            respond(
                content = """{"id":"res-1","active":true}""",
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }

        val client = ElectraHttpClientFactory.create(
            config = ElectraNetworkConfig(baseUrl = "https://api.example.com"),
            engine = mockEngine,
        )

        val result: MockResource = client.get("/v1/items").body()
        client.close()

        assertEquals("https://api.example.com/v1/items", requestedUrl)
        assertEquals(MockResource(id = "res-1", active = true), result)
    }

    // Verifies that the configured HttpClient throws ClientRequestException on 4xx HTTP responses.
    @Test
    fun throwsOnClientErrorStatus() = runTest {
        val mockEngine = MockEngine {
            respond(
                content = """{"error":"not found"}""",
                status = HttpStatusCode.NotFound,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }

        val client = ElectraHttpClientFactory.create(
            config = ElectraNetworkConfig(baseUrl = "https://api.example.com"),
            engine = mockEngine,
        )

        assertFailsWith<ClientRequestException> {
            client.get("/v1/missing")
        }
        client.close()
    }
}
