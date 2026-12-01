#!/bin/bash
# Installs the simulator build and takes screenshots of each tab in Turkish and English.
#   screenshots.sh <path to .app> <output dir>
set -u
APP="$1"
OUT="$2"
BUNDLE="com.aistudio.muslumaninbirgunu.vbrzkm"
mkdir -p "$OUT"

DEVICE=$(xcrun simctl list devices available -j | python3 -c '
import json,sys
d=json.load(sys.stdin)["devices"]
best=None
for rt,devs in d.items():
    if "iOS" not in rt: continue
    for x in devs:
        if x["name"].startswith("iPhone") and "Pro Max" in x["name"]:
            best=x["udid"]
print(best or "")')
if [ -z "$DEVICE" ]; then
  DEVICE=$(xcrun simctl list devices available | grep -m1 -oE "iPhone[^(]*\(([0-9A-F-]{36})\)" | grep -oE "[0-9A-F-]{36}")
fi
echo "Simulator: $DEVICE"
xcrun simctl boot "$DEVICE" || true
xcrun simctl bootstatus "$DEVICE" -b
xcrun simctl status_bar "$DEVICE" override --time "9:41" --batteryState charged --batteryLevel 100 --cellularBars 4 || true
xcrun simctl install "$DEVICE" "$APP"
xcrun simctl privacy "$DEVICE" grant location "$BUNDLE" || true
xcrun simctl privacy "$DEVICE" grant notifications "$BUNDLE" || true

shoot() { # lang tab name [appearance]
  local lang="$1" tab="$2" name="$3" look="${4:-light}"
  xcrun simctl ui "$DEVICE" appearance "$look" || true
  xcrun simctl terminate "$DEVICE" "$BUNDLE" 2>/dev/null || true
  xcrun simctl launch "$DEVICE" "$BUNDLE" -AppleLanguages "($lang)" -AppleLocale "$lang" -demo YES -demoTab "$tab" > /dev/null
  sleep 6
  xcrun simctl io "$DEVICE" screenshot "$OUT/${name}_${lang}.png" > /dev/null
  echo "shot ${name}_${lang}"
}

for lang in tr en; do
  shoot "$lang" 0 "1_today" dark
  shoot "$lang" 1 "2_quran" dark
  shoot "$lang" 2 "3_dhikr" dark
  shoot "$lang" 3 "4_tools" dark
  shoot "$lang" 4 "5_settings" dark
done
shoot tr 0 "6_today_light" light
ls -la "$OUT"
