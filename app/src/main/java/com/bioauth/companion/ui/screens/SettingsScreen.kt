package com.bioauth.companion.ui.screens

import com.bioauth.companion.BuildConfig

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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bioauth.companion.model.DemoScenario
import com.bioauth.companion.ui.components.DemoBanner
import com.bioauth.companion.ui.components.GlassCard
import com.bioauth.companion.ui.components.MetricRow
import com.bioauth.companion.ui.components.ReadOnlyBoundaryCard
import com.bioauth.companion.ui.components.SectionTitle
import com.bioauth.companion.ui.components.StatusPill
import com.bioauth.companion.ui.components.accentColor
import com.bioauth.companion.ui.theme.BioBorder
import com.bioauth.companion.ui.theme.BioGreen
import com.bioauth.companion.ui.theme.BioMuted
import com.bioauth.companion.ui.theme.BioYellow

@Composable
fun SettingsScreen(
    selectedScenario: DemoScenario,
    demoModeEnabled: Boolean,
    autoSimulationEnabled: Boolean,
    localNotificationsEnabled: Boolean,
    onScenarioSelected: (DemoScenario) -> Unit,
    onDemoModeChanged: (Boolean) -> Unit,
    onAutoSimulationChanged: (Boolean) -> Unit,
    onLocalNotificationsChanged: (Boolean) -> Unit,
    onSendTestNotification: () -> Unit,
    onResetDemoSettings: () -> Unit
) {
    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        DemoBanner(
            demoModeEnabled = demoModeEnabled,
            autoSimulationEnabled = autoSimulationEnabled,
            scenarioLabel = selectedScenario.label
        )

        SectionTitle("Demo Controls")
        GlassCard {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                SettingSwitchRow(
                    title = "Demo Mode",
                    subtitle = "Preview BioAuth status states when no Desktop is connected.",
                    checked = demoModeEnabled,
                    onCheckedChange = onDemoModeChanged
                )
                HorizontalDivider(color = BioBorder.copy(alpha = 0.34f))
                SettingSwitchRow(
                    title = "Auto Simulation",
                    subtitle = "Cycle presentation states automatically for professor demos.",
                    checked = autoSimulationEnabled,
                    enabled = demoModeEnabled,
                    onCheckedChange = onAutoSimulationChanged
                )
                OutlinedButton(onClick = onResetDemoSettings, modifier = Modifier.fillMaxWidth()) {
                    Text("Reset demo settings")
                }
            }
        }

        SectionTitle("Demo Scenario")
        GlassCard {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                DemoScenario.entries.forEachIndexed { index, scenario ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                StatusPill(text = scenario.label, color = accentColor(scenario.accent))
                            }
                            Spacer(modifier = Modifier.height(5.dp))
                            Text(
                                text = "${scenario.decision} · risk ${scenario.risk}% · ${scenario.trustLabel}",
                                color = BioMuted,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        if (selectedScenario == scenario) {
                            StatusPill(text = "Active", color = BioGreen)
                        } else {
                            OutlinedButton(
                                enabled = demoModeEnabled,
                                onClick = { onScenarioSelected(scenario) }
                            ) { Text("Use") }
                        }
                    }
                    if (index != DemoScenario.entries.lastIndex) {
                        HorizontalDivider(color = BioBorder.copy(alpha = 0.24f))
                    }
                }
            }
        }

        SectionTitle("Notifications")
        GlassCard {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                SettingSwitchRow(
                    title = "Local Security Notifications",
                    subtitle = "Show local phone alerts for suspicious, intruder, technical, and stale states.",
                    checked = localNotificationsEnabled,
                    onCheckedChange = onLocalNotificationsChanged
                )
                HorizontalDivider(color = BioBorder.copy(alpha = 0.34f))
                MetricRow("Delivery", "Android local notification", BioGreen)
                MetricRow("Sound", "BioAuth alert chime", BioGreen)
                MetricRow("Cloud service", "Not used", BioGreen)
                OutlinedButton(onClick = onSendTestNotification, modifier = Modifier.fillMaxWidth()) {
                    Text("Send test notification")
                }
            }
        }

        SectionTitle("App Information")
        GlassCard {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                MetricRow("Version", BuildConfig.VERSION_NAME, BioGreen)
                MetricRow("Package", "com.bioauth.companion", BioMuted)
                MetricRow("Camera", "QR pairing only", BioGreen)
                MetricRow("Network", "Local Desktop API only", BioGreen)
                MetricRow("Mode", "Read-only companion", BioGreen)
            }
        }

        SectionTitle("Safety Boundaries")
        GlassCard {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                MetricRow("Start / stop protection", "Not allowed", BioGreen)
                MetricRow("Unlock / lock override", "Not allowed", BioGreen)
                MetricRow("Delete sessions", "Not allowed", BioGreen)
                MetricRow("Retrain model", "Not allowed", BioGreen)
                MetricRow("Raw biometric data", "Not shown", BioGreen)
            }
        }

        ReadOnlyBoundaryCard()
        Spacer(modifier = Modifier.height(80.dp))
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = subtitle,
                color = BioMuted,
                style = MaterialTheme.typography.bodySmall
            )
        }
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange
        )
    }
}
