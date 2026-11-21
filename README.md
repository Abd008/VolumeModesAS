# Volume Modes

An Android app that changes sound, brightness, and Do Not Disturb (DND) settings for common places. It provides manual controls and attempts to switch modes automatically based on the currently connected Wi-Fi network.

## Project Brief

The goal of this project was to make a simple context-aware device mode controller.

- **College mode**: keep the phone quiet and reduce distraction.
- **Home mode**: restore normal sound and use a comfortable media level and brightness.
- **Outdoor mode**: keep sound active through vibration and return brightness to automatic control.

The app was built as an initial Android prototype. It has three on-screen buttons and a network receiver that recognizes two home SSIDs and one college SSID. Networks that do not match are treated as outdoor environments.

## Features

- Manual mode selection
- Automatic mode selection from the active Wi-Fi SSID
- Automatic DND enable/disable
- Manual or automatic screen brightness control
- Ringer-mode and media-volume adjustment
- Status text and toast feedback

## Mode Behavior

| Mode | Ringer | Media volume | Brightness | DND |
|---|---|---:|---|---|
| College | Silent | 0 | Manual, 40 | Enabled |
| Home | Normal | 50% of maximum | Manual, 60 | Disabled |
| Outdoor | Vibrate | 1 | Automatic | Disabled |

## Wi-Fi Detection

The current implementation recognizes these configured networks:

- `Athri` - Home
- `Athri_5G` - Home
- `DRAIT Wi-Fi` - College

When Wi-Fi is disconnected or the SSID is not recognized, the app switches to Outdoor mode.

The network check is implemented with `WifiReceiver`, while the mode actions are exposed by `MainActivity`.

## Project Structure

```text
app/src/main/
|-- AndroidManifest.xml
|-- java/com/example/volumemodes/
|   |-- MainActivity.java
|   `-- WifiReceiver.java
`-- res/layout/activity_main.xml
```

## Requirements

- Android Studio with Android SDK 36
- Android device or emulator running Android 7.0 (API 24) or newer
- Java 11
- Gradle 8.13
- Android Gradle Plugin 8.13.1

## Build and Run

Open the project in Android Studio, allow Gradle sync to complete, then run the `app` configuration on a device or emulator.

From a Windows command prompt:

```bat
gradlew.bat assembleDebug
```

The debug APK will be written to:

```text
app\build\outputs\apk\debug\app-debug.apk
```

## Required Device Permissions

On first use, Android will ask for access to:

- **Modify system settings**: allows the app to change screen brightness
- **Do Not Disturb access**: allows the app to enable or disable DND

Wi-Fi and location-related permissions are declared in the manifest. On recent Android versions, SSID access may also require a runtime location permission and location services to be enabled.

## Current Limitations

- Wi-Fi names are hard-coded in `WifiReceiver.java`; no settings screen is currently available.
- Automatic detection depends on Android permitting location and Wi-Fi SSID access.
- Android 12 and newer behavior for Wi-Fi SSIDs can require the Nearby Wi-Fi Devices or location workflow.
- Broadcast receiver behavior may differ across Android versions.
- No persistent storage is used for the selected mode or network configuration.
- DND and write-settings permissions are system settings that require explicit user approval.

## Technology

- Java
- Android SDK
- AndroidX AppCompat
- Material Components
- Gradle with Android Gradle Plugin
