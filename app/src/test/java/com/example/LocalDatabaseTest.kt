package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.NissanRogueDtcCatalog
import com.example.data.local.DiagnosticReportRepository
import com.example.data.local.RogueDiagDatabase
import com.example.obd.DtcStatus
import com.example.obd.LiveTelemetry
import com.example.obd.NissanRogueGeneration
import com.example.obd.VehicleProfile
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LocalDatabaseTest {

    private lateinit var db: RogueDiagDatabase
    private lateinit var repo: DiagnosticReportRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, RogueDiagDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = DiagnosticReportRepository(
            reportDao = db.diagnosticReportDao(),
            noteDao = db.dtcNoteDao(),
            vehicleDao = db.vehicleProfileDao()
        )
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun saveAndUpdateDiagnosticReportLocally() = runTest {
        val profile = VehicleProfile(
            generation = NissanRogueGeneration.T32,
            year = "2018",
            vin = "5N1AT2MV0JC712345",
            mileageKm = "128500"
        )
        val dtcs = listOf(
            NissanRogueDtcCatalog.decode("P17F0", DtcStatus.STORED),
            NissanRogueDtcCatalog.decode("P0101", DtcStatus.PENDING)
        )
        val id = repo.saveReport(
            vehicleProfile = profile,
            connectionSummaryUk = "Wi-Fi OBD-II • 192.168.0.10:35000",
            dtcs = dtcs,
            telemetry = LiveTelemetry(batteryVoltage = 14.1, engineRpm = 760, coolantTempC = 89),
            notesUk = "Перше сканування"
        )

        var reports = repo.reports.first()
        assertEquals(1, reports.size)
        assertEquals(2, reports.first().dtcs.size)
        assertEquals("Перше сканування", reports.first().notesUk)

        repo.updateReportNotes(id, "Помито MAF, перевірити CVT")
        reports = repo.reports.first()
        assertEquals("Помито MAF, перевірити CVT", reports.first().notesUk)
    }

    @Test
    fun saveDtcNotesAndVehicleProfilesLocally() = runTest {
        repo.saveDtcNote("P0101", "Очищено датчик MAF на 128 тис.", isResolved = true)
        val notes = repo.dtcNotesMap.first()
        assertTrue(notes.containsKey("P0101"))
        assertEquals(true, notes["P0101"]?.isResolved)

        repo.saveVehicleRecord(
            "Мій Rogue 2018",
            VehicleProfile(NissanRogueGeneration.T32, "2018", "5N1AT2MV0JC712345", "128500")
        )
        val cars = repo.savedVehicles.first()
        assertEquals(1, cars.size)
        assertEquals("Мій Rogue 2018", cars.first().nickname)
        assertTrue(cars.first().isActive)
    }
}
