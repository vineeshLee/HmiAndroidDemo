package com.demo.hmi.core.simulator

import com.demo.hmi.core.model.AlertSeverity
import com.demo.hmi.core.model.DriveMode
import com.demo.hmi.core.model.Gear
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VehicleSimulatorTest {

    @Test
    fun accelerateInDrive_increasesSpeedAndPower() {
        val simulator = VehicleSimulator()
        simulator.selectGear(Gear.DRIVE)
        simulator.setThrottle(0.8f)

        repeat(20) {
            simulator.stepSimulation(0.1f)
        }

        val state = simulator.state.value
        assertEquals(Gear.DRIVE, state.gear)
        assertTrue("Expected positive speed, was ${state.speedKmh}", state.speedKmh > 40f)
        assertTrue("Expected positive power, was ${state.powerKw}", state.powerKw > 0f)
        assertTrue("Expected non-zero RPM, was ${state.rpm}", state.rpm > 0)
    }

    @Test
    fun shiftToParkWhileMoving_isBlockedWithBanner() {
        val simulator = VehicleSimulator()
        simulator.selectGear(Gear.DRIVE)
        simulator.setThrottle(1.0f)
        repeat(10) { simulator.stepSimulation(0.1f) }

        simulator.selectGear(Gear.PARK)

        val state = simulator.state.value
        assertEquals(Gear.DRIVE, state.gear)
        assertTrue(state.lastStatusBanner?.contains("Reduce speed") == true)
    }

    @Test
    fun sportMode_producesHigherPowerThanEcoMode() {
        val ecoSim = VehicleSimulator()
        ecoSim.selectGear(Gear.DRIVE)
        ecoSim.setDriveMode(DriveMode.ECO)
        ecoSim.setThrottle(1.0f)
        ecoSim.stepSimulation(0.5f)

        val sportSim = VehicleSimulator()
        sportSim.selectGear(Gear.DRIVE)
        sportSim.setDriveMode(DriveMode.SPORT)
        sportSim.setThrottle(1.0f)
        sportSim.stepSimulation(0.5f)

        assertTrue(sportSim.state.value.powerKw > ecoSim.state.value.powerKw)
    }

    @Test
    fun faultInjectionAndClear_updatesAlertsAndTelemetry() {
        val simulator = VehicleSimulator()
        simulator.injectLowTireFault()
        simulator.injectThermalWarning()

        val faulted = simulator.state.value
        assertTrue(faulted.alerts.any { it.code == "TPMS-04" && it.severity == AlertSeverity.WARNING })
        assertTrue(faulted.alerts.any { it.code == "BMS-12" && it.severity == AlertSeverity.CRITICAL })
        assertEquals(54, faulted.batteryTempC)

        simulator.clearFaults()
        val cleared = simulator.state.value
        assertFalse(cleared.alerts.any { it.code == "TPMS-04" })
        assertEquals(31, cleared.batteryTempC)
        assertEquals(36.1f, cleared.tirePressures.rearRightPsi, 0.01f)
    }
}
