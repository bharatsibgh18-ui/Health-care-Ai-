package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.local.DeveloperAppConfigEntity
import com.example.data.local.DeveloperUserPresenceSummary
import com.example.data.local.PublicDoctorEntity
import com.example.data.local.SymptomLogEntity
import com.example.data.local.UserProfileEntity
import com.example.utils.DevLogger
import com.google.firebase.Firebase
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

class FirebaseBackupRepository(private val context: Context) {

    private fun getFirestoreOrNull(): FirebaseFirestore? {
        return try {
            val databaseId = try {
                context.getString(R.string.firestore_database_id).trim()
            } catch (_: Throwable) {
                ""
            }
            if (databaseId.isNotBlank() && databaseId != "(default)") {
                FirebaseFirestore.getInstance(databaseId)
            } else {
                DevLogger.w("CloudSync", "firestore_database_id resource missing; cannot bind named database.")
                null
            }
        } catch (e: Throwable) {
            DevLogger.w("CloudSync", "Failed to initialize Firestore: ${e.message}")
            null
        }
    }

    /**
     * Backs up User Profile and all Room Symptom Logs to Firebase Firestore.
     */
    suspend fun backupHealthDataToFirestore(
        profile: UserProfileEntity?,
        symptomLogs: List<SymptomLogEntity>,
        stepRecords: List<com.example.data.local.StepRecordEntity> = emptyList()
    ): Result<Int> {
        return try {
            val firestore = getFirestoreOrNull()
                ?: return Result.failure(IllegalStateException("Cloud backup unavailable"))
            val deviceId = profile?.fullName?.replace(" ", "_")?.lowercase()?.ifBlank { "patient" } ?: "patient"
            val patientDocRef = firestore.collection("health_backups").document(deviceId)

            // 1. Sync UserProfileEntity
            if (profile != null) {
                val profileMap = hashMapOf(
                    "fullName" to profile.fullName,
                    "age" to profile.age,
                    "gender" to profile.gender,
                    "bloodGroup" to profile.bloodGroup,
                    "allergies" to profile.allergies,
                    "chronicConditions" to profile.chronicConditions,
                    "currentMedications" to profile.currentMedications,
                    "pastSurgeries" to profile.pastSurgeries,
                    "emergencyContactName" to profile.emergencyContactName,
                    "emergencyContactPhone" to profile.emergencyContactPhone,
                    "preferredLanguage" to profile.preferredLanguage,
                    "pmjayCardNumber" to profile.pmjayCardNumber,
                    "abhaCardNumber" to profile.abhaCardNumber,
                    "lastBackupTimestamp" to System.currentTimeMillis()
                )
                patientDocRef.set(profileMap).await()
            }

            // 2. Sync Symptom Logs in subcollection
            val symptomsCollection = patientDocRef.collection("symptom_logs")
            var count = 0
            for (log in symptomLogs) {
                val logMap = hashMapOf(
                    "id" to log.id,
                    "timestamp" to log.timestamp,
                    "symptomTitle" to log.symptomTitle,
                    "severity" to log.severity,
                    "bodyLocation" to log.bodyLocation,
                    "duration" to log.duration,
                    "notesOrTriggers" to log.notesOrTriggers,
                    "status" to log.status
                )
                symptomsCollection.document(log.id.toString()).set(logMap).await()
                count++
            }

            // 3. Sync Step Records in subcollection
            val stepsCollection = patientDocRef.collection("step_records")
            for (step in stepRecords) {
                val stepMap = hashMapOf(
                    "date" to step.date,
                    "steps" to step.steps,
                    "targetSteps" to step.targetSteps,
                    "caloriesBurned" to step.caloriesBurned,
                    "distanceMeters" to step.distanceMeters,
                    "activeMinutes" to step.activeMinutes,
                    "timestamp" to step.timestamp
                )
                stepsCollection.document(step.date).set(stepMap).await()
                count++
            }

            Result.success(count)
        } catch (e: Throwable) {
            Result.failure(e)
        }
    }

    suspend fun syncPublicDoctor(doctor: PublicDoctorEntity): Result<Unit> {
        return try {
            val firestore = getFirestoreOrNull()
                ?: return Result.failure(IllegalStateException("Cloud sync unavailable"))
            val map = hashMapOf(
                "cloudId" to doctor.cloudId,
                "doctorName" to doctor.doctorName,
                "specialty" to doctor.specialty,
                "clinicOrCity" to doctor.clinicOrCity,
                "mobileNumber" to doctor.mobileNumber,
                "consultationFee" to doctor.consultationFee,
                "videoCallEnabled" to doctor.videoCallEnabled,
                "videoCallRoomUrl" to doctor.videoCallRoomUrl,
                "isPublicActive" to doctor.isPublicActive,
                "addedByDeveloper" to doctor.addedByDeveloper,
                "updatedAt" to doctor.updatedAt
            )
            firestore.collection("public_doctors").document(doctor.cloudId).set(map).await()
            Result.success(Unit)
        } catch (e: Throwable) {
            Result.failure(e)
        }
    }

    suspend fun deletePublicDoctorFromCloud(cloudId: String): Result<Unit> {
        return try {
            val firestore = getFirestoreOrNull()
                ?: return Result.failure(IllegalStateException("Cloud sync unavailable"))
            firestore.collection("public_doctors").document(cloudId).delete().await()
            Result.success(Unit)
        } catch (e: Throwable) {
            Result.failure(e)
        }
    }

    suspend fun fetchPublicDoctorsFromCloud(): Result<List<PublicDoctorEntity>> {
        return try {
            val firestore = getFirestoreOrNull()
                ?: return Result.failure(IllegalStateException("Cloud sync unavailable"))
            val snapshot = firestore.collection("public_doctors").get().await()
            val list = snapshot.documents.mapNotNull { doc ->
                val name = doc.getString("doctorName") ?: return@mapNotNull null
                PublicDoctorEntity(
                    cloudId = doc.getString("cloudId") ?: doc.id,
                    doctorName = name,
                    specialty = doc.getString("specialty") ?: "General Physician",
                    clinicOrCity = doc.getString("clinicOrCity") ?: "Public Clinic",
                    mobileNumber = doc.getString("mobileNumber") ?: "",
                    consultationFee = doc.getString("consultationFee") ?: "₹300",
                    videoCallEnabled = false,
                    videoCallRoomUrl = "",
                    isPublicActive = doc.getBoolean("isPublicActive") ?: true,
                    addedByDeveloper = doc.getString("addedByDeveloper") ?: "SHAILESH",
                    updatedAt = doc.getLong("updatedAt") ?: System.currentTimeMillis()
                )
            }
            Result.success(list)
        } catch (e: Throwable) {
            Result.failure(e)
        }
    }

    private fun parseDevAppConfig(doc: DocumentSnapshot): DeveloperAppConfigEntity {
        val apkUrl = doc.getString("apkDownloadUrl") ?: ""
        val aabUrl = doc.getString("aabDownloadUrl") ?: ""
        val exeUrl = doc.getString("exeDownloadUrl") ?: ""
        if (apkUrl.isNotBlank() || aabUrl.isNotBlank() || exeUrl.isNotBlank()) {
            val current = com.example.utils.AppUpgradeDownloadHelper.loadReleaseLinks(context)
            com.example.utils.AppUpgradeDownloadHelper.saveReleaseLinks(
                context,
                com.example.utils.ReleaseLinksConfig(
                    apkDownloadUrl = apkUrl.ifBlank { current.apkDownloadUrl },
                    aabDownloadUrl = aabUrl.ifBlank { current.aabDownloadUrl },
                    exeDownloadUrl = exeUrl.ifBlank { current.exeDownloadUrl }
                )
            )
        }
        return DeveloperAppConfigEntity(
            id = 1,
            appBannerNotice = doc.getString("appBannerNotice") ?: "",
            publicDoctorConsultEnabled = doc.getBoolean("publicDoctorConsultEnabled") ?: true,
            videoCallFeatureEnabled = doc.getBoolean("videoCallFeatureEnabled") ?: true,
            medicineAdvisorFeatureEnabled = doc.getBoolean("medicineAdvisorFeatureEnabled") ?: true,
            emergencyHelplineOverride = doc.getString("emergencyHelplineOverride") ?: "112",
            configVersion = (doc.getLong("configVersion") ?: 1L).toInt(),
            updatedBy = doc.getString("updatedBy") ?: "SHAILESH",
            updatedAt = doc.getLong("updatedAt") ?: System.currentTimeMillis(),
            upgradePublished = doc.getBoolean("upgradePublished") ?: false,
            upgradeTargetVersion = doc.getString("upgradeTargetVersion") ?: "",
            upgradeTitle = doc.getString("upgradeTitle") ?: "",
            upgradeMessage = doc.getString("upgradeMessage") ?: "",
            upgradeDownloadUrl = doc.getString("upgradeDownloadUrl") ?: "",
            upgradeMandatory = doc.getBoolean("upgradeMandatory") ?: false,
            ultraHubFeatureEnabled = doc.getBoolean("ultraHubFeatureEnabled") ?: true,
            pmjayFinderEnabled = doc.getBoolean("pmjayFinderEnabled") ?: true,
            pmjayPortalUrlOverride = doc.getString("pmjayPortalUrlOverride")
                ?.takeIf { it.isNotBlank() } ?: "https://hem.nha.gov.in/search",
            reportScannerFeatureEnabled = doc.getBoolean("reportScannerFeatureEnabled") ?: true,
            splashDurationSeconds = (doc.getLong("splashDurationSeconds") ?: 5L).toInt().coerceIn(2, 10),
            splashTopCreditText = doc.getString("splashTopCreditText")
                ?.takeIf { it.isNotBlank() } ?: "Created by Shailesh and Ruturaj",
            splashSchoolNameText = doc.getString("splashSchoolNameText")
                ?.takeIf { it.isNotBlank() } ?: "Model School Sayla",
            maintenanceModeEnabled = doc.getBoolean("maintenanceModeEnabled") ?: false,
            maintenanceMessage = doc.getString("maintenanceMessage") ?: "",
            supportContactPhone = doc.getString("supportContactPhone") ?: ""
        )
    }

    suspend fun syncDevAppConfig(config: DeveloperAppConfigEntity): Result<Unit> {
        return try {
            val firestore = getFirestoreOrNull()
                ?: return Result.failure(IllegalStateException("Cloud sync unavailable"))
            val links = com.example.utils.AppUpgradeDownloadHelper.loadReleaseLinks(context)
            val map = hashMapOf(
                "appBannerNotice" to config.appBannerNotice,
                "publicDoctorConsultEnabled" to config.publicDoctorConsultEnabled,
                "videoCallFeatureEnabled" to config.videoCallFeatureEnabled,
                "medicineAdvisorFeatureEnabled" to config.medicineAdvisorFeatureEnabled,
                "emergencyHelplineOverride" to config.emergencyHelplineOverride,
                "configVersion" to config.configVersion,
                "updatedBy" to config.updatedBy,
                "updatedAt" to config.updatedAt,
                "upgradePublished" to config.upgradePublished,
                "upgradeTargetVersion" to config.upgradeTargetVersion,
                "upgradeTitle" to config.upgradeTitle,
                "upgradeMessage" to config.upgradeMessage,
                "upgradeDownloadUrl" to config.upgradeDownloadUrl,
                "upgradeMandatory" to config.upgradeMandatory,
                "ultraHubFeatureEnabled" to config.ultraHubFeatureEnabled,
                "pmjayFinderEnabled" to config.pmjayFinderEnabled,
                "pmjayPortalUrlOverride" to config.pmjayPortalUrlOverride,
                "reportScannerFeatureEnabled" to config.reportScannerFeatureEnabled,
                "splashDurationSeconds" to config.splashDurationSeconds,
                "splashTopCreditText" to config.splashTopCreditText,
                "splashSchoolNameText" to config.splashSchoolNameText,
                "maintenanceModeEnabled" to config.maintenanceModeEnabled,
                "maintenanceMessage" to config.maintenanceMessage,
                "supportContactPhone" to config.supportContactPhone,
                "apkDownloadUrl" to links.apkDownloadUrl,
                "aabDownloadUrl" to links.aabDownloadUrl,
                "exeDownloadUrl" to links.exeDownloadUrl
            )
            firestore.collection("app_config").document("global").set(map).await()
            Result.success(Unit)
        } catch (e: Throwable) {
            Result.failure(e)
        }
    }

    suspend fun fetchDevAppConfig(): Result<DeveloperAppConfigEntity?> {
        return try {
            val firestore = getFirestoreOrNull()
                ?: return Result.failure(IllegalStateException("Cloud sync unavailable"))
            val doc = firestore.collection("app_config").document("global").get().await()
            if (!doc.exists()) return Result.success(null)
            Result.success(parseDevAppConfig(doc))
        } catch (e: Throwable) {
            Result.failure(e)
        }
    }

    /**
     * Real-time Firestore listener so every user receives developer-published live changes
     * and App Upgrade notifications immediately without needing to restart the app.
     */
    fun observeDevAppConfig(onUpdate: (DeveloperAppConfigEntity) -> Unit): ListenerRegistration? {
        return try {
            val firestore = getFirestoreOrNull() ?: return null
            firestore.collection("app_config").document("global")
                .addSnapshotListener { snapshot, error ->
                    if (error != null || snapshot == null || !snapshot.exists()) return@addSnapshotListener
                    runCatching { parseDevAppConfig(snapshot) }.onSuccess(onUpdate)
                }
        } catch (_: Throwable) {
            null
        }
    }

    private fun parsePresenceDoc(doc: DocumentSnapshot): DeveloperUserPresenceSummary? {
        val username = doc.getString("username")?.trim()?.takeIf { it.isNotBlank() } ?: return null
        val clientLastOnline = doc.getLong("lastOnlineAt") ?: 0L
        val serverTimestampMs = try {
            doc.getTimestamp("serverUpdatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?.toDate()
                ?.time ?: 0L
        } catch (_: Throwable) {
            0L
        }
        val effectiveLastOnline = maxOf(clientLastOnline, serverTimestampMs)
        return DeveloperUserPresenceSummary(
            username = username,
            authMethod = doc.getString("authMethod") ?: "PASSWORD",
            totalOnlineSeconds = (doc.getLong("totalOnlineSeconds") ?: 0L).coerceAtLeast(0L),
            lastOnlineAt = effectiveLastOnline,
            isCurrentlyOnline = doc.getBoolean("isCurrentlyOnline") ?: false,
            deviceId = doc.getString("deviceId") ?: "",
            deviceName = doc.getString("deviceName") ?: "",
            appVersion = doc.getString("appVersion") ?: ""
        )
    }

    /**
     * Syncs ONLY username, anonymous device label, and online duration/timestamp —
     * never syncs passwords, salts, phone numbers, or medical logs.
     * Uses per-device document IDs so logins from multiple Android devices appear simultaneously.
     */
    suspend fun syncUserPresence(summary: DeveloperUserPresenceSummary): Result<Unit> {
        return try {
            val firestore = getFirestoreOrNull()
                ?: return Result.failure(IllegalStateException("Cloud sync unavailable"))
            val cleanUser = summary.username.trim().replace("/", "_").replace(" ", "_")
            if (cleanUser.isBlank()) return Result.success(Unit)
            val cleanDevice = summary.deviceId.trim().replace("/", "_").replace(" ", "_")
            val cleanDocId = if (cleanDevice.isNotBlank()) "${cleanUser}__${cleanDevice}" else cleanUser
            val map = hashMapOf<String, Any>(
                "username" to summary.username.trim(),
                "authMethod" to summary.authMethod,
                "totalOnlineSeconds" to summary.totalOnlineSeconds.coerceAtLeast(0L),
                "lastOnlineAt" to summary.lastOnlineAt,
                "serverUpdatedAt" to FieldValue.serverTimestamp(),
                "isCurrentlyOnline" to summary.isCurrentlyOnline,
                "deviceId" to cleanDevice,
                "deviceName" to summary.deviceName.take(120),
                "appVersion" to summary.appVersion.take(32)
            )
            firestore.collection("user_presence")
                .document(cleanDocId)
                .set(map, SetOptions.merge())
                .await()
            Result.success(Unit)
        } catch (e: Throwable) {
            DevLogger.w("CloudPresence", "syncUserPresence failed for '${summary.username}': ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun fetchAllUserPresenceFromCloud(): Result<List<DeveloperUserPresenceSummary>> {
        return try {
            val firestore = getFirestoreOrNull()
                ?: return Result.failure(IllegalStateException("Cloud sync unavailable"))
            val snap = firestore.collection("user_presence").get().await()
            val list = snap.documents.mapNotNull { parsePresenceDoc(it) }
            Result.success(list)
        } catch (e: Throwable) {
            DevLogger.w("CloudPresence", "fetchAllUserPresence failed: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * Real-time Firestore listener so the Developer Console immediately displays users
     * logging in on ANY other Android device without manual refresh.
     */
    fun observeAllUserPresence(
        onUpdate: (List<DeveloperUserPresenceSummary>) -> Unit,
        onError: (String) -> Unit = {}
    ): ListenerRegistration? {
        return try {
            val firestore = getFirestoreOrNull()
            if (firestore == null) {
                onError("Firestore cloud instance unavailable")
                return null
            }
            firestore.collection("user_presence")
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        val msg = error.message ?: "Live cloud listener error"
                        DevLogger.w("CloudPresence", "observeAllUserPresence error: $msg")
                        onError(msg)
                        return@addSnapshotListener
                    }
                    if (snapshot == null) return@addSnapshotListener
                    val list = snapshot.documents.mapNotNull { parsePresenceDoc(it) }
                    onUpdate(list)
                }
        } catch (e: Throwable) {
            val msg = e.message ?: "Unable to start live presence listener"
            DevLogger.w("CloudPresence", msg)
            onError(msg)
            null
        }
    }
}
