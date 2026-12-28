package com.example.obd

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.net.InetSocketAddress
import java.net.Socket
import java.util.UUID

interface ObdTransport {
    val isConnected: Boolean
    suspend fun connect()
    suspend fun sendCommand(command: String, timeoutMs: Int = 3500): String
    fun disconnect()
}

/**
 * Real TCP Socket transport for Wi-Fi ELM327 OBD-II adapters (standard 192.168.0.10:35000).
 * Attempts to bind to the active Wi-Fi network so requests route to the OBD-II hotspot even
 * when mobile cellular data is enabled on the phone.
 */
class WifiElm327Transport(
    private val context: Context,
    private val host: String,
    private val port: Int
) : ObdTransport {

    private var socket: Socket? = null
    private var input: InputStream? = null
    private var output: OutputStream? = null

    override val isConnected: Boolean
        get() = socket?.isConnected == true && socket?.isClosed == false

    override suspend fun connect() = withContext(Dispatchers.IO) {
        disconnect()
        val createdSocket = createWifiBoundSocket()
        createdSocket.soTimeout = 4000
        createdSocket.connect(InetSocketAddress(host.trim(), port), 4500)
        socket = createdSocket
        input = createdSocket.getInputStream()
        output = createdSocket.getOutputStream()
    }

    private fun createWifiBoundSocket(): Socket {
        return try {
            val cm = context.getSystemService(ConnectivityManager::class.java)
            val wifiNetwork = cm?.allNetworks?.firstOrNull { network ->
                val caps = cm.getNetworkCapabilities(network)
                caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
            }
            wifiNetwork?.socketFactory?.createSocket() ?: Socket()
        } catch (_: Throwable) {
            Socket()
        }
    }

    override suspend fun sendCommand(command: String, timeoutMs: Int): String =
        withContext(Dispatchers.IO) {
            val activeSocket = socket ?: throw IOException("Wi-Fi сокет не підключено")
            val outStream = output ?: throw IOException("Вихідний потік недоступний")
            val inStream = input ?: throw IOException("Вхідний потік недоступний")

            activeSocket.soTimeout = timeoutMs
            // Drain stale bytes if any
            while (inStream.available() > 0) {
                inStream.read()
            }

            outStream.write("$command\r".toByteArray(Charsets.US_ASCII))
            outStream.flush()

            readUntilPrompt(inStream, timeoutMs.toLong())
        }

    override fun disconnect() {
        runCatching { input?.close() }
        runCatching { output?.close() }
        runCatching { socket?.close() }
        input = null
        output = null
        socket = null
    }
}

/**
 * Real Bluetooth Classic SPP (RFCOMM) transport for Bluetooth ELM327 / Vgate / OBDLink adapters.
 */
class BluetoothElm327Transport(
    private val adapter: BluetoothAdapter,
    private val device: BluetoothDevice
) : ObdTransport {

    private var socket: BluetoothSocket? = null
    private var input: InputStream? = null
    private var output: OutputStream? = null

    override val isConnected: Boolean
        get() = socket?.isConnected == true

    @SuppressLint("MissingPermission")
    override suspend fun connect() = withContext(Dispatchers.IO) {
        disconnect()
        runCatching {
            if (adapter.isDiscovering) {
                adapter.cancelDiscovery()
            }
        }
        val rfcommSocket = try {
            val primary = device.createRfcommSocketToServiceRecord(SPP_UUID)
            primary.connect()
            primary
        } catch (primaryError: IOException) {
            // Common fallback for ELM327 v1.5 / v2.1 clones that fail SDP lookup
            try {
                val fallback = device.createInsecureRfcommSocketToServiceRecord(SPP_UUID)
                fallback.connect()
                fallback
            } catch (_: IOException) {
                throw primaryError
            }
        }
        socket = rfcommSocket
        input = rfcommSocket.inputStream
        output = rfcommSocket.outputStream
    }

    override suspend fun sendCommand(command: String, timeoutMs: Int): String =
        withContext(Dispatchers.IO) {
            val outStream = output ?: throw IOException("Bluetooth потік не підключено")
            val inStream = input ?: throw IOException("Bluetooth вхідний потік недоступний")

            while (inStream.available() > 0) {
                inStream.read()
            }

            outStream.write("$command\r".toByteArray(Charsets.US_ASCII))
            outStream.flush()

            readUntilPrompt(inStream, timeoutMs.toLong())
        }

    override fun disconnect() {
        runCatching { input?.close() }
        runCatching { output?.close() }
        runCatching { socket?.close() }
        input = null
        output = null
        socket = null
    }

    companion object {
        val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    }
}

private fun readUntilPrompt(input: InputStream, timeoutMs: Long): String {
    val buffer = StringBuilder()
    val deadline = System.currentTimeMillis() + timeoutMs
    val chunk = ByteArray(256)

    while (System.currentTimeMillis() < deadline) {
        val available = try {
            input.available()
        } catch (_: IOException) {
            0
        }
        if (available > 0) {
            val count = input.read(chunk, 0, minOf(chunk.size, available))
            if (count <= 0) break
            val text = String(chunk, 0, count, Charsets.US_ASCII)
            buffer.append(text)
            if (text.contains('>')) {
                break
            }
        } else {
            try {
                Thread.sleep(25)
            } catch (_: InterruptedException) {
                break
            }
        }
    }
    return buffer.toString().replace(">", "").trim()
}
