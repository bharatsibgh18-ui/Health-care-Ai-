package com.example.utils

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.tasks.await

object EmergencySosLocationHelper {

    /**
     * Checks if location permission is granted for GPS SOS coordinates.
     * SMS composition uses the zero-permission ACTION_SENDTO intent for Android 14+ & Play Policy compliance.
     */
    fun hasRequiredPermissions(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Obtains the live GPS location coordinates using FusedLocationProviderClient.
     */
    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(context: Context): Pair<Double, Double>? {
        val hasPermission = hasRequiredPermissions(context)
        if (!hasPermission) return null

        val fusedClient: FusedLocationProviderClient =
            LocationServices.getFusedLocationProviderClient(context)

        return try {
            val cts = CancellationTokenSource()
            val location = fusedClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.token).await()
                ?: fusedClient.lastLocation.await()

            if (location != null) {
                Pair(location.latitude, location.longitude)
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Generates a Google Maps live location link.
     */
    fun buildGoogleMapsLink(latitude: Double, longitude: Double): String {
        return "https://maps.google.com/?q=$latitude,$longitude"
    }

    /**
     * Opens the user's SMS app pre-filled with the emergency SOS message and live GPS link
     * using the zero-permission ACTION_SENDTO intent (fully compatible with Android 7–16).
     */
    fun sendSosSms(
        context: Context,
        phoneNumber: String,
        patientName: String,
        mapsLink: String?
    ): Boolean {
        val cleanNumber = phoneNumber.replace(" ", "").trim()
        if (cleanNumber.isBlank()) return false

        val locationText = if (mapsLink != null) {
            "\n📍 Live Location: $mapsLink"
        } else {
            "\n(GPS location could not be acquired)"
        }

        val message = "🚨 EMERGENCY SOS ALERT! $patientName is in critical distress and triggered an Emergency Red Flag alert.$locationText\nPlease assist immediately or send medical help!"
        return openSmsApp(context, cleanNumber, message)
    }

    private fun openSmsApp(context: Context, phoneNumber: String, message: String): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("smsto:$phoneNumber")
                putExtra("sms_body", message)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }
}
