package com.bioauth.companion.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bioauth.companion.model.RuntimeSnapshot
import com.bioauth.companion.ui.components.CompactInfoCard
import com.bioauth.companion.ui.components.GlassCard
import com.bioauth.companion.ui.components.HeaderLogo
import com.bioauth.companion.ui.components.MetricRow
import com.bioauth.companion.ui.components.ReadOnlyBoundaryCard
import com.bioauth.companion.ui.components.SectionTitle
import com.bioauth.companion.ui.components.SnapshotDemoBanner
import com.bioauth.companion.ui.components.StatusHero
import com.bioauth.companion.ui.theme.BioGreen
import com.bioauth.companion.ui.theme.BioMuted
import com.bioauth.companion.ui.theme.BioRed
import com.bioauth.companion.ui.theme.BioYellow

@Composable
fun OverviewScreen(snapshot: RuntimeSnapshot) {
    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        HeaderLogo(
            title = "BioAuth Companion",
            subtitle = "Secure mobile status viewer for BioAuth Desktop",
            phase = ""
        )
        SnapshotDemoBanner(snapshot)
        StatusHero(snapshot)

        CompactInfoCard(
            title = if (snapshot.liveConnected) "Desktop status is live" else "Desktop status is not live",
            body = if (snapshot.liveConnected) {
                "This screen is reading the paired Desktop API and showing the latest safe snapshot."
            } else {
                "The companion clearly marks offline, stale, and demo states so old data is never presented as live."
            },
            status = if (snapshot.liveConnected) "Online" else "Stale",
            color = if (snapshot.liveConnected) BioGreen else BioYellow
        )

        SectionTitle("Protection Summary")
        GlassCard {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                MetricRow("Profile", if (snapshot.profileReady) "Ready" else "Not ready", if (snapshot.profileReady) BioGreen else BioYellow)
                MetricRow("Runtime monitor", if (snapshot.runtimeActive) "Active" else "Inactive", if (snapshot.runtimeActive) BioGreen else BioMuted)
                MetricRow("Session", if (snapshot.sessionSummary.activeSession) "Active" else "No active session", if (snapshot.sessionSummary.activeSession) BioGreen else BioMuted)
                MetricRow("Connection", snapshot.connectionText, if (snapshot.stale) BioYellow else BioGreen)
                MetricRow("Trust", snapshot.trustLabel, if (snapshot.risk >= 85) BioRed else if (snapshot.risk >= 60) BioYellow else BioGreen)
                MetricRow("Technical issue", if (snapshot.technicalFailure) "Yes" else "No", if (snapshot.technicalFailure) BioRed else BioGreen)
            }
        }

        SectionTitle("Desktop Snapshot")
        GlassCard {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                MetricRow("Source", snapshot.sourceLabel, if (snapshot.liveConnected) BioGreen else BioYellow)
                MetricRow("Device", snapshot.desktopName, BioMuted)
                MetricRow("Desktop ID", snapshot.desktopId, BioMuted)
                MetricRow("Last update", snapshot.lastUpdated, BioMuted)
                MetricRow("Sample window", snapshot.sessionSummary.sampleWindow, BioMuted)
                MetricRow("Evidence", snapshot.sessionSummary.evidenceState, if (snapshot.technicalFailure || snapshot.stale) BioYellow else BioGreen)
            }
        }

        ReadOnlyBoundaryCard()

        Spacer(modifier = Modifier.height(80.dp))
    }
}
