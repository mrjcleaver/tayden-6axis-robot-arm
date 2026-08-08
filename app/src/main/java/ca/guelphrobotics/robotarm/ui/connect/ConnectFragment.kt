package ca.guelphrobotics.robotarm.ui.connect

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import ca.guelphrobotics.robotarm.MainViewModel
import ca.guelphrobotics.robotarm.databinding.FragmentConnectBinding

class ConnectFragment : Fragment() {

    private var _binding: FragmentConnectBinding? = null
    private val binding get() = _binding!!

    private val mainVm: MainViewModel by activityViewModels()
    private val vm: ConnectViewModel by activityViewModels()
    private lateinit var adapter: DeviceAdapter

    private val permLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        if (grants.values.all { it }) vm.loadPairedDevices()
        else binding.tvStatus.text = "Bluetooth permission denied"
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentConnectBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        adapter = DeviceAdapter { device ->
            mainVm.bluetoothService?.let { svc ->
                vm.connect(device, svc)
            }
        }
        binding.rvDevices.adapter = adapter

        vm.pairedDevices.observe(viewLifecycleOwner) { devices ->
            adapter.submitList(devices)
            binding.tvEmpty.visibility = if (devices.isEmpty()) View.VISIBLE else View.GONE
        }

        vm.status.observe(viewLifecycleOwner) { binding.tvStatus.text = it }

        vm.isConnecting.observe(viewLifecycleOwner) { connecting ->
            binding.progressBar.visibility = if (connecting) View.VISIBLE else View.GONE
        }

        vm.isConnected.observe(viewLifecycleOwner) { connected ->
            binding.btnDisconnect.visibility = if (connected) View.VISIBLE else View.GONE
        }

        binding.btnDisconnect.setOnClickListener {
            mainVm.bluetoothService?.let { vm.disconnect(it) }
        }

        requestPermissionsAndLoad()
    }

    override fun onResume() {
        super.onResume()
        mainVm.bluetoothService?.let { vm.syncState(it) }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun requestPermissionsAndLoad() {
        val needed = bluetoothPermissions().filter {
            ContextCompat.checkSelfPermission(requireContext(), it) !=
                    PackageManager.PERMISSION_GRANTED
        }
        if (needed.isEmpty()) {
            vm.loadPairedDevices()
        } else {
            permLauncher.launch(needed.toTypedArray())
        }
    }

    private fun bluetoothPermissions(): List<String> =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            listOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT
            )
        } else {
            listOf(
                Manifest.permission.BLUETOOTH,
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        }
}
