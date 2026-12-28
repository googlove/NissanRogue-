package com.example.obd

enum class ConnectionType {
    WIFI,
    BLUETOOTH
}

enum class DtcStatus(val labelUk: String) {
    STORED("Активна (Mode 03)"),
    PENDING("Очікувана (Mode 07)"),
    PERMANENT("Постійна (Mode 0A)"),
    MANUAL("Перевірка вручну")
}

enum class NissanRogueGeneration(
    val code: String,
    val titleUk: String,
    val years: String,
    val enginesUk: String,
    val transmissionUk: String
) {
    T31(
        code = "T31",
        titleUk = "Nissan Rogue I (S35/T31)",
        years = "2007–2013",
        enginesUk = "2.5L QR25DE (170 к.с.)",
        transmissionUk = "Xtronic CVT (JF011E)"
    ),
    T32(
        code = "T32",
        titleUk = "Nissan Rogue II (T32)",
        years = "2014–2020",
        enginesUk = "2.5L QR25DE / 2.0L Hybrid MR20DD",
        transmissionUk = "Xtronic CVT (JF016E / JF017E)"
    ),
    T33(
        code = "T33",
        titleUk = "Nissan Rogue III (T33)",
        years = "2021–2026",
        enginesUk = "2.5L PR25DD / 1.5L VC-Turbo KR15DDT",
        transmissionUk = "Xtronic CVT-X (JF022E)"
    )
}

data class VehicleProfile(
    val generation: NissanRogueGeneration = NissanRogueGeneration.T32,
    val year: String = "2018",
    val vin: String = "",
    val mileageKm: String = ""
)

data class BluetoothDeviceItem(
    val name: String,
    val address: String,
    val isLikelyObd: Boolean
)

data class LiveTelemetry(
    val batteryVoltage: Double? = null,
    val engineRpm: Int? = null,
    val coolantTempC: Int? = null,
    val engineLoadPct: Int? = null,
    val throttlePct: Int? = null
) {
    val hasAnyReading: Boolean
        get() = batteryVoltage != null ||
            engineRpm != null ||
            coolantTempC != null ||
            engineLoadPct != null ||
            throttlePct != null
}

data class RawDtcEntry(
    val code: String,
    val status: DtcStatus
)

data class ObdScanResult(
    val dtcs: List<RawDtcEntry>,
    val vin: String?,
    val telemetry: LiveTelemetry,
    val protocolName: String?,
    val timestampMillis: Long = System.currentTimeMillis()
)

sealed interface ConnectionState {
    data object Disconnected : ConnectionState
    data class Connecting(val targetLabel: String, val type: ConnectionType) : ConnectionState
    data class Connected(
        val targetLabel: String,
        val type: ConnectionType,
        val adapterInfo: String,
        val protocolName: String? = null
    ) : ConnectionState
    data class Scanning(
        val targetLabel: String,
        val type: ConnectionType,
        val progressMessageUk: String
    ) : ConnectionState
    data class Error(val messageUk: String, val type: ConnectionType) : ConnectionState
}
