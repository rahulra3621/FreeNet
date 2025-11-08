package com.freenet.bluetooth

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothServerSocket
import android.bluetooth.BluetoothSocket
import android.content.Context
import android.os.Build
import com.freenet.util.EncryptionUtil
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.IOException
import java.util.*

class BluetoothManager(private val context: Context) {
    private val bluetoothAdapter: BluetoothAdapter? = BluetoothAdapter.getDefaultAdapter()
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    
    private val FREENET_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    private val APP_NAME = "FreeNet"
    private val MAX_CONNECTIONS = 10
    
    private val _discoveredDevices = MutableStateFlow<List<BluetoothDeviceInfo>>(emptyList())
    val discoveredDevices: StateFlow<List<BluetoothDeviceInfo>> = _discoveredDevices
    
    private val _connectedDevices = MutableStateFlow<List<BluetoothDeviceInfo>>(emptyList())
    val connectedDevices: StateFlow<List<BluetoothDeviceInfo>> = _connectedDevices
    
    private val _receivedMessages = MutableStateFlow<String?>(null)
    val receivedMessages: StateFlow<String?> = _receivedMessages
    
    private val activeConnections = mutableListOf<BluetoothSocket>()
    private val activeServerSocket: BluetoothServerSocket? = null
    private var isScanning = false
    private var isAccepting = false
    
    private val messageHistory = mutableSetOf<String>() // For deduplication
    
    fun isBluetoothSupported(): Boolean = bluetoothAdapter != null
    
    fun isBluetoothEnabled(): Boolean = bluetoothAdapter?.isEnabled == true
    
    fun getBluetoothAdapter(): BluetoothAdapter? = bluetoothAdapter
    
    fun startDiscovery() {
        if (!isBluetoothEnabled() || isScanning) return
        
        isScanning = true
        scope.launch {
            try {
                bluetoothAdapter?.startDiscovery()
                delay(12000) // Scan for 12 seconds
                bluetoothAdapter?.cancelDiscovery()
                isScanning = false
            } catch (e: Exception) {
                isScanning = false
            }
        }
    }
    
    fun stopDiscovery() {
        bluetoothAdapter?.cancelDiscovery()
        isScanning = false
    }
    
    fun addDiscoveredDevice(device: BluetoothDevice) {
        if (device.name?.contains(APP_NAME, ignoreCase = true) != true) return
        
        val deviceInfo = BluetoothDeviceInfo(
            device = device,
            name = device.name ?: "Unknown Device",
            address = device.address
        )
        
        val currentDevices = _discoveredDevices.value.toMutableList()
        if (!currentDevices.any { it.address == device.address }) {
            currentDevices.add(deviceInfo)
            _discoveredDevices.value = currentDevices
        }
    }
    
    suspend fun connectToDevice(deviceInfo: BluetoothDeviceInfo): Boolean {
        if (activeConnections.size >= MAX_CONNECTIONS) return false
        
        return withContext(Dispatchers.IO) {
            try {
                val device = deviceInfo.device
                
                // Cancel discovery before connecting
                bluetoothAdapter?.cancelDiscovery()
                
                val socket = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    device.createRfcommSocketToServiceRecord(FREENET_UUID)
                } else {
                    @Suppress("DEPRECATION")
                    device.createRfcommSocketToServiceRecord(FREENET_UUID)
                }
                
                socket.connect()
                
                if (socket.isConnected) {
                    activeConnections.add(socket)
                    val updatedDevice = deviceInfo.copy(
                        isConnected = true,
                        connectionStatus = ConnectionStatus.CONNECTED
                    )
                    
                    val currentDevices = _connectedDevices.value.toMutableList()
                    if (!currentDevices.any { it.address == deviceInfo.address }) {
                        currentDevices.add(updatedDevice)
                        _connectedDevices.value = currentDevices
                    }
                    
                    // Start listening for messages from this device
                    startListening(socket)
                    true
                } else {
                    false
                }
            } catch (e: Exception) {
                false
            }
        }
    }
    
    fun startAcceptingConnections() {
        if (isAccepting) return
        
        isAccepting = true
        scope.launch {
            try {
                val serverSocket = bluetoothAdapter?.listenUsingRfcommWithServiceRecord(
                    APP_NAME,
                    FREENET_UUID
                )
                
                while (isAccepting && activeConnections.size < MAX_CONNECTIONS) {
                    try {
                        val socket = serverSocket?.accept()
                        socket?.let {
                            activeConnections.add(it)
                            startListening(it)
                            
                            val device = it.remoteDevice
                            val deviceInfo = BluetoothDeviceInfo(
                                device = device,
                                name = device.name ?: "Unknown Device",
                                address = device.address,
                                isConnected = true,
                                connectionStatus = ConnectionStatus.CONNECTED
                            )
                            
                            val currentDevices = _connectedDevices.value.toMutableList()
                            if (!currentDevices.any { it.address == deviceInfo.address }) {
                                currentDevices.add(deviceInfo)
                                _connectedDevices.value = currentDevices
                            }
                        }
                    } catch (e: IOException) {
                        break
                    }
                }
                serverSocket?.close()
            } catch (e: Exception) {
                isAccepting = false
            }
        }
    }
    
    private fun startListening(socket: BluetoothSocket) {
        scope.launch {
            val buffer = ByteArray(1024)
            try {
                while (socket.isConnected) {
                    val bytes = socket.inputStream.read(buffer)
                    if (bytes > 0) {
                        val encryptedData = buffer.sliceArray(0 until bytes)
                        val decryptedMessage = try {
                            EncryptionUtil.decrypt(encryptedData, context)
                        } catch (e: Exception) {
                            String(encryptedData, Charsets.UTF_8) // Fallback to plain text
                        }
                        
                        // Check for message deduplication
                        val messageHash = decryptedMessage.hashCode().toString()
                        if (!messageHistory.contains(messageHash)) {
                            messageHistory.add(messageHash)
                            _receivedMessages.value = decryptedMessage
                            
                            // Forward message to other connected devices
                            forwardMessage(decryptedMessage, socket)
                        }
                    }
                }
            } catch (e: Exception) {
                // Connection lost
                activeConnections.remove(socket)
                updateConnectionStatus(socket.remoteDevice.address, ConnectionStatus.DISCONNECTED)
            }
        }
    }
    
    suspend fun sendMessage(message: String): Boolean {
        if (activeConnections.isEmpty()) return false
        
        val messageHash = message.hashCode().toString()
        messageHistory.add(messageHash)
        
        val encryptedMessage = try {
            EncryptionUtil.encrypt(message, context)
        } catch (e: Exception) {
            message.toByteArray(Charsets.UTF_8) // Fallback to plain text
        }
        
        var successCount = 0
        activeConnections.forEach { socket ->
            try {
                if (socket.isConnected) {
                    socket.outputStream.write(encryptedMessage)
                    socket.outputStream.flush()
                    successCount++
                }
            } catch (e: Exception) {
                activeConnections.remove(socket)
                updateConnectionStatus(socket.remoteDevice.address, ConnectionStatus.DISCONNECTED)
            }
        }
        
        return successCount > 0
    }
    
    private suspend fun forwardMessage(message: String, excludeSocket: BluetoothSocket) {
        val encryptedMessage = try {
            EncryptionUtil.encrypt(message, context)
        } catch (e: Exception) {
            message.toByteArray(Charsets.UTF_8)
        }
        
        activeConnections.forEach { socket ->
            if (socket != excludeSocket && socket.isConnected) {
                try {
                    socket.outputStream.write(encryptedMessage)
                    socket.outputStream.flush()
                } catch (e: Exception) {
                    activeConnections.remove(socket)
                    updateConnectionStatus(socket.remoteDevice.address, ConnectionStatus.DISCONNECTED)
                }
            }
        }
    }
    
    private fun updateConnectionStatus(address: String, status: ConnectionStatus) {
        val currentDevices = _connectedDevices.value.toMutableList()
        val index = currentDevices.indexOfFirst { it.address == address }
        if (index >= 0) {
            currentDevices[index] = currentDevices[index].copy(
                connectionStatus = status,
                isConnected = status == ConnectionStatus.CONNECTED
            )
            _connectedDevices.value = currentDevices
        }
    }
    
    fun disconnectAll() {
        activeConnections.forEach { socket ->
            try {
                socket.close()
            } catch (e: Exception) {
                // Ignore
            }
        }
        activeConnections.clear()
        _connectedDevices.value = emptyList()
        isAccepting = false
    }
    
    fun cleanup() {
        disconnectAll()
        scope.cancel()
    }
}

