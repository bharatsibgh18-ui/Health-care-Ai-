package com.example.utils

import android.app.DownloadManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.webkit.MimeTypeMap
import android.widget.Toast
import com.example.ui.theme.trLang
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

enum class ReleasePackageFormat(
    val extension: String,
    val mimeType: String
) {
    APK("apk", "application/vnd.android.package-archive"),
    AAB("aab", "application/octet-stream"),
    EXE("exe", "application/vnd.microsoft.portable-executable");

    fun targetFileName(): String = when (this) {
        APK -> ApkShareHelper.releaseApkFileName()
        AAB -> ApkShareHelper.releaseAabFileName()
        EXE -> ApkShareHelper.releaseExeFileName()
    }
}

data class ReleaseLinksConfig(
    val apkDownloadUrl: String = "",
    val aabDownloadUrl: String = "",
    val exeDownloadUrl: String = ""
)

/**
 * Handles downloading or opening Health_Care_AI_v24 (.apk / .aab / .exe / release pages)
 * using Android's DownloadManager for remote URLs, offline installed-APK export for Android APK,
 * and helpful clipboard/build-path guidance if remote hosting links have not been set yet.
 */
object AppUpgradeDownloadHelper {

    private const val PREFS_NAME = "release_links_prefs"
    private const val KEY_APK_URL = "apk_download_url"
    private const val KEY_AAB_URL = "aab_download_url"
    private const val KEY_EXE_URL = "exe_download_url"

    fun loadReleaseLinks(context: Context): ReleaseLinksConfig {
        return runCatching {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            ReleaseLinksConfig(
                apkDownloadUrl = prefs.getString(KEY_APK_URL, "") ?: "",
                aabDownloadUrl = prefs.getString(KEY_AAB_URL, "") ?: "",
                exeDownloadUrl = prefs.getString(KEY_EXE_URL, "") ?: ""
            )
        }.getOrDefault(ReleaseLinksConfig())
    }

    fun saveReleaseLinks(context: Context, config: ReleaseLinksConfig) {
        runCatching {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_APK_URL, normalizeDownloadUrl(config.apkDownloadUrl) ?: "")
                .putString(KEY_AAB_URL, normalizeDownloadUrl(config.aabDownloadUrl) ?: "")
                .putString(KEY_EXE_URL, normalizeDownloadUrl(config.exeDownloadUrl) ?: "")
                .apply()
        }
    }

    fun normalizeDownloadUrl(rawUrl: String?): String? {
        val trimmed = rawUrl?.trim().orEmpty()
        if (trimmed.isBlank()) return null
        val normalized = when {
            trimmed.startsWith("https://", ignoreCase = true) -> trimmed
            trimmed.startsWith("http://", ignoreCase = true) -> trimmed
            trimmed.contains(".") && !trimmed.contains(" ") -> "https://$trimmed"
            else -> return null
        }
        val uri = runCatching { Uri.parse(normalized) }.getOrNull() ?: return null
        return if (!uri.host.isNullOrBlank()) normalized else null
    }

    fun isDirectBinaryDownloadUrl(url: String): Boolean {
        val path = runCatching { Uri.parse(url).path.orEmpty().lowercase(java.util.Locale.US) }.getOrDefault("")
        return path.endsWith(".apk") || path.endsWith(".aab") || path.endsWith(".exe") || path.endsWith(".zip")
    }

    fun buildDownloadIntent(rawUrl: String?): Intent? {
        val safeUrl = normalizeDownloadUrl(rawUrl) ?: return null
        return Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)).apply {
            addCategory(Intent.CATEGORY_BROWSABLE)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    private fun enqueueDirectDownload(
        context: Context,
        safeUrl: String,
        language: String,
        overrideFileName: String? = null
    ): Boolean {
        return try {
            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager ?: return false
            val uri = Uri.parse(safeUrl)
            val rawName = overrideFileName?.takeIf { it.isNotBlank() }
                ?: uri.lastPathSegment?.substringAfterLast('/')?.takeIf { it.isNotBlank() }
                ?: ApkShareHelper.releaseApkFileName()
            val ext = rawName.substringAfterLast('.', "apk").lowercase(java.util.Locale.US)
            val mimeType = when (ext) {
                "apk" -> "application/vnd.android.package-archive"
                "aab" -> "application/octet-stream"
                "exe" -> "application/vnd.microsoft.portable-executable"
                else -> MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: "application/octet-stream"
            }

            val request = DownloadManager.Request(uri).apply {
                setTitle(rawName)
                setDescription(
                    trLang(
                        language,
                        "Downloading $rawName...",
                        "$rawName ડાઉનલોડ થઈ રહ્યું છે...",
                        "$rawName डाउनलोड हो रहा है..."
                    )
                )
                setMimeType(mimeType)
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                setAllowedOverMetered(true)
                setAllowedOverRoaming(true)
                setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, rawName)
            }
            dm.enqueue(request)
            Toast.makeText(
                context,
                trLang(
                    language,
                    "Downloading $rawName to Downloads folder...",
                    "$rawName ડાઉનલોડ્સ ફોલ્ડરમાં ડાઉનલોડ થઈ રહ્યું છે...",
                    "$rawName डाउनलोड फ़ोल्डर में डाउनलोड हो रहा है..."
                ),
                Toast.LENGTH_LONG
            ).show()
            true
        } catch (_: Throwable) {
            false
        }
    }

    fun openUpgradeDownload(
        context: Context,
        rawUrl: String?,
        language: String = "English",
        overrideFileName: String? = null
    ): Boolean {
        val safeUrl = normalizeDownloadUrl(rawUrl)
        val intent = buildDownloadIntent(safeUrl)
        if (safeUrl == null || intent == null) {
            Toast.makeText(
                context,
                trLang(
                    language,
                    "Remote download link is not set yet. Export APK directly or set link in Developer Console.",
                    "ઓનલાઇન ડાઉનલોડ લિંક હજુ સેટ નથી. તમે APK સીધું સેવ કરી શકો છો અથવા ડેવલપર કંસોલમાંથી લિંક સેટ કરો.",
                    "ऑनलाइन डाउनलोड लिंक अभी सेट नहीं है। आप APK सीधे सेव कर सकते हैं या डेवलपर कंसोल से लिंक सेट करें।"
                ),
                Toast.LENGTH_LONG
            ).show()
            return false
        }

        if (isDirectBinaryDownloadUrl(safeUrl) &&
            enqueueDirectDownload(context, safeUrl, language, overrideFileName)
        ) {
            return true
        }

        return try {
            context.startActivity(intent)
            true
        } catch (_: Throwable) {
            try {
                val chooser = Intent.createChooser(
                    intent,
                    trLang(language, "Download Release", "રિલીઝ ડાઉનલોડ કરો", "रिलीज़ डाउनलोड करें")
                ).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(chooser)
                true
            } catch (_: Throwable) {
                Toast.makeText(
                    context,
                    trLang(
                        language,
                        "Unable to open download link in browser.",
                        "બ્રાઉઝરમાં ડાઉનલોડ લિંક ખોલી શકાઈ નહીં.",
                        "ब्राउज़र में डाउनलोड लिंक नहीं खोला जा सका।"
                    ),
                    Toast.LENGTH_LONG
                ).show()
                false
            }
        }
    }

    fun downloadReleasePackage(
        context: Context,
        format: ReleasePackageFormat,
        fallbackUpgradeUrl: String = "",
        language: String = "English"
    ): Boolean {
        val links = loadReleaseLinks(context)
        val targetFileName = format.targetFileName()
        val configuredUrl = when (format) {
            ReleasePackageFormat.APK -> links.apkDownloadUrl.ifBlank { fallbackUpgradeUrl }
            ReleasePackageFormat.AAB -> links.aabDownloadUrl.ifBlank { fallbackUpgradeUrl }
            ReleasePackageFormat.EXE -> links.exeDownloadUrl.ifBlank { fallbackUpgradeUrl }
        }
        val safeUrl = normalizeDownloadUrl(configuredUrl)
        if (safeUrl != null) {
            return openUpgradeDownload(
                context = context,
                rawUrl = safeUrl,
                language = language,
                overrideFileName = targetFileName
            )
        }

        if (format == ReleasePackageFormat.APK) {
            CoroutineScope(Dispatchers.Main).launch {
                ApkShareHelper.saveInstalledApkToDownloads(context, language)
            }
            return true
        }

        // No remote URL set yet for .aab or .exe -> copy exact filename & inform user where it lives
        runCatching {
            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            cb?.setPrimaryClip(ClipData.newPlainText("Package Filename", "app/$targetFileName"))
        }
        Toast.makeText(
            context,
            trLang(
                language,
                "$targetFileName is built in project app/$targetFileName (copied path). Set a remote HTTPS link in Developer Console for direct web download.",
                "$targetFileName પ્રોજેક્ટના app/$targetFileName ફોલ્ડરમાં તૈયાર છે (પાથ કોપી થયો). ઓનલાઇન ડાઉનલોડ માટે ડેવલપર કંસોલમાં HTTPS લિંક સેટ કરો.",
                "$targetFileName प्रोजेक्ट के app/$targetFileName फ़ोल्डर में तैयार है (पाथ कॉपी किया गया)। ऑनलाइन डाउनलोड के लिए डेवलपर कंसोल में HTTPS लिंक जोड़ें।"
            ),
            Toast.LENGTH_LONG
        ).show()
        return false
    }
}
