package ca.guelphrobotics.robotarm

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import ca.guelphrobotics.robotarm.bluetooth.BluetoothService

class MainViewModel : ViewModel() {

    var bluetoothService: BluetoothService? = null

    private val _isConnected = MutableLiveData(false)
    val isConnected: LiveData<Boolean> = _isConnected

    fun setConnected(connected: Boolean) {
        _isConnected.value = connected
    }
}
