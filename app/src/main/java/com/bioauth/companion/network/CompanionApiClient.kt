package com.bioauth.companion.network

import com.bioauth.companion.model.PairingPayload
import com.bioauth.companion.model.RuntimeSnapshot
import com.bioauth.companion.model.createRealStatusSnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

data class CompanionApiActionResult(
    val success: Boolean,
    val message: String
)

data class RealPairingResult(
    val success: Boolean,
    val message: String,
    val deviceToken: String = "",
    val pairedDeviceId: String = ""
)

data class RealStatusResult(
    val success: Boolean,
    val message: String,
    val snapshot: RuntimeSnapshot? = null
)

class CompanionApiClient {
    suspend fun checkHealth(payload: PairingPayload): CompanionApiActionResult = withContext(Dispatchers.IO) {
        try {
            val response = requestJson(
                url = payload.baseUrl + "/health",
                method = "GET"
            )
            if (response.statusCode in 200..299 && response.json.optBoolean("ok", false)) {
                val state = response.json.optJSONObject("state")
                val endpoint = if (state != null) "${state.optString("host")}:${state.optInt("port")}" else payload.endpoint
                CompanionApiActionResult(true, "Desktop Companion API is reachable at $endpoint.")
            } else {
                CompanionApiActionResult(false, "Desktop API health check failed: ${response.safeErrorMessage()}")
            }
        } catch (ex: Exception) {
            CompanionApiActionResult(false, "Could not reach Desktop API: ${explainNetworkException(ex)}")
        }
    }

    suspend fun pairWithDesktop(payload: PairingPayload, deviceName: String, deviceId: String): RealPairingResult = withContext(Dispatchers.IO) {
        try {
            val body = JSONObject()
                .put("challenge", payload.challenge)
                .put("deviceName", deviceName)
                .put("deviceId", deviceId)
            val response = requestJson(
                url = payload.baseUrl + "/pair",
                method = "POST",
                body = body
            )
            if (response.statusCode !in 200..299 || !response.json.optBoolean("ok", false)) {
                return@withContext RealPairingResult(false, "Pairing rejected by desktop: ${response.safeErrorMessage()}")
            }
            val token = response.json.optString("deviceToken", "")
            if (!token.startsWith("bioauth_companion_")) {
                return@withContext RealPairingResult(false, "Desktop response did not include a valid companion device token.")
            }
            val device = response.json.optJSONObject("device")
            val pairedId = device?.optString("deviceId", deviceId)?.takeIf { it.isNotBlank() } ?: deviceId
            RealPairingResult(
                success = true,
                message = "Pairing completed. Device token was encrypted locally and will not be displayed.",
                deviceToken = token,
                pairedDeviceId = pairedId
            )
        } catch (ex: Exception) {
            RealPairingResult(false, "Pairing request failed: ${explainNetworkException(ex)}")
        }
    }



    suspend fun fetchStatus(host: String, port: Int, token: String): RealStatusResult = withContext(Dispatchers.IO) {
        if (host.isBlank() || port !in 1..65535) {
            return@withContext RealStatusResult(false, "Missing paired desktop endpoint.")
        }
        if (token.isBlank()) {
            return@withContext RealStatusResult(false, "No encrypted device token is available locally.")
        }
        try {
            val response = requestJson(
                url = "http://$host:$port/api/v1/companion/status",
                method = "GET",
                token = token
            )
            if (response.statusCode in 200..299 && response.json.optInt("schemaVersion", 0) == 1) {
                val contractError = validateMobileSafeStatusContract(response.json)
                if (contractError.isNotBlank()) {
                    RealStatusResult(false, contractError)
                } else {
                    RealStatusResult(
                        success = true,
                        message = "Live desktop status updated.",
                        snapshot = createRealStatusSnapshot(response.json)
                    )
                }
            } else {
                RealStatusResult(false, "Desktop status failed: ${response.safeErrorMessage()}")
            }
        } catch (ex: Exception) {
            RealStatusResult(false, "Could not read Desktop status: ${explainNetworkException(ex)}")
        }
    }

    suspend fun unpairFromDesktop(host: String, port: Int, token: String): CompanionApiActionResult = withContext(Dispatchers.IO) {
        if (host.isBlank() || port !in 1..65535) {
            return@withContext CompanionApiActionResult(false, "Missing paired desktop endpoint.")
        }
        if (token.isBlank()) {
            return@withContext CompanionApiActionResult(false, "No encrypted device token is available locally.")
        }
        try {
            val response = requestJson(
                url = "http://$host:$port/api/v1/companion/unpair",
                method = "POST",
                token = token,
                body = JSONObject()
            )
            if (response.statusCode in 200..299 && response.json.optBoolean("ok", false)) {
                CompanionApiActionResult(true, "Desktop revoked this phone successfully.")
            } else {
                CompanionApiActionResult(false, "Desktop unpair failed: ${response.safeErrorMessage()}")
            }
        } catch (ex: Exception) {
            CompanionApiActionResult(false, "Could not contact desktop for unpair: ${explainNetworkException(ex)}")
        }
    }

    private fun explainNetworkException(ex: Exception): String {
        val raw = ex.message ?: ex::class.java.simpleName.ifBlank { "network error" }
        return if (raw.contains("EPERM", ignoreCase = true) || raw.contains("Operation not permitted", ignoreCase = true)) {
            "Android blocked this app's network socket (EPERM). Open Android App info > Data usage / Network access and allow Wi‑Fi for BioAuth Companion. Raw error: $raw"
        } else {
            raw
        }
    }

    private fun validateMobileSafeStatusContract(json: JSONObject): String {
        if (json.optInt("schemaVersion", 0) != 1) {
            return "Desktop status schema is unsupported."
        }
        if (!json.optBoolean("readOnly", false)) {
            return "Desktop status failed the read-only contract."
        }
        if (!json.optBoolean("mobileSafe", false)) {
            return "Desktop status is not marked mobile-safe."
        }
        val transport = json.optJSONObject("transport")
            ?: return "Desktop status is missing transport safety metadata."
        if (transport.optBoolean("controlActionsAllowed", true)) {
            return "Desktop status exposed control actions, so it was rejected."
        }
        if (transport.optBoolean("rawBiometricDataIncluded", true)) {
            return "Desktop status claims raw biometric data is included, so it was rejected."
        }
        val blockedField = findBlockedMobileField(json)
        if (blockedField.isNotBlank()) {
            return "Desktop status contained a blocked mobile field: $blockedField"
        }
        return ""
    }

    private fun findBlockedMobileField(value: Any?): String {
        return when (value) {
            is JSONObject -> {
                val keys = value.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val normalized = key.lowercase()
                    if (BLOCKED_STATUS_KEYS.any { normalized == it || normalized.contains(it) }) {
                        return key
                    }
                    val nested = findBlockedMobileField(value.opt(key))
                    if (nested.isNotBlank()) {
                        return nested
                    }
                }
                ""
            }
            is JSONArray -> {
                for (index in 0 until value.length()) {
                    val nested = findBlockedMobileField(value.opt(index))
                    if (nested.isNotBlank()) {
                        return nested
                    }
                }
                ""
            }
            else -> ""
        }
    }

    private fun requestJson(
        url: String,
        method: String,
        body: JSONObject? = null,
        token: String = ""
    ): HttpJsonResponse {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 5_000
            readTimeout = 7_000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            if (token.isNotBlank()) {
                setRequestProperty("Authorization", "Bearer $token")
            }
            if (body != null) {
                doOutput = true
                outputStream.use { stream ->
                    stream.write(body.toString().toByteArray(Charsets.UTF_8))
                }
            }
        }
        val status = connection.responseCode
        val stream = if (status in 200..399) connection.inputStream else connection.errorStream
        val text = stream?.use { input ->
            BufferedReader(InputStreamReader(input, Charsets.UTF_8)).use { it.readText() }
        }.orEmpty()
        val parsed = if (text.isBlank()) JSONObject() else JSONObject(text)
        connection.disconnect()
        return HttpJsonResponse(status, parsed)
    }

    private data class HttpJsonResponse(
        val statusCode: Int,
        val json: JSONObject
    ) {
        fun safeErrorMessage(): String = json.optString("error")
            .ifBlank { json.optString("reason") }
            .ifBlank { "HTTP $statusCode" }
    }

    private companion object {
        val BLOCKED_STATUS_KEYS = listOf(
            "raw_keyboard",
            "raw_mouse",
            "keyboard_events",
            "mouse_events",
            "keystrokes",
            "biometric_template",
            "face_template",
            "model_blob",
            "private_key",
            "devicetoken",
            "tokenhash",
            "password",
            "passcode",
            "authorization",
            "bearer",
            "cookie"
        )
    }
}
