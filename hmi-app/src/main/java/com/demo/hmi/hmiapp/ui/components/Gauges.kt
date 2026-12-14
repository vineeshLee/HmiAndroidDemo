package com.demo.hmi.hmiapp.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.demo.hmi.core.model.Gear
import com.demo.hmi.hmiapp.ui.theme.HmiColors
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Circular cockpit speedometer gauge rendered via Jetpack Compose Canvas.
 */
@Composable
fun SpeedometerGauge(
    speedKmh: Float,
    maxSpeedKmh: Float,
    gear: Gear,
    odometerKm: Float,
    modifier: Modifier = Modifier
) {
    val animatedSpeed by animateFloatAsState(
        targetValue = speedKmh.coerceIn(0f, maxSpeedKmh),
        animationSpec = tween(durationMillis = 120),
        label = "speedGauge"
    )
    val fraction = (animatedSpeed / maxSpeedKmh).coerceIn(0f, 1f)

    Box(
        modifier = modifier.size(210.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 16.dp.toPx()
            val inset = strokePx / 2f + 10.dp.toPx()
            val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
            val topLeft = Offset(inset, inset)
            val startAngle = 150f
            val totalSweep = 240f

            // Track arc
            drawArc(
                color = HmiColors.SurfaceElevated,
                startAngle = startAngle,
                sweepAngle = totalSweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            // Active progress arc
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(HmiColors.PrimaryCyan, HmiColors.SecondaryTeal, HmiColors.PrimaryCyan)
                ),
                startAngle = startAngle,
                sweepAngle = totalSweep * fraction,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            // Tick marks
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerR = arcSize.width / 2f - strokePx * 0.9f
            val tickCount = 12
            for (i in 0..tickCount) {
                val angleDeg = startAngle + (totalSweep / tickCount) * i
                val rad = Math.toRadians(angleDeg.toDouble())
                val innerR = if (i % 2 == 0) outerR - 10.dp.toPx() else outerR - 5.dp.toPx()
                val p1 = Offset(
                    center.x + (innerR * cos(rad)).toFloat(),
                    center.y + (innerR * sin(rad)).toFloat()
                )
                val p2 = Offset(
                    center.x + (outerR * cos(rad)).toFloat(),
                    center.y + (outerR * sin(rad)).toFloat()
                )
                val tickActive = (i.toFloat() / tickCount) <= fraction
                drawLine(
                    color = if (tickActive) HmiColors.PrimaryCyan else HmiColors.Border,
                    start = p1,
                    end = p2,
                    strokeWidth = if (i % 2 == 0) 2.5.dp.toPx() else 1.5.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = gear.label,
                color = HmiColors.PrimaryCyan,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = animatedSpeed.roundToInt().toString(),
                color = HmiColors.TextPrimary,
                fontSize = 48.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "km/h",
                color = HmiColors.TextMuted,
                fontSize = 13.sp
            )
            Text(
                text = "ODO ${odometerKm.roundToInt()} km",
                color = HmiColors.TextMuted,
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
    }
}

/**
 * Bi-directional EV power / regenerative braking gauge rendered via Compose Canvas.
 */
@Composable
fun PowerRegenGauge(
    powerKw: Float,
    rpm: Int,
    batteryPercent: Float,
    modifier: Modifier = Modifier
) {
    val animatedPower by animateFloatAsState(
        targetValue = powerKw.coerceIn(-100f, 250f),
        animationSpec = tween(durationMillis = 120),
        label = "powerGauge"
    )
    val isRegen = animatedPower < -1f
    val arcColor = when {
        isRegen -> HmiColors.RegenGreen
        animatedPower > 180f -> HmiColors.WarningAmber
        else -> HmiColors.PrimaryCyan
    }

    Box(
        modifier = modifier.size(180.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 13.dp.toPx()
            val inset = strokePx / 2f + 10.dp.toPx()
            val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
            val topLeft = Offset(inset, inset)

            // Base track
            drawArc(
                color = HmiColors.SurfaceElevated,
                startAngle = 150f,
                sweepAngle = 240f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            // Zero mark at 215 degrees (bottom-left regen zone, upper-right power zone)
            val zeroAngle = 215f
            if (isRegen) {
                val regenFraction = (abs(animatedPower) / 100f).coerceIn(0f, 1f)
                val sweep = -65f * regenFraction
                drawArc(
                    color = HmiColors.RegenGreen,
                    startAngle = zeroAngle,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            } else {
                val powerFraction = (animatedPower / 250f).coerceIn(0f, 1f)
                val sweep = 175f * powerFraction
                drawArc(
                    color = arcColor,
                    startAngle = zeroAngle,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (isRegen) "REGEN" else "POWER",
                color = arcColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${animatedPower.roundToInt()}",
                color = HmiColors.TextPrimary,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "kW",
                color = HmiColors.TextMuted,
                fontSize = 12.sp
            )
            Text(
                text = "$rpm RPM • ${batteryPercent.roundToInt()}%",
                color = HmiColors.TextMuted,
                fontSize = 10.sp,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
    }
}

/**
 * Stylized ADAS lane-assist visualization showing lane boundaries, cruise speed, and ego vehicle.
 */
@Composable
fun AdasLanePreview(
    adasActive: Boolean,
    cruiseTargetKmh: Int,
    speedKmh: Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.TopCenter
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val laneColor = if (adasActive) HmiColors.PrimaryCyan else HmiColors.Border

            // Perspective road surface
            val roadPath = Path().apply {
                moveTo(w * 0.36f, h * 0.16f)
                lineTo(w * 0.64f, h * 0.16f)
                lineTo(w * 0.90f, h * 0.96f)
                lineTo(w * 0.10f, h * 0.96f)
                close()
            }
            drawPath(roadPath, color = Color(0xFF0E1726))

            // Left & right lane borders
            drawLine(
                color = laneColor,
                start = Offset(w * 0.36f, h * 0.16f),
                end = Offset(w * 0.10f, h * 0.96f),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = laneColor,
                start = Offset(w * 0.64f, h * 0.16f),
                end = Offset(w * 0.90f, h * 0.96f),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )

            // Center dashed divider
            for (segment in 0..3) {
                val t1 = 0.22f + segment * 0.19f
                val t2 = t1 + 0.10f
                drawLine(
                    color = HmiColors.TextMuted.copy(alpha = 0.5f),
                    start = Offset(w * 0.5f, h * t1),
                    end = Offset(w * 0.5f, h * t2),
                    strokeWidth = 2.dp.toPx()
                )
            }

            // Ego vehicle silhouette
            val carWidth = w * 0.28f
            val carHeight = h * 0.22f
            val carLeft = (w - carWidth) / 2f
            val carTop = h * 0.64f
            drawRoundRect(
                color = if (adasActive) HmiColors.PrimaryCyan.copy(alpha = 0.25f) else HmiColors.SurfaceElevated,
                topLeft = Offset(carLeft, carTop),
                size = Size(carWidth, carHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(10.dp.toPx(), 10.dp.toPx())
            )
            drawRoundRect(
                color = laneColor,
                topLeft = Offset(carLeft, carTop),
                size = Size(carWidth, carHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                style = Stroke(width = 2.dp.toPx())
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Text(
                text = if (adasActive) "PILOT ASSIST ON" else "MANUAL DRIVE",
                color = if (adasActive) HmiColors.PrimaryCyan else HmiColors.TextMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (speedKmh > 1f) "Target $cruiseTargetKmh km/h" else "Ready",
                color = HmiColors.TextMuted,
                fontSize = 11.sp
            )
        }
    }
}
