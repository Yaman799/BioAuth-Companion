package com.bioauth.companion.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.bioauth.companion.model.PairingPayload
import com.bioauth.companion.model.PairingState
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import java.time.Instant
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class SecurePairingStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadPairingState(): PairingState {
        val paired = prefs.getBoolean(KEY_PAIRED, false)
        val tokenPresent = loadDeviceTokenOrNull() != null
        if (!paired) {
            return PairingState(encryptedTokenPresent = tokenPresent)
        }
        return PairingState(
            paired = true,
            desktopName = prefs.getString(KEY_DESKTOP_NAME, "BioAuth Desktop") ?: "BioAuth Desktop",
            desktopId = prefs.getString(KEY_DESKTOP_ID, "—") ?: "—",
            host = prefs.getString(KEY_HOST, "—") ?: "—",
            port = prefs.getInt(KEY_PORT, 0),
            fingerprint = prefs.getString(KEY_FINGERPRINT, "—") ?: "—",
            pairedAt = prefs.getString(KEY_PAIRED_AT, "—") ?: "—",
            expiresAt = prefs.getString(KEY_EXPIRES_AT, "—") ?: "—",
            encryptedTokenPresent = tokenPresent,
            pairingMode = prefs.getString(KEY_PAIRING_MODE, "Local demo") ?: "Local demo",
            pairedDeviceId = prefs.getString(KEY_PAIRED_DEVICE_ID, "—") ?: "—"
        )
    }

    fun getOrCreateLocalDeviceId(): String {
        val existing = prefs.getString(KEY_LOCAL_DEVICE_ID, null)
        if (!existing.isNullOrBlank()) {
            return existing
        }
        val generated = "android-" + UUID.randomUUID().toString().replace("-", "").take(16)
        prefs.edit().putString(KEY_LOCAL_DEVICE_ID, generated).apply()
        return generated
    }

    fun saveDemoPairing(payload: PairingPayload): PairingState {
        val token = createDemoDeviceToken(payload)
        encryptToken(token)
        savePairingMetadata(
            payload = payload,
            mode = "Local demo",
            pairedDeviceId = getOrCreateLocalDeviceId()
        )
        return loadPairingState()
    }

    fun saveRealPairing(payload: PairingPayload, deviceToken: String, pairedDeviceId: String): PairingState {
        require(deviceToken.startsWith("bioauth_companion_")) { "deviceToken prefix is invalid" }
        encryptToken(deviceToken)
        savePairingMetadata(
            payload = payload,
            mode = "Real Desktop API",
            pairedDeviceId = pairedDeviceId.ifBlank { getOrCreateLocalDeviceId() }
        )
        return loadPairingState()
    }

    fun loadDeviceTokenOrNull(): String? = decryptTokenOrNull()

    fun unpair(): PairingState {
        val localDeviceId = prefs.getString(KEY_LOCAL_DEVICE_ID, null)
        prefs.edit().clear().apply()
        if (!localDeviceId.isNullOrBlank()) {
            prefs.edit().putString(KEY_LOCAL_DEVICE_ID, localDeviceId).apply()
        }
        return loadPairingState()
    }

    private fun savePairingMetadata(payload: PairingPayload, mode: String, pairedDeviceId: String) {
        prefs.edit()
            .putBoolean(KEY_PAIRED, true)
            .putString(KEY_PAIRING_MODE, mode)
            .putString(KEY_DESKTOP_NAME, payload.desktopName)
            .putString(KEY_DESKTOP_ID, payload.desktopId)
            .putString(KEY_HOST, payload.host)
            .putInt(KEY_PORT, payload.port)
            .putString(KEY_FINGERPRINT, payload.fingerprint)
            .putString(KEY_PAIRED_AT, Instant.now().toString())
            .putString(KEY_EXPIRES_AT, payload.expiresAt)
            .putString(KEY_PAIRED_DEVICE_ID, pairedDeviceId)
            .apply()
    }

    private fun encryptToken(token: String) {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())
        val iv = cipher.iv
        val encrypted = cipher.doFinal(token.toByteArray(Charsets.UTF_8))
        prefs.edit()
            .putString(KEY_TOKEN_IV, Base64.encodeToString(iv, Base64.NO_WRAP))
            .putString(KEY_TOKEN_CIPHERTEXT, Base64.encodeToString(encrypted, Base64.NO_WRAP))
            .apply()
    }

    private fun decryptTokenOrNull(): String? {
        val ivB64 = prefs.getString(KEY_TOKEN_IV, null) ?: return null
        val encryptedB64 = prefs.getString(KEY_TOKEN_CIPHERTEXT, null) ?: return null
        return try {
            val iv = Base64.decode(ivB64, Base64.NO_WRAP)
            val encrypted = Base64.decode(encryptedB64, Base64.NO_WRAP)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateSecretKey(), GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv))
            String(cipher.doFinal(encrypted), Charsets.UTF_8)
        } catch (_: Exception) {
            null
        }
    }

    private fun getOrCreateSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val existing = keyStore.getEntry(KEY_ALIAS, null) as? KeyStore.SecretKeyEntry
        if (existing != null) {
            return existing.secretKey
        }

        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setRandomizedEncryptionRequired(true)
            .build()
        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }

    private fun createDemoDeviceToken(payload: PairingPayload): String {
        val random = ByteArray(24)
        SecureRandom().nextBytes(random)
        val seed = "${payload.desktopName}|${payload.fingerprint}|${payload.challenge}|${Instant.now()}|${Base64.encodeToString(random, Base64.NO_WRAP)}"
        val digest = MessageDigest.getInstance("SHA-256").digest(seed.toByteArray(Charsets.UTF_8))
        return "demo-device-token-${Base64.encodeToString(digest, Base64.NO_WRAP)}"
    }

    private companion object {
        const val PREFS_NAME = "bioauth_companion_secure_pairing"
        const val ANDROID_KEYSTORE = "AndroidKeyStore"
        const val KEY_ALIAS = "bioauth_companion_pairing_token_key_v1"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val GCM_TAG_LENGTH_BITS = 128

        const val KEY_PAIRED = "paired"
        const val KEY_PAIRING_MODE = "pairing_mode"
        const val KEY_DESKTOP_NAME = "desktop_name"
        const val KEY_DESKTOP_ID = "desktop_id"
        const val KEY_HOST = "host"
        const val KEY_PORT = "port"
        const val KEY_FINGERPRINT = "fingerprint"
        const val KEY_PAIRED_AT = "paired_at"
        const val KEY_EXPIRES_AT = "expires_at"
        const val KEY_PAIRED_DEVICE_ID = "paired_device_id"
        const val KEY_LOCAL_DEVICE_ID = "local_device_id"
        const val KEY_TOKEN_IV = "token_iv"
        const val KEY_TOKEN_CIPHERTEXT = "token_ciphertext"
    }
}
