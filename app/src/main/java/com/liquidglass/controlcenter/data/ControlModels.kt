package com.liquidglass.controlcenter.data

enum class ControlCategory(val label: String) {
    CONNECTIVITY("Connectivity"),
    DISPLAY("Display"),
    SOUND("Sound"),
    POWER("Power & Device"),
    PRIVACY("Security & Privacy"),
    PRODUCTIVITY("Productivity"),
    XOS("Infinix XOS"),
    MEDIA("Media"),
    INTEGRATIONS("Apps & Services")
}

enum class CapabilityTier(val badge: String) {
    PUBLIC_API("Native"),
    PERMISSION("Permission"),
    SHORTCUT("Shortcut"),
    THIRD_PARTY("App Link"),
    PRIVILEGED("System/Root")
}

enum class ControlId(
    val title: String,
    val subtitle: String,
    val category: ControlCategory,
    val tier: CapabilityTier
) {
    // Connectivity
    WIFI("Wi-Fi", "Network panel", ControlCategory.CONNECTIVITY, CapabilityTier.SHORTCUT),
    MOBILE_DATA("Mobile Data", "Cellular settings", ControlCategory.CONNECTIVITY, CapabilityTier.SHORTCUT),
    BLUETOOTH("Bluetooth", "Device panel", ControlCategory.CONNECTIVITY, CapabilityTier.SHORTCUT),
    AIRPLANE("Airplane", "System toggle", ControlCategory.CONNECTIVITY, CapabilityTier.SHORTCUT),
    HOTSPOT("Hotspot", "Tethering", ControlCategory.CONNECTIVITY, CapabilityTier.SHORTCUT),
    DATA_SAVER("Data Saver", "Usage limits", ControlCategory.CONNECTIVITY, CapabilityTier.SHORTCUT),
    VPN("VPN", "Active status", ControlCategory.CONNECTIVITY, CapabilityTier.PUBLIC_API),
    QUICK_SHARE("Quick Share", "Nearby Share", ControlCategory.CONNECTIVITY, CapabilityTier.SHORTCUT),
    NFC("NFC", "Tap & pay", ControlCategory.CONNECTIVITY, CapabilityTier.SHORTCUT),
    LOCATION("Location", "GPS access", ControlCategory.CONNECTIVITY, CapabilityTier.SHORTCUT),
    CAST("Cast", "Wireless display", ControlCategory.CONNECTIVITY, CapabilityTier.SHORTCUT),
    PRIVATE_DNS("Private DNS", "DNS settings", ControlCategory.CONNECTIVITY, CapabilityTier.SHORTCUT),
    CONNECTED_DEVICES("Devices", "Paired gear", ControlCategory.CONNECTIVITY, CapabilityTier.SHORTCUT),

    // Display
    AUTO_BRIGHTNESS("Auto Bright", "Adaptive", ControlCategory.DISPLAY, CapabilityTier.PERMISSION),
    DARK_MODE("Dark Mode", "Display theme", ControlCategory.DISPLAY, CapabilityTier.SHORTCUT),
    EYE_COMFORT("Eye Comfort", "Night light", ControlCategory.DISPLAY, CapabilityTier.SHORTCUT),
    AUTO_ROTATE("Auto-Rotate", "Orientation", ControlCategory.DISPLAY, CapabilityTier.PERMISSION),
    SCREEN_TIMEOUT("Timeout", "Sleep timer", ControlCategory.DISPLAY, CapabilityTier.SHORTCUT),
    DISPLAY_SIZE("Display Size", "Font & scale", ControlCategory.DISPLAY, CapabilityTier.SHORTCUT),
    REFRESH_RATE("Refresh Rate", "60/90/120 Hz", ControlCategory.DISPLAY, CapabilityTier.SHORTCUT),
    EXTRA_DIM("Extra Dim", "Accessibility", ControlCategory.DISPLAY, CapabilityTier.SHORTCUT),
    COLOR_CORRECTION("Color Mode", "Accessibility", ControlCategory.DISPLAY, CapabilityTier.SHORTCUT),

    // Sound
    DND("Do Not Disturb", "Silence alerts", ControlCategory.SOUND, CapabilityTier.PERMISSION),
    RINGER_MODE("Sound Mode", "Ring / Vibe / Mute", ControlCategory.SOUND, CapabilityTier.PUBLIC_API),
    AUDIO_OUTPUT("Audio Output", "Output switcher", ControlCategory.SOUND, CapabilityTier.SHORTCUT),

    // Power & Device
    BATTERY_SAVER("Battery Saver", "Power settings", ControlCategory.POWER, CapabilityTier.SHORTCUT),
    BATTERY_USAGE("Battery Info", "Health & usage", ControlCategory.POWER, CapabilityTier.PUBLIC_API),
    STORAGE("Storage", "Free space", ControlCategory.POWER, CapabilityTier.PUBLIC_API),
    DEVICE_TEMP("Temperature", "Battery thermal", ControlCategory.POWER, CapabilityTier.PUBLIC_API),
    POWER_MENU("Power Menu", "System power", ControlCategory.POWER, CapabilityTier.PRIVILEGED),

    // Security & Privacy
    PRIVACY_DASHBOARD("Privacy", "Dashboard", ControlCategory.PRIVACY, CapabilityTier.SHORTCUT),
    APP_PERMISSIONS("Permissions", "App manager", ControlCategory.PRIVACY, CapabilityTier.SHORTCUT),
    LOCK_SCREEN("Screen Lock", "Security", ControlCategory.PRIVACY, CapabilityTier.SHORTCUT),
    BIOMETRICS("Biometrics", "Fingerprint", ControlCategory.PRIVACY, CapabilityTier.SHORTCUT),
    FIND_MY_DEVICE("Find Device", "Location guard", ControlCategory.PRIVACY, CapabilityTier.SHORTCUT),
    SECURITY("Security", "System safety", ControlCategory.PRIVACY, CapabilityTier.SHORTCUT),

    // Productivity
    FLASHLIGHT("Flashlight", "Rear LED", ControlCategory.PRODUCTIVITY, CapabilityTier.PUBLIC_API),
    ALARM("Alarms", "Clock & timers", ControlCategory.PRODUCTIVITY, CapabilityTier.SHORTCUT),
    TIMER("Timer", "Quick timer", ControlCategory.PRODUCTIVITY, CapabilityTier.SHORTCUT),
    CALCULATOR("Calculator", "Quick math", ControlCategory.PRODUCTIVITY, CapabilityTier.SHORTCUT),
    ACCESSIBILITY("Accessibility", "System tools", ControlCategory.PRODUCTIVITY, CapabilityTier.SHORTCUT),
    ONE_HANDED("One-Handed", "Reachability", ControlCategory.PRODUCTIVITY, CapabilityTier.SHORTCUT),

    // Infinix XOS shortcuts
    XOS_SETTINGS("XOS Settings", "System hub", ControlCategory.XOS, CapabilityTier.SHORTCUT),
    XOS_GAME_MODE("Game Mode", "XArena / Utility", ControlCategory.XOS, CapabilityTier.SHORTCUT),
    XOS_POWER_MARATHON("Power Marathon", "Infinix battery", ControlCategory.XOS, CapabilityTier.SHORTCUT),

    // Third-Party & Google Ecosystem
    PROTON_VPN("Proton VPN", "VPN status", ControlCategory.INTEGRATIONS, CapabilityTier.THIRD_PARTY),
    POWERAMP("Poweramp", "Music player", ControlCategory.INTEGRATIONS, CapabilityTier.THIRD_PARTY),
    GEMINI("Gemini", "AI Assistant", ControlCategory.INTEGRATIONS, CapabilityTier.THIRD_PARTY),
    GOOGLE_WALLET("Wallet", "Payments", ControlCategory.INTEGRATIONS, CapabilityTier.THIRD_PARTY),
    GOOGLE_HOME("Home", "Smart home", ControlCategory.INTEGRATIONS, CapabilityTier.THIRD_PARTY),
    GOOGLE_MAPS("Maps", "Navigation", ControlCategory.INTEGRATIONS, CapabilityTier.THIRD_PARTY),
    GOOGLE_CALENDAR("Calendar", "Schedule", ControlCategory.INTEGRATIONS, CapabilityTier.THIRD_PARTY),
    GOOGLE_PHOTOS("Photos", "Library", ControlCategory.INTEGRATIONS, CapabilityTier.THIRD_PARTY),
    GOOGLE_DRIVE("Drive", "Cloud files", ControlCategory.INTEGRATIONS, CapabilityTier.THIRD_PARTY),
    GOOGLE_LENS("Lens", "Visual search", ControlCategory.INTEGRATIONS, CapabilityTier.THIRD_PARTY),
    GOOGLE_KEEP("Keep", "Notes", ControlCategory.INTEGRATIONS, CapabilityTier.THIRD_PARTY),
    SPOTIFY("Spotify", "Streaming", ControlCategory.INTEGRATIONS, CapabilityTier.THIRD_PARTY),
    YOUTUBE_MUSIC("YT Music", "Streaming", ControlCategory.INTEGRATIONS, CapabilityTier.THIRD_PARTY),
    TELEGRAM("Telegram", "Messaging", ControlCategory.INTEGRATIONS, CapabilityTier.THIRD_PARTY),
    WHATSAPP("WhatsApp", "Messaging", ControlCategory.INTEGRATIONS, CapabilityTier.THIRD_PARTY)
}

enum class GlassAccentPreset(val label: String, val hex: Long) {
    ICE_BLUE("Glacier", 0xFF38BDF8),
    SAPPHIRE("Sapphire", 0xFF60A5FA),
    EMERALD("Aurora", 0xFF34D399),
    AMBER("Warm Amber", 0xFFFBBF24),
    ROSE("Quartz", 0xFFFB7185),
    SILVER("Frost", 0xFFE2E8F0)
}

enum class ThemeMode(val label: String) {
    DARK("Dark"),
    LIGHT("Light")
}

enum class NotificationGroupCategory(val label: String) {
    CONVERSATIONS("Conversations"),
    SOCIAL("Social"),
    PRODUCTIVITY("Productivity"),
    MEDIA("Media"),
    SYSTEM("System"),
    OTHER("Other")
}

data class LiquidGlassPreferences(
    val customPhotoPath: String? = null,
    val customPhotoBlurRadius: Float = 24f,
    val glassOpacity: Float = 0.20f,
    val glassBrightness: Float = 0.14f,
    val accentPreset: GlassAccentPreset = GlassAccentPreset.ICE_BLUE,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val animationIntensity: Float = 1.0f,
    val smartSuggestionsEnabled: Boolean = true,
    val favoriteTileIds: List<String> = listOf(
        ControlId.FLASHLIGHT.name,
        ControlId.DND.name,
        ControlId.AUTO_ROTATE.name,
        ControlId.BATTERY_SAVER.name,
        ControlId.PROTON_VPN.name,
        ControlId.POWERAMP.name,
        ControlId.DARK_MODE.name,
        ControlId.EYE_COMFORT.name,
        ControlId.HOTSPOT.name,
        ControlId.QUICK_SHARE.name,
        ControlId.ALARM.name,
        ControlId.CALCULATOR.name
    ),
    val hiddenTileIds: Set<String> = emptySet()
)

data class LiveSystemSnapshot(
    val wifiConnected: Boolean = false,
    val wifiSsid: String = "Off",
    val mobileDataConnected: Boolean = false,
    val bluetoothEnabled: Boolean = false,
    val vpnActive: Boolean = false,
    val airplaneMode: Boolean = false,
    val locationEnabled: Boolean = false,
    val nfcSupported: Boolean = false,
    val nfcEnabled: Boolean = false,
    val flashlightOn: Boolean = false,
    val autoRotateOn: Boolean = false,
    val autoBrightnessOn: Boolean = false,
    val brightnessPercent: Int = 50,
    val mediaVolumePercent: Int = 50,
    val ringVolumePercent: Int = 50,
    val notificationVolumePercent: Int = 50,
    val alarmVolumePercent: Int = 50,
    val ringerModeLabel: String = "Ring",
    val dndEnabled: Boolean = false,
    val batteryPercent: Int = 0,
    val isCharging: Boolean = false,
    val batteryTempC: Float = 0f,
    val batteryHealthLabel: String = "Unknown",
    val batterySaverOn: Boolean = false,
    val storageUsedGb: Float = 0f,
    val storageTotalGb: Float = 0f,
    val protonVpnInstalled: Boolean = false,
    val powerampInstalled: Boolean = false
)

data class CompatibilityItem(
    val feature: String,
    val tier: CapabilityTier,
    val status: String,
    val note: String
)
