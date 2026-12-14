package com.demo.hmi.mobileapp

import com.demo.hmi.core.model.AlertSeverity
import com.demo.hmi.core.simulator.VehicleSimulator
import com.demo.hmi.mobileapp.ui.theme.ThemePreference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MobileViewModelTest {

    @Test
    fun companionActionsAndReport_reflectTelemetryState() {
        val simulator = VehicleSimulator()
        val viewModel = MobileViewModel(simulator = simulator, startLoop = false)

        viewModel.setThemePreference(ThemePreference.DARK)
        assertEquals(ThemePreference.DARK, viewModel.themePreference.value)

        viewModel.toggleLock()
        assertTrue(viewModel.telemetry.value.isLocked)

        viewModel.injectLowTireFault()
        viewModel.setAlertFilter(AlertSeverity.WARNING)

        val report = viewModel.buildHealthReportText()
        assertTrue(report.contains("TPMS-04"))
        assertTrue(report.contains("Locked: true"))
    }
}
