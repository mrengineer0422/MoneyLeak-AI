# Firebase Console — Manual Production Checklist

Code-side Google Sign-In implementation is verified working. These steps must be done manually in Firebase Console / Google Cloud Console before production release — none can be automated from the codebase.

- [ ] **Enable Google sign-in provider**
  Firebase Console → Authentication → Sign-in method → Google → Enable.

- [ ] **Register the release keystore's SHA-1**
  Firebase Console → Project Settings → Your apps → Android app (`com.example.moneyleakai`) → Add fingerprint:
  `77:69:B4:85:BC:D2:3F:98:95:C4:05:10:A2:1F:25:D2:25:E3:83:69`
  (Debug SHA-1 `75:3D:7A:72:5F:A8:75:29:82:CE:21:A2:72:F3:CB:CA:27:3A:2C:EB` is already registered.)

- [ ] **Re-download `google-services.json` after adding the fingerprint**
  Replace `app/google-services.json` with the freshly downloaded copy so it contains both SHA-1 entries, then commit it.

- [ ] **Verify OAuth consent screen**
  Google Cloud Console (same project) → APIs & Services → OAuth consent screen → confirm support email, app name, and logo are set correctly for production.

- [ ] **Check API key restrictions**
  Google Cloud Console → APIs & Services → Credentials → key `AIzaSy...tmj0` → confirm it is restricted to Android apps with package name `com.example.moneyleakai` and the registered SHA-1s (not left unrestricted).

- [ ] **Test Google Sign-In end-to-end on a real device/emulator with Play Services**
  - First-time sign-in (full account picker path).
  - Returning-user sign-in (silent/auto-select path).
  - Sign-out and re-sign-in.

- [ ] **Register teammates' debug SHA-1s**
  Any other developer building debug variants needs their local debug keystore's SHA-1 added the same way, or Google Sign-In will fail for them with DEVELOPER_ERROR.
