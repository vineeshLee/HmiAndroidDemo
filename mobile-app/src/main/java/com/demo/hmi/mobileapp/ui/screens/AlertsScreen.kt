package com.demo.hmi.mobileapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.demo.hmi.core.model.AlertSeverity
import com.demo.hmi.core.model.VehicleAlert

/**
 * Companion app Alerts & Diagnostics screen with FilterChips, fault demo actions, and Android Share export.
 */
@Composable
fun AlertsScreen(
    alerts: List<VehicleAlert>,
    activeFilter: AlertSeverity?,
    onSetFilter: (AlertSeverity?) -> Unit,
    onInjectLowTireFault: () -> Unit,
    onClearFaults: () -> Unit,
    onDismissAlert: (String) -> Unit,
    onShareHealthReport: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visibleAlerts = if (activeFilter == null) {
        alerts
    } else {
        alerts.filter { it.severity == activeFilter }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = activeFilter == null,
                    onClick = { onSetFilter(null) },
                    label = { Text("All (${alerts.size})") }
                )
                AlertSeverity.entries.forEach { severity ->
                    FilterChip(
                        selected = activeFilter == severity,
                        onClick = { onSetFilter(if (activeFilter == severity) null else severity) },
                        label = { Text(severity.label) }
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(onClick = onInjectLowTireFault, modifier = Modifier.weight(1f)) {
                    Text("Simulate Tire Alert")
                }
                OutlinedButton(onClick = onClearFaults, modifier = Modifier.weight(1f)) {
                    Text("Reset Faults")
                }
            }
        }

        item {
            Button(
                onClick = onShareHealthReport,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.Share, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Share Vehicle Health Report")
            }
        }

        if (visibleAlerts.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "No alerts match the selected filter.",
                        modifier = Modifier.padding(18.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(visibleAlerts, key = { it.id }) { alert ->
                val containerColor = when (alert.severity) {
                    AlertSeverity.CRITICAL -> MaterialTheme.colorScheme.errorContainer
                    AlertSeverity.WARNING -> MaterialTheme.colorScheme.tertiaryContainer
                    AlertSeverity.INFO -> MaterialTheme.colorScheme.surfaceVariant
                }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = containerColor)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${alert.code} • ${alert.severity.label}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                            TextButton(onClick = { onDismissAlert(alert.id) }) {
                                Text("Dismiss")
                            }
                        }
                        Text(alert.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(alert.description, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = alert.timestampLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }
            }
        }
    }
}
