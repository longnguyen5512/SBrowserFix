# AGENTS.md

This file provides guidance to Antigravity and other AI coding agents when working with code in this repository.

## Overview

SBrowserFix is an LSPosed / Vector (Xposed API) module with package `com.fix.sbrowser`, scoped to Samsung Internet (`com.sec.android.app.sbrowser`). It works around a `RenderThread` HWUI crash on Android 17 when Samsung Internet's Settings screens are opened. It is one component of the Pixel 5 (`redfin`, Android 17 / API 37) stack described in `../pixel5-root-suite/`.

All the logic is in `app/src/main/kotlin/com/fix/sbrowser/SBrowserFixHook.kt`, which is the entry point listed in `app/src/main/assets/xposed_init`. The hook does three things:
1. It nulls the argument of `View.setRenderEffect` and `RenderNode.setRenderEffect`, which disables blur and other RenderEffects app-wide in that process.
2. After `Activity.onCreate`, it sets `LAYER_TYPE_SOFTWARE` on the decor view of any activity whose class name contains `.settings.`.
3. It returns immediately for any package other than Samsung Internet.

## Build

```bash
./gradlew exportApk   # → SBrowserFix.apk (copied to the repo root)
```

A standard Gradle Android project (AGP 9.5.3, Gradle 9.9.2 via the wrapper, Kotlin 2.4.21, `compileSdk` 37.2, `minSdk` 26, `targetSdk` 37, JVM 25). The module is `app/`; sources live in `app/src/main/{kotlin,res,assets}`, so it also opens directly in Android Studio. The Xposed API is `compileOnly(libs.xposed.api)` (`de.robv.android.xposed:api:82`, repo `https://api.xposed.info/`). Versions live in the catalog `gradle/libs.versions.toml` (AGP, Kotlin, Xposed API), so it is never packaged and Vector/LSPosed supplies the real classes at runtime. The hook is written in Kotlin using AGP 9's built-in Kotlin, with KGP pinned to 2.4.21 in the root `buildscript` classpath (the 2.2.10 AGP bundles cannot target JVM 25). Three things keep the APK as small as the old Java one: R8 strips the unused stdlib from dex, `packaging.resources.excludes` drops the `kotlin/*.kotlin_builtins` metadata (about 12 KB that R8 does not remove), and `-Xno-param-assertions` / `-Xno-call-assertions` / `-Xno-receiver-assertions` skip the null-check intrinsics. Keep all three if you touch the build. Run Gradle on JDK 25 (e.g. `JAVA_HOME=$(ls -d ~/.gradle/jdks/*25*/*/Contents/Home | head -1) ./gradlew exportApk`; `JavaVersion.VERSION_25` fails on an older JDK). It needs `sdk.dir` in a git-ignored `local.properties` (or `$ANDROID_HOME`) with platform `android-37.2`.

`release` is signed with the repo-local, git-ignored `debug.keystore` (same key as the old `build.sh` APKs, so the new APK installs over an old one without uninstalling). If that file is missing, Gradle falls back to `~/.android/debug.keystore` and the signature changes.

`release` is minified with R8 and resource-shrunk (`isMinifyEnabled` + `isShrinkResources`, rules in `app/proguard-rules.pro`; the `xposed_scope` array survives because the manifest references it). `vcsInfo.include` is true only when `.git/HEAD` exists (a standalone clone): AGP then embeds the git commit in `META-INF/version-control-info.textproto` (about 200 bytes). Inside the suite's submodule checkout `.git` is a gitlink file, AGP cannot read it and fails the build if the option is forced on, so it stays off there. `dependenciesInfo` is off. The size floor is the APK v2 signing block, which is padded to 4096 bytes (about half of the file) and cannot be dropped: `targetSdk` >= 30 requires v2+ signing. R8 flags such as `-repackageclasses` / `-allowaccessmodification` and stripping debug attributes were measured and gave no gain (the latter made the dex larger), so they are not used. The rules keep every `IXposedHookLoadPackage` implementation by name, because `assets/xposed_init` references it only as a string; the hook callbacks are overrides of library methods, which R8 never renames. Hook targets are strings naming framework classes and methods, so obfuscation does not affect them. Any new class that the framework or reflection reaches by name needs its own `-keep` rule. Anonymous hook classes are renamed (`a`, `b`, ...), so read `app/build/outputs/mapping/release/mapping.txt` to de-obfuscate a stack trace.

The built `SBrowserFix.apk` is **committed to git**. Run `./gradlew exportApk` and commit it together with source changes.

There are no tests. To verify: install the APK, enable it in Vector with the Samsung Internet scope, force-stop the browser, open Settings, and check `adb logcat -s SBrowserFix`.
