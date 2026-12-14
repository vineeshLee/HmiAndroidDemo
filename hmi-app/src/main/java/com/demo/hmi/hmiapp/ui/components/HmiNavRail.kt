package com.demo.hmi.hmiapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.demo.hmi.hmiapp.HmiDestination
import com.demo.hmi.hmiapp.ui.theme.HmiColors

/**
 * Left vertical navigation rail tailored for automotive touchscreen ergonomics.
 */
@Composable
fun HmiNavRail(
    activeDestination: HmiDestination,
    alertBadgeCount: Int,
    onSelectDestination: (HmiDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .width(86.dp)
            .background(HmiColors.Surface)
            .border(1.dp, HmiColors.Border)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HmiDestination.entries.forEach { destination ->
            val selected = destination == activeDestination
            val icon = destinationIcon(destination)
            val label = if (destination == HmiDestination.DIAGNOSTICS && alertBadgeCount > 0) {
                "${destination.title} ($alertBadgeCount)"
            } else {
                destination.title
            }

            Column(
                modifier = Modifier
                    .width(70.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (selected) HmiColors.PrimaryCyan.copy(alpha = 0.16f) else HmiColors.SurfaceElevated
                    )
                    .border(
                        width = 1.dp,
                        color = if (selected) HmiColors.PrimaryCyan else HmiColors.Border,
                        shape = RoundedCornerShape(14.dp)
                    )
                    .clickable { onSelectDestination(destination) }
                    .padding(vertical = 12.dp, horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = destination.title,
                    tint = if (selected) HmiColors.PrimaryCyan else HmiColors.TextMuted,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = label,
                    color = if (selected) HmiColors.TextPrimary else HmiColors.TextMuted,
                    fontSize = 11.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1
                )
            }
        }
    }
}

private fun destinationIcon(destination: HmiDestination): ImageVector = when (destination) {
    HmiDestination.COCKPIT -> Icons.Filled.Speed
    HmiDestination.CLIMATE -> Icons.Filled.AcUnit
    HmiDestination.MEDIA -> Icons.Filled.MusicNote
    HmiDestination.DIAGNOSTICS -> Icons.Filled.Build
}
