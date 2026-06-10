package com.bioauth.companion.model

import org.json.JSONObject
import java.time.Instant

data class PairingPayload(
    val schemaVersion: Int,
    val type: String,
    val desktopName: String,
    val desktopId: String,
    val host: String,
    val port: Int,
    val fingerprint: String,
    val challenge: String,
    val expiresAt: String
) {
    val endpoint: String
        get() = "$host:$port"

    val baseUrl: String
        get() = "http://$host:$port/api/v1/companion"
}

data class PairingValidationResult(
    val success: Boolean,
    val message: String,
    val payload: PairingPayload? = null
)

data class PairingState(
    val paired: Boolean = false,
    val desktopName: String = "Not paired",
    val desktopId: String = "—",
    val host: String = "—",
    val port: Int = 0,
    val fingerprint: String = "—",
    val pairedAt: String = "—",
    val expiresAt: String = "—",
    val encryptedTokenPresent: Boolean = false,
    val pairingMode: String = "Not paired",
    val pairedDeviceId: String = "—"
) {
    val endpoint: String
        get() = if (paired && port > 0) "$host:$port" else "—"

    val baseUrl: String
        get() = if (paired && port > 0) "http://$host:$port/api/v1/companion" else "—"

    val shortFingerprint: String
        get() = when {
            fingerprint == "—" -> "—"
            fingerprint.length <= 22 -> fingerprint
            else -> fingerprint.take(18) + "…" + fingerprint.takeLast(8)
        }
}

const val SAMPLE_PAIRING_JSON = """
{
  "schemaVersion": 1,
  "type": "bioauth_companion_pairing",
  "desktopName": "Yaman PC",
  "desktopId": "desktop-demo-001",
  "host": "192.168.1.25",
  "port": 39081,
  "fingerprint": "sha256:DEMO-FINGERPRINT-1234567890",
  "challenge": "demo-high-entropy-challenge",
  "expiresAt": "2099-12-31T20:25:00Z"
}
"""

const val EXPIRED_PAIRING_JSON = """
{
  "schemaVersion": 1,
  "type": "bioauth_companion_pairing",
  "desktopName": "Expired Demo PC",
  "desktopId": "desktop-expired-001",
  "host": "192.168.1.25",
  "port": 39081,
  "fingerprint": "sha256:EXPIRED-DEMO-FINGERPRINT",
  "challenge": "expired-demo-challenge",
  "expiresAt": "2020-01-01T00:00:00Z"
}
"""

fun validatePairingPayload(payloadText: String): PairingValidationResult {
    return try {
        val json = JSONObject(payloadText)
        val schema = json.optInt("schemaVersion", -1)
        val type = json.optString("type")
        val desktopName = json.optString("desktopName", "BioAuth Desktop").trim()
        val desktopId = json.optString("desktopId", "").trim().ifBlank { "—" }
        val host = json.optString("host").trim()
        val port = json.optInt("port", -1)
        val fingerprint = json.optString("fingerprint").trim()
        val challenge = json.optString("challenge").trim()
        val expiresAt = json.optString("expiresAt").trim()

        when {
            schema != 1 -> PairingValidationResult(false, "Unsupported schemaVersion. Expected 1.")
            type != "bioauth_companion_pairing" -> PairingValidationResult(false, "Invalid pairing type.")
            desktopName.isBlank() -> PairingValidationResult(false, "Missing desktopName.")
            host.isBlank() -> PairingValidationResult(false, "Missing host.")
            host == "0.0.0.0" -> PairingValidationResult(false, "Pairing host must be a reachable LAN IP, not 0.0.0.0.")
            port !in 1..65535 -> PairingValidationResult(false, "Invalid port. Expected 1..65535.")
            fingerprint.isBlank() || !fingerprint.startsWith("sha256:") -> PairingValidationResult(false, "Invalid desktop fingerprint. Expected sha256:...")
            challenge.length < 8 -> PairingValidationResult(false, "Challenge is missing or too short.")
            expiresAt.isBlank() -> PairingValidationResult(false, "Missing expiresAt.")
            Instant.parse(expiresAt).isBefore(Instant.now()) -> PairingValidationResult(false, "Pairing payload is expired.")
            else -> PairingValidationResult(
                success = true,
                message = "Pairing payload is valid. Use Pair with Desktop to connect this phone.",
                payload = PairingPayload(
                    schemaVersion = schema,
                    type = type,
                    desktopName = desktopName,
                    desktopId = desktopId,
                    host = host,
                    port = port,
                    fingerprint = fingerprint,
                    challenge = challenge,
                    expiresAt = expiresAt
                )
            )
        }
    } catch (ex: Exception) {
        PairingValidationResult(false, "Invalid JSON or date format: ${ex.message ?: "unknown error"}")
    }
}
