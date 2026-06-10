package com.bioauth.companion.model

import org.json.JSONObject
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private fun currentClockText(): String = DateTimeFormatter.ofPattern("HH:mm:ss")
    .withZone(ZoneId.systemDefault())
    .format(Instant.now())

enum class DemoScenario(
    val key: String,
    val label: String,
    val headline: String,
    val decision: String,
    val risk: Int,
    val statusCode: String,
    val accent: DemoAccent,
    val profileReady: Boolean,
    val runtimeActive: Boolean,
    val stale: Boolean,
    val technicalFailure: Boolean,
    val awaitingEvidence: Boolean,
    val trustLabel: String,
    val profileProgressText: String,
    val connectionText: String,
    val statusDetail: String
) {
    Protected(
        key = "protected",
        label = "Protected",
        headline = "Desktop protected",
        decision = "Legit",
        risk = 18,
        statusCode = "monitoring",
        accent = DemoAccent.Green,
        profileReady = true,
        runtimeActive = true,
        stale = false,
        technicalFailure = false,
        awaitingEvidence = false,
        trustLabel = "Trusted",
        profileProgressText = "Profile ready for production monitoring",
        connectionText = "Demo online",
        statusDetail = "Monitoring is operating normally in the local demo engine."
    ),
    Warning(
        key = "warning",
        label = "Warning",
        headline = "Risk warning",
        decision = "Suspicious",
        risk = 71,
        statusCode = "warning",
        accent = DemoAccent.Yellow,
        profileReady = true,
        runtimeActive = true,
        stale = false,
        technicalFailure = false,
        awaitingEvidence = true,
        trustLabel = "Needs evidence",
        profileProgressText = "Profile ready, runtime is waiting for more evidence",
        connectionText = "Demo online",
        statusDetail = "Risk is elevated. A real desktop monitor would collect more keyboard and mouse evidence before escalation."
    ),
    Suspicious(
        key = "suspicious",
        label = "Suspicious",
        headline = "Suspicious behavior",
        decision = "Suspicious",
        risk = 78,
        statusCode = "protected_warning",
        accent = DemoAccent.Yellow,
        profileReady = true,
        runtimeActive = true,
        stale = false,
        technicalFailure = false,
        awaitingEvidence = true,
        trustLabel = "Uncertain",
        profileProgressText = "Profile ready, behavior currently differs from the owner baseline",
        connectionText = "Demo online",
        statusDetail = "The demo engine is simulating a suspicious runtime state without making a real lock decision."
    ),
    IntruderDemo(
        key = "intruder_demo",
        label = "Intruder Demo",
        headline = "Intruder demo detected",
        decision = "Intruder",
        risk = 92,
        statusCode = "intruder_demo",
        accent = DemoAccent.Red,
        profileReady = true,
        runtimeActive = true,
        stale = false,
        technicalFailure = false,
        awaitingEvidence = false,
        trustLabel = "High risk",
        profileProgressText = "Profile ready, runtime decision escalated in demo mode",
        connectionText = "Demo online",
        statusDetail = "This is a simulated intruder decision only. No desktop lock or security action is executed from the APK."
    ),
    Offline(
        key = "offline",
        label = "Offline",
        headline = "No desktop connection",
        decision = "Pending",
        risk = 0,
        statusCode = "offline",
        accent = DemoAccent.Gray,
        profileReady = false,
        runtimeActive = false,
        stale = true,
        technicalFailure = false,
        awaitingEvidence = false,
        trustLabel = "Stale",
        profileProgressText = "No live desktop profile status is available",
        connectionText = "Offline / Stale",
        statusDetail = "The app is intentionally not connected to BioAuth Desktop. Stale state is shown clearly."
    ),
    TechnicalFailure(
        key = "technical_failure",
        label = "Technical Failure",
        headline = "Monitor requires attention",
        decision = "Pending",
        risk = 64,
        statusCode = "technical_failure",
        accent = DemoAccent.Red,
        profileReady = true,
        runtimeActive = false,
        stale = false,
        technicalFailure = true,
        awaitingEvidence = false,
        trustLabel = "Unhealthy",
        profileProgressText = "Profile exists, but runtime health check failed",
        connectionText = "Demo online",
        statusDetail = "The demo engine is showing a future bridge/logger/monitor failure state."
    ),
    ProfileNotReady(
        key = "profile_not_ready",
        label = "Profile Not Ready",
        headline = "Profile setup required",
        decision = "Pending",
        risk = 34,
        statusCode = "profile_not_ready",
        accent = DemoAccent.Yellow,
        profileReady = false,
        runtimeActive = false,
        stale = false,
        technicalFailure = false,
        awaitingEvidence = false,
        trustLabel = "Setup needed",
        profileProgressText = "The owner profile does not have enough training evidence yet",
        connectionText = "Demo online",
        statusDetail = "The companion is simulating a desktop profile that is not ready for full protection."
    );

    companion object {
        fun fromKey(key: String?): DemoScenario = entries.firstOrNull { it.key == key } ?: Protected

        val autoSequence: List<DemoScenario> = listOf(
            Protected,
            Suspicious,
            Warning,
            Protected,
            IntruderDemo,
            Offline,
            TechnicalFailure,
            ProfileNotReady,
            Protected
        )
    }
}

enum class DemoAccent { Green, Yellow, Red, Gray }

data class AlertItem(
    val severity: String,
    val type: String,
    val title: String,
    val message: String,
    val time: String,
    val acknowledged: Boolean
)

data class DemoEventItem(
    val title: String,
    val detail: String,
    val time: String
)

data class SessionSummary(
    val activeSession: Boolean,
    val sampleWindow: String,
    val currentFlow: String,
    val evidenceState: String
)

data class RuntimeSnapshot(
    val scenario: DemoScenario,
    val demoModeEnabled: Boolean,
    val autoSimulationEnabled: Boolean,
    val lastUpdated: String,
    val alerts: List<AlertItem>,
    val eventLog: List<DemoEventItem>,
    val sessionSummary: SessionSummary,
    val sourceMode: String = "Demo Engine",
    val sourceLabel: String = "Local Demo",
    val desktopName: String = "BioAuth Desktop",
    val desktopId: String = "—",
    val headline: String = scenario.headline,
    val decision: String = scenario.decision,
    val risk: Int = scenario.risk,
    val statusCode: String = scenario.statusCode,
    val profileReady: Boolean = scenario.profileReady,
    val runtimeActive: Boolean = scenario.runtimeActive,
    val stale: Boolean = scenario.stale,
    val technicalFailure: Boolean = scenario.technicalFailure,
    val awaitingEvidence: Boolean = scenario.awaitingEvidence,
    val trustLabel: String = scenario.trustLabel,
    val profileProgressText: String = scenario.profileProgressText,
    val connectionText: String = scenario.connectionText,
    val statusDetail: String = scenario.statusDetail,
    val updatedAtRaw: String = "",
    val readOnly: Boolean = true,
    val liveConnected: Boolean = false
)

fun createDemoSnapshot(
    scenario: DemoScenario,
    demoModeEnabled: Boolean,
    autoSimulationEnabled: Boolean
): RuntimeSnapshot {
    val now = currentClockText()
    val effectiveScenario = if (demoModeEnabled) scenario else DemoScenario.Offline

    val alerts = if (!demoModeEnabled) {
        listOf(
            AlertItem(
                severity = "Medium",
                type = "demo_disabled",
                title = "Demo mode paused",
                message = "The app is still a standalone preview. Enable Demo Mode in Settings to simulate BioAuth states.",
                time = now,
                acknowledged = false
            )
        )
    } else {
        scenarioAlerts(effectiveScenario, now)
    }

    return RuntimeSnapshot(
        scenario = effectiveScenario,
        demoModeEnabled = demoModeEnabled,
        autoSimulationEnabled = autoSimulationEnabled,
        lastUpdated = now,
        alerts = alerts,
        eventLog = scenarioEvents(effectiveScenario, now, autoSimulationEnabled, demoModeEnabled),
        sessionSummary = createSessionSummary(effectiveScenario, demoModeEnabled),
        sourceMode = "Demo Engine",
        sourceLabel = if (demoModeEnabled) "Standalone demo" else "Demo paused",
        desktopName = "BioAuth Desktop",
        desktopId = "—",
        liveConnected = false
    )
}

fun createRealStatusSnapshot(status: JSONObject): RuntimeSnapshot {
    val now = currentClockText()
    val desktop = status.optJSONObject("desktop") ?: JSONObject()
    val connection = status.optJSONObject("connection") ?: JSONObject()
    val profile = status.optJSONObject("profile") ?: JSONObject()
    val runtime = status.optJSONObject("runtimeState") ?: JSONObject()

    val decision = runtime.optString("decisionText").ifBlank { runtime.optString("decision", "Pending") }.replaceFirstChar { it.uppercase() }
    val risk = runtime.optInt("risk", 0).coerceIn(0, 100)
    val active = runtime.optBoolean("active", false)
    val stale = connection.optBoolean("stale", false) || connection.optString("state", "online").equals("offline", ignoreCase = true)
    val technicalFailure = runtime.optBoolean("technicalFailure", false)
    val awaitingEvidence = runtime.optBoolean("awaitingEvidence", false)
    val profileReady = profile.optBoolean("ready", false)
    val statusCode = runtime.optString("statusCode", if (active) "monitoring" else "idle")
    val trustLabel = runtime.optString("trustLabel").ifBlank { inferTrustLabel(decision, risk, stale, technicalFailure) }
    val scenario = chooseScenarioForRealStatus(decision, risk, profileReady, stale, technicalFailure)
    val displayName = desktop.optString("displayName", "BioAuth Desktop")
    val updatedAt = runtime.optString("updatedAt", connection.optString("lastSeenAt", now))
    val connectionText = when {
        stale -> "Offline / Stale"
        connection.optString("state").isNotBlank() -> connection.optString("state").replaceFirstChar { it.uppercase() }
        else -> "Online"
    }
    val headline = when {
        stale -> "Desktop connection stale"
        technicalFailure -> "Desktop reported technical failure"
        decision.equals("Intruder", ignoreCase = true) -> "Intruder decision reported"
        decision.equals("Suspicious", ignoreCase = true) -> "Suspicious behavior reported"
        profileReady.not() -> "Profile setup required"
        active -> "Desktop protected"
        else -> "Desktop runtime idle"
    }

    val alerts = parseAlerts(status, now)
    return RuntimeSnapshot(
        scenario = scenario,
        demoModeEnabled = false,
        autoSimulationEnabled = false,
        lastUpdated = now,
        alerts = alerts,
        eventLog = listOf(
            DemoEventItem("Desktop snapshot received", "Source: $displayName · $connectionText", now),
            DemoEventItem("Runtime decision", "$decision · risk $risk% · $trustLabel", now),
            DemoEventItem("Read-only safety", "The APK only reads /status. No desktop protection control action is exposed.", now)
        ),
        sessionSummary = SessionSummary(
            activeSession = active,
            sampleWindow = if (stale) "Stale" else "Live snapshot",
            currentFlow = runtime.optString("flow", statusCode),
            evidenceState = when {
                technicalFailure -> "Evidence unavailable due to technical failure"
                awaitingEvidence -> "Collecting more evidence"
                stale -> "No fresh desktop update"
                profileReady.not() -> "Profile is not ready"
                else -> "Evidence accepted"
            }
        ),
        sourceMode = "Real Desktop API",
        sourceLabel = "Live /status polling",
        desktopName = displayName,
        desktopId = desktop.optString("deviceId", "—"),
        headline = headline,
        decision = decision,
        risk = risk,
        statusCode = statusCode,
        profileReady = profileReady,
        runtimeActive = active,
        stale = stale,
        technicalFailure = technicalFailure,
        awaitingEvidence = awaitingEvidence,
        trustLabel = trustLabel,
        profileProgressText = profile.optString("progressText", if (profileReady) "Profile ready" else "Profile not ready"),
        connectionText = connectionText,
        statusDetail = runtime.optString("statusDetail", headline),
        updatedAtRaw = updatedAt,
        readOnly = true,
        liveConnected = !stale
    )
}

fun createDisconnectedRealSnapshot(desktopName: String, endpoint: String, reason: String): RuntimeSnapshot {
    val now = currentClockText()
    val scenario = DemoScenario.Offline
    return RuntimeSnapshot(
        scenario = scenario,
        demoModeEnabled = false,
        autoSimulationEnabled = false,
        lastUpdated = now,
        alerts = listOf(
            AlertItem(
                severity = "Medium",
                type = "lost_connection",
                title = "Desktop connection unavailable",
                message = reason.ifBlank { "The paired Desktop API could not be reached." },
                time = now,
                acknowledged = false
            )
        ),
        eventLog = listOf(
            DemoEventItem("Connection failed", endpoint, now),
            DemoEventItem("State marked stale", "The app will not show the last live state as current.", now),
            DemoEventItem("Read-only safety", "No control action is sent from the APK.", now)
        ),
        sessionSummary = SessionSummary(false, "Stale", "offline", "No fresh desktop update"),
        sourceMode = "Real Desktop API",
        sourceLabel = "Offline / stale",
        desktopName = desktopName.ifBlank { "BioAuth Desktop" },
        desktopId = "—",
        headline = "Desktop connection stale",
        decision = "Pending",
        risk = 0,
        statusCode = "offline",
        profileReady = false,
        runtimeActive = false,
        stale = true,
        technicalFailure = false,
        awaitingEvidence = false,
        trustLabel = "Stale",
        profileProgressText = "No live desktop profile status is available",
        connectionText = "Offline / Stale",
        statusDetail = reason.ifBlank { "The paired Desktop API could not be reached." },
        updatedAtRaw = "",
        readOnly = true,
        liveConnected = false
    )
}

private fun chooseScenarioForRealStatus(
    decision: String,
    risk: Int,
    profileReady: Boolean,
    stale: Boolean,
    technicalFailure: Boolean
): DemoScenario = when {
    stale -> DemoScenario.Offline
    technicalFailure -> DemoScenario.TechnicalFailure
    decision.equals("Intruder", ignoreCase = true) -> DemoScenario.IntruderDemo
    decision.equals("Suspicious", ignoreCase = true) || risk >= 60 -> DemoScenario.Suspicious
    profileReady.not() -> DemoScenario.ProfileNotReady
    else -> DemoScenario.Protected
}

private fun inferTrustLabel(decision: String, risk: Int, stale: Boolean, technicalFailure: Boolean): String = when {
    stale -> "Stale"
    technicalFailure -> "Technical failure"
    decision.equals("Intruder", ignoreCase = true) -> "Intruder"
    decision.equals("Suspicious", ignoreCase = true) -> "Suspicious"
    risk >= 60 -> "Elevated risk"
    else -> "Trusted"
}

private fun parseAlerts(status: JSONObject, now: String): List<AlertItem> {
    val arr = status.optJSONArray("alerts") ?: return emptyList()
    val items = mutableListOf<AlertItem>()
    for (index in 0 until arr.length()) {
        val item = arr.optJSONObject(index) ?: continue
        items.add(
            AlertItem(
                severity = item.optString("severity", "medium").replaceFirstChar { it.uppercase() },
                type = item.optString("type", "runtime_alert"),
                title = item.optString("title", "BioAuth alert"),
                message = item.optString("message", "BioAuth Desktop reported a companion alert."),
                time = item.optString("createdAt", now),
                acknowledged = item.optBoolean("acknowledged", false)
            )
        )
    }
    return items
}

private fun scenarioAlerts(scenario: DemoScenario, now: String): List<AlertItem> = when (scenario) {
    DemoScenario.Protected -> emptyList()
    DemoScenario.Warning -> listOf(
        AlertItem(
            severity = "High",
            type = "runtime_alert",
            title = "Risk warning demo",
            message = "Risk score increased in the simulated runtime flow.",
            time = now,
            acknowledged = false
        ),
        AlertItem(
            severity = "Medium",
            type = "awaiting_evidence",
            title = "Awaiting more evidence",
            message = "A real monitor would collect more signals before escalation.",
            time = now,
            acknowledged = true
        )
    )
    DemoScenario.Suspicious -> listOf(
        AlertItem(
            severity = "High",
            type = "suspicious_activity",
            title = "Suspicious activity demo",
            message = "The simulated behavior differs from the owner baseline.",
            time = now,
            acknowledged = false
        )
    )
    DemoScenario.IntruderDemo -> listOf(
        AlertItem(
            severity = "Critical",
            type = "intruder_demo",
            title = "Intruder decision demo",
            message = "This is not a real security decision. BioAuth Desktop is not connected.",
            time = now,
            acknowledged = false
        )
    )
    DemoScenario.Offline -> listOf(
        AlertItem(
            severity = "Medium",
            type = "lost_connection",
            title = "Offline / stale state",
            message = "The companion app is intentionally not connected in this phase.",
            time = now,
            acknowledged = false
        )
    )
    DemoScenario.TechnicalFailure -> listOf(
        AlertItem(
            severity = "High",
            type = "technical_failure",
            title = "Technical failure demo",
            message = "A future desktop API would report logger, bridge, or monitor failures here.",
            time = now,
            acknowledged = false
        )
    )
    DemoScenario.ProfileNotReady -> listOf(
        AlertItem(
            severity = "Medium",
            type = "profile_not_ready",
            title = "Profile not ready",
            message = "The demo profile still needs more training evidence before full monitoring.",
            time = now,
            acknowledged = false
        )
    )
}

private fun scenarioEvents(
    scenario: DemoScenario,
    now: String,
    autoSimulationEnabled: Boolean,
    demoModeEnabled: Boolean
): List<DemoEventItem> {
    val mode = when {
        !demoModeEnabled -> "Demo mode disabled"
        autoSimulationEnabled -> "Auto simulation running"
        else -> "Manual demo scenario"
    }
    return listOf(
        DemoEventItem(
            title = mode,
            detail = "Current scenario: ${scenario.label}",
            time = now
        ),
        DemoEventItem(
            title = "Runtime decision",
            detail = "${scenario.decision} · risk ${scenario.risk}% · ${scenario.trustLabel}",
            time = now
        ),
        DemoEventItem(
            title = "Safety boundary",
            detail = "No control action is sent to BioAuth Desktop from this APK.",
            time = now
        )
    )
}

private fun createSessionSummary(
    scenario: DemoScenario,
    demoModeEnabled: Boolean
): SessionSummary {
    if (!demoModeEnabled) {
        return SessionSummary(
            activeSession = false,
            sampleWindow = "Disabled",
            currentFlow = "standalone_preview",
            evidenceState = "No simulated runtime evidence"
        )
    }

    return SessionSummary(
        activeSession = scenario.runtimeActive,
        sampleWindow = when (scenario) {
            DemoScenario.Protected -> "Last 60 seconds"
            DemoScenario.Warning, DemoScenario.Suspicious -> "Last 30 seconds"
            DemoScenario.IntruderDemo -> "Last 15 seconds"
            DemoScenario.Offline -> "Stale"
            DemoScenario.TechnicalFailure -> "Unavailable"
            DemoScenario.ProfileNotReady -> "Training required"
        },
        currentFlow = scenario.statusCode,
        evidenceState = when {
            scenario.awaitingEvidence -> "Collecting more evidence"
            scenario.technicalFailure -> "Evidence unavailable due to technical failure"
            scenario.stale -> "No fresh evidence"
            scenario.profileReady.not() -> "Profile is not ready"
            else -> "Evidence accepted"
        }
    )
}
