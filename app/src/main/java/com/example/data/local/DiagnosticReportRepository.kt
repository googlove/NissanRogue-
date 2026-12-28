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

data class SavedVehicleRecord(
    val id: Long,
    val nickname: String,
    val profile: VehicleProfile,
    val isActive: Boolean
)

class DiagnosticReportRepository(
    private val reportDao: DiagnosticReportDao,
    private val noteDao: DtcNoteDao,
    private val vehicleDao: VehicleProfileDao
) {

    val reports: Flow<List<SavedDiagnosticReport>> = reportDao.observeAllReports().map { list ->
        list.map { it.toDomain() }
    }

    val dtcNotesMap: Flow<Map<String, DtcNoteEntity>> = noteDao.observeAllNotes().map { list ->
        list.associateBy { it.dtcCode.uppercase() }
    }

    val savedVehicles: Flow<List<SavedVehicleRecord>> = vehicleDao.observeAllVehicles().map { list ->
        list.map { entity ->
            val gen = NissanRogueGeneration.entries.firstOrNull { it.code == entity.generationCode }
                ?: NissanRogueGeneration.T32
            SavedVehicleRecord(
                id = entity.id,
                nickname = entity.nickname,
                profile = VehicleProfile(
                    generation = gen,
                    year = entity.year,
                    vin = entity.vin,
                    mileageKm = entity.mileageKm
                ),
                isActive = entity.isActive
            )
        }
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
        return reportDao.insertReport(entity)
    }

    suspend fun updateReportNotes(reportId: Long, notes: String) {
        reportDao.updateNotes(reportId, notes.trim())
    }

    suspend fun deleteReport(id: Long) {
        reportDao.deleteById(id)
    }

    suspend fun clearAllReports() {
        reportDao.deleteAll()
    }

    suspend fun saveDtcNote(code: String, noteText: String, isResolved: Boolean) {
        val cleanCode = code.trim().uppercase()
        val cleanNote = noteText.trim()
        if (cleanNote.isEmpty() && !isResolved) {
            noteDao.deleteNote(cleanCode)
        } else {
            noteDao.upsertNote(
                DtcNoteEntity(
                    dtcCode = cleanCode,
                    noteText = cleanNote,
                    isResolved = isResolved,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun deleteDtcNote(code: String) {
        noteDao.deleteNote(code.trim().uppercase())
    }

    suspend fun clearAllNotes() {
        noteDao.deleteAllNotes()
    }

    suspend fun saveVehicleRecord(nickname: String, profile: VehicleProfile): Long {
        val label = nickname.trim().ifBlank { "${profile.generation.titleUk} ${profile.year}".trim() }
        return vehicleDao.insertAndActivate(
            VehicleProfileEntity(
                nickname = label,
                generationCode = profile.generation.code,
                year = profile.year.trim(),
                vin = profile.vin.trim().uppercase(),
                mileageKm = profile.mileageKm.trim(),
                isActive = true,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun selectVehicleRecord(id: Long) {
        vehicleDao.setActiveVehicle(id)
    }

    suspend fun deleteVehicleRecord(id: Long) {
        vehicleDao.deleteVehicle(id)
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
