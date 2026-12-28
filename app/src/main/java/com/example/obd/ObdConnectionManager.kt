package com.example.obd

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

class ObdConnectionManager(private val context: Context) {

    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    private var activeTransport: ObdTransport? = null
    private var activeTargetLabel: String = ""
    private var activeType: ConnectionType = ConnectionType.WIFI
    private var activeAdapterInfo: String = "ELM327"
    private var activeProtocolName: String? = null

    fun hasBluetoothPermissions(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun isBluetoothAvailableAndEnabled(): Boolean {
        val manager = context.getSystemService(BluetoothManager::class.java)
        val adapter = manager?.adapter ?: return false
        return adapter.isEnabled
    }

    @SuppressLint("MissingPermission")
    fun getPairedBluetoothDevices(): List<BluetoothDeviceItem> {
        if (!hasBluetoothPermissions()) return emptyList()
        val manager = context.getSystemService(BluetoothManager::class.java)
        val adapter = manager?.adapter ?: return emptyList()
        if (!adapter.isEnabled) return emptyList()

        val obdKeywords = listOf("OBD", "ELM", "VGATE", "VLINK", "ICAR", "CARISTA", "KONNWEI", "VEEPEAK")
        return adapter.bondedDevices
            .orEmpty()
            .map { device ->
                val name = device.name?.takeIf { it.isNotBlank() } ?: "Пристрій Bluetooth"
                val upper = name.uppercase()
                BluetoothDeviceItem(
                    name = name,
                    address = device.address,
                    isLikelyObd = obdKeywords.any { upper.contains(it) }
                )
            }
            .sortedWith(compareByDescending<BluetoothDeviceItem> { it.isLikelyObd }.thenBy { it.name })
    }

    suspend fun connectWifi(host: String, port: Int): Result<Unit> = withContext(Dispatchers.IO) {
        val cleanHost = host.trim()
        if (cleanHost.isBlank() || port !in 1..65535) {
            val msg = "Некоректна IP-адреса або порт (приклад: 192.168.0.10:35000)"
            _connectionState.value = ConnectionState.Error(msg, ConnectionType.WIFI)
            return@withContext Result.failure(IllegalArgumentException(msg))
        }

        val label = "$cleanHost:$port"
        _connectionState.value = ConnectionState.Connecting(label, ConnectionType.WIFI)
        disconnectInternal()

        return@withContext try {
            val transport = WifiElm327Transport(context, cleanHost, port)
            transport.connect()
            val initInfo = initializeElm327(transport)
            activeTransport = transport
            activeTargetLabel = label
            activeType = ConnectionType.WIFI
            activeAdapterInfo = initInfo.first
            activeProtocolName = initInfo.second
            _connectionState.value = ConnectionState.Connected(
                targetLabel = label,
                type = ConnectionType.WIFI,
                adapterInfo = initInfo.first,
                protocolName = initInfo.second
            )
            Result.success(Unit)
        } catch (e: Throwable) {
            disconnectInternal()
            val friendlyMsg = mapConnectionErrorUk(e, ConnectionType.WIFI)
            _connectionState.value = ConnectionState.Error(friendlyMsg, ConnectionType.WIFI)
            Result.failure(e)
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun connectBluetooth(deviceAddress: String, deviceName: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            if (!hasBluetoothPermissions()) {
                val msg = "Надайте дозвіл Bluetooth для підключення до OBD-II адаптера."
                _connectionState.value = ConnectionState.Error(msg, ConnectionType.BLUETOOTH)
                return@withContext Result.failure(SecurityException(msg))
            }

            val manager = context.getSystemService(BluetoothManager::class.java)
            val adapter: BluetoothAdapter? = manager?.adapter
            if (adapter == null || !adapter.isEnabled) {
                val msg = "Увімкніть Bluetooth на телефоні та повторіть спробу."
                _connectionState.value = ConnectionState.Error(msg, ConnectionType.BLUETOOTH)
                return@withContext Result.failure(IllegalStateException(msg))
            }

            _connectionState.value = ConnectionState.Connecting(deviceName, ConnectionType.BLUETOOTH)
            disconnectInternal()

            return@withContext try {
                val device = adapter.getRemoteDevice(deviceAddress)
                val transport = BluetoothElm327Transport(adapter, device)
                transport.connect()
                val initInfo = initializeElm327(transport)
                activeTransport = transport
                activeTargetLabel = deviceName
                activeType = ConnectionType.BLUETOOTH
                activeAdapterInfo = initInfo.first
                activeProtocolName = initInfo.second
                _connectionState.value = ConnectionState.Connected(
                    targetLabel = deviceName,
                    type = ConnectionType.BLUETOOTH,
                    adapterInfo = initInfo.first,
                    protocolName = initInfo.second
                )
                Result.success(Unit)
            } catch (e: Throwable) {
                disconnectInternal()
                val friendlyMsg = mapConnectionErrorUk(e, ConnectionType.BLUETOOTH)
                _connectionState.value = ConnectionState.Error(friendlyMsg, ConnectionType.BLUETOOTH)
                Result.failure(e)
            }
        }

    suspend fun performFullScan(): Result<ObdScanResult> = withContext(Dispatchers.IO) {
        val transport = activeTransport
        if (transport == null || !transport.isConnected) {
            return@withContext Result.failure(IllegalStateException("Адаптер не підключено"))
        }

        return@withContext try {
            _connectionState.value = ConnectionState.Scanning(
                activeTargetLabel,
                activeType,
                "Зчитування активних помилок (Mode 03)…"
            )
            val storedRaw = transport.sendCommand("03", 5000)
            val storedCodes = Elm327Protocol.parseDtcResponse(storedRaw, "43")

            _connectionState.value = ConnectionState.Scanning(
                activeTargetLabel,
                activeType,
                "Зчитування очікуваних помилок (Mode 07)…"
            )
            val pendingRaw = transport.sendCommand("07", 4500)
            val pendingCodes = Elm327Protocol.parseDtcResponse(pendingRaw, "47")

            _connectionState.value = ConnectionState.Scanning(
                activeTargetLabel,
                activeType,
                "Зчитування постійних помилок (Mode 0A)…"
            )
            val permanentRaw = transport.sendCommand("0A", 4500)
            val permanentCodes = Elm327Protocol.parseDtcResponse(permanentRaw, "4A")

            _connectionState.value = ConnectionState.Scanning(
                activeTargetLabel,
                activeType,
                "Зчитування VIN та параметрів ЕБУ…"
            )
            val vinRaw = runCatching { transport.sendCommand("0902", 4000) }.getOrDefault("")
            val vin = Elm327Protocol.parseVinResponse(vinRaw)

            val voltage = runCatching {
                Elm327Protocol.parseVoltageResponse(transport.sendCommand("ATRV", 2500))
            }.getOrNull()
            val rpm = runCatching {
                Elm327Protocol.parseRpmResponse(transport.sendCommand("010C", 2500))
            }.getOrNull()
            val coolant = runCatching {
                Elm327Protocol.parseCoolantTempResponse(transport.sendCommand("0105", 2500))
            }.getOrNull()
            val load = runCatching {
                Elm327Protocol.parsePercentagePid(transport.sendCommand("0104", 2500), "4104")
            }.getOrNull()
            val throttle = runCatching {
                Elm327Protocol.parsePercentagePid(transport.sendCommand("0111", 2500), "4111")
            }.getOrNull()

            val merged = LinkedHashMap<String, RawDtcEntry>()
            storedCodes.forEach { merged[it] = RawDtcEntry(it, DtcStatus.STORED) }
            pendingCodes.forEach { if (!merged.containsKey(it)) merged[it] = RawDtcEntry(it, DtcStatus.PENDING) }
            permanentCodes.forEach { if (!merged.containsKey(it)) merged[it] = RawDtcEntry(it, DtcStatus.PERMANENT) }

            _connectionState.value = ConnectionState.Connected(
                targetLabel = activeTargetLabel,
                type = activeType,
                adapterInfo = activeAdapterInfo,
                protocolName = activeProtocolName
            )

            Result.success(
                ObdScanResult(
                    dtcs = merged.values.toList(),
                    vin = vin,
                    telemetry = LiveTelemetry(
                        batteryVoltage = voltage,
                        engineRpm = rpm,
                        coolantTempC = coolant,
                        engineLoadPct = load,
                        throttlePct = throttle
                    ),
                    protocolName = activeProtocolName
                )
            )
        } catch (e: Throwable) {
            _connectionState.value = ConnectionState.Connected(
                targetLabel = activeTargetLabel,
                type = activeType,
                adapterInfo = activeAdapterInfo,
                protocolName = activeProtocolName
            )
            Result.failure(e)
        }
    }

    suspend fun clearDtcs(): Result<Boolean> = withContext(Dispatchers.IO) {
        val transport = activeTransport
        if (transport == null || !transport.isConnected) {
            return@withContext Result.failure(IllegalStateException("Адаптер не підключено"))
        }
        return@withContext try {
            val response = transport.sendCommand("04", 5000).uppercase()
            val ok = response.contains("44") || response.contains("OK")
            Result.success(ok)
        } catch (e: Throwable) {
            Result.failure(e)
        }
    }

    fun disconnect() {
        disconnectInternal()
        _connectionState.value = ConnectionState.Disconnected
    }

    private fun disconnectInternal() {
        runCatching { activeTransport?.disconnect() }
        activeTransport = null
    }

    private suspend fun initializeElm327(transport: ObdTransport): Pair<String, String?> {
        val resetResp = runCatching { transport.sendCommand("ATZ", 3500) }.getOrDefault("")
        delay(200)
        transport.sendCommand("ATE0", 2000) // Echo Off
        transport.sendCommand("ATL0", 2000) // Linefeeds Off
        transport.sendCommand("ATS0", 2000) // Spaces Off
        transport.sendCommand("ATH0", 2000) // Headers Off
        transport.sendCommand("ATSP0", 2500) // Auto Protocol (CAN 500kbps for Nissan Rogue)
        val protocol = runCatching {
            transport.sendCommand("ATDP", 2500)
                .replace("AUTO,", "")
                .trim()
                .takeIf { it.isNotBlank() && !it.contains("?") }
        }.getOrNull()

        val adapterVersion = resetResp
            .lines()
            .firstOrNull { it.uppercase().contains("ELM") || it.uppercase().contains("OBD") }
            ?.trim()
            ?: "ELM327 OBD-II"
        return adapterVersion to protocol
    }

    private fun mapConnectionErrorUk(error: Throwable, type: ConnectionType): String {
        val raw = error.message.orEmpty()
        return when (type) {
            ConnectionType.WIFI -> when {
                raw.contains("ECONNREFUSED", ignoreCase = true) ->
                    "Адаптер відхилив підключення. Перевірте порт TCP (зазвичай 35000)."
                raw.contains("timed out", ignoreCase = true) || raw.contains("ENETUNREACH", ignoreCase = true) ->
                    "Не вдалося зв'язатися з Wi-Fi адаптером. Переконайтесь, що телефон підключено до Wi-Fi мережі ELM327, а запалювання Nissan Rogue увімкнено."
                else -> "Помилка Wi-Fi підключення: ${raw.ifBlank { "немає відповіді від адаптера" }}"
            }
            ConnectionType.BLUETOOTH -> when {
                raw.contains("read failed", ignoreCase = true) || raw.contains("closed", ignoreCase = true) ->
                    "Не вдалося відкрити Bluetooth-канал. Перевірте, що адаптер вставлений у роз'єм OBD-II та увімкнено запалювання."
                else -> "Помилка Bluetooth: ${raw.ifBlank { "пристрій не відповідає" }}"
            }
        }
    }
}
