package com.liquidglass.controlcenter.ui.screens

import android.media.AudioManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BrightnessMedium
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.liquidglass.controlcenter.data.ControlCategory
import com.liquidglass.controlcenter.data.ControlId
import com.liquidglass.controlcenter.data.LiquidGlassPreferences
import com.liquidglass.controlcenter.data.LiveSystemSnapshot
import com.liquidglass.controlcenter.system.ActiveMediaInfo
import com.liquidglass.controlcenter.ui.components.GlassBatteryIndicator
import com.liquidglass.controlcenter.ui.components.GlassCard
import com.liquidglass.controlcenter.ui.components.GlassMediaPlayer
import com.liquidglass.controlcenter.ui.components.GlassSlider
import com.liquidglass.controlcenter.ui.components.GlassStatusIndicator
import com.liquidglass.controlcenter.ui.components.GlassTile
import com.liquidglass.controlcenter.ui.theme.LocalGlassTokens

@Composable
fun ControlCenterScreen(
    prefs: LiquidGlassPreferences,
    snapshot: LiveSystemSnapshot,
    media: ActiveMediaInfo?,
    onTriggerControl: (ControlId) -> Unit,
    onBrightnessChange: (Int) -> Unit,
    onVolumeChange: (Int, Int) -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaPrev: () -> Unit,
    onMediaNext: () -> Unit,
    onMediaOpen: () -> Unit
) {
    val tokens = LocalGlassTokens.current
    val scroll = rememberScrollState()

    val favoriteControls = prefs.favoriteTileIds
        .mapNotNull { name -> ControlId.entries.firstOrNull { it.name == name } }
        .filter { it.name !in prefs.hiddenTileIds }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Live status strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                GlassStatusIndicator(
                    label = if (snapshot.vpnActive) "VPN On" else "VPN Off",
                    active = snapshot.vpnActive
                )
                GlassStatusIndicator(
                    label = if (snapshot.wifiConnected) "Wi-Fi" else if (snapshot.mobileDataConnected) "Data" else "Offline",
                    active = snapshot.wifiConnected || snapshot.mobileDataConnected
                )
            }
            GlassBatteryIndicator(
                percent = snapshot.batteryPercent,
                isCharging = snapshot.isCharging,
                tempC = snapshot.batteryTempC
            )
        }

        // Smart suggestion banner
        if (prefs.smartSuggestionsEnabled) {
            val suggestion = when {
                snapshot.batteryPercent in 1..20 && !snapshot.batterySaverOn ->
                    "Low battery (${snapshot.batteryPercent}%): Tap Battery Saver below." to ControlId.BATTERY_SAVER
                !snapshot.vpnActive && snapshot.protonVpnInstalled ->
                    "VPN disconnected: Tap to open Proton VPN." to ControlId.PROTON_VPN
                else -> null
            }
            if (suggestion != null) {
                GlassCard(cornerRadius = 20.dp, contentPadding = 12.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = suggestion.first,
                            color = tokens.primaryText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        GlassStatusIndicator(
                            label = "Open",
                            active = true,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
            }
        }

        // Primary 2x2 Connectivity Grid
        GlassCard(cornerRadius = 28.dp, elevated = true, contentPadding = 10.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassTile(
                        title = "Wi-Fi",
                        subtitle = snapshot.wifiSsid,
                        icon = iconForControl(ControlId.WIFI),
                        active = snapshot.wifiConnected,
                        onClick = { onTriggerControl(ControlId.WIFI) },
                        modifier = Modifier.weight(1f)
                    )
                    GlassTile(
                        title = "Bluetooth",
                        subtitle = if (snapshot.bluetoothEnabled) "On" else "Off",
                        icon = iconForControl(ControlId.BLUETOOTH),
                        active = snapshot.bluetoothEnabled,
                        onClick = { onTriggerControl(ControlId.BLUETOOTH) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassTile(
                        title = "Mobile Data",
                        subtitle = if (snapshot.mobileDataConnected) "Active" else "Panel",
                        icon = iconForControl(ControlId.MOBILE_DATA),
                        active = snapshot.mobileDataConnected,
                        onClick = { onTriggerControl(ControlId.MOBILE_DATA) },
                        modifier = Modifier.weight(1f)
                    )
                    GlassTile(
                        title = "Airplane",
                        subtitle = if (snapshot.airplaneMode) "On" else "Off",
                        icon = iconForControl(ControlId.AIRPLANE),
                        active = snapshot.airplaneMode,
                        onClick = { onTriggerControl(ControlId.AIRPLANE) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Media Player (Poweramp & active Android MediaSession)
        GlassMediaPlayer(
            media = media,
            onPlayPause = onMediaPlayPause,
            onPrevious = onMediaPrev,
            onNext = onMediaNext,
            onOpenApp = onMediaOpen
        )

        // Brightness & Audio sliders
        GlassSlider(
            label = "Brightness",
            valuePercent = snapshot.brightnessPercent,
            icon = Icons.Rounded.BrightnessMedium,
            onValueChange = onBrightnessChange
        )
        GlassSlider(
            label = "Media Volume",
            valuePercent = snapshot.mediaVolumePercent,
            icon = Icons.Rounded.VolumeUp,
            onValueChange = { onVolumeChange(AudioManager.STREAM_MUSIC, it) }
        )

        // Secondary volume sliders (compact 3-col grid)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GlassCard(modifier = Modifier.weight(1f), cornerRadius = 20.dp, contentPadding = 10.dp) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text("Ring", color = tokens.secondaryText, fontSize = 11.sp)
                    Text("${snapshot.ringVolumePercent}%", color = tokens.primaryText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
            GlassCard(modifier = Modifier.weight(1f), cornerRadius = 20.dp, contentPadding = 10.dp) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text("Alerts", color = tokens.secondaryText, fontSize = 11.sp)
                    Text("${snapshot.notificationVolumePercent}%", color = tokens.primaryText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
            GlassCard(modifier = Modifier.weight(1f), cornerRadius = 20.dp, contentPadding = 10.dp) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text("Alarm", color = tokens.secondaryText, fontSize = 11.sp)
                    Text("${snapshot.alarmVolumePercent}%", color = tokens.primaryText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }

        // Favorite Quick Tiles Grid (2 columns)
        Text(
            text = "Quick Controls",
            color = tokens.primaryText,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(top = 4.dp, start = 4.dp)
        )
        favoriteControls.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                pair.forEach { control ->
                    val isActive = isTileActive(control, snapshot)
                    val subtitle = dynamicSubtitle(control, snapshot)
                    GlassTile(
                        title = control.title,
                        subtitle = subtitle,
                        icon = iconForControl(control),
                        active = isActive,
                        onClick = { onTriggerControl(control) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        // Google Ecosystem & Third-Party Integrations row
        Text(
            text = "Ecosystem & Apps",
            color = tokens.primaryText,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(top = 6.dp, start = 4.dp)
        )
        val ecosystem = listOf(
            ControlId.GEMINI, ControlId.GOOGLE_WALLET,
            ControlId.GOOGLE_HOME, ControlId.GOOGLE_MAPS,
            ControlId.GOOGLE_PHOTOS, ControlId.GOOGLE_DRIVE,
            ControlId.GOOGLE_LENS, ControlId.GOOGLE_KEEP,
            ControlId.SPOTIFY, ControlId.YOUTUBE_MUSIC,
            ControlId.TELEGRAM, ControlId.WHATSAPP
        ).filter { it.name !in prefs.hiddenTileIds }

        ecosystem.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                pair.forEach { control ->
                    GlassTile(
                        title = control.title,
                        subtitle = control.subtitle,
                        icon = iconForControl(control),
                        active = false,
                        onClick = { onTriggerControl(control) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }

        // Storage & XOS Info Card
        GlassCard(cornerRadius = 24.dp, contentPadding = 14.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Device & Infinix XOS",
                    color = tokens.primaryText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Storage: ${"%.1f".format(snapshot.storageUsedGb)} / ${"%.1f".format(snapshot.storageTotalGb)} GB • Battery Health: ${snapshot.batteryHealthLabel}",
                    color = tokens.secondaryText,
                    fontSize = 12.sp
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassTile(
                        title = "XOS Settings",
                        subtitle = "System hub",
                        icon = iconForControl(ControlId.XOS_SETTINGS),
                        active = false,
                        onClick = { onTriggerControl(ControlId.XOS_SETTINGS) },
                        modifier = Modifier.weight(1f)
                    )
                    GlassTile(
                        title = "Privacy",
                        subtitle = "Permissions",
                        icon = iconForControl(ControlId.PRIVACY_DASHBOARD),
                        active = false,
                        onClick = { onTriggerControl(ControlId.PRIVACY_DASHBOARD) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
    }
}

private fun isTileActive(id: ControlId, s: LiveSystemSnapshot): Boolean = when (id) {
    ControlId.FLASHLIGHT -> s.flashlightOn
    ControlId.DND -> s.dndEnabled
    ControlId.AUTO_ROTATE -> s.autoRotateOn
    ControlId.AUTO_BRIGHTNESS -> s.autoBrightnessOn
    ControlId.BATTERY_SAVER -> s.batterySaverOn
    ControlId.PROTON_VPN, ControlId.VPN -> s.vpnActive
    ControlId.LOCATION -> s.locationEnabled
    ControlId.NFC -> s.nfcEnabled
    else -> false
}

private fun dynamicSubtitle(id: ControlId, s: LiveSystemSnapshot): String = when (id) {
    ControlId.FLASHLIGHT -> if (s.flashlightOn) "On" else "Off"
    ControlId.DND -> if (s.dndEnabled) "Active" else "Off"
    ControlId.AUTO_ROTATE -> if (s.autoRotateOn) "On" else "Locked"
    ControlId.BATTERY_SAVER -> if (s.batterySaverOn) "On" else "Off"
    ControlId.PROTON_VPN -> if (s.vpnActive) "Connected" else if (s.protonVpnInstalled) "Ready" else "Not installed"
    ControlId.POWERAMP -> if (s.powerampInstalled) "Installed" else "Not installed"
    ControlId.RINGER_MODE -> s.ringerModeLabel
    ControlId.NFC -> if (!s.nfcSupported) "No HW" else if (s.nfcEnabled) "On" else "Off"
    else -> id.subtitle
}
