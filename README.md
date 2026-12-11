# Z Flip3 DeX Port (preparation)

Target: Galaxy Z Flip3 running X-ROM Z Flip5 port v3.2, Android 16 / One UI 8.0.
Goal: enable the Samsung DeX desktop layer on a scrcpy virtual display.

Status: preparation only. Do not flash/install until device inspection is done.

## Known state
- Android 16 desktop mode already runs through scrcpy `--new-display`.
- The missing part is Samsung's DeX layer (taskbar/status/window UI), likely gated by model/feature flags in the Flip5-based ROM.
- Flip3 has no USB-C display output; scrcpy virtual display bypasses that.

## Packages to check on device
- `com.sec.android.desktopmode.uiservice` (Samsung DeX)
- `com.sec.android.app.desktoplauncher` (DeX Home, classic)
- `com.samsung.desktopsystemui` (classic DeX System UI)
- `com.samsung.android.knox.containerdesktop`
- `com.sec.android.inputmethod` (Samsung Keyboard; DeX may bootloop without it on classic builds)

## Plan
1. Run `tools/inspect-device.sh` over ADB (read-only) once Hermes hands over.
2. If DeX packages already exist: try feature-flag / model spoof route first (reversible Magisk overlay).
3. If packages are missing: extract donor components from a One UI 8 DeX device (Flip7/Fold7/S25) with matching build, place under `donor/` locally (never commit Samsung APKs), build Magisk module zip via GitHub Actions artifact or `tools/build-module.sh`.
4. Test with scrcpy virtual display; keep cover screen usable; wakelock/doze handling only after DeX layer works.

## Build
GitHub Actions workflow `build-module` packages `module/` into a Magisk zip artifact.
Local: `bash tools/build-module.sh`

## Device inspection 2026-12-09
- Build: `BP2A.250605.031.A3.F731BXXS6FZC5-XROM-V3.2`, Android 16, One UI 8.0 (`80000`).
- Model spoofed as SM-F731B (Flip5); vendor/odm model SM-F711B (Flip3), device `b2q`.
- Missing packages: `com.sec.android.desktopmode.uiservice`, `com.sec.android.app.desktoplauncher`, `com.samsung.desktopsystemui`, `com.samsung.android.knox.containerdesktop`, `com.sec.android.inputmethod`.
- Present: One UI Home `com.sec.android.app.launcher` 17.0.07.13, SystemUI 16.
- `floating_feature.xml` has no dex lines.
- Settings already: `force_desktop_mode_on_external_displays=1`, `enable_freeform_support=1`.
- Conclusion: flag-only route will not work; donor DeX components from One UI 8 DeX device are required, or build a custom dexbar/taskbar app on top of Android desktop mode.

## Update 2026-12-11 (VPS analysis + module v0.2)
- Root cause found: flip-qssi SystemUI has NAVBAR_DESKTOP stripped by R8; UN1CA target b5q already carries `patches/dex` smali restoring DeX taskbar paths, target b2q does not yet. See `docs/ANALISIS-DEX.md`.
- Classic donor APKs (desktoplauncher/dexsystemui, Android 14) are the wrong generation for One UI 8 and were dropped.
- Module v0.2: modern `desktopmode.uiservice` 5.0.15 as priv-app + privapp-permissions + install-time floating_feature patch (`SUPPORT_DESKTOP_WINDOWING=TRUE`) + desktop-mode settings. Donor APK is never committed; place it at `module/system/priv-app/DesktopModeUiService/DesktopModeUiService.apk` before zipping.
- Magisk alone cannot finish DeX: SystemUI smali patch must happen at ROM level (port b5q dex patches to b2q).
