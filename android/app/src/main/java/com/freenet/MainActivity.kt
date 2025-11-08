package com.freenet

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.freenet.adapter.DeviceAdapter
import com.freenet.adapter.MessageAdapter
import com.freenet.databinding.ActivityMainBinding
import com.freenet.viewmodel.MainViewModel
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()
    
    private lateinit var deviceAdapter: DeviceAdapter
    private lateinit var messageAdapter: MessageAdapter
    
    private val requestBluetoothEnable = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            startBluetoothDiscovery()
        } else {
            Toast.makeText(this, "Bluetooth is required for FreeNet", Toast.LENGTH_LONG).show()
        }
    }
    
    private val requestPermissions = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.all { it.value }
        if (allGranted) {
            checkBluetoothAndStart()
        } else {
            Toast.makeText(this, "Permissions are required for FreeNet to work", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setSupportActionBar(binding.toolbar)
        
        setupRecyclerViews()
        setupClickListeners()
        observeViewModel()
        
        checkPermissions()
    }
    
    private fun setupRecyclerViews() {
        deviceAdapter = DeviceAdapter { deviceInfo ->
            viewModel.connectToDevice(deviceInfo)
        }
        binding.devicesRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.devicesRecyclerView.adapter = deviceAdapter
        
        messageAdapter = MessageAdapter()
        binding.messagesRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.messagesRecyclerView.adapter = messageAdapter
    }
    
    private fun setupClickListeners() {
        binding.sendButton.setOnClickListener {
            val message = binding.messageEditText.text.toString().trim()
            if (message.isNotEmpty()) {
                viewModel.sendMessage(message)
                binding.messageEditText.text?.clear()
            }
        }
        
        binding.syncButton.setOnClickListener {
            viewModel.syncNews()
        }
        
        binding.fab.setOnClickListener {
            startBluetoothDiscovery()
        }
    }
    
    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.discoveredDevices.collect { devices ->
                deviceAdapter.submitList(devices)
            }
        }
        
        lifecycleScope.launch {
            viewModel.connectedDevices.collect { devices ->
                binding.statusText.text = "Connected devices: ${devices.size}"
            }
        }
        
        lifecycleScope.launch {
            viewModel.messages.collect { messages ->
                messageAdapter.submitList(messages)
            }
        }
        
        lifecycleScope.launch {
            viewModel.statusMessage.collect { message ->
                if (message.isNotEmpty()) {
                    Toast.makeText(this@MainActivity, message, Toast.LENGTH_SHORT).show()
                }
            }
        }
        
        lifecycleScope.launch {
            viewModel.isLoading.collect { isLoading ->
                binding.sendButton.isEnabled = !isLoading
                binding.syncButton.isEnabled = !isLoading
            }
        }
    }
    
    private fun checkPermissions() {
        val permissions = mutableListOf<String>()
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            permissions.add(Manifest.permission.BLUETOOTH_SCAN)
            permissions.add(Manifest.permission.BLUETOOTH_CONNECT)
            permissions.add(Manifest.permission.BLUETOOTH_ADVERTISE)
        } else {
            permissions.add(Manifest.permission.BLUETOOTH)
            permissions.add(Manifest.permission.BLUETOOTH_ADMIN)
        }
        
        permissions.add(Manifest.permission.ACCESS_FINE_LOCATION)
        permissions.add(Manifest.permission.ACCESS_COARSE_LOCATION)
        
        val permissionsToRequest = permissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        
        if (permissionsToRequest.isNotEmpty()) {
            requestPermissions.launch(permissionsToRequest.toTypedArray())
        } else {
            checkBluetoothAndStart()
        }
    }
    
    private fun checkBluetoothAndStart() {
        if (!viewModel.isBluetoothSupported()) {
            Toast.makeText(this, "Bluetooth is not supported on this device", Toast.LENGTH_LONG).show()
            return
        }
        
        if (!viewModel.isBluetoothEnabled()) {
            val enableBluetoothIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
            requestBluetoothEnable.launch(enableBluetoothIntent)
        } else {
            startBluetoothDiscovery()
        }
    }
    
    private fun startBluetoothDiscovery() {
        viewModel.startDiscovery()
    }
}

