package com.bioauth.companion

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bioauth.companion.data.DemoSettingsStore
import com.bioauth.companion.data.SecurePairingStore
import com.bioauth.companion.model.DemoScenario
import com.bioauth.companion.model.RuntimeSnapshot
import com.bioauth.companion.model.createDemoSnapshot
import com.bioauth.companion.model.createDisconnectedRealSnapshot
import com.bioauth.companion.notifications.BioAuthNotificationManager
import com.bioauth.companion.ui.screens.AlertsScreen
import com.bioauth.companion.ui.screens.IntroScreen
import com.bioauth.companion.ui.screens.LiveScreen
import com.bioauth.companion.ui.screens.OverviewScreen
import com.bioauth.companion.ui.screens.PairingScreen
import com.bioauth.companion.network.CompanionApiClient
import com.bioauth.companion.ui.screens.SettingsScreen
import com.bioauth.companion.ui.theme.BioAuthTheme
import com.bioauth.companion.ui.theme.BioCyan
import com.bioauth.companion.ui.theme.BioDark
import com.bioauth.companion.ui.theme.BioMuted
import com.bioauth.companion.ui.theme.BioPanel
import kotlinx.coroutines.delay
import android.widget.Toast

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        BioAuthNotificationManager(applicationContext).createChannels()
        requestNotificationPermissionIfNeeded()
        window.statusBarColor = android.graphics.Color.rgb(5, 11, 18)
        window.navigationBarColor = android.graphics.Color.rgb(5, 11, 18)
        setContent {
            BioAuthTheme {
                var introFinished by rememberSaveable { mutableStateOf(false) }
                if (!introFinished) {
                    IntroScreen(onFinished = { introFinished = true })
                } else {
                    BioAuthCompanionApp()
                }
            }
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 9100)
        }
    }
}

private enum class AppTab(val label: String, val icon: String) {
    Overview("Home", "⌂"),
    Live("Live", "●"),
    Alerts("Alerts", "!"),
    Pairing("Pair", "◇"),
    Settings("Settings", "⚙")
}

@Composable
private fun BioAuthCompanionApp() {
    val context = LocalContext.current
    val settingsStore = remember { DemoSettingsStore(context.applicationContext) }
    val pairingStore = remember { SecurePairingStore(context.applicationContext) }
    val initialSettings = remember { settingsStore.load() }
    val initialPairingState = remember { pairingStore.loadPairingState() }

    var selectedTab by rememberSaveable { mutableStateOf(AppTab.Overview) }
    var selectedScenario by rememberSaveable { mutableStateOf(initialSettings.selectedScenario) }
    var demoModeEnabled by rememberSaveable { mutableStateOf(initialSettings.demoModeEnabled) }
    var autoSimulationEnabled by rememberSaveable { mutableStateOf(initialSettings.autoSimulationEnabled) }
    var localNotificationsEnabled by rememberSaveable { mutableStateOf(initialSettings.localNotificationsEnabled) }
    var pairingState by remember { mutableStateOf(initialPairingState) }
    var realSnapshot by remember { mutableStateOf<RuntimeSnapshot?>(null) }
    var autoIndex by rememberSaveable { mutableIntStateOf(DemoScenario.autoSequence.indexOf(selectedScenario).coerceAtLeast(0)) }
    val companionClient = remember { CompanionApiClient() }
    val notificationManager = remember { BioAuthNotificationManager(context.applicationContext) }
    var lastNotificationKey by rememberSaveable { mutableStateOf("") }

    BackHandler(enabled = selectedTab != AppTab.Overview) {
        selectedTab = AppTab.Overview
    }

    LaunchedEffect(autoSimulationEnabled, demoModeEnabled, pairingState.pairingMode) {
        while (autoSimulationEnabled && demoModeEnabled && pairingState.pairingMode != "Real Desktop API") {
            delay(4_000)
            autoIndex = (autoIndex + 1) % DemoScenario.autoSequence.size
            selectedScenario = DemoScenario.autoSequence[autoIndex]
            settingsStore.saveSelectedScenario(selectedScenario)
        }
    }

    val realDesktopPaired = pairingState.paired && pairingState.pairingMode == "Real Desktop API"
    LaunchedEffect(realDesktopPaired, pairingState.host, pairingState.port, pairingState.pairedDeviceId) {
        if (!realDesktopPaired) {
            realSnapshot = null
        } else {
            while (true) {
                val token = pairingStore.loadDeviceTokenOrNull().orEmpty()
                val result = companionClient.fetchStatus(pairingState.host, pairingState.port, token)
                realSnapshot = if (result.success && result.snapshot != null) {
                    result.snapshot
                } else {
                    createDisconnectedRealSnapshot(
                        desktopName = pairingState.desktopName,
                        endpoint = pairingState.endpoint,
                        reason = result.message
                    )
                }
                delay(3_000)
            }
        }
    }

    val snapshot = if (realDesktopPaired) {
        realSnapshot ?: createDisconnectedRealSnapshot(
            desktopName = pairingState.desktopName,
            endpoint = pairingState.endpoint,
            reason = "Waiting for the first live /status snapshot from the paired desktop."
        )
    } else {
        createDemoSnapshot(
            scenario = selectedScenario,
            demoModeEnabled = demoModeEnabled,
            autoSimulationEnabled = autoSimulationEnabled
        )
    }

    val securityNotificationEvent = BioAuthNotificationManager.eventFromSnapshot(snapshot)
    LaunchedEffect(localNotificationsEnabled, securityNotificationEvent?.key) {
        if (localNotificationsEnabled && securityNotificationEvent != null && securityNotificationEvent.key != lastNotificationKey) {
            if (notificationManager.showSecurityAlert(securityNotificationEvent)) {
                lastNotificationKey = securityNotificationEvent.key
            }
        }
    }

    Scaffold(
        containerColor = BioDark,
        bottomBar = {
            NavigationBar(
                containerColor = BioPanel.copy(alpha = 0.98f),
                tonalElevation = 8.dp
            ) {
                AppTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = {
                            Text(
                                text = tab.icon,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        label = { Text(tab.label) },
                        alwaysShowLabel = true,
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = BioCyan,
                            selectedTextColor = BioCyan,
                            indicatorColor = BioCyan.copy(alpha = 0.14f),
                            unselectedIconColor = BioMuted,
                            unselectedTextColor = BioMuted
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        AppBackground(innerPadding) {
            when (selectedTab) {
                AppTab.Overview -> OverviewScreen(snapshot)
                AppTab.Live -> LiveScreen(snapshot)
                AppTab.Alerts -> AlertsScreen(snapshot)
                AppTab.Pairing -> PairingScreen(
                    pairingState = pairingState,
                    onSaveDemoPairing = { payload ->
                        pairingState = pairingStore.saveDemoPairing(payload)
                    },
                    onSaveRealPairing = { payload, deviceToken, pairedDeviceId ->
                        pairingState = pairingStore.saveRealPairing(payload, deviceToken, pairedDeviceId)
                        realSnapshot = null
                    },
                    onLoadDeviceToken = {
                        pairingStore.loadDeviceTokenOrNull()
                    },
                    onLocalUnpair = {
                        pairingState = pairingStore.unpair()
                        realSnapshot = null
                    },
                    localDeviceId = pairingStore.getOrCreateLocalDeviceId()
                )
                AppTab.Settings -> SettingsScreen(
                    selectedScenario = selectedScenario,
                    demoModeEnabled = demoModeEnabled,
                    autoSimulationEnabled = autoSimulationEnabled,
                    localNotificationsEnabled = localNotificationsEnabled,
                    onScenarioSelected = { scenario ->
                        selectedScenario = scenario
                        autoIndex = DemoScenario.autoSequence.indexOf(scenario).coerceAtLeast(0)
                        settingsStore.saveSelectedScenario(scenario)
                    },
                    onDemoModeChanged = { enabled ->
                        demoModeEnabled = enabled
                        settingsStore.saveDemoModeEnabled(enabled)
                    },
                    onAutoSimulationChanged = { enabled ->
                        autoSimulationEnabled = enabled
                        settingsStore.saveAutoSimulationEnabled(enabled)
                    },
                    onLocalNotificationsChanged = { enabled ->
                        localNotificationsEnabled = enabled
                        settingsStore.saveLocalNotificationsEnabled(enabled)
                    },
                    onSendTestNotification = {
                        val shown = notificationManager.showTestAlert()
                        Toast.makeText(
                            context,
                            if (shown) "BioAuth test notification sent." else "Enable notification permission in Android settings.",
                            Toast.LENGTH_LONG
                        ).show()
                    },
                    onResetDemoSettings = {
                        settingsStore.reset()
                        selectedScenario = DemoScenario.Protected
                        demoModeEnabled = true
                        autoSimulationEnabled = false
                        localNotificationsEnabled = true
                        autoIndex = 0
                    }
                )
            }
        }
    }
}

@Composable
private fun AppBackground(
    innerPadding: PaddingValues,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF06111B),
                        Color(0xFF050B12),
                        Color(0xFF07140C)
                    )
                )
            )
            .padding(innerPadding)
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        content()
    }
}
