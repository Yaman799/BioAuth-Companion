package com.bioauth.companion.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bioauth.companion.R
import com.bioauth.companion.model.DemoAccent
import com.bioauth.companion.model.RuntimeSnapshot
import com.bioauth.companion.ui.theme.BioBlue
import com.bioauth.companion.ui.theme.BioBorder
import com.bioauth.companion.ui.theme.BioCyan
import com.bioauth.companion.ui.theme.BioGreen
import com.bioauth.companion.ui.theme.BioMuted
import com.bioauth.companion.ui.theme.BioPanel
import com.bioauth.companion.ui.theme.BioPanelElevated
import com.bioauth.companion.ui.theme.BioPanelSoft
import com.bioauth.companion.ui.theme.BioRed
import com.bioauth.companion.ui.theme.BioYellow

@Composable
fun accentColor(accent: DemoAccent): Color = when (accent) {
    DemoAccent.Green -> BioGreen
    DemoAccent.Yellow -> BioYellow
    DemoAccent.Red -> BioRed
    DemoAccent.Gray -> BioMuted
}

@Composable
fun DemoBanner(
    demoModeEnabled: Boolean = true,
    autoSimulationEnabled: Boolean = false,
    scenarioLabel: String = "Local Preview"
) {
    val title = if (demoModeEnabled) "Demo Mode" else "Demo Mode Paused"
    val detail = when {
        !demoModeEnabled -> "Standalone preview is paused. Enable Demo Mode to simulate safe desktop states."
        autoSimulationEnabled -> "Auto simulation is cycling presentation scenarios: $scenarioLabel."
        else -> "Manual local preview: $scenarioLabel. No Desktop control action is available."
    }

    StatusBanner(
        title = title,
        detail = detail,
        pill = if (autoSimulationEnabled && demoModeEnabled) "Auto" else "Manual",
        color = if (demoModeEnabled) BioGreen else BioMuted
    )
}

@Composable
fun SnapshotDemoBanner(snapshot: RuntimeSnapshot) {
    if (snapshot.sourceMode == "Real Desktop API") {
        StatusBanner(
            title = if (snapshot.liveConnected) "Desktop connected" else "Desktop offline / stale",
            detail = "${snapshot.desktopName} · read-only companion · ${snapshot.connectionText}.",
            pill = if (snapshot.liveConnected) "Live" else "Stale",
            color = if (snapshot.liveConnected) BioGreen else BioYellow
        )
    } else {
        DemoBanner(
            demoModeEnabled = snapshot.demoModeEnabled,
            autoSimulationEnabled = snapshot.autoSimulationEnabled,
            scenarioLabel = snapshot.scenario.label
        )
    }
}

@Composable
fun StatusBanner(
    title: String,
    detail: String,
    pill: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(color.copy(alpha = 0.18f), BioCyan.copy(alpha = 0.08f), BioPanel.copy(alpha = 0.88f))
                )
            )
            .border(1.dp, color.copy(alpha = 0.34f), RoundedCornerShape(22.dp))
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = color
                    )
                    Text(
                        text = detail,
                        style = MaterialTheme.typography.bodySmall,
                        color = BioMuted
                    )
                }
                StatusPill(text = pill, color = color)
            }
        }
    }
}

@Composable
fun HeaderLogo(title: String, subtitle: String, phase: String = "") {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(BioPanelElevated)
                .border(1.dp, BioCyan.copy(alpha = 0.24f), RoundedCornerShape(18.dp))
                .padding(7.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.bioauth_logo),
                contentDescription = "BioAuth Companion logo",
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp)),
                contentScale = ContentScale.Fit
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (phase.isNotBlank()) {
                    PhaseBadge(phase)
                }
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = BioMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun PhaseBadge(text: String) {
    Text(
        text = text,
        color = BioGreen,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .clip(RoundedCornerShape(50.dp))
            .background(BioGreen.copy(alpha = 0.11f))
            .border(1.dp, BioGreen.copy(alpha = 0.35f), RoundedCornerShape(50.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    )
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = BioPanel.copy(alpha = 0.94f)),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(BioPanelElevated.copy(alpha = 0.54f), BioPanel.copy(alpha = 0.96f))
                    )
                )
                .border(1.dp, BioBorder.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
                .padding(18.dp)
        ) {
            content()
        }
    }
}

@Composable
fun CompactInfoCard(title: String, body: String, status: String, color: Color) {
    GlassCard {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(text = body, color = BioMuted, style = MaterialTheme.typography.bodySmall)
                }
                StatusPill(text = status, color = color)
            }
        }
    }
}

@Composable
fun StatusHero(snapshot: RuntimeSnapshot) {
    val scenario = snapshot.scenario
    val accent = accentColor(scenario.accent)

    GlassCard {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = snapshot.headline,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = snapshot.statusDetail,
                        style = MaterialTheme.typography.bodyMedium,
                        color = BioMuted
                    )
                }
                StatusPill(text = if (snapshot.liveConnected) "Live" else scenario.label, color = accent)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${snapshot.risk}%",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = accent
                    )
                    Text(
                        text = "Risk level",
                        style = MaterialTheme.typography.labelMedium,
                        color = BioMuted
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = snapshot.decision,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = snapshot.trustLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = BioMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            LinearProgressIndicator(
                progress = snapshot.risk / 100f,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(50.dp)),
                color = accent,
                trackColor = BioPanelSoft
            )

            HorizontalDivider(color = BioBorder.copy(alpha = 0.36f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Updated ${snapshot.lastUpdated}", color = BioMuted, style = MaterialTheme.typography.bodySmall)
                Text(text = snapshot.sourceLabel, color = BioMuted, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun StatusPill(text: String, color: Color) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50.dp))
            .background(color.copy(alpha = 0.12f))
            .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(50.dp))
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = text,
            color = color,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun MetricRow(label: String, value: String, color: Color = MaterialTheme.colorScheme.onSurface) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = BioMuted,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(0.9f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            color = color,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1.1f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 10.dp, bottom = 2.dp)
    )
}

@Composable
fun ReadOnlyBoundaryCard() {
    StatusBanner(
        title = "Read-only boundary",
        detail = "This phone can view status snapshots only. It cannot unlock, lock, retrain, delete, or override Desktop security.",
        pill = "Safe",
        color = BioBlue
    )
}
