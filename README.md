# Liquid Glass Control Center v1.1.0

Native Kotlin + Jetpack Compose Android Control Center & Notification Center for **Infinix Hot 50i (Android 14 / XOS 14.5)**.

## What's Fixed & Added in v1.1.0
- **Media Poster Artwork + Seek Bar**: Resolves album art from `METADATA_KEY_ALBUM_ART`, `METADATA_KEY_ART`, content URIs, and falls back to the player's notification poster (`Visha Player`, `Poweramp`, `Spotify`, `YT Music`). Added live interactive seek bar + timestamps.
- **Rich Notifications + Direct App Open + Quick Reply**: Shows app icons, `largeIcon` thumbnails, and `EXTRA_PICTURE` posters. Tapping any notification opens its `PendingIntent` (with Android 14 background-start flags + app-launch fallback). Action buttons fire properly and `RemoteInput` reply actions open an inline Liquid Glass Quick Reply box.
- **Long-Press Floating Popup Card**: Holding any Quick Control tile opens an in-app Liquid Glass floating card with status, capability tier, and direct toggle/panel launch.
- **New Infinix Hot 50i & Google Tiles**: Added **Music Search (Hum/Song ID)**, **Scan QR Code**, **Smart Translator**, **Screenshot**, **Screen Recorder**, **Smart Panel**, **Eye Care**, and **Power Marathon**.
- **Blur Intensity & Contrast Polish**: Added side-by-side **Original vs. Blur %** live photo preview with instant 0–100% hardware blur + StackBlur fallback, fixed `"Mobile"` label truncation, fixed dark search bar text in Smart Tile Manager, and made Ring/Alerts/Alarm cards expand into interactive sliders.

## Termux Update Commands
```bash
cd ~/liquid-glass-cc
unzip -o /sdcard/Download/liquid-glass-cc-v1.1-polish-fixes-20261222.zip -d ~/liquid-glass-cc
git add .
git commit -m "v1.1.0: poster art, notification open/reply/icons, floating popup, XOS/Google tiles, blur preview"
git push
```
