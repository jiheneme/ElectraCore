package com.electra.core.network

import kotlinx.serialization.Serializable
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ElectraJsonTest {

    @Serializable
    private data class SamplePayload(
        val id: String,
        val powerKw: Int,
        val status: String = "available",
        val note: String? = null,
    )

    // Verifies that ElectraJson safely ignores unknown backend fields 'extraField' during JSON decoding.
    @Test
    fun decodesJsonIgnoringUnknownKeys() {
        val raw = """{"id":"station-01","powerKw":300,"extraField":"ignored"}"""
        val decoded = ElectraJson.decodeFromString(SamplePayload.serializer(), raw)
        assertEquals("station-01", decoded.id)
        assertEquals(300, decoded.powerKw)
    }

    // Verifies that ElectraJson decodes non-strict JSON payloads when lenient mode is enabled.
    @Test
    fun decodesLenientJson() {
        val raw = """{id: "station-02", powerKw: 150}"""
        val decoded = ElectraJson.decodeFromString(SamplePayload.serializer(), raw)
        assertEquals("station-02", decoded.id)
        assertEquals(150, decoded.powerKw)
    }

    // Verifies that ElectraJson includes default property values and omits null fields when encoding.
    @Test
    fun encodesDefaultsAndOmitsNulls() {
        val payload = SamplePayload(id = "station-03", powerKw = 22)
        val encoded = ElectraJson.encodeToString(SamplePayload.serializer(), payload)
        assertTrue(encoded.contains(""""status":"available""""))
        assertFalse(encoded.contains("note"))
    }
}
