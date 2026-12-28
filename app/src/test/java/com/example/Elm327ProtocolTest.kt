package com.example

import com.example.data.DtcCategory
import com.example.data.DtcSeverity
import com.example.data.NissanRogueDtcCatalog
import com.example.obd.DtcStatus
import com.example.obd.Elm327Protocol
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Elm327ProtocolTest {

    @Test
    fun parseCanSingleFrameDtcs() {
        // 43 02 17 F0 04 20 -> P17F0 (CVT Judder) and P0420 (Catalyst)
        val dtcs = Elm327Protocol.parseDtcResponse("43 02 17 F0 04 20", "43")
        assertEquals(listOf("P17F0", "P0420"), dtcs)
    }

    @Test
    fun parseCanMultiFrameMixedSystemDtcs() {
        // 0: 43 03 01 01 51 30  (P0101, C1130)
        // 1: D0 00 00 00        (U1000)
        val raw = """
            SEARCHING...
            00C
            0: 43 03 01 01 51 30
            1: D0 00 00 00
        """.trimIndent()
        val dtcs = Elm327Protocol.parseDtcResponse(raw, "43")
        assertEquals(listOf("P0101", "C1130", "U1000"), dtcs)
    }

    @Test
    fun parseNoDataReturnsEmpty() {
        assertTrue(Elm327Protocol.parseDtcResponse("NO DATA", "43").isEmpty())
    }

    @Test
    fun parseTelemetryPids() {
        assertEquals(14.2, Elm327Protocol.parseVoltageResponse("14.2V") ?: 0.0, 0.01)
        assertEquals(750, Elm327Protocol.parseRpmResponse("41 0C 0B B8"))
        assertEquals(88, Elm327Protocol.parseCoolantTempResponse("41 05 80"))
    }

    @Test
    fun decodeNissanRogueSpecificAndGenericCodes() {
        val cvt = NissanRogueDtcCatalog.decode("p17f0", DtcStatus.STORED)
        assertEquals("P17F0", cvt.code)
        assertEquals(DtcCategory.CVT_TRANSMISSION, cvt.definition.category)
        assertEquals(DtcSeverity.CRITICAL, cvt.definition.severity)

        val generic = NissanRogueDtcCatalog.decode("P2135", DtcStatus.PENDING)
        assertEquals("P2135", generic.code)
        assertEquals(DtcStatus.PENDING, generic.status)
        assertTrue(generic.definition.plainExplanationUk.contains("P2135"))
    }
}
