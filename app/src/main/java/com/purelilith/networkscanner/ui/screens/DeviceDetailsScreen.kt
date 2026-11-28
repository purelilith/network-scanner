package com.purelilith.networkscanner.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.purelilith.networkscanner.R
import com.purelilith.networkscanner.data.base.DeviceEntity
import com.purelilith.networkscanner.data.scanner.DeviceType
import com.purelilith.networkscanner.data.scanner.NameSource
import com.purelilith.networkscanner.ui.NetworkScannerViewModel
import com.purelilith.networkscanner.ui.components.AppButton
import com.purelilith.networkscanner.ui.components.ButtonKind
import com.purelilith.networkscanner.ui.components.HeaderIconButton
import com.purelilith.networkscanner.ui.components.InfoLine
import com.purelilith.networkscanner.ui.components.ScreenHeader
import com.purelilith.networkscanner.ui.components.SectionTitle
import com.purelilith.networkscanner.ui.components.formatDateTime
import com.purelilith.networkscanner.ui.components.iconRes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceDetailsScreen(
    device: DeviceEntity,
    viewModel: NetworkScannerViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(device.deviceKey) {
        viewModel.selectDeviceForDetails(device.deviceKey)
    }

    var nameInput by remember(device.deviceKey, device.customName) {
        mutableStateOf(device.customName)
    }
    var typeMenuExpanded by remember { mutableStateOf(false) }

    val seenTimes by viewModel.selectedDeviceSeenTimes.collectAsState()
    val seenTexts = remember(seenTimes) { seenTimes.take(8).map { formatDateTime(it) } }
    val firstSeenText = remember(device.firstSeen) { formatDateTime(device.firstSeen) }
    val lastSeenText = remember(device.lastSeen) { formatDateTime(device.lastSeen) }
    val currentType = DeviceType.fromName(device.deviceType)

    val nameSourceLabel = NameSource.entries
        .firstOrNull { it.name == device.nameSource }?.label ?: "—"

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        ScreenHeader(
            title = device.customName.ifBlank { device.title },
            subtitle = device.lastIp,
            navigationIconSpacing = 20.dp,
            modifier = Modifier.padding(start = 16.dp, end = 20.dp, top = 16.dp, bottom = 12.dp),
            navigationIcon = {
                HeaderIconButton(
                    iconRes = R.drawable.ic_act_back,
                    description = "Назад",
                    onClick = onBack
                )
            }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            DetailsCard(title = "Название") {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    singleLine = true,
                    label = { Text("Своё название") },
                    placeholder = { Text(device.title) },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppButton(
                        text = "Сохранить",
                        onClick = {
                            viewModel.updateCustomName(device.deviceKey, nameInput.trim())
                        },
                        enabled = nameInput.trim() != device.customName,
                        kind = ButtonKind.Tonal,
                        modifier = Modifier.weight(1f)
                    )
                    if (device.customName.isNotBlank()) {
                        AppButton(
                            text = "Сбросить",
                            onClick = {
                                nameInput = ""
                                viewModel.updateCustomName(device.deviceKey, "")
                            },
                            kind = ButtonKind.Plain
                        )
                    }
                }
            }

            DetailsCard(title = "Тип устройства") {
                ExposedDropdownMenuBox(
                    expanded = typeMenuExpanded,
                    onExpandedChange = { typeMenuExpanded = it },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = currentType.label,
                        onValueChange = {},
                        readOnly = true,
                        singleLine = true,
                        leadingIcon = {
                            Icon(
                                painter = painterResource(currentType.iconRes()),
                                contentDescription = null
                            )
                        },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeMenuExpanded)
                        },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = typeMenuExpanded,
                        onDismissRequest = { typeMenuExpanded = false }
                    ) {
                        DeviceType.entries.forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type.label) },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(type.iconRes()),
                                        contentDescription = null
                                    )
                                },
                                onClick = {
                                    typeMenuExpanded = false
                                    viewModel.updateDeviceType(device.deviceKey, type.name)
                                }
                            )
                        }
                    }
                }
            }

            DetailsCard(title = "Сведения") {
                InfoLine("Имя хоста", device.hostname ?: "—")
                InfoLine("Название определено", nameSourceLabel)
                InfoLine("Впервые в сети", firstSeenText)
                InfoLine("Последний раз", lastSeenText)
            }

            DetailsCard(title = "Когда видели") {
                if (seenTexts.isEmpty()) {
                    Text(
                        text = "В сохранённых сканированиях этого устройства нет.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    seenTexts.forEach { text ->
                        Text(
                            text = text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (seenTimes.size > 8) {
                        Text(
                            text = "и другие",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailsCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionTitle(title)
            content()
        }
    }
}