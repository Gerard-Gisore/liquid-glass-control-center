package com.liquidglass.controlcenter.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.ui.graphics.vector.ImageVector
import com.liquidglass.controlcenter.data.ControlId

fun iconForControl(id: ControlId): ImageVector = when (id) {
    ControlId.WIFI -> Icons.Rounded.Wifi
    ControlId.MOBILE_DATA -> Icons.Rounded.SignalCellularAlt
    ControlId.BLUETOOTH -> Icons.Rounded.Bluetooth
    ControlId.AIRPLANE -> Icons.Rounded.AirplanemodeActive
    ControlId.HOTSPOT -> Icons.Rounded.WifiTethering
    ControlId.DATA_SAVER -> Icons.Rounded.DataSaverOn
    ControlId.VPN, ControlId.PROTON_VPN -> Icons.Rounded.VpnKey
    ControlId.QUICK_SHARE -> Icons.Rounded.Share
    ControlId.NFC -> Icons.Rounded.Nfc
    ControlId.LOCATION -> Icons.Rounded.LocationOn
    ControlId.CAST -> Icons.Rounded.Cast
    ControlId.PRIVATE_DNS -> Icons.Rounded.Dns
    ControlId.CONNECTED_DEVICES -> Icons.Rounded.DevicesOther
    ControlId.AUTO_BRIGHTNESS -> Icons.Rounded.BrightnessAuto
    ControlId.DARK_MODE -> Icons.Rounded.DarkMode
    ControlId.EYE_COMFORT, ControlId.XOS_EYE_CARE -> Icons.Rounded.Visibility
    ControlId.AUTO_ROTATE -> Icons.Rounded.ScreenRotation
    ControlId.SCREEN_TIMEOUT -> Icons.Rounded.Schedule
    ControlId.DISPLAY_SIZE -> Icons.Rounded.FormatSize
    ControlId.REFRESH_RATE -> Icons.Rounded.Speed
    ControlId.EXTRA_DIM -> Icons.Rounded.BrightnessLow
    ControlId.COLOR_CORRECTION -> Icons.Rounded.InvertColors
    ControlId.DND -> Icons.Rounded.DoNotDisturbOn
    ControlId.RINGER_MODE -> Icons.Rounded.NotificationsActive
    ControlId.AUDIO_OUTPUT -> Icons.Rounded.Headphones
    ControlId.BATTERY_SAVER, ControlId.XOS_POWER_MARATHON -> Icons.Rounded.BatterySaver
    ControlId.BATTERY_USAGE -> Icons.Rounded.BatteryStd
    ControlId.STORAGE -> Icons.Rounded.Storage
    ControlId.DEVICE_TEMP -> Icons.Rounded.Thermostat
    ControlId.POWER_MENU -> Icons.Rounded.PowerSettingsNew
    ControlId.PRIVACY_DASHBOARD, ControlId.SECURITY -> Icons.Rounded.Security
    ControlId.APP_PERMISSIONS -> Icons.Rounded.AdminPanelSettings
    ControlId.LOCK_SCREEN -> Icons.Rounded.Lock
    ControlId.BIOMETRICS -> Icons.Rounded.Fingerprint
    ControlId.FIND_MY_DEVICE -> Icons.Rounded.MyLocation
    ControlId.FLASHLIGHT -> Icons.Rounded.FlashlightOn
    ControlId.QR_SCANNER -> Icons.Rounded.QrCodeScanner
    ControlId.MUSIC_SEARCH -> Icons.Rounded.GraphicEq
    ControlId.SMART_TRANSLATE -> Icons.Rounded.Translate
    ControlId.SCREENSHOT -> Icons.Rounded.Screenshot
    ControlId.SCREEN_RECORD -> Icons.Rounded.Videocam
    ControlId.ALARM -> Icons.Rounded.Alarm
    ControlId.TIMER -> Icons.Rounded.Timer
    ControlId.CALCULATOR -> Icons.Rounded.Calculate
    ControlId.ACCESSIBILITY -> Icons.Rounded.AccessibilityNew
    ControlId.ONE_HANDED -> Icons.Rounded.StayCurrentPortrait
    ControlId.XOS_SETTINGS -> Icons.Rounded.Settings
    ControlId.XOS_SMART_PANEL -> Icons.Rounded.ViewSidebar
    ControlId.XOS_GAME_MODE -> Icons.Rounded.SportsEsports
    ControlId.POWERAMP, ControlId.SPOTIFY, ControlId.YOUTUBE_MUSIC -> Icons.Rounded.MusicNote
    ControlId.GEMINI -> Icons.Rounded.AutoAwesome
    ControlId.GOOGLE_WALLET -> Icons.Rounded.AccountBalanceWallet
    ControlId.GOOGLE_HOME -> Icons.Rounded.Home
    ControlId.GOOGLE_MAPS -> Icons.Rounded.Map
    ControlId.GOOGLE_CALENDAR -> Icons.Rounded.CalendarMonth
    ControlId.GOOGLE_PHOTOS -> Icons.Rounded.PhotoLibrary
    ControlId.GOOGLE_DRIVE -> Icons.Rounded.Cloud
    ControlId.GOOGLE_LENS -> Icons.Rounded.CenterFocusWeak
    ControlId.GOOGLE_KEEP -> Icons.Rounded.StickyNote2
    ControlId.TELEGRAM, ControlId.WHATSAPP -> Icons.Rounded.Chat
}
