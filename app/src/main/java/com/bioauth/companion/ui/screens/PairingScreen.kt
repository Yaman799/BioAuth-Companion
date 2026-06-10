package com.bioauth.companion.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.bioauth.companion.model.PairingPayload
import com.bioauth.companion.model.PairingState
import com.bioauth.companion.model.PairingValidationResult
import com.bioauth.companion.model.validatePairingPayload
import com.bioauth.companion.network.CompanionApiClient
import com.bioauth.companion.ui.components.GlassCard
import com.bioauth.companion.ui.components.MetricRow
import com.bioauth.companion.ui.components.ReadOnlyBoundaryCard
import com.bioauth.companion.ui.components.SectionTitle
import com.bioauth.companion.ui.components.StatusBanner
import com.bioauth.companion.ui.components.StatusPill
import com.bioauth.companion.ui.theme.BioBorder
import com.bioauth.companion.ui.theme.BioGreen
import com.bioauth.companion.ui.theme.BioMuted
import com.bioauth.companion.ui.theme.BioRed
import com.bioauth.companion.ui.theme.BioYellow
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import kotlinx.coroutines.launch

@Composable
fun PairingScreen(
    pairingState: PairingState,
    onSaveDemoPairing: (PairingPayload) -> Unit,
    onSaveRealPairing: (PairingPayload, String, String) -> Unit,
    onLoadDeviceToken: () -> String?,
    onLocalUnpair: () -> Unit,
    localDeviceId: String
) {
    var pairingText by remember { mutableStateOf("") }
    var validationResult by remember { mutableStateOf<PairingValidationResult?>(null) }
    var lastActionMessage by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val client = remember { CompanionApiClient() }
    val context = LocalContext.current

    fun pairPayloadWithDesktop(payload: PairingPayload, sourceLabel: String) {
        busy = true
        lastActionMessage = "$sourceLabel accepted. Checking Desktop connection…"
        onLocalUnpair()
        scope.launch {
            val health = client.checkHealth(payload)
            if (!health.success) {
                lastActionMessage = "Desktop API is not reachable. ${health.message}"
                busy = false
                return@launch
            }

            lastActionMessage = "Desktop found. Pairing this phone…"
            val result = client.pairWithDesktop(
                payload = payload,
                deviceName = "BioAuth Companion Android",
                deviceId = localDeviceId
            )
            if (result.success) {
                onSaveRealPairing(payload, result.deviceToken, result.pairedDeviceId)
                lastActionMessage = "Pairing complete. Open Home to view live desktop status."
            } else {
                lastActionMessage = "Pairing failed. ${result.message}"
            }
            busy = false
        }
    }

    val scanLauncher = rememberLauncherForActivityResult(ScanContract()) { result ->
        val contents = result.contents.orEmpty().trim()
        if (contents.isBlank()) {
            lastActionMessage = "QR scan canceled."
            return@rememberLauncherForActivityResult
        }
        pairingText = contents
        val parsed = validatePairingPayload(contents)
        validationResult = parsed
        if (parsed.success && parsed.payload != null) {
            pairPayloadWithDesktop(parsed.payload, "QR")
        } else {
            lastActionMessage = "QR rejected: ${parsed.message}"
        }
    }

    fun launchScanner() {
        val options = ScanOptions().apply {
            setDesiredBarcodeFormats(ScanOptions.QR_CODE)
            setPrompt("Scan the BioAuth Desktop pairing QR")
            setBeepEnabled(true)
            setOrientationLocked(false)
            setBarcodeImageEnabled(false)
        }
        scanLauncher.launch(options)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            launchScanner()
        } else {
            lastActionMessage = "Camera permission was denied. Paste the pairing JSON manually instead."
        }
    }

    fun startQrScan() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            launchScanner()
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    fun currentValidPayload(): PairingPayload? {
        val result = validatePairingPayload(pairingText)
        validationResult = result
        if (!result.success || result.payload == null) {
            lastActionMessage = null
            return null
        }
        return result.payload
    }

    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        StatusBanner(
            title = if (pairingState.paired) "Phone paired with Desktop" else "Connect to BioAuth Desktop",
            detail = if (pairingState.paired) {
                "This phone can read safe Desktop status snapshots. Control actions remain unavailable."
            } else {
                "Scan the desktop QR code first. Manual JSON is available only as a fallback."
            },
            pill = if (pairingState.paired) "Paired" else "Not paired",
            color = if (pairingState.paired) BioGreen else BioYellow
        )

        SectionTitle("Connect Phone")
        GlassCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Desktop pairing",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (pairingState.paired) "Connected profile is stored locally on this phone." else "No desktop pairing is stored yet.",
                            color = BioMuted,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    StatusPill(
                        text = if (pairingState.paired) "Paired" else "Ready",
                        color = if (pairingState.paired) BioGreen else BioYellow
                    )
                }

                HorizontalDivider(color = BioBorder.copy(alpha = 0.34f))

                MetricRow("Mode", pairingState.pairingMode, if (pairingState.paired) BioGreen else BioMuted)
                MetricRow("Desktop", pairingState.desktopName, if (pairingState.paired) BioGreen else BioMuted)
                MetricRow("Endpoint", pairingState.endpoint, BioMuted)
                MetricRow("Fingerprint", pairingState.shortFingerprint, BioMuted)
                MetricRow("Token", if (pairingState.encryptedTokenPresent) "Encrypted locally" else "Not stored", if (pairingState.encryptedTokenPresent) BioGreen else BioMuted)

                if (pairingState.paired) {
                    HorizontalDivider(color = BioBorder.copy(alpha = 0.34f))
                    Button(
                        enabled = !busy && pairingState.pairingMode == "Real Desktop API",
                        onClick = {
                            busy = true
                            lastActionMessage = "Unpairing from desktop…"
                            scope.launch {
                                val token = onLoadDeviceToken().orEmpty()
                                val result = client.unpairFromDesktop(pairingState.host, pairingState.port, token)
                                if (result.success) {
                                    onLocalUnpair()
                                    validationResult = null
                                }
                                lastActionMessage = result.message
                                busy = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = BioRed)
                    ) {
                        Text(if (busy) "Working…" else "Unpair from Desktop")
                    }
                    OutlinedButton(
                        enabled = !busy,
                        onClick = {
                            onLocalUnpair()
                            validationResult = null
                            lastActionMessage = "Local pairing data was cleared on this phone."
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Clear local pairing only")
                    }
                }
            }
        }

        SectionTitle("QR Pairing")
        GlassCard {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Open BioAuth Desktop, go to Settings > Mobile Companion, then generate a pairing QR.",
                    color = BioMuted,
                    style = MaterialTheme.typography.bodyMedium
                )
                Button(
                    enabled = !busy,
                    onClick = { startQrScan() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (busy) "Working…" else "Scan QR Code")
                }
                HorizontalDivider(color = BioBorder.copy(alpha = 0.34f))
                PairingInstructionRow("Camera", "Requested only when you tap scan", BioGreen)
                PairingInstructionRow("Fallback", "Paste pairing JSON below if QR scan is not possible", BioGreen)
                PairingInstructionRow("Scope", "Read-only status viewer after pairing", BioGreen)
            }
        }

        SectionTitle("Manual Fallback")
        GlassCard {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Use manual pairing only when the camera cannot read the QR code. Paste the full JSON from BioAuth Desktop.",
                    color = BioMuted,
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedTextField(
                    value = pairingText,
                    onValueChange = {
                        pairingText = it
                        lastActionMessage = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 7,
                    label = { Text("Pairing JSON") },
                    supportingText = { Text("The payload is validated before any pairing request is sent.") }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        enabled = !busy,
                        onClick = {
                            validationResult = validatePairingPayload(pairingText)
                            lastActionMessage = null
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Validate")
                    }
                    OutlinedButton(
                        enabled = !busy,
                        onClick = {
                            val payload = currentValidPayload() ?: return@OutlinedButton
                            busy = true
                            lastActionMessage = "Checking Desktop connection…"
                            scope.launch {
                                val result = client.checkHealth(payload)
                                lastActionMessage = result.message
                                busy = false
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Check")
                    }
                }

                Button(
                    enabled = !busy,
                    onClick = {
                        val payload = currentValidPayload() ?: return@Button
                        pairPayloadWithDesktop(payload, "Manual JSON")
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (busy) "Working…" else "Pair with Desktop")
                }
            }
        }

        validationResult?.let { result ->
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Validation result",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        StatusPill(text = if (result.success) "Valid" else "Rejected", color = if (result.success) BioGreen else BioRed)
                    }
                    Text(text = result.message, color = if (result.success) BioGreen else BioRed)
                    result.payload?.let { payload ->
                        HorizontalDivider(color = BioBorder.copy(alpha = 0.34f))
                        MetricRow("Desktop", payload.desktopName, BioMuted)
                        MetricRow("Endpoint", payload.endpoint, BioMuted)
                        MetricRow("Expires", payload.expiresAt, BioMuted)
                    }
                }
            }
        }

        lastActionMessage?.let { message ->
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val notice = message.contains("failed", ignoreCase = true) ||
                        message.contains("Could not", ignoreCase = true) ||
                        message.contains("rejected", ignoreCase = true) ||
                        message.contains("denied", ignoreCase = true) ||
                        message.contains("canceled", ignoreCase = true) ||
                        message.contains("not reachable", ignoreCase = true)
                    StatusPill(if (notice) "Notice" else "Result", if (notice) BioYellow else BioGreen)
                    Text(text = message, color = BioMuted)
                }
            }
        }

        ReadOnlyBoundaryCard()
        Spacer(modifier = Modifier.height(80.dp))
    }
}

@Composable
private fun PairingInstructionRow(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(0.7f),
            color = BioMuted,
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = value,
            modifier = Modifier.weight(1.3f),
            color = color,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}
