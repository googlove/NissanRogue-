package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DecodedDtc
import com.example.data.DtcCategory
import com.example.data.DtcDefinition
import com.example.data.NissanRogueDtcCatalog
import com.example.data.local.DiagnosticReportRepository
import com.example.data.local.RogueDiagDatabase
import com.example.data.local.SavedDiagnosticReport
import com.example.data.preferences.ThemeMode
import com.example.data.preferences.UserPreferences
import com.example.data.preferences.UserPreferencesRepository
import com.example.obd.BluetoothDeviceItem
import com.example.obd.ConnectionState
import com.example.obd.ConnectionType
import com.example.obd.DtcStatus
import com.example.obd.Elm327Protocol
import com.example.obd.LiveTelemetry
import com.example.obd.ObdConnectionManager
import com.example.obd.VehicleProfile
import com.example.pdf.PdfReportGenerator
import com.example.pdf.PdfReportPayload
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiEvent {
    data class ShowMessage(val message: String) : UiEvent
    data class SharePdf(val uri: Uri, val fileName: String) : UiEvent
    data class RequestSavePdfLocation(val suggestedName: String, val payload: PdfReportPayload) : UiEvent
}

data class RogueDiagUiState(
    val preferences: UserPreferences = UserPreferences(),
    val connectionState: ConnectionState = ConnectionState.Disconnected,
    val activeDtcs: List<DecodedDtc> = emptyList(),
    val liveTelemetry: LiveTelemetry = LiveTelemetry(),
    val lastScanTimestamp: Long? = null,
    val lastScanSourceUk: String = "Ручний підбір / Довідник",
    val pairedBluetoothDevices: List<BluetoothDeviceItem> = emptyList(),
    val hasBluetoothPermission: Boolean = false,
    val isBluetoothEnabled: Boolean = false,
    val savedReports: List<SavedDiagnosticReport> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: DtcCategory? = null,
    val selectedDtcDetail: DecodedDtc? = null,
    val isExportingPdf: Boolean = false
)

class RogueDiagViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = UserPreferencesRepository(application)
    private val reportRepo = DiagnosticReportRepository(
        RogueDiagDatabase.getInstance(application).diagnosticReportDao()
    )
    private val obdManager = ObdConnectionManager(application)

    private val _activeDtcs = MutableStateFlow<List<DecodedDtc>>(emptyList())
    private val _liveTelemetry = MutableStateFlow(LiveTelemetry())
    private val _lastScanTimestamp = MutableStateFlow<Long?>(null)
    private val _lastScanSourceUk = MutableStateFlow("Ручна перевірка / Довідник DTC")
    private val _pairedDevices = MutableStateFlow<List<BluetoothDeviceItem>>(emptyList())
    private val _btPermission = MutableStateFlow(false)
    private val _btEnabled = MutableStateFlow(false)
    private val _searchQuery = MutableStateFlow("")
    private val _selectedCategory = MutableStateFlow<DtcCategory?>(null)
    private val _selectedDtcDetail = MutableStateFlow<DecodedDtc?>(null)
    private val _isExportingPdf = MutableStateFlow(false)

    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    private var pendingSavePayload: PdfReportPayload? = null

    private data class ScanSlice(
        val dtcs: List<DecodedDtc>,
        val telemetry: LiveTelemetry,
        val timestamp: Long?,
        val sourceUk: String
    )

    private data class BtSlice(
        val devices: List<BluetoothDeviceItem>,
        val hasPermission: Boolean,
        val enabled: Boolean
    )

    private data class UiSlice(
        val query: String,
        val category: DtcCategory?,
        val detail: DecodedDtc?,
        val exporting: Boolean
    )

    val uiState: StateFlow<RogueDiagUiState> = combine(
        prefsRepo.preferences,
        obdManager.connectionState,
        combine(_activeDtcs, _liveTelemetry, _lastScanTimestamp, _lastScanSourceUk, ::ScanSlice),
        combine(_pairedDevices, _btPermission, _btEnabled, ::BtSlice),
        combine(_searchQuery, _selectedCategory, _selectedDtcDetail, _isExportingPdf, ::UiSlice),
        reportRepo.reports
    ) { arr ->
        val prefs = arr[0] as UserPreferences
        val conn = arr[1] as ConnectionState
        val scan = arr[2] as ScanSlice
        val bt = arr[3] as BtSlice
        val ui = arr[4] as UiSlice
        @Suppress("UNCHECKED_CAST")
        val reports = arr[5] as List<SavedDiagnosticReport>

        RogueDiagUiState(
            preferences = prefs,
            connectionState = conn,
            activeDtcs = scan.dtcs,
            liveTelemetry = scan.telemetry,
            lastScanTimestamp = scan.timestamp,
            lastScanSourceUk = scan.sourceUk,
            pairedBluetoothDevices = bt.devices,
            hasBluetoothPermission = bt.hasPermission,
            isBluetoothEnabled = bt.enabled,
            savedReports = reports,
            searchQuery = ui.query,
            selectedCategory = ui.category,
            selectedDtcDetail = ui.detail,
            isExportingPdf = ui.exporting
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RogueDiagUiState()
    )

    init {
        refreshBluetoothState()
    }

    fun refreshBluetoothState() {
        val granted = obdManager.hasBluetoothPermissions()
        _btPermission.value = granted
        _btEnabled.value = obdManager.isBluetoothAvailableAndEnabled()
        _pairedDevices.value = if (granted) obdManager.getPairedBluetoothDevices() else emptyList()
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefsRepo.setThemeMode(mode) }
    }

    fun toggleDarkLight(currentlyDark: Boolean) {
        val next = if (currentlyDark) ThemeMode.LIGHT else ThemeMode.DARK
        setThemeMode(next)
    }

    fun toggleLiquidGlass() {
        val next = !uiState.value.preferences.liquidGlassEnabled
        viewModelScope.launch { prefsRepo.setLiquidGlassEnabled(next) }
    }

    fun setLiquidGlassEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setLiquidGlassEnabled(enabled) }
    }

    fun setPreferredConnection(type: ConnectionType) {
        viewModelScope.launch { prefsRepo.setPreferredConnection(type) }
        if (type == ConnectionType.BLUETOOTH) {
            refreshBluetoothState()
        }
    }

    fun saveWifiConfig(host: String, portText: String) {
        val port = portText.toIntOrNull() ?: 35000
        viewModelScope.launch { prefsRepo.setWifiConfig(host, port) }
    }

    fun updateVehicleProfile(profile: VehicleProfile) {
        viewModelScope.launch { prefsRepo.updateVehicleProfile(profile) }
    }

    fun connectWifi(host: String, portText: String) {
        val port = portText.toIntOrNull() ?: 35000
        viewModelScope.launch {
            prefsRepo.setWifiConfig(host, port)
            val result = obdManager.connectWifi(host, port)
            result.onSuccess {
                _events.emit(UiEvent.ShowMessage("Підключено до Wi-Fi адаптера $host:$port"))
            }.onFailure { err ->
                val state = obdManager.connectionState.value
                val msg = (state as? ConnectionState.Error)?.messageUk
                    ?: err.message
                    ?: "Не вдалося підключитися по Wi-Fi"
                _events.emit(UiEvent.ShowMessage(msg))
            }
        }
    }

    fun connectBluetooth(device: BluetoothDeviceItem) {
        viewModelScope.launch {
            val result = obdManager.connectBluetooth(device.address, device.name)
            result.onSuccess {
                _events.emit(UiEvent.ShowMessage("Підключено до Bluetooth: ${device.name}"))
            }.onFailure { err ->
                val state = obdManager.connectionState.value
                val msg = (state as? ConnectionState.Error)?.messageUk
                    ?: err.message
                    ?: "Не вдалося підключитися по Bluetooth"
                _events.emit(UiEvent.ShowMessage(msg))
            }
        }
    }

    fun disconnectAdapter() {
        obdManager.disconnect()
        viewModelScope.launch {
            _events.emit(UiEvent.ShowMessage("Адаптер відключено"))
        }
    }

    fun scanVehicle() {
        viewModelScope.launch {
            val currentConn = obdManager.connectionState.value
            if (currentConn !is ConnectionState.Connected) {
                _events.emit(UiEvent.ShowMessage("Спершу підключіть Wi-Fi або Bluetooth OBD-II адаптер"))
                return@launch
            }
            val result = obdManager.performFullScan()
            result.onSuccess { scan ->
                val decoded = scan.dtcs
                    .map { NissanRogueDtcCatalog.decode(it.code, it.status) }
                    .sortedByDescending { it.definition.severity.sortWeight }
                _activeDtcs.value = decoded
                _liveTelemetry.value = scan.telemetry
                _lastScanTimestamp.value = scan.timestampMillis
                val connTypeStr = if (currentConn.type == ConnectionType.WIFI) "Wi-Fi OBD-II" else "Bluetooth OBD-II"
                val protoPart = scan.protocolName?.let { " ($it)" }.orEmpty()
                _lastScanSourceUk.value = "$connTypeStr • ${currentConn.targetLabel}$protoPart"

                // Auto-update VIN if read from ECU
                if (!scan.vin.isNullOrBlank()) {
                    val vp = uiState.value.preferences.vehicleProfile
                    if (vp.vin != scan.vin) {
                        prefsRepo.updateVehicleProfile(vp.copy(vin = scan.vin))
                    }
                }

                val summary = if (decoded.isEmpty()) {
                    "Сканування завершено: помилок ЕБУ не виявлено!"
                } else {
                    "Сканування завершено: знайдено помилок — ${decoded.size}"
                }
                _events.emit(UiEvent.ShowMessage(summary))
            }.onFailure { err ->
                _events.emit(UiEvent.ShowMessage("Помилка сканування: ${err.message ?: "немає відповіді ЕБУ"}"))
            }
        }
    }

    fun clearVehicleDtcs() {
        viewModelScope.launch {
            val result = obdManager.clearDtcs()
            result.onSuccess { ok ->
                if (ok) {
                    _activeDtcs.value = emptyList()
                    _events.emit(UiEvent.ShowMessage("Коди помилок очищено в пам'яті ЕБУ (Mode 04)"))
                } else {
                    _events.emit(UiEvent.ShowMessage("ЕБУ не підтвердив очищення помилок. Перевірте запалювання."))
                }
            }.onFailure { err ->
                _events.emit(UiEvent.ShowMessage("Помилка очищення: ${err.message ?: "адаптер не відповідає"}"))
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: DtcCategory?) {
        _selectedCategory.value = category
    }

    fun openDtcDetail(dtc: DecodedDtc) {
        _selectedDtcDetail.value = dtc
    }

    fun openDtcDefinition(definition: DtcDefinition) {
        val existing = _activeDtcs.value.firstOrNull { it.code == definition.code }
        _selectedDtcDetail.value = existing ?: DecodedDtc(definition, DtcStatus.MANUAL)
    }

    fun closeDtcDetail() {
        _selectedDtcDetail.value = null
    }

    fun decodeManualCode(input: String) {
        val normalized = Elm327Protocol.normalizeDtcCode(input)
        if (!Elm327Protocol.isValidDtcCode(normalized)) {
            viewModelScope.launch {
                _events.emit(
                    UiEvent.ShowMessage("Введіть коректний 5-значний код OBD-II (напр. P17F0, P0420, C1130, U1000)")
                )
            }
            return
        }
        val decoded = NissanRogueDtcCatalog.decode(normalized, DtcStatus.MANUAL)
        _selectedDtcDetail.value = decoded
    }

    fun toggleDtcInCurrentInspection(dtc: DecodedDtc) {
        val current = _activeDtcs.value
        val exists = current.any { it.code == dtc.code }
        if (exists) {
            _activeDtcs.value = current.filterNot { it.code == dtc.code }
            viewModelScope.launch {
                _events.emit(UiEvent.ShowMessage("Код ${dtc.code} видалено з поточного списку"))
            }
        } else {
            _activeDtcs.value = (current + dtc).sortedByDescending { it.definition.severity.sortWeight }
            if (_lastScanTimestamp.value == null) {
                _lastScanTimestamp.value = System.currentTimeMillis()
            }
            viewModelScope.launch {
                _events.emit(UiEvent.ShowMessage("Код ${dtc.code} додано до поточного звіту"))
            }
        }
    }

    fun removeActiveDtc(code: String) {
        _activeDtcs.value = _activeDtcs.value.filterNot { it.code == code }
    }

    fun saveCurrentReport() {
        viewModelScope.launch {
            val state = uiState.value
            reportRepo.saveReport(
                vehicleProfile = state.preferences.vehicleProfile,
                connectionSummaryUk = state.lastScanSourceUk,
                dtcs = state.activeDtcs,
                telemetry = state.liveTelemetry
            )
            _events.emit(UiEvent.ShowMessage("Звіт збережено в історію діагностики"))
        }
    }

    fun deleteSavedReport(id: Long) {
        viewModelScope.launch {
            reportRepo.deleteReport(id)
            _events.emit(UiEvent.ShowMessage("Звіт видалено"))
        }
    }

    fun buildCurrentPayload(): PdfReportPayload {
        val state = uiState.value
        return PdfReportPayload(
            vehicleProfile = state.preferences.vehicleProfile,
            connectionSummaryUk = state.lastScanSourceUk,
            dtcs = state.activeDtcs,
            telemetry = state.liveTelemetry,
            createdAtMillis = state.lastScanTimestamp ?: System.currentTimeMillis()
        )
    }

    fun buildSavedPayload(report: SavedDiagnosticReport): PdfReportPayload {
        return PdfReportPayload(
            vehicleProfile = report.vehicleProfile,
            connectionSummaryUk = report.connectionSummaryUk,
            dtcs = report.dtcs,
            telemetry = report.telemetry,
            createdAtMillis = report.createdAtMillis
        )
    }

    fun sharePdfReport(payload: PdfReportPayload) {
        viewModelScope.launch {
            _isExportingPdf.value = true
            try {
                val uri = PdfReportGenerator.generateToCacheUri(getApplication(), payload)
                val name = PdfReportGenerator.suggestedFileName(payload)
                _events.emit(UiEvent.SharePdf(uri, name))
            } catch (e: Throwable) {
                _events.emit(UiEvent.ShowMessage("Помилка генерації PDF: ${e.message ?: "невідома помилка"}"))
            } finally {
                _isExportingPdf.value = false
            }
        }
    }

    fun requestSavePdfReport(payload: PdfReportPayload) {
        pendingSavePayload = payload
        viewModelScope.launch {
            val name = PdfReportGenerator.suggestedFileName(payload)
            _events.emit(UiEvent.RequestSavePdfLocation(name, payload))
        }
    }

    fun writePendingPdfToUri(uri: Uri) {
        val payload = pendingSavePayload ?: buildCurrentPayload()
        viewModelScope.launch {
            _isExportingPdf.value = true
            try {
                PdfReportGenerator.generateToUri(getApplication(), uri, payload)
                _events.emit(UiEvent.ShowMessage("PDF-звіт успішно збережено!"))
            } catch (e: Throwable) {
                _events.emit(UiEvent.ShowMessage("Не вдалося зберегти PDF: ${e.message}"))
            } finally {
                _isExportingPdf.value = false
                pendingSavePayload = null
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        obdManager.disconnect()
    }
}
