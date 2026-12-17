package com.example.data.firebase

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Base64
import android.util.Log
import com.example.BuildConfig
import com.example.R
import com.example.utils.DevLogger
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import java.io.InterruptedIOException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.SocketException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException

private const val APP_CHECK_TAG = "AppCheckInit"
private const val AI_ENGINE_TAG = "FirebaseAiEngine"

// App Check contract keys defined by the Firebase SDK and runtime harness.
private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val HARNESS_CONFIGURED_KEY = "ai_studio_harness_token_configured"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

/**
 * Distinguishes true network/connectivity failures from Firebase AI API / App Check / model errors.
 */
class AiServiceException(
    message: String,
    val isNetworkError: Boolean,
    val isAppCheckError: Boolean = false,
    cause: Throwable? = null
) : Exception(message, cause)

/**
 * Environment-aware, non-blocking Firebase App Check initializer.
 * Must be called inside MainActivity.onCreate() with the launch Intent before Compose UI or ViewModels.
 *
 * Behavior by environment:
 * 1. Debug/Test Harness (`FIREBASE_APPCHECK_DEBUG_TOKEN` extra or previously stored harness token):
 *    Persists debug secret synchronously via `.commit()` and installs DebugAppCheckProviderFactory.
 * 2. Play Store Release (`com.android.vending`): Prefers PlayIntegrityAppCheckProviderFactory when
 *    linked, falling back to RecaptchaAppCheckProviderFactory using `recaptcha_site_key`.
 * 3. Verified Release / reCAPTCHA configured (`!BuildConfig.DEBUG`): Installs
 *    RecaptchaAppCheckProviderFactory safely via `resources.getIdentifier`.
 * 4. Sideloaded APK / BlueStacks / Emulator without verified attestation or missing keys:
 *    Logs a clear non-blocking warning and never crashes or blocks chat execution.
 */
@SuppressLint("ApplySharedPref")
fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        // 1. Ensure FirebaseApp is initialized
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }

        val persistenceKey = runCatching { FirebaseApp.getInstance().persistenceKey }.getOrDefault("")
        val prefs = if (persistenceKey.isNotBlank()) {
            context.getSharedPreferences("$DEBUG_STORE_PREFIX$persistenceKey", Context.MODE_PRIVATE)
        } else {
            null
        }

        if (BuildConfig.DEBUG) {
            // 2. Debug / Test Harness: Read debug token from Intent extra
            val debugToken = runCatching { intent?.getStringExtra(DEBUG_TOKEN_EXTRA) }.getOrNull()

            if (!debugToken.isNullOrEmpty() && prefs != null) {
                // CRITICAL: MUST use commit() instead of apply() so the secret is written
                // synchronously before DebugAppCheckProviderFactory reads it.
                prefs.edit()
                    .putString(DEBUG_SECRET_KEY, debugToken)
                    .putBoolean(HARNESS_CONFIGURED_KEY, true)
                    .commit()
                FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                    DebugAppCheckProviderFactory.getInstance()
                )
                FirebaseAiEngine.appCheckModeSummary = "Debug Harness (Token Registered)"
                Log.d(APP_CHECK_TAG, "App Check debug secret configured successfully.")
                return
            }

            // If a harness debug secret was explicitly persisted in an earlier test launch, keep using it
            val harnessTokenConfigured = prefs?.getBoolean(HARNESS_CONFIGURED_KEY, false) == true &&
                !prefs.getString(DEBUG_SECRET_KEY, null).isNullOrBlank()
            if (harnessTokenConfigured) {
                FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                    DebugAppCheckProviderFactory.getInstance()
                )
                FirebaseAiEngine.appCheckModeSummary = "Debug Harness (Cached Secret)"
                Log.d(APP_CHECK_TAG, "DebugAppCheckProviderFactory installed with configured debug token.")
                return
            }

            // Normal sideloaded debug APK (emulator / BlueStacks / local USB install):
            // Install DebugAppCheckProviderFactory non-blockingly and warn that unverified builds
            // will use graceful fallback if Firebase AI rejects unregistered debug tokens.
            FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )
            FirebaseAiEngine.appCheckModeSummary = "Sideloaded / Debug Mode (Non-Blocking Fallback Ready)"
            Log.w(
                APP_CHECK_TAG,
                "Running in debug/sideload mode without FIREBASE_APPCHECK_DEBUG_TOKEN; AI chat will fall back gracefully if attestation fails."
            )
            DevLogger.w(
                APP_CHECK_TAG,
                "Debug/sideload App Check active (non-blocking). Cloud AI uses fallback if token is unverified."
            )
            return
        }

        // 3. Release / Production APK & Play Store AAB:
        // Prefer Play Integrity when installed via Google Play Store, otherwise use reCAPTCHA Enterprise
        // safely via resources.getIdentifier without throwing Resources.NotFoundException.
        if (isPlayStoreVerifiedInstall(context) && tryInstallPlayIntegrityAppCheck()) {
            FirebaseAiEngine.appCheckModeSummary = "Play Integrity (Play Store Verified)"
            Log.d(APP_CHECK_TAG, "PlayIntegrityAppCheckProviderFactory installed for Play Store build.")
            return
        }

        val resId = context.resources.getIdentifier(RECAPTCHA_SITE_KEY_RES, "string", context.packageName)
        val siteKey = if (resId != 0) runCatching { context.getString(resId).trim() }.getOrDefault("") else ""
        val isPlaceholderKey = siteKey.isBlank() ||
            siteKey.startsWith("YOUR_", ignoreCase = true) ||
            siteKey.contains("PLACEHOLDER", ignoreCase = true)

        if (!isPlaceholderKey) {
            try {
                FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                    RecaptchaAppCheckProviderFactory.getInstance(siteKey)
                )
                FirebaseAiEngine.appCheckModeSummary = "reCAPTCHA Enterprise"
                Log.d(APP_CHECK_TAG, "RecaptchaAppCheckProviderFactory installed.")
            } catch (t: Throwable) {
                FirebaseAiEngine.appCheckModeSummary = "Non-Blocking Fallback (reCAPTCHA init warning)"
                Log.w(APP_CHECK_TAG, "RecaptchaAppCheck init failed in release build; continuing non-blockingly", t)
                DevLogger.w(APP_CHECK_TAG, "Non-blocking App Check warning: ${t.message}")
            }
        } else {
            FirebaseAiEngine.appCheckModeSummary = "Non-Blocking Fallback (No Site Key)"
            Log.w(APP_CHECK_TAG, "recaptcha_site_key missing or placeholder; continuing without blocking AI UI.")
            DevLogger.w(APP_CHECK_TAG, "App Check key not configured for this build; graceful fallback enabled.")
        }
    } catch (t: Throwable) {
        FirebaseAiEngine.appCheckModeSummary = "Non-Blocking Fallback (Init Warning)"
        Log.w(APP_CHECK_TAG, "Non-blocking Firebase App Check warning during initialization", t)
        DevLogger.w(APP_CHECK_TAG, "App Check init warning: ${t.message}")
    }
}

private fun isPlayStoreVerifiedInstall(context: Context): Boolean {
    return try {
        val installer = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            context.packageManager.getInstallSourceInfo(context.packageName).installingPackageName
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getInstallerPackageName(context.packageName)
        }
        installer == "com.android.vending" || installer == "com.google.android.feedback"
    } catch (_: Throwable) {
        false
    }
}

private fun tryInstallPlayIntegrityAppCheck(): Boolean {
    return try {
        val clazz = Class.forName("com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory")
        val getInstanceMethod = clazz.getMethod("getInstance")
        val factory = getInstanceMethod.invoke(null) as? com.google.firebase.appcheck.AppCheckProviderFactory
            ?: return false
        FirebaseAppCheck.getInstance().installAppCheckProviderFactory(factory)
        true
    } catch (_: Throwable) {
        false
    }
}

/**
 * Production Firebase AI Logic engine backed by Gemini 4 Hydrogen (ThinkingLevel.LOW)
 * with automatic split-timeout transient failover to Gemini 3.5 Flash-Lite (ThinkingLevel.MINIMAL).
 * Requires zero client-side API keys.
 */
object FirebaseAiEngine {
    const val PRIMARY_MODEL = "gemini-4-hydrogen"
    const val FALLBACK_MODEL = "gemini-3.5-flash-lite"

    @Volatile
    var appCheckModeSummary: String = "Initializing"

    private const val PRIMARY_TIMEOUT_MS = 25_000L
    private const val FALLBACK_TIMEOUT_MS = 35_000L

    private val OUTER_APP_CHECK_PREFIX = Regex(
        "^Firebase App Check verification failed\\s*(?:\\((.*)\\)|:\\s*(.*))\\.?$",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )
    private val OUTER_NETWORK_PREFIX = Regex(
        "^Connection/timeout error while reaching Health Care AI\\s*(?:\\((.*)\\)|:\\s*(.*))\\.?$",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )

    private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
    private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
    private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
        "unavailable",
        "overloaded",
        "high demand",
        "resource exhausted",
        "resource_exhausted",
        "quota",
        "rate limit",
        "too many requests",
        "deadline exceeded"
    )
    private val NETWORK_ERROR_PHRASES = listOf(
        "unable to resolve host",
        "failed to connect",
        "network is unreachable",
        "software caused connection abort",
        "connection reset",
        "connection refused",
        "no address associated with hostname",
        "err_connection",
        "timed out",
        "timeout",
        "socket closed",
        "broken pipe",
        "eof",
        "dns"
    )

    /**
     * Checks Android ConnectivityManager safely. Treats BlueStacks/emulator NAT links with
     * NET_CAPABILITY_INTERNET as online even if NET_CAPABILITY_VALIDATED hasn't settled.
     */
    fun hasInternetCapability(context: Context): Boolean {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return true
            val active = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(active) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                (
                    caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) ||
                        caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                        caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                        caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) ||
                        caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
                )
        } catch (_: Throwable) {
            true
        }
    }

    fun isAppCheckFailure(throwable: Throwable?): Boolean {
        if (throwable == null) return false
        return generateSequence(throwable) { it.cause }
            .take(12)
            .any { t ->
                if (t is AiServiceException && t.isAppCheckError) return@any true
                val msg = t.message.orEmpty().lowercase()
                "app check" in msg ||
                    "appcheck" in msg ||
                    "attestation" in msg ||
                    "recaptcha" in msg ||
                    "play integrity" in msg ||
                    "app not registered" in msg ||
                    "token is invalid" in msg ||
                    "403" in msg ||
                    (t is ServerException && ("permission" in msg || "unauthorized" in msg))
            }
    }

    fun isActualNetworkFailure(throwable: Throwable?): Boolean {
        if (throwable == null) return false
        if (isAppCheckFailure(throwable)) return false
        for (t in generateSequence(throwable) { it.cause }.take(12)) {
            if (t is AiServiceException) return t.isNetworkError
            if (t is TimeoutCancellationException ||
                t is RequestTimeoutException ||
                t is UnknownHostException ||
                t is ConnectException ||
                t is NoRouteToHostException ||
                t is SocketException ||
                t is SocketTimeoutException ||
                t is InterruptedIOException ||
                t is SSLException
            ) {
                return true
            }
            val className = t::class.java.name
            if (className.endsWith("SlowNetworkException")) {
                return true
            }
            val msg = t.message.orEmpty().lowercase()
            if ("app check" in msg || "appcheck" in msg || "recaptcha" in msg ||
                "attestation" in msg || "403" in msg || "401" in msg || "400" in msg
            ) {
                return false
            }
            if (NETWORK_ERROR_PHRASES.any { phrase -> phrase in msg }) {
                return true
            }
        }
        return false
    }

    /**
     * Unwraps any duplicated outer error prefix (e.g. if multiple layers called formatReadableError)
     * so the root cause appears at most once.
     */
    fun extractCleanRootMessage(throwable: Throwable): String {
        val deepest = generateSequence(throwable) { it.cause }
            .take(12)
            .mapNotNull {
                it.localizedMessage?.trim()?.takeIf { m -> m.isNotBlank() }
                    ?: it.message?.trim()?.takeIf { m -> m.isNotBlank() }
            }
            .lastOrNull()
            ?: throwable::class.java.simpleName

        return stripRepeatedErrorWrappers(deepest)
    }

    internal fun stripRepeatedErrorWrappers(message: String): String {
        var current = message.trim()
        repeat(6) {
            val appCheckMatch = OUTER_APP_CHECK_PREFIX.matchEntire(current)
            if (appCheckMatch != null) {
                val inner = (appCheckMatch.groupValues[1].ifBlank { appCheckMatch.groupValues[2] }).trim()
                if (inner.isNotBlank() && inner != current) {
                    current = inner
                    return@repeat
                }
            }
            val netMatch = OUTER_NETWORK_PREFIX.matchEntire(current)
            if (netMatch != null) {
                val inner = (netMatch.groupValues[1].ifBlank { netMatch.groupValues[2] }).trim()
                if (inner.isNotBlank() && inner != current) {
                    current = inner
                    return@repeat
                }
            }
            return current
        }
        return current
    }

    /**
     * Idempotent readable error formatter: guarantees zero duplicate/nested error prefixes.
     */
    fun formatReadableError(throwable: Throwable): String {
        val root = extractCleanRootMessage(throwable)
        return when {
            isAppCheckFailure(throwable) -> {
                if (root.startsWith("Firebase App Check", ignoreCase = true)) {
                    root.take(140)
                } else {
                    "Firebase App Check verification failed: ${root.take(110)}"
                }
            }
            isActualNetworkFailure(throwable) -> {
                "Connection error while reaching Health Care AI: ${root.take(110)}"
            }
            else -> root.take(160)
        }
    }

    private val generalPrimaryModel by lazy {
        createModel(
            modelName = PRIMARY_MODEL,
            level = ThinkingLevel.LOW,
            systemInstructionText = null,
            temperature = 0.3f
        )
    }

    private val generalFallbackModel by lazy {
        createModel(
            modelName = FALLBACK_MODEL,
            level = ThinkingLevel.MINIMAL,
            systemInstructionText = null,
            temperature = 0.3f
        )
    }

    private fun createModel(
        modelName: String,
        level: ThinkingLevel,
        systemInstructionText: String?,
        temperature: Float = 0.3f,
        responseSchema: Schema? = null,
        maxOutputTokens: Int? = null
    ): GenerativeModel {
        val sysInstruction = systemInstructionText
            ?.takeIf { it.isNotBlank() }
            ?.let { text -> content { text(text) } }

        return Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                this.temperature = temperature
                if (responseSchema != null) {
                    this.responseMimeType = "application/json"
                    this.responseSchema = responseSchema
                    this.maxOutputTokens = maxOutputTokens ?: 4096
                } else if (maxOutputTokens != null) {
                    this.maxOutputTokens = maxOutputTokens
                }
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = sysInstruction
        )
    }

    private fun isTransientAiFailure(t: Throwable): Boolean {
        if (t is RequestTimeoutException || t is QuotaExceededException) {
            return true
        }
        if (isActualNetworkFailure(t)) {
            return true
        }
        if (t is ServerException) {
            val message = t.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        val attempts = listOf(
            Triple(primary, PRIMARY_MODEL, PRIMARY_TIMEOUT_MS),
            Triple(primary, PRIMARY_MODEL, PRIMARY_TIMEOUT_MS),
            Triple(fallback, FALLBACK_MODEL, FALLBACK_TIMEOUT_MS),
            Triple(fallback, FALLBACK_MODEL, FALLBACK_TIMEOUT_MS)
        )
        var lastError: Throwable? = null

        for ((index, spec) in attempts.withIndex()) {
            val (model, modelLabel, timeoutMs) = spec
            try {
                return withTimeout(timeoutMs) { block(model) }
            } catch (e: TimeoutCancellationException) {
                currentCoroutineContext().ensureActive()
                lastError = e
                Log.w(AI_ENGINE_TAG, "Model $modelLabel attempt ${index + 1} timed out after ${timeoutMs}ms", e)
                DevLogger.w(AI_ENGINE_TAG, "$modelLabel attempt ${index + 1} timed out -> retrying/failing over")
                if (index < attempts.lastIndex) {
                    delay(500L + (index * 200L))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                lastError = t
                if (!isTransientAiFailure(t)) {
                    throw t
                }
                Log.w(AI_ENGINE_TAG, "Model $modelLabel attempt ${index + 1} hit transient failure", t)
                DevLogger.w(AI_ENGINE_TAG, "$modelLabel transient failure (${t.message}) -> retrying/failing over")
                if (index < attempts.lastIndex) {
                    delay(600L + (index * 250L))
                }
            }
        }
        throw lastError ?: IllegalStateException("Health Care AI request did not complete.")
    }

    /**
     * Multi-turn streaming clinical chat with optional image bitmap and system instruction.
     * Sanitizes history so turns strictly alternate user -> model for maximum accuracy.
     */
    suspend fun generateChatTurnStream(
        systemInstruction: String,
        historyTurns: List<Pair<String, String>>, // Pair("user" | "model", text)
        userPrompt: String,
        imageBase64: String? = null,
        onChunk: ((String) -> Unit)? = null
    ): String {
        val primary = createModel(
            modelName = PRIMARY_MODEL,
            level = ThinkingLevel.LOW,
            systemInstructionText = systemInstruction,
            temperature = 0.35f
        )
        val fallback = createModel(
            modelName = FALLBACK_MODEL,
            level = ThinkingLevel.MINIMAL,
            systemInstructionText = systemInstruction,
            temperature = 0.35f
        )

        val cleanHistory = sanitizeChatHistory(historyTurns)
        val bitmap = decodeBase64Bitmap(imageBase64)
        val turnContent = content("user") {
            if (bitmap != null) {
                image(bitmap)
            }
            text(userPrompt)
        }

        val reply = runWithFallback(primary, fallback) { model ->
            val accumulated = StringBuilder()
            if (cleanHistory.isNotEmpty()) {
                val chat = model.startChat(history = cleanHistory)
                chat.sendMessageStream(turnContent).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        accumulated.append(delta)
                        onChunk?.invoke(accumulated.toString())
                    }
                }
            } else {
                model.generateContentStream(turnContent).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        accumulated.append(delta)
                        onChunk?.invoke(accumulated.toString())
                    }
                }
            }
            accumulated.toString().trim()
        }

        if (reply.isBlank()) {
            throw IllegalStateException("AI returned an empty response. Please try again.")
        }
        return reply
    }

    /**
     * Single-turn streaming generation (supports optional system instruction and multimodal image).
     */
    suspend fun generateTextStream(
        prompt: String,
        systemInstruction: String? = null,
        imageBase64: String? = null,
        temperature: Float = 0.3f,
        onChunk: ((String) -> Unit)? = null
    ): String {
        val primary = if (systemInstruction.isNullOrBlank() && temperature == 0.3f) {
            generalPrimaryModel
        } else {
            createModel(PRIMARY_MODEL, ThinkingLevel.LOW, systemInstruction, temperature)
        }
        val fallback = if (systemInstruction.isNullOrBlank() && temperature == 0.3f) {
            generalFallbackModel
        } else {
            createModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, systemInstruction, temperature)
        }

        val bitmap = decodeBase64Bitmap(imageBase64)
        val inputContent = content("user") {
            if (bitmap != null) {
                image(bitmap)
            }
            text(prompt)
        }

        val reply = runWithFallback(primary, fallback) { model ->
            val accumulated = StringBuilder()
            model.generateContentStream(inputContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onChunk?.invoke(accumulated.toString())
                }
            }
            accumulated.toString().trim()
        }

        if (reply.isBlank()) {
            throw IllegalStateException("AI returned an empty response. Please try again.")
        }
        return reply
    }

    /**
     * Structured JSON generation via responseSchema + generateContentStream + split-timeout failover.
     */
    suspend fun generateStructuredJson(
        prompt: String,
        responseSchema: Schema,
        systemInstruction: String? = null,
        maxOutputTokens: Int = 4096
    ): String {
        val primary = createModel(
            modelName = PRIMARY_MODEL,
            level = ThinkingLevel.LOW,
            systemInstructionText = systemInstruction,
            temperature = 0.2f,
            responseSchema = responseSchema,
            maxOutputTokens = maxOutputTokens
        )
        val fallback = createModel(
            modelName = FALLBACK_MODEL,
            level = ThinkingLevel.MINIMAL,
            systemInstructionText = systemInstruction,
            temperature = 0.2f,
            responseSchema = responseSchema,
            maxOutputTokens = maxOutputTokens
        )

        val jsonText = runWithFallback(primary, fallback) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString().trim()
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("AI returned empty JSON output.")
        }
        return jsonText
    }

    /**
     * Ensures chat history begins with a user turn, ends with a model turn, and strictly alternates.
     * Drops blank messages and previous retry/network-error messages so context remains clean.
     */
    internal fun sanitizeChatHistory(turns: List<Pair<String, String>>): List<Content> {
        val filtered = turns
            .map { (role, text) ->
                val normalizedRole = if (role.equals("user", ignoreCase = true) || role.equals("USER", ignoreCase = true)) {
                    "user"
                } else {
                    "model"
                }
                normalizedRole to text.trim()
            }
            .filter { (_, text) ->
                text.isNotBlank() &&
                    !text.startsWith("⏳") &&
                    !text.contains("tap 'Retry'", ignoreCase = true) &&
                    !text.contains("ફરી પ્રયાસ કરો (Retry)")
            }

        val alternating = mutableListOf<Pair<String, String>>()
        for ((role, text) in filtered) {
            if (alternating.isEmpty()) {
                if (role == "user") {
                    alternating.add(role to text)
                }
            } else if (alternating.last().first == role) {
                // Merge consecutive same-role entries so roles strictly alternate
                val prev = alternating.removeAt(alternating.lastIndex)
                alternating.add(role to "${prev.second}\n$text")
            } else {
                alternating.add(role to text)
            }
        }
        // History passed to startChat() before a new user turn must end with a "model" turn
        if (alternating.isNotEmpty() && alternating.last().first == "user") {
            alternating.removeAt(alternating.lastIndex)
        }
        return alternating.map { (role, text) ->
            content(role) { text(text) }
        }
    }

    /**
     * Safely decodes base64 image data into an appropriately scaled Bitmap (< 1600px, well under 20MB).
     */
    fun decodeBase64Bitmap(base64Data: String?): Bitmap? {
        if (base64Data.isNullOrBlank()) return null
        return try {
            val bytes = Base64.decode(base64Data, Base64.DEFAULT)
            if (bytes.isEmpty()) return null
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            var sampleSize = 1
            val maxDim = maxOf(bounds.outWidth, bounds.outHeight)
            while (maxDim / sampleSize > 1600) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOpts)
        } catch (e: Exception) {
            Log.e(AI_ENGINE_TAG, "Failed to decode base64 image bitmap", e)
            null
        }
    }
}
