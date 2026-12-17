package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.LanguageSelector
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.SafeMint
import com.example.ui.theme.tr
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.MediAssistViewModel
import com.example.utils.ActivityLevel
import com.example.utils.WellnessCalculatorEngine
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun OfflineCalculatorsScreen(
    viewModel: MediAssistViewModel,
    modifier: Modifier = Modifier
) {
    val profile by viewModel.userProfile.collectAsState()
    val sleepLogs by viewModel.sleepWellnessLogs.collectAsState()
    val selectedLanguage by viewModel.selectedLanguage.collectAsState()

    BackHandler {
        viewModel.setScreen(AppScreen.TRIAGE_CHAT)
    }

    val latestWeight = sleepLogs.firstOrNull { it.weightKg > 0.0 }?.weightKg ?: 65.0
    val latestHeight = sleepLogs.firstOrNull { it.heightCm > 0.0 }?.heightCm ?: 170.0

    var weightText by remember(latestWeight) { mutableStateOf(latestWeight.toInt().toString()) }
    var heightText by remember(latestHeight) { mutableStateOf(latestHeight.toInt().toString()) }
    var ageText by remember(profile?.age) { mutableStateOf((profile?.age ?: 28).toString()) }
    var isMale by remember(profile?.gender) {
        mutableStateOf(!(profile?.gender?.contains("Female", ignoreCase = true) ?: false))
    }
    var activityLevel by remember { mutableStateOf(ActivityLevel.MODERATE) }
    var sbpText by remember { mutableStateOf("120") }
    var dbpText by remember { mutableStateOf("80") }

    val weightKg = weightText.toDoubleOrNull()?.coerceIn(15.0, 280.0) ?: 65.0
    val heightCm = heightText.toDoubleOrNull()?.coerceIn(80.0, 240.0) ?: 170.0
    val ageYears = ageText.toIntOrNull()?.coerceIn(5, 110) ?: 28
    val sbp = sbpText.toIntOrNull()?.coerceIn(50, 260) ?: 120
    val dbp = dbpText.toIntOrNull()?.coerceIn(30, 160) ?: 80

    val bmiResult = remember(weightKg, heightCm) {
        WellnessCalculatorEngine.calculateBmi(weightKg, heightCm)
    }
    val metabolicResult = remember(weightKg, heightCm, ageYears, isMale, activityLevel) {
        WellnessCalculatorEngine.calculateMetabolicAndHeart(
            weightKg = weightKg,
            heightCm = heightCm,
            ageYears = ageYears,
            isMale = isMale,
            activityLevel = activityLevel
        )
    }
    val mapMmHg = remember(sbp, dbp) {
        ((sbp + (2.0 * dbp)) / 3.0).roundToInt()
    }
    val hydrationTargetMl = remember(weightKg, activityLevel) {
        val base = (weightKg * 35.0).roundToInt()
        val extra = when (activityLevel) {
            ActivityLevel.ACTIVE -> 500
            ActivityLevel.MODERATE -> 250
            else -> 0
        }
        (base + extra).coerceIn(1500, 4500)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Calculate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = tr(
                                    "Offline Health Calculators",
                                    "ઓફલાઇન હેલ્થ કેલ્ક્યુલેટર",
                                    "ऑफ़लाइन हेल्थ कैलकुलेटर"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = tr(
                                    "Works 100% Offline • Instant Clinical Tools",
                                    "૧૦૦% ઓફલાઇન કામ કરે છે • ત્વરિત ગણતરી",
                                    "100% ऑफ़लाइन काम करता है • त्वरित गणना"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = { viewModel.setScreen(AppScreen.TRIAGE_CHAT) },
                        modifier = Modifier.testTag("calc_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = tr("Back", "પાછા જાઓ", "वापस जाएं")
                        )
                    }
                },
                actions = {
                    LanguageSelector(viewModel = viewModel, showRefreshButton = false)
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Live Body Parameters Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.36f)
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("calc_inputs_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = tr(
                                "Body Parameters (Updates All Calculators Live)",
                                "તમારી વિગતો (બધા કેલ્ક્યુલેટર તરત અપડેટ થશે)",
                                "शरीर के मापदंड (सभी कैलकुलेटर तुरंत अपडेट होंगे)"
                            ),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = weightText,
                                onValueChange = { weightText = it.filter { c -> c.isDigit() || c == '.' }.take(5) },
                                label = { Text(tr("Weight (kg)", "વજન (kg)", "वजन (kg)")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("calc_weight_input")
                            )
                            OutlinedTextField(
                                value = heightText,
                                onValueChange = { heightText = it.filter { c -> c.isDigit() || c == '.' }.take(5) },
                                label = { Text(tr("Height (cm)", "ઊંચાઈ (cm)", "ऊँचाई (cm)")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("calc_height_input")
                            )
                            OutlinedTextField(
                                value = ageText,
                                onValueChange = { ageText = it.filter { c -> c.isDigit() }.take(3) },
                                label = { Text(tr("Age", "ઉંમર", "आयु")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(0.8f).testTag("calc_age_input")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilterChip(
                                selected = isMale,
                                onClick = { isMale = true },
                                label = { Text(tr("Male", "પુરુષ", "पुरुष")) },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("calc_gender_male_chip")
                            )
                            FilterChip(
                                selected = !isMale,
                                onClick = { isMale = false },
                                label = { Text(tr("Female", "સ્ત્રી", "महिला")) },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("calc_gender_female_chip")
                            )
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            ActivityLevel.entries.forEach { level ->
                                val label = when {
                                    selectedLanguage.equals("Gujarati", ignoreCase = true) -> level.labelGu
                                    selectedLanguage.equals("Hindi", ignoreCase = true) -> level.labelHi
                                    else -> level.labelEn
                                }
                                FilterChip(
                                    selected = activityLevel == level,
                                    onClick = { activityLevel = level },
                                    label = { Text(label, fontSize = 11.sp) },
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("calc_activity_${level.name}")
                                )
                            }
                        }
                    }
                }
            }

            // 2. BMI (WHO + Asian-Indian Clinical Cutoffs) & Ideal Weight
            item {
                val bmiColor = when {
                    bmiResult.bmi < 18.5 -> MaterialTheme.colorScheme.tertiary
                    bmiResult.bmi < 23.0 -> SafeMint
                    bmiResult.bmi < 25.0 -> PrimaryTeal
                    else -> EmergencyRed
                }
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth().testTag("calc_bmi_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = PrimaryTeal)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = tr(
                                    "BMI & Ideal Body Weight (WHO + Indian)",
                                    "BMI અને આદર્શ વજન (WHO + ભારતીય માપદંડ)",
                                    "BMI और आदर्श वजन (WHO + भारतीय मानक)"
                                ),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "${bmiResult.bmi}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = bmiColor
                                )
                                Text(
                                    text = "WHO: ${bmiResult.whoCategory}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = bmiColor.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = "India: ${bmiResult.asianIndianCategory}",
                                    color = bmiColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        HorizontalDivider()
                        Text(
                            text = tr(
                                "Healthy Weight Range: ${bmiResult.healthyWeightMinKg} – ${bmiResult.healthyWeightMaxKg} kg • Devine Ideal Weight: ${metabolicResult.idealBodyWeightKg} kg",
                                "તંદુરસ્ત વજન રેન્જ: ${bmiResult.healthyWeightMinKg} – ${bmiResult.healthyWeightMaxKg} kg • આદર્શ વજન: ${metabolicResult.idealBodyWeightKg} kg",
                                "स्वस्थ वजन सीमा: ${bmiResult.healthyWeightMinKg} – ${bmiResult.healthyWeightMaxKg} kg • आदर्श वजन: ${metabolicResult.idealBodyWeightKg} kg"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 3. BMR, TDEE, Calorie & Hydration Target Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth().testTag("calc_bmr_hydration_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.WaterDrop, contentDescription = null, tint = PrimaryTeal)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = tr(
                                    "Metabolism (BMR/TDEE) & Daily Water Goal",
                                    "કેલરી (BMR/TDEE) અને દૈનિક પાણીનું લક્ષ્ય",
                                    "मेटाबॉलिज्म (BMR/TDEE) और दैनिक पानी लक्ष्य"
                                ),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CalcMetricPill(
                                label = "BMR",
                                value = "${metabolicResult.bmrKcal} kcal",
                                modifier = Modifier.weight(1f)
                            )
                            CalcMetricPill(
                                label = tr("Daily TDEE", "રોજિંદી જરૂર", "दैनिक TDEE"),
                                value = "${metabolicResult.tdeeKcal} kcal",
                                modifier = Modifier.weight(1f)
                            )
                            CalcMetricPill(
                                label = tr("Fat Loss", "વજન ઘટાડો", "वजन घटाना"),
                                value = "${metabolicResult.weightLossTargetKcal} kcal",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = tr(
                                    "💧 Recommended Hydration Target: $hydrationTargetMl ml (${(hydrationTargetMl / 250)} glasses/day)",
                                    "💧 ભલામણ કરેલ પાણીનો જથ્થો: $hydrationTargetMl ml (દિવસમાં ~${(hydrationTargetMl / 250)} ગ્લાસ)",
                                    "💧 अनुशंसित पानी लक्ष्य: $hydrationTargetMl ml (~${(hydrationTargetMl / 250)} गिलास प्रतिदिन)"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }

            // 4. Target Heart Rate Zones + Mean Arterial Pressure (MAP)
            item {
                val mapStatus = when {
                    mapMmHg < 65 -> tr("Low (Check perfusion)", "ઓછું (ચક્કરની તપાસ)", "कम (चक्कर की जांच)")
                    mapMmHg <= 100 -> tr("Normal (65–100 mmHg)", "સામાન્ય (65–100 mmHg)", "सामान्य (65–100 mmHg)")
                    else -> tr("Elevated — Consult Doctor", "વધારે — ડૉક્ટરની સલાહ", "उच्च — डॉक्टर से मिलें")
                }
                val mapColor = if (mapMmHg in 65..100) SafeMint else EmergencyRed

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth().testTag("calc_heart_map_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Favorite, contentDescription = null, tint = EmergencyRed)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = tr(
                                    "Heart Rate Training Zones & Mean Arterial Pressure",
                                    "હાર્ટ રેટ ઝોન અને બ્લડ પ્રેશર (MAP)",
                                    "हार्ट रेट ज़ोन और ब्लड प्रेशर (MAP)"
                                ),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = tr(
                                "Max HR: ${metabolicResult.maxHeartRateBpm} bpm • Fat Burn: ${metabolicResult.fatBurnZoneBpm.first}-${metabolicResult.fatBurnZoneBpm.last} • Cardio: ${metabolicResult.aerobicZoneBpm.first}-${metabolicResult.aerobicZoneBpm.last} • Peak: ${metabolicResult.peakZoneBpm.first}-${metabolicResult.peakZoneBpm.last} bpm",
                                "મહત્તમ HR: ${metabolicResult.maxHeartRateBpm} bpm • ફેટ બર્ન: ${metabolicResult.fatBurnZoneBpm.first}-${metabolicResult.fatBurnZoneBpm.last} • કાર્ડિયો: ${metabolicResult.aerobicZoneBpm.first}-${metabolicResult.aerobicZoneBpm.last}",
                                "अधिकतम HR: ${metabolicResult.maxHeartRateBpm} bpm • फैट बर्न: ${metabolicResult.fatBurnZoneBpm.first}-${metabolicResult.fatBurnZoneBpm.last} • कार्डियो: ${metabolicResult.aerobicZoneBpm.first}-${metabolicResult.aerobicZoneBpm.last}"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        HorizontalDivider()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = sbpText,
                                onValueChange = { sbpText = it.filter { c -> c.isDigit() }.take(3) },
                                label = { Text("SBP (mmHg)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("calc_bp_sbp_input")
                            )
                            OutlinedTextField(
                                value = dbpText,
                                onValueChange = { dbpText = it.filter { c -> c.isDigit() }.take(3) },
                                label = { Text("DBP (mmHg)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("calc_bp_dbp_input")
                            )
                            Column(
                                modifier = Modifier.weight(1.1f),
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = "MAP: $mapMmHg mmHg",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = mapColor
                                )
                                Text(
                                    text = mapStatus,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = mapColor
                                )
                            }
                        }
                    }
                }
            }

            // 5. Offline Clinical Lab & Vitals Reference Ranges
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth().testTag("calc_lab_ranges_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Science, contentDescription = null, tint = PrimaryTeal)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = tr(
                                    "Offline Normal Clinical & Lab Reference Ranges",
                                    "ઓફલાઇન નોર્મલ લેબ રિપોર્ટ રેન્જ ગાઇડ",
                                    "ऑफ़लाइन सामान्य लैब रिपोर्ट रेंज गाइड"
                                ),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        val ranges = listOf(
                            Triple("Blood Pressure", "< 120 / 80 mmHg", "Elevated >= 130/80 • Crisis >= 180/120"),
                            Triple("Fasting Blood Glucose", "70 – 99 mg/dL", "Prediabetes 100–125 • Diabetes >= 126"),
                            Triple("Post-Meal (PPBS 2hr)", "< 140 mg/dL", "Diabetes >= 200 mg/dL"),
                            Triple("HbA1c", "< 5.7%", "Prediabetes 5.7–6.4% • Diabetes >= 6.5%"),
                            Triple("Hemoglobin (Hb)", "M: 13.5–17.5 • F: 12.0–15.5 g/dL", "Low < 11.5 indicates Anemia"),
                            Triple("SpO2 Oxygen Saturation", "95% – 100%", "Seek urgent care if <= 92%"),
                            Triple("Resting Heart Rate", "60 – 100 bpm", "Athletes 45–60 • Urgent if > 130 at rest"),
                            Triple("Total Cholesterol / LDL", "TC < 200 • LDL < 100 mg/dL", "Triglycerides < 150 mg/dL"),
                            Triple("Serum Creatinine / eGFR", "Cr 0.6–1.3 mg/dL • eGFR >= 90", "Consult physician if eGFR < 60"),
                            Triple("Body Temperature", "97.0–99.0°F (36.1–37.2°C)", "Fever >= 100.4°F (38.0°C)")
                        )

                        ranges.forEachIndexed { idx, (name, normal, note) ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MonitorHeart,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp).padding(top = 2.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "$name: $normal",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = note,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (idx < ranges.lastIndex) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalcMetricPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
