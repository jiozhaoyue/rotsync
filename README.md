# display-orientation-sensor-fix

Minimal Xposed / Vector / LSPosed module that aligns Android's `Device Orientation` sensor events in `system_server` with `ro.surface_flinger.primary_display_orientation`.

## Scope

- **Vector (DB v3+)**: `system` (User 0)
- **Legacy LSPosed**: `android` (System Framework)

`AndroidManifest.xml` declares `@array/xposed_scope` with `system`. Inside `handleLoadPackage`, the module checks `"android".equals(lpparam.packageName)` because both Vector and LSPosed pass `"android"` as `LoadPackageParam.packageName` for `system_server`.

## Offset Mapping

- `ORIENTATION_90` -> `(r + 3) & 3`
- `ORIENTATION_180` -> `(r + 2) & 3`
- `ORIENTATION_270` -> `(r + 1) & 3`
- `ORIENTATION_0` -> unchanged

## Build

Requires JDK 11+, Android build-tools (`aapt2`, `d8` / `r8`, `apksigner`), target `framework-res.apk` (or `android.jar`), and Xposed API stubs as `compileOnly`.

## License

[MIT](LICENSE)
