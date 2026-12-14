package com.demo.hmi.mobileapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.demo.hmi.core.model.VehicleTelemetryState
import kotlin.math.roundToInt

/**
 * Companion app Overview screen with vehicle battery hero card and remote control actions.
 */
@Composable
fun OverviewScreen(
    state: VehicleTelemetryState,
    isPreconditioning: Boolean,
    onToggleLock: () -> Unit,
    onToggleCharging: () -> Unit,
    onTogglePreconditioning: () -> Unit,
    onFlashLightsHorn: () -> Unit,
    onSetChargeLimit: (Int) -> Unit,
    onAdjustCabinTemp: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Vehicle Battery & Range Hero Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = state.vehicleName,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (state.isCharging) "Fast Charging Active" else "Parked • Ready",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    AssistChip(
                        onClick = onToggleLock,
                        label = { Text(if (state.isLocked) "Locked" else "Unlocked") },
                        leadingIcon = {
                            Icon(
                                imageVector = if (state.isLocked) Icons.Filled.Lock else Icons.Filled.LockOpen,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = "${state.batteryPercent.roundToInt()}%",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${state.estimatedRangeKm} km est. range",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                LinearProgressIndicator(
                    progress = { (state.batteryPercent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                )

                Text(
                    text = "Odometer: ${state.odometerKm.roundToInt()} km • Outside ${state.outsideTempC}°C",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Quick Remote Commands
        Text(
            text = "Remote Vehicle Controls",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            RemoteActionButton(
                title = if (state.isLocked) "Unlock" else "Lock",
                icon = if (state.isLocked) Icons.Filled.LockOpen else Icons.Filled.Lock,
                active = state.isLocked,
                onClick = onToggleLock,
                modifier = Modifier.weight(1f)
            )
            RemoteActionButton(
                title = if (isPreconditioning) "Stop HVAC" else "Climate",
                icon = Icons.Filled.AcUnit,
                active = isPreconditioning,
                onClick = onTogglePreconditioning,
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            RemoteActionButton(
                title = if (state.isCharging) "Stop Charge" else "Start Charge",
                icon = Icons.Filled.Bolt,
                active = state.isCharging,
                onClick = onToggleCharging,
                modifier = Modifier.weight(1f)
            )
            RemoteActionButton(
                title = "Flash / Horn",
                icon = Icons.Filled.Campaign,
                active = false,
                onClick = onFlashLightsHorn,
                modifier = Modifier.weight(1f)
            )
        }

        // Charge Limit Card
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Daily Charge Limit", fontWeight = FontWeight.SemiBold)
                    Text("${state.chargeLimitPercent}%", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
                Slider(
                    value = state.chargeLimitPercent.toFloat(),
                    onValueChange = { onSetChargeLimit(it.toInt()) },
                    valueRange = 50f..100f
                )
            }
        }

        // Cabin Target Temperature Stepper
        Card(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Cabin Target Temperature", fontWeight = FontWeight.SemiBold)
                    Text(
                        text = if (isPreconditioning) "Pre-conditioning active" else "Standby",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onAdjustCabinTemp(-1) }) {
                        Icon(Icons.Filled.Remove, contentDescription = "Decrease temp")
                    }
                    Text(
                        text = "${state.climate.driverTempC}°C",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = { onAdjustCabinTemp(1) }) {
                        Icon(Icons.Filled.Add, contentDescription = "Increase temp")
                    }
                }
            }
        }
    }
}

@Composable
private fun RemoteActionButton(
    title: String,
    icon: ImageVector,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FilledTonalButton(
        onClick = onClick,
        modifier = modifier.height(54.dp)
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.size(8.dp))
        Text(
            text = title,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
        )
    }
}
