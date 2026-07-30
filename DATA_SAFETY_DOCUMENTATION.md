# Data Safety Documentation — MoneyLeak AI

Prepared to support the Google Play Console **App content > Data safety** form. Based strictly on the current codebase (Room database, DataStore preferences, Firebase Auth/Analytics/Crashlytics). No feature not present in code is included.

**Updated for the SMS removal pass (2026-07-29):** `READ_SMS` and the entire SMS-scanning feature (`domain/sms/`, `data/sms/SmsScanWorker.kt`, the SMS Scanner screen, and the "UPI and bank SMS detection" Settings toggle) have been removed from the codebase, per the recommendation in `RELEASE_BLOCKER_REPORT.md`. The "SMS messages" row that previously appeared in the table below has been deleted entirely — the app no longer reads SMS data in any form.

## Key rule this document follows
Per Google Play's Data Safety policy, data that is processed **only on-device and never transmitted off the device** is generally not considered "collected" for the purposes of this form. Data sent to Firebase (Auth, Analytics, Crashlytics) **is** transmitted off-device and must be disclosed as collected/shared.

---

## 1. Does your app collect or share any of the required user data types?
**Yes** (via Firebase Authentication, Analytics, and Crashlytics).

## 2. Data type breakdown

| Data type | Collected (leaves device)? | Shared with 3rd party? | Processed on-device only? | Purpose | Notes |
|---|---|---|---|---|---|
| **Name** | Yes | Yes — Firebase Authentication (Google) | — | Account management, app functionality | Sent only during Google Sign-In to establish identity |
| **Email address** | Yes | Yes — Firebase Authentication (Google) | — | Account management, app functionality | Same as above |
| **Photo (profile picture)** | No | No | Yes | App functionality (personalization) | Copied to app-private local storage only; never uploaded |
| **Financial info — user-entered expenses, budgets, categories, income, currency** | No | No | Yes | App functionality (core budgeting feature) | Stored only in local Room database / DataStore |
| **App activity / usage data** | Yes | Yes — Google (Firebase Analytics) | — | Analytics | Default Firebase Analytics automatic collection; no custom events added in code |
| **Crash logs / diagnostics** | Yes | Yes — Google (Firebase Crashlytics) | — | Crash reporting / app stability | Automatic collection on app crash |
| **Device or other identifiers** | Yes (indirectly) | Yes — Google (via Analytics/Crashlytics SDK defaults) | — | Analytics, crash attribution | Standard Firebase SDK behavior; app code does not read/store device identifiers directly |

Data types the app does **not** collect at all: SMS/text messages, location, contacts, calendar, call logs, health/fitness, files/documents (aside from the private local database itself), microphone/audio, web browsing history, installed apps list, purchase history, or advertising ID usage for ads (no ad SDK present).

## 3. Is all user data encrypted in transit?
Yes for anything transmitted — Firebase SDKs use HTTPS/TLS by default. Locally stored data (Room, DataStore, profile photo file) is stored in the app's private, sandboxed storage; the app does not implement its own additional field-level encryption for local data. [DEVELOPER ACTION: confirm if this level of local storage protection is acceptable for your compliance needs, or whether additional local encryption (e.g., SQLCipher) should be added — this is not currently in the code and would be a feature addition, not a documentation change.]

## 4. Can users request that their data be deleted?
**Partially, in-app; fully, only by uninstalling.**
- Individual expenses can be deleted one at a time in-app.
- "Delete profile" (Settings) removes name, email, city, income, salary day, currency, and photo from local storage.
- "Delete profile" does **not** currently delete previously saved expenses/budgets/categories — confirmed by code review of `DataStoreAppSettingsRepository.deleteProfile()`, which only clears DataStore preference keys and does not touch the Room database.
- There is no in-app bulk "delete all my data" action and no in-app Firebase Authentication account deletion.
- Uninstalling the app removes all local data.
- **[DEVELOPER ACTION]**: Play Console's Data Safety form asks explicitly "Can users request their data be deleted?" — based on current code, answer should be **"Some data can be deleted"** (not "Yes, all data"), unless you add a full data-wipe feature before submitting.

## 5. Is data collection required or optional?
- Name/email collection (via Google Sign-In or manual sign-up) is required to use the app (it gates access to all screens via the login flow).
- Profile photo is optional.

## 6. Security practices to declare
- Data is encrypted in transit (Firebase SDK default TLS). ✅
- [DEVELOPER ACTION] Whether you commit to a data deletion request mechanism — answer honestly per Section 4 above.
- [DEVELOPER ACTION] Whether an independent security review has been conducted — not verifiable from code; answer based on your actual process.

---
*Generated from direct source review. Update the [DEVELOPER ACTION] items, then transcribe the table above into the Play Console Data Safety form fields (Play Console fields don't map 1:1 to this table's column names, but the facts are the same).*
