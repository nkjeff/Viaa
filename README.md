# Viaa Lite

A deliberately small Android browser inspired by the lightweight feel of Via. This is a fresh implementation; it does not copy Via's source code, assets, or branding.

## Product boundary

Version 0.2.0 focuses on the everyday browser loop:

- Open an HTTP(S) address or search the web from one address bar.
- Back, forward, refresh, and return to the local start page.
- Save and open bookmarks.
- View and clear the local browsing history.
- Keep the application interface dark-only.

Not included: accounts, cloud sync, news feeds, ads, extensions, multiple tabs, password storage, and advanced customization. The aim is to keep the core small enough to understand and maintain.

## Technical choices

- **Kotlin + Android Views + Android WebView**: native Android implementation with no cross-platform runtime or bundled browser engine.
- **Small layers**: `BrowserActivity` owns screen interactions; `BrowserClients` owns WebView callbacks and navigation policy; `BrowserUrlResolver` handles address/search input; `BrowserRepository` owns local browser data.
- **Local persistence**: bookmarks and the most recent 100 distinct history entries are stored on-device in app-private preferences. No account or sync service is used.
- **Network safety**: JavaScript and DOM storage are enabled for modern sites; file/content access and mixed content are disabled; SSL certificate errors are always cancelled; unknown URL schemes are blocked. HTTP pages are supported because this is a browser, but they are not encrypted by the transport.
- **Dark-only application UI**: the app ships with one dark theme rather than a day/night switch. Website colors remain under the website's control so pages are not forcibly inverted.
- **Release size optimization**: R8 code shrinking and Android resource shrinking are enabled for Release builds. No additional browser engine or large UI toolkit is bundled.

## ABI policy

The supported device ABI is **arm64-v8a**. Gradle sets `abiFilters` to `arm64-v8a` and builds a tiny JNI marker library with the Android NDK. The native library is packaged only for arm64-v8a, so Android's package manager rejects installation on devices that cannot load that ABI. The app also checks the device ABI and the JNI marker at startup.

The native marker intentionally has no browser logic. Its only job is to make the APK genuinely ABI-specific without introducing a large native dependency.

## Build

Open this directory in Android Studio and let Gradle sync. Use JDK 17 and install Android SDK Platform 35, NDK 27.2.12479018, and CMake 3.22.1. The project uses Android Gradle Plugin 8.7.3 and Kotlin 2.0.21.

Build a debug APK for direct testing:

```bash
gradle --no-daemon :app:assembleDebug
```

Build the optimized Release APK:

```bash
gradle --no-daemon :app:assembleRelease
```

The Debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`. The Release output is `app/build/outputs/apk/release/app-release-unsigned.apk`; it is intentionally unsigned until a private distribution signing key is configured.

## Continuous integration

GitHub Actions builds both variants, runs the URL resolver unit tests, checks that the Release APK contains only `lib/arm64-v8a/libviaa_arch.so`, and records the exact APK file sizes. Debug, unsigned Release, and the size report are uploaded as separate workflow artifacts.

## Tests

The URL resolver has JVM unit tests covering blank input, HTTPS prefixing, explicit HTTP URLs, search terms, and localhost URLs:

```bash
gradle --no-daemon :app:testDebugUnitTest
```

## Maintenance rules

1. Keep WebView configuration and navigation policy out of the activity wherever practical.
2. Do not add a library for a feature that can be implemented clearly with Android platform APIs.
3. Any new persisted field must have a documented default and a backward-compatible read path.
4. Add tests for URL parsing and persistence rules when those areas change.
5. Keep the supported ABI, dark-only theme, and no-account/no-tracking boundary explicit in code review.

## Current status

Version 0.2.0 includes Release code/resource shrinking and automated artifact sizing. CI validation is configured; real-device validation is still needed for WebView behavior, system-bar insets, and Android 15/ColorOS-specific behavior.
