package com.example.utils

import android.content.Context
import android.os.Build
import java.util.UUID

/**
 * Generates an anonymous, per-install device identifier and human-readable device model label
 * (e.g. "Samsung SM-A546E • Android 14") for cross-device live presence tracking in the
 * Developer Console. Never accesses hardware IMEI, serial numbers, or personal PII.
 */
object DeviceIdentityHelper {

    private const val PREFS_NAME = "device_presence_prefs"
    private const val KEY_DEVICE_ID = "anonymous_device_id"

    fun getOrCreateDeviceId(context: Context): String {
        return try {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val existing = prefs.getString(KEY_DEVICE_ID, null)
            if (!existing.isNullOrBlank()) {
                existing
            } else {
                val created = UUID.randomUUID().toString().replace("-", "").take(12)
                prefs.edit().putString(KEY_DEVICE_ID, created).apply()
                created
            }
        } catch (_: Throwable) {
            "dev-${(Build.MODEL ?: "android").hashCode().toUInt().toString(16)}"
        }
    }

    fun getDeviceDisplayLabel(): String {
        val manufacturer = (Build.MANUFACTURER ?: "").trim()
        val model = (Build.MODEL ?: "Android Device").trim()
        val release = (Build.VERSION.RELEASE ?: Build.VERSION.SDK_INT.toString()).trim()
        val fullModel = when {
            manufacturer.isBlank() -> model
            model.startsWith(manufacturer, ignoreCase = true) -> model
            else -> "${manufacturer.replaceFirstChar { it.uppercaseChar() }} $model"
        }
        return "$fullModel • Android $release"
    }
}
