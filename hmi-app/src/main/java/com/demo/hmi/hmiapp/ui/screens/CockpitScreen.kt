package com.demo.hmi.hmiapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.demo.hmi.core.model.DriveMode
import com.demo.hmi.core.model.Gear
import com.demo.hmi.core.model.VehicleTelemetryState
import com.demo.hmi.hmiapp.ui.components.AdasLanePreview
import com.demo.hmi.hmiapp.ui.components.PowerRegenGauge
import com.demo.hmi.hmiapp.ui.components.SpeedometerGauge
import com.demo.hmi.hmiapp.ui.theme.HmiColors
import kotlin.math.roundToInt

/**
 * Primary instrument cluster & interactive drive simulator view for the Cockpit HMI.
 */
@Composable
fun CockpitScreen(
    state: VehicleTelemetryState,
    onSelectGear: (Gear) -> Unit,
    onSetThrottle: (Float) -> Unit,
    onSetDriveMode: (DriveMode) -> Unit,
    onToggleAdas: () -> Unit,
    onToggleCharging: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxSize()
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Left/Center: Instrument Cluster Gauges + ADAS Lane Preview
        Column(
            modifier = Modifier
                .weight(1.45f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(18.dp))
                .background(HmiColors.Surface)
                .border(1.dp, HmiColors.Border, RoundedCornerShape(18.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SpeedometerGauge(
                    speedKmh = state.speedKmh,
                    maxSpeedKmh = state.driveMode.maxSpeedKmh,
                    gear = state.gear,
                    odometerKm = state.odometerKm
                )

                AdasLanePreview(
                    adasActive = state.adasActive,
                    cruiseTargetKmh = state.cruiseTargetKmh,
                    speedKmh = state.speedKmh,
                    modifier = Modifier
                        .width(150.dp)
                        .height(190.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(HmiColors.Background)
                        .border(1.dp, HmiColors.Border, RoundedCornerShape(14.dp))
                )

                PowerRegenGauge(
                    powerKw = state.powerKw,
                    rpm = state.rpm,
                    batteryPercent = state.batteryPercent
                )
            }

            // Bottom telemetry metrics strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(HmiColors.SurfaceElevated)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricTile(label = "TRIP", value = "${"%.1f".format(state.tripDistanceKm)} km")
                MetricTile(label = "PACK TEMP", value = "${state.batteryTempC}°C")
                MetricTile(label = "MOTOR", value = "${state.motorTempC}°C")
                MetricTile(
                    label = "CABIN",
                    value = "${state.climate.driverTempC}° / ${state.climate.passengerTempC}°"
                )
                MetricTile(
                    label = "CHARGE",
                    value = if (state.isCharging) "ACTIVE" else "LIMIT ${state.chargeLimitPercent}%"
                )
            }
        }

        // Right: Interactive Drive Controls & Simulation Bench
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(18.dp))
                .background(HmiColors.Surface)
                .border(1.dp, HmiColors.Border, RoundedCornerShape(18.dp))
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "DRIVE SIMULATOR",
                color = HmiColors.PrimaryCyan,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )

            // Gear Selector P / R / N / D
            Text("Gear Selector", color = HmiColors.TextMuted, fontSize = 12.sp)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Gear.entries.forEach { gear ->
                    val selected = gear == state.gear
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (selected) HmiColors.PrimaryCyan else HmiColors.SurfaceElevated
                            )
                            .border(
                                1.dp,
                                if (selected) HmiColors.PrimaryCyan else HmiColors.Border,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { onSelectGear(gear) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = gear.label,
                            color = if (selected) HmiColors.Background else HmiColors.TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            // Drive Mode Selector
            Text("Drive Mode", color = HmiColors.TextMuted, fontSize = 12.sp)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DriveMode.entries.forEach { mode ->
                    val selected = mode == state.driveMode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (selected) HmiColors.SecondaryTeal.copy(alpha = 0.22f)
                                else HmiColors.SurfaceElevated
                            )
                            .border(
                                1.dp,
                                if (selected) HmiColors.SecondaryTeal else HmiColors.Border,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { onSetDriveMode(mode) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = mode.label,
                            color = if (selected) HmiColors.SecondaryTeal else HmiColors.TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Throttle / Brake pedal slider
            val pedalPct = (state.throttleInput * 100f).roundToInt()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Brake / Throttle Pedal", color = HmiColors.TextMuted, fontSize = 12.sp)
                Text(
                    text = when {
                        pedalPct > 0 -> "+$pedalPct% Throttle"
                        pedalPct < 0 -> "$pedalPct% Brake"
                        else -> "Coast"
                    },
                    color = when {
                        pedalPct > 0 -> HmiColors.PrimaryCyan
                        pedalPct < 0 -> HmiColors.RegenGreen
                        else -> HmiColors.TextMuted
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Slider(
                value = state.throttleInput,
                onValueChange = onSetThrottle,
                valueRange = -1f..1f,
                colors = SliderDefaults.colors(
                    thumbColor = HmiColors.PrimaryCyan,
                    activeTrackColor = HmiColors.PrimaryCyan,
                    inactiveTrackColor = HmiColors.SurfaceElevated
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onSetThrottle(-0.85f) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Brake", fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = { onSetThrottle(0f) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Coast", fontSize = 12.sp)
                }
                Button(
                    onClick = {
                        if (state.gear != Gear.DRIVE) onSelectGear(Gear.DRIVE)
                        onSetThrottle(0.65f)
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = HmiColors.PrimaryCyan)
                ) {
                    Text("Drive", color = HmiColors.Background, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            // ADAS & Charging toggles
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(HmiColors.SurfaceElevated)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Pilot Assist (ADAS)", color = HmiColors.TextPrimary, fontSize = 13.sp)
                    Text("Lane keep & adaptive cruise", color = HmiColors.TextMuted, fontSize = 11.sp)
                }
                Switch(checked = state.adasActive, onCheckedChange = { onToggleAdas() })
            }

            Button(
                onClick = onToggleCharging,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (state.isCharging) HmiColors.RegenGreen else HmiColors.SurfaceElevated
                )
            ) {
                Text(
                    text = if (state.isCharging) "Stop Charging (${state.batteryPercent.roundToInt()}%)" else "Simulate Fast Charge (Park)",
                    color = if (state.isCharging) HmiColors.Background else HmiColors.TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun MetricTile(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, color = HmiColors.TextMuted, fontSize = 10.sp)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = value, color = HmiColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}
