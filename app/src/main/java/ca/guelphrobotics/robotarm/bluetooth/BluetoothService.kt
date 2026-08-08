package ca.guelphrobotics.robotarm.bluetooth

import android.annotation.SuppressLint
import android.app.Service
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import android.util.Log
import kotlinx.coroutines.*
import java.io.IOException
import java.util.UUID

class BluetoothService : Service() {

    private val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    private val binder = LocalBinder()
    private var socket: BluetoothSocket? = null
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile var state: State = State.Disconnected
        private set

    enum class State { Disconnected, Connecting, Connected, Error }

    inner class LocalBinder : Binder() {
        fun getService(): BluetoothService = this@BluetoothService
    }

    override fun onBind(intent: Intent): IBinder = binder

    @SuppressLint("MissingPermission")
    fun connect(device: BluetoothDevice, onResult: (Boolean, String?) -> Unit) {
        if (state == State.Connecting || state == State.Connected) {
            disconnect()
        }
        state = State.Connecting

        serviceScope.launch {
            try {
                val s = device.createRfcommSocketToServiceRecord(SPP_UUID)
                BluetoothAdapter.getDefaultAdapter()?.cancelDiscovery()
                s.connect()
                socket = s
                state = State.Connected
                withContext(Dispatchers.Main) { onResult(true, null) }
            } catch (e: IOException) {
                Log.e(TAG, "connect failed", e)
                state = State.Error
                safeCloseSocket()
                withContext(Dispatchers.Main) { onResult(false, e.message) }
            }
        }
    }

    fun sendPacket(bytes: ByteArray) {
        val s = socket ?: return
        serviceScope.launch {
            try {
                s.outputStream.write(bytes)
                s.outputStream.flush()
            } catch (e: IOException) {
                Log.e(TAG, "send failed", e)
                state = State.Error
                safeCloseSocket()
            }
        }
    }

    fun disconnect() {
        state = State.Disconnected
        safeCloseSocket()
    }

    fun isConnected(): Boolean = state == State.Connected

    private fun safeCloseSocket() {
        try { socket?.close() } catch (_: IOException) {}
        socket = null
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
        safeCloseSocket()
    }

    companion object {
        private const val TAG = "BluetoothService"
    }
}
