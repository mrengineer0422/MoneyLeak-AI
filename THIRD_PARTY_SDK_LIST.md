# Third-Party SDK List — MoneyLeak AI

Extracted directly from `app/build.gradle.kts` dependency declarations (Firebase BOM `34.15.0`, Compose BOM `2026.02.01`). Split into SDKs that transmit data off-device vs. those that are purely on-device Android/Kotlin libraries.

**Updated 2026-07-29:** `androidx.work:work-runtime-ktx` and `androidx.hilt:hilt-work` have been removed — `WorkManager`'s only consumer (`SmsScanWorker`) was deleted along with the rest of the SMS-scanning feature, leaving WorkManager with zero remaining callers in this codebase.

## SDKs that transmit data off-device (data-privacy relevant)

| SDK | Version | Vendor | What it's used for | Data it sends off-device |
|---|---|---|---|---|
| Firebase Authentication | via BOM 34.15.0 | Google | Google Sign-In session management | Name, email, ID token (during sign-in only) |
| Firebase Analytics | via BOM 34.15.0 | Google | Default app-usage/diagnostic analytics | Automatic SDK-default events (app opens, sessions); no custom events instrumented in app code |
| Firebase Crashlytics | via BOM 34.15.0 | Google | Crash/diagnostic reporting | Crash stack traces, device/app diagnostic info (on crash only) |
| Google Identity Services (`googleid`) | 1.1.1 | Google | Provides the Google ID token used by Credential Manager for sign-in | Works with Firebase Auth above; itself only brokers the on-device credential exchange |
| AndroidX Credential Manager (`androidx.credentials`, `credentials-play-services-auth`) | 1.3.0 | Google/AndroidX | Modern account-picker UI for Google Sign-In | Brokers the sign-in flow; underlying network calls go through Google Play services, not a developer-controlled server |

**No other network-capable SDK exists in this project.** Verified: no Retrofit, OkHttp, Ktor, or any custom HTTP client is present anywhere in the codebase — the app makes no calls to any developer-operated backend because none exists.

## On-device-only Android Jetpack / Kotlin libraries (no data leaves the device via these)

| Library | Version | Purpose |
|---|---|---|
| Jetpack Compose (BOM) | 2026.02.01 | UI toolkit (foundation, material3, material-icons-extended, ui, ui-tooling-preview) |
| AndroidX Activity Compose | 1.13.0 | Activity/Compose integration, photo picker launcher |
| AndroidX DataStore (Preferences) | 1.1.7 | Local storage of profile/settings data |
| AndroidX Room (`room-ktx`, `room-runtime`) | 2.8.2 | Local SQLite database for expenses, budgets, categories |
| AndroidX Navigation Compose | 2.9.8 | In-app screen navigation |
| AndroidX Lifecycle (runtime/viewmodel, compose variants) | 2.10.0 | ViewModel/StateFlow architecture |
| AndroidX Hilt (`hilt-lifecycle-viewmodel-compose`) + Dagger Hilt | 1.3.0 / 2.59.2 | Dependency injection |
| Kotlin Coroutines (`kotlinx-coroutines-android`, `-play-services`) | 1.10.2 | Asynchronous programming |

## SDKs explicitly NOT present
No advertising SDK (AdMob, Meta Audience Network, etc.), no analytics SDK other than Firebase Analytics, no crash SDK other than Crashlytics, no social SDKs beyond Google Sign-In, no payment/SDK processor, no push-notification SDK beyond what Firebase bundles by default (FCM is not explicitly initialized or used for messaging in this codebase — only Auth/Analytics/Crashlytics artifacts are declared).

---
*This list must be kept in sync with `app/build.gradle.kts` — regenerate if dependencies change before Play Store submission.*
