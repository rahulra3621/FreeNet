package com.freenet.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.freenet.bluetooth.BluetoothDeviceInfo
import com.freenet.bluetooth.ConnectionStatus
import com.freenet.databinding.ItemDeviceBinding

class DeviceAdapter(
    private val onDeviceClick: (BluetoothDeviceInfo) -> Unit
) : ListAdapter<BluetoothDeviceInfo, DeviceAdapter.DeviceViewHolder>(DeviceDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DeviceViewHolder {
        val binding = ItemDeviceBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return DeviceViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DeviceViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class DeviceViewHolder(
        private val binding: ItemDeviceBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(deviceInfo: BluetoothDeviceInfo) {
            binding.deviceName.text = deviceInfo.name
            binding.deviceAddress.text = deviceInfo.address
            
            val statusText = when (deviceInfo.connectionStatus) {
                ConnectionStatus.CONNECTED -> "Connected"
                ConnectionStatus.CONNECTING -> "Connecting..."
                ConnectionStatus.DISCONNECTED -> "Tap to connect"
                ConnectionStatus.ERROR -> "Error"
            }
            binding.deviceStatus.text = statusText
            
            binding.root.setOnClickListener {
                if (deviceInfo.connectionStatus == ConnectionStatus.DISCONNECTED) {
                    onDeviceClick(deviceInfo)
                }
            }
        }
    }

    class DeviceDiffCallback : DiffUtil.ItemCallback<BluetoothDeviceInfo>() {
        override fun areItemsTheSame(
            oldItem: BluetoothDeviceInfo,
            newItem: BluetoothDeviceInfo
        ): Boolean = oldItem.address == newItem.address

        override fun areContentsTheSame(
            oldItem: BluetoothDeviceInfo,
            newItem: BluetoothDeviceInfo
        ): Boolean = oldItem == newItem
    }
}

