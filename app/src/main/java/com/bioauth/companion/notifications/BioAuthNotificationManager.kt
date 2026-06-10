package com.bioauth.companion.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.bioauth.companion.MainActivity
import com.bioauth.companion.R
import com.bioauth.companion.model.RuntimeSnapshot
import kotlin.math.abs

class BioAuthNotificationManager(private val context: Context) {
    // Local notification triggers: Suspicious, Intruder, Technical Failure, Offline / Stale.

    data class SecurityAlertEvent(
        val key: String,
        val title: String,
        val message: String,
        val severity: String
    )

    fun createChannels() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val soundUri = alertSoundUri(context)
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val channel = NotificationChannel(
            CHANNEL_ID,
            "BioAuth security alerts",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Local BioAuth Companion alerts with the custom BioAuth sound."
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 90, 60, 160)
            setSound(soundUri, audioAttributes)
        }

        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    fun showSecurityAlert(event: SecurityAlertEvent): Boolean {
        if (!notificationsAllowed(context)) return false

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            4100,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_bioauth)
            .setContentTitle(event.title)
            .setContentText(event.message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(event.message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setSound(alertSoundUri(context))
            .setVibrate(longArrayOf(0, 90, 60, 160))
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(notificationId(event.key), notification)
        return true
    }

    fun showTestAlert(): Boolean = showSecurityAlert(
        SecurityAlertEvent(
            key = "test_${System.currentTimeMillis()}",
            title = "BioAuth test alert",
            message = "Custom local notification sound is ready.",
            severity = "Test"
        )
    )

    companion object {
        const val CHANNEL_ID = "bioauth_security_alerts_v1"

        fun alertSoundUri(context: Context): Uri = Uri.parse(
            "android.resource://${context.packageName}/${R.raw.bioauth_alert}"
        )

        fun notificationsAllowed(context: Context): Boolean {
            val systemEnabled = NotificationManagerCompat.from(context).areNotificationsEnabled()
            val runtimeAllowed = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            return systemEnabled && runtimeAllowed
        }

        fun eventFromSnapshot(snapshot: RuntimeSnapshot): SecurityAlertEvent? {
            if (snapshot.sourceMode != "Real Desktop API") return null

            val highestAlert = snapshot.alerts.firstOrNull {
                it.severity.equals("Critical", ignoreCase = true) ||
                    it.severity.equals("High", ignoreCase = true)
            }
            if (highestAlert != null) {
                return SecurityAlertEvent(
                    key = "${highestAlert.type}_${highestAlert.title}_${highestAlert.message}",
                    title = highestAlert.title.ifBlank { "BioAuth security alert" },
                    message = highestAlert.message.ifBlank { snapshot.statusDetail },
                    severity = highestAlert.severity
                )
            }

            return when {
                snapshot.decision.equals("Intruder", ignoreCase = true) -> SecurityAlertEvent(
                    key = "intruder_${snapshot.risk}_${snapshot.updatedAtRaw.ifBlank { snapshot.statusCode }}",
                    title = "BioAuth intruder alert",
                    message = "Desktop reported an Intruder decision. Risk ${snapshot.risk}%.",
                    severity = "Critical"
                )
                snapshot.decision.equals("Suspicious", ignoreCase = true) || snapshot.risk >= 70 -> SecurityAlertEvent(
                    key = "suspicious_${snapshot.risk}_${snapshot.updatedAtRaw.ifBlank { snapshot.statusCode }}",
                    title = "BioAuth suspicious activity",
                    message = "Desktop reported suspicious behavior. Risk ${snapshot.risk}%.",
                    severity = "High"
                )
                snapshot.technicalFailure -> SecurityAlertEvent(
                    key = "technical_failure_${snapshot.updatedAtRaw.ifBlank { snapshot.statusCode }}",
                    title = "BioAuth technical failure",
                    message = snapshot.statusDetail.ifBlank { "Desktop monitoring reported a technical failure." },
                    severity = "High"
                )
                snapshot.stale -> SecurityAlertEvent(
                    key = "stale_${snapshot.desktopName}_${snapshot.connectionText}",
                    title = "BioAuth desktop connection lost",
                    message = "The paired desktop is offline or stale. Last state is not being shown as live.",
                    severity = "Medium"
                )
                else -> null
            }
        }

        private fun notificationId(key: String): Int = abs(key.hashCode()).coerceAtLeast(1)
    }
}
