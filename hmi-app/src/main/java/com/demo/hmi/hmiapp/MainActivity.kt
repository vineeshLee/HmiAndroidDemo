package com.demo.hmi.hmiapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.demo.hmi.core.model.AlertSeverity
import com.demo.hmi.hmiapp.ui.components.HmiNavRail
import com.demo.hmi.hmiapp.ui.components.HmiStatusBar
import com.demo.hmi.hmiapp.ui.screens.ClimateScreen
import com.demo.hmi.hmiapp.ui.screens.CockpitScreen
import com.demo.hmi.hmiapp.ui.screens.DiagnosticsScreen
import com.demo.hmi.hmiapp.ui.screens.MediaScreen
import com.demo.hmi.hmiapp.ui.theme.HmiColors
import com.demo.hmi.hmiapp.ui.theme.HmiTheme

class MainActivity : ComponentActivity() {
    private val viewModel: HmiViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HmiTheme {
                HmiRootScreen(viewModel)
            }
        }
    }
}

@Composable
private fun HmiRootScreen(viewModel: HmiViewModel) {
    val telemetry by viewModel.telemetry.collectAsState()
    val destination by viewModel.activeDestination.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(telemetry.lastStatusBanner) {
        val banner = telemetry.lastStatusBanner
        if (!banner.isNullOrBlank()) {
            snackbarHostState.showSnackbar(banner)
            viewModel.clearStatusBanner()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = HmiColors.Background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(HmiColors.Background)
                .padding(padding)
        ) {
            HmiStatusBar(
                state = telemetry,
                onToggleLeftSignal = viewModel::toggleLeftSignal,
                onToggleRightSignal = viewModel::toggleRightSignal,
                onToggleHeadlights = viewModel::toggleHeadlights,
                onToggleLock = viewModel::toggleLock,
                onOpenAlerts = { viewModel.navigateTo(HmiDestination.DIAGNOSTICS) }
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                HmiNavRail(
                    activeDestination = destination,
                    alertBadgeCount = telemetry.alerts.count { it.severity != AlertSeverity.INFO },
                    onSelectDestination = viewModel::navigateTo
                )

                Box(modifier = Modifier.weight(1f)) {
                    when (destination) {
                        HmiDestination.COCKPIT -> CockpitScreen(
                            state = telemetry,
                            onSelectGear = viewModel::selectGear,
                            onSetThrottle = viewModel::setThrottle,
                            onSetDriveMode = viewModel::setDriveMode,
                            onToggleAdas = viewModel::toggleAdas,
                            onToggleCharging = viewModel::toggleCharging
                        )
                        HmiDestination.CLIMATE -> ClimateScreen(
                            climate = telemetry.climate,
                            onAdjustDriverTemp = viewModel::adjustDriverTemp,
                            onAdjustPassengerTemp = viewModel::adjustPassengerTemp,
                            onSetFanSpeed = viewModel::setFanSpeed,
                            onToggleAc = viewModel::toggleAc,
                            onToggleAuto = viewModel::toggleAutoClimate,
                            onToggleRecirculate = viewModel::toggleRecirculate,
                            onToggleFrontDefrost = viewModel::toggleFrontDefrost,
                            onToggleRearDefrost = viewModel::toggleRearDefrost,
                            onCycleDriverSeatHeat = viewModel::cycleDriverSeatHeat,
                            onCyclePassengerSeatHeat = viewModel::cyclePassengerSeatHeat,
                            onToggleSync = viewModel::toggleClimateSync
                        )
                        HmiDestination.MEDIA -> MediaScreen(
                            media = telemetry.media,
                            onTogglePlayPause = viewModel::togglePlayPause,
                            onNextTrack = viewModel::nextTrack,
                            onPreviousTrack = viewModel::previousTrack,
                            onSeekTo = viewModel::seekTo,
                            onSetVolume = viewModel::setMediaVolume
                        )
                        HmiDestination.DIAGNOSTICS -> DiagnosticsScreen(
                            state = telemetry,
                            onInjectLowTireFault = viewModel::injectLowTireFault,
                            onInjectThermalWarning = viewModel::injectThermalWarning,
                            onClearFaults = viewModel::clearFaults,
                            onDismissAlert = viewModel::dismissAlert
                        )
                    }
                }
            }
        }
    }
}
