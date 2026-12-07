package com.electra.core.network

import kotlinx.serialization.Serializable
import kotlin.test.Test
import kotlin.test.assertEquals

class ElectraJsonTest {

    @Serializable
    private data class SamplePayload(
        val id: String,
        val powerKw: Int,
    )

    @Test
    fun decodesJsonIgnoringUnknownKeys() {
        val raw = """{"id":"station-01","powerKw":300,"extraField":"ignored"}"""
        val decoded = ElectraJson.decodeFromString(SamplePayload.serializer(), raw)
        assertEquals("station-01", decoded.id)
        assertEquals(300, decoded.powerKw)
    }
}
