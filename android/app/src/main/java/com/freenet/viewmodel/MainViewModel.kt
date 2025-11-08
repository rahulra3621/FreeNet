package com.freenet.viewmodel

import android.app.Application
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.freenet.bluetooth.BluetoothManager
import com.freenet.bluetooth.ConnectionStatus
import com.freenet.data.AppDatabase
import com.freenet.data.Message
import com.freenet.network.NewsApiClient
import com.freenet.network.NewsApiService
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val bluetoothManager = BluetoothManager(application)
    private val database = AppDatabase.getDatabase(application)
    private val messageDao = database.messageDao()
    
    private var newsApiService: NewsApiService? = null
    private val newsApiKey = "YOUR_NEWS_API_KEY_HERE" // Replace with actual API key
    
    val messages: StateFlow<List<Message>> = messageDao.getAllMessages()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    val discoveredDevices = bluetoothManager.discoveredDevices
    val connectedDevices = bluetoothManager.connectedDevices
    val receivedMessages = bluetoothManager.receivedMessages
    
    private val _statusMessage = MutableStateFlow<String>("")
    val statusMessage: StateFlow<String> = _statusMessage
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading
    
    init {
        newsApiService = NewsApiClient.create(newsApiKey)
        
        // Listen for received messages
        viewModelScope.launch {
            receivedMessages.collect { message ->
                message?.let {
                    saveMessage(it, isReceived = true)
                    _statusMessage.value = "Message received: $it"
                }
            }
        }
        
        // Setup Bluetooth discovery receiver
        setupBluetoothReceiver()
        
        // Start accepting connections
        bluetoothManager.startAcceptingConnections()
    }
    
    private fun setupBluetoothReceiver() {
        val filter = IntentFilter().apply {
            addAction(BluetoothDevice.ACTION_FOUND)
            addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)
        }
        
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                when (intent?.action) {
                    BluetoothDevice.ACTION_FOUND -> {
                        val device: BluetoothDevice? = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                        device?.let { bluetoothManager.addDiscoveredDevice(it) }
                    }
                }
            }
        }
        
        getApplication<Application>().registerReceiver(receiver, filter)
    }
    
    fun startDiscovery() {
        if (bluetoothManager.isBluetoothEnabled()) {
            bluetoothManager.startDiscovery()
            _statusMessage.value = "Scanning for devices..."
        } else {
            _statusMessage.value = "Please enable Bluetooth"
        }
    }
    
    fun connectToDevice(deviceInfo: com.freenet.bluetooth.BluetoothDeviceInfo) {
        viewModelScope.launch {
            _isLoading.value = true
            val success = bluetoothManager.connectToDevice(deviceInfo)
            _isLoading.value = false
            
            if (success) {
                _statusMessage.value = "Connected to ${deviceInfo.name}"
            } else {
                _statusMessage.value = "Failed to connect to ${deviceInfo.name}"
            }
        }
    }
    
    fun sendMessage(content: String) {
        if (content.isBlank()) return
        
        viewModelScope.launch {
            _isLoading.value = true
            val success = bluetoothManager.sendMessage(content)
            _isLoading.value = false
            
            if (success) {
                saveMessage(content, isReceived = false)
                _statusMessage.value = "Message sent successfully"
            } else {
                _statusMessage.value = "No devices connected"
            }
        }
    }
    
    private suspend fun saveMessage(content: String, isReceived: Boolean) {
        val message = Message(
            content = content,
            isReceived = isReceived
        )
        messageDao.insertMessage(message)
    }
    
    fun syncNews() {
        viewModelScope.launch {
            _isLoading.value = true
            _statusMessage.value = "Syncing news..."
            
            try {
                val newsService = newsApiService
                if (newsService != null) {
                    val response = newsService.getTopHeadlines(apiKey = newsApiKey)
                    
                    if (response.status == "ok" && response.articles.isNotEmpty()) {
                        val newsMessages = response.articles.take(5).map { article ->
                            "${article.title}\n${article.description ?: ""}"
                        }
                        
                        newsMessages.forEach { newsContent ->
                            saveMessage(newsContent, isReceived = false)
                            bluetoothManager.sendMessage(newsContent)
                        }
                        
                        _statusMessage.value = "Synced ${newsMessages.size} news articles"
                    } else {
                        _statusMessage.value = "No news available"
                    }
                } else {
                    _statusMessage.value = "News API not configured"
                }
            } catch (e: Exception) {
                _statusMessage.value = "Failed to sync news: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun isBluetoothEnabled(): Boolean = bluetoothManager.isBluetoothEnabled()
    
    fun isBluetoothSupported(): Boolean = bluetoothManager.isBluetoothSupported()
    
    override fun onCleared() {
        super.onCleared()
        bluetoothManager.cleanup()
    }
}

