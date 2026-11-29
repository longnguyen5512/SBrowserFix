# AGENTS.md

This file provides guidance to Antigravity and other AI coding agents when working with code in this repository.

## Overview

SBrowserFix is an LSPosed / Vector (Xposed API) module with package `com.fix.sbrowser`, scoped to Samsung Internet (`com.sec.android.app.sbrowser`). It works around a `RenderThread` HWUI crash on Android 17 when Samsung Internet's Settings screens are opened. It is one component of the Pixel 5 (`redfin`, Android 17 / API 37) stack described in `../pixel5-root-suite/`.

All the logic is in `src/com/fix/sbrowser/SBrowserFixHook.java`, which is the entry point listed in `assets/xposed_init`. The hook does three things:
1. It nulls the argument of `View.setRenderEffect` and `RenderNode.setRenderEffect`, which disables blur and other RenderEffects app-wide in that process.
2. After `Activity.onCreate`, it sets `LAYER_TYPE_SOFTWARE` on the decor view of any activity whose class name contains `.settings.`.
3. It returns immediately for any package other than Samsung Internet.

## Build

```bash
./build.sh   # → SBrowserFix.apk
```

There is no Gradle. The script runs aapt2, then `javac --release 11` against `android-37.2/android.jar` plus `stubs/`, then d8 (`--min-api 30`, which only receives `build/classes/com/**`, so the Xposed stubs are not dexed), then `apksigner` with the auto-generated, git-ignored `debug.keystore`. It needs `$ANDROID_HOME` with build-tools `37.0.0` and platform `android-37.2`.

The built `SBrowserFix.apk` is **committed to git**. Rebuild it and commit it together with source changes.

There are no tests. To verify: install the APK, enable it in Vector with the Samsung Internet scope, force-stop the browser, open Settings, and check `adb logcat -s SBrowserFix`.
