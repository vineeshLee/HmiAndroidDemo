package com.demo.hmi.hmiapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.demo.hmi.core.model.DriveMode
import com.demo.hmi.core.model.Gear
import com.demo.hmi.core.model.VehicleTelemetryState
import com.demo.hmi.core.simulator.VehicleSimulator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class HmiDestination(val title: String) {
    COCKPIT("Cockpit"),
    CLIMATE("Climate"),
    MEDIA("Media"),
    DIAGNOSTICS("Health")
}

/**
 * Coordinates the cockpit HMI state, navigation rail destination, and vehicle simulation loop.
 */
class HmiViewModel(
    private val simulator: VehicleSimulator = VehicleSimulator(),
    startLoop: Boolean = true
) : ViewModel() {

    val telemetry: StateFlow<VehicleTelemetryState> = simulator.state

    private val _activeDestination = MutableStateFlow(HmiDestination.COCKPIT)
    val activeDestination: StateFlow<HmiDestination> = _activeDestination.asStateFlow()

    init {
        if (startLoop) {
            simulator.start(viewModelScope)
        }
    }

    fun navigateTo(destination: HmiDestination) {
        _activeDestination.value = destination
    }

    fun selectGear(gear: Gear) = simulator.selectGear(gear)
    fun setThrottle(input: Float) = simulator.setThrottle(input)
    fun setDriveMode(mode: DriveMode) = simulator.setDriveMode(mode)
    fun toggleHeadlights() = simulator.toggleHeadlights()
    fun toggleLeftSignal() = simulator.toggleLeftSignal()
    fun toggleRightSignal() = simulator.toggleRightSignal()
    fun toggleAdas() = simulator.toggleAdas()
    fun toggleCharging() = simulator.toggleCharging()
    fun toggleLock() = simulator.toggleLock()

    fun adjustDriverTemp(delta: Int) = simulator.adjustDriverTemp(delta)
    fun adjustPassengerTemp(delta: Int) = simulator.adjustPassengerTemp(delta)
    fun setFanSpeed(speed: Int) = simulator.setFanSpeed(speed)
    fun toggleAc() = simulator.toggleAc()
    fun toggleAutoClimate() = simulator.toggleAutoClimate()
    fun toggleRecirculate() = simulator.toggleRecirculate()
    fun toggleFrontDefrost() = simulator.toggleFrontDefrost()
    fun toggleRearDefrost() = simulator.toggleRearDefrost()
    fun cycleDriverSeatHeat() = simulator.cycleDriverSeatHeat()
    fun cyclePassengerSeatHeat() = simulator.cyclePassengerSeatHeat()
    fun toggleClimateSync() = simulator.toggleClimateSync()

    fun togglePlayPause() = simulator.togglePlayPause()
    fun nextTrack() = simulator.nextTrack()
    fun previousTrack() = simulator.previousTrack()
    fun seekTo(sec: Int) = simulator.seekTo(sec)
    fun setMediaVolume(vol: Int) = simulator.setMediaVolume(vol)

    fun injectLowTireFault() = simulator.injectLowTireFault()
    fun injectThermalWarning() = simulator.injectThermalWarning()
    fun clearFaults() = simulator.clearFaults()
    fun dismissAlert(id: String) = simulator.dismissAlert(id)
    fun clearStatusBanner() = simulator.clearStatusBanner()

    override fun onCleared() {
        simulator.stop()
        super.onCleared()
    }
}
