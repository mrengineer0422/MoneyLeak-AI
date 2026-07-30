# Permissions Explanation — MoneyLeak AI

Based on a direct review of `app/src/main/AndroidManifest.xml`. This is the **complete** list of permissions the app declares.

**Updated 2026-07-29:** `android.permission.READ_SMS` and the entire SMS-scanning feature have been removed from the codebase (see `CHANGELOG.md`). The app now declares zero Google Play Restricted Permissions.

## Declared permissions

### `android.permission.POST_NOTIFICATIONS`
- **What it's used for:** posts a local Android notification when saving an expense pushes a category's budget to Near-Limit or Exceeded (`BudgetAlertNotifier`).
- **Where in the code:** `data/notification/BudgetAlertNotifier.kt`, `feature/expense/presentation/AddExpenseViewModel.kt`.
- **User control:** requested at runtime only when the user turns on the "Budget alerts" toggle in Settings on API 33+; declining it just means alerts silently don't show — no other part of the app is affected.
- **Play Store classification:** a standard runtime permission, not a Restricted Permission — no declaration form required.

## Permissions the app does NOT declare or use
Verified absent from the manifest and not referenced anywhere in the codebase:
- `READ_SMS` / `RECEIVE_SMS` — removed; the app no longer reads or listens for SMS in any form. No broadcast receiver, no content-provider query against `content://sms/inbox`, no `domain/sms`, `data/sms`, or `feature/sms` packages remain.
- `READ_PHONE_STATE` — never declared or referenced.
- `READ_EXTERNAL_STORAGE` / `WRITE_EXTERNAL_STORAGE` / `READ_MEDIA_IMAGES` — the profile photo feature uses Android's permission-less system Photo Picker (`ActivityResultContracts.PickVisualMedia`), which grants temporary, scoped access to only the single photo the user selects, without requiring any storage permission.
- `CAMERA`, `RECORD_AUDIO`, `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION`, `READ_CONTACTS`, `READ_CALENDAR`, `READ_CALL_LOG` — none referenced anywhere in the codebase.
- `INTERNET` / `ACCESS_NETWORK_STATE` — not explicitly declared by the app, but effectively present in the final merged manifest via the Firebase/Play Services SDK dependencies (Firebase Auth, Analytics, Crashlytics, Credential Manager all require network access and declare this permission themselves; Android's manifest merger combines it in automatically).

## Outcome
With `READ_SMS` removed, the app declares **zero** Google Play Restricted Permissions. This eliminates the single highest Play Store rejection risk identified across `APP_REVIEW_REPORT.md`, `PLAY_POLICY_COMPLIANCE_REPORT.md`, and `RELEASE_BLOCKER_REPORT.md`.
