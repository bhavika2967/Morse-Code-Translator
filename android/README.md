# Morse Code Translator (Android — Kotlin + Jetpack Compose)

A native Android two-way **Morse Code Translator** built with **Kotlin**, **Jetpack Compose**, and **Material 3**, featuring the same Warm Editorial palette and ITU-R M.1677 engine as the desktop app plus mobile-native capabilities.

## Android Features

- **Two-Way ITU-R M.1677 Translation**: Instant English ↔ International Morse Code (`A–Z`, `0–9`, and standard punctuation) with validation notices.
- **Tactile Telegraph Keypad**: Dedicated mobile keypad (`· Dit`, `− Dah`, `Space`, `/ Word`, `Backspace`) with tactile haptic vibration feedback.
- **Audio & Flashlight Playback**: Synthesizes a 650 Hz sine-wave telegraph tone via `AudioTrack` at 5–30 WPM and optionally pulses the device camera flashlight via `CameraManager`.
- **Android System Integration**: Copy to clipboard, native Android Share sheet (`Intent.ACTION_SEND`), and an interactive Material 3 `ModalBottomSheet` Reference Chart.

## Opening & Building in Android Studio

1. Open **Android Studio** (Ladybug / 2024.2 or newer).
2. Choose **File → Open...** and select the `android/` directory.
3. Allow Gradle sync to download dependencies (Android SDK 35, JDK 17).
4. Connect an Android device (API 26+) or start an Android Emulator and click **Run ('app')**.

### Command-Line Build & Tests

```bash
cd android
gradle testDebugUnitTest
gradle assembleDebug
```
