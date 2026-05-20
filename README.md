# 4G5G

A personal Android app that lets you switch between **5G Only**, **4G Only**, and **5G + 4G** network modes with one tap. Uses Android's Accessibility Service to automate selection on the hidden system "Preferred Network Type" screen — **no root, no ADB required**.

## Features

- **iOS-inspired UI** — rounded card popup, soft gradients, segmented controls
- **3 quick options** — 5G Only (NR), 4G Only (LTE), 5G/4G (NR + LTE)
- **Dual-SIM aware** — pick which SIM to switch when two are active
- **Accessibility-driven automation** — taps the right option for you
- **Popup launcher** — opens as a floating card, not fullscreen
- **Three-mode theming** — Light / Dark / Auto
- **Per-SIM history & memory** — remembers the last mode you picked per SIM
- **MVVM architecture** — ViewModel + LiveData + Repository pattern

## Stack

| Layer | Tech |
|---|---|
| Language | Kotlin 2.0.21 |
| Build | AGP 8.7.0, Gradle 8.9 |
| UI | Material 3, ViewBinding |
| Architecture | MVVM (ViewModel + LiveData + Repository) |
| Storage | Room (SQLite) via KSP |
| Async | Kotlin Coroutines |
| Serialization | Gson |
| Min SDK | 26 (Android 8.0) |
| Target SDK | 35 (Android 15) |

## How It Works

1. You tap an option in the popup.
2. App launches the system's hidden **Preferred Network Type** picker (the `RadioInfo` activity, with fallbacks).
3. The Accessibility Service detects the screen, finds the matching option (e.g. "NR only"), and taps it.
4. Service presses Back to dismiss the system screen.
5. You're returned to your home screen with the new mode active.

## Setup

### 1. Build & install
```bash
./gradlew assembleDebug
./gradlew installDebug
```
Or open in Android Studio (Hedgehog or later) and run.

### 2. Grant Accessibility permission (one-time)
On first launch, the app prompts you. Or manually:
> Settings → Accessibility → 4G5G → Enable

### 3. (Optional) Grant Phone permission for dual SIM
If you use two SIMs, the popup will show a chip strip to pick which SIM to switch. The app needs the `READ_PHONE_STATE` permission to detect SIMs — tap "Grant" in the popup or enable it from the app's Settings screen. Without it, only your default data SIM is targeted.

### 4. Tap the launcher icon → pick a mode.

## Project Structure

```
app/src/main/
├── AndroidManifest.xml
├── java/com/networkswitcher/app/
│   ├── NetworkSwitcherApp.kt          # Application class
│   ├── MainActivity.kt                # Popup launcher
│   ├── SettingsActivity.kt            # Settings screen
│   ├── data/
│   │   ├── model/
│   │   │   ├── NetworkMode.kt         # 5G/4G/Both enum
│   │   │   └── ThemeMode.kt           # Light/Dark/Auto
│   │   ├── local/                     # Room: DAOs + entities + DB
│   │   └── repository/
│   │       └── NetworkModeRepository.kt
│   ├── service/
│   │   └── NetworkSwitchAccessibilityService.kt
│   ├── ui/
│   │   ├── viewmodel/
│   │   │   ├── MainViewModel.kt
│   │   │   ├── SettingsViewModel.kt
│   │   │   └── MainViewModelFactory.kt
│   │   └── dialog/
│   │       └── IOSStyleDialog.kt
│   └── util/
│       ├── AccessibilityUtils.kt
│       ├── ThemeManager.kt
│       └── Constants.kt
└── res/
    ├── drawable/                      # Icons, backgrounds, gradients
    ├── layout/
    │   ├── activity_main.xml          # Popup
    │   └── activity_settings.xml
    ├── values/, values-night/         # Colors, themes, strings
    └── xml/
        └── accessibility_service_config.xml
```

## Important Notes & Limitations

### Dual-SIM behavior
The app passes the chosen subscription ID as intent extras (`SUB_ID`, `subscription`, `sub_id`) when launching the system network screen. **Most OEMs honor this and open the screen pre-targeted at that SIM.** A few (older MIUI builds, some Vivo builds) ignore the extras and always open the picker on the active data SIM. If that happens on your device, switch the default data SIM first via Settings → SIM card manager.

### Device compatibility
The Accessibility Service tries several entry points to the system network mode picker:
1. `com.android.phone.settings.RadioInfo` (stock Android / Pixel)
2. `com.android.settings.TestingSettings`
3. `Settings.ACTION_NETWORK_OPERATOR_SETTINGS`
4. `Settings.ACTION_WIRELESS_SETTINGS`

Behavior varies by OEM. On Samsung One UI, Xiaomi MIUI, OnePlus OxygenOS, etc., the system screen may look different — adjust `NetworkMode.systemUiLabels` in `data/model/NetworkMode.kt` if your device uses different labels (e.g. "5G/LTE/3G/2G auto" instead of "NR LTE").

### Label customization
Found the system screen but no option got tapped? Check `NetworkMode.kt`:
```kotlin
NR_ONLY(
    systemUiLabels = listOf("NR only", "NR Only", "5G only", "5G Only")
)
```
Add the exact text your device shows. Case-insensitive equality is used.

### 5G availability
Pure "NR only" mode isn't supported on all carriers/devices. If 5G drops, your phone will not fall back to 4G in this mode — you'll have no signal. Use "5G / 4G" for everyday use.

### Privacy
- No internet permission requested.
- All data stays on-device (Room SQLite).
- Accessibility Service only activates when you tap an option, and only interacts with the network settings screen (declared in `accessibility_service_config.xml`).

## License

Personal use. No license attached.
