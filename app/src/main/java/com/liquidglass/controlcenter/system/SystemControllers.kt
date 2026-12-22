package com.liquidglass.controlcenter.system

import android.app.NotificationManager
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.location.LocationManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.nfc.NfcAdapter
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.PowerManager
import android.os.StatFs
import android.provider.AlarmClock
import android.provider.Settings
import com.liquidglass.controlcenter.data.ControlId
import com.liquidglass.controlcenter.data.LiveSystemSnapshot
import kotlin.math.roundToInt

class SystemControllers(private val context: Context) {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
    private val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    private val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
    private val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    private var torchOn = false
    private var torchCameraId: String? = findTorchCameraId()

    private fun findTorchCameraId(): String? {
        return try {
            cameraManager.cameraIdList.firstOrNull { id ->
                val chars = cameraManager.getCameraCharacteristics(id)
                chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true &&
                    chars.get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_BACK
            }
        } catch (_: Throwable) {
            null
        }
    }

    fun readSnapshot(): LiveSystemSnapshot {
        val network = connectivityManager.activeNetwork
        val caps = network?.let { connectivityManager.getNetworkCapabilities(it) }
        val wifiConnected = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        val mobileConnected = caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true
        val vpnActive = connectivityManager.allNetworks.any { net ->
            connectivityManager.getNetworkCapabilities(net)
                ?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true
        }

        val btEnabled = try {
            val bm = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
            bm?.adapter?.isEnabled == true
        } catch (_: SecurityException) {
            false
        }

        val airplane = Settings.Global.getInt(
            context.contentResolver,
            Settings.Global.AIRPLANE_MODE_ON, 0
        ) != 0

        val locationOn = try {
            locationManager.isLocationEnabled
        } catch (_: Throwable) {
            false
        }

        val nfcSupported = context.packageManager.hasSystemFeature(PackageManager.FEATURE_NFC)
        val nfcEnabled = try {
            NfcAdapter.getDefaultAdapter(context)?.isEnabled == true
        } catch (_: Throwable) {
            false
        }

        val autoRotate = Settings.System.getInt(
            context.contentResolver,
            Settings.System.ACCELEROMETER_ROTATION, 0
        ) != 0

        val brightnessMode = Settings.System.getInt(
            context.contentResolver,
            Settings.System.SCREEN_BRIGHTNESS_MODE,
            Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
        )
        val brightnessRaw = Settings.System.getInt(
            context.contentResolver,
            Settings.System.SCREEN_BRIGHTNESS, 128
        )

        val dnd = notificationManager.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL
        val ringerLabel = when (audioManager.ringerMode) {
            AudioManager.RINGER_MODE_SILENT -> "Silent"
            AudioManager.RINGER_MODE_VIBRATE -> "Vibrate"
            else -> "Ring"
        }

        val battIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = battIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, 0) ?: 0
        val scale = battIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100)?.coerceAtLeast(1) ?: 100
        val battPct = ((level * 100f) / scale).roundToInt()
        val status = battIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        val tempTenths = battIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
        val health = when (battIntent?.getIntExtra(BatteryManager.EXTRA_HEALTH, -1)) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "Good"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheat"
            BatteryManager.BATTERY_HEALTH_DEAD -> "Degraded"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over-voltage"
            BatteryManager.BATTERY_HEALTH_COLD -> "Cold"
            else -> "Normal"
        }

        val stat = StatFs(Environment.getDataDirectory().path)
        val totalBytes = stat.totalBytes
        val availBytes = stat.availableBytes
        val totalGb = totalBytes / (1024f * 1024f * 1024f)
        val usedGb = (totalBytes - availBytes) / (1024f * 1024f * 1024f)

        return LiveSystemSnapshot(
            wifiConnected = wifiConnected,
            wifiSsid = if (wifiConnected) "Connected" else "Off",
            mobileDataConnected = mobileConnected,
            bluetoothEnabled = btEnabled,
            vpnActive = vpnActive,
            airplaneMode = airplane,
            locationEnabled = locationOn,
            nfcSupported = nfcSupported,
            nfcEnabled = nfcEnabled,
            flashlightOn = torchOn,
            autoRotateOn = autoRotate,
            autoBrightnessOn = brightnessMode == Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC,
            brightnessPercent = ((brightnessRaw / 255f) * 100f).roundToInt().coerceIn(0, 100),
            mediaVolumePercent = streamPercent(AudioManager.STREAM_MUSIC),
            ringVolumePercent = streamPercent(AudioManager.STREAM_RING),
            notificationVolumePercent = streamPercent(AudioManager.STREAM_NOTIFICATION),
            alarmVolumePercent = streamPercent(AudioManager.STREAM_ALARM),
            ringerModeLabel = ringerLabel,
            dndEnabled = dnd,
            batteryPercent = battPct,
            isCharging = isCharging,
            batteryTempC = tempTenths / 10f,
            batteryHealthLabel = health,
            batterySaverOn = powerManager.isPowerSaveMode,
            storageUsedGb = usedGb,
            storageTotalGb = totalGb,
            protonVpnInstalled = ThirdPartyIntegrations.isInstalled(context, ThirdPartyIntegrations.PKG_PROTON_VPN),
            powerampInstalled = ThirdPartyIntegrations.isInstalled(context, ThirdPartyIntegrations.PKG_POWERAMP)
        )
    }

    private fun streamPercent(stream: Int): Int {
        val max = audioManager.getStreamMaxVolume(stream).coerceAtLeast(1)
        val cur = audioManager.getStreamVolume(stream)
        return ((cur * 100f) / max).roundToInt().coerceIn(0, 100)
    }

    fun setStreamPercent(stream: Int, percent: Int) {
        val max = audioManager.getStreamMaxVolume(stream).coerceAtLeast(1)
        val target = ((percent.coerceIn(0, 100) / 100f) * max).roundToInt()
        try {
            audioManager.setStreamVolume(stream, target, 0)
        } catch (_: SecurityException) {
            openIntent(
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) Intent(Settings.Panel.ACTION_VOLUME)
                else Intent(Settings.ACTION_SOUND_SETTINGS)
            )
        }
    }

    fun setBrightnessPercent(percent: Int): Boolean {
        if (!Settings.System.canWrite(context)) {
            openWriteSettingsPermission()
            return false
        }
        val value = ((percent.coerceIn(1, 100) / 100f) * 255f).roundToInt().coerceIn(1, 255)
        Settings.System.putInt(
            context.contentResolver,
            Settings.System.SCREEN_BRIGHTNESS_MODE,
            Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
        )
        Settings.System.putInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, value)
        return true
    }

    fun toggleAutoBrightness(): Boolean {
        if (!Settings.System.canWrite(context)) {
            openWriteSettingsPermission()
            return false
        }
        val cur = Settings.System.getInt(
            context.contentResolver,
            Settings.System.SCREEN_BRIGHTNESS_MODE,
            Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
        )
        val next = if (cur == Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC) {
            Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
        } else {
            Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC
        }
        Settings.System.putInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS_MODE, next)
        return true
    }

    fun toggleAutoRotate(): Boolean {
        if (!Settings.System.canWrite(context)) {
            openWriteSettingsPermission()
            return false
        }
        val cur = Settings.System.getInt(
            context.contentResolver,
            Settings.System.ACCELEROMETER_ROTATION, 0
        )
        Settings.System.putInt(
            context.contentResolver,
            Settings.System.ACCELEROMETER_ROTATION,
            if (cur == 0) 1 else 0
        )
        return true
    }

    fun toggleFlashlight(): Boolean {
        val id = torchCameraId ?: findTorchCameraId()?.also { torchCameraId = it } ?: return false
        return try {
            torchOn = !torchOn
            cameraManager.setTorchMode(id, torchOn)
            true
        } catch (_: Throwable) {
            torchOn = false
            false
        }
    }

    fun toggleDnd(): Boolean {
        if (!notificationManager.isNotificationPolicyAccessGranted) {
            openIntent(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
            return false
        }
        val cur = notificationManager.currentInterruptionFilter
        val next = if (cur == NotificationManager.INTERRUPTION_FILTER_ALL) {
            NotificationManager.INTERRUPTION_FILTER_PRIORITY
        } else {
            NotificationManager.INTERRUPTION_FILTER_ALL
        }
        notificationManager.setInterruptionFilter(next)
        return true
    }

    fun cycleRingerMode() {
        try {
            val next = when (audioManager.ringerMode) {
                AudioManager.RINGER_MODE_NORMAL -> AudioManager.RINGER_MODE_VIBRATE
                AudioManager.RINGER_MODE_VIBRATE -> AudioManager.RINGER_MODE_SILENT
                else -> AudioManager.RINGER_MODE_NORMAL
            }
            audioManager.ringerMode = next
        } catch (_: SecurityException) {
            openIntent(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
        }
    }

    fun triggerControl(id: ControlId) {
        when (id) {
            // Compact floating system panels instead of full-screen Settings wherever Android 14 allows
            ControlId.WIFI -> openIntent(
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) Intent(Settings.Panel.ACTION_WIFI)
                else Intent(Settings.ACTION_WIFI_SETTINGS)
            )
            ControlId.MOBILE_DATA -> openIntent(
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY)
                else Intent(Settings.ACTION_DATA_ROAMING_SETTINGS)
            )
            ControlId.BLUETOOTH -> openIntent(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
            ControlId.AIRPLANE -> openIntent(Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS))
            ControlId.HOTSPOT -> openIntent(Intent(Settings.ACTION_WIRELESS_SETTINGS))
            ControlId.DATA_SAVER -> openIntent(Intent(Settings.ACTION_IGNORE_BACKGROUND_DATA_RESTRICTIONS_SETTINGS))
            ControlId.VPN -> {
                if (!ThirdPartyIntegrations.launchPackage(context, ThirdPartyIntegrations.PKG_PROTON_VPN)) {
                    openIntent(Intent(Settings.ACTION_VPN_SETTINGS))
                }
            }
            ControlId.QUICK_SHARE -> openIntent(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
            ControlId.NFC -> openIntent(
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) Intent(Settings.Panel.ACTION_NFC)
                else Intent(Settings.ACTION_NFC_SETTINGS)
            )
            ControlId.LOCATION -> openIntent(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
            ControlId.CAST -> openIntent(Intent(Settings.ACTION_CAST_SETTINGS))
            ControlId.PRIVATE_DNS -> openIntent(Intent(Settings.ACTION_WIRELESS_SETTINGS))
            ControlId.CONNECTED_DEVICES -> openIntent(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))

            ControlId.AUTO_BRIGHTNESS -> toggleAutoBrightness()
            ControlId.DARK_MODE -> openIntent(Intent(Settings.ACTION_DISPLAY_SETTINGS))
            ControlId.EYE_COMFORT, ControlId.XOS_EYE_CARE -> openIntent(Intent(Settings.ACTION_NIGHT_DISPLAY_SETTINGS))
            ControlId.AUTO_ROTATE -> toggleAutoRotate()
            ControlId.SCREEN_TIMEOUT -> openIntent(Intent(Settings.ACTION_DISPLAY_SETTINGS))
            ControlId.DISPLAY_SIZE -> openIntent(Intent(Settings.ACTION_DISPLAY_SETTINGS))
            ControlId.REFRESH_RATE -> openIntent(Intent(Settings.ACTION_DISPLAY_SETTINGS))
            ControlId.EXTRA_DIM -> openIntent(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            ControlId.COLOR_CORRECTION -> openIntent(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))

            ControlId.DND -> toggleDnd()
            ControlId.RINGER_MODE -> cycleRingerMode()
            ControlId.AUDIO_OUTPUT -> openIntent(
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) Intent(Settings.Panel.ACTION_VOLUME)
                else Intent(Settings.ACTION_SOUND_SETTINGS)
            )

            ControlId.BATTERY_SAVER, ControlId.XOS_POWER_MARATHON -> openIntent(Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS))
            ControlId.BATTERY_USAGE -> openIntent(Intent(Intent.ACTION_POWER_USAGE_SUMMARY))
            ControlId.STORAGE -> openIntent(Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS))
            ControlId.DEVICE_TEMP -> openIntent(Intent(Intent.ACTION_POWER_USAGE_SUMMARY))
            ControlId.POWER_MENU -> openIntent(Intent(Settings.ACTION_DEVICE_INFO_SETTINGS))

            ControlId.PRIVACY_DASHBOARD -> openIntent(Intent(Settings.ACTION_PRIVACY_SETTINGS))
            ControlId.APP_PERMISSIONS -> openIntent(Intent(Settings.ACTION_APPLICATION_SETTINGS))
            ControlId.LOCK_SCREEN -> openIntent(Intent(Settings.ACTION_SECURITY_SETTINGS))
            ControlId.BIOMETRICS -> openIntent(Intent(Settings.ACTION_SECURITY_SETTINGS))
            ControlId.FIND_MY_DEVICE -> openIntent(Intent(Settings.ACTION_SECURITY_SETTINGS))
            ControlId.SECURITY -> openIntent(Intent(Settings.ACTION_SECURITY_SETTINGS))

            ControlId.FLASHLIGHT -> toggleFlashlight()
            ControlId.QR_SCANNER -> ThirdPartyIntegrations.launchQrScanner(context)
            ControlId.MUSIC_SEARCH -> ThirdPartyIntegrations.launchGoogleMusicSearch(context)
            ControlId.SMART_TRANSLATE -> ThirdPartyIntegrations.launchTranslator(context)
            ControlId.SCREENSHOT -> openIntent(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            ControlId.SCREEN_RECORD -> openIntent(Intent(Settings.ACTION_DISPLAY_SETTINGS))
            ControlId.ALARM -> openIntent(Intent(AlarmClock.ACTION_SHOW_ALARMS))
            ControlId.TIMER -> openIntent(Intent(AlarmClock.ACTION_SET_TIMER))
            ControlId.CALCULATOR -> openIntent(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_CALCULATOR))
            ControlId.ACCESSIBILITY -> openIntent(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            ControlId.ONE_HANDED -> openIntent(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))

            ControlId.XOS_SMART_PANEL -> {
                if (!ThirdPartyIntegrations.launchPackage(context, ThirdPartyIntegrations.PKG_SMART_PANEL)) {
                    openIntent(Intent(Settings.ACTION_SETTINGS))
                }
            }
            ControlId.XOS_SETTINGS,
            ControlId.XOS_GAME_MODE -> openIntent(Intent(Settings.ACTION_SETTINGS))

            ControlId.PROTON_VPN -> ThirdPartyIntegrations.launchOrFallback(context, ThirdPartyIntegrations.PKG_PROTON_VPN, Settings.ACTION_VPN_SETTINGS)
            ControlId.POWERAMP -> ThirdPartyIntegrations.launchOrFallback(context, ThirdPartyIntegrations.PKG_POWERAMP, Settings.ACTION_SOUND_SETTINGS)
            ControlId.GEMINI -> ThirdPartyIntegrations.launchOrFallback(context, ThirdPartyIntegrations.PKG_GOOGLE_SEARCH, Settings.ACTION_VOICE_INPUT_SETTINGS)
            ControlId.GOOGLE_WALLET -> ThirdPartyIntegrations.launchPackage(context, ThirdPartyIntegrations.PKG_WALLET)
            ControlId.GOOGLE_HOME -> ThirdPartyIntegrations.launchPackage(context, ThirdPartyIntegrations.PKG_HOME)
            ControlId.GOOGLE_MAPS -> ThirdPartyIntegrations.launchPackage(context, ThirdPartyIntegrations.PKG_MAPS)
            ControlId.GOOGLE_CALENDAR -> ThirdPartyIntegrations.launchPackage(context, ThirdPartyIntegrations.PKG_CALENDAR)
            ControlId.GOOGLE_PHOTOS -> ThirdPartyIntegrations.launchPackage(context, ThirdPartyIntegrations.PKG_PHOTOS)
            ControlId.GOOGLE_DRIVE -> ThirdPartyIntegrations.launchPackage(context, ThirdPartyIntegrations.PKG_DRIVE)
            ControlId.GOOGLE_LENS -> ThirdPartyIntegrations.launchPackage(context, ThirdPartyIntegrations.PKG_LENS)
            ControlId.GOOGLE_KEEP -> ThirdPartyIntegrations.launchPackage(context, ThirdPartyIntegrations.PKG_KEEP)
            ControlId.SPOTIFY -> ThirdPartyIntegrations.launchPackage(context, ThirdPartyIntegrations.PKG_SPOTIFY)
            ControlId.YOUTUBE_MUSIC -> ThirdPartyIntegrations.launchPackage(context, ThirdPartyIntegrations.PKG_YT_MUSIC)
            ControlId.TELEGRAM -> ThirdPartyIntegrations.launchPackage(context, ThirdPartyIntegrations.PKG_TELEGRAM)
            ControlId.WHATSAPP -> ThirdPartyIntegrations.launchPackage(context, ThirdPartyIntegrations.PKG_WHATSAPP)
        }
    }

    fun openNotificationListenerSettings() {
        openIntent(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
    }

    fun openWriteSettingsPermission() {
        val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:${context.packageName}"))
        openIntent(intent)
    }

    fun openOverlayPermission() {
        val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))
        openIntent(intent)
    }

    fun openDndPermission() {
        openIntent(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
    }

    private fun openIntent(intent: Intent) {
        try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (_: Throwable) {
            try {
                context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } catch (_: Throwable) {
                // safe fallback
            }
        }
    }
}
