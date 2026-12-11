# Analisis DeX Flip3 (11 Des 2026, dikerjakan di VPS sewa)

## Temuan donor
- `com.sec.android.desktopmode.uiservice` 5.0.15 = generasi One UI 8 / Android 16 (compileSdk 36, minSdk 35). Ini komponen DeX modern yang benar.
  - Butuh permission framework `com.samsung.android.desktopmode.permission.BIND_DESKTOP_MODE_UI_SERVICE` (didefinisikan framework, bukan APK) dan privapp-permissions untuk INTERNAL_SYSTEM_WINDOW, INTERACT_ACROSS_USERS_FULL, WRITE_SECURE_SETTINGS, READ_SEARCH_INDEXABLES.
- `com.sec.android.app.desktoplauncher` 3.0.17.7 dan `com.sec.android.dexsystemui` 3.0.06.20 = generasi klasik Android 14 (compileSdk 34).
  - dexsystemui mereferensikan `Lcom/samsung/android/desktopmode/SemDesktopModeManager;` (framework lama).
  - Di One UI 8, launcher desktop ditangani One UI Home (SecondaryLauncher), bukan desktoplauncher klasik. Dua APK klasik ini tidak akan pernah dipanggil sistem modern — inilah salah satu sebab donor lama "tidak mengambil alih" display virtual. Modul v0.2 membuang keduanya.

## Akar masalah sebenarnya: SystemUI flip-qssi
- Di tree UN1CA (target b5q/Flip5) sudah ada patch `patches/dex` oleh ssch71:
  "flip-qssi SystemUI is built with NAVBAR_DESKTOP folded to false, so R8 stripped the desktop navbar/taskbar paths and left a null-throw stub in NavigationBarControllerImpl$2.onDisplayAddSystemDecorations, crashing SystemUI as soon as a DeX display is added. Port the desktop paths back from the S23 (qssi) build."
  - Patch: SystemUI smali (NAVBAR_DESKTOP, TaskbarDelegate, DesktopModeInteractor, NavBarStoreImpl), SecSettings entri DeX, QS tile DeX.
  - Floating feature: `SEC_FLOATING_FEATURE_COMMON_SUPPORT_DESKTOP_WINDOWING=TRUE` (target/b5q/sff.sh).
- Target b2q (Flip3) di tree yang sama BELUM punya patch dex (hanya aod/camera/edge_lighting/fold_cover_stock).
- X-ROM Flip5 memakai basis flip-qssi yang sama, jadi jalur taskbar DeX di SystemUI-nya kemungkinan besar ikut ter-strip. Itu menjelaskan double home/back dan SecondaryLauncher/DexTaskbarWindow yang tidak pernah digantikan donor.

## Kesimpulan jujur
- Modul Magisk saja TIDAK cukup untuk DeX penuh: smali SystemUI tidak bisa dipatch aman lewat overlay Magisk (harus overlay APK SystemUI utuh hasil patch + tanda tangan platform).
- Jalan yang benar: port patch dex b5q ke target b2q di build UN1CA (ROM-level), atau patch SystemUI X-ROM dengan cara yang sama lalu overlay.
- Modul v0.2 ini menyiapkan separuh lainnya: uiservice donor modern sebagai priv-app + privapp-permissions + patch floating_feature dari file perangkat sendiri saat install + settings desktop mode. Aman dicoba dengan backup TWRP, tapi jangan berharap taskbar DeX muncul sebelum SystemUI dipatch.

## Risiko
- Bootloop/SystemUI crash: SEDANG. uiservice priv-app + floating feature bisa memicu jalur desktop yang stub-nya null-throw di SystemUI flip-qssi saat display virtual ditambah. Mitigasi: backup TWRP dulu, modul bisa dimatikan dari TWRP (hapus folder modul di /data/adb/modules) atau Magisk safe mode.
- Tidak ada perubahan vendor/boot/kernel, jadi recovery/download mode tetap aman.
