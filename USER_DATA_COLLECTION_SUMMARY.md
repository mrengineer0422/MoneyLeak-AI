# User Data Collection Summary — MoneyLeak AI

A single-table view of every field the app actually stores or reads, where it lives, and whether it ever leaves the device. Built from direct inspection of `AppSettings.kt`, `ExpenseEntity.kt`, `BudgetEntity.kt`, `CategoryEntity.kt`, and `DataStoreAppSettingsRepository.kt`.

**Updated 2026-07-29:** the SMS-scanning feature (and `READ_SMS`) has been removed from the app. The "Data read but not stored" SMS row below no longer applies — the app now reads no data from the device beyond what the user directly enters or picks.

## Locally stored data (DataStore — `app_settings`)

| Field | Source | Leaves device? |
|---|---|---|
| `name` | User input or Google account | Yes, once — sent to Firebase Auth during Google sign-in |
| `email` | User input or Google account | Yes, once — sent to Firebase Auth during Google sign-in |
| `authProvider` ("Google"/"Basic") | Set by app logic | No |
| `profilePhotoUri` (local file path) | Photo Picker → copied to app-private storage | No |
| `city` | User input | No |
| `monthlyIncomePaise` | User input | No |
| `salaryCreditDay` | User input | No |
| `currencyCode` (default "INR") | User input / default | No |
| `budgetAlertsEnabled` | Settings toggle | No |
| `weeklyDigestEnabled` | Settings toggle | No |
| `isLoggedIn` | App session logic | No |

## Locally stored data (Room database)

| Table | Fields | Leaves device? |
|---|---|---|
| `expenses` | id, merchant, category, amountPaise, paymentMode, createdAtMillis, sourceHash (SHA-256, not reversible) | No |
| `budgets` | id, categoryId, monthlyLimit, month, alertThreshold, createdAt | No |
| `categories` | id, name, icon, color, isDefault | No |

## Data read but not stored

| Data | Source | Where it goes |
|---|---|---|
| Selected photo bytes | System Photo Picker | Copied once into the app's private local file storage; original picker URI is not retained |

## Data sent to third parties

| Data | Destination | When | Purpose |
|---|---|---|---|
| Name, email, Google ID token | Firebase Authentication (Google) | Only during sign-in | Identity verification / session establishment |
| Default app-usage/session diagnostics | Firebase Analytics (Google) | Automatically, per default SDK behavior | Analytics — no custom events are logged in app code |
| Crash stack traces, device/app diagnostics | Firebase Crashlytics (Google) | Only if the app crashes | Stability monitoring / bug fixing |

## Data the app never collects
SMS/text messages, location, contacts, calendar, call logs, camera/microphone input, browsing history, files/media (beyond the one picked photo), health data, precise device identifiers read directly by app code, or any data for advertising purposes (no ad SDK is present).

## Bottom line
The vast majority of what this app handles — your entire financial picture (expenses, budgets, categories, income, city) plus your profile photo and app preferences — **never leaves your device**. The only things that do leave the device are your name/email (once, at sign-in, to Google/Firebase) and automatic Firebase Analytics/Crashlytics diagnostics.
