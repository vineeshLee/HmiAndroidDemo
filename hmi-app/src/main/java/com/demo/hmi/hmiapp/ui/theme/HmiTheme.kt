package com.demo.hmi.hmiapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object HmiColors {
    val Background = Color(0xFF090D16)
    val Surface = Color(0xFF111827)
    val SurfaceElevated = Color(0xFF1A2334)
    val Border = Color(0xFF28354D)
    val PrimaryCyan = Color(0xFF38BDF8)
    val SecondaryTeal = Color(0xFF2DD4BF)
    val RegenGreen = Color(0xFF34D399)
    val WarningAmber = Color(0xFFFBBF24)
    val CriticalRed = Color(0xFFF87171)
    val TextPrimary = Color(0xFFF8FAFC)
    val TextMuted = Color(0xFF94A3B8)
}

private val HmiDarkColorScheme = darkColorScheme(
    primary = HmiColors.PrimaryCyan,
    secondary = HmiColors.SecondaryTeal,
    tertiary = HmiColors.RegenGreen,
    background = HmiColors.Background,
    surface = HmiColors.Surface,
    surfaceVariant = HmiColors.SurfaceElevated,
    onPrimary = Color(0xFF04131F),
    onBackground = HmiColors.TextPrimary,
    onSurface = HmiColors.TextPrimary,
    onSurfaceVariant = HmiColors.TextMuted,
    error = HmiColors.CriticalRed
)

@Composable
fun HmiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = HmiDarkColorScheme,
        content = content
    )
}
