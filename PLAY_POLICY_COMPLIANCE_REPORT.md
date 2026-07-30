# Play Policy Compliance Report — MoneyLeak AI

Audit date: 2026-07-27. Read-only analysis; no code changes made.

## Permissions Declared (AndroidManifest.xml)

Only one app-declared permission exists:

```xml
<uses-permission android:name="android.permission.READ_SMS" />
```

No `RECEIVE_SMS`, no storage permissions (`READ_EXTERNAL_STORAGE`/`WRITE_EXTERNAL_STORAGE`/`READ_MEDIA_*`), and no `POST_NOTIFICATIONS` are declared anywhere in the manifest or merged in from app code. (Play services / Firebase / AndroidX libraries may merge their own permissions like `INTERNET` at build time — not app-declared, not in scope of this audit.)

## Actual Runtime Usage

- **READ_SMS** — genuinely used. `SmsScanWorker` (`data/sms/SmsScanWorker.kt`) runs as a one-time WorkManager job that queries `content://sms/inbox` directly via `ContentResolver` (lines 36-42) and checks `READ_SMS` is granted before running (line 95-100). Results feed `SmsExpenseDetector` → `SmsParser`, `CategoryDetector`, `MerchantRecognizer`, `DuplicateChecker`, `SensitiveSmsFilter` (all in `domain/sms/`) to auto-detect and save bank/UPI transaction SMS as expenses. This is an **on-demand poll of existing inbox messages**, not a live broadcast listener.
- **RECEIVE_SMS** — not declared, not used. There is no `BroadcastReceiver` for incoming SMS anywhere in the codebase. The feature only reads existing inbox history when the user triggers a scan.
- **Storage permissions** — not declared, not used. `AppSettings.profilePhotoUri` and `AppSettingsRepository.setProfilePhotoUri()` exist as a data field/setter, but grepping the entire `feature/` tree found **no caller** — no photo picker, no `ActivityResultContracts`, no UI wired to it. It's dead code from a permissions standpoint; no storage permission is needed for anything currently implemented.
- **Notifications** — not declared, not used. `CheckBudgetAlertUseCase` only computes an in-app enum (`Safe`/`NearLimit`/`Exceeded`) for the Budget screen UI; there is no `NotificationManager`/`NotificationCompat` call anywhere. The "Budget alerts" and "Weekly digest" settings toggles currently gate nothing beyond stored booleans — no system notification is ever posted, so `POST_NOTIFICATIONS` is correctly not requested.

## 1. Permissions Required for Current Functionality

None are strictly required for the app to function as a manual expense tracker (add/edit/view expenses, budgets, categories, dashboard, Google/basic sign-in all work without any dangerous permission). **READ_SMS is the only permission in play, and it is required only for the optional SMS auto-detection feature.**

## 2. Permissions Declared but Unused/Removable

- None are declared-but-dead at the manifest level (only READ_SMS is declared, and it is used).
- Note for cleanup awareness (not a manifest issue): `profilePhotoUri` plumbing (DataStore field + repository setter) is unused dead code with no UI — unrelated to permissions but flagged since it looked permission-adjacent.

## 3. Rejection Risk Assessment

**READ_SMS carries high, well-documented Google Play rejection risk for this app.**

SMS/Call Log access falls under Play's **Restricted Permissions policy**. To publish with `READ_SMS`, Play Console requires completing a **Permissions Declaration Form** justifying the permission as core to the app's function, and Google restricts approval to a narrow allow-list of use cases — primarily:
- The app is the user's **default SMS handler**, or
- The app is the user's **default Assistant/Dialer** app performing directly related functions.

A finance/expense-tracker app parsing transactional SMS to auto-log expenses is **not** on Google's approved core-use list. This exact pattern (expense trackers reading SMS to detect bank transactions) is one of the most commonly cited real-world Play rejection reasons for finance apps, because:
- The app is not a default SMS/dialer handler.
- A non-SMS alternative clearly exists (manual entry, which this app already has as its primary flow).
- SMS content is considered highly sensitive user data, and Google's reviewers apply a strict "is this the only way to achieve this" test — which this app fails, since manual expense entry is already fully implemented.

Risk level: **High probability of rejection or forced feature removal** if submitted with `READ_SMS` declared, unless MoneyLeak AI intends to become a default SMS handler (unlikely/undesirable for a finance app).

Everything else (Google Sign-In, DataStore, Room, WorkManager for non-SMS tasks, Firebase Analytics/Auth/Crashlytics) carries no restricted-permission exposure.

## 4. Recommendation: Remove READ_SMS for V1

**Recommended: remove `READ_SMS` and ship V1 as a manual-entry (+ Google Sign-In) expense tracker.** The app already has a complete, working manual add/edit expense flow that does not depend on SMS at all — SMS auto-detection is strictly additive, not core.

**What would be lost if removed:**
- `SmsScanWorker` (`data/sms/SmsScanWorker.kt`) — the WorkManager job itself would need to be disabled/removed; it would immediately fail its permission check (`Result.failure`) if left in place without the manifest permission.
- The entire `domain/sms/` detection pipeline (`SmsParser`, `SmsExpenseDetector`, `CategoryDetector`, `MerchantRecognizer`, `DuplicateChecker`, `SensitiveSmsFilter`, `ParsedSmsExpense`) — becomes unreachable/dead code (though the parsing unit tests would still pass in isolation since they don't touch the manifest permission).
- The **SMS Scanner screen** (`feature/sms/presentation/SmsScannerScreen.kt` + its ViewModel) and its nav entry point (`MoneyLeakDestination.SmsScanner`) — would need to be hidden or removed from the UI, since triggering a scan without the permission granted would just surface a failure state.
- The **"SMS tracking" toggle** in Settings (`smsTrackingEnabled` in `AppSettings`) — would become inert and should be removed or hidden alongside the above.
- All expenses would need to be entered manually (already the primary, fully-functional flow) or added later as a phase-2 feature once the app has an established base and a stronger justification (e.g., becoming a default SMS handler, or Google revises policy for this use case).

No other permission changes are recommended — there is nothing else to remove, and nothing else needs to be added for currently-implemented functionality.
