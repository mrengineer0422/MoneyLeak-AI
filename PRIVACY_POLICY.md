# Privacy Policy — MoneyLeak AI

**Effective date:** July 29, 2026
**Developer/Contact:** [INSERT DEVELOPER OR COMPANY NAME] — [INSERT SUPPORT EMAIL]

*Only the developer name and support email below remain as placeholders — everything else in this document is final and ready to publish. Replace those two bracketed items with your real details, then this policy is host-ready as-is.*

This Privacy Policy describes how MoneyLeak AI ("the App") handles information. It is generated directly from the App's current source code and describes only functionality that actually exists in the App today.

---

## 1. Summary

MoneyLeak AI is a personal expense-tracking app. Your financial data — expenses, budgets, categories, and profile details — is stored **locally on your device**. The App does not operate its own backend server and does not sell or share your financial data with advertisers or data brokers. The only outside services the App communicates with are Google's Firebase services, used for sign-in, crash reporting, and basic app-usage analytics.

## 2. Information We Collect

### 2.1 Information you provide directly
- **Name, email** — either typed manually during sign-up, or provided by your Google Account when you use "Continue with Google."
- **City, monthly income, salary credit day, preferred currency** — entered by you in your profile to personalize budgets and dashboard calculations.
- **Profile photo (optional)** — a photo you choose from your device's photo picker. It is copied into the App's private storage on your device and is never uploaded anywhere.
- **Expense records** — merchant/note, category, amount, payment mode, and date, entered manually.
- **Budgets and categories** — the spending limits and categories you create.

### 2.2 Information collected automatically (via Google Firebase)
The App uses Firebase, a Google service, for three purposes:
- **Firebase Authentication** — when you sign in with Google, your name and email are sent to Firebase to verify your identity and establish a sign-in session.
- **Firebase Analytics** — collects standard, automatic app-usage and diagnostic information (such as app opens and basic device/session information) as provided by default by the Firebase Analytics SDK. The App does not instrument any custom analytics events beyond this default collection.
- **Firebase Crashlytics** — automatically collects crash reports and diagnostic information (such as stack traces and device information) if the App crashes, to help identify and fix bugs.

These are Google-operated services; Google's own privacy practices govern data once it reaches Firebase. See Google's Privacy Policy: https://policies.google.com/privacy

## 3. Information We Do Not Collect
The App does not request or use SMS, location, contacts, camera, microphone, calendar, call logs, or files/media storage permissions beyond the one-time photo picker interaction described above. The App has no advertising SDK and does not use your data for ad targeting.

## 4. How Your Information Is Stored
- Profile details, preference settings, and your session state are stored locally on your device using Android's DataStore.
- Expenses, budgets, and categories are stored locally on your device in a local (Room/SQLite) database.
- Your profile photo, if set, is stored as a private file on your device, accessible only to the App.
- None of the above (profile details, expenses, budgets, categories, photo) is transmitted to any server operated by the developer, because no such server exists. It stays on your device unless you back it up or transfer your device using Android's standard backup mechanisms.

## 5. How Your Information Is Used
- To calculate and display your dashboard, budgets, and spending insights.
- To personalize the app experience with your name, currency, and photo.
- Firebase Analytics/Crashlytics data is used only to understand app stability and basic usage, and to fix bugs.

## 6. Data Sharing
The App does not sell your personal or financial information. The App does not share your data with advertisers. The only data shared with a third party is the identity information sent to Firebase Authentication (Google) during sign-in, and the automatic diagnostic/analytics data described in Section 2.2, both of which are processed by Google as described in Google's Privacy Policy.

## 7. Data Retention and Deletion
- You can delete individual expenses at any time from within the App.
- The Settings screen offers a **"Delete profile"** action, which removes your saved name, email, city, income, salary day, currency preference, and profile photo from the device, and signs you out. **Note:** this does not currently delete your previously saved expenses, budgets, or categories from the device — those remain until you delete them individually or uninstall the App.
- The Settings screen also offers a **"Sign out"** action, which ends your session without deleting anything; signing back in restores your profile, expenses, and budgets as they were.
- Uninstalling the App removes all locally stored data (profile, expenses, budgets, categories, photo) from your device, subject to Android's own backup/restore behavior.
- Data held by Firebase (e.g., your Firebase Authentication account record) is retained by Google/Firebase according to Google's own retention practices; the App does not currently provide an in-app option to delete your underlying Firebase account. [DEVELOPER ACTION: decide and document how users can request deletion of their Firebase Authentication account, e.g., a support contact process.]

## 8. Children's Privacy
The App is not directed at children and does not knowingly collect personal information from children. [DEVELOPER ACTION: confirm target age range and update this section, and the Play Console "Target audience" declaration, accordingly.]

## 9. Security
Your profile, expense, budget, and category data resides in the App's private app storage/database on your device, which is sandboxed by Android from other apps. Communication with Firebase services uses Google's standard encrypted (HTTPS/TLS) channels.

## 10. Changes to This Policy
We may update this Privacy Policy from time to time to reflect changes in the App's functionality or for legal/regulatory reasons. Material changes will be reflected by an updated "Effective date" at the top of this document. We encourage you to review this policy periodically. Continued use of the App after a change takes effect constitutes acceptance of the revised policy.

## 11. Contact Us
If you have questions about this Privacy Policy, contact: [INSERT SUPPORT EMAIL]

---
*This document was generated from a direct review of the MoneyLeak AI source code and reflects only functionality present in the code at the time of writing. Bracketed [DEVELOPER ACTION]/[INSERT ...] items must be completed by the developer before publishing.*
