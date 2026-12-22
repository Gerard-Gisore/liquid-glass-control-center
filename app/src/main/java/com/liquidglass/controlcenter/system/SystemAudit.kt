package com.liquidglass.controlcenter.system

import android.app.ActivityManager
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorManager
import android.os.Build
import android.provider.Settings
import com.liquidglass.controlcenter.data.CapabilityTier
import com.liquidglass.controlcenter.data.CompatibilityItem

object SystemAudit {

    data class DeviceReport(
        val manufacturer: String,
        val model: String,
        val androidRelease: String,
        val apiLevel: Int,
        val displayBuild: String,
        val totalRamGb: Float,
        val hasFlash: Boolean,
        val hasNfc: Boolean,
        val hasGyro: Boolean,
        val hasLightSensor: Boolean,
        val hasNotificationAccess: Boolean,
        val hasWriteSettings: Boolean,
        val hasOverlayPermission: Boolean,
        val hasDndAccess: Boolean,
        val matrix: List<CompatibilityItem>
    )

    fun runAudit(context: Context): DeviceReport {
        val pm = context.packageManager
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val memInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memInfo)
        val totalRamGb = memInfo.totalMem / (1024f * 1024f * 1024f)

        val hasFlash = pm.hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH)
        val hasNfc = pm.hasSystemFeature(PackageManager.FEATURE_NFC)
        val hasGyro = sm.getDefaultSensor(Sensor.TYPE_GYROSCOPE) != null
        val hasLight = sm.getDefaultSensor(Sensor.TYPE_LIGHT) != null

        val notifAccess = isNotificationListenerEnabled(context)
        val writeSettings = Settings.System.canWrite(context)
        val overlayPerm = Settings.canDrawOverlays(context)
        val dndAccess = nm.isNotificationPolicyAccessGranted

        val matrix = listOf(
            CompatibilityItem("Flashlight (Rear LED)", CapabilityTier.PUBLIC_API, if (hasFlash) "Supported" else "Missing HW", "Direct instant CameraManager torch toggle"),
            CompatibilityItem("4 Volume Streams & Sound Mode", CapabilityTier.PUBLIC_API, "Supported", "Interactive sliders for Media, Ring, Alerts, Alarm"),
            CompatibilityItem("Battery Health / Temp / Storage", CapabilityTier.PUBLIC_API, "Supported", "Live BatteryManager & StatFs"),
            CompatibilityItem("VPN Active Indicator", CapabilityTier.PUBLIC_API, "Supported", "ConnectivityManager TRANSPORT_VPN"),
            CompatibilityItem("Brightness / Auto-Rotate", CapabilityTier.PERMISSION, if (writeSettings) "Granted" else "Needs Permission", "Requires Modify System Settings"),
            CompatibilityItem("Do Not Disturb", CapabilityTier.PERMISSION, if (dndAccess) "Granted" else "Needs Permission", "Direct toggle once granted"),
            CompatibilityItem("Notification Center + Quick Reply", CapabilityTier.PERMISSION, if (notifAccess) "Granted" else "Needs Permission", "Includes app icons, posters, inline RemoteInput reply & tap-to-open"),
            CompatibilityItem("Media / Poweramp / Visha Poster Art", CapabilityTier.PERMISSION, if (notifAccess) "Granted" else "Needs Permission", "Reads MediaMetadata + URI + notification largeIcon fallback"),
            CompatibilityItem("Wi-Fi / Data / NFC / Volume Panels", CapabilityTier.SHORTCUT, "Floating Panel", "Android 14 blocks silent toggles; opens compact bottom panels"),
            CompatibilityItem("Long-Press Floating Tile Card", CapabilityTier.PUBLIC_API, "Supported", "Opens in-app Liquid Glass popup card with quick actions & panel shortcuts"),
            CompatibilityItem("Music Search / Scan QR / Translator", CapabilityTier.THIRD_PARTY, "App Link", "Google Sound Search, Lens QR scanner, Translate intents"),
            CompatibilityItem("Silent System Shade Replace / Screenshot", CapabilityTier.PRIVILEGED, "Restricted", "Requires root, AccessibilityService, or system privileges")
        )

        return DeviceReport(
            manufacturer = Build.MANUFACTURER,
            model = Build.MODEL,
            androidRelease = Build.VERSION.RELEASE ?: "?",
            apiLevel = Build.VERSION.SDK_INT,
            displayBuild = Build.DISPLAY ?: "Unknown",
            totalRamGb = totalRamGb,
            hasFlash = hasFlash,
            hasNfc = hasNfc,
            hasGyro = hasGyro,
            hasLightSensor = hasLight,
            hasNotificationAccess = notifAccess,
            hasWriteSettings = writeSettings,
            hasOverlayPermission = overlayPerm,
            hasDndAccess = dndAccess,
            matrix = matrix
        )
    }

    fun isNotificationListenerEnabled(context: Context): Boolean {
        val enabled = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners"
        ) ?: return false
        return enabled.contains(context.packageName)
    }
}
