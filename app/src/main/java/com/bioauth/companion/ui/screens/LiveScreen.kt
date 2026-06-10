package com.bioauth.companion.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bioauth.companion.model.RuntimeSnapshot
import com.bioauth.companion.ui.components.GlassCard
import com.bioauth.companion.ui.components.MetricRow
import com.bioauth.companion.ui.components.SectionTitle
import com.bioauth.companion.ui.components.SnapshotDemoBanner
import com.bioauth.companion.ui.components.StatusHero
import com.bioauth.companion.ui.components.StatusPill
import com.bioauth.companion.ui.theme.BioGreen
import com.bioauth.companion.ui.theme.BioMuted
import com.bioauth.companion.ui.theme.BioRed
import com.bioauth.companion.ui.theme.BioYellow

@Composable
fun LiveScreen(snapshot: RuntimeSnapshot) {
    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SnapshotDemoBanner(snapshot)
        StatusHero(snapshot)

        SectionTitle("Runtime Details")
        GlassCard {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                MetricRow("Monitor", if (snapshot.runtimeActive) "Active" else "Inactive", if (snapshot.runtimeActive) BioGreen else BioMuted)
                MetricRow("Status code", snapshot.statusCode, if (snapshot.stale) BioYellow else BioGreen)
                MetricRow("Decision", snapshot.decision, if (snapshot.decision.equals("Intruder", ignoreCase = true)) BioRed else if (snapshot.decision.equals("Suspicious", ignoreCase = true)) BioYellow else BioGreen)
                MetricRow("Risk", "${snapshot.risk}%", if (snapshot.risk >= 85) BioRed else if (snapshot.risk >= 60) BioYellow else BioGreen)
                MetricRow("Trust", snapshot.trustLabel, if (snapshot.risk >= 85) BioRed else if (snapshot.risk >= 60) BioYellow else BioGreen)
                MetricRow("Awaiting evidence", if (snapshot.awaitingEvidence) "Yes" else "No", if (snapshot.awaitingEvidence) BioYellow else BioGreen)
                MetricRow("Technical issue", if (snapshot.technicalFailure) "Yes" else "No", if (snapshot.technicalFailure) BioRed else BioGreen)
            }
        }

        SectionTitle("Session")
        GlassCard {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                MetricRow("Active session", if (snapshot.sessionSummary.activeSession) "Yes" else "No", if (snapshot.sessionSummary.activeSession) BioGreen else BioMuted)
                MetricRow("Sample window", snapshot.sessionSummary.sampleWindow, BioMuted)
                MetricRow("Current flow", snapshot.sessionSummary.currentFlow, BioMuted)
                MetricRow("Evidence state", snapshot.sessionSummary.evidenceState, if (snapshot.technicalFailure || snapshot.awaitingEvidence || snapshot.stale) BioYellow else BioGreen)
                MetricRow("Read-only", if (snapshot.readOnly) "Enabled" else "Unexpected", if (snapshot.readOnly) BioGreen else BioRed)
            }
        }

        SectionTitle("Recent Events")
        if (snapshot.eventLog.isEmpty()) {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusPill(text = "No events", color = BioMuted)
                    Text(
                        text = "No runtime events are available for this snapshot.",
                        color = BioMuted,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else {
            snapshot.eventLog.forEach { event ->
                GlassCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = event.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = event.detail,
                            style = MaterialTheme.typography.bodyMedium,
                            color = BioMuted
                        )
                        Text(
                            text = event.time,
                            style = MaterialTheme.typography.labelMedium,
                            color = BioYellow
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(80.dp))
    }
}
