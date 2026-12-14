package com.demo.hmi.mobileapp

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.demo.hmi.core.model.AlertSeverity
import com.demo.hmi.mobileapp.notification.DemoNotificationHelper
import com.demo.hmi.mobileapp.ui.screens.AlertsScreen
import com.demo.hmi.mobileapp.ui.screens.OverviewScreen
import com.demo.hmi.mobileapp.ui.screens.SettingsDemoScreen
import com.demo.hmi.mobileapp.ui.screens.TripsScreen
import com.demo.hmi.mobileapp.ui.theme.MobileDemoTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MobileViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        DemoNotificationHelper.ensureChannel(this)
        setContent {
            val themePreference by viewModel.themePreference.collectAsState()
            val useDynamicColor by viewModel.useDynamicColor.collectAsState()

            MobileDemoTheme(
                preference = themePreference,
                useDynamicColor = useDynamicColor
            ) {
                MobileCompanionRoot(viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MobileCompanionRoot(viewModel: MobileViewModel) {
    val context = LocalContext.current
    val telemetry by viewModel.telemetry.collectAsState()
    val selectedTab by viewModel.selectedTab.collectAsState()
    val alertFilter by viewModel.alertFilter.collectAsState()
    val themePreference by viewModel.themePreference.collectAsState()
    val useDynamicColor by viewModel.useDynamicColor.collectAsState()
    val isPreconditioning by viewModel.remoteClimatePreconditioning.collectAsState()
    val transientMessage by viewModel.transientMessage.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    val sendDemoNotification = {
        val sent = DemoNotificationHelper.showDemoNotification(
            context = context,
            title = telemetry.vehicleName,
            body = "Battery ${telemetry.batteryPercent.toInt()}% • Range ${telemetry.estimatedRangeKm} km"
        )
        viewModel.postMessage(
            if (sent) "Vehicle status notification posted" else "Notification permission required"
        )
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            sendDemoNotification()
        } else {
            viewModel.postMessage("Notification permission denied by user")
        }
    }

    val activeBanner = transientMessage ?: telemetry.lastStatusBanner
    LaunchedEffect(activeBanner) {
        if (!activeBanner.isNullOrBlank()) {
            snackbarHostState.showSnackbar(activeBanner)
            viewModel.clearMessage()
        }
    }

    val warningCount = telemetry.alerts.count { it.severity != AlertSeverity.INFO }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Apex Companion") }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar {
                MobileTab.entries.forEach { tab ->
                    val icon = when (tab) {
                        MobileTab.OVERVIEW -> Icons.Filled.DirectionsCar
                        MobileTab.TRIPS -> Icons.Filled.Route
                        MobileTab.ALERTS -> Icons.Filled.Warning
                        MobileTab.DEMO -> Icons.Filled.Settings
                    }
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { viewModel.selectTab(tab) },
                        icon = {
                            if (tab == MobileTab.ALERTS && warningCount > 0) {
                                BadgedBox(badge = { Badge { Text(warningCount.toString()) } }) {
                                    Icon(icon, contentDescription = tab.label)
                                }
                            } else {
                                Icon(icon, contentDescription = tab.label)
                            }
                        },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (selectedTab) {
                MobileTab.OVERVIEW -> OverviewScreen(
                    state = telemetry,
                    isPreconditioning = isPreconditioning,
                    onToggleLock = viewModel::toggleLock,
                    onToggleCharging = viewModel::toggleCharging,
                    onTogglePreconditioning = viewModel::toggleRemotePreconditioning,
                    onFlashLightsHorn = viewModel::flashLightsHorn,
                    onSetChargeLimit = viewModel::setChargeLimit,
                    onAdjustCabinTemp = viewModel::adjustCabinTemp
                )
                MobileTab.TRIPS -> TripsScreen(trips = telemetry.recentTrips)
                MobileTab.ALERTS -> AlertsScreen(
                    alerts = telemetry.alerts,
                    activeFilter = alertFilter,
                    onSetFilter = viewModel::setAlertFilter,
                    onInjectLowTireFault = viewModel::injectLowTireFault,
                    onClearFaults = viewModel::clearFaults,
                    onDismissAlert = viewModel::dismissAlert,
                    onShareHealthReport = {
                        val report = viewModel.buildHealthReportText()
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "Vehicle Health Report")
                            putExtra(Intent.EXTRA_TEXT, report)
                        }
                        context.startActivity(Intent.createChooser(intent, "Share Health Report"))
                    }
                )
                MobileTab.DEMO -> SettingsDemoScreen(
                    themePreference = themePreference,
                    useDynamicColor = useDynamicColor,
                    onSelectTheme = viewModel::setThemePreference,
                    onToggleDynamicColor = viewModel::setUseDynamicColor,
                    onTriggerNotificationDemo = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            !DemoNotificationHelper.hasNotificationPermission(context)
                        ) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            sendDemoNotification()
                        }
                    }
                )
            }
        }
    }
}
