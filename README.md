# HyperFacePass

An [Xposed](https://github.com/rovo89/XposedBridge) / LSPosed module for **Xiaomi HyperOS 4+ (Android 17+)** that corrects the non-standard face sensor strength value (`4095`) reported to the system, allowing it to be recognized as standard **Class 3 (Strong)** authentication strength. This enables face unlock to work properly with apps' `BiometricPrompt`.

## Background

Android classifies biometrics into three security tiers:
- **Class 1 (4095, weakest)** - Convenience only
- **Class 2 (255, weak)** - Weak authentication
- **Class 3 (15, strong)** - Strong authentication

Xiaomi HyperOS face sensors report `4095` to `system_server`. As a result, when regular apps request Class 3 strong authentication (banking apps, password managers) or even Class 2 weak authentication via `BiometricPrompt`, the system determines the face strength is insufficient (`STATUS_INSUFFICIENT_STRENGTH`), and face unlock is not offered as an authentication option.

## Features

- Hooks the `PreAuthInfo` eligibility pre-check flow in `system_server`, modifying the `4095` face strength requested by regular apps to standard Class 3 strength (15).
- Only affects regular app pre-check call chains; `SystemUI`, system lock screen, and other paths retain HyperOS native implementation.
- Excludes `com.miui.face` and other system apps to avoid affecting system-built-in authentication decisions.
- Supports **hot reload** - no reboot needed after module updates.

## How It Works

1. **`com.android.server.biometrics.PreAuthInfo#getStatusForBiometricAuthenticator`**
   Since `system_server` cannot reliably obtain the original caller's UID during strength evaluation, this module uses `PreAuthInfo` parameters to record the calling context (`opPackageName`) into a `ThreadLocal`, making it available for subsequent strength checks.

2. **`com.android.server.biometrics.Utils#isAtLeastStrength`**
   When detecting a regular app's pre-check call chain, sensor strength of `4095`, and a request for strong (`15`) or weak (`255`) authentication, it returns `true` directly. All other paths fall back to HyperOS native implementation.

## Compatibility

- **OS**: Xiaomi HyperOS 4+ (Android 17 / API 37+), LSPosed.
- **Framework**: Requires LSPosed framework supporting modern `libxposed API 102` (`io.github.libxposed:api:102.0.0`).
- **Build Environment**: AGP 9.5.3, Gradle 9.9.4, compileSdk 37, minSdk 35, targetSdk 37.
- **Tested on**: Xiaomi HyperOS 4+ devices.

## Build

```bash
./gradlew :app:assembleRelease
```

Or open the project directly in Android Studio.

The generated APK is located at `app/build/outputs/apk/release/`.

## Installation & Usage

1. Install the compiled APK (may require disabling system signature verification or using a supported module installation method).
2. Enable the module in LSPosed (fixed scope declared as system framework `system`).
3. Reboot the system on first enable; subsequent module updates support `system_server` hot reload (`autoHotReload=true`), no reboot needed.
4. Face unlock will now appear as an option in any app using `BiometricPrompt`.

## Notes & Disclaimer

- This module hooks system processes and carries risks; please be familiar with basic recovery/brick-rescue procedures.
- **Vibe Coded** — it works, that's what matters.
- Different HyperOS versions may have varying internal implementations; if it stops working, check Xposed logs (Tag: `HyperFacePass`) to diagnose.
- This project is for educational/research purposes only; assess risks yourself.

## License

This project is licensed under the [GNU General Public License v3.0](LICENSE).

## CI Auto Build & Release

The project uses [GitHub Actions](.github/workflows/build-release.yml) for automatic builds on push:

- **Push to `main` branch**: Automatically builds Release APK (signed with debug key) and uploads as build artifact, downloadable from Actions page.
- **Push `v*` tag** (e.g., `v1.0.0`): Automatically builds, signs, and creates a GitHub Release with the APK attached.

Usage: On the repository page, click *Create a new release*, enter a tag like `v1.0.0` to trigger auto-build and release creation.