# SBrowserFix

LSPosed / Vector module (`com.fix.sbrowser`) that forces `View.LAYER_TYPE_SOFTWARE` on Samsung Internet (`com.sec.android.app.sbrowser`) Settings activities (`*.settings.*`) to prevent the Android 17 `RenderThread` HWUI crash when opening Samsung Internet Settings.

## Build

```bash
./gradlew exportApk
```

Requires the Android SDK (platform `android-37.2`, set `sdk.dir` in `local.properties` or `$ANDROID_HOME`) and JDK 25 (`JAVA_HOME`). `release` is minified with R8 (`app/proguard-rules.pro`). It is a standard Gradle Android project written in Kotlin (`app/` module), so it also opens in Android Studio. `SBrowserFix.apk` is signed with the local, git-ignored `debug.keystore`.

## Usage

1. Install `SBrowserFix.apk`.
2. Enable **SBrowserFix** in Vector / LSPosed Manager and scope **Samsung Internet** (`com.sec.android.app.sbrowser`).
3. Force-stop Samsung Internet and reopen Settings.
