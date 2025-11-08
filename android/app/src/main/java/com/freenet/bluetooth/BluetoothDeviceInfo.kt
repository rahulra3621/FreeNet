package com.freenet.bluetooth

import android.bluetooth.BluetoothDevice

data class BluetoothDeviceInfo(
    val device: BluetoothDevice,
    val name: String,
    val address: String,
    var isConnected: Boolean = false,
    var connectionStatus: ConnectionStatus = ConnectionStatus.DISCONNECTED
)

enum class ConnectionStatus {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    ERROR
}

