package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.FolderShared
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwitchAccount
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.SafeMint
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.tr
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.ClinicalAiTab
import com.example.ui.viewmodel.MediAssistViewModel
import com.example.ui.viewmodel.UltraHealthTab
import com.example.utils.ApkShareHelper
import com.example.utils.AppUpgradeDownloadHelper
import com.example.utils.PmjayPortalHelper
import com.example.utils.ReleasePackageFormat
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AppMenuHubSheet(
    viewModel: MediAssistViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val authSession by viewModel.authSession.collectAsState()
    val selectedLanguage by viewModel.selectedLanguage.collectAsState()
    val themeMode by viewModel.themeMode.collectAsState()
    val devAppConfig by viewModel.devAppConfig.collectAsState()

    BackHandler {
        onDismiss()
    }

    val navigateScreen: (AppScreen) -> Unit = { screen ->
        onDismiss()
        viewModel.setScreen(screen)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = Modifier.testTag("app_menu_hub_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header Card with User Info, Language & Theme Switcher
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Apps,
                                    contentDescription = tr("App Menu", "એપ મેનુ", "ऐप मेनू"),
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr(
                                    "Health Care AI • Full App Menu",
                                    "Health Care AI • સંપૂર્ણ એપ મેનુ",
                                    "Health Care AI • संपूर्ण ऐप मेनू"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${authSession.displayName.ifBlank { authSession.username }} • v${BuildConfig.VERSION_NAME}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("app_menu_close_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = tr("Close Menu", "મેનુ બંધ કરો", "मेनू बंद करें")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        LanguageSelector(viewModel = viewModel, showRefreshButton = false)
                        val (themeIcon, themeLabel) = when (themeMode) {
                            ThemeMode.DARK -> Icons.Default.DarkMode to tr("Dark", "ડાર્ક", "डार्क")
                            ThemeMode.LIGHT -> Icons.Default.LightMode to tr("Light", "લાઇટ", "लाइट")
                            ThemeMode.SYSTEM -> Icons.Default.BrightnessAuto to tr("Auto", "ઓટો", "ऑटो")
                        }
                        OutlinedButton(
                            onClick = { viewModel.toggleThemeMode() },
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("app_menu_theme_btn")
                        ) {
                            Icon(themeIcon, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(themeLabel, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // 1. Command Hubs
            MenuSectionHeader(
                title = tr(
                    "Command Centers & Hubs",
                    "કમાન્ડ સેન્ટર્સ અને હબ",
                    "कमांड सेंटर और हब"
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (devAppConfig.ultraHubFeatureEnabled) {
                    AppMenuHighlightTile(
                        title = tr("Ultra Health Hub", "અલ્ટ્રા હેલ્થ હબ", "अल्ट्रा हेल्थ हब"),
                        subtitle = tr("Score, Body Map, Coach", "સ્કોર, બોડી મેપ, કોચ", "स्कोर, बॉडी मैप, कोच"),
                        icon = Icons.Default.AutoAwesome,
                        accent = PrimaryTeal,
                        tag = "app_menu_ultra_hub",
                        onClick = {
                            onDismiss()
                            viewModel.openUltraHealthHub(UltraHealthTab.SCORE)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
                AppMenuHighlightTile(
                    title = tr("Smart Health Hub", "સ્માર્ટ હેલ્થ હબ", "स्मार्ट हेल्थ हब"),
                    subtitle = tr("Diet, Labs, Doctors", "ડાયેટ, લેબ, ડૉક્ટર્સ", "डाइट, लैब, डॉक्टर्स"),
                    icon = Icons.Default.Dashboard,
                    accent = SafeMint,
                    tag = "app_menu_smart_hub",
                    onClick = { navigateScreen(AppScreen.SMART_HUB) },
                    modifier = Modifier.weight(1f)
                )
            }

            // 2. Offline Clinical Tools (Works 100% Without Internet)
            MenuSectionHeader(
                title = tr(
                    "Offline Clinical Tools (Works Without Internet)",
                    "ઓફલાઇન ક્લિનિકલ ટૂલ્સ (ઇન્ટરનેટ વગર ચાલે છે)",
                    "ऑफ़लाइन क्लिनिकल टूल्स (बिना इंटरनेट चलता है)"
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AppMenuHighlightTile(
                    title = tr("Interactive Body Map", "ઇન્ટરેક્ટિવ બોડી મેપ", "इंटरैक्टिव बॉडी मैप"),
                    subtitle = tr("Tap body zones offline", "શરીરના ભાગ પર ટેપ કરો", "शरीर के हिस्से चुनें"),
                    icon = Icons.Default.AccessibilityNew,
                    accent = PrimaryTeal,
                    tag = "app_menu_body_map",
                    onClick = {
                        onDismiss()
                        viewModel.openUltraHealthHub(UltraHealthTab.BODY_MAP)
                    },
                    modifier = Modifier.weight(1f)
                )
                AppMenuHighlightTile(
                    title = tr("Health Calculators", "હેલ્થ કેલ્ક્યુલેટર્સ", "हेल्थ कैलकुलेटर"),
                    subtitle = tr("BMI, BMR, MAP, Lab Ref", "BMI, BMR, BP, લેબ રેન્જ", "BMI, BMR, BP, लैब रेंज"),
                    icon = Icons.Default.Calculate,
                    accent = SafeMint,
                    tag = "app_menu_offline_calculators",
                    onClick = { navigateScreen(AppScreen.OFFLINE_CALCULATORS) },
                    modifier = Modifier.weight(1f)
                )
            }

            // 3. AI Consultation & Clinical Intelligence
            MenuSectionHeader(
                title = tr(
                    "AI Doctors & Clinical Diagnostics",
                    "AI ડૉક્ટર્સ અને ક્લિનિકલ તપાસ",
                    "AI डॉक्टर्स और क्लिनिकल जांच"
                )
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                maxItemsInEachRow = 2
            ) {
                AppMenuGridChip(
                    label = tr("AI Symptom Chat", "AI લક્ષણ ચેટ", "AI लक्षण चैट"),
                    icon = Icons.Default.HealthAndSafety,
                    tag = "app_menu_triage_chat",
                    onClick = { navigateScreen(AppScreen.TRIAGE_CHAT) },
                    modifier = Modifier.weight(1f, fill = true)
                )
                if (devAppConfig.videoCallFeatureEnabled) {
                    AppMenuGridChip(
                        label = tr("AI Video Call", "AI વિડિયો કૉલ", "AI वीडियो कॉल"),
                        icon = Icons.Default.VideoCall,
                        tag = "app_menu_video_call",
                        onClick = { navigateScreen(AppScreen.AI_VIDEO_CALL) },
                        modifier = Modifier.weight(1f, fill = true)
                    )
                }
                if (devAppConfig.reportScannerFeatureEnabled) {
                    AppMenuGridChip(
                        label = tr("Report & Rx OCR", "રિપોર્ટ & Rx સ્કેન", "रिपोर्ट और पर्चा स्कैन"),
                        icon = Icons.Default.DocumentScanner,
                        tag = "app_menu_report_scanner",
                        onClick = { navigateScreen(AppScreen.REPORT_SCANNER) },
                        modifier = Modifier.weight(1f, fill = true)
                    )
                }
                if (devAppConfig.medicineAdvisorFeatureEnabled) {
                    AppMenuGridChip(
                        label = tr("AI Medicine Info", "AI દવા માહિતી", "AI दवा जानकारी"),
                        icon = Icons.Default.Medication,
                        tag = "app_menu_medicine_advisor",
                        onClick = { navigateScreen(AppScreen.AI_MEDICINE_ADVISOR) },
                        modifier = Modifier.weight(1f, fill = true)
                    )
                }
                AppMenuGridChip(
                    label = tr("Treatment Plan AI", "સારવાર યોજના AI", "उपचार योजना AI"),
                    icon = Icons.Default.Biotech,
                    tag = "app_menu_treatment_ai",
                    onClick = {
                        onDismiss()
                        viewModel.openClinicalAiSuite(ClinicalAiTab.TREATMENT_PLAN)
                    },
                    modifier = Modifier.weight(1f, fill = true)
                )
                AppMenuGridChip(
                    label = tr("Predictive Risk", "જોખમ આગાહી", "जोखिम अनुमान"),
                    icon = Icons.AutoMirrored.Filled.TrendingUp,
                    tag = "app_menu_predictive_risk",
                    onClick = {
                        onDismiss()
                        viewModel.openClinicalAiSuite(ClinicalAiTab.PREDICTIVE_ANALYTICS)
                    },
                    modifier = Modifier.weight(1f, fill = true)
                )
                AppMenuGridChip(
                    label = tr("Clinical NLP Scribe", "ક્લિનિકલ NLP નોટ્સ", "क्लिनिकल NLP नोट्स"),
                    icon = Icons.Default.Description,
                    tag = "app_menu_clinical_scribe",
                    onClick = {
                        onDismiss()
                        viewModel.openClinicalAiSuite(ClinicalAiTab.CLINICAL_SCRIBE)
                    },
                    modifier = Modifier.weight(1f, fill = true)
                )
                AppMenuGridChip(
                    label = tr("Virtual Ward", "વર્ચ્યુઅલ વોર્ડ", "वर्चुअल वार्ड"),
                    icon = Icons.Default.Watch,
                    tag = "app_menu_virtual_ward",
                    onClick = {
                        onDismiss()
                        viewModel.openClinicalAiSuite(ClinicalAiTab.REMOTE_MONITORING)
                    },
                    modifier = Modifier.weight(1f, fill = true)
                )
                AppMenuGridChip(
                    label = tr("EHR Automation", "EHR ઓટોમેશન", "EHR ऑटोमेशन"),
                    icon = Icons.Default.FolderShared,
                    tag = "app_menu_ehr_auto",
                    onClick = {
                        onDismiss()
                        viewModel.openClinicalAiSuite(ClinicalAiTab.EHR_AUTOMATION)
                    },
                    modifier = Modifier.weight(1f, fill = true)
                )
                AppMenuGridChip(
                    label = tr("Mental Health AI", "માનસિક સ્વાસ્થ્ય", "मानसिक स्वास्थ्य"),
                    icon = Icons.Default.Psychology,
                    tag = "app_menu_mental_health",
                    onClick = {
                        onDismiss()
                        viewModel.openClinicalAiSuite(ClinicalAiTab.MENTAL_HEALTH)
                    },
                    modifier = Modifier.weight(1f, fill = true)
                )
                AppMenuGridChip(
                    label = tr("Drug Discovery", "દવા સંશોધન AI", "ड्रग रिसर्च AI"),
                    icon = Icons.Default.Science,
                    tag = "app_menu_drug_discovery",
                    onClick = {
                        onDismiss()
                        viewModel.openClinicalAiSuite(ClinicalAiTab.DRUG_DISCOVERY)
                    },
                    modifier = Modifier.weight(1f, fill = true)
                )
                AppMenuGridChip(
                    label = tr("Outbreak Prediction", "મહામારી એલર્ટ", "महामारी अलर्ट"),
                    icon = Icons.Default.Public,
                    tag = "app_menu_outbreak",
                    onClick = {
                        onDismiss()
                        viewModel.openClinicalAiSuite(ClinicalAiTab.EPIDEMIC_PREDICTION)
                    },
                    modifier = Modifier.weight(1f, fill = true)
                )
                AppMenuGridChip(
                    label = tr("Doctor Finder", "ડૉક્ટર બુકિંગ", "डॉक्टर बुकिंग"),
                    icon = Icons.Default.MedicalServices,
                    tag = "app_menu_doctor_finder",
                    onClick = {
                        onDismiss()
                        viewModel.openClinicalAiSuite(ClinicalAiTab.DOCTOR_FINDER)
                    },
                    modifier = Modifier.weight(1f, fill = true)
                )
            }

            // 4. Daily Health Trackers, Family & PM-JAY
            MenuSectionHeader(
                title = tr(
                    "Trackers, Family & Emergency Care",
                    "ટ્રેકર્સ, પરિવાર અને ઇમરજન્સી",
                    "ट्रैकर्स, परिवार और आपातकाल"
                )
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                maxItemsInEachRow = 2
            ) {
                AppMenuGridChip(
                    label = tr("Water Reminder", "વોટર રિમાઇન્ડર", "पानी रिमाइंडर"),
                    icon = Icons.Default.WaterDrop,
                    tag = "app_menu_water",
                    onClick = { navigateScreen(AppScreen.WATER_REMINDER) },
                    modifier = Modifier.weight(1f, fill = true)
                )
                AppMenuGridChip(
                    label = tr("Medicine Reminder", "દવા રિમાઇન્ડર", "दवा रिमाइंडर"),
                    icon = Icons.Default.Medication,
                    tag = "app_menu_medicine_reminder",
                    onClick = { navigateScreen(AppScreen.MEDICINE_REMINDER) },
                    modifier = Modifier.weight(1f, fill = true)
                )
                AppMenuGridChip(
                    label = tr("Step Counter", "સ્ટેપ કાઉન્ટર", "स्टेप काउंटर"),
                    icon = Icons.AutoMirrored.Filled.DirectionsRun,
                    tag = "app_menu_step_counter",
                    onClick = { navigateScreen(AppScreen.STEP_COUNTER) },
                    modifier = Modifier.weight(1f, fill = true)
                )
                AppMenuGridChip(
                    label = tr("Vitals Tracker", "વાઇટલ્સ ટ્રેકર", "वाइटल्स ट्रैकर"),
                    icon = Icons.Default.MonitorHeart,
                    tag = "app_menu_vitals",
                    onClick = { navigateScreen(AppScreen.VITALS_TRACKER) },
                    modifier = Modifier.weight(1f, fill = true)
                )
                AppMenuGridChip(
                    label = tr("Symptom Logger", "દૈનિક લક્ષણ નોંધ", "दैनिक लक्षण लॉग"),
                    icon = Icons.Default.Healing,
                    tag = "app_menu_symptom_logger",
                    onClick = { navigateScreen(AppScreen.DAILY_SYMPTOM_LOGGER) },
                    modifier = Modifier.weight(1f, fill = true)
                )
                AppMenuGridChip(
                    label = tr("Family Care", "પરિવાર સંભાળ", "परिवार देखभाल"),
                    icon = Icons.Default.FamilyRestroom,
                    tag = "app_menu_family_care",
                    onClick = { navigateScreen(AppScreen.FAMILY_CARE) },
                    modifier = Modifier.weight(1f, fill = true)
                )
                AppMenuGridChip(
                    label = tr("History & Reports", "ઇતિહાસ અને રિપોર્ટ", "इतिहास और रिपोर्ट"),
                    icon = Icons.Default.History,
                    tag = "app_menu_history",
                    onClick = { navigateScreen(AppScreen.HISTORY) },
                    modifier = Modifier.weight(1f, fill = true)
                )
                AppMenuGridChip(
                    label = tr("Emergency SOS Guide", "ઇમરજન્સી SOS", "आपातकालीन SOS"),
                    icon = Icons.Default.Emergency,
                    accent = EmergencyRed,
                    tag = "app_menu_emergency",
                    onClick = { navigateScreen(AppScreen.EMERGENCY_GUIDE) },
                    modifier = Modifier.weight(1f, fill = true)
                )
            }

            if (devAppConfig.pmjayFinderEnabled) {
                Button(
                    onClick = {
                        onDismiss()
                        PmjayPortalHelper.openNearPmjayHospitalSearch(
                            context = context,
                            urlOverride = devAppConfig.pmjayPortalUrlOverride
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 50.dp)
                        .testTag("app_menu_pmjay_btn")
                ) {
                    Icon(Icons.Default.LocalHospital, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("NEAR PMJAY HOSPITAL FIND", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }

            // 5. Direct Downloads (Health_Care_AI_v24 APK / AAB / EXE)
            MenuSectionHeader(
                title = tr(
                    "Direct App Downloads (Health_Care_AI_v${BuildConfig.VERSION_CODE})",
                    "સીધા એપ ડાઉનલોડ્સ (Health_Care_AI_v${BuildConfig.VERSION_CODE})",
                    "सीधे ऐप डाउनलोड (Health_Care_AI_v${BuildConfig.VERSION_CODE})"
                )
            )
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = tr(
                            "Download or share full Android (.apk / .aab) or Windows Desktop (.exe) installer packages.",
                            "સંપૂર્ણ Android (.apk / .aab) અથવા Windows Desktop (.exe) પેકેજ ડાઉનલોડ કે શેર કરો.",
                            "पूर्ण Android (.apk / .aab) या Windows Desktop (.exe) पैकेज डाउनलोड या शेयर करें।"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = {
                            AppUpgradeDownloadHelper.downloadReleasePackage(
                                context = context,
                                format = ReleasePackageFormat.APK,
                                fallbackUpgradeUrl = devAppConfig.upgradeDownloadUrl,
                                language = selectedLanguage
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("app_menu_download_apk_btn")
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            tr(
                                "Download ${ApkShareHelper.releaseApkFileName()}",
                                "${ApkShareHelper.releaseApkFileName()} ડાઉનલોડ કરો",
                                "${ApkShareHelper.releaseApkFileName()} डाउनलोड करें"
                            ),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                AppUpgradeDownloadHelper.downloadReleasePackage(
                                    context = context,
                                    format = ReleasePackageFormat.AAB,
                                    fallbackUpgradeUrl = devAppConfig.upgradeDownloadUrl,
                                    language = selectedLanguage
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("app_menu_download_aab_btn")
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(".aab", fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                AppUpgradeDownloadHelper.downloadReleasePackage(
                                    context = context,
                                    format = ReleasePackageFormat.EXE,
                                    fallbackUpgradeUrl = devAppConfig.upgradeDownloadUrl,
                                    language = selectedLanguage
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("app_menu_download_exe_btn")
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(".exe", fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    ApkShareHelper.shareInstalledApk(context, selectedLanguage)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("app_menu_share_apk_btn")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(tr("Share", "શેર", "शेयर"), fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                }
            }

            // 6. Account & App Info (Developer controls shown ONLY when Developer logged in)
            HorizontalDivider()
            MenuSectionHeader(
                title = tr(
                    "Profile & Account",
                    "પ્રોફાઇલ અને એકાઉન્ટ",
                    "प्रोफ़ाइल और खाता"
                )
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                maxItemsInEachRow = 2
            ) {
                AppMenuGridChip(
                    label = tr("Profile & QR ID", "પ્રોફાઇલ & QR ID", "प्रोफ़ाइल व QR ID"),
                    icon = Icons.Default.QrCode2,
                    tag = "app_menu_profile",
                    onClick = { navigateScreen(AppScreen.PROFILE) },
                    modifier = Modifier.weight(1f, fill = true)
                )
                AppMenuGridChip(
                    label = tr("App Info", "એપ માહિતી", "ऐप जानकारी"),
                    icon = Icons.Default.Info,
                    tag = "app_menu_app_info",
                    onClick = { navigateScreen(AppScreen.APP_INFO) },
                    modifier = Modifier.weight(1f, fill = true)
                )
                AppMenuGridChip(
                    label = tr("Switch Account", "એકાઉન્ટ બદલો", "खाता बदलें"),
                    icon = Icons.Default.SwitchAccount,
                    tag = "app_menu_switch_account",
                    onClick = { navigateScreen(AppScreen.AUTH_LOGIN) },
                    modifier = Modifier.weight(1f, fill = true)
                )
                AppMenuGridChip(
                    label = tr("Sign Out", "લોગ આઉટ", "साइन आउट"),
                    icon = Icons.AutoMirrored.Filled.Logout,
                    accent = EmergencyRed,
                    tag = "app_menu_sign_out",
                    onClick = {
                        onDismiss()
                        viewModel.logoutAccount()
                    },
                    modifier = Modifier.weight(1f, fill = true)
                )
            }

            if (authSession.isDeveloper) {
                MenuSectionHeader(
                    title = tr(
                        "Developer Administration",
                        "ડેવલપર એડમિનિસ્ટ્રેશન",
                        "डेवलपर प्रशासन"
                    )
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppMenuGridChip(
                        label = tr("Dev Console", "ડેવલપર કંસોલ", "डेवलपर कंसोल"),
                        icon = Icons.Default.AdminPanelSettings,
                        accent = PrimaryTeal,
                        tag = "app_menu_dev_console",
                        onClick = { navigateScreen(AppScreen.DEVELOPER_CONSOLE) },
                        modifier = Modifier.weight(1f)
                    )
                    AppMenuGridChip(
                        label = tr("Dev Logs", "ડેવલપર લોગ્સ", "डेवलपर लॉग्स"),
                        icon = Icons.Default.BugReport,
                        accent = PrimaryTeal,
                        tag = "app_menu_dev_logs",
                        onClick = { navigateScreen(AppScreen.DEVELOPER_LOGS) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun MenuSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
private fun AppMenuHighlightTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = accent.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier
            .defaultMinSize(minHeight = 72.dp)
            .testTag(tag)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accent,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AppMenuGridChip(
    label: String,
    icon: ImageVector,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Color = MaterialTheme.colorScheme.primary
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
