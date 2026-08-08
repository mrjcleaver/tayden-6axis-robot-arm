package ca.guelphrobotics.robotarm.ui.connect

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import ca.guelphrobotics.robotarm.databinding.ItemDeviceBinding

class DeviceAdapter(
    private val onDeviceClick: (BluetoothDevice) -> Unit
) : ListAdapter<BluetoothDevice, DeviceAdapter.VH>(DIFF) {

    inner class VH(private val binding: ItemDeviceBinding) :
        RecyclerView.ViewHolder(binding.root) {

        @SuppressLint("MissingPermission")
        fun bind(device: BluetoothDevice) {
            binding.tvDeviceName.text = device.name ?: "Unknown"
            binding.tvDeviceAddress.text = device.address
            binding.root.setOnClickListener { onDeviceClick(device) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemDeviceBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(getItem(position))
    }

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<BluetoothDevice>() {
            override fun areItemsTheSame(a: BluetoothDevice, b: BluetoothDevice) =
                a.address == b.address
            override fun areContentsTheSame(a: BluetoothDevice, b: BluetoothDevice) =
                a.address == b.address
        }
    }
}
