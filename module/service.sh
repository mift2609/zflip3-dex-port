#!/system/bin/sh
# Late-start: enable desktop mode settings + donor package (idempotent).
until [ "$(getprop sys.boot_completed)" = "1" ]; do sleep 2; done
settings put global force_desktop_mode_on_external_displays 1
settings put global enable_freeform_support 1
pm enable com.sec.android.desktopmode.uiservice >/dev/null 2>&1
