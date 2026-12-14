package com.demo.hmi.hmiapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.demo.hmi.core.model.ClimateState
import com.demo.hmi.hmiapp.ui.theme.HmiColors

/**
 * Dual-zone HVAC & cabin comfort control screen for the automotive HMI.
 */
@Composable
fun ClimateScreen(
    climate: ClimateState,
    onAdjustDriverTemp: (Int) -> Unit,
    onAdjustPassengerTemp: (Int) -> Unit,
    onSetFanSpeed: (Int) -> Unit,
    onToggleAc: () -> Unit,
    onToggleAuto: () -> Unit,
    onToggleRecirculate: () -> Unit,
    onToggleFrontDefrost: () -> Unit,
    onToggleRearDefrost: () -> Unit,
    onCycleDriverSeatHeat: () -> Unit,
    onCyclePassengerSeatHeat: () -> Unit,
    onToggleSync: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "DUAL-ZONE CABIN CLIMATE",
            color = HmiColors.PrimaryCyan,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )

        // Driver + Passenger temperature zones
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ZoneControlCard(
                zoneTitle = "DRIVER ZONE",
                tempC = climate.driverTempC,
                seatHeatLevel = climate.driverSeatHeat,
                onDec = { onAdjustDriverTemp(-1) },
                onInc = { onAdjustDriverTemp(1) },
                onCycleSeatHeat = onCycleDriverSeatHeat,
                modifier = Modifier.weight(1f)
            )
            ZoneControlCard(
                zoneTitle = if (climate.isSync) "PASSENGER (SYNCED)" else "PASSENGER ZONE",
                tempC = climate.passengerTempC,
                seatHeatLevel = climate.passengerSeatHeat,
                onDec = { onAdjustPassengerTemp(-1) },
                onInc = { onAdjustPassengerTemp(1) },
                onCycleSeatHeat = onCyclePassengerSeatHeat,
                modifier = Modifier.weight(1f)
            )
        }

        // Fan speed slider
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(HmiColors.Surface)
                .border(1.dp, HmiColors.Border, RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Blower Fan Speed", color = HmiColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                Text(
                    text = if (climate.fanSpeed == 0) "OFF" else "Level ${climate.fanSpeed} / 7",
                    color = HmiColors.PrimaryCyan,
                    fontWeight = FontWeight.Bold
                )
            }
            Slider(
                value = climate.fanSpeed.toFloat(),
                onValueChange = { onSetFanSpeed(it.toInt()) },
                valueRange = 0f..7f,
                steps = 6,
                colors = SliderDefaults.colors(
                    thumbColor = HmiColors.PrimaryCyan,
                    activeTrackColor = HmiColors.PrimaryCyan
                )
            )
        }

        // HVAC function toggles
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ClimateTogglePill("AUTO", climate.isAuto, onToggleAuto, Modifier.weight(1f))
            ClimateTogglePill("A/C", climate.isAcOn, onToggleAc, Modifier.weight(1f))
            ClimateTogglePill("SYNC", climate.isSync, onToggleSync, Modifier.weight(1f))
            ClimateTogglePill("RECIRC", climate.isRecirculate, onToggleRecirculate, Modifier.weight(1f))
            ClimateTogglePill("FRONT DEF", climate.isFrontDefrost, onToggleFrontDefrost, Modifier.weight(1f))
            ClimateTogglePill("REAR DEF", climate.isRearDefrost, onToggleRearDefrost, Modifier.weight(1f))
        }
    }
}

@Composable
private fun ZoneControlCard(
    zoneTitle: String,
    tempC: Int,
    seatHeatLevel: Int,
    onDec: () -> Unit,
    onInc: () -> Unit,
    onCycleSeatHeat: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(HmiColors.Surface)
            .border(1.dp, HmiColors.Border, RoundedCornerShape(18.dp))
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(zoneTitle, color = HmiColors.TextMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold)

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(HmiColors.SurfaceElevated)
                    .border(1.dp, HmiColors.Border, CircleShape)
                    .clickable(onClick = onDec),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Remove, contentDescription = "Decrease temp", tint = HmiColors.TextPrimary)
            }

            Text(
                text = "${tempC}°C",
                color = HmiColors.TextPrimary,
                fontSize = 40.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(HmiColors.SurfaceElevated)
                    .border(1.dp, HmiColors.Border, CircleShape)
                    .clickable(onClick = onInc),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Increase temp", tint = HmiColors.TextPrimary)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(
                    if (seatHeatLevel > 0) HmiColors.WarningAmber.copy(alpha = 0.2f)
                    else HmiColors.SurfaceElevated
                )
                .border(
                    1.dp,
                    if (seatHeatLevel > 0) HmiColors.WarningAmber else HmiColors.Border,
                    RoundedCornerShape(10.dp)
                )
                .clickable(onClick = onCycleSeatHeat)
                .padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (seatHeatLevel == 0) "Seat Heater: OFF" else "Seat Heater: Level $seatHeatLevel",
                color = if (seatHeatLevel > 0) HmiColors.WarningAmber else HmiColors.TextMuted,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun ClimateTogglePill(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (active) HmiColors.PrimaryCyan.copy(alpha = 0.2f) else HmiColors.Surface)
            .border(
                1.dp,
                if (active) HmiColors.PrimaryCyan else HmiColors.Border,
                RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (active) HmiColors.PrimaryCyan else HmiColors.TextMuted,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
