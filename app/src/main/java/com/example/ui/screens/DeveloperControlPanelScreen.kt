package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.PublicDoctorEntity
import com.example.ui.components.LanguageSelector
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.SafeMint
import com.example.ui.theme.tr
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.MediAssistViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeveloperControlPanelScreen(
    viewModel: MediAssistViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val authSession by viewModel.authSession.collectAsState()
    val allPublicDoctors by viewModel.allPublicDoctors.collectAsState()
    val devAppConfig by viewModel.devAppConfig.collectAsState()
    val userPresenceList by viewModel.developerUserPresenceList.collectAsState()
    val cloudPresenceSyncState by viewModel.cloudPresenceSyncState.collectAsState()
    val lastCloudPresenceSyncAt by viewModel.lastCloudPresenceSyncAt.collectAsState()
    val devUpgradeStatus by viewModel.devUpgradeStatus.collectAsState()
    val selectedLanguage by viewModel.selectedLanguage.collectAsState()
    val devScope = rememberCoroutineScope()

    var selectedTab by remember { mutableIntStateOf(1) } // Open directly on Publish Upgrade for fast workflow

    DisposableEffect(Unit) {
        viewModel.startLiveDeveloperPresenceObserver()
        onDispose {
            viewModel.stopLiveDeveloperPresenceObserver()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.refreshDeveloperCloudConsole()
    }

    LaunchedEffect(devUpgradeStatus) {
        if (!devUpgradeStatus.isNullOrBlank()) {
            Toast.makeText(context, devUpgradeStatus, Toast.LENGTH_SHORT).show()
            viewModel.clearDevUpgradeStatus()
        }
    }

    // Doctor form state
    var editingDoctorId by remember { mutableStateOf(0L) }
    var editingCloudId by remember { mutableStateOf("") }
    var doctorName by remember { mutableStateOf("") }
    var doctorSpecialty by remember { mutableStateOf("General Physician") }
    var doctorClinic by remember { mutableStateOf("") }
    var doctorMobile by remember { mutableStateOf("") }
    var doctorFee by remember { mutableStateOf("₹300") }

    // Public Upgrade Publisher state synced with persisted config
    var upgradeVersion by remember(devAppConfig.configVersion) {
        mutableStateOf(
            devAppConfig.upgradeTargetVersion.ifBlank { "${com.example.BuildConfig.VERSION_NAME}.1" }
        )
    }
    var upgradeTitle by remember(devAppConfig.configVersion) {
        mutableStateOf(
            devAppConfig.upgradeTitle.ifBlank { "Health Care AI New Upgrade" }
        )
    }
    var upgradeMessage by remember(devAppConfig.configVersion) {
        mutableStateOf(
            devAppConfig.upgradeMessage.ifBlank {
                "New features, 21 languages, faster AI triage & improvements are ready. Tap Download Upgrade to install the latest version."
            }
        )
    }
    var upgradeDownloadUrl by remember(devAppConfig.configVersion) {
        mutableStateOf(devAppConfig.upgradeDownloadUrl)
    }
    var upgradeMandatory by remember(devAppConfig.configVersion) {
        mutableStateOf(devAppConfig.upgradeMandatory)
    }
    val savedReleaseLinks = remember(devAppConfig.configVersion) {
        com.example.utils.AppUpgradeDownloadHelper.loadReleaseLinks(context)
    }
    var apkReleaseUrl by remember(devAppConfig.configVersion) {
        mutableStateOf(savedReleaseLinks.apkDownloadUrl)
    }
    var aabReleaseUrl by remember(devAppConfig.configVersion) {
        mutableStateOf(savedReleaseLinks.aabDownloadUrl)
    }
    var exeReleaseUrl by remember(devAppConfig.configVersion) {
        mutableStateOf(savedReleaseLinks.exeDownloadUrl)
    }

    // App Controls state synced with persisted config
    var bannerNotice by remember(devAppConfig.configVersion) { mutableStateOf(devAppConfig.appBannerNotice) }
    var emergencyHelpline by remember(devAppConfig.configVersion) { mutableStateOf(devAppConfig.emergencyHelplineOverride) }
    var supportPhone by remember(devAppConfig.configVersion) { mutableStateOf(devAppConfig.supportContactPhone) }
    var publicDocsEnabled by remember(devAppConfig.configVersion) { mutableStateOf(devAppConfig.publicDoctorConsultEnabled) }
    var videoCallEnabled by remember(devAppConfig.configVersion) { mutableStateOf(devAppConfig.videoCallFeatureEnabled) }
    var medicineAdvisorEnabled by remember(devAppConfig.configVersion) { mutableStateOf(devAppConfig.medicineAdvisorFeatureEnabled) }
    var ultraHubEnabled by remember(devAppConfig.configVersion) { mutableStateOf(devAppConfig.ultraHubFeatureEnabled) }
    var pmjayFinderEnabled by remember(devAppConfig.configVersion) { mutableStateOf(devAppConfig.pmjayFinderEnabled) }
    var pmjayPortalUrl by remember(devAppConfig.configVersion) { mutableStateOf(devAppConfig.pmjayPortalUrlOverride) }
    var reportScannerEnabled by remember(devAppConfig.configVersion) { mutableStateOf(devAppConfig.reportScannerFeatureEnabled) }
    var splashDurationSec by remember(devAppConfig.configVersion) { mutableIntStateOf(devAppConfig.splashDurationSeconds.coerceIn(2, 10)) }
    var splashTopCredit by remember(devAppConfig.configVersion) { mutableStateOf(devAppConfig.splashTopCreditText) }
    var splashSchoolName by remember(devAppConfig.configVersion) { mutableStateOf(devAppConfig.splashSchoolNameText) }
    var maintenanceEnabled by remember(devAppConfig.configVersion) { mutableStateOf(devAppConfig.maintenanceModeEnabled) }
    var maintenanceMessage by remember(devAppConfig.configVersion) { mutableStateOf(devAppConfig.maintenanceMessage) }

    val timeFmt = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = tr(
                                    "Developer Control & Upgrades",
                                    "ડેવલપર કંટ્રોલ અને અપગ્રેડ",
                                    "डेवलपर कंट्रोल और अपग्रेड"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${authSession.username} • Config v${devAppConfig.configVersion}",
                                style = MaterialTheme.typography.labelSmall,
                                color = PrimaryTeal,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = { viewModel.setScreen(AppScreen.TRIAGE_CHAT) },
                        modifier = Modifier.testTag("dev_console_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = tr("Back", "પાછા", "वापस")
                        )
                    }
                },
                actions = {
                    LanguageSelector(viewModel = viewModel, showRefreshButton = false)
                    IconButton(
                        onClick = { viewModel.refreshDeveloperCloudConsole() },
                        modifier = Modifier.testTag("dev_console_refresh_btn")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = tr("Sync Cloud", "ક્લાઉડ સિંક", "क्लाउड सिंक"))
                    }
                    IconButton(
                        onClick = { viewModel.setScreen(AppScreen.DEVELOPER_LOGS) },
                        modifier = Modifier.testTag("dev_console_open_logs_btn")
                    ) {
                        Icon(Icons.Default.BugReport, contentDescription = tr("Developer Logs", "ડેવલપર લોગ્સ", "डेवलपर लॉग्स"))
                    }
                    IconButton(
                        onClick = { viewModel.logoutAccount() },
                        modifier = Modifier.testTag("dev_console_logout_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = tr("Sign Out", "સાઇન આઉટ", "साइन आउट"),
                            tint = EmergencyRed
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            PrimaryScrollableTabRow(
                selectedTabIndex = selectedTab,
                edgePadding = 8.dp
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Text(
                            tr("Public Doctors", "પબ્લિક ડૉક્ટર્સ", "पब्लिक डॉक्टर"),
                            maxLines = 1,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    icon = { Icon(Icons.Default.MedicalServices, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("dev_console_tab_doctors")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Text(
                            tr("Publish Upgrade", "અપગ્રેડ પબ્લિશ", "अपग्रेड पब्लिश"),
                            maxLines = 1,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    icon = { Icon(Icons.Default.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("dev_console_tab_upgrades")
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = {
                        Text(
                            tr("App Controls", "એપ કંટ્રોલ", "ऐप कंट्रोल"),
                            maxLines = 1,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    icon = { Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("dev_console_tab_controls")
                )
                Tab(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    text = {
                        Text(
                            tr("Users (${userPresenceList.size})", "યુઝર્સ (${userPresenceList.size})", "यूज़र्स (${userPresenceList.size})"),
                            maxLines = 1,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    icon = { Icon(Icons.Default.People, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("dev_console_tab_users")
                )
            }

            when (selectedTab) {
                // ---------------------------------------------------------
                // TAB 0: PUBLIC DOCTORS + MOBILE NUMBER & BOOKING
                // ---------------------------------------------------------
                0 -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = if (editingDoctorId == 0L) {
                                            tr(
                                                "Add Public Doctor (Mobile Number & Booking)",
                                                "નવા પબ્લિક ડૉક્ટર ઉમેરો (મોબાઇલ નંબર અને બુકિંગ)",
                                                "नए पब्लिक डॉक्टर जोड़ें (मोबाइल नंबर और बुकिंग)"
                                            )
                                        } else {
                                            tr("Edit Public Doctor", "પબ્લિક ડૉક્ટર સુધારો", "पब्लिक डॉक्टर संपादित करें")
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )

                                    OutlinedTextField(
                                        value = doctorName,
                                        onValueChange = { doctorName = it },
                                        label = { Text(tr("Doctor Full Name *", "ડૉક્ટરનું પૂરું નામ *", "डॉक्टर का पूरा नाम *")) },
                                        placeholder = { Text("Dr. K. Jadeja (MD)") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth().testTag("dev_doc_name_input")
                                    )

                                    OutlinedTextField(
                                        value = doctorSpecialty,
                                        onValueChange = { doctorSpecialty = it },
                                        label = { Text(tr("Specialty", "નિષ્ણાત વિભાગ", "विशेषज्ञता")) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth().testTag("dev_doc_specialty_input")
                                    )

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        listOf(
                                            "General Physician",
                                            "Cardiologist",
                                            "Neurologist",
                                            "Pediatrician",
                                            "Dermatologist",
                                            "Orthopedic"
                                        ).forEach { spec ->
                                            SuggestionChip(
                                                onClick = { doctorSpecialty = spec },
                                                label = { Text(spec, fontSize = 11.sp) }
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = doctorMobile,
                                            onValueChange = { doctorMobile = it },
                                            label = { Text(tr("Mobile No *", "મોબાઇલ નંબર *", "मोबाइल नंबर *")) },
                                            placeholder = { Text("9876543210") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                            singleLine = true,
                                            modifier = Modifier.weight(1.3f).testTag("dev_doc_mobile_input")
                                        )
                                        OutlinedTextField(
                                            value = doctorFee,
                                            onValueChange = { doctorFee = it },
                                            label = { Text(tr("Fee", "ફી", "शुल्क")) },
                                            singleLine = true,
                                            modifier = Modifier.weight(0.8f).testTag("dev_doc_fee_input")
                                        )
                                    }

                                    OutlinedTextField(
                                        value = doctorClinic,
                                        onValueChange = { doctorClinic = it },
                                        label = { Text(tr("Clinic / Hospital & City", "દવાખાનું / શહેર", "क्लिनिक / शहर")) },
                                        placeholder = { Text("Sayla Civil Care Clinic, Surendranagar") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth().testTag("dev_doc_clinic_input")
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (editingDoctorId != 0L) {
                                            OutlinedButton(
                                                onClick = {
                                                    editingDoctorId = 0L
                                                    editingCloudId = ""
                                                    doctorName = ""
                                                    doctorClinic = ""
                                                    doctorMobile = ""
                                                },
                                                modifier = Modifier.weight(1f).height(48.dp)
                                            ) {
                                                Text(tr("Cancel", "રદ", "रद्द"))
                                            }
                                        }
                                        Button(
                                            onClick = {
                                                val ok = viewModel.savePublicDoctor(
                                                    doctorId = editingDoctorId,
                                                    cloudId = editingCloudId,
                                                    doctorName = doctorName,
                                                    specialty = doctorSpecialty,
                                                    clinicOrCity = doctorClinic,
                                                    mobileNumber = doctorMobile,
                                                    consultationFee = doctorFee,
                                                    videoCallEnabled = false,
                                                    videoCallRoomUrl = "",
                                                    isPublicActive = true
                                                )
                                                if (ok) {
                                                    editingDoctorId = 0L
                                                    editingCloudId = ""
                                                    doctorName = ""
                                                    doctorClinic = ""
                                                    doctorMobile = ""
                                                }
                                            },
                                            modifier = Modifier.weight(1.6f).height(48.dp).testTag("dev_doc_save_btn")
                                        ) {
                                            Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                if (editingDoctorId == 0L) {
                                                    tr("Add Public Doctor", "પબ્લિક ડૉક્ટર ઉમેરો", "पब्लिक डॉक्टर जोड़ें")
                                                } else {
                                                    tr("Update Doctor", "સુધારો સેવ કરો", "अपडेट सहेजें")
                                                },
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Text(
                                text = tr(
                                    "Published Public Doctors (${allPublicDoctors.size})",
                                    "ઉમેરેલા પબ્લિક ડૉક્ટર્સ (${allPublicDoctors.size})",
                                    "जारी किए गए पब्लिक डॉक्टर (${allPublicDoctors.size})"
                                ),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (allPublicDoctors.isEmpty()) {
                            item {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = tr(
                                            "No custom public doctors added yet. Add a doctor above with their mobile number for direct calling & appointment booking.",
                                            "હજુ સુધી કોઈ પબ્લિક ડૉક્ટર ઉમેર્યા નથી. ઉપરથી નવા ડૉક્ટર અને તેમનો મોબાઇલ નંબર ઉમેરો.",
                                            "अभी कोई पब्लिक डॉक्टर नहीं जोड़ा गया है। ऊपर से डॉक्टर और मोबाइल नंबर जोड़ें।"
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            }
                        } else {
                            items(allPublicDoctors, key = { it.cloudId }) { doc ->
                                PublicDoctorAdminCard(
                                    doctor = doc,
                                    onToggleActive = { viewModel.togglePublicDoctorActive(doc) },
                                    onCall = {
                                        try {
                                            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${doc.mobileNumber}")))
                                        } catch (_: Exception) {}
                                    },
                                    onEdit = {
                                        editingDoctorId = doc.id
                                        editingCloudId = doc.cloudId
                                        doctorName = doc.doctorName
                                        doctorSpecialty = doc.specialty
                                        doctorClinic = doc.clinicOrCity
                                        doctorMobile = doc.mobileNumber
                                        doctorFee = doc.consultationFee
                                    },
                                    onDelete = { viewModel.deletePublicDoctor(doc) }
                                )
                            }
                        }
                    }
                }

                // ---------------------------------------------------------
                // TAB 1: PUBLIC APP UPGRADE PUBLISHER (PUSH TO ALL USERS)
                // ---------------------------------------------------------
                1 -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = tr(
                                                "Publish Public App Upgrade",
                                                "બધા યુઝર્સ માટે એપ અપગ્રેડ પબ્લિશ કરો",
                                                "सभी यूज़र्स के लिए ऐप अपग्रेड पब्लिश करें"
                                            ),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = if (devAppConfig.upgradePublished) SafeMint.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant
                                        ) {
                                            Text(
                                                text = if (devAppConfig.upgradePublished) {
                                                    "LIVE • v${devAppConfig.upgradeTargetVersion}"
                                                } else {
                                                    tr("Not Published", "પબ્લિશ નથી", "पब्लिश नहीं")
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (devAppConfig.upgradePublished) PrimaryTeal else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }

                                    Text(
                                        text = tr(
                                            "When you publish an upgrade here, every user immediately receives an App Upgrade popup & Home banner with a Download Upgrade button.",
                                            "જ્યારે તમે અહીંથી અપગ્રેડ પબ્લિશ કરશો, ત્યારે દરેક યુઝરના એપમાં તરત જ અપગ્રેડનો મેસેજ અને 'અપગ્રેડ ડાઉનલોડ કરો' બટન આવી જશે.",
                                            "जब आप यहाँ से अपग्रेड पब्लिश करेंगे, तो सभी यूज़र्स के ऐप में तुरंत अपग्रेड का संदेश और 'अपग्रेड डाउनलोड करें' विकल्प दिखेगा।"
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    OutlinedTextField(
                                        value = upgradeVersion,
                                        onValueChange = { upgradeVersion = it },
                                        label = { Text(tr("New Upgrade Version (e.g. 18.0)", "નવું અપગ્રેડ વર્ઝન (જેમ કે 18.0)", "नया अपग्रेड वर्ज़न (जैसे 18.0)")) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth().testTag("dev_upgrade_version_input")
                                    )

                                    OutlinedTextField(
                                        value = upgradeTitle,
                                        onValueChange = { upgradeTitle = it },
                                        label = { Text(tr("Upgrade Title", "અપગ્રેડ શીર્ષક", "अपग्रेड शीर्षक")) },
                                        placeholder = { Text("Health Care AI v18.0 Major Upgrade") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth().testTag("dev_upgrade_title_input")
                                    )

                                    OutlinedTextField(
                                        value = upgradeMessage,
                                        onValueChange = { upgradeMessage = it },
                                        label = { Text(tr("Upgrade Message / What's New *", "અપગ્રેડ મેસેજ / નવી સુવિધાઓ *", "अपग्रेड संदेश / नई सुविधाएं *")) },
                                        minLines = 3,
                                        maxLines = 5,
                                        modifier = Modifier.fillMaxWidth().testTag("dev_upgrade_message_input")
                                    )

                                    OutlinedTextField(
                                        value = upgradeDownloadUrl,
                                        onValueChange = { upgradeDownloadUrl = it },
                                        label = { Text(tr("Download Upgrade Link (APK / GitHub Releases URL)", "અપગ્રેડ ડાઉનલોડ લિંક (APK / GitHub URL)", "अपग्रेड डाउनलोड लिंक (APK / GitHub URL)")) },
                                        placeholder = { Text("https://github.com/your-org/healthcare-ai/releases/latest") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth().testTag("dev_upgrade_url_input")
                                    )

                                    OutlinedTextField(
                                        value = apkReleaseUrl,
                                        onValueChange = { apkReleaseUrl = it },
                                        label = { Text("Direct ${com.example.utils.ApkShareHelper.releaseApkFileName()} URL") },
                                        placeholder = { Text("https://.../Health_Care_AI_v${com.example.BuildConfig.VERSION_CODE}.apk") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth().testTag("dev_apk_release_url_input")
                                    )

                                    OutlinedTextField(
                                        value = aabReleaseUrl,
                                        onValueChange = { aabReleaseUrl = it },
                                        label = { Text("Direct ${com.example.utils.ApkShareHelper.releaseAabFileName()} URL") },
                                        placeholder = { Text("https://.../Health_Care_AI_v${com.example.BuildConfig.VERSION_CODE}.aab") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth().testTag("dev_aab_release_url_input")
                                    )

                                    OutlinedTextField(
                                        value = exeReleaseUrl,
                                        onValueChange = { exeReleaseUrl = it },
                                        label = { Text("Direct ${com.example.utils.ApkShareHelper.releaseExeFileName()} URL") },
                                        placeholder = { Text("https://.../Health_Care_AI_v${com.example.BuildConfig.VERSION_CODE}.exe") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth().testTag("dev_exe_release_url_input")
                                    )

                                    FeatureToggleRow(
                                        title = tr(
                                            "Mandatory Upgrade (Keep prompt until downloaded)",
                                            "ફરજિયાત અપગ્રેડ (ડાઉનલોડ સુધી મેસેજ બતાવો)",
                                            "अनिवार्य अपग्रेड (डाउनलोड तक संदेश दिखाएं)"
                                        ),
                                        checked = upgradeMandatory,
                                        onCheckedChange = { upgradeMandatory = it },
                                        tag = "dev_upgrade_mandatory_switch"
                                    )

                                    Button(
                                        onClick = {
                                            com.example.utils.AppUpgradeDownloadHelper.saveReleaseLinks(
                                                context = context,
                                                config = com.example.utils.ReleaseLinksConfig(
                                                    apkDownloadUrl = apkReleaseUrl,
                                                    aabDownloadUrl = aabReleaseUrl,
                                                    exeDownloadUrl = exeReleaseUrl
                                                )
                                            )
                                            viewModel.publishPublicAppUpgrade(
                                                targetVersion = upgradeVersion,
                                                title = upgradeTitle,
                                                message = upgradeMessage,
                                                downloadUrl = upgradeDownloadUrl,
                                                mandatory = upgradeMandatory
                                            )
                                        },
                                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("dev_publish_upgrade_btn")
                                    ) {
                                        Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            tr("Publish Public Upgrade", "બધા યુઝર્સ માટે અપગ્રેડ પબ્લિશ કરો", "सभी यूज़र्स के लिए अपग्रेड पब्लिश करें"),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    if (devAppConfig.upgradePublished) {
                                        OutlinedButton(
                                            onClick = { viewModel.clearPublishedAppUpgrade() },
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = EmergencyRed),
                                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("dev_unpublish_upgrade_btn")
                                        ) {
                                            Icon(Icons.Default.Cancel, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                tr("Turn Off Upgrade Notice", "અપગ્રેડ સૂચના બંધ કરો", "अपग्रेड सूचना बंद करें"),
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Live User Preview Card
                        item {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = tr(
                                            "Live Preview (What Every User Sees)",
                                            "લાઇવ પ્રિવ્યૂ (દરેક યુઝરને આવું દેખાશે)",
                                            "लाइव प्रीव्यू (हर यूज़र को ऐसा दिखेगा)"
                                        ),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.SystemUpdate,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${tr("App Upgrade Available", "નવું એપ અપગ્રેડ ઉપલબ્ધ છે", "नया ऐप अपग्रेड उपलब्ध है")} • v${upgradeVersion.ifBlank { com.example.BuildConfig.VERSION_NAME }}",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = upgradeTitle.ifBlank { "Health Care AI Upgrade" },
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                    Text(
                                        text = upgradeMessage.ifBlank { "..." },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Button(
                                        onClick = {
                                            com.example.utils.AppUpgradeDownloadHelper.openUpgradeDownload(
                                                context = context,
                                                rawUrl = upgradeDownloadUrl,
                                                language = selectedLanguage
                                            )
                                        },
                                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("dev_preview_download_upgrade_btn")
                                    ) {
                                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            tr("Download Upgrade", "અપગ્રેડ ડાઉનલોડ કરો", "अपग्रेड डाउनलोड करें"),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        // Share installed APK directly
                        item {
                            OutlinedButton(
                                onClick = {
                                    devScope.launch {
                                        com.example.utils.ApkShareHelper.shareInstalledApk(context, selectedLanguage)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("dev_share_apk_btn")
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    tr(
                                        "Share Upgraded ${com.example.utils.ApkShareHelper.releaseApkFileName()}",
                                        "અપગ્રેડેડ ${com.example.utils.ApkShareHelper.releaseApkFileName()} શેર કરો",
                                        "अपग्रेडेड ${com.example.utils.ApkShareHelper.releaseApkFileName()} शेयर करें"
                                    )
                                )
                            }
                        }
                    }
                }

                // ---------------------------------------------------------
                // TAB 2: EXPANDED LIVE APP CONTROLS (BRANDING, SPLASH, FEATURES, MAINTENANCE)
                // ---------------------------------------------------------
                2 -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Section 1: Announcements & Helplines
                        item {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = tr(
                                            "Public Announcement & Helplines",
                                            "પબ્લિક સૂચના અને હેલ્પલાઇન નંબર્સ",
                                            "पब्लिक सूचना और हेल्पलाइन नंबर"
                                        ),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )

                                    OutlinedTextField(
                                        value = bannerNotice,
                                        onValueChange = { bannerNotice = it },
                                        label = {
                                            Text(
                                                tr(
                                                    "Public Announcement Banner",
                                                    "દર્દીઓ માટે લાઇવ સૂચના બેનર",
                                                    "मरीजों के लिए लाइव सूचना बैनर"
                                                )
                                            )
                                        },
                                        placeholder = { Text("Free health camp open at Model School Sayla!") },
                                        modifier = Modifier.fillMaxWidth().testTag("dev_cfg_banner_input")
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = emergencyHelpline,
                                            onValueChange = { emergencyHelpline = it },
                                            label = { Text(tr("Emergency Helpline", "ઇમરજન્સી નંબર", "आपातकालीन नंबर")) },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                            singleLine = true,
                                            modifier = Modifier.weight(1f).testTag("dev_cfg_helpline_input")
                                        )
                                        OutlinedTextField(
                                            value = supportPhone,
                                            onValueChange = { supportPhone = it },
                                            label = { Text(tr("Support Phone", "સપોર્ટ ફોન", "सपोर्ट फ़ोन")) },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                            singleLine = true,
                                            modifier = Modifier.weight(1f).testTag("dev_cfg_support_phone_input")
                                        )
                                    }
                                }
                            }
                        }

                        // Section 2: Startup Splash & School Branding Controls
                        item {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = tr(
                                            "Startup Animation & Branding Controls",
                                            "શરૂઆતનું એનિમેશન અને બ્રાન્ડિંગ કંટ્રોલ",
                                            "स्टार्टअप एनीमेशन और ब्रांडिंग कंट्रोल"
                                        ),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )

                                    Text(
                                        text = tr(
                                            "Splash Animation Duration: ${splashDurationSec}s",
                                            "શરૂઆતના એનિમેશનનો સમય: ${splashDurationSec} સેકન્ડ",
                                            "स्टार्टअप एनीमेशन अवधि: ${splashDurationSec} सेकंड"
                                        ),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold
                                    )

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        listOf(3, 5, 7, 10).forEach { seconds ->
                                            FilterChip(
                                                selected = splashDurationSec == seconds,
                                                onClick = { splashDurationSec = seconds },
                                                label = { Text("${seconds}s", fontWeight = FontWeight.Bold) },
                                                modifier = Modifier.testTag("dev_cfg_splash_duration_$seconds")
                                            )
                                        }
                                    }

                                    OutlinedTextField(
                                        value = splashTopCredit,
                                        onValueChange = { splashTopCredit = it },
                                        label = { Text(tr("Splash Top Credit Text", "લોગો ઉપરનું ક્રેડિટ લખાણ", "लोगो के ऊपर क्रेडिट टेक्स्ट")) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth().testTag("dev_cfg_splash_credit_input")
                                    )

                                    OutlinedTextField(
                                        value = splashSchoolName,
                                        onValueChange = { splashSchoolName = it },
                                        label = { Text(tr("Splash School / Organization Name", "લોગો નીચે સ્કૂલ / સંસ્થાનું નામ", "लोगो के नीचे स्कूल / संस्था का नाम")) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth().testTag("dev_cfg_splash_school_input")
                                    )
                                }
                            }
                        }

                        // Section 3: Feature Toggles & PMJAY URL Override
                        item {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = tr(
                                            "Live App Features & Portal Controls",
                                            "લાઇવ એપ ફીચર્સ અને પોર્ટલ કંટ્રોલ",
                                            "लाइव ऐप फीचर्स और पोर्टल कंट्रोल"
                                        ),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )

                                    OutlinedTextField(
                                        value = pmjayPortalUrl,
                                        onValueChange = { pmjayPortalUrl = it },
                                        label = { Text(tr("PMJAY Hospital Portal URL", "PMJAY હોસ્પિટલ પોર્ટલ લિંક", "PMJAY अस्पताल पोर्टल URL")) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth().testTag("dev_cfg_pmjay_url_input")
                                    )

                                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                                    FeatureToggleRow(
                                        title = tr("Public Doctor Directory & Booking", "પબ્લિક ડૉક્ટર ડાયરેક્ટરી", "पब्लिक डॉक्टर डायरेक्टरी"),
                                        checked = publicDocsEnabled,
                                        onCheckedChange = { publicDocsEnabled = it },
                                        tag = "dev_cfg_public_docs_switch"
                                    )
                                    FeatureToggleRow(
                                        title = tr("Live AI Video Consultation", "લાઇવ AI વિડિયો કન્સલ્ટેશન", "लाइव AI वीडियो परामर्श"),
                                        checked = videoCallEnabled,
                                        onCheckedChange = { videoCallEnabled = it },
                                        tag = "dev_cfg_video_call_switch"
                                    )
                                    FeatureToggleRow(
                                        title = tr("AI Symptom & Medicine Advisor", "AI દવા અને ગંભીરતા સલાહકાર", "AI दवा और गंभीरता सलाहकार"),
                                        checked = medicineAdvisorEnabled,
                                        onCheckedChange = { medicineAdvisorEnabled = it },
                                        tag = "dev_cfg_med_advisor_switch"
                                    )
                                    FeatureToggleRow(
                                        title = tr("Ultra Health Command Center", "અલ્ટ્રા હેલ્થ કમાન્ડ સેન્ટર", "अल्ट्रा हेल्थ कमांड सेंटर"),
                                        checked = ultraHubEnabled,
                                        onCheckedChange = { ultraHubEnabled = it },
                                        tag = "dev_cfg_ultra_hub_switch"
                                    )
                                    FeatureToggleRow(
                                        title = tr("NEAR PMJAY HOSPITAL FIND Portal", "નજીકની PMJAY હોસ્પિટલ શોધો બટન", "नज़दीकी PMJAY अस्पताल खोजें बटन"),
                                        checked = pmjayFinderEnabled,
                                        onCheckedChange = { pmjayFinderEnabled = it },
                                        tag = "dev_cfg_pmjay_finder_switch"
                                    )
                                    FeatureToggleRow(
                                        title = tr("Medical Report & Rx Scanner", "મેડિકલ રિપોર્ટ અને Rx સ્કેનર", "मेडिकल रिपोर्ट और Rx स्कैनर"),
                                        checked = reportScannerEnabled,
                                        onCheckedChange = { reportScannerEnabled = it },
                                        tag = "dev_cfg_scanner_switch"
                                    )
                                }
                            }
                        }

                        // Section 4: Maintenance Notice Mode
                        item {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Warning,
                                            contentDescription = null,
                                            tint = EmergencyRed,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = tr(
                                                "Maintenance Notice Control",
                                                "મેન્ટેનન્સ સૂચના કંટ્રોલ",
                                                "मेंटेनेंस सूचना कंट्रोल"
                                            ),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = EmergencyRed
                                        )
                                    }
                                    FeatureToggleRow(
                                        title = tr("Show Maintenance Banner to All Users", "બધા યુઝર્સને મેન્ટેનન્સ સૂચના બતાવો", "सभी यूज़र्स को मेंटेनेंस बैनर दिखाएं"),
                                        checked = maintenanceEnabled,
                                        onCheckedChange = { maintenanceEnabled = it },
                                        tag = "dev_cfg_maintenance_switch"
                                    )
                                    if (maintenanceEnabled) {
                                        OutlinedTextField(
                                            value = maintenanceMessage,
                                            onValueChange = { maintenanceMessage = it },
                                            label = { Text(tr("Maintenance Message", "મેન્ટેનન્સ મેસેજ", "मेंटेनेंस संदेश")) },
                                            placeholder = { Text("Scheduled server upgrade in progress. Offline tools remain available.") },
                                            modifier = Modifier.fillMaxWidth().testTag("dev_cfg_maintenance_msg_input")
                                        )
                                    }
                                }
                            }
                        }

                        // Save & Publish Controls Button + Developer Logs
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = {
                                        viewModel.saveDeveloperAppConfig(
                                            appBannerNotice = bannerNotice,
                                            publicDoctorConsultEnabled = publicDocsEnabled,
                                            videoCallFeatureEnabled = videoCallEnabled,
                                            medicineAdvisorFeatureEnabled = medicineAdvisorEnabled,
                                            emergencyHelplineOverride = emergencyHelpline,
                                            ultraHubFeatureEnabled = ultraHubEnabled,
                                            pmjayFinderEnabled = pmjayFinderEnabled,
                                            pmjayPortalUrlOverride = pmjayPortalUrl,
                                            reportScannerFeatureEnabled = reportScannerEnabled,
                                            splashDurationSeconds = splashDurationSec,
                                            splashTopCreditText = splashTopCredit,
                                            splashSchoolNameText = splashSchoolName,
                                            maintenanceModeEnabled = maintenanceEnabled,
                                            maintenanceMessage = maintenanceMessage,
                                            supportContactPhone = supportPhone
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("dev_cfg_save_btn")
                                ) {
                                    Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        tr("Save & Publish App Controls", "બધા ફેરફારો સેવ અને પબ્લિશ કરો", "सभी बदलाव सेव और पब्लिश करें"),
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                OutlinedButton(
                                    onClick = { viewModel.setScreen(AppScreen.DEVELOPER_LOGS) },
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("dev_open_logs_btn")
                                ) {
                                    Icon(Icons.Default.BugReport, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(tr("Open System Developer Logs", "સિસ્ટમ ડેવલપર લોગ્સ ખોલો", "सिस्टम डेवलपर लॉग्स खोलें"))
                                }
                            }
                        }
                    }
                }

                // ---------------------------------------------------------
                // TAB 3: LIVE CROSS-DEVICE USER PRESENCE (PRIVACY-PROTECTED)
                // ---------------------------------------------------------
                else -> {
                    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
                    var presenceFilter by remember { mutableIntStateOf(0) } // 0 = All, 1 = Live Online, 2 = Other Devices

                    LaunchedEffect(selectedTab) {
                        while (true) {
                            nowMillis = System.currentTimeMillis()
                            delay(5_000L)
                        }
                    }

                    val liveOnlineCount = userPresenceList.count { it.isLiveOnline(nowMillis) }
                    val otherDeviceCount = userPresenceList.count { !it.isCurrentDevice }
                    val filteredPresenceList = when (presenceFilter) {
                        1 -> userPresenceList.filter { it.isLiveOnline(nowMillis) }
                        2 -> userPresenceList.filter { !it.isCurrentDevice }
                        else -> userPresenceList
                    }
                    val isCloudLive = cloudPresenceSyncState == "LIVE"
                    val isCloudError = cloudPresenceSyncState.startsWith("ERROR")

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = when {
                                        isCloudLive -> SafeMint.copy(alpha = 0.14f)
                                        isCloudError -> EmergencyRed.copy(alpha = 0.10f)
                                        else -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                                    }
                                ),
                                modifier = Modifier.fillMaxWidth().testTag("dev_live_presence_status_card")
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(
                                            imageVector = if (isCloudLive) Icons.Default.CloudDone else Icons.Default.Devices,
                                            contentDescription = null,
                                            tint = if (isCloudError) EmergencyRed else PrimaryTeal,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = when {
                                                    isCloudLive -> tr(
                                                        "LIVE CLOUD SYNC • All Devices",
                                                        "લાઇવ ક્લાઉડ સિંક • બધા ડિવાઇસ",
                                                        "लाइव क्लाउड सिंक • सभी डिवाइस"
                                                    )
                                                    isCloudError -> tr(
                                                        "Cloud Sync Issue (Retrying)",
                                                        "ક્લાઉડ સિંક સમસ્યા (ફરી પ્રયાસ કરો)",
                                                        "क्लाउड सिंक समस्या (पुनः प्रयास करें)"
                                                    )
                                                    else -> tr(
                                                        "Connecting to Live Cloud...",
                                                        "લાઇવ ક્લાઉડ સાથે જોડાઈ રહ્યું છે...",
                                                        "लाइव क्लाउड से कनेक्ट हो रहा है..."
                                                    )
                                                },
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isCloudError) EmergencyRed else MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = when {
                                                    isCloudError -> cloudPresenceSyncState
                                                    lastCloudPresenceSyncAt > 0L -> tr(
                                                        "Updated ${formatRelativeActiveTime(lastCloudPresenceSyncAt, nowMillis)} • Real-time cross-device stream",
                                                        "અપડેટ: ${formatRelativeActiveTime(lastCloudPresenceSyncAt, nowMillis)} • રીઅલ-ટાઇમ લાઇવ અપડેટ",
                                                        "अपडेट: ${formatRelativeActiveTime(lastCloudPresenceSyncAt, nowMillis)} • रियल-टाइम लाइव स्ट्रीम"
                                                    )
                                                    else -> tr(
                                                        "Shows live logins from every Android phone using Health Care AI.",
                                                        "આ એપ વાપરતા દરેક એન્ડ્રોઇડ ફોનના લાઇવ લોગિન અહીં તરત જ દેખાશે.",
                                                        "इस ऐप का उपयोग करने वाले हर एंड्रॉइड फोन के लाइव लॉगिन यहाँ तुरंत दिखेंगे।"
                                                    )
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(
                                            onClick = { viewModel.refreshDeveloperCloudConsole() },
                                            modifier = Modifier.size(48.dp).testTag("dev_presence_refresh_btn")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Refresh,
                                                contentDescription = tr("Refresh Live Users", "લાઇવ યુઝર્સ રિફ્રેશ કરો", "लाइव यूज़र्स रिफ्रेश करें"),
                                                tint = PrimaryTeal
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Text(
                                                    text = "${userPresenceList.size}",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    text = tr("Total", "કુલ", "कुल"),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Text(
                                                    text = "$liveOnlineCount",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = SafeMint
                                                )
                                                Text(
                                                    text = tr("Live Now", "લાઇવ ઓનલાઇન", "अभी लाइव"),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Text(
                                                    text = "$otherDeviceCount",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = MaterialTheme.colorScheme.tertiary
                                                )
                                                Text(
                                                    text = tr("Other Phones", "બીજા ડિવાઇસ", "अन्य डिवाइस"),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Security,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = tr(
                                                "Privacy-protected: shows only username, device model & online time. Passwords, chats & medical logs are never uploaded.",
                                                "સુરક્ષિત: માત્ર યુઝરનેમ, ફોનનું મોડેલ અને ઓનલાઇન સમય જ દેખાય છે. પાસવર્ડ કે આરોગ્ય ડેટા ક્યારેય અપલોડ થતો નથી.",
                                                "गोपनीयता-सुरक्षित: केवल यूज़रनेम, डिवाइस मॉडल और ऑनलाइन समय दिखता है। पासवर्ड या मेडिकल डेटा कभी अपलोड नहीं होता।"
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = presenceFilter == 0,
                                    onClick = { presenceFilter = 0 },
                                    label = {
                                        Text(
                                            tr(
                                                "All (${userPresenceList.size})",
                                                "બધા (${userPresenceList.size})",
                                                "सभी (${userPresenceList.size})"
                                            )
                                        )
                                    },
                                    modifier = Modifier.testTag("dev_presence_filter_all")
                                )
                                FilterChip(
                                    selected = presenceFilter == 1,
                                    onClick = { presenceFilter = 1 },
                                    label = {
                                        Text(
                                            tr(
                                                "Live Online ($liveOnlineCount)",
                                                "લાઇવ ઓનલાઇન ($liveOnlineCount)",
                                                "लाइव ऑनलाइन ($liveOnlineCount)"
                                            )
                                        )
                                    },
                                    modifier = Modifier.testTag("dev_presence_filter_online")
                                )
                                FilterChip(
                                    selected = presenceFilter == 2,
                                    onClick = { presenceFilter = 2 },
                                    label = {
                                        Text(
                                            tr(
                                                "Other Devices ($otherDeviceCount)",
                                                "બીજા ડિવાઇસ ($otherDeviceCount)",
                                                "अन्य डिवाइस ($otherDeviceCount)"
                                            )
                                        )
                                    },
                                    modifier = Modifier.testTag("dev_presence_filter_other")
                                )
                            }
                        }

                        if (filteredPresenceList.isEmpty()) {
                            item {
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = when (presenceFilter) {
                                            2 -> tr(
                                                "No other Android devices have signed in yet. Once any user logs in on another phone with internet, they will appear here live within seconds.",
                                                "હજુ સુધી બીજા કોઈ એન્ડ્રોઇડ ફોનમાંથી લોગિન થયું નથી. જેવું કોઈ યુઝર બીજા ફોનમાં ઇન્ટરનેટ સાથે લોગિન કરશે, તે અહીં તરત લાઇવ દેખાશે.",
                                                "अभी तक किसी अन्य एंड्रॉइड फोन से लॉगिन नहीं हुआ है। जैसे ही कोई यूज़र दूसरे फोन पर लॉगिन करेगा, वह यहाँ तुरंत लाइव दिखेगा।"
                                            )
                                            1 -> tr(
                                                "No users are currently active right now.",
                                                "હાલમાં કોઈ યુઝર લાઇવ ઓનલાઇન નથી.",
                                                "वर्तमान में कोई यूज़र लाइव ऑनलाइन नहीं है।"
                                            )
                                            else -> tr(
                                                "No signed-in users recorded yet.",
                                                "હજુ સુધી કોઈ યુઝર નોંધાયેલ નથી.",
                                                "अभी तक कोई उपयोगकर्ता दर्ज नहीं है।"
                                            )
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            }
                        } else {
                            items(filteredPresenceList, key = { it.uniqueKey }) { user ->
                                val isLive = user.isLiveOnline(nowMillis)
                                val deviceText = buildString {
                                    append(user.deviceName.ifBlank { "Android Device" })
                                    if (user.appVersion.isNotBlank()) {
                                        append(" • v")
                                        append(user.appVersion)
                                    }
                                }
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isLive && !user.isCurrentDevice) {
                                            PrimaryTeal.copy(alpha = 0.10f)
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                        }
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("dev_user_presence_${user.uniqueKey}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = if (isLive) SafeMint else MaterialTheme.colorScheme.outline,
                                            modifier = Modifier.size(12.dp)
                                        ) {}
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = "@${user.username}",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = if (user.isCurrentDevice) {
                                                        MaterialTheme.colorScheme.secondaryContainer
                                                    } else {
                                                        MaterialTheme.colorScheme.tertiaryContainer
                                                    }
                                                ) {
                                                    Text(
                                                        text = if (user.isCurrentDevice) {
                                                            tr("THIS DEVICE", "આ ડિવાઇસ", "यह डिवाइस")
                                                        } else {
                                                            tr("OTHER DEVICE", "બીજું ડિવાઇસ", "अन्य डिवाइस")
                                                        },
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (user.isCurrentDevice) {
                                                            MaterialTheme.colorScheme.onSecondaryContainer
                                                        } else {
                                                            MaterialTheme.colorScheme.onTertiaryContainer
                                                        },
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.PhoneAndroid,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Text(
                                                    text = deviceText,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Text(
                                                text = tr(
                                                    "Online Time: ${formatOnlineDuration(user.totalOnlineSeconds)} • ${user.authMethod}",
                                                    "ઓનલાઇન સમય: ${formatOnlineDuration(user.totalOnlineSeconds)} • ${user.authMethod}",
                                                    "ऑनलाइन समय: ${formatOnlineDuration(user.totalOnlineSeconds)} • ${user.authMethod}"
                                                ),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = tr(
                                                    "Active ${formatRelativeActiveTime(user.lastOnlineAt, nowMillis)} • ${timeFmt.format(Date(user.lastOnlineAt))}",
                                                    "સક્રિય: ${formatRelativeActiveTime(user.lastOnlineAt, nowMillis)} • ${timeFmt.format(Date(user.lastOnlineAt))}",
                                                    "सक्रिय: ${formatRelativeActiveTime(user.lastOnlineAt, nowMillis)} • ${timeFmt.format(Date(user.lastOnlineAt))}"
                                                ),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (isLive) {
                                                SafeMint.copy(alpha = 0.22f)
                                            } else {
                                                MaterialTheme.colorScheme.surfaceVariant
                                            }
                                        ) {
                                            Text(
                                                text = if (isLive) "LIVE NOW" else "OFFLINE",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isLive) SafeMint else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeatureToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag)
        )
    }
}

@Composable
private fun PublicDoctorAdminCard(
    doctor: PublicDoctorEntity,
    onToggleActive: () -> Unit,
    onCall: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth().testTag("dev_public_doc_card_${doctor.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(doctor.doctorName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(
                        "${doctor.specialty} • ${doctor.clinicOrCity}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "📞 ${doctor.mobileNumber} • ${doctor.consultationFee}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Switch(
                    checked = doctor.isPublicActive,
                    onCheckedChange = { onToggleActive() },
                    modifier = Modifier.testTag("dev_doc_toggle_${doctor.id}")
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedButton(
                    onClick = onCall,
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(tr("Call", "કૉલ", "कॉल"), fontSize = 12.sp)
                }
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(48.dp).testTag("dev_doc_edit_${doctor.id}")
                ) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit Doctor", tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(48.dp).testTag("dev_doc_delete_${doctor.id}")
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete Doctor", tint = EmergencyRed)
                }
            }
        }
    }
}

fun formatOnlineDuration(totalSeconds: Long): String {
    val safe = totalSeconds.coerceAtLeast(0L)
    val hrs = safe / 3600L
    val mins = (safe % 3600L) / 60L
    val secs = safe % 60L
    return when {
        hrs > 0 -> "${hrs}h ${mins}m"
        mins > 0 -> "${mins}m ${secs}s"
        else -> "${secs}s"
    }
}

fun formatRelativeActiveTime(lastOnlineAt: Long, nowMillis: Long = System.currentTimeMillis()): String {
    if (lastOnlineAt <= 0L) return "just now"
    val diffSec = ((nowMillis - lastOnlineAt) / 1000L).coerceAtLeast(0L)
    return when {
        diffSec < 10L -> "just now"
        diffSec < 60L -> "${diffSec}s ago"
        diffSec < 3600L -> "${diffSec / 60L}m ago"
        diffSec < 86400L -> "${diffSec / 3600L}h ago"
        else -> "${diffSec / 86400L}d ago"
    }
}
