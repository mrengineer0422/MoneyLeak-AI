# MoneyLeak AI Release Readiness Document

Last updated: July 21, 2026

Project path:

```text
C:\pritam\Android\expense tracker
```

## 1. Current Product Status

MoneyLeak AI is now a working Android expense-tracking app with local profile setup, dashboard insights, transaction tracking, budgets, settings, SMS scanning support, and an upgraded mobile UI inspired by the supplied reference screens.

The app can currently be built as a debug APK and the existing unit tests pass.

Verified commands:

```text
.\gradlew.bat assembleDebug
.\gradlew.bat testDebugUnitTest
```

Latest debug APK path:

```text
app\build\outputs\apk\debug\app-debug.apk
```

## 2. What We Have Achieved

### 2.1 App Foundation

Completed:

- Android project is set up with Kotlin, Jetpack Compose, Hilt, Room, DataStore, WorkManager, and Navigation Compose.
- Clean architecture style is already present with `data`, `domain`, `di`, `feature`, and `ui` packages.
- Room database and DAOs exist for expenses, categories, and budgets.
- DataStore is used for local app settings and profile/account information.
- Existing unit tests pass.

### 2.2 Login and Profile Flow

Completed:

- App now starts with a login/sign-up screen.
- User can sign up using basic details:
  - Name
  - Email
  - City
  - Monthly income
  - Salary credit day
- Account/profile data is saved locally using DataStore.
- Dashboard and Settings read the same saved profile.
- Settings profile displays:
  - Name
  - Email
  - Sign-in method
  - City
  - Monthly income
  - Salary credit day
  - Currency
- Deleting/signing out clears local profile data and returns the user to login.

### 2.3 Google Sign-In Code

Completed in code:

- Firebase Auth dependency added.
- Android Credential Manager dependency added.
- Google ID dependency added.
- `GoogleAuthService` created.
- Google Sign-In button now calls the real Google Sign-In flow.
- Firebase user name/email are saved into the same local profile model.
- Firebase sign-out and Credential Manager state clearing are wired into profile deletion/sign-out.
- App shows a readable config error instead of crashing if Firebase config is missing.

Not yet completed externally:

- `app/google-services.json` is not added yet.
- Firebase Authentication Google provider still needs to be enabled.
- SHA-1 fingerprint still needs to be added in Firebase.
- Runtime testing of Google login is pending.

### 2.4 Dashboard / Home

Completed:

- Dashboard is data-backed through Room expenses and DataStore profile/settings.
- Monthly income comes from the saved profile.
- Monthly expense, top category, top merchant, leakage, category summaries, and recent expenses are calculated.
- Home screen UI was redesigned with:
  - Greeting using the signed-in user's name
  - Teal balance summary card
  - Income/spent/leak stat tiles
  - Spending overview tiles
  - Recent transaction rows

### 2.5 Transactions

Completed:

- Transactions screen shows expenses from Room.
- Supports filters/search:
  - Search by merchant or note
  - Monthly/weekly period selector
  - Category filter
  - Payment filter
  - Source filter
  - Need-review filter
- Add expense floating action button exists.
- Edit and delete transaction actions exist.
- UI was polished toward the reference style.

### 2.6 Budgets

Completed:

- Budget list screen exists and is backed by app data.
- Add budget navigation exists.
- Category list navigation exists.
- Budget overview shows spent amount, limit, usage percentage, and alert status.
- Empty budget screen was redesigned with centered illustration-style UI and create-budget CTA.

### 2.7 Settings

Completed:

- Profile/account section exists.
- Settings toggles exist:
  - SMS tracking
  - Budget alerts
  - Weekly digest
- SMS scanner navigation exists.
- Settings UI was redesigned with account card style and avatar.

### 2.8 SMS Expense Scanning

Completed at app level:

- `READ_SMS` permission is declared.
- SMS scanning feature and worker exist.
- SMS parser, detector, duplicate checker, merchant recognizer, category detector, and sensitive SMS filter exist.
- Unit tests exist for SMS parsing/filtering behavior.

Important release note:

- SMS access is sensitive on Google Play. This will require careful policy review, user disclosure, and potentially a strong justification. If SMS scanning is not essential for first release, consider making it optional or delaying it.

### 2.9 UI/UX Improvements

Completed:

- App theme was refreshed with a cleaner teal/white/soft gray palette.
- Top bar now uses a clean white header and profile avatar.
- Bottom navigation now uses 5 tabs:
  - Home
  - Activity
  - Budget
  - Insights
  - Settings
- Icons replaced dot indicators in bottom navigation.
- Home, Transactions, Budget, Insights, Subscriptions, and Settings received visual polish.

## 3. What Is Still Pending Before Release

### 3.1 Firebase / Google Sign-In Setup

Pending:

- Create or open Firebase project.
- Register Android app using package:

```text
com.example.moneyleakai
```

- Download `google-services.json`.
- Place it here:

```text
C:\pritam\Android\expense tracker\app\google-services.json
```

- Enable Google provider:

```text
Firebase Console > Authentication > Sign-in method > Google > Enable
```

- Add SHA-1 certificate fingerprint in Firebase.
- Rebuild and test Google Sign-In on a real device or emulator with Google Play Services.

### 3.2 Release Build Configuration

Pending:

- Create release keystore/upload key.
- Configure release signing safely.
- Build Android App Bundle:

```text
.\gradlew.bat bundleRelease
```

- Do not publish debug APK. Google Play release should use a signed release AAB.
- Store keystore passwords outside source control.

### 3.3 Target SDK Update

Current project state:

- `compileSdk = 36`
- `targetSdk = 34`

Pending:

- Update `targetSdk` before release planning.
- Official Google Play requirement says that starting August 31, 2026, new apps and app updates must target Android 16 / API 36 or higher.
- Since this app is being prepared on July 21, 2026, updating to target SDK 36 now is the safer release path.

### 3.4 App Identity and Branding

Pending:

- Final app name confirmation.
- Launcher icon.
- Adaptive icon.
- Splash screen polish.
- App short description.
- App full Play Store description.
- Screenshots for Play Store listing.
- Feature graphic, if needed.
- Support email.
- Website or support page, if available.

### 3.5 Privacy, Data Safety, and Policy

Pending:

- Privacy policy URL.
- Play Console Data Safety form.
- Explanation of data collected/stored:
  - Name
  - Email
  - City
  - Income
  - Expenses
  - Budgets
  - SMS-derived transaction data, if SMS scanner is released
- Explain whether data stays local or is sent to servers.
- If Firebase Auth is enabled, disclose account/authentication data handling.
- Add in-app explanation before requesting SMS permission.
- Add a clear way to delete local profile/data.

### 3.6 SMS Permission Review

Pending:

- Decide whether SMS scanning ships in v1.
- If shipping SMS scanning:
  - Explain why SMS access is core to the app.
  - Request permission only when user opens SMS scanner.
  - Show clear pre-permission disclosure.
  - Ensure no sensitive OTP/password messages are stored.
  - Confirm Google Play policy eligibility.
- If not shipping SMS scanning:
  - Remove or hide SMS scanner from production build.
  - Remove `READ_SMS` permission before Play submission.

Recommendation:

- For first public release, strongly consider launching without SMS permission unless the policy justification is fully ready.

### 3.7 Security Hardening

Pending:

- Confirm no secrets are committed.
- Add `google-services.json` carefully. It is usually included in Android app repos, but avoid committing unrelated private keys or keystores.
- Keep release keystore outside Git.
- Confirm local profile deletion clears stored profile/account data.
- Consider app lock/biometric lock for financial data in a later version.

### 3.8 User Experience Gaps

Pending:

- Dedicated logout button separate from destructive "delete profile".
- Better onboarding after Google Sign-In because Google gives name/email but not city/income.
- Profile photo from Google account.
- Empty states for all screens with clear actions.
- Confirmation messages after save/update/delete operations.
- Better first-run sample guidance without hardcoded fake data.
- Better loading states where data is being collected.
- Better error copy for failed Google login.

### 3.9 Functional Gaps for End Users

Pending or needs deeper QA:

- Full add/edit expense journey.
- Budget creation/edit/delete journey.
- Category management journey.
- Export monthly report.
- Privacy/data controls screen.
- Weekly digest behavior.
- Budget alert notification behavior.
- SMS scan permission and scanner UX.
- Subscription detection from real expenses/SMS data.
- Insights should eventually be calculated from real user data, not static local examples.

### 3.10 Testing Needed

Pending:

- Manual QA on emulator and real Android device.
- Test first install:
  - Basic sign-up
  - Dashboard load
  - Profile display
  - Sign out/delete profile
- Test Google Sign-In after Firebase setup.
- Test add/edit/delete expenses.
- Test budget creation and alerts.
- Test app restart persistence.
- Test dark mode or lock app to light mode intentionally.
- Test small-screen devices.
- Test large-screen devices.
- Test poor/no internet behavior for Google Sign-In.
- Test SMS permission denial.
- Test Play pre-launch report once uploaded.

### 3.11 Production Observability

Partially present:

- Firebase Crashlytics dependency exists and plugin is conditionally applied when `google-services.json` exists.

Pending:

- Confirm Crashlytics initializes correctly after Firebase config is added.
- Confirm Firebase Analytics events, if needed.
- Add meaningful logs/events only if useful and privacy-safe.

### 3.12 Play Console Release Steps

Pending:

- Create Play Console app.
- Complete app access declaration.
- Complete ads declaration.
- Complete content rating questionnaire.
- Complete target audience declaration.
- Complete data safety form.
- Upload privacy policy URL.
- Upload signed AAB.
- Run internal testing.
- Run closed testing if required by account type.
- Resolve Play Console warnings/errors.
- Review pre-launch report.
- Promote to production.

Official Play testing note:

- Google says testing helps catch technical and UX issues before production.
- Personal developer accounts created after November 13, 2023 may have specific testing requirements before production release.

## 4. Recommended Release Roadmap

### Phase A: Stabilize MVP

Goal:

- Make the app useful without relying on incomplete production services.

Tasks:

- Finish basic local sign-up/profile flow QA.
- Confirm Dashboard uses real user data.
- Confirm expense add/list/edit/delete is stable.
- Confirm budgets can be created and tracked.
- Hide or polish features that are not production-ready.
- Decide whether SMS scanning ships in v1.

### Phase B: Complete Firebase Auth

Goal:

- Make Google Sign-In work end-to-end.

Tasks:

- Add `google-services.json`.
- Enable Firebase Google provider.
- Add SHA-1 fingerprint.
- Test Google Sign-In.
- Confirm Firebase sign-out.
- Show Google account name/email in Settings.
- Add profile completion prompt after Google Sign-In.

### Phase C: Prepare Play Release

Goal:

- Generate a production-ready app bundle.

Tasks:

- Update `targetSdk` to 36.
- Create release keystore.
- Configure release signing.
- Build `bundleRelease`.
- Test release build on device.
- Confirm no debug-only behavior.

### Phase D: Compliance and Store Listing

Goal:

- Avoid Play Console rejection.

Tasks:

- Privacy policy.
- Data Safety form.
- Content rating.
- SMS permission justification or remove SMS permission.
- Store screenshots.
- App description.
- Support contact.

### Phase E: Testing Track

Goal:

- Validate with real users.

Tasks:

- Internal test with 5-20 users.
- Fix crashes and UX issues.
- Closed test if required.
- Review pre-launch report.
- Prepare production rollout.

## 5. Suggested MVP Release Scope

Recommended for first public release:

- Basic sign-up/profile.
- Google Sign-In after Firebase setup.
- Dashboard.
- Manual expense tracking.
- Transaction search/filter.
- Budgets.
- Settings.
- Local data persistence.

Consider delaying:

- SMS scanning, unless policy and UX are fully ready.
- Export monthly report.
- Advanced AI suggestions.
- Subscription auto-detection.
- Cloud sync.
- Profile photo.
- Push notifications.

## 6. Highest-Risk Items

1. SMS permission

   This is the biggest Play policy risk. If not essential for launch, remove/hide it for v1.

2. Target SDK

   Current `targetSdk = 34`. Update to API 36 before release planning because the August 31, 2026 Google Play requirement is close.

3. Google Sign-In setup

   Code exists, but it will not work at runtime until Firebase setup is completed.

4. Release signing

   Debug APK cannot be published. A signed release AAB is required.

5. Privacy policy and Data Safety

   The app handles financial/profile data. The privacy explanation must be clear.

## 7. Current Release Readiness Estimate

Approximate status:

- Core app architecture: 75%
- Basic login/profile: 85%
- Google Sign-In: 60% because code exists but Firebase setup is pending
- Dashboard: 75%
- Transactions: 75%
- Budgets: 65%
- Settings: 70%
- SMS scanning: 50% because policy/permission readiness is pending
- Play Store readiness: 25%
- Production release readiness overall: 55%

## 8. Immediate Next Actions

Recommended next steps in order:

1. Add Firebase `google-services.json`.
2. Enable Google Authentication and add SHA-1.
3. Test Google Sign-In on device.
4. Update `targetSdk` to 36 and fix any behavior changes.
5. Decide whether SMS scanning is included in v1.
6. Create release keystore and signed AAB.
7. Write privacy policy and complete Data Safety form.
8. Run internal test release from Play Console.

## 9. Official References

- Google Play target API requirements: https://developer.android.com/google/play/requirements/target-sdk
- Android app signing: https://developer.android.com/studio/publish/app-signing
- Android command-line release builds: https://developer.android.com/build/building-cmdline
- Play Console testing tracks: https://support.google.com/googleplay/android-developer/answer/9845334
- Firebase Android setup: https://firebase.google.com/docs/android/setup
- Firebase Google Sign-In: https://firebase.google.com/docs/auth/android/google-signin
