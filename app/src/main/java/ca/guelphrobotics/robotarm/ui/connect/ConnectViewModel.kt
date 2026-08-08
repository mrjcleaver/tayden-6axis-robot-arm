package ca.guelphrobotics.robotarm.ui.connect

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import ca.guelphrobotics.robotarm.bluetooth.BluetoothService

class ConnectViewModel : ViewModel() {

    private val _pairedDevices = MutableLiveData<List<BluetoothDevice>>(emptyList())
    val pairedDevices: LiveData<List<BluetoothDevice>> = _pairedDevices

    private val _status = MutableLiveData<String>("Disconnected")
    val status: LiveData<String> = _status

    private val _isConnected = MutableLiveData(false)
    val isConnected: LiveData<Boolean> = _isConnected

    private val _isConnecting = MutableLiveData(false)
    val isConnecting: LiveData<Boolean> = _isConnecting

    @SuppressLint("MissingPermission")
    fun loadPairedDevices() {
        val adapter = BluetoothAdapter.getDefaultAdapter() ?: return
        if (!adapter.isEnabled) {
            _status.value = "Bluetooth is off - please enable it"
            return
        }
        _pairedDevices.value = adapter.bondedDevices?.toList() ?: emptyList()
    }

    fun connect(device: BluetoothDevice, service: BluetoothService) {
        _isConnecting.value = true
        _status.value = "Connecting to ${device.name ?: device.address}..."
        service.connect(device) { success, error ->
            _isConnecting.value = false
            if (success) {
                _isConnected.value = true
                _status.value = "Connected to ${device.name ?: device.address}"
            } else {
                _isConnected.value = false
                _status.value = "Failed: $error"
            }
        }
    }

    fun disconnect(service: BluetoothService) {
        service.disconnect()
        _isConnected.value = false
        _status.value = "Disconnected"
    }

    fun syncState(service: BluetoothService) {
        val connected = service.isConnected()
        _isConnected.value = connected
        if (!connected && _isConnected.value == true) {
            _status.value = "Disconnected"
        }
    }
}
