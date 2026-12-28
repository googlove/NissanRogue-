package com.example.data.local

import com.example.data.DecodedDtc
import com.example.data.DtcSeverity
import com.example.data.NissanRogueDtcCatalog
import com.example.obd.DtcStatus
import com.example.obd.LiveTelemetry
import com.example.obd.NissanRogueGeneration
import com.example.obd.VehicleProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class SavedDiagnosticReport(
    val id: Long,
    val createdAtMillis: Long,
    val vehicleProfile: VehicleProfile,
    val connectionSummaryUk: String,
    val dtcs: List<DecodedDtc>,
    val telemetry: LiveTelemetry,
    val notesUk: String
) {
    val criticalCount: Int
        get() = dtcs.count { it.definition.severity == DtcSeverity.CRITICAL }

    val warningCount: Int
        get() = dtcs.count { it.definition.severity == DtcSeverity.WARNING }

    val infoCount: Int
        get() = dtcs.count { it.definition.severity == DtcSeverity.INFO }
}

class DiagnosticReportRepository(private val dao: DiagnosticReportDao) {

    val reports: Flow<List<SavedDiagnosticReport>> = dao.observeAllReports().map { list ->
        list.map { it.toDomain() }
    }

    suspend fun saveReport(
        vehicleProfile: VehicleProfile,
        connectionSummaryUk: String,
        dtcs: List<DecodedDtc>,
        telemetry: LiveTelemetry,
        notesUk: String = ""
    ): Long {
        val encoded = dtcs.joinToString("|") { "${it.code}:${it.status.name}" }
        val entity = DiagnosticReportEntity(
            createdAtMillis = System.currentTimeMillis(),
            vehicleGenerationCode = vehicleProfile.generation.code,
            vehicleYear = vehicleProfile.year,
            vin = vehicleProfile.vin,
            mileageKm = vehicleProfile.mileageKm,
            connectionSummaryUk = connectionSummaryUk,
            dtcEntriesEncoded = encoded,
            totalFaults = dtcs.size,
            criticalFaults = dtcs.count { it.definition.severity == DtcSeverity.CRITICAL },
            batteryVoltage = telemetry.batteryVoltage,
            engineRpm = telemetry.engineRpm,
            coolantTempC = telemetry.coolantTempC,
            notesUk = notesUk
        )
        return dao.insertReport(entity)
    }

    suspend fun deleteReport(id: Long) {
        dao.deleteById(id)
    }

    private fun DiagnosticReportEntity.toDomain(): SavedDiagnosticReport {
        val gen = NissanRogueGeneration.entries.firstOrNull { it.code == vehicleGenerationCode }
            ?: NissanRogueGeneration.T32
        val decoded = dtcEntriesEncoded
            .split("|")
            .filter { it.isNotBlank() }
            .map { token ->
                val parts = token.split(":")
                val code = parts.firstOrNull().orEmpty()
                val status = parts.getOrNull(1)
                    ?.let { name -> DtcStatus.entries.firstOrNull { it.name == name } }
                    ?: DtcStatus.STORED
                NissanRogueDtcCatalog.decode(code, status)
            }

        return SavedDiagnosticReport(
            id = id,
            createdAtMillis = createdAtMillis,
            vehicleProfile = VehicleProfile(
                generation = gen,
                year = vehicleYear,
                vin = vin,
                mileageKm = mileageKm
            ),
            connectionSummaryUk = connectionSummaryUk,
            dtcs = decoded,
            telemetry = LiveTelemetry(
                batteryVoltage = batteryVoltage,
                engineRpm = engineRpm,
                coolantTempC = coolantTempC
            ),
            notesUk = notesUk
        )
    }
}
