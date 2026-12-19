# Android TV Support Plan

**Date:** 2026-12-19  
**Target Version:** `2.7.0` (`versionCode=221`)  
**Distribution:** Single universal APK (Phone + Android TV)

## Decisions
1. **Universal APK**: Declare `android.software.leanback` and `android.hardware.touchscreen` / `faketouch` with `android:required="false"`, add `LEANBACK_LAUNCHER`, and detect TV at runtime via `UiModeManager` / `FEATURE_LEANBACK`.
2. **Adaptive Shared UI**: Reuse existing screens and Light/Dark/System themes with D-pad focus rings (no duplicate focus stops), landscape orientation on TV, overscan-safe padding (`48.dp` horizontal), responsive multi-column grids, and a `320x180` `xhdpi` Leanback banner.
3. **Full Player Remote Support**: Intercept D-pad and media keys reliably via `MainActivity.dispatchKeyEvent` for both `EXO_PLAYER` and `WEB_EMBED` (including Dailymotion iframe `postMessage` play/pause/seek), synchronize ExoPlayer controller visibility with the top HUD, reset auto-hide timers during D-pad navigation, and hide touch-only UI/gestures on TV (edge drag zones, rotate button, screen lock).
4. **Feature Parity**: Keep the in-app updater and System/Light/Dark theme selector fully D-pad accessible on TV.

## Files
- **New**:
  - `android/app/src/main/res/drawable-xhdpi/tv_banner.png` (320x180 Leanback banner)
  - `android/app/src/main/java/com/esheeq/app/ui/util/TvSupport.kt` (`isAndroidTv`, `LocalIsTv`, `tvFocusable`, `tvFocusRing`, `TvIconButton`)
- **Modified**:
  - `android/app/src/main/AndroidManifest.xml`
  - `android/app/src/main/java/com/esheeq/app/MainActivity.kt`
  - `android/app/src/main/java/com/esheeq/app/ui/theme/Theme.kt`
  - `android/app/src/main/java/com/esheeq/app/ui/components/TerminalTopBar.kt`
  - `android/app/src/main/java/com/esheeq/app/ui/components/SearchBarComponent.kt`
  - `android/app/src/main/java/com/esheeq/app/ui/components/LatestEpisodeCard.kt`
  - `android/app/src/main/java/com/esheeq/app/ui/components/SeriesCard.kt`
  - `android/app/src/main/java/com/esheeq/app/ui/components/UpdateDialog.kt`
  - `android/app/src/main/java/com/esheeq/app/ui/home/HomeScreen.kt`
  - `android/app/src/main/java/com/esheeq/app/ui/series/SeriesDetailScreen.kt`
  - `android/app/src/main/java/com/esheeq/app/ui/player/PlayerScreen.kt`
  - `android/app/version.properties`
