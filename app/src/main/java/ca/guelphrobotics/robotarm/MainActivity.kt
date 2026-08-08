package ca.guelphrobotics.robotarm

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import ca.guelphrobotics.robotarm.bluetooth.BluetoothService
import ca.guelphrobotics.robotarm.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val mainVm: MainViewModel by viewModels()

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName, binder: IBinder) {
            val svc = (binder as BluetoothService.LocalBinder).getService()
            mainVm.bluetoothService = svc
        }

        override fun onServiceDisconnected(name: ComponentName) {
            mainVm.bluetoothService = null
            mainVm.setConnected(false)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHost = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHost.navController
        binding.bottomNav.setupWithNavController(navController)

        mainVm.isConnected.observe(this) { connected ->
            binding.tvConnectionStatus.text = if (connected) "Connected" else "Disconnected"
            binding.tvConnectionStatus.setTextColor(
                getColor(if (connected) R.color.connected_green else R.color.disconnected_red)
            )
        }
    }

    override fun onStart() {
        super.onStart()
        Intent(this, BluetoothService::class.java).also { intent ->
            bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
        }
    }

    override fun onStop() {
        super.onStop()
        unbindService(serviceConnection)
        mainVm.bluetoothService = null
    }
}
