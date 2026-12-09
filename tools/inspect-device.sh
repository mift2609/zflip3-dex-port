#!/usr/bin/env bash
# Read-only inspection. Run from laptop/PC with phone on ADB.
set -u
OUT="inspect-$(date +%Y%m%d-%H%M%S).txt"
{
echo "== props =="
adb shell getprop | grep -Ei 'ro.product|ro.build|oneui|dex|desktop' || true
echo "== dex packages =="
adb shell pm list packages | grep -Ei 'dex|desktop|desktoplauncher' || true
for p in com.sec.android.desktopmode.uiservice com.sec.android.app.desktoplauncher com.samsung.desktopsystemui com.samsung.android.knox.containerdesktop com.sec.android.inputmethod; do
  echo "-- $p"
  adb shell dumpsys package "$p" | grep -E 'versionName|versionCode|codePath|enabled=' | head -5 || true
done
echo "== floating feature dex lines =="
adb shell su -c 'grep -i dex /system/etc/floating_feature.xml' 2>/dev/null || echo "no root read / no dex lines"
echo "== settings dex/desktop =="
adb shell settings list system | grep -Ei 'dex|desktop' || true
adb shell settings list global | grep -Ei 'dex|desktop|freeform' || true
echo "== displays =="
adb shell dumpsys display | grep -E 'DisplayDeviceInfo|mDisplayId|uniqueId' | head -20 || true
} | tee "$OUT"
echo "saved: $OUT"
