package com.demo.hmi.mobileapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.demo.hmi.core.model.AlertSeverity
import com.demo.hmi.core.model.VehicleTelemetryState
import com.demo.hmi.core.simulator.VehicleSimulator
import com.demo.hmi.mobileapp.ui.theme.ThemePreference
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class MobileTab(val label: String) {
    OVERVIEW("Overview"),
    TRIPS("Trips"),
    ALERTS("Alerts"),
    DEMO("Settings")
}

/**
 * ViewModel for the Android companion & Material 3 demo app.
 */
class MobileViewModel(
    private val simulator: VehicleSimulator = VehicleSimulator(),
    startLoop: Boolean = true
) : ViewModel() {

    val telemetry: StateFlow<VehicleTelemetryState> = simulator.state

    private val _selectedTab = MutableStateFlow(MobileTab.OVERVIEW)
    val selectedTab: StateFlow<MobileTab> = _selectedTab.asStateFlow()

    private val _themePreference = MutableStateFlow(ThemePreference.SYSTEM)
    val themePreference: StateFlow<ThemePreference> = _themePreference.asStateFlow()

    private val _useDynamicColor = MutableStateFlow(true)
    val useDynamicColor: StateFlow<Boolean> = _useDynamicColor.asStateFlow()

    private val _alertFilter = MutableStateFlow<AlertSeverity?>(null)
    val alertFilter: StateFlow<AlertSeverity?> = _alertFilter.asStateFlow()

    private val _remoteClimatePreconditioning = MutableStateFlow(false)
    val remoteClimatePreconditioning: StateFlow<Boolean> = _remoteClimatePreconditioning.asStateFlow()

    private val _transientMessage = MutableStateFlow<String?>(null)
    val transientMessage: StateFlow<String?> = _transientMessage.asStateFlow()

    init {
        if (startLoop) {
            simulator.start(viewModelScope)
        }
    }

    fun selectTab(tab: MobileTab) {
        _selectedTab.value = tab
    }

    fun setThemePreference(preference: ThemePreference) {
        _themePreference.value = preference
    }

    fun setUseDynamicColor(enabled: Boolean) {
        _useDynamicColor.value = enabled
    }

    fun setAlertFilter(severity: AlertSeverity?) {
        _alertFilter.value = severity
    }

    fun toggleLock() = simulator.toggleLock()
    fun toggleCharging() = simulator.toggleCharging()
    fun setChargeLimit(percent: Int) = simulator.setChargeLimit(percent)
    fun adjustCabinTemp(delta: Int) = simulator.adjustDriverTemp(delta)

    fun toggleRemotePreconditioning() {
        val next = !_remoteClimatePreconditioning.value
        _remoteClimatePreconditioning.value = next
        _transientMessage.value = if (next) {
            "Remote cabin pre-conditioning started (${telemetry.value.climate.driverTempC}°C)"
        } else {
            "Remote cabin pre-conditioning stopped"
        }
    }

    fun flashLightsHorn() {
        simulator.toggleHeadlights()
        _transientMessage.value = "Horn & hazard flash command sent to vehicle"
    }

    fun injectLowTireFault() = simulator.injectLowTireFault()
    fun clearFaults() = simulator.clearFaults()
    fun dismissAlert(id: String) = simulator.dismissAlert(id)

    fun postMessage(message: String) {
        _transientMessage.value = message
    }

    fun clearMessage() {
        _transientMessage.value = null
        simulator.clearStatusBanner()
    }

    fun buildHealthReportText(): String {
        val s = telemetry.value
        return buildString {
            appendLine("${s.vehicleName} — Health Report")
            appendLine("Battery: ${s.batteryPercent.toInt()}% (${s.estimatedRangeKm} km range)")
            appendLine("Odometer: ${s.odometerKm.toInt()} km | Locked: ${s.isLocked}")
            appendLine(
                "Tires (PSI): FL ${s.tirePressures.frontLeftPsi}, FR ${s.tirePressures.frontRightPsi}, " +
                    "RL ${s.tirePressures.rearLeftPsi}, RR ${s.tirePressures.rearRightPsi}"
            )
            appendLine("Active Alerts (${s.alerts.size}):")
            s.alerts.forEach { appendLine("- [${it.severity.label}] ${it.code}: ${it.title}") }
        }
    }

    override fun onCleared() {
        simulator.stop()
        super.onCleared()
    }
}
