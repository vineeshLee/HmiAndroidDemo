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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.demo.hmi.core.model.MediaState
import com.demo.hmi.hmiapp.ui.theme.HmiColors

/**
 * Infotainment media player screen with simulated playback, queue selection, and audio controls.
 */
@Composable
fun MediaScreen(
    media: MediaState,
    onTogglePlayPause: () -> Unit,
    onNextTrack: () -> Unit,
    onPreviousTrack: () -> Unit,
    onSeekTo: (Int) -> Unit,
    onSetVolume: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val track = media.currentTrack
    val accent = Color(track.accentHex)

    Row(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Now Playing Card
        Column(
            modifier = Modifier
                .weight(1.2f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(18.dp))
                .background(HmiColors.Surface)
                .border(1.dp, HmiColors.Border, RoundedCornerShape(18.dp))
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(104.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(accent.copy(alpha = 0.85f), HmiColors.SurfaceElevated)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.MusicNote,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(44.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("NOW PLAYING", color = accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = track.title,
                        color = HmiColors.TextPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(text = track.artist, color = HmiColors.TextMuted, fontSize = 14.sp)
                    Text(text = track.album, color = HmiColors.TextMuted.copy(alpha = 0.7f), fontSize = 12.sp)
                }
            }

            Column {
                Slider(
                    value = media.positionSec.toFloat(),
                    onValueChange = { onSeekTo(it.toInt()) },
                    valueRange = 0f..track.durationSec.toFloat(),
                    colors = SliderDefaults.colors(
                        thumbColor = accent,
                        activeTrackColor = accent
                    )
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(formatDuration(media.positionSec), color = HmiColors.TextMuted, fontSize = 12.sp)
                    Text(formatDuration(track.durationSec), color = HmiColors.TextMuted, fontSize = 12.sp)
                }
            }

            // Transport controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(HmiColors.SurfaceElevated)
                        .clickable(onClick = onPreviousTrack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.SkipPrevious, contentDescription = "Previous", tint = HmiColors.TextPrimary)
                }

                Spacer(modifier = Modifier.size(20.dp))

                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(accent)
                        .clickable(onClick = onTogglePlayPause),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (media.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = "Play/Pause",
                        tint = HmiColors.Background,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Spacer(modifier = Modifier.size(20.dp))

                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(HmiColors.SurfaceElevated)
                        .clickable(onClick = onNextTrack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.SkipNext, contentDescription = "Next", tint = HmiColors.TextPrimary)
                }
            }

            // Volume bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Volume", tint = HmiColors.TextMuted)
                Slider(
                    value = media.volume.toFloat(),
                    onValueChange = { onSetVolume(it.toInt()) },
                    valueRange = 0f..100f,
                    modifier = Modifier.weight(1f),
                    colors = SliderDefaults.colors(
                        thumbColor = HmiColors.PrimaryCyan,
                        activeTrackColor = HmiColors.PrimaryCyan
                    )
                )
                Text("${media.volume}%", color = HmiColors.TextMuted, fontSize = 12.sp)
            }
        }

        // Up Next Playlist
        Column(
            modifier = Modifier
                .weight(0.9f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(18.dp))
                .background(HmiColors.Surface)
                .border(1.dp, HmiColors.Border, RoundedCornerShape(18.dp))
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("CABIN AUDIO QUEUE", color = HmiColors.PrimaryCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            media.tracks.forEachIndexed { index, item ->
                val isCurrent = index == media.currentIndex
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isCurrent) Color(item.accentHex).copy(alpha = 0.16f)
                            else HmiColors.SurfaceElevated
                        )
                        .border(
                            1.dp,
                            if (isCurrent) Color(item.accentHex) else HmiColors.Border,
                            RoundedCornerShape(12.dp)
                        )
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(item.title, color = HmiColors.TextPrimary, fontWeight = FontWeight.Bold)
                        Text("${item.artist} • ${item.album}", color = HmiColors.TextMuted, fontSize = 12.sp)
                    }
                    Text(formatDuration(item.durationSec), color = HmiColors.TextMuted, fontSize = 12.sp)
                }
            }
        }
    }
}

private fun formatDuration(totalSeconds: Int): String {
    val min = totalSeconds / 60
    val sec = totalSeconds % 60
    return "%d:%02d".format(min, sec)
}
