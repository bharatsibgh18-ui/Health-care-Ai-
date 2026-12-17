# Health Care AI v24.0 — Multi-Platform Packaging & App Check Verification Checklist

## 1. Environment-Aware Firebase App Check Behavior
- **Debug / Test Harness**: Reads `FIREBASE_APPCHECK_DEBUG_TOKEN` from launch Intent extra and commits synchronously before `DebugAppCheckProviderFactory` initializes.
- **Play Store Release (AAB)**: Detects Play Store installer (`com.android.vending`) and prefers `PlayIntegrityAppCheckProviderFactory` (if included) or falls back to `RecaptchaAppCheckProviderFactory`.
- **Sideloaded APK / Emulator / BlueStacks / Desktop Electron**: Initializes non-blockingly and logs a warning (`AppCheckInit` / `TriageRepository`). If Firebase AI rejects an unregistered/invalid App Check token, the app **does not block chat** — it smoothly serves built-in clinical triage, report explanation, and video consultation guidance in Gujarati / Hindi / English.

---

## 2. Build & Verify Commands

### A. Android APK (Sideloadable Debug & Release)
1. **Debug / Sideloadable APK**:
   ```bash
   ./gradlew :app:assembleDebug --no-daemon
   cp app/build/outputs/apk/debug/app-debug.apk app/Health_Care_AI_v24.apk
   apksigner verify --verbose app/Health_Care_AI_v24.apk
   ```
2. **Signed Release APK** (set upload keystore credentials in CI/environment):
   ```bash
   KEYSTORE_PATH=my-upload-key.jks STORE_PASSWORD=... KEY_PASSWORD=... ./gradlew :app:assembleRelease --no-daemon
   ```
   - Ensure `app/google-services.json` and `app/src/main/res/values/firebase_applet_config.xml` (`recaptcha_site_key`) match your SHA-1 / SHA-256 fingerprint registered in Firebase Console -> App Check.

### B. Android AAB (Google Play Store Ready)
1. **Verify Build**:
   ```bash
   ./gradlew :app:bundleDebug --no-daemon
   cp app/build/outputs/bundle/debug/app-debug.aab app/Health_Care_AI_v24.aab
   unzip -tq app/Health_Care_AI_v24.aab
   ```
2. **Play Store Release AAB**:
   - In **Firebase Console -> App Check -> Apps**, register your **Play App Signing SHA-256 certificate** under **Play Integrity** (and/or ensure `recaptcha_site_key` in `app/src/main/res/values/firebase_applet_config.xml` holds your production Android reCAPTCHA Enterprise key).
   - Build signed Play Store bundle:
     ```bash
     KEYSTORE_PATH=my-upload-key.jks STORE_PASSWORD=... KEY_PASSWORD=... ./gradlew :app:bundleRelease --no-daemon
     ```

### C. Windows Desktop EXE (`windows-desktop/`)
1. **Syntax & Electron Portable Packaging**:
   ```bash
   node --check windows-desktop/main.js windows-desktop/renderer.js windows-desktop/preload.js
   npm --prefix windows-desktop run dist:win
   cp windows-desktop/dist/Health_Care_AI_v24.exe app/Health_Care_AI_v24.exe
   ```
2. **App Check / Firewall Behavior**:
   - Windows Electron desktop skips Android/Web reCAPTCHA App Check entirely and works offline out of the box, with optional direct Gemini API key in **Profile & Settings** (`AppData/Roaming/health-care-ai-windows`).
