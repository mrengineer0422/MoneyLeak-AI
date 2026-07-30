#!/usr/bin/env bash
# Driver for launching and poking MoneyLeak AI (Android) from Git Bash on Windows.
# Run from anywhere; paths below are resolved relative to this script and $ANDROID_HOME.
#
# Usage: driver.sh <command> [args...]
#
# Commands:
#   setup-avd                  Create the test AVD if it doesn't already exist (no avdmanager needed)
#   boot                       Launch the emulator in the background
#   wait-boot                  Poll until boot completes, then recover adb from the "offline" state
#   install <apk-path>         adb install -r <apk-path>
#   launch [component]         am start (default: com.example.moneyleakai/.MainActivity)
#   shot <name>                Screenshot -> shots/<name>.png
#   tap <x> <y>                Tap at exact on-device pixel coordinates (NOT screenshot-tool display coords)
#   text "<string>"            Type text (use %s for spaces)
#   key <code> [code...]       Send one or more keyevents in a SINGLE adb call (fast; looping adb calls is slow)
#   clear-field [n]            Move cursor to end of focused field, then backspace n times (default 30)
#   dump <name>                uiautomator dump -> pull to shots/<name>.xml (parse with dump-bounds.ps1)
#   airplane <on|off>
#   darkmode <yes|no>
#   rotate <0|1>                0 = portrait, 1 = landscape
#   devices                     adb devices
#
# All commands that talk to the device retry-tolerant; none of them assume a fast emulator.

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
SHOTS_DIR="$SCRIPT_DIR/shots"
mkdir -p "$SHOTS_DIR"

: "${ANDROID_HOME:=$LOCALAPPDATA/Android/Sdk}"
export ANDROID_HOME
ADB="$ANDROID_HOME/platform-tools/adb.exe"
EMULATOR="$ANDROID_HOME/emulator/emulator.exe"
AVD_NAME="${AVD_NAME:-MoneyLeakTest}"
PACKAGE="com.example.moneyleakai"
AVD_HOME="${ANDROID_AVD_HOME:-$HOME/.android/avd}"

cmd="${1:-}"
shift || true

case "$cmd" in

setup-avd)
  if "$EMULATOR" -list-avds | grep -qx "$AVD_NAME"; then
    echo "AVD '$AVD_NAME' already exists, skipping."
    exit 0
  fi
  # No cmdline-tools/avdmanager on this SDK install (checked: $ANDROID_HOME/cmdline-tools
  # does not exist). Hand-write the AVD instead — this is a normal, supported file format,
  # just not the path avdmanager would take.
  IMG_ROOT="$ANDROID_HOME/system-images"
  IMG_REL=$(cd "$IMG_ROOT" && find . -mindepth 3 -maxdepth 3 -type d | sed 's|^\./||' | head -1)
  if [ -z "$IMG_REL" ]; then
    echo "No system image found under $IMG_ROOT. Install one via Android Studio's SDK Manager first." >&2
    exit 1
  fi
  ABI="$(basename "$IMG_REL")"
  # e.g. "android-37.0" -> "37" (the AVD .ini target= field wants the bare API level,
  # not the point release the system-images directory name carries).
  API_TAG="$(echo "$IMG_REL" | cut -d/ -f1 | sed 's/android-//' | cut -d. -f1)"
  TAG_ID="$(echo "$IMG_REL" | cut -d/ -f2)"
  echo "Using system image: $IMG_REL (abi=$ABI, tag=$TAG_ID)"

  mkdir -p "$AVD_HOME/$AVD_NAME.avd"
  WIN_AVD_PATH="$(cygpath -w "$AVD_HOME/$AVD_NAME.avd" 2>/dev/null || echo "$AVD_HOME/$AVD_NAME.avd")"

  cat > "$AVD_HOME/$AVD_NAME.ini" <<EOF
avd.ini.encoding=UTF-8
path=$WIN_AVD_PATH
path.rel=avd/$AVD_NAME.avd
target=android-$API_TAG
EOF

  cat > "$AVD_HOME/$AVD_NAME.avd/config.ini" <<EOF
avd.ini.encoding=UTF-8
AvdId=$AVD_NAME
PlayStore.enabled=true
abi.type=$ABI
avd.ini.displayname=$AVD_NAME
disk.dataPartition.size=6442450944
hw.accelerometer=yes
hw.audioInput=yes
hw.battery=yes
hw.camera.back=virtualscene
hw.camera.front=emulated
hw.cpu.arch=$ABI
hw.cpu.ncore=4
hw.dPad=no
hw.device.manufacturer=Google
hw.device.name=pixel_8
hw.gps=yes
hw.gpu.enabled=yes
hw.gpu.mode=auto
hw.initialOrientation=Portrait
hw.keyboard=yes
hw.lcd.density=420
hw.lcd.height=2400
hw.lcd.width=1080
hw.mainKeys=no
hw.ramSize=2048
hw.sdCard=yes
hw.sensors.orientation=yes
hw.sensors.proximity=yes
hw.trackBall=no
image.sysdir.1=system-images\\$IMG_REL\\
runtime.network.latency=none
runtime.network.speed=full
sdcard.size=512M
showDeviceFrame=yes
skin.dynamic=yes
skin.name=1080x2400
skin.path=skins\\pixel_8
tag.display=Google Play
tag.id=$TAG_ID
tag.ids=$TAG_ID
vm.heapSize=256
EOF
  echo "Created AVD '$AVD_NAME'."
  ;;

boot)
  LOG="$SHOTS_DIR/emulator.log"
  nohup "$EMULATOR" -avd "$AVD_NAME" -no-snapshot -no-boot-anim > "$LOG" 2>&1 &
  disown
  echo "Emulator launching in background, log: $LOG"
  echo "Run 'driver.sh wait-boot' next (first boot takes ~4-5 minutes)."
  ;;

wait-boot)
  echo "Polling for boot_completed (this can take several minutes on first boot)..."
  for i in $(seq 1 60); do
    if "$ADB" shell getprop sys.boot_completed 2>/dev/null | grep -q 1; then
      break
    fi
    sleep 5
  done
  # KNOWN QUIRK: even after the emulator's own log says "Boot completed", adb often
  # keeps reporting the device as "offline" indefinitely. Restarting the adb server
  # (not the emulator) reliably fixes this in one shot.
  "$ADB" kill-server
  sleep 1
  "$ADB" start-server
  sleep 2
  "$ADB" devices
  ;;

devices)
  "$ADB" devices
  ;;

install)
  apk="${1:?usage: driver.sh install <apk-path>}"
  "$ADB" install -r "$apk"
  ;;

launch)
  component="${1:-$PACKAGE/.MainActivity}"
  "$ADB" shell am start -n "$component"
  ;;

shot)
  name="${1:?usage: driver.sh shot <name>}"
  "$ADB" exec-out screencap -p > "$SHOTS_DIR/$name.png"
  echo "Saved $SHOTS_DIR/$name.png"
  echo "NOTE: screenshot tools that display this PNG often downscale it and report a"
  echo "'multiply by N' scale factor. Ignore that — for 'driver.sh tap', always use the"
  echo "coordinate space this PNG was captured at (device-native pixels), which you can"
  echo "get exactly via 'driver.sh dump' instead of eyeballing the image."
  ;;

tap)
  x="${1:?usage: driver.sh tap <x> <y>}"; y="${2:?usage: driver.sh tap <x> <y>}"
  "$ADB" shell input tap "$x" "$y"
  ;;

text)
  str="${1:?usage: driver.sh text \"<string with %s for spaces>\"}"
  "$ADB" shell input text "$str"
  ;;

key)
  [ $# -ge 1 ] || { echo "usage: driver.sh key <code> [code...]" >&2; exit 1; }
  # IMPORTANT: pass all codes to ONE adb call. Looping separate `adb shell input
  # keyevent N` calls (one process spawn each) is slow enough under a loaded
  # emulator that 10-15 of them can blow past a 20-30s tool timeout.
  "$ADB" shell input keyevent "$@"
  ;;

clear-field)
  n="${1:-30}"
  # Cursor position after `input text` is unpredictable; MOVE_END (keycode 123)
  # first, or backspace (67) from the wrong position deletes nothing.
  "$ADB" shell input keyevent 123 $(printf '67 %.0s' $(seq 1 "$n"))
  ;;

dump)
  name="${1:?usage: driver.sh dump <name>}"
  # NOTE: on Windows Git Bash, MSYS mangles ANY argument that looks like an absolute
  # POSIX path before it reaches adb.exe - including device-side paths inside `adb
  # shell ...` commands, not just local `pull`/`push` paths. `//sdcard/...` (double
  # leading slash) passes it through untouched in both cases.
  "$ADB" shell uiautomator dump //sdcard/window_dump.xml
  "$ADB" pull //sdcard/window_dump.xml "$SHOTS_DIR/$name.xml"
  echo "Saved $SHOTS_DIR/$name.xml"
  echo "Parse it with: powershell -File dump-bounds.ps1 -Path '$SHOTS_DIR/$name.xml'"
  ;;

airplane)
  mode="${1:?usage: driver.sh airplane <on|off>}"
  "$ADB" shell cmd connectivity airplane-mode "$mode"
  ;;

darkmode)
  mode="${1:?usage: driver.sh darkmode <yes|no>}"
  "$ADB" shell cmd uimode night "$mode"
  ;;

rotate)
  val="${1:?usage: driver.sh rotate <0|1>}"
  "$ADB" shell settings put system accelerometer_rotation 0
  "$ADB" shell settings put system user_rotation "$val"
  ;;

*)
  echo "Unknown command: $cmd" >&2
  echo "Run without arguments to see usage, or read the header of this script." >&2
  exit 1
  ;;
esac
