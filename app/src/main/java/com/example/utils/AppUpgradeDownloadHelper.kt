package com.example.utils

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.webkit.MimeTypeMap
import android.widget.Toast
import com.example.ui.theme.trLang

/**
 * Handles downloading or opening developer-published App Upgrades (.apk / .aab / .exe / GitHub Releases)
 * using Android's DownloadManager for direct binary URLs and safe browser fallback for release pages.
 */
object AppUpgradeDownloadHelper {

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
        language: String
    ): Boolean {
        return try {
            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager ?: return false
            val uri = Uri.parse(safeUrl)
            val rawName = uri.lastPathSegment?.substringAfterLast('/')?.takeIf { it.isNotBlank() }
                ?: "HealthCareAI_Upgrade.apk"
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
                        "Downloading Health Care AI upgrade...",
                        "Health Care AI અપગ્રેડ ડાઉનલોડ થઈ રહ્યું છે...",
                        "Health Care AI अपग्रेड डाउनलोड हो रहा है..."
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
        language: String = "English"
    ): Boolean {
        val safeUrl = normalizeDownloadUrl(rawUrl)
        val intent = buildDownloadIntent(safeUrl)
        if (safeUrl == null || intent == null) {
            Toast.makeText(
                context,
                trLang(
                    language,
                    "Upgrade download link is not configured yet. Please contact the developer.",
                    "અપગ્રેડ ડાઉનલોડ લિંક હજુ સેટ કરેલ નથી. કૃપા કરીને ડેવલપરનો સંપર્ક કરો.",
                    "अपग्रेड डाउनलोड लिंक अभी सेट नहीं है। कृपया डेवलपर से संपर्क करें।"
                ),
                Toast.LENGTH_LONG
            ).show()
            return false
        }

        if (isDirectBinaryDownloadUrl(safeUrl) && enqueueDirectDownload(context, safeUrl, language)) {
            return true
        }

        return try {
            context.startActivity(intent)
            true
        } catch (_: Throwable) {
            try {
                val chooser = Intent.createChooser(
                    intent,
                    trLang(language, "Download Upgrade", "અપગ્રેડ ડાઉનલોડ કરો", "अपग्रेड डाउनलोड करें")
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
}
