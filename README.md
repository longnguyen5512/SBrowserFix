# SBrowserFix

LSPosed / Vector module (`com.fix.sbrowser`) that forces `View.LAYER_TYPE_SOFTWARE` on Samsung Internet (`com.sec.android.app.sbrowser`) Settings activities (`*.settings.*`) to prevent the Android 17 `RenderThread` HWUI crash when opening Samsung Internet Settings.

## Build

```bash
./build.sh
```

Requires Android SDK Build-Tools `37.0.0` and `android-37.2` platform (`SBrowserFix.apk` is signed with a local `debug.keystore` generated on first build).

## Usage

1. Install `SBrowserFix.apk`.
2. Enable **SBrowserFix** in Vector / LSPosed Manager and scope **Samsung Internet** (`com.sec.android.app.sbrowser`).
3. Force-stop Samsung Internet and reopen Settings.
