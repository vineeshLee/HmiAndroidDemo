package com.demo.hmi.core.simulator

import com.demo.hmi.core.model.AlertSeverity
import com.demo.hmi.core.model.DriveMode
import com.demo.hmi.core.model.Gear
import com.demo.hmi.core.model.TirePressures
import com.demo.hmi.core.model.VehicleAlert
import com.demo.hmi.core.model.VehicleTelemetryState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Deterministic physics and state simulator driving both the cockpit HMI and companion mobile UI.
 */
class VehicleSimulator(
    initialState: VehicleTelemetryState = VehicleTelemetryState()
) {
    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<VehicleTelemetryState> = _state.asStateFlow()

    private var simulationJob: Job? = null
    private var mediaSecondAccumulator = 0f

    /**
     * Starts a periodic 10 Hz simulation loop on the supplied [scope].
     */
    fun start(scope: CoroutineScope) {
        if (simulationJob?.isActive == true) return
        simulationJob = scope.launch {
            while (isActive) {
                delay(100L)
                stepSimulation(0.1f)
            }
        }
    }

    /**
     * Stops the periodic simulation loop.
     */
    fun stop() {
        simulationJob?.cancel()
        simulationJob = null
    }

    /**
     * Advances vehicle speed, power, battery, odometer, and media playback by [deltaSeconds].
     */
    fun stepSimulation(deltaSeconds: Float) {
        if (deltaSeconds <= 0f) return
        _state.update { current ->
            var nextSpeed = current.speedKmh
            var nextPower = 0f

            when (current.gear) {
                Gear.PARK -> {
                    nextSpeed = 0f
                    nextPower = if (current.isCharging) -22.0f else 0f
                }
                Gear.NEUTRAL -> {
                    nextSpeed = max(0f, current.speedKmh - 6.0f * deltaSeconds)
                    nextPower = 0f
                }
                Gear.REVERSE -> {
                    val accel = when {
                        current.throttleInput > 0.05f -> current.throttleInput * 22f
                        current.throttleInput < -0.05f -> current.throttleInput * 55f
                        else -> -4.5f
                    }
                    nextSpeed = (current.speedKmh + accel * deltaSeconds).coerceIn(0f, 35f)
                    nextPower = (current.throttleInput * 40f).coerceIn(-30f, 45f)
                }
                Gear.DRIVE -> {
                    val mode = current.driveMode
                    val accel = when {
                        current.throttleInput > 0.05f ->
                            current.throttleInput * 46f * mode.powerMultiplier
                        current.throttleInput < -0.05f ->
                            current.throttleInput * 75f
                        else ->
                            -5.5f * mode.regenMultiplier
                    }
                    nextSpeed = (current.speedKmh + accel * deltaSeconds).coerceIn(0f, mode.maxSpeedKmh)
                    nextPower = when {
                        nextSpeed <= 0.1f && current.throttleInput <= 0f -> 0f
                        current.throttleInput > 0.05f ->
                            (current.throttleInput * 190f * mode.powerMultiplier).coerceIn(0f, 260f)
                        current.throttleInput < -0.05f ->
                            (current.throttleInput * 85f * mode.regenMultiplier).coerceIn(-95f, 0f)
                        else ->
                            (-18f * mode.regenMultiplier).coerceAtLeast(-40f)
                    }
                }
            }

            val distanceDeltaKm = (nextSpeed / 3600f) * deltaSeconds
            val batteryDelta = when {
                current.gear == Gear.PARK && current.isCharging ->
                    if (current.batteryPercent < current.chargeLimitPercent) 0.45f * deltaSeconds else 0f
                nextPower > 0f -> -(nextPower / 2400f) * deltaSeconds
                nextPower < 0f -> (abs(nextPower) / 4200f) * deltaSeconds
                else -> 0f
            }

            val nextBattery = (current.batteryPercent + batteryDelta).coerceIn(5f, 100f)
            val nextRange = (nextBattery * 4.68f).roundToInt()
            val nextRpm = if (current.gear == Gear.PARK || current.gear == Gear.NEUTRAL) {
                0
            } else {
                (nextSpeed * 68f).roundToInt().coerceIn(0, 14500)
            }

            val targetMotorTemp = 38f + (nextSpeed * 0.22f) + (max(0f, nextPower) * 0.06f)
            val nextMotorTemp = (current.motorTempC + (targetMotorTemp - current.motorTempC) * 0.08f).roundToInt()

            var nextMedia = current.media
            if (current.media.isPlaying) {
                mediaSecondAccumulator += deltaSeconds
                if (mediaSecondAccumulator >= 1f) {
                    val wholeSeconds = mediaSecondAccumulator.toInt()
                    mediaSecondAccumulator -= wholeSeconds
                    val advanced = current.media.positionSec + wholeSeconds
                    val trackDuration = current.media.currentTrack.durationSec
                    nextMedia = if (advanced >= trackDuration) {
                        val nextIdx = (current.media.currentIndex + 1) % current.media.tracks.size
                        current.media.copy(currentIndex = nextIdx, positionSec = 0)
                    } else {
                        current.media.copy(positionSec = advanced)
                    }
                }
            }

            val autoStopCharging = current.isCharging && nextBattery >= current.chargeLimitPercent

            current.copy(
                speedKmh = nextSpeed,
                powerKw = nextPower,
                rpm = nextRpm,
                batteryPercent = nextBattery,
                estimatedRangeKm = nextRange,
                odometerKm = current.odometerKm + distanceDeltaKm,
                tripDistanceKm = current.tripDistanceKm + distanceDeltaKm,
                motorTempC = nextMotorTemp,
                isCharging = if (autoStopCharging) false else current.isCharging,
                media = nextMedia
            )
        }
    }

    fun selectGear(gear: Gear) {
        _state.update { current ->
            if ((gear == Gear.PARK || gear == Gear.REVERSE) && current.speedKmh > 5f) {
                return@update current.copy(
                    lastStatusBanner = "Reduce speed below 5 km/h before shifting to ${gear.label}"
                )
            }
            val stopCharging = gear != Gear.PARK && current.isCharging
            current.copy(
                gear = gear,
                throttleInput = 0f,
                isCharging = if (stopCharging) false else current.isCharging,
                lastStatusBanner = null
            )
        }
    }

    fun setThrottle(input: Float) {
        _state.update { current ->
            val clamped = input.coerceIn(-1f, 1f)
            current.copy(throttleInput = clamped, lastStatusBanner = null)
        }
    }

    fun setDriveMode(mode: DriveMode) {
        _state.update { it.copy(driveMode = mode, lastStatusBanner = "Drive mode: ${mode.label}") }
    }

    fun toggleLock() {
        _state.update { current ->
            val nextLocked = !current.isLocked
            current.copy(
                isLocked = nextLocked,
                lastStatusBanner = if (nextLocked) "Vehicle doors locked" else "Vehicle doors unlocked"
            )
        }
    }

    fun toggleCharging() {
        _state.update { current ->
            if (current.gear != Gear.PARK && !current.isCharging) {
                return@update current.copy(lastStatusBanner = "Shift to Park (P) to start charging")
            }
            val next = !current.isCharging
            current.copy(
                isCharging = next,
                lastStatusBanner = if (next) "Fast charging active" else "Charging paused"
            )
        }
    }

    fun setChargeLimit(percent: Int) {
        _state.update { it.copy(chargeLimitPercent = percent.coerceIn(50, 100)) }
    }

    fun toggleHeadlights() {
        _state.update { it.copy(headlightsOn = !it.headlightsOn) }
    }

    fun toggleLeftSignal() {
        _state.update {
            val next = !it.leftTurnSignal
            it.copy(leftTurnSignal = next, rightTurnSignal = if (next) false else it.rightTurnSignal)
        }
    }

    fun toggleRightSignal() {
        _state.update {
            val next = !it.rightTurnSignal
            it.copy(rightTurnSignal = next, leftTurnSignal = if (next) false else it.leftTurnSignal)
        }
    }

    fun toggleAdas() {
        _state.update { it.copy(adasActive = !it.adasActive) }
    }

    fun adjustCruiseTarget(deltaKmh: Int) {
        _state.update { it.copy(cruiseTargetKmh = (it.cruiseTargetKmh + deltaKmh).coerceIn(30, 150)) }
    }

    fun adjustDriverTemp(delta: Int) {
        _state.update { current ->
            val nextTemp = (current.climate.driverTempC + delta).coerceIn(16, 28)
            val nextClimate = if (current.climate.isSync) {
                current.climate.copy(driverTempC = nextTemp, passengerTempC = nextTemp, isAuto = false)
            } else {
                current.climate.copy(driverTempC = nextTemp, isAuto = false)
            }
            current.copy(climate = nextClimate)
        }
    }

    fun adjustPassengerTemp(delta: Int) {
        _state.update { current ->
            val nextTemp = (current.climate.passengerTempC + delta).coerceIn(16, 28)
            current.copy(
                climate = current.climate.copy(
                    passengerTempC = nextTemp,
                    isSync = false,
                    isAuto = false
                )
            )
        }
    }

    fun setFanSpeed(speed: Int) {
        _state.update { current ->
            current.copy(climate = current.climate.copy(fanSpeed = speed.coerceIn(0, 7), isAuto = false))
        }
    }

    fun toggleAc() {
        _state.update { it.copy(climate = it.climate.copy(isAcOn = !it.climate.isAcOn)) }
    }

    fun toggleAutoClimate() {
        _state.update { current ->
            val nextAuto = !current.climate.isAuto
            current.copy(
                climate = current.climate.copy(
                    isAuto = nextAuto,
                    fanSpeed = if (nextAuto) 3 else current.climate.fanSpeed,
                    isAcOn = if (nextAuto) true else current.climate.isAcOn
                )
            )
        }
    }

    fun toggleRecirculate() {
        _state.update { it.copy(climate = it.climate.copy(isRecirculate = !it.climate.isRecirculate)) }
    }

    fun toggleFrontDefrost() {
        _state.update { it.copy(climate = it.climate.copy(isFrontDefrost = !it.climate.isFrontDefrost)) }
    }

    fun toggleRearDefrost() {
        _state.update { it.copy(climate = it.climate.copy(isRearDefrost = !it.climate.isRearDefrost)) }
    }

    fun cycleDriverSeatHeat() {
        _state.update { current ->
            val next = (current.climate.driverSeatHeat + 1) % 4
            current.copy(climate = current.climate.copy(driverSeatHeat = next))
        }
    }

    fun cyclePassengerSeatHeat() {
        _state.update { current ->
            val next = (current.climate.passengerSeatHeat + 1) % 4
            current.copy(climate = current.climate.copy(passengerSeatHeat = next))
        }
    }

    fun toggleClimateSync() {
        _state.update { current ->
            val nextSync = !current.climate.isSync
            current.copy(
                climate = current.climate.copy(
                    isSync = nextSync,
                    passengerTempC = if (nextSync) current.climate.driverTempC else current.climate.passengerTempC
                )
            )
        }
    }

    fun togglePlayPause() {
        _state.update { it.copy(media = it.media.copy(isPlaying = !it.media.isPlaying)) }
    }

    fun nextTrack() {
        _state.update { current ->
            val nextIdx = (current.media.currentIndex + 1) % current.media.tracks.size
            current.copy(media = current.media.copy(currentIndex = nextIdx, positionSec = 0, isPlaying = true))
        }
    }

    fun previousTrack() {
        _state.update { current ->
            val size = current.media.tracks.size
            val prevIdx = (current.media.currentIndex - 1 + size) % size
            current.copy(media = current.media.copy(currentIndex = prevIdx, positionSec = 0, isPlaying = true))
        }
    }

    fun seekTo(positionSec: Int) {
        _state.update { current ->
            val maxDur = current.media.currentTrack.durationSec
            current.copy(media = current.media.copy(positionSec = positionSec.coerceIn(0, maxDur)))
        }
    }

    fun setMediaVolume(volume: Int) {
        _state.update { it.copy(media = it.media.copy(volume = volume.coerceIn(0, 100))) }
    }

    /**
     * Simulates a rear-right TPMS low pressure fault for HMI/Companion diagnostics demos.
     */
    fun injectLowTireFault() {
        _state.update { current ->
            val alert = VehicleAlert(
                id = "alt-tpms-rr",
                code = "TPMS-04",
                title = "Rear Right Tire Pressure Low",
                description = "Measured 26.4 PSI (recommended 36.0 PSI). Inspect tire before highway speed.",
                severity = AlertSeverity.WARNING,
                timestampLabel = "Just now"
            )
            val updatedAlerts = (listOf(alert) + current.alerts.filterNot { it.id == alert.id })
            current.copy(
                tirePressures = current.tirePressures.copy(rearRightPsi = 26.4f),
                alerts = updatedAlerts,
                lastStatusBanner = "Warning: Rear right tire pressure low (26.4 PSI)"
            )
        }
    }

    /**
     * Simulates a high battery thermal warning for diagnostics demos.
     */
    fun injectThermalWarning() {
        _state.update { current ->
            val alert = VehicleAlert(
                id = "alt-bms-temp",
                code = "BMS-12",
                title = "HV Battery Thermal Derating",
                description = "Pack temperature reached 54°C. Peak discharge power limited to preserve cell health.",
                severity = AlertSeverity.CRITICAL,
                timestampLabel = "Just now"
            )
            val updatedAlerts = (listOf(alert) + current.alerts.filterNot { it.id == alert.id })
            current.copy(
                batteryTempC = 54,
                alerts = updatedAlerts,
                lastStatusBanner = "Critical: Battery thermal warning (54°C)"
            )
        }
    }

    /**
     * Restores nominal tire pressures, battery temperature, and clears injected faults.
     */
    fun clearFaults() {
        _state.update { current ->
            current.copy(
                tirePressures = TirePressures(),
                batteryTempC = 31,
                alerts = VehicleTelemetryState.defaultAlerts(),
                lastStatusBanner = "All vehicle faults cleared"
            )
        }
    }

    fun dismissAlert(id: String) {
        _state.update { current ->
            current.copy(alerts = current.alerts.filterNot { it.id == id })
        }
    }

    fun clearStatusBanner() {
        _state.update { it.copy(lastStatusBanner = null) }
    }
}
