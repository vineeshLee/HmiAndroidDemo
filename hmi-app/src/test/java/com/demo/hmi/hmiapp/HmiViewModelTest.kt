package com.demo.hmi.hmiapp

import com.demo.hmi.core.model.DriveMode
import com.demo.hmi.core.model.Gear
import com.demo.hmi.core.simulator.VehicleSimulator
import org.junit.Assert.assertEquals
import org.junit.Test

class HmiViewModelTest {

    @Test
    fun navigationAndControls_updateStateCorrectly() {
        val simulator = VehicleSimulator()
        val viewModel = HmiViewModel(simulator = simulator, startLoop = false)

        viewModel.navigateTo(HmiDestination.CLIMATE)
        assertEquals(HmiDestination.CLIMATE, viewModel.activeDestination.value)

        viewModel.adjustDriverTemp(2)
        assertEquals(23, viewModel.telemetry.value.climate.driverTempC)

        viewModel.selectGear(Gear.DRIVE)
        viewModel.setDriveMode(DriveMode.SPORT)
        assertEquals(Gear.DRIVE, viewModel.telemetry.value.gear)
        assertEquals(DriveMode.SPORT, viewModel.telemetry.value.driveMode)
    }
}
