package com.example.obd

/**
 * Pure ELM327 OBD-II protocol parser supporting ISO 15765-4 CAN (11-bit & 29-bit)
 * and legacy KWP2000/ISO 9141-2 responses used across Nissan Rogue T31, T32, and T33.
 */
object Elm327Protocol {

    private val dtcCodeRegex = Regex("^[PCBU][0-3][0-9A-F]{3}$")

    fun isValidDtcCode(code: String): Boolean =
        dtcCodeRegex.matches(code.trim().uppercase())

    fun normalizeDtcCode(input: String): String =
        input.trim().uppercase().replace(" ", "").replace("-", "")

    /**
     * Decodes ELM327 responses for Mode 03 (prefix 43), Mode 07 (prefix 47),
     * or Mode 0A (prefix 4A) into unique standard 5-character SAE J2012 DTC codes.
     */
    fun parseDtcResponse(rawResponse: String, expectedModeHeader: String): List<String> {
        val cleaned = rawResponse
            .uppercase()
            .replace("SEARCHING...", "")
            .replace("\r", "\n")
            .trim()

        if (cleaned.isEmpty() ||
            cleaned.contains("NO DATA") ||
            cleaned.contains("UNABLE TO CONNECT") ||
            cleaned.contains("ERROR") ||
            cleaned.contains("STOPPED")
        ) {
            return emptyList()
        }

        // Remove CAN multi-frame line indices like "0:", "1:", "2:" and headers/whitespace
        val lines = cleaned.lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("AT") && it != ">" }

        val hexPayloadBuilder = StringBuilder()
        for (line in lines) {
            // Strip ISO-TP frame index prefix e.g. "0: 43020101"
            val withoutFrameIndex = if (line.length >= 2 && line[1] == ':') {
                line.substring(2)
            } else {
                line
            }
            val hexOnly = withoutFrameIndex.filter { it in '0'..'9' || it in 'A'..'F' }
            // Skip single-byte length indicator lines like "00E" on multi-frame CAN
            if (hexOnly.length == 3) continue
            hexPayloadBuilder.append(hexOnly)
        }

        val fullHex = hexPayloadBuilder.toString()
        val headerIndex = fullHex.indexOf(expectedModeHeader)
        if (headerIndex < 0) return emptyList()

        // After 43 / 47 / 4A:
        // On CAN (ISO 15765-4), the byte immediately after 43 is often DTC count (e.g. 43 02 01 01 04 20).
        // On legacy ISO 9141-2 / KWP, 43 is directly followed by 2-byte pairs (e.g. 43 01 01 04 20 00 00).
        var payload = fullHex.substring(headerIndex + expectedModeHeader.length)
        if (payload.length >= 2 && payload.length % 4 == 2) {
            // Skip the CAN DTC count byte
            payload = payload.substring(2)
        }

        val results = LinkedHashSet<String>()
        var i = 0
        while (i + 3 < payload.length) {
            val pair = payload.substring(i, i + 4)
            i += 4
            if (pair == "0000") continue
            val decoded = decodeTwoBytesToDtc(pair)
            if (decoded != null && isValidDtcCode(decoded)) {
                results.add(decoded)
            }
        }
        return results.toList()
    }

    internal fun decodeTwoBytesToDtc(fourHexChars: String): String? {
        if (fourHexChars.length != 4) return null
        val firstNibble = fourHexChars[0].digitToIntOrNull(16) ?: return null
        val prefix = when ((firstNibble shr 2) and 0x03) {
            0 -> 'P'
            1 -> 'C'
            2 -> 'B'
            3 -> 'U'
            else -> return null
        }
        val secondDigit = firstNibble and 0x03
        return "$prefix$secondDigit${fourHexChars.substring(1, 4)}"
    }

    /**
     * Parses Mode 09 PID 02 (VIN) response.
     */
    fun parseVinResponse(rawResponse: String): String? {
        val cleaned = rawResponse
            .uppercase()
            .replace("SEARCHING...", "")
            .replace("\r", "\n")
            .trim()
        if (cleaned.contains("NO DATA") || cleaned.contains("ERROR")) return null

        val hexStream = StringBuilder()
        cleaned.lines().forEach { rawLine ->
            val line = rawLine.trim()
            val stripped = if (line.length >= 2 && line[1] == ':') line.substring(2) else line
            val hexOnly = stripped.filter { it in '0'..'9' || it in 'A'..'F' }
            if (hexOnly.length > 3) hexStream.append(hexOnly)
        }

        val fullHex = hexStream.toString()
        val markerIdx = fullHex.indexOf("490201")
        if (markerIdx < 0) return null

        val vinHex = fullHex.substring(markerIdx + 6)
        val sb = StringBuilder()
        var i = 0
        while (i + 1 < vinHex.length && sb.length < 17) {
            val byteVal = vinHex.substring(i, i + 2).toIntOrNull(16)
            i += 2
            if (byteVal != null && byteVal in 0x30..0x5A) {
                val ch = byteVal.toChar()
                if (ch.isLetterOrDigit()) sb.append(ch)
            }
        }
        val vin = sb.toString()
        return if (vin.length == 17) vin else null
    }

    fun parseVoltageResponse(rawResponse: String): Double? {
        val match = Regex("(\\d{1,2}\\.\\d)").find(rawResponse)
        return match?.groupValues?.getOrNull(1)?.toDoubleOrNull()
    }

    fun parseRpmResponse(rawResponse: String): Int? {
        val bytes = extractPidDataBytes(rawResponse, "410C", 2) ?: return null
        return ((bytes[0] * 256) + bytes[1]) / 4
    }

    fun parseCoolantTempResponse(rawResponse: String): Int? {
        val bytes = extractPidDataBytes(rawResponse, "4105", 1) ?: return null
        return bytes[0] - 40
    }

    fun parsePercentagePid(rawResponse: String, expectedHeader: String): Int? {
        val bytes = extractPidDataBytes(rawResponse, expectedHeader, 1) ?: return null
        return (bytes[0] * 100) / 255
    }

    private fun extractPidDataBytes(
        rawResponse: String,
        expectedHeader: String,
        byteCount: Int
    ): List<Int>? {
        val hexOnly = rawResponse.uppercase().filter { it in '0'..'9' || it in 'A'..'F' }
        val idx = hexOnly.indexOf(expectedHeader)
        if (idx < 0) return null
        val start = idx + expectedHeader.length
        if (start + byteCount * 2 > hexOnly.length) return null
        return (0 until byteCount).map { offset ->
            val pos = start + offset * 2
            hexOnly.substring(pos, pos + 2).toIntOrNull(16) ?: return null
        }
    }
}
