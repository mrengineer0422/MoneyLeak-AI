---
name: run-moneyleakai
description: Build, install, launch, and drive MoneyLeak AI (the Android app in this repo) on an emulator. Use when asked to run the app, start the emulator, screenshot its UI, smoke-test a feature, or interact with the running app.
---

MoneyLeak AI is a single-module Android app (Jetpack Compose, `applicationId com.example.moneyleakai`). There is no browser and no CLI surface — the only way to drive it is a real Android emulator plus `adb`. This skill's driver, `.claude/skills/run-moneyleakai/driver.sh`, wraps every `adb`/`emulator` step that turned out to have a sharp edge on this machine (Windows + Git Bash). Use it instead of raw `adb` calls.

All paths below are relative to the repo root (`C:\pritam\Android\expense tracker`).

## Prerequisites

Android SDK is already installed at `%LOCALAPPDATA%\Android\Sdk` (confirmed present: `platform-tools`, `emulator`, `system-images/android-37.0/google_apis_playstore_ps16k/x86_64`, several `skins`). **`cmdline-tools` is NOT installed** — there is no `avdmanager`/`sdkmanager` on this machine. `setup-avd` below hand-writes the AVD config instead of using `avdmanager create avd`; this is a normal, valid AVD format, just a different path to it.

```bash
export ANDROID_HOME="$LOCALAPPDATA/Android/Sdk"
"$ANDROID_HOME/platform-tools/adb.exe" version   # sanity check
```

`cygpath` (used by `setup-avd` to build a Windows-style path) is available by default in Git Bash — verified with `cygpath -w "$PWD"`.

## Build

```bash
./gradlew.bat assembleDebug
# → app/build/outputs/apk/debug/app-debug.apk
```

## Run (agent path)

```bash
cd "C:\pritam\Android\expense tracker"
./.claude/skills/run-moneyleakai/driver.sh setup-avd    # idempotent, safe to always run first
./.claude/skills/run-moneyleakai/driver.sh boot
./.claude/skills/run-moneyleakai/driver.sh wait-boot     # first boot: ~4-5 min; later boots: much faster
./.claude/skills/run-moneyleakai/driver.sh install app/build/outputs/apk/debug/app-debug.apk
./.claude/skills/run-moneyleakai/driver.sh launch
./.claude/skills/run-moneyleakai/driver.sh shot dashboard
```

Screenshots and UI dumps land in `.claude/skills/run-moneyleakai/shots/`.

| command | what it does |
|---|---|
| `setup-avd` | Creates the `MoneyLeakTest` AVD if missing (no-op otherwise) |
| `boot` | Launches the emulator in the background |
| `wait-boot` | Polls for boot completion, then recovers `adb` from the "offline" state (see Gotchas) |
| `devices` | `adb devices` |
| `install <apk>` | `adb install -r <apk>` |
| `launch [component]` | `am start`, defaults to `com.example.moneyleakai/.MainActivity` |
| `shot <name>` | Screenshot → `shots/<name>.png` |
| `dump <name>` | `uiautomator dump` → `shots/<name>.xml` — **use this instead of eyeballing screenshot coordinates** |
| `tap <x> <y>` | Tap at exact on-device pixel coordinates |
| `text "<str>"` | Type text (`%s` for spaces) |
| `key <code...>` | Send one or more keyevents in a single `adb` call |
| `clear-field [n]` | Move cursor to end of the focused field, then backspace `n` times (default 30) |
| `airplane <on\|off>` | Toggle airplane mode |
| `darkmode <yes\|no>` | Toggle dark theme |
| `rotate <0\|1>` | 0 = portrait, 1 = landscape |

To read exact tap targets, parse a dump with the companion PowerShell script (PowerShell, not bash — see Gotchas):

```powershell
powershell -File "C:\pritam\Android\expense tracker\.claude\skills\run-moneyleakai\dump-bounds.ps1" -Path "C:\pritam\Android\expense tracker\.claude\skills\run-moneyleakai\shots\dashboard.xml"
```

This prints every clickable element's center coordinate and text — feed that directly into `driver.sh tap`.

## Run (human path)

Open the project in Android Studio, press Run. Not useful for an agent (opens a window, no programmatic handle).

## Test

```bash
./gradlew.bat testDebugUnitTest
```

---

## Gotchas

- **Windows Git Bash mangles device-side paths.** MSYS rewrites any argument that *looks like* an absolute POSIX path before it reaches `adb.exe` — this hits `adb pull`/`push` source paths **and** device paths passed to `adb shell` (e.g. `adb shell uiautomator dump /sdcard/x.xml` silently dumps to a mangled path like `/Files/Git/sdcard/x.xml` on-device instead of `/sdcard/x.xml`). Fix: use a doubled leading slash, `//sdcard/x.xml`, which passes through untouched in both contexts. `driver.sh dump` already does this; if you add new `adb shell`/`pull`/`push` calls with device paths, do the same.
- **Coordinates: always use `driver.sh dump` + `dump-bounds.ps1`, never eyeball a screenshot.** Screenshot-viewing tools commonly downscale the image and report a "displayed at WxH, multiply by N" note. Doing that math by hand on a phone-sized image is exactly how you tap the wrong element — confirmed repeatedly in manual testing this skill was built from (an ANR "Wait" button was mis-tapped twice this way before switching to dump-derived coordinates).
- **After `input text` inserts text, cursor position is unpredictable.** Don't assume it's at the end — tapping a filled field and immediately backspacing can delete the wrong characters, or delete nothing if the cursor lands at position 0. Always `key 123` (MOVE_END) before clearing, which is what `clear-field` does.
- **Looping single-keyevent `adb` calls is slow enough to blow a 20-30s tool timeout.** Each `adb shell input keyevent N` is a fresh process spawn with a full adb round-trip (~0.3-1s under normal load, worse under strain); 15-40 of them in a bash loop can exceed a typical tool timeout. `input keyevent` accepts multiple space-separated codes in one call — always batch (`driver.sh key 67 67 67 ...` or `clear-field`), never loop.
- **`adb` reports the emulator as `offline` for a long time after it actually finishes booting.** The emulator's own log says "Boot completed" while `adb shell getprop sys.boot_completed` keeps failing with `device offline`. Restarting the **adb server** (not the emulator) — `adb kill-server && adb start-server` — flips it to `device` immediately. `driver.sh wait-boot` does this automatically; if you poll boot state manually, do the same when it seems stuck.
- **Verifying a posted notification: use `adb shell dumpsys notification`, not the notification shade.** Swipe gestures to open the shade were unreliable in this emulator (`cmd statusbar expand-notifications` hung; swipes often opened Quick Settings or a Gemini launcher panel instead). `dumpsys notification | grep -A30 "pkg=com.example.moneyleakai"` reliably shows the real posted notification, including exact title/text under `android.title=`/`android.text=` (use `dumpsys notification --noredact` to see the un-redacted text).
- **`POST_NOTIFICATIONS` is not granted by default and won't prompt just because a Settings toggle defaults to "on."** The permission request in this app only fires from the toggle's `onCheckedChange` handler — flipping the switch off then back on triggers it. Check actual grant state with `adb shell dumpsys package com.example.moneyleakai | grep -A2 POST_NOTIFICATIONS`.
- **No `sqlite3` on the emulator and `adb pull` of `/data/data/.../databases/*.db` is permission-denied** (no root, this is a plain `-userdebug`-less system image). To verify Room DB state (e.g. "did delete-all-data really clear the tables"), don't try to inspect the file directly — drive the UI to a fresh sign-up and check the screens show zero data instead.
- **Mid-navigation-transition screenshots can show a stale/composited frame** — e.g. the top bar already shows the new screen's title while the body still renders the previous screen's content, or (during a rotation) a screenshot mid-animation shows the content skewed diagonally. This happened repeatedly and is a capture-timing artifact, not an app bug. Wait ~2s and re-screenshot before concluding something is broken.
- **This specific emulator degrades under sustained multi-hour sessions.** Symptoms observed: `adb` commands timing out that previously returned instantly, the emulator's internal clock jumping forward by hours between calls, and eventually a recurring **"System UI isn't responding" / "Process system isn't responding"** ANR that doesn't clear even after tapping "Wait" repeatedly. This is NOT the same as the one-off cold-boot "System UI isn't responding" dialog (see Troubleshooting) — that one clears in ~15s. If ANRs keep recurring and `adb` calls keep timing out well past normal, don't keep fighting it: `adb emu kill`, then `driver.sh boot` + `wait-boot` again. A verified fresh boot in this session recovered cleanly and quickly (much faster than the original cold boot, since the AVD files already existed) and the app ran normally afterward.

## Troubleshooting

- **"System UI isn't responding" right after a fresh cold boot**: Normal and expected on first boot of a newly created AVD. `driver.sh dump` + `dump-bounds.ps1` to get the exact "Wait" button coordinates, tap it, wait ~15s, re-screenshot. Resolves on its own; don't tap "Close app."
- **`emulator -list-avds` prints nothing after `setup-avd`**: Check `$HOME/.android/avd/<name>.avd/config.ini` exists and `image.sysdir.1` points at a real subdirectory of `$ANDROID_HOME/system-images` (backslashes, matching what's actually on disk under `system-images/`).
- **`adb pull`/`push`/`shell <path>` fails with a nonsense path like `C:/Program Files/Git/sdcard/...`**: MSYS path mangling — see the Gotchas entry above, use `//sdcard/...`.
- **A background/long `adb shell` command times out with exit code 143**: the tool call hit its timeout, not `adb` itself crashing — re-run `driver.sh devices` first to confirm the device is still attached before retrying whatever you were doing.
