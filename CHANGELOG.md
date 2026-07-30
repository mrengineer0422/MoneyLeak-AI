# Changelog

All notable changes to MoneyLeak AI are documented in this file.

## [Unreleased] — 2026-07-29 — SMS Feature Removal (Play Policy Compliance)

Removed `android.permission.READ_SMS` and the entire SMS-scanning feature to eliminate the single highest Google Play rejection risk identified across `APP_REVIEW_REPORT.md`, `PLAY_POLICY_COMPLIANCE_REPORT.md`, and `RELEASE_BLOCKER_REPORT.md`. The app already provides a complete, fully working manual-entry workflow, so SMS scanning was a convenience feature, not core functionality — compliance was prioritized over keeping it. No unrelated functionality was touched; the app's architecture, manual expense entry, budgets, categories, insights, and existing user data are all preserved unchanged.

### Removed
- **`android.permission.READ_SMS` from `AndroidManifest.xml`** — the app now declares zero Google Play Restricted Permissions.
- **The entire SMS feature slice**, 13 files across 4 packages: `domain/sms/` (`SmsParser`, `SmsExpenseDetector`, `SensitiveSmsFilter`, `CategoryDetector`, `MerchantRecognizer`, `DuplicateChecker`, `ParsedSmsExpense`), `data/sms/SmsScanWorker.kt` (the `@HiltWorker` that read `content://sms/inbox`), `feature/sms/presentation/` (`SmsScannerScreen`, `SmsScannerViewModel`), and their unit tests (`SmsParserTest`, `SensitiveSmsFilterTest`, `SmsExpenseDetectorTest`).
- **The SMS Scanner nav destination** and its Settings entry point ("Scan SMS expenses"), and the "UPI and bank SMS detection" Settings toggle (`AppSettings.smsTrackingEnabled` and its DataStore key).
- **`WorkManager` entirely** — `SmsScanWorker` was its only consumer in this codebase. Removed `provideWorkManager()` from `AppModule`, the `HiltWorkerFactory`/`Configuration.Provider` wiring from `MoneyLeakAiApplication`, the now-orphaned `WorkManagerInitializer` manifest override, and the `androidx.work:work-runtime-ktx` / `androidx.hilt:hilt-work` Gradle dependencies.
- **`ExpenseRepository.existsBySourceHash()` / `updateUncategorizedExpenseCategoryBySourceHash()`** (interface, Room implementation, and DAO query) — these existed solely to support SMS duplicate-detection during scanning; no other caller remained after the scanner was removed.

### Preserved (deliberately not touched)
- **`Expense.sourceHash` column and the `MIGRATION_2_3` schema migration** — this is historical data provenance for any expenses a user already imported via SMS before this release. Dropping it would require a destructive schema change and would erase how existing users' past transactions are labeled. Only the ability to *create new* SMS-sourced expenses was removed.
- **The `ExpenseSourceFilter.Sms`/`Manual` filter and the CSV export's "Source" column** — these read the existing `sourceHash` field and carry no permission requirement of their own; removing them would have discarded working, policy-neutral functionality outside this task's scope.
- **`POST_NOTIFICATIONS` permission and `BudgetAlertNotifier`** — entirely unrelated to SMS (budget-alert notifications).

### Fixed
- Two empty-state copy strings (Dashboard, Transactions) that invited users to "scan SMS" — reworded to only reference manual entry, since that button/screen no longer exists.
- Removed the now-unused `xmlns:tools` namespace declaration from `AndroidManifest.xml` (its only use was the `WorkManagerInitializer` override, also removed).

### Documentation
- `PRIVACY_POLICY.md` + `privacy-policy.html` — removed the "Information read from your device (SMS)" section and all SMS references; renumbered subsequent sections; bumped effective date to July 29, 2026.
- `DATA_SAFETY_DOCUMENTATION.md` — removed the "SMS messages" data-type row; updated collection/optionality sections.
- `PERMISSIONS_EXPLANATION.md` — rewritten: documents `POST_NOTIFICATIONS` as the sole declared permission; confirms zero Restricted Permissions remain.
- `USER_DATA_COLLECTION_SUMMARY.md` — removed the `smsTrackingEnabled` field row and the SMS "data read but not stored" entry.
- `GOOGLE_PLAY_COMPLIANCE_CHECKLIST.md` — marked the `READ_SMS` removal decision as done; noted the Permissions Declaration Form no longer applies.
- `THIRD_PARTY_SDK_LIST.md` — removed the WorkManager row and `hilt-work` reference.

### Verified
- `:app:compileDebugKotlin` — clean compile, no unresolved references after deletion.
- `:app:testDebugUnitTest` and `:app:assembleDebug` — both succeed (all remaining tests were SMS-only and were removed with the feature; zero unit tests currently exist in the project as a result — see Risk Assessment in the removal report).
- `:app:assembleRelease` and `:app:bundleRelease` — both succeed, producing a signed release APK/AAB.
- Merged release manifest inspected directly: confirms zero restricted permissions declared (`POST_NOTIFICATIONS` plus standard Firebase/Play-Services-contributed permissions only).

## [Unreleased] — 2026-07-28 — Feature Completion Pass

Every placeholder, dead button/menu row, and non-functional toggle identified in `APP_REVIEW_REPORT.md` was either fully implemented or removed — nothing was left half-finished. Full detail in `FEATURE_COMPLETION_REPORT.md`. Compiled after every individual change; full test suite and a debug + release (APK + AAB) build verified at the end.

### Added
- **Real Insights screen** (`feature/insight/presentation/`) — money health score, month-over-month spend comparison, category movers, and budget risks, all computed from real expense/budget data. Replaces the old "coming soon" placeholder tab.
- **Category management** — add custom categories (name/icon/color) and delete them from `CategoryListScreen`; defaults are protected at the database layer, not just in the UI.
- **CSV export** ("Export monthly report" in Settings) — exports the current month's expenses via `MediaStore.Downloads` (API 29+) or the app's own external files dir (API 24–28 fallback), no storage permission required either way.
- **Privacy & Data Controls screen** — an accurate data-handling summary plus a genuine "delete all my data" action that wipes every expense, budget, and category, not just profile fields (closes a gap flagged in `DATA_SAFETY_DOCUMENTATION.md`).
- **Real budget-alert notifications** — saving an expense that pushes a category's budget to Near-Limit/Exceeded now posts an actual Android notification (`data/notification/BudgetAlertNotifier.kt`), gated behind a runtime `POST_NOTIFICATIONS` permission request on API 33+.
- **Dashboard category tile → Transactions filter** — tapping a spending-category tile on the Dashboard now opens Transactions pre-filtered to that category (wires up `ExpenseListViewModel.applyQuickCategory()`, which previously had zero callers anywhere).

### Removed
- **"Weekly money digest" toggle** — removed entirely (`AppSettings`, `AppSettingsRepository`, DataStore key, and the Settings UI row). It never sent anything; unlike budget alerts, a trustworthy periodic digest needs a scheduled background job this environment can't verify fires reliably, so it was removed rather than shipped half-working.

### Fixed
- A test fake (`FakeExpenseRepository` in `SmsExpenseDetectorTest.kt`) needed a new `deleteAllExpenses()` override after `ExpenseRepository` gained that method — fixed, full test suite passes.

## [Unreleased] — 2026-07-28 — Release Blocker Pass

Release-engineering pass focused exclusively on Play Store publishability. No architecture changes, refactoring, or feature work. Full detail in `RELEASE_BLOCKER_REPORT.md`.

### Added
- Adaptive launcher icon (API 26+) via `mipmap-anydpi-v26/ic_launcher.xml` / `ic_launcher_round.xml`, backed by `drawable/ic_launcher_background.xml` and `drawable/ic_launcher_foreground.xml`.
- Legacy launcher icon raster resources for all densities (`mipmap-mdpi` through `mipmap-xxxhdpi`, square + round variants) for devices below API 26.
- `store-assets/play_store_icon_512.png` — 512×512 hi-res icon for the Play Console store listing upload.
- `privacy-policy.html` — a complete, self-contained, host-ready static privacy policy page (light/dark aware), ready to upload to any static host for the Play Console Privacy Policy URL requirement.

### Fixed
- `AndroidManifest.xml` had no `android:icon`/`android:roundIcon` at all — the app previously had no launcher icon whatsoever. Now wired to the new adaptive icon.
- `app/google-services.json` had an unstaged change in the working tree (the release keystore's SHA-1 had been registered in Firebase Console but the updated file was never `git add`ed) — re-staged so the fix isn't lost. Confirmed both debug and release SHA-1s are now present and both build variants resolve `default_web_client_id` correctly.

### Documentation
- `PRIVACY_POLICY.md` — filled in the effective date and the "Changes to This Policy" clause; only the developer name/support email placeholders remain, by necessity.
- `DATA_SAFETY_DOCUMENTATION.md` — re-verified against current code, confirmed still accurate; added a cross-reference note for the pending `READ_SMS` decision.
- Added `RELEASE_BLOCKER_REPORT.md` — full status of every Priority 1 release blocker from `APP_REVIEW_REPORT.md`.

### Decided, not yet executed
- **`READ_SMS` permission**: recommendation is to remove it before release (high Play Store rejection risk, confirmed in `PLAY_POLICY_COMPLIANCE_REPORT.md` and re-confirmed here). Not removed in this pass — awaiting explicit confirmation since it means dropping a working feature, not just a permission line. See `RELEASE_BLOCKER_REPORT.md` Task 6 for the exact file list this would touch.

### Verified (no code change needed)
- Release build (`assembleRelease`) and App Bundle (`bundleRelease`) both build successfully with the above changes.
- Release APK signature re-verified via `apksigner` — signed with the correct release key, SHA-1 matching what's now registered in Firebase.
- `versionCode = 1`, `versionName = "1.0"` — correct for a first submission.

---

## Earlier engagement history (pre-dates this changelog)

The following work was completed in prior sessions before this file was created, and is documented in their respective reports rather than as dated entries here:
- Android SDK upgrade to `targetSdk`/`compileSdk 36`, including edge-to-edge display and predictive back handling.
- Release signing configuration via `keystore.properties` (gitignored) and a working release `signingConfig`.
- Firebase Authentication + Google Sign-In implementation via the modern Credential Manager API (`data/auth/GoogleAuthService.kt`).
- Fixed 3 High-priority bugs from the QA audit: SMS dedupe hash cleared on expense edit, paise truncated on expense edit, a malformed dark-theme color value.
- Added profile photo support (system Photo Picker, no storage permission required) and a real Sign Out flow that preserves all local data (previously only a destructive "Delete profile" existed).
- Produced the full compliance/documentation set: `QA_AUDIT_REPORT.md`, `PLAY_POLICY_COMPLIANCE_REPORT.md`, `FIREBASE_PRODUCTION_CHECKLIST.md`, `PRIVACY_POLICY.md`, `DATA_SAFETY_DOCUMENTATION.md`, `PERMISSIONS_EXPLANATION.md`, `THIRD_PARTY_SDK_LIST.md`, `USER_DATA_COLLECTION_SUMMARY.md`, `GOOGLE_PLAY_COMPLIANCE_CHECKLIST.md`, `STORE_LISTING_ASSETS.md`, and `APP_REVIEW_REPORT.md`.
