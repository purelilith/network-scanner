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
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.purelilith.networkscanner.ui.components.blockTouches
import com.purelilith.networkscanner.ui.screens.BlacklistScreen
import com.purelilith.networkscanner.ui.screens.DevicesScreen
import com.purelilith.networkscanner.ui.screens.JournalScreen
import com.purelilith.networkscanner.ui.screens.ScannerScreen
import com.purelilith.networkscanner.ui.theme.appBackgroundBrush
import com.purelilith.networkscanner.ui.theme.appColors

private enum class Tab(val title: String, @DrawableRes val iconRes: Int) {
    Scanner("Сканер", R.drawable.ic_tab_scanner),
    Devices("Устройства", R.drawable.ic_tab_devices),
    Journal("Журнал", R.drawable.ic_tab_journal)
}

@Composable
fun AppRoot() {
    val viewModel: NetworkScannerViewModel = viewModel()
    var currentTab by remember { mutableStateOf(Tab.Scanner) }
    var showBlacklist by remember { mutableStateOf(false) }

    BackHandler(enabled = showBlacklist) {
        showBlacklist = false
    }
    BackHandler(enabled = !showBlacklist && currentTab != Tab.Scanner) {
        currentTab = Tab.Scanner
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(appBackgroundBrush())
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                FloatingTabBar(
                    selectedIndex = currentTab.ordinal,
                    onSelect = { index ->
                        showBlacklist = false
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
                        Tab.Scanner -> ScannerScreen(viewModel = viewModel)
                        Tab.Devices -> DevicesScreen(
                            viewModel = viewModel,
                            onOpenBlacklist = { showBlacklist = true }
                        )
                        Tab.Journal -> JournalScreen(viewModel = viewModel)
                    }
                }

                AnimatedVisibility(
                    visible = showBlacklist,
                    enter = fadeIn(animationSpec = tween(150)) +
                            scaleIn(initialScale = 0.97f, animationSpec = tween(150)),
                    exit = fadeOut(animationSpec = tween(120))
                ) {
                    BlacklistScreen(
                        viewModel = viewModel,
                        onBack = { showBlacklist = false },
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                            .blockTouches()
                    )
                }
            }
        }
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