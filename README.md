# aps-phone
prosty dialer
# 📱 Aps Phone — Pure, Lightweight & Bloat-Free Android Dialer

**Aps Phone** is a minimalist, ultra-fast, and privacy-focused phone dialer built from the ground up for Android. Designed with a clean dark interface inspired by AOSP (Android Open Source Project), it strips away all the unnecessary clutter, ads, analytics, and heavy background services found in modern OEM dialer apps.

Type a number, tap the green call button, and connect. Nothing more, nothing less.

---

## ✨ Key Features

- **Zero Bloatware:** No contact syncing pop-ups, no spam-reporting cloud services, no video call integrations, and no hidden trackers.
- **Instant Launch & Ultra-Low Footprint:** Built using modern **Kotlin** and **Jetpack Compose**, the app starts instantaneously and uses virtually zero RAM or battery in the background.
- **Clean Dark UI:** High-contrast dark theme with large, circular AOSP-style keypad buttons (`0–9`, `*`, `#`) designed for effortless one-handed use.
- **Custom AOSP-Inspired Icon:** Features a custom-designed minimalist icon tailored for modern Android launchers.
- **Native System Integration:** Uses Android's native `Intent.ACTION_CALL` API to hand off calls directly to your device's built-in telecom framework, ensuring 100% reliability, VoLTE/Wi-Fi Calling support, and hardware compatibility.

---

## ⚙️ How It Works Under the Hood

Unlike heavy third-party dialers that try to replace your entire system telecom stack, **Aps Phone** acts as a clean, lightweight front-end dialpad:

1. **User Input:** You enter a phone number using the responsive Jetpack Compose dialpad interface.
2. **Permission Check:** When you press the call button, the app checks for the standard `android.permission.CALL_PHONE` runtime permission (and requests it cleanly if not yet granted).
3. **Direct Telecom Handoff:** Once verified, Aps Phone constructs a `tel:` URI and fires an `Intent.ACTION_CALL` directly to the Android OS Telecom Manager. Your phone immediately initiates the call through your carrier's native call screen.
4. **Zero Background Activity:** As soon as the call starts, Aps Phone stays completely idle—no background services, no wake locks, and no data collection.

---

## 🚀 Installation Guide (via ADB)

Because Aps Phone is an independent, lightweight build distributed directly outside the Google Play Store, installing it via **ADB (Android Debug Bridge)** is the fastest and cleanest method—especially on devices with strict manufacturer restrictions (such as Samsung One UI, Xiaomi HyperOS/MIUI, or ColorOS).

### Prerequisites
- A computer with **ADB** installed (`sudo apt install adb` on Ubuntu/Debian, or Android Platform-Tools on Windows/macOS).
- **USB Debugging** enabled on your Android phone (*Settings → About Phone → tap Build Number 7 times → Developer Options → USB Debugging*).

### Install Command
1. Download the compiled `app-debug.apk` (from the **Releases** or **Actions** tab).
2. Connect your phone via USB and run:
   ```bash
   adb install -r app-debug.apk
   ```
3. Grant the **Phone** permission when prompted on first launch, and you are ready to make calls.

---

## 🛠️ Building from Source

Want to inspect the code or compile the APK yourself? You can build the project directly from the command line without needing heavy IDEs:

1. Clone this repository:
   ```bash
   git clone https://github.com
   cd aps-phone
   ```
2. Set your local Android SDK path in `local.properties`:
   ```bash
   echo "sdk.dir=\$HOME/Android/Sdk" > local.properties
   ```
3. Build the debug APK using Gradle:
   ```bash
   ./gradlew assembleDebug
   ```
4. The compiled APK will be generated at:
   `app/build/outputs/apk/debug/app-debug.apk`

---

## 🔒 Privacy & Permissions

**Aps Phone respects your privacy completely:**
- **Internet Access:** None (`INTERNET` permission is not even requested in `AndroidManifest.xml`—the app is physically incapable of sending data over the network).
- **Required Permissions:** Only `and roid.permission.CALL_PHONE`, strictly needed to initiate outgoing phone calls when you press the dial bu
## 📄 License Uwaga żaden wydanie nie jest skompilowane trzeba samodzielnie go zainstalować i skompilować !!!!!!!!!!!!!!!!!!!!!!!!!!!!!

Created by **MaksMod**. Free to use, test, and modify for personal and educational purposes.
