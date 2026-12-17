package com.example

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.outlined.DirectionsRun
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Emergency
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.components.AppMenuHubSheet
import com.example.ui.screens.AiMedicineAdvisorScreen
import com.example.ui.screens.AiVideoCallScreen
import com.example.ui.screens.AnimatedSplashScreen
import com.example.ui.screens.AppInfoScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ChatTriageScreen
import com.example.ui.screens.ClinicalIntelligenceScreen
import com.example.ui.screens.DailySymptomLoggerScreen
import com.example.ui.screens.DeveloperControlPanelScreen
import com.example.ui.screens.DeveloperLogsScreen
import com.example.ui.screens.EmergencyGuideScreen
import kotlinx.coroutines.delay
import com.example.ui.screens.FamilyCareScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.MedicalReportScannerScreen
import com.example.ui.screens.MedicineReminderScreen
import com.example.ui.screens.OfflineCalculatorsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SmartHubScreen
import com.example.ui.screens.StepCounterScreen
import com.example.ui.screens.UltraHealthHubScreen
import com.example.ui.screens.VitalsTrackerScreen
import com.example.ui.screens.WaterReminderScreen
import com.example.ui.theme.AppLanguages
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.MediAssistTheme
import com.example.ui.theme.tr
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.MediAssistViewModel
import java.util.Locale

class MainActivity : ComponentActivity() {

    companion object {
        const val EXTRA_OPEN_SCREEN = "extra_open_screen"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Configure Firebase App Check with launch intent before any UI, ViewModels, or Firebase operations
        com.example.data.firebase.configureAppCheck(this, intent)
        runCatching { enableEdgeToEdge() }
        val initialScreenExtra = runCatching { intent?.getStringExtra(EXTRA_OPEN_SCREEN) }.getOrNull()
        setContent {
            val appFactory = remember(application) {
                androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory(application)
            }
            val viewModel: MediAssistViewModel = viewModel(factory = appFactory)
            val themeMode by viewModel.themeMode.collectAsState()
            val selectedLanguage by viewModel.selectedLanguage.collectAsState()
            val context = LocalContext.current

            val languageInfo = remember(selectedLanguage) {
                AppLanguages.findByName(selectedLanguage)
            }
            val locale = remember(languageInfo) { languageInfo.toLocale() }
            val layoutDirection = if (languageInfo.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

            // Sync Android resources locale outside composition only when language actually differs
            LaunchedEffect(locale) {
                try {
                    val resLocales = resources.configuration.locales
                    val resLocale = if (!resLocales.isEmpty) resLocales[0] else null
                    val targetLang = locale.language.lowercase(Locale.US)
                    val currentLang = resLocale?.language?.lowercase(Locale.US)
                    if (currentLang != targetLang) {
                        Locale.setDefault(locale)
                        val config = Configuration(resources.configuration)
                        config.setLocale(locale)
                        @Suppress("DEPRECATION")
                        resources.updateConfiguration(config, resources.displayMetrics)
                    }
                } catch (_: Throwable) {
                }
            }

            // Initialize notification channels and handle notification/widget tap deep-link
            LaunchedEffect(initialScreenExtra) {
                try {
                    when (initialScreenExtra) {
                        "MEDICINE_REMINDER" -> viewModel.setScreen(AppScreen.MEDICINE_REMINDER)
                        "WATER_REMINDER" -> viewModel.setScreen(AppScreen.WATER_REMINDER)
                        "ULTRA_HEALTH_HUB" -> viewModel.openUltraHealthHub()
                        "EMERGENCY_GUIDE" -> viewModel.setScreen(AppScreen.EMERGENCY_GUIDE)
                        "TRIAGE_CHAT" -> viewModel.setScreen(AppScreen.TRIAGE_CHAT)
                    }
                } catch (_: Throwable) {}
                try {
                    viewModel.syncHealthSummaryWidget()
                } catch (_: Throwable) {}
                try {
                    com.example.utils.WaterReminderNotificationHelper.createNotificationChannel(context)
                    com.example.utils.MedicineReminderWorker.createNotificationChannel(context)
                } catch (_: Throwable) {}
            }

            val currentConfig = LocalConfiguration.current
            val localizedConfiguration = remember(currentConfig, locale) {
                Configuration(currentConfig).apply {
                    setLocale(locale)
                }
            }

            val devAppConfig by viewModel.devAppConfig.collectAsState()

            // Sync public app config/upgrades & start live real-time observer on app startup
            LaunchedEffect(Unit) {
                try {
                    viewModel.syncPublicDataFromCloud()
                    viewModel.startLivePublicConfigObserver()
                } catch (_: Throwable) {}
            }

            CompositionLocalProvider(
                LocalConfiguration provides localizedConfiguration,
                LocalAppLanguage provides languageInfo.id,
                LocalLayoutDirection provides layoutDirection
            ) {
                MediAssistTheme(themeMode = themeMode) {
                    var showSplash by rememberSaveable { mutableStateOf(initialScreenExtra == null) }
                    if (showSplash) {
                        AnimatedSplashScreen(
                            durationMillis = devAppConfig.splashDurationSeconds.coerceIn(2, 10) * 1000L,
                            createdByText = devAppConfig.splashTopCreditText,
                            schoolNameText = devAppConfig.splashSchoolNameText,
                            onSplashFinished = { showSplash = false }
                        )
                    } else {
                        MediAssistApp(viewModel = viewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun MediAssistApp(viewModel: MediAssistViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val authSession by viewModel.authSession.collectAsState()
    val pendingInAppAlert by viewModel.pendingInAppAlert.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current

    val devAppConfig by viewModel.devAppConfig.collectAsState()
    val dismissedUpgradeVersion by viewModel.dismissedUpgradeConfigVersion.collectAsState()
    val selectedLanguage by viewModel.selectedLanguage.collectAsState()
    val showAppMenuSheet by viewModel.showAppMenuSheet.collectAsState()
    val context = LocalContext.current

    if (showAppMenuSheet && authSession.isLoggedIn && currentScreen != AppScreen.AUTH_LOGIN) {
        AppMenuHubSheet(
            viewModel = viewModel,
            onDismiss = { viewModel.dismissAppMenu() }
        )
    }

    val showDeveloperPushFallbackAlert = authSession.isDeveloper && pendingInAppAlert != null
    if (showDeveloperPushFallbackAlert) {
        pendingInAppAlert?.let { alert ->
            AlertDialog(
                onDismissRequest = { viewModel.dismissInAppAlert() },
                title = { Text(text = alert.title) },
                text = {
                    Column {
                        Text(text = alert.message)
                        if (!alert.scheduledIsoTime.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = tr(
                                    "Scheduled (ISO): ${alert.scheduledIsoTime}",
                                    "શેડ્યૂલ સમય (ISO): ${alert.scheduledIsoTime}",
                                    "शेड्यूल समय (ISO): ${alert.scheduledIsoTime}"
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = alert.reason,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { viewModel.dismissInAppAlert() },
                        modifier = Modifier.testTag("dismiss_offline_in_app_alert_btn")
                    ) {
                        Text(tr("OK", "બરાબર", "ठीक है"))
                    }
                },
                modifier = Modifier.testTag("offline_in_app_alert_dialog")
            )
        }
    }

    // Global Public App Upgrade Dialog pushed by Developer to ALL users
    val shouldShowPublicUpgradeDialog = devAppConfig.upgradePublished &&
        currentScreen != AppScreen.DEVELOPER_CONSOLE &&
        dismissedUpgradeVersion < devAppConfig.configVersion

    if (shouldShowPublicUpgradeDialog && !showDeveloperPushFallbackAlert) {
        AlertDialog(
            onDismissRequest = {
                viewModel.dismissUpgradeDialog(devAppConfig.configVersion)
            },
            icon = {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Icon(
                        imageVector = Icons.Default.SystemUpdate,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(32.dp)
                            .align(Alignment.Center)
                    )
                    IconButton(
                        onClick = { viewModel.dismissUpgradeDialog(devAppConfig.configVersion) },
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .size(48.dp)
                            .testTag("user_close_upgrade_dialog_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = tr("Close", "બંધ કરો", "बंद करें"),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            title = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = tr(
                            "App Upgrade Available",
                            "નવું એપ અપગ્રેડ ઉપલબ્ધ છે",
                            "नया ऐप अपग्रेड उपलब्ध है"
                        ),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "v${devAppConfig.upgradeTargetVersion.ifBlank { com.example.BuildConfig.VERSION_NAME }}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
            },
            text = {
                Column {
                    if (devAppConfig.upgradeTitle.isNotBlank()) {
                        Text(
                            text = devAppConfig.upgradeTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                    Text(
                        text = devAppConfig.upgradeMessage.ifBlank {
                            tr(
                                "A new version of Health Care AI is published by the developer. Download the latest upgrade for new features and fixes.",
                                "ડેવલપર દ્વારા Health Care AI નું નવું અપગ્રેડ પબ્લિશ કરવામાં આવ્યું છે. નવી સુવિધાઓ માટે અપગ્રેડ ડાઉનલોડ કરો.",
                                "डेवलपर द्वारा Health Care AI का नया अपग्रेड पब्लिश किया गया है। नई सुविधाओं के लिए अपग्रेड डाउनलोड करें।"
                            )
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (devAppConfig.upgradeMandatory) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = tr(
                                "Recommended Upgrade • Tap Download Upgrade or close (✕) to skip for now.",
                                "મહત્વપૂર્ણ અપગ્રેડ • અત્યારે ન કરવું હોય તો ✕ દબાવીને બંધ કરી શકો છો.",
                                "महत्वपूर्ण अपग्रेड • अभी न करना चाहें तो ✕ दबाकर बंद कर सकते हैं।"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = EmergencyRed
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        com.example.utils.AppUpgradeDownloadHelper.openUpgradeDownload(
                            context = context,
                            rawUrl = devAppConfig.upgradeDownloadUrl,
                            language = selectedLanguage
                        )
                    },
                    modifier = Modifier.testTag("user_download_upgrade_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tr("Download Upgrade", "અપગ્રેડ ડાઉનલોડ કરો", "अपग्रेड डाउनलोड करें"),
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { viewModel.dismissUpgradeDialog(devAppConfig.configVersion) },
                    modifier = Modifier.testTag("user_dismiss_upgrade_btn")
                ) {
                    Text(tr("Later", "પછીથી", "बाद में"))
                }
            },
            modifier = Modifier.testTag("user_app_upgrade_dialog")
        )
    }

    // Sync public doctors/config and send live cross-device presence heartbeat every 15s
    LaunchedEffect(authSession.isLoggedIn, authSession.username) {
        if (authSession.isLoggedIn) {
            viewModel.syncPublicDataFromCloud()
            viewModel.recordOnlineSessionHeartbeat(0L, isOnline = true)
            while (true) {
                delay(15_000L)
                viewModel.recordOnlineSessionHeartbeat(15L, isOnline = true)
            }
        }
    }

    DisposableEffect(lifecycleOwner, authSession.isLoggedIn, authSession.username) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> {
                    if (authSession.isLoggedIn) {
                        viewModel.recordOnlineSessionHeartbeat(0L, isOnline = true)
                    }
                }
                Lifecycle.Event.ON_STOP -> {
                    if (authSession.isLoggedIn) {
                        viewModel.markCurrentSessionOffline()
                    }
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val navigateTo: (AppScreen) -> Unit = { targetScreen ->
        if (targetScreen != currentScreen) {
            viewModel.setScreen(targetScreen)
        }
    }

    if (!authSession.isLoggedIn || currentScreen == AppScreen.AUTH_LOGIN) {
        if (currentScreen == AppScreen.AUTH_LOGIN && authSession.isLoggedIn) {
            BackHandler {
                viewModel.setScreen(AppScreen.TRIAGE_CHAT)
            }
        }
        AuthScreen(
            viewModel = viewModel,
            onAuthSuccess = {
                viewModel.setScreen(AppScreen.TRIAGE_CHAT)
            }
        )
        return
    }

    // Handle back button on secondary screens
    if (currentScreen != AppScreen.TRIAGE_CHAT) {
        BackHandler {
            viewModel.setScreen(AppScreen.TRIAGE_CHAT)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpandedWindow = maxWidth >= 600.dp

        if (currentScreen == AppScreen.AI_VIDEO_CALL) {
            AiVideoCallScreen(viewModel = viewModel)
        } else if (isExpandedWindow) {
            // Adaptive Window / Tablet / Desktop layout with NavigationRail
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(
                    modifier = Modifier.testTag("main_nav_rail"),
                    header = {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            IconButton(
                                onClick = { viewModel.openAppMenu() },
                                modifier = Modifier.testTag("rail_app_menu_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Apps,
                                    contentDescription = tr("App Menu", "એપ મેનુ", "ऐप मेनू"),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = tr("Menu", "મેનુ", "मेनू"),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.verticalScroll(rememberScrollState())
                    ) {
                        Spacer(modifier = Modifier.height(6.dp))

                        NavigationRailItem(
                            selected = currentScreen == AppScreen.TRIAGE_CHAT,
                            onClick = { navigateTo(AppScreen.TRIAGE_CHAT) },
                            icon = {
                                Icon(
                                    imageVector = if (currentScreen == AppScreen.TRIAGE_CHAT) Icons.Filled.HealthAndSafety else Icons.Outlined.HealthAndSafety,
                                    contentDescription = stringResource(R.string.nav_triage)
                                )
                            },
                            label = { Text(stringResource(R.string.nav_triage), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            modifier = Modifier.testTag("nav_triage_tab")
                        )

                        NavigationRailItem(
                            selected = currentScreen == AppScreen.ULTRA_HEALTH_HUB,
                            onClick = { viewModel.openUltraHealthHub() },
                            icon = {
                                Icon(
                                    imageVector = if (currentScreen == AppScreen.ULTRA_HEALTH_HUB) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome,
                                    contentDescription = tr("Ultra Hub", "અલ્ટ્રા હબ", "अल्ट्रा हब")
                                )
                            },
                            label = { Text(tr("Ultra Hub", "અલ્ટ્રા હબ", "अल्ट्रा हब"), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            modifier = Modifier.testTag("nav_ultra_hub_rail_tab")
                        )

                        NavigationRailItem(
                            selected = currentScreen == AppScreen.SMART_HUB,
                            onClick = { navigateTo(AppScreen.SMART_HUB) },
                            icon = {
                                Icon(
                                    imageVector = if (currentScreen == AppScreen.SMART_HUB) Icons.Filled.Dashboard else Icons.Outlined.Dashboard,
                                    contentDescription = tr("Smart Hub", "સ્માર્ટ હબ", "स्मार्ट हब")
                                )
                            },
                            label = { Text(tr("Smart Hub", "સ્માર્ટ હબ", "स्मार्ट हब"), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            modifier = Modifier.testTag("nav_smart_hub_rail_tab")
                        )

                        NavigationRailItem(
                            selected = currentScreen == AppScreen.OFFLINE_CALCULATORS,
                            onClick = { navigateTo(AppScreen.OFFLINE_CALCULATORS) },
                            icon = {
                                Icon(
                                    imageVector = if (currentScreen == AppScreen.OFFLINE_CALCULATORS) Icons.Filled.Calculate else Icons.Outlined.Calculate,
                                    contentDescription = tr("Calculators", "કેલ્ક્યુલેટર", "कैलकुलेटर")
                                )
                            },
                            label = { Text(tr("Calc", "ગણતરી", "कैलकु"), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            modifier = Modifier.testTag("nav_calculators_rail_tab")
                        )

                        NavigationRailItem(
                            selected = currentScreen == AppScreen.WATER_REMINDER,
                            onClick = { navigateTo(AppScreen.WATER_REMINDER) },
                            icon = {
                                Icon(
                                    imageVector = if (currentScreen == AppScreen.WATER_REMINDER) Icons.Filled.WaterDrop else Icons.Outlined.WaterDrop,
                                    contentDescription = stringResource(R.string.nav_water)
                                )
                            },
                            label = { Text(stringResource(R.string.nav_water), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            modifier = Modifier.testTag("nav_water_tab")
                        )

                        NavigationRailItem(
                            selected = currentScreen == AppScreen.STEP_COUNTER,
                            onClick = { navigateTo(AppScreen.STEP_COUNTER) },
                            icon = {
                                Icon(
                                    imageVector = if (currentScreen == AppScreen.STEP_COUNTER) Icons.AutoMirrored.Filled.DirectionsRun else Icons.AutoMirrored.Outlined.DirectionsRun,
                                    contentDescription = stringResource(R.string.step_counter_title)
                                )
                            },
                            label = { Text(stringResource(R.string.nav_steps), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            modifier = Modifier.testTag("nav_steps_rail_tab")
                        )

                        NavigationRailItem(
                            selected = currentScreen == AppScreen.EMERGENCY_GUIDE,
                            onClick = { navigateTo(AppScreen.EMERGENCY_GUIDE) },
                            icon = {
                                Icon(
                                    imageVector = if (currentScreen == AppScreen.EMERGENCY_GUIDE) Icons.Filled.Emergency else Icons.Outlined.Emergency,
                                    contentDescription = stringResource(R.string.nav_emergency),
                                    tint = if (currentScreen == AppScreen.EMERGENCY_GUIDE) EmergencyRed else LocalContentColor.current
                                )
                            },
                            label = { Text(stringResource(R.string.nav_emergency), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            modifier = Modifier.testTag("nav_emergency_tab")
                        )

                        NavigationRailItem(
                            selected = currentScreen == AppScreen.HISTORY,
                            onClick = { navigateTo(AppScreen.HISTORY) },
                            icon = {
                                Icon(
                                    imageVector = if (currentScreen == AppScreen.HISTORY) Icons.Filled.History else Icons.Outlined.History,
                                    contentDescription = stringResource(R.string.nav_history)
                                )
                            },
                            label = { Text(stringResource(R.string.nav_history), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            modifier = Modifier.testTag("nav_history_tab")
                        )

                        NavigationRailItem(
                            selected = currentScreen == AppScreen.PROFILE,
                            onClick = { navigateTo(AppScreen.PROFILE) },
                            icon = {
                                Icon(
                                    imageVector = if (currentScreen == AppScreen.PROFILE) Icons.Filled.Person else Icons.Outlined.Person,
                                    contentDescription = stringResource(R.string.nav_profile)
                                )
                            },
                            label = { Text(stringResource(R.string.nav_profile), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            modifier = Modifier.testTag("nav_profile_tab")
                        )
                    }
                }

                // Window content container with responsive layout
                Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 1000.dp)
                        ) {
                            AppScreenContent(currentScreen = currentScreen, viewModel = viewModel)
                        }
                    }
                }
            }
        } else {
            // Handheld / Compact Screen layout (5 primary NavigationBar destinations + full App Menu drawer/sheet)
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    NavigationBar(modifier = Modifier.testTag("main_bottom_nav")) {
                        NavigationBarItem(
                            selected = currentScreen == AppScreen.TRIAGE_CHAT,
                            onClick = { navigateTo(AppScreen.TRIAGE_CHAT) },
                            icon = {
                                Icon(
                                    imageVector = if (currentScreen == AppScreen.TRIAGE_CHAT) Icons.Filled.HealthAndSafety else Icons.Outlined.HealthAndSafety,
                                    contentDescription = stringResource(R.string.nav_triage)
                                )
                            },
                            label = {
                                Text(
                                    stringResource(R.string.nav_triage),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            modifier = Modifier.testTag("nav_triage_tab")
                        )

                        NavigationBarItem(
                            selected = currentScreen == AppScreen.ULTRA_HEALTH_HUB,
                            onClick = { viewModel.openUltraHealthHub() },
                            icon = {
                                Icon(
                                    imageVector = if (currentScreen == AppScreen.ULTRA_HEALTH_HUB) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome,
                                    contentDescription = tr("Ultra Hub", "અલ્ટ્રા હબ", "अल्ट्रा हब")
                                )
                            },
                            label = {
                                Text(
                                    tr("Ultra", "અલ્ટ્રા", "अल्ट्रा"),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            modifier = Modifier.testTag("nav_ultra_hub_tab")
                        )

                        NavigationBarItem(
                            selected = currentScreen == AppScreen.SMART_HUB,
                            onClick = { navigateTo(AppScreen.SMART_HUB) },
                            icon = {
                                Icon(
                                    imageVector = if (currentScreen == AppScreen.SMART_HUB) Icons.Filled.Dashboard else Icons.Outlined.Dashboard,
                                    contentDescription = tr("Smart Hub", "સ્માર્ટ હબ", "स्मार्ट हब")
                                )
                            },
                            label = {
                                Text(
                                    tr("Smart", "સ્માર્ટ", "स्मार्ट"),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            modifier = Modifier.testTag("nav_smart_hub_tab")
                        )

                        NavigationBarItem(
                            selected = currentScreen == AppScreen.EMERGENCY_GUIDE,
                            onClick = { navigateTo(AppScreen.EMERGENCY_GUIDE) },
                            icon = {
                                Icon(
                                    imageVector = if (currentScreen == AppScreen.EMERGENCY_GUIDE) Icons.Filled.Emergency else Icons.Outlined.Emergency,
                                    contentDescription = stringResource(R.string.nav_emergency),
                                    tint = if (currentScreen == AppScreen.EMERGENCY_GUIDE) EmergencyRed else LocalContentColor.current
                                )
                            },
                            label = {
                                Text(
                                    stringResource(R.string.nav_emergency),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            modifier = Modifier.testTag("nav_emergency_tab")
                        )

                        NavigationBarItem(
                            selected = currentScreen == AppScreen.PROFILE,
                            onClick = { navigateTo(AppScreen.PROFILE) },
                            icon = {
                                Icon(
                                    imageVector = if (currentScreen == AppScreen.PROFILE) Icons.Filled.Person else Icons.Outlined.Person,
                                    contentDescription = stringResource(R.string.nav_profile)
                                )
                            },
                            label = {
                                Text(
                                    stringResource(R.string.nav_profile),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            modifier = Modifier.testTag("nav_profile_tab")
                        )
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .consumeWindowInsets(innerPadding)
                ) {
                    AppScreenContent(currentScreen = currentScreen, viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
private fun AppScreenContent(
    currentScreen: AppScreen,
    viewModel: MediAssistViewModel
) {
    when (currentScreen) {
        AppScreen.TRIAGE_CHAT -> ChatTriageScreen(viewModel = viewModel)
        AppScreen.WATER_REMINDER -> WaterReminderScreen(viewModel = viewModel)
        AppScreen.MEDICINE_REMINDER -> MedicineReminderScreen(viewModel = viewModel)
        AppScreen.EMERGENCY_GUIDE -> EmergencyGuideScreen(viewModel = viewModel)
        AppScreen.HISTORY -> HistoryScreen(viewModel = viewModel)
        AppScreen.PROFILE -> ProfileScreen(viewModel = viewModel)
        AppScreen.APP_INFO -> AppInfoScreen(viewModel = viewModel)
        AppScreen.REPORT_SCANNER -> MedicalReportScannerScreen(viewModel = viewModel)
        AppScreen.STEP_COUNTER -> StepCounterScreen(viewModel = viewModel)
        AppScreen.VITALS_TRACKER -> VitalsTrackerScreen(viewModel = viewModel)
        AppScreen.FAMILY_CARE -> FamilyCareScreen(viewModel = viewModel)
        AppScreen.SMART_HUB -> SmartHubScreen(viewModel = viewModel)
        AppScreen.CLINICAL_AI_SUITE -> ClinicalIntelligenceScreen(viewModel = viewModel)
        AppScreen.AI_VIDEO_CALL -> AiVideoCallScreen(viewModel = viewModel)
        AppScreen.DAILY_SYMPTOM_LOGGER -> DailySymptomLoggerScreen(viewModel = viewModel)
        AppScreen.DEVELOPER_LOGS -> {
            val authSession by viewModel.authSession.collectAsState()
            if (authSession.isDeveloper) {
                DeveloperLogsScreen(viewModel = viewModel)
            } else {
                AuthScreen(
                    viewModel = viewModel,
                    initialTab = 3,
                    onAuthSuccess = {
                        viewModel.setScreen(
                            if (viewModel.authSession.value.isDeveloper) AppScreen.DEVELOPER_LOGS
                            else AppScreen.TRIAGE_CHAT
                        )
                    }
                )
            }
        }
        AppScreen.DEVELOPER_CONSOLE -> {
            val authSession by viewModel.authSession.collectAsState()
            if (authSession.isDeveloper) {
                DeveloperControlPanelScreen(viewModel = viewModel)
            } else {
                AuthScreen(
                    viewModel = viewModel,
                    initialTab = 3,
                    onAuthSuccess = {
                        viewModel.setScreen(
                            if (viewModel.authSession.value.isDeveloper) AppScreen.DEVELOPER_CONSOLE
                            else AppScreen.TRIAGE_CHAT
                        )
                    }
                )
            }
        }
        AppScreen.AI_MEDICINE_ADVISOR -> AiMedicineAdvisorScreen(viewModel = viewModel)
        AppScreen.ULTRA_HEALTH_HUB -> UltraHealthHubScreen(viewModel = viewModel)
        AppScreen.OFFLINE_CALCULATORS -> OfflineCalculatorsScreen(viewModel = viewModel)
        AppScreen.AUTH_LOGIN -> AuthScreen(
            viewModel = viewModel,
            onAuthSuccess = { viewModel.setScreen(AppScreen.TRIAGE_CHAT) }
        )
    }
}

