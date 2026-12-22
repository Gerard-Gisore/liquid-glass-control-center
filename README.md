# Liquid Glass Control Center (v1.0.0)

Native Kotlin + Jetpack Compose Android Control Center & Notification Center inspired by Liquid Glass materials, optimized for the **Infinix Hot 50i (Android 14 / XOS 14.5, MediaTek Helio G81, Mali-G52 MC2)**.

## Features in v1.0.0 Foundation
- **Custom Photo Background with Real Blur**: Pick any gallery photo (`PickVisualMedia`), downscale safely, and render GPU-independent **StackBlur** optical refraction behind every glass surface with live controls for Blur Intensity (0–48), Glass Transparency, Glass Brightness, Theme Mode (Dark/Light), Accent Color, and Animation Intensity.
- **Native System Controls**: Rear LED flashlight (`CameraManager`), Brightness & Auto-Rotate (`Settings.System`), Do Not Disturb (`NotificationManager`), Ringer Mode & 4 audio volume streams (`AudioManager`), Battery level/temp/health (`BatteryManager`), Storage (`StatFs`), VPN status (`ConnectivityManager`), plus Android Settings/Panel shortcuts for Wi-Fi, Mobile Data, Bluetooth, Airplane, Hotspot, Data Saver, NFC, Location, Cast, and Infinix XOS utilities.
- **Notification Center**: Real `NotificationListenerService` with local-only grouping (Conversations, Social, Productivity, Media, System, Other), action triggers, and single/group dismissal.
- **Media & Poweramp Integration**: Real `MediaSessionManager` / `MediaController` detecting active sessions with Poweramp priority, album art, play/pause/next/previous, and app launch.
- **Third-Party & Google Ecosystem**: Proton VPN status + launch, Gemini, Wallet, Home, Maps, Calendar, Photos, Drive, Lens, Keep, Spotify, YouTube Music, Telegram, WhatsApp.
- **Smart Tile Manager & Device Audit**: Search, pin/unpin tiles persisted via DataStore, plus live hardware/permission audit matrix inside the app.

## Termux + GitHub Actions Build Workflow
```bash
mkdir -p ~/liquid-glass-cc && cd ~/liquid-glass-cc
unzip -o /sdcard/Download/liquid-glass-cc-v1.0-foundation-20261222.zip -d ~/liquid-glass-cc
git init
git add .
git commit -m "v1.0.0: Liquid Glass Control Center foundation + custom photo blur"
git branch -M main
git remote add origin https://github.com/Gerard-Gisore/liquid-glass-control-center.git
git push -u origin main
```
Then download `LiquidGlass-ControlCenter-APK` (`app-debug.apk`) from the **Actions** tab on GitHub.
