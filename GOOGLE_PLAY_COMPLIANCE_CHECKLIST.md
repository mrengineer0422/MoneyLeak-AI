# Google Play Compliance Checklist — MoneyLeak AI

Derived from direct code review plus the earlier Phase 3/4 audits (`FIREBASE_PRODUCTION_CHECKLIST.md`, `PLAY_POLICY_COMPLIANCE_REPORT.md`). Each item is marked with what's already true in the code vs. what requires action from you in Play Console or elsewhere — nothing here assumes a feature that doesn't exist.

**Updated 2026-07-29:** `READ_SMS` and the entire SMS-scanning feature have been removed (see `CHANGELOG.md`). This resolves the highest-risk item this checklist previously flagged as open.

## Already true, verified in code
- ✅ **Zero Restricted Permissions declared.** Only runtime permission is `POST_NOTIFICATIONS` (budget alerts); no `READ_SMS`, `RECEIVE_SMS`, storage, or other restricted permission requested.
- ✅ Profile photo uses the permission-less system Photo Picker — no storage permission needed.
- ✅ No advertising SDK, no data broker SDK, no undisclosed tracking library present.
- ✅ No custom backend/HTTP client exists — the only network egress is Firebase Auth/Analytics/Crashlytics.
- ✅ App is signed with a real release keystore (`keystore.properties`, gitignored correctly) — verified working in Phase 1/2, re-verified after SMS removal (`assembleRelease`/`bundleRelease` both succeed).
- ✅ Individual expense deletion exists in-app.
- ✅ "Sign out" (session-only) and "Delete profile" (data-clearing) are both implemented and distinct.

## Developer action required — Store listing / Console setup
| Item | What to do |
|---|---|
| **Privacy Policy URL** | Host `PRIVACY_POLICY.md` (fill in the bracketed placeholders first) at a public URL, then add it in Play Console > App content > Privacy Policy. |
| **Data Safety form** | Fill in Play Console > App content > Data safety using `DATA_SAFETY_DOCUMENTATION.md` as the source of truth. Pay special attention to the "data deletion" question — current code only supports partial deletion (see that doc, §4). |
| **Permissions Declaration Form** | **No longer needed.** `READ_SMS` has been removed from the app, so Play Console's SMS/Call Log Permissions Declaration Form does not apply to this submission. |
| **Target audience & content rating** | Not determinable from code — you must complete Play Console's questionnaire based on your actual intended audience (the Privacy Policy's Children's Privacy section needs this decision too). |
| **Ads declaration** | No ad SDK exists in code — declare "No ads" unless you plan to add one, in which case this whole checklist needs re-review. |
| **App access** | If any screen requires login credentials Google's reviewers can't obtain themselves (e.g., Google Sign-In only, no test/demo account), provide login instructions or a test account in the "App access" section, since reviewers need a way in. |
| **Account/data deletion path** | Google Play policy expects an accessible way for users to request deletion of their account and associated data if the app supports account creation (it does, via Firebase Auth). Current code has no in-app Firebase Auth account-deletion feature. Either add one, or document a support-request-based deletion process, before submission. |

## Firebase Console action required (carried over from Phase 3)
See `FIREBASE_PRODUCTION_CHECKLIST.md` in full. Summary: enable the Google sign-in provider, register the **release** keystore's SHA-1 (not just the debug one), verify the OAuth consent screen, and confirm the Firebase API key is restricted to this app.

## Product decision required
- ~~`READ_SMS` removal~~ — **Done.** Removed 2026-07-29; this was the single biggest rejection risk identified in this app.
- **Full data-wipe feature**: consider adding a genuine "delete all my data" action if you want to answer "Yes" (not "Some data") to Play's data-deletion question.
- **Analytics/Crashlytics opt-out**: currently no user-facing toggle exists to disable Firebase Analytics/Crashlytics collection specifically (the existing Settings toggles control app features, not SDK data collection). Consider whether your target market/regulatory environment (e.g., GDPR-covered users) requires one.

## Explicitly out of scope for this checklist (per your instruction not to invent features)
No new code was written to satisfy any item above — this is a checklist of gaps, not a set of implemented fixes. Let me know which of these you'd like implemented.
