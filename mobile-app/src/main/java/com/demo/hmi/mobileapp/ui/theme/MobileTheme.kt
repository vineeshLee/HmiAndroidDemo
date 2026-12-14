package com.demo.hmi.mobileapp.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

enum class ThemePreference(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

private val LightColors = lightColorScheme(
    primary = Color(0xFF006494),
    secondary = Color(0xFF006A60),
    tertiary = Color(0xFF475D92),
    background = Color(0xFFF6FAFE),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFE7EFF7)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF7BD0FF),
    secondary = Color(0xFF53DBC9),
    tertiary = Color(0xFFB4C5FF),
    background = Color(0xFF0E141B),
    surface = Color(0xFF161E29),
    surfaceVariant = Color(0xFF222C3B)
)

@Composable
fun MobileDemoTheme(
    preference: ThemePreference = ThemePreference.SYSTEM,
    useDynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val darkTheme = when (preference) {
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
    }

    val colorScheme = when {
        useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
