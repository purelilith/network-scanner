package com.purelilith.networkscanner.ui

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.purelilith.networkscanner.R
import com.purelilith.networkscanner.data.base.ScanEntity
import com.purelilith.networkscanner.ui.components.ConfirmDialog
import com.purelilith.networkscanner.ui.components.DetailOverlay
import com.purelilith.networkscanner.ui.components.formatDateTime
import com.purelilith.networkscanner.ui.components.rememberLastNonNull
import com.purelilith.networkscanner.ui.screens.BlacklistScreen
import com.purelilith.networkscanner.ui.screens.DeviceDetailsScreen
import com.purelilith.networkscanner.ui.screens.DevicesScreen
import com.purelilith.networkscanner.ui.screens.JournalScreen
import com.purelilith.networkscanner.ui.screens.ScanDetailsScreen
import com.purelilith.networkscanner.ui.screens.ScannerScreen
import com.purelilith.networkscanner.ui.theme.NetworkScannerTheme
import com.purelilith.networkscanner.ui.theme.appBackgroundBrush
import com.purelilith.networkscanner.ui.theme.appColors

private enum class Tab(val title: String, @DrawableRes val iconRes: Int) {
    Scanner("Сканер", R.drawable.ic_tab_scanner),
    Devices("Устройства", R.drawable.ic_tab_devices),
    Journal("Журнал", R.drawable.ic_tab_journal)
}

@Composable
fun AppRoot() {
    val systemDark = isSystemInDarkTheme()
    var darkTheme by rememberSaveable { mutableStateOf(systemDark) }

    NetworkScannerTheme(darkTheme = darkTheme) {
        val viewModel: NetworkScannerViewModel = viewModel()
        val knownDevices by viewModel.knownDevices.collectAsState()
        val scanHistory by viewModel.scanHistory.collectAsState()
        val scanDevices by viewModel.selectedScanDevices.collectAsState()

        var currentTab by remember { mutableStateOf(Tab.Scanner) }
        var showBlacklist by remember { mutableStateOf(false) }
        var selectedDeviceKey by remember { mutableStateOf<String?>(null) }
        var selectedScan by remember { mutableStateOf<ScanEntity?>(null) }
        var scanToDelete by remember { mutableStateOf<ScanEntity?>(null) }
        var showClearDevices by remember { mutableStateOf(false) }
        var showClearJournal by remember { mutableStateOf(false) }

        val selectedDevice = knownDevices.firstOrNull { it.deviceKey == selectedDeviceKey }
        val shownDevice = rememberLastNonNull(selectedDevice)
        val shownScan = rememberLastNonNull(selectedScan)

        val hasOverlay = showBlacklist || selectedDevice != null || selectedScan != null

        BackHandler(enabled = selectedDevice != null) {
            selectedDeviceKey = null
        }
        BackHandler(enabled = selectedScan != null) {
            selectedScan = null
        }
        BackHandler(enabled = showBlacklist) {
            showBlacklist = false
        }
        BackHandler(enabled = !hasOverlay && currentTab != Tab.Scanner) {
            currentTab = Tab.Scanner
        }

        val canClearCurrent = when (currentTab) {
            Tab.Scanner -> false
            Tab.Devices -> knownDevices.isNotEmpty()
            Tab.Journal -> scanHistory.isNotEmpty()
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(appBackgroundBrush())
        ) {
            Scaffold(
                containerColor = Color.Transparent,
                topBar = {
                    GlobalTopBar(
                        darkTheme = darkTheme,
                        canClear = canClearCurrent,
                        onToggleTheme = { darkTheme = !darkTheme },
                        onOpenBlacklist = { showBlacklist = true },
                        onClearClick = {
                            when (currentTab) {
                                Tab.Devices -> showClearDevices = true
                                Tab.Journal -> showClearJournal = true
                                Tab.Scanner -> Unit
                            }
                        }
                    )
                },
                bottomBar = {
                    FloatingTabBar(
                        selectedIndex = currentTab.ordinal,
                        onSelect = { index ->
                            showBlacklist = false
                            selectedDeviceKey = null
                            selectedScan = null
                            currentTab = Tab.entries[index]
                        }
                    )
                }
            ) { innerPadding ->
                Box(modifier = Modifier.padding(innerPadding)) {
                    Crossfade(
                        targetState = currentTab,
                        animationSpec = tween(durationMillis = 140),
                        label = "tabCrossfade"
                    ) { tab ->
                        when (tab) {
                            Tab.Scanner -> ScannerScreen(
                                viewModel = viewModel,
                                onDeviceClick = { selectedDeviceKey = it }
                            )
                            Tab.Devices -> DevicesScreen(
                                viewModel = viewModel,
                                onDeviceClick = { selectedDeviceKey = it }
                            )
                            Tab.Journal -> JournalScreen(
                                viewModel = viewModel,
                                onScanClick = { scan ->
                                    selectedScan = scan
                                    scan.id?.let { viewModel.loadDevicesForScan(it) }
                                }
                            )
                        }
                    }
                }
            }

            DetailOverlay(visible = selectedDevice != null) {
                if (shownDevice != null) {
                    DeviceDetailsScreen(
                        device = shownDevice,
                        viewModel = viewModel,
                        onBack = { selectedDeviceKey = null }
                    )
                }
            }

            DetailOverlay(visible = selectedScan != null) {
                if (shownScan != null) {
                    ScanDetailsScreen(
                        scan = shownScan,
                        devices = scanDevices,
                        onBack = { selectedScan = null },
                        onDelete = { scanToDelete = shownScan }
                    )
                }
            }

            DetailOverlay(visible = showBlacklist) {
                BlacklistScreen(
                    viewModel = viewModel,
                    onBack = { showBlacklist = false }
                )
            }

            scanToDelete?.let { scan ->
                ConfirmDialog(
                    title = "Удалить сканирование?",
                    text = "Запись от ${formatDateTime(scan.startedAt)} будет удалена. Сами устройства останутся в списке.",
                    confirmText = "Удалить",
                    destructive = true,
                    onConfirm = {
                        scan.id?.let { viewModel.deleteScan(it) }
                        scanToDelete = null
                        selectedScan = null
                    },
                    onDismiss = { scanToDelete = null }
                )
            }

            if (showClearDevices) {
                ConfirmDialog(
                    title = "Удалить все устройства?",
                    text = "Будут удалены все сохранённые устройства вместе с вашими названиями и типами. Журнал сканирований не изменится.",
                    confirmText = "Удалить все",
                    destructive = true,
                    onConfirm = {
                        viewModel.deleteAllDevices()
                        showClearDevices = false
                    },
                    onDismiss = { showClearDevices = false }
                )
            }

            if (showClearJournal) {
                ConfirmDialog(
                    title = "Очистить журнал?",
                    text = "Все записи о сканированиях будут удалены. Сами устройства останутся в списке.",
                    confirmText = "Очистить",
                    destructive = true,
                    onConfirm = {
                        viewModel.deleteAllScans()
                        showClearJournal = false
                    },
                    onDismiss = { showClearJournal = false }
                )
            }
        }
    }
}

@Composable
private fun GlobalTopBar(
    darkTheme: Boolean,
    canClear: Boolean,
    onToggleTheme: () -> Unit,
    onOpenBlacklist: () -> Unit,
    onClearClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TopSquareActionButton(
                iconRes = if (darkTheme) R.drawable.ic_light_mode else R.drawable.ic_dark_mode,
                description = if (darkTheme) "Включить светлую тему" else "Включить тёмную тему",
                onClick = onToggleTheme
            )

            TopSquareActionButton(
                iconRes = R.drawable.ic_act_block,
                description = "Чёрный список",
                onClick = onOpenBlacklist
            )

            TopSquareActionButton(
                iconRes = R.drawable.ic_act_delete_sweep,
                description = "Очистить список",
                enabled = canClear,
                onClick = onClearClick
            )
        }
    }
}

@Composable
private fun TopSquareActionButton(
    @DrawableRes iconRes: Int,
    description: String,
    onClick: () -> Unit,
    enabled: Boolean = true
) {
    FilledTonalIconButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
            contentColor = MaterialTheme.colorScheme.primary,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
        ),
        modifier = Modifier.size(44.dp)
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = description,
            modifier = Modifier.size(21.dp)
        )
    }
}

@Composable
private fun FloatingTabBar(
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shadowElevation = 10.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier.padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Tab.entries.forEachIndexed { index, tab ->
                    TabItem(
                        tab = tab,
                        selected = index == selectedIndex,
                        onClick = { onSelect(index) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TabItem(
    tab: Tab,
    selected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        animationSpec = tween(durationMillis = 200),
        label = "tabBackground"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.appColors.navInactive,
        animationSpec = tween(durationMillis = 200),
        label = "tabContent"
    )

    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(backgroundColor)
            .selectable(selected = selected, onClick = onClick, role = Role.Tab)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(tab.iconRes),
            contentDescription = tab.title,
            tint = contentColor,
            modifier = Modifier.size(24.dp)
        )
        AnimatedVisibility(
            visible = selected,
            enter = fadeIn(animationSpec = tween(200)) + expandHorizontally(animationSpec = tween(220)),
            exit = fadeOut(animationSpec = tween(120)) + shrinkHorizontally(animationSpec = tween(220))
        ) {
            Text(
                text = tab.title,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}