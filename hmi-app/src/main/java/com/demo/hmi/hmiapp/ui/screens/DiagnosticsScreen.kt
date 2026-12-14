package com.demo.hmi.hmiapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.demo.hmi.core.model.AlertSeverity
import com.demo.hmi.core.model.VehicleTelemetryState
import com.demo.hmi.hmiapp.ui.theme.HmiColors

/**
 * Vehicle health, 4-wheel TPMS telemetry, and fault-injection diagnostics bench for HMI demos.
 */
@Composable
fun DiagnosticsScreen(
    state: VehicleTelemetryState,
    onInjectLowTireFault: () -> Unit,
    onInjectThermalWarning: () -> Unit,
    onClearFaults: () -> Unit,
    onDismissAlert: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Left: Tire Pressure & Thermal Cards + Fault Simulator
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(18.dp))
                .background(HmiColors.Surface)
                .border(1.dp, HmiColors.Border, RoundedCornerShape(18.dp))
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("TIRE PRESSURE (TPMS)", color = HmiColors.PrimaryCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TireCard("Front Left", state.tirePressures.frontLeftPsi, Modifier.weight(1f))
                TireCard("Front Right", state.tirePressures.frontRightPsi, Modifier.weight(1f))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TireCard("Rear Left", state.tirePressures.rearLeftPsi, Modifier.weight(1f))
                TireCard("Rear Right", state.tirePressures.rearRightPsi, Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text("FAULT INJECTION DEMO", color = HmiColors.PrimaryCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(onClick = onInjectLowTireFault, modifier = Modifier.weight(1f)) {
                    Text("Low Tire", fontSize = 12.sp)
                }
                OutlinedButton(onClick = onInjectThermalWarning, modifier = Modifier.weight(1f)) {
                    Text("BMS Temp", fontSize = 12.sp)
                }
                Button(
                    onClick = onClearFaults,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = HmiColors.RegenGreen)
                ) {
                    Text("Reset", color = HmiColors.Background, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Right: Active Diagnostic Alerts Feed
        Column(
            modifier = Modifier
                .weight(1.1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(18.dp))
                .background(HmiColors.Surface)
                .border(1.dp, HmiColors.Border, RoundedCornerShape(18.dp))
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "ACTIVE DIAGNOSTICS (${state.alerts.size})",
                color = HmiColors.PrimaryCyan,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )

            if (state.alerts.isEmpty()) {
                Text(
                    text = "All vehicle subsystems nominal. No active DTC alerts.",
                    color = HmiColors.RegenGreen,
                    fontSize = 14.sp
                )
            } else {
                state.alerts.forEach { alert ->
                    val tint = when (alert.severity) {
                        AlertSeverity.CRITICAL -> HmiColors.CriticalRed
                        AlertSeverity.WARNING -> HmiColors.WarningAmber
                        AlertSeverity.INFO -> HmiColors.PrimaryCyan
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(tint.copy(alpha = 0.12f))
                            .border(1.dp, tint.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${alert.code} • ${alert.severity.label.uppercase()}",
                                color = tint,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            TextButton(onClick = { onDismissAlert(alert.id) }) {
                                Text("Dismiss", color = HmiColors.TextMuted, fontSize = 11.sp)
                            }
                        }
                        Text(
                            text = alert.title,
                            color = HmiColors.TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = alert.description,
                            color = HmiColors.TextMuted,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TireCard(label: String, psi: Float, modifier: Modifier = Modifier) {
    val isLow = psi < 30f
    val borderColor = if (isLow) HmiColors.WarningAmber else HmiColors.Border
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(HmiColors.SurfaceElevated)
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Text(label, color = HmiColors.TextMuted, fontSize = 11.sp)
        Text(
            text = "${"%.1f".format(psi)} PSI",
            color = if (isLow) HmiColors.WarningAmber else HmiColors.TextPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
