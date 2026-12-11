#!/system/bin/sh
ui_print "- Z Flip3 DeX Port v0.2"
ui_print "- Model: $(getprop ro.product.model) / $(getprop ro.build.display.id)"
# Patch floating_feature.xml from the device itself so no other feature is lost.
SRC=""
for p in /system/etc/floating_feature.xml /vendor/etc/floating_feature.xml /system/system/etc/floating_feature.xml; do
  [ -f "$p" ] && SRC="$p" && break
done
if [ -z "$SRC" ]; then
  ui_print "! floating_feature.xml not found, skipping feature patch"
else
  ui_print "- Patching $SRC"
  mkdir -p "$MODPATH/system/etc"
  cp "$SRC" "$MODPATH/system/etc/floating_feature.xml"
  F="$MODPATH/system/etc/floating_feature.xml"
  if grep -q "SEC_FLOATING_FEATURE_COMMON_SUPPORT_DESKTOP_WINDOWING" "$F"; then
    sed -i 's|<SEC_FLOATING_FEATURE_COMMON_SUPPORT_DESKTOP_WINDOWING>[^<]*</SEC_FLOATING_FEATURE_COMMON_SUPPORT_DESKTOP_WINDOWING>|<SEC_FLOATING_FEATURE_COMMON_SUPPORT_DESKTOP_WINDOWING>TRUE</SEC_FLOATING_FEATURE_COMMON_SUPPORT_DESKTOP_WINDOWING>|' "$F"
  else
    sed -i 's|</SecFloatingFeatureSet>|    <SEC_FLOATING_FEATURE_COMMON_SUPPORT_DESKTOP_WINDOWING>TRUE</SEC_FLOATING_FEATURE_COMMON_SUPPORT_DESKTOP_WINDOWING>\n</SecFloatingFeatureSet>|' "$F"
  fi
  grep -q "DESKTOP_WINDOWING>TRUE" "$F" && ui_print "- DESKTOP_WINDOWING=TRUE OK" || ui_print "! feature patch may have failed, check floating_feature.xml format"
fi
set_perm_recursive "$MODPATH/system/priv-app" 0 0 0755 0644
set_perm_recursive "$MODPATH/system/etc/permissions" 0 0 0755 0644
ui_print "- Done. Reboot, then test scrcpy virtual display."
ui_print "- If SystemUI crashes on virtual display, disable this module in TWRP/Magisk safe mode."
