package com.bioauth.companion.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bioauth.companion.model.AlertItem
import com.bioauth.companion.model.RuntimeSnapshot
import com.bioauth.companion.ui.components.GlassCard
import com.bioauth.companion.ui.components.MetricRow
import com.bioauth.companion.ui.components.SectionTitle
import com.bioauth.companion.ui.components.SnapshotDemoBanner
import com.bioauth.companion.ui.components.StatusPill
import com.bioauth.companion.ui.theme.BioBorder
import com.bioauth.companion.ui.theme.BioGreen
import com.bioauth.companion.ui.theme.BioMuted
import com.bioauth.companion.ui.theme.BioRed
import com.bioauth.companion.ui.theme.BioYellow

@Composable
fun AlertsScreen(snapshot: RuntimeSnapshot) {
    val openAlerts = snapshot.alerts.count { !it.acknowledged }
    val criticalAlerts = snapshot.alerts.count { it.severity.equals("critical", ignoreCase = true) || it.severity.equals("high", ignoreCase = true) }

    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SnapshotDemoBanner(snapshot)

        SectionTitle("Alert Inbox")
        GlassCard {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                MetricRow("Open alerts", openAlerts.toString(), if (openAlerts == 0) BioGreen else BioYellow)
                MetricRow("High priority", criticalAlerts.toString(), if (criticalAlerts == 0) BioGreen else BioRed)
                MetricRow("Source", snapshot.sourceLabel, if (snapshot.liveConnected) BioGreen else BioYellow)
                MetricRow("Notification mode", "Local only", BioGreen)
            }
        }

        if (snapshot.alerts.isEmpty()) {
            EmptyAlertsCard()
        } else {
            snapshot.alerts.forEach { alert ->
                AlertCard(alert)
            }
        }
        Spacer(modifier = Modifier.height(80.dp))
    }
}

@Composable
private fun EmptyAlertsCard() {
    GlassCard {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            StatusPill(text = "Clear", color = BioGreen)
            Text(
                text = "No open alerts for the current snapshot.",
                color = BioMuted,
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "BioAuth Companion will keep alert display read-only and local to this phone.",
                color = BioMuted,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun AlertCard(alert: AlertItem) {
    val color = when (alert.severity.lowercase()) {
        "critical", "high" -> BioRed
        "medium" -> BioYellow
        else -> BioGreen
    }
    GlassCard {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = alert.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = alert.type,
                        color = BioMuted,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                StatusPill(text = alert.severity, color = color)
            }
            Text(text = alert.message, color = BioMuted, style = MaterialTheme.typography.bodyMedium)
            HorizontalDivider(color = BioBorder.copy(alpha = 0.34f))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = if (alert.acknowledged) "Acknowledged" else "Open alert",
                    color = if (alert.acknowledged) BioGreen else color,
                    style = MaterialTheme.typography.labelMedium
                )
                Text(
                    text = alert.time,
                    color = BioMuted,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}
