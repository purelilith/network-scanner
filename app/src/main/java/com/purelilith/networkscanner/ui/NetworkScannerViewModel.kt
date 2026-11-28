package com.purelilith.networkscanner.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.purelilith.networkscanner.data.base.AppDatabase
import com.purelilith.networkscanner.data.base.DeviceEntity
import com.purelilith.networkscanner.data.base.ScanEntity
import com.purelilith.networkscanner.data.base.ScanRepository
import com.purelilith.networkscanner.data.scanner.DeviceInfo
import com.purelilith.networkscanner.data.scanner.NetworkScanner
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class NetworkScannerViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ScanRepository(AppDatabase.get(application))

    private val _devices = MutableStateFlow<List<DeviceInfo>>(emptyList())
    val devices: StateFlow<List<DeviceInfo>> = _devices.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _lastScanTime = MutableStateFlow<Long?>(null)
    val lastScanTime: StateFlow<Long?> = _lastScanTime.asStateFlow()

    private val _selectedScanDevices = MutableStateFlow<List<DeviceEntity>>(emptyList())
    val selectedScanDevices: StateFlow<List<DeviceEntity>> = _selectedScanDevices.asStateFlow()

    private val selectedDetailsDeviceKey = MutableStateFlow<String?>(null)

    val selectedDeviceSeenTimes: StateFlow<List<Long>> = selectedDetailsDeviceKey
        .flatMapLatest { key ->
            if (key == null) flowOf(emptyList()) else repository.getSeenTimes(key)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val knownDevices: StateFlow<List<DeviceEntity>> = repository.observeDevices()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val ignoredDevices: StateFlow<List<DeviceEntity>> = repository.observeIgnoredDevices()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val scanHistory: StateFlow<List<ScanEntity>> = repository.observeScans()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun startScan() {
        if (_isScanning.value) return
        viewModelScope.launch {
            _isScanning.value = true
            try {
                val startedAt = System.currentTimeMillis()
                val found = NetworkScanner.scan(getApplication<Application>())
                val finishedAt = System.currentTimeMillis()

                val ignoredKeys = repository.getIgnoredKeys()

                val cleanedFound = found.filter { device ->
                    val key = repository.deviceKey(device)
                    key !in ignoredKeys && "ip:${device.ip}" !in ignoredKeys
                }

                _devices.value = cleanedFound

                if (cleanedFound.isNotEmpty()) {
                    repository.saveScan(cleanedFound, startedAt, finishedAt)
                }
                _lastScanTime.value = finishedAt
            } finally {
                _isScanning.value = false
            }
        }
    }

    fun selectDeviceForDetails(deviceKey: String?) {
        selectedDetailsDeviceKey.value = deviceKey
    }

    fun updateCustomName(deviceKey: String, newName: String) {
        viewModelScope.launch {
            repository.updateCustomName(deviceKey, newName)
        }
    }

    fun loadDevicesForScan(scanId: Long) {
        viewModelScope.launch {
            _selectedScanDevices.value = repository.getDevicesInScan(scanId)
        }
    }

    fun deleteScan(scanId: Long) {
        viewModelScope.launch {
            repository.deleteScan(scanId)
        }
    }

    fun deleteAllScans() {
        viewModelScope.launch {
            repository.deleteAllScans()
        }
    }

    fun updateDeviceType(deviceKey: String, newType: String) {
        viewModelScope.launch {
            repository.updateDeviceType(deviceKey, newType)
        }
    }

    fun setDeviceIgnored(deviceKey: String, ignored: Boolean) {
        viewModelScope.launch {
            repository.setIgnoredStatus(deviceKey, ignored)
        }
    }

    fun deleteDevice(deviceKey: String) {
        viewModelScope.launch {
            repository.deleteDevice(deviceKey)
        }
    }

    fun deleteAllDevices() {
        viewModelScope.launch {
            repository.deleteAllDevices()
        }
    }
}

fun formatLastScanTime(lastTime: Long?, now: Long = System.currentTimeMillis()): String {
    if (lastTime == null) return "Сеть ещё не сканировали"

    val minutes = (now - lastTime) / 60_000
    return when {
        minutes < 1 -> "Только что"
        minutes < 60 -> "$minutes ${pluralRu(minutes, "минуту", "минуты", "минут")} назад"
        minutes < 24 * 60 -> {
            val hours = minutes / 60
            "$hours ${pluralRu(hours, "час", "часа", "часов")} назад"
        }
        else -> {
            val days = minutes / (24 * 60)
            "$days ${pluralRu(days, "день", "дня", "дней")} назад"
        }
    }
}

private fun pluralRu(n: Long, one: String, few: String, many: String): String {
    val lastDigit = n % 10
    val lastTwoDigits = n % 100
    return when {
        lastTwoDigits in 11L..14L -> many
        lastDigit == 1L -> one
        lastDigit in 2L..4L -> few
        else -> many
    }
}