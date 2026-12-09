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
