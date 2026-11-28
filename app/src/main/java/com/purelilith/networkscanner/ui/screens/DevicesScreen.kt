package com.purelilith.networkscanner.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.purelilith.networkscanner.R
import com.purelilith.networkscanner.data.scanner.DeviceType
import com.purelilith.networkscanner.ui.NetworkScannerViewModel
import com.purelilith.networkscanner.ui.components.DeviceRow
import com.purelilith.networkscanner.ui.components.EmptyState
import com.purelilith.networkscanner.ui.components.SearchField
import com.purelilith.networkscanner.ui.components.devicesCountText
import com.purelilith.networkscanner.ui.components.formatShortDate
import com.purelilith.networkscanner.ui.theme.appColors

@Composable
fun DevicesScreen(
    viewModel: NetworkScannerViewModel,
    onDeviceClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val knownDevices by viewModel.knownDevices.collectAsState()
    val scanResult by viewModel.devices.collectAsState()
    val lastScanTime by viewModel.lastScanTime.collectAsState()

    var query by remember { mutableStateOf("") }

    val scannedThisSession = lastScanTime != null
    val onlineIps = remember(scanResult) { scanResult.map { it.ip }.toSet() }

    val visibleDevices = remember(knownDevices, query, onlineIps) {
        val q = query.trim().lowercase()
        knownDevices
            .filter { device ->
                q.isEmpty() ||
                        device.customName.lowercase().contains(q) ||
                        device.title.lowercase().contains(q) ||
                        (device.lastIp ?: "").contains(q) ||
                        DeviceType.fromName(device.deviceType).label.lowercase().contains(q)
            }
            .sortedByDescending { it.lastIp in onlineIps }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            DevicesHero(count = knownDevices.size)
        }

        if (knownDevices.isEmpty()) {
            item {
                EmptyState(
                    iconRes = R.drawable.ic_dev_unknown,
                    title = "Пока пусто",
                    text = "Устройства появятся здесь после первого сканирования.",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp)
                )
            }
        } else {
            item {
                SearchField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = "Поиск по названию, IP или типу",
                    modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                )
            }

            if (visibleDevices.isEmpty()) {
                item {
                    Text(
                        text = "Ничего не найдено",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
                    )
                }
            } else {
                items(visibleDevices, key = { it.deviceKey }) { device ->
                    val type = DeviceType.fromName(device.deviceType)
                    val online: Boolean? =
                        if (scannedThisSession) device.lastIp in onlineIps else null

                    DeviceRow(
                        title = device.customName.ifBlank { device.title },
                        type = type,
                        isGuess = device.typeIsGuess && type != DeviceType.UNKNOWN,
                        ip = device.lastIp,
                        isOnline = online,
                        statusText = if (online == true) "В сети" else formatShortDate(device.lastSeen),
                        containerColor = MaterialTheme.appColors.scanCardTint,
                        onClick = { onDeviceClick(device.deviceKey) }
                    )
                }
            }
        }
    }
}

@Composable
private fun DevicesHero(count: Int) {
    val onPrimary = MaterialTheme.colorScheme.onPrimary
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.primary,
        contentColor = onPrimary
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text(
                text = "Устройства",
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (count == 0) {
                    "Сохранённых устройств пока нет"
                } else {
                    "В памяти: ${devicesCountText(count)}"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = onPrimary.copy(alpha = 0.85f)
            )
        }
    }
}