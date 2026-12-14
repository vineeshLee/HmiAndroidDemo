package com.demo.hmi.hmiapp.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Highlight
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.demo.hmi.core.model.AlertSeverity
import com.demo.hmi.core.model.VehicleTelemetryState
import com.demo.hmi.hmiapp.ui.theme.HmiColors
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/**
 * Persistent top vehicle status bar displaying telltales, gear indicator, battery, and alerts.
 */
@Composable
fun HmiStatusBar(
    state: VehicleTelemetryState,
    onToggleLeftSignal: () -> Unit,
    onToggleRightSignal: () -> Unit,
    onToggleHeadlights: () -> Unit,
    onToggleLock: () -> Unit,
    onOpenAlerts: () -> Unit,
    modifier: Modifier = Modifier
) {
    var blinkOn by remember { mutableStateOf(true) }
    LaunchedEffect(state.leftTurnSignal, state.rightTurnSignal) {
        if (state.leftTurnSignal || state.rightTurnSignal) {
            while (true) {
                blinkOn = !blinkOn
                delay(420L)
            }
        } else {
            blinkOn = true
        }
    }

    val leftTint by animateColorAsState(
        targetValue = if (state.leftTurnSignal && blinkOn) HmiColors.RegenGreen else HmiColors.TextMuted.copy(alpha = 0.35f),
        label = "leftSignal"
    )
    val rightTint by animateColorAsState(
        targetValue = if (state.rightTurnSignal && blinkOn) HmiColors.RegenGreen else HmiColors.TextMuted.copy(alpha = 0.35f),
        label = "rightSignal"
    )
    val highAlerts = state.alerts.count { it.severity != AlertSeverity.INFO }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(HmiColors.Surface)
            .border(1.dp, HmiColors.Border)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left: Telltales & signals
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = "Left Signal",
                tint = leftTint,
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onToggleLeftSignal)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Right Signal",
                tint = rightTint,
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onToggleRightSignal)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Icon(
                imageVector = Icons.Filled.Highlight,
                contentDescription = "Headlights",
                tint = if (state.headlightsOn) HmiColors.PrimaryCyan else HmiColors.TextMuted.copy(alpha = 0.4f),
                modifier = Modifier
                    .size(22.dp)
                    .clickable(onClick = onToggleHeadlights)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Icon(
                imageVector = if (state.isLocked) Icons.Filled.Lock else Icons.Filled.LockOpen,
                contentDescription = "Door Lock",
                tint = if (state.isLocked) HmiColors.WarningAmber else HmiColors.SecondaryTeal,
                modifier = Modifier
                    .size(20.dp)
                    .clickable(onClick = onToggleLock)
            )
        }

        // Center: Vehicle title, gear, mode, ambient temp
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.DirectionsCar,
                contentDescription = null,
                tint = HmiColors.PrimaryCyan,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = state.vehicleName,
                color = HmiColors.TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Box(
                modifier = Modifier
                    .background(HmiColors.SurfaceElevated, RoundedCornerShape(6.dp))
                    .border(1.dp, HmiColors.Border, RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "${state.gear.label} • ${state.driveMode.label.uppercase()}",
                    color = HmiColors.PrimaryCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "${state.outsideTempC}°C",
                color = HmiColors.TextMuted,
                fontSize = 13.sp
            )
        }

        // Right: Alerts + Battery
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (highAlerts > 0) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(HmiColors.WarningAmber.copy(alpha = 0.16f))
                        .border(1.dp, HmiColors.WarningAmber, RoundedCornerShape(8.dp))
                        .clickable(onClick = onOpenAlerts)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Warning,
                        contentDescription = "Active Alerts",
                        tint = HmiColors.WarningAmber,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "$highAlerts Alert",
                        color = HmiColors.WarningAmber,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.BatteryChargingFull,
                    contentDescription = "Battery",
                    tint = if (state.isCharging) HmiColors.RegenGreen else HmiColors.PrimaryCyan,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${state.batteryPercent.roundToInt()}% • ${state.estimatedRangeKm} km",
                    color = HmiColors.TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
