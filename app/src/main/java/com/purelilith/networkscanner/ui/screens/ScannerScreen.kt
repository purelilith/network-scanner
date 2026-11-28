package com.purelilith.networkscanner.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.purelilith.networkscanner.R
import com.purelilith.networkscanner.data.scanner.DeviceType
import com.purelilith.networkscanner.ui.NetworkScannerViewModel
import com.purelilith.networkscanner.ui.components.AppButton
import com.purelilith.networkscanner.ui.components.ButtonKind
import com.purelilith.networkscanner.ui.components.DetailOverlay
import com.purelilith.networkscanner.ui.components.DeviceRow
import com.purelilith.networkscanner.ui.components.SectionTitle
import com.purelilith.networkscanner.ui.components.StatusDot
import com.purelilith.networkscanner.ui.components.devicesWord
import com.purelilith.networkscanner.ui.components.rememberLastNonNull
import com.purelilith.networkscanner.ui.formatLastScanTime
import com.purelilith.networkscanner.ui.theme.appColors
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScannerScreen(
    viewModel: NetworkScannerViewModel,
    modifier: Modifier = Modifier
) {
    val devices by viewModel.devices.collectAsState()
    val knownDevices by viewModel.knownDevices.collectAsState()
    val ignoredDevices by viewModel.ignoredDevices.collectAsState()
    val isScanning by viewModel.isScanning.collectAsState()
    val lastScanTime by viewModel.lastScanTime.collectAsState()

    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000)
            now = System.currentTimeMillis()
        }
    }

    val knownByIp = remember(knownDevices) { knownDevices.associateBy { it.lastIp } }
    val ignoredIps = remember(ignoredDevices) { ignoredDevices.mapNotNull { it.lastIp }.toSet() }
    val visibleDevices = remember(devices, ignoredIps) {
        devices.filter { it.ip !in ignoredIps }
    }

    var selectedKey by remember { mutableStateOf<String?>(null) }
    val selectedDevice = knownDevices.firstOrNull { it.deviceKey == selectedKey }
    val shownDevice = rememberLastNonNull(selectedDevice)

    BackHandler(enabled = selectedDevice != null) {
        selectedKey = null
    }

    Box(modifier = modifier.fillMaxSize()) {
        PullToRefreshBox(
            isRefreshing = isScanning,
            onRefresh = { viewModel.startScan() },
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    ScanHero(
                        count = visibleDevices.size,
                        lastScanText = lastScanTime?.let { formatLastScanTime(it, now) },
                        isScanning = isScanning,
                        onScan = { viewModel.startScan() }
                    )
                }

                if (lastScanTime != null && !isScanning && visibleDevices.isEmpty()) {
                    item {
                        Text(
                            text = "Устройства не найдены. Проверьте, что телефон подключён к Wi-Fi.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }

                if (visibleDevices.isNotEmpty()) {
                    item {
                        SectionTitle(
                            text = "Найденные устройства",
                            modifier = Modifier.padding(top = 10.dp, bottom = 2.dp)
                        )
                    }
                }

                items(visibleDevices, key = { it.ip }) { device ->
                    val entity = knownByIp[device.ip]
                    val title = entity?.customName?.takeIf { it.isNotBlank() } ?: device.name.title
                    val type = if (entity != null) DeviceType.fromName(entity.deviceType) else device.type

                    DeviceRow(
                        title = title,
                        type = type,
                        ip = device.ip,
                        isOnline = true,
                        allowMultilineTitle = true,
                        containerColor = MaterialTheme.appColors.scanCardTint,
                        onClick = if (entity != null) ({ selectedKey = entity.deviceKey }) else null
                    )
                }
            }
        }

        DetailOverlay(visible = selectedDevice != null) {
            if (shownDevice != null) {
                DeviceDetailsScreen(
                    device = shownDevice,
                    viewModel = viewModel,
                    onBack = { selectedKey = null }
                )
            }
        }
    }
}

@Composable
private fun ScanHero(
    count: Int,
    lastScanText: String?,
    isScanning: Boolean,
    onScan: () -> Unit
) {
    val onPrimary = MaterialTheme.colorScheme.onPrimary

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.primary,
        contentColor = onPrimary
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            if (lastScanText == null) {
                Text(
                    text = "Кто в вашей сети?",
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Найдём все устройства, подключённые к вашему Wi-Fi.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = onPrimary.copy(alpha = 0.85f)
                )
            } else {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(onPrimary.copy(alpha = 0.16f))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusDot(online = true, size = 10.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = lastScanText,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "$count",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 64.sp,
                        lineHeight = 68.sp
                    )
                )
                Text(
                    text = "${devicesWord(count)} в сети",
                    style = MaterialTheme.typography.bodyLarge,
                    color = onPrimary.copy(alpha = 0.85f)
                )
            }

            if (isScanning) {
                Spacer(modifier = Modifier.height(16.dp))
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape),
                    color = onPrimary,
                    trackColor = onPrimary.copy(alpha = 0.25f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
            AppButton(
                text = if (isScanning) "Сканирую…" else "Сканировать",
                onClick = onScan,
                iconRes = R.drawable.ic_act_refresh,
                enabled = !isScanning,
                loading = isScanning,
                kind = ButtonKind.OnHero,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}