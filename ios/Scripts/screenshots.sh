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
  local file="$OUT/${name}_${lang}.png"
  xcrun simctl ui "$DEVICE" appearance "$look" || true
  for attempt in 1 2 3; do
    xcrun simctl terminate "$DEVICE" "$BUNDLE" 2>/dev/null || true
    sleep 1
    xcrun simctl launch "$DEVICE" "$BUNDLE" -AppleLanguages "($lang)" -AppleLocale "$lang" -demo YES -demoTab "$tab" > /dev/null
    # A plain launch screen compresses to ~90 KB; a rendered screen is far larger. Wait up to 40 s.
    sleep 6   # never shoot the home screen left over from the previous launch
    for i in $(seq 1 17); do
      sleep 2
      xcrun simctl io "$DEVICE" screenshot "$file" > /dev/null 2>&1
      size=$(stat -f%z "$file" 2>/dev/null || echo 0)
      running=$(xcrun simctl spawn "$DEVICE" launchctl list 2>/dev/null | grep -c "$BUNDLE")
      if [ "$size" -gt 200000 ] && [ "$running" -gt 0 ]; then
        sleep 2; xcrun simctl io "$DEVICE" screenshot "$file" > /dev/null 2>&1
        echo "shot ${name}_${lang} (attempt $attempt, ${i}x2s, $size bytes)"; return 0
      fi
      if [ "$running" -eq 0 ] && [ "$i" -gt 2 ]; then echo "  app not running (attempt $attempt, ${i}x2s)"; break; fi
    done
    echo "  retry ${name}_${lang}: size=$size running=$running"
  done
  echo "FAILED ${name}_${lang}" | tee -a "$OUT/problems.txt"
}

for lang in tr en; do
  shoot "$lang" 0 "1_today" dark
  shoot "$lang" 1 "2_quran" dark
  shoot "$lang" 2 "3_dhikr" dark
  shoot "$lang" 3 "4_tools" dark
  shoot "$lang" 4 "5_settings" dark
done
shoot tr 0 "6_today_light" light
# Crash reports, if any, so problems can be read from the CI output.
mkdir -p "$OUT/crash"
find ~/Library/Logs/DiagnosticReports -name "AMuslimsDay*" -newer "$APP" -exec cp {} "$OUT/crash/" \; 2>/dev/null || true
for f in "$OUT"/crash/*; do [ -f "$f" ] && { echo "=== $f"; head -c 6000 "$f"; echo; }; done
ls -la "$OUT" "$OUT/crash"
