# RotSync

> Keep Android's `Device Orientation` sensor aligned with `ro.surface_flinger.primary_display_orientation` from the very first frame of boot.

[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![API](https://img.shields.io/badge/Android-9%2B-3DDC84.svg)](https://developer.android.com/)
[![Framework](https://img.shields.io/badge/Xposed-Vector%20%7C%20LSPosed-purple.svg)](https://github.com/JingMatrix/Vector)

When forcing landscape/rotated boot on tablets or portrait-panel devices via `ro.surface_flinger.primary_display_orientation=ORIENTATION_90` (or `180` / `270`), SurfaceFlinger, boot animation, lockscreen, and launcher start in the desired orientation immediately—but some vendor `Device Orientation` sensors still emit unrotated hardware values (`0/1/2/3`), leaving auto-rotation 90°/180°/270° off after unlock.

**RotSync** hooks `WindowOrientationListener$OrientationSensorJudge#onSensorChanged(SensorEvent)` inside `system_server` and applies a clean modulo-4 offset with zero background daemons and zero system-partition edits.

## Features

- **Zero-config**: automatically reads `ro.surface_flinger.primary_display_orientation`.
- **Full-chain rotation**: works together with `primary_display_orientation` + input IDC alignment so boot animation, lockscreen, desktop, and apps stay consistent while keeping 4-way auto-rotation intact.
- **Minimal footprint**: single-class Java hook, no UI, no background services, no `/system` modification.

## Offset Mapping

| `ro.surface_flinger.primary_display_orientation` | Formula | Adjustment |
|---|---|---|
| `ORIENTATION_0` | unchanged | `0°` |
| `ORIENTATION_90` | `(r + 3) & 3` | `-90°` |
| `ORIENTATION_180` | `(r + 2) & 3` | `180°` |
| `ORIENTATION_270` | `(r + 1) & 3` | `+90°` |

## Tested Environment

> Currently verified on **PD5011 only** (other devices are untested).

| Item | Verified Setup |
|---|---|
| Device | PD5011 (`l1095_ums9620_64_u`, Unisoc `ums9620` tablet) |
| OS | Android 16 GSI (`google/treble_arm64_bmGN/tdgsi_arm64_ab:16/BP4A.251205.006/eng.root:userdebug/release-keys`) |
| Root / Flash method | Magisk `31.1` (Zygisk enabled) + systemless config module (no `/system` modification) |
| Hook Framework | `JingMatrix/Vector` `v2.2 (3120-7afa2b83)` |
| Companion Config | `ro.surface_flinger.primary_display_orientation=ORIENTATION_90`, `jadard-touchscreen.idc` (`touch.orientation = ORIENTATION_90`), `user_rotation=0`, `accelerometer_rotation=1` |

## Installation & Scope

1. Build or install the module APK.
2. Enable **RotSync** in **Vector** (or LSPosed).
3. Select the system framework scope:
   - **Vector (DB v3+)**: `system` (user `0`)
   - **Legacy LSPosed**: `android` (System Framework)
   > Note: `MainHook` checks `"android".equals(lpparam.packageName)` internally because both frameworks pass `"android"` as the `system_server` package name at runtime.
4. Reboot once.

## Verification

Check Vector / LSPosed module logs after reboot:

```text
PD5011RotFix: hooked com.android.server.wm.WindowOrientationListener$OrientationSensorJudge offset=3
PD5011RotFix: sensor 1 -> 0 (off=3)
```

Confirm display state:

```sh
adb shell dumpsys window displays | grep -E "mDisplayRotation|mBounds|cur="
# Expected in landscape: cur=1920x1200, mDisplayRotation=ROTATION_0, mBounds=Rect(0, 0 - 1920, 1200)
```

## Build from Source

Requires JDK 11+, Android build-tools (`aapt2`, `d8`/`r8`, `apksigner`), target `framework-res.apk` (or `android.jar`), and Xposed API stubs as `compileOnly`:

1. Compile `src/local/pd5011/rotationfix/MainHook.java` with `javac --release 11`.
2. Dex only `local.pd5011.rotationfix.*` with `D8`.
3. Link `AndroidManifest.xml` and `res/` with `aapt2`, then add `classes.dex` and `assets/xposed_init`.
4. Sign with `apksigner` (v1/v2/v3).

## License

[MIT](LICENSE)
