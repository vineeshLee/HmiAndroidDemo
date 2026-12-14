package com.demo.hmi.mobileapp.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.demo.hmi.core.model.TripRecord
import kotlin.math.roundToInt

/**
 * Companion app Trips & Efficiency Analytics screen with Canvas bar chart and trip detail dialog.
 */
@Composable
fun TripsScreen(
    trips: List<TripRecord>,
    modifier: Modifier = Modifier
) {
    var selectedTrip by remember { mutableStateOf<TripRecord?>(null) }

    val totalDistance = trips.sumOf { it.distanceKm.toDouble() }.toFloat()
    val totalEnergy = trips.sumOf { it.energyUsedKwh.toDouble() }.toFloat()
    val avgWhKm = if (trips.isNotEmpty()) trips.map { it.avgEfficiencyWhPerKm }.average().roundToInt() else 0

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KpiCard("Distance", "${"%.1f".format(totalDistance)} km", Modifier.weight(1f))
                KpiCard("Efficiency", "$avgWhKm Wh/km", Modifier.weight(1f))
                KpiCard("Energy", "${"%.1f".format(totalEnergy)} kWh", Modifier.weight(1f))
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Trip Efficiency (Wh/km)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    EfficiencyBarChart(
                        trips = trips,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                    )
                }
            }
        }

        item {
            Text(
                text = "Recent Journeys",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        items(trips, key = { it.id }) { trip ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedTrip = trip }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(trip.title, fontWeight = FontWeight.Bold)
                        Text(
                            text = "${trip.dateLabel} • ${trip.durationMin} min",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${"%.1f".format(trip.distanceKm)} km",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${trip.avgEfficiencyWhPerKm} Wh/km",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    selectedTrip?.let { trip ->
        AlertDialog(
            onDismissRequest = { selectedTrip = null },
            title = { Text(trip.title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Date: ${trip.dateLabel}")
                    Text("Distance: ${"%.1f".format(trip.distanceKm)} km")
                    Text("Duration: ${trip.durationMin} minutes")
                    Text("Energy Used: ${"%.2f".format(trip.energyUsedKwh)} kWh")
                    Text("Average Consumption: ${trip.avgEfficiencyWhPerKm} Wh/km")
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedTrip = null }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun KpiCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun EfficiencyBarChart(trips: List<TripRecord>, modifier: Modifier = Modifier) {
    val barColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val maxVal = (trips.maxOfOrNull { it.avgEfficiencyWhPerKm } ?: 200).coerceAtLeast(1)

    Canvas(modifier = modifier) {
        if (trips.isEmpty()) return@Canvas
        val slotWidth = size.width / trips.size
        val barWidth = slotWidth * 0.45f
        trips.forEachIndexed { idx, trip ->
            val ratio = (trip.avgEfficiencyWhPerKm.toFloat() / maxVal).coerceIn(0.1f, 1f)
            val left = idx * slotWidth + (slotWidth - barWidth) / 2f
            drawRoundRect(
                color = trackColor,
                topLeft = Offset(left, 0f),
                size = Size(barWidth, size.height),
                cornerRadius = CornerRadius(12f, 12f)
            )
            val barH = size.height * ratio
            drawRoundRect(
                color = barColor,
                topLeft = Offset(left, size.height - barH),
                size = Size(barWidth, barH),
                cornerRadius = CornerRadius(12f, 12f)
            )
        }
    }
}
