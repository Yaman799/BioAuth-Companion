package com.bioauth.companion.data

import android.content.Context
import com.bioauth.companion.model.DemoScenario

data class DemoSettings(
    val demoModeEnabled: Boolean = true,
    val autoSimulationEnabled: Boolean = false,
    val selectedScenario: DemoScenario = DemoScenario.Protected,
    val localNotificationsEnabled: Boolean = true
)

class DemoSettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): DemoSettings = DemoSettings(
        demoModeEnabled = prefs.getBoolean(KEY_DEMO_MODE_ENABLED, true),
        autoSimulationEnabled = prefs.getBoolean(KEY_AUTO_SIMULATION_ENABLED, false),
        selectedScenario = DemoScenario.fromKey(prefs.getString(KEY_SELECTED_SCENARIO, DemoScenario.Protected.key)),
        localNotificationsEnabled = prefs.getBoolean(KEY_LOCAL_NOTIFICATIONS_ENABLED, true)
    )

    fun saveDemoModeEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DEMO_MODE_ENABLED, enabled).apply()
    }

    fun saveAutoSimulationEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_SIMULATION_ENABLED, enabled).apply()
    }

    fun saveSelectedScenario(scenario: DemoScenario) {
        prefs.edit().putString(KEY_SELECTED_SCENARIO, scenario.key).apply()
    }

    fun saveLocalNotificationsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_LOCAL_NOTIFICATIONS_ENABLED, enabled).apply()
    }

    fun reset() {
        prefs.edit()
            .putBoolean(KEY_DEMO_MODE_ENABLED, true)
            .putBoolean(KEY_AUTO_SIMULATION_ENABLED, false)
            .putString(KEY_SELECTED_SCENARIO, DemoScenario.Protected.key)
            .putBoolean(KEY_LOCAL_NOTIFICATIONS_ENABLED, true)
            .apply()
    }

    private companion object {
        const val PREFS_NAME = "bioauth_companion_demo_settings"
        const val KEY_DEMO_MODE_ENABLED = "demo_mode_enabled"
        const val KEY_AUTO_SIMULATION_ENABLED = "auto_simulation_enabled"
        const val KEY_SELECTED_SCENARIO = "selected_scenario"
        const val KEY_LOCAL_NOTIFICATIONS_ENABLED = "local_notifications_enabled"
    }
}
