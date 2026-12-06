# Alight

100% offline, local-first commuter geofence alarm for **KRL Jabodetabek** riders on Android.

Alight tracks your distance to your destination station using Android's built-in hardware GNSS (`LocationManager`) and wakes you before your stop without leaking alarm audio through your phone speaker in a quiet train car.

## Key Features

- **Offline KRL Jabodetabek catalog:** 85 stations across all 5 lines (Bogor, Cikarang, Rangkasbitung, Tangerang, and Tanjung Priok) bundled locally in `assets/krl_jabodetabek.json` with official KAI Commuter station codes, transit indicators, search, line filters, and favorites.
- **Dual-stage geofence alerts with adaptive GPS polling:** Configurable **Early Warning** (default 1,500 m) and **Final Alarm** (default 500 m) thresholds with consecutive-fix filtering and distance-tiered GPS polling (`FAR`, `APPROACHING`, `CRITICAL`) to save battery on long rides.
- **Smart Audio & Anti-Speaker-Leak engine:** Detects USB-C DACs (`TYPE_USB_DEVICE` / `TYPE_USB_HEADSET`), wired 3.5 mm headsets, and Bluetooth audio devices. Synthesized PCM chimes play over `USAGE_MEDIA` with `AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK` so your music or podcast ducks smoothly instead of pausing. If no private audio device is connected, or if your headset/DAC is unplugged mid-alert, audio stops immediately and falls back to vibration only.
- **OLED Dark Material 3 interface:** True-dark (`#080B0E`) Jetpack Compose UI using locally bundled Open Font License (OFL) fonts (`Alata`, `Instrument Sans`, and `Spline Sans Mono`).

## Privacy & Permissions

Alight is built strictly local-first and FOSS-compliant:

- **Zero `INTERNET` permission:** The app cannot make network requests or transmit telemetry.
- **Zero `ACCESS_BACKGROUND_LOCATION` permission:** Location is only read while you actively run a trip via a visible foreground service (`While using the app`).
- **Zero proprietary SDKs or trackers:** Uses Android platform APIs, Jetpack Compose, DataStore, and `kotlinx.serialization` only (no Google Play Services, FusedLocationProvider, Firebase, or Play dependency metadata blocks).

| Permission | Purpose |
| :--- | :--- |
| `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION` | Computes real-time Haversine/WGS84 distance to your target KRL station while tracking is active. |
| `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_LOCATION` | Keeps active station tracking running inside a visible foreground service while your screen is off during your commute. |
| `POST_NOTIFICATIONS` | Shows persistent live distance updates and arrival alerts on Android 13+ (API 33+). |
| `VIBRATE` | Drives Early Warning, Final Alarm, and vibrate-only fallback haptics when no private audio output is attached. |
| `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` | Optional shortcut so riders on aggressive OEM firmwares can exempt the active trip service from background throttling. |

## Requirements

- Android 8.0 Oreo (`minSdk 26`) or newer (`targetSdk 37`).

## Building from Source

### Toolchain

- **JDK:** JDK 25 or Android Studio bundled JBR (compiles to JVM target 17).
  - Note: `gradle.properties` sets `org.gradle.java.home` to the default Windows Android Studio JBR path (`C:/Program Files/Android/Android Studio/jbr`). On Linux, macOS, CI, or F-Droid build servers, override it with `-Dorg.gradle.java.home=/path/to/jdk` or remove that line from `gradle.properties`.
- **Android SDK:** Platform 37 (`compileSdk = 37`).
- **Build system:** Included Gradle Wrapper (`Gradle 9.7.1`, `AGP 9.5.3`, `Kotlin 2.3.21`).

### Run Unit Tests & Build Release APK

On Windows (PowerShell):

```powershell
.\gradlew.bat testDebugUnitTest assembleRelease
```

On Linux / macOS:

```bash
./gradlew testDebugUnitTest assembleRelease
```

### Release Signing (Optional)

- **Unsigned / F-Droid build:** If no `keystore.properties` file is present in the project root, `assembleRelease` succeeds and outputs an R8-minified, resource-shrunk unsigned APK at `app/build/outputs/apk/release/app-release-unsigned.apk`.
- **Signed release build:** Create an untracked `keystore.properties` file in the project root:

```properties
storeFile=alight-release.jks
storePassword=YOUR_STORE_PASSWORD
keyAlias=YOUR_KEY_ALIAS
keyPassword=YOUR_KEY_PASSWORD
```

When present, Gradle signs the release build and outputs `app/build/outputs/apk/release/app-release.apk`.

## License

Copyright (C) Alight Contributors.

This program is free software licensed under the **GNU General Public License v3.0** (or, at your option, any later version). See [LICENSE](LICENSE) for the full license text.
