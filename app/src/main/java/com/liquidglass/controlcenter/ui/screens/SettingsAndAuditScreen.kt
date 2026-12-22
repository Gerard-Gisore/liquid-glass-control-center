package com.liquidglass.controlcenter.ui.screens

import android.graphics.Bitmap
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.liquidglass.controlcenter.data.GlassAccentPreset
import com.liquidglass.controlcenter.data.LiquidGlassPreferences
import com.liquidglass.controlcenter.data.ThemeMode
import com.liquidglass.controlcenter.system.SystemAudit
import com.liquidglass.controlcenter.ui.components.GlassCard
import com.liquidglass.controlcenter.ui.components.GlassPermissionCard
import com.liquidglass.controlcenter.ui.theme.LocalGlassTokens

@Composable
fun SettingsAndAuditScreen(
    prefs: LiquidGlassPreferences,
    previewPhoto: Bitmap?,
    audit: SystemAudit.DeviceReport,
    onPickPhoto: () -> Unit,
    onClearPhoto: () -> Unit,
    onBlurChange: (Float) -> Unit,
    onOpacityChange: (Float) -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onAccentChange: (GlassAccentPreset) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onAnimationIntensityChange: (Float) -> Unit,
    onSmartSuggestionsChange: (Boolean) -> Unit,
    onOverlayEnabledChange: (Boolean) -> Unit,
    onOverlayShowHintsChange: (Boolean) -> Unit,
    onOverlayWidthChange: (Int) -> Unit,
    onOverlayHeightChange: (Int) -> Unit,
    onOverlayTopOffsetChange: (Int) -> Unit,
    onOpenNotifAccess: () -> Unit,
    onOpenWriteSettings: () -> Unit,
    onOpenDndAccess: () -> Unit,
    onOpenOverlay: () -> Unit
) {
    val tokens = LocalGlassTokens.current
    val scroll = rememberScrollState()
    val blurPct = ((prefs.customPhotoBlurRadius / 64f) * 100f).toInt().coerceIn(0, 100)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        GlassCard(cornerRadius = 26.dp, elevated = true, contentPadding = 14.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Custom Photo Background",
                    color = tokens.primaryText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                if (previewPhoto != null) {
                    val livePreviewBlurDp = (prefs.customPhotoBlurRadius / 64f) * 28f
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(86.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, tokens.glassBorderTop.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        ) {
                            Image(
                                bitmap = previewPhoto.asImageBitmap(),
                                contentDescription = "Original photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Text(
                                text = "Original",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .background(Color.Black.copy(alpha = 0.45f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(86.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, tokens.accent.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                        ) {
                            val blurMod = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && livePreviewBlurDp > 0.5f) {
                                Modifier.fillMaxSize().blur(livePreviewBlurDp.dp)
                            } else {
                                Modifier.fillMaxSize()
                            }
                            Image(
                                bitmap = previewPhoto.asImageBitmap(),
                                contentDescription = "Blurred preview",
                                contentScale = ContentScale.Crop,
                                modifier = blurMod
                            )
                            Text(
                                text = "Blur $blurPct%",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .background(Color.Black.copy(alpha = 0.45f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                } else {
                    Text(
                        text = "Pick any photo from your gallery to drive real blurred Liquid Glass depth behind every panel.",
                        color = tokens.secondaryText,
                        fontSize = 12.sp
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(tokens.accent.copy(alpha = 0.90f))
                            .clickable { onPickPhoto() }
                            .padding(vertical = 11.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (prefs.customPhotoPath != null) "Change Photo" else "Choose Photo",
                            color = Color(0xFF04101B),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (prefs.customPhotoPath != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(tokens.inactiveTileFill)
                                .border(1.dp, tokens.glassBorderTop.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                                .clickable { onClearPhoto() }
                                .padding(horizontal = 16.dp, vertical = 11.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Remove",
                                color = tokens.primaryText,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                Text(
                    text = "Photo Blur Intensity: $blurPct% (0 = sharp, 100 = deep frost)",
                    color = tokens.primaryText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Slider(
                    value = prefs.customPhotoBlurRadius,
                    onValueChange = onBlurChange,
                    valueRange = 0f..64f,
                    colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = tokens.accent)
                )

                Text(
                    text = "Glass Transparency: ${(prefs.glassOpacity * 100).toInt()}%",
                    color = tokens.primaryText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Slider(
                    value = prefs.glassOpacity,
                    onValueChange = onOpacityChange,
                    valueRange = 0.08f..0.55f,
                    colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = tokens.accent)
                )

                Text(
                    text = "Glass Brightness: ${(prefs.glassBrightness * 100).toInt()}%",
                    color = tokens.primaryText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Slider(
                    value = prefs.glassBrightness,
                    onValueChange = onBrightnessChange,
                    valueRange = 0.02f..0.40f,
                    colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = tokens.accent)
                )
            }
        }

        GlassCard(cornerRadius = 24.dp, contentPadding = 14.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Appearance & Accent", color = tokens.primaryText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        val selected = mode == prefs.themeMode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (selected) tokens.accent.copy(alpha = 0.88f) else tokens.inactiveTileFill)
                                .clickable { onThemeModeChange(mode) }
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = mode.label,
                                color = if (selected) Color(0xFF04101B) else tokens.primaryText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    GlassAccentPreset.entries.forEach { preset ->
                        val selected = preset == prefs.accentPreset
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(preset.hex))
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) Color.White else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { onAccentChange(preset) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Smart Suggestions", color = tokens.primaryText, fontSize = 13.sp)
                    Switch(checked = prefs.smartSuggestionsEnabled, onCheckedChange = onSmartSuggestionsChange)
                }
                Text(
                    text = "Animation Intensity: ${(prefs.animationIntensity * 100).toInt()}%",
                    color = tokens.primaryText,
                    fontSize = 12.sp
                )
                Slider(
                    value = prefs.animationIntensity,
                    onValueChange = onAnimationIntensityChange,
                    valueRange = 0f..1.5f,
                    colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = tokens.accent)
                )
            }
        }

        // Swipe-Down Overlay Shade (Left = Alerts, Right = Controls)
        GlassCard(cornerRadius = 24.dp, elevated = true, contentPadding = 14.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Swipe-Down Overlay Handles",
                    color = tokens.primaryText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Tap or swipe down left handle (Alerts) or right handle (Controls). Default Top Offset (34 dp) places them safely below the status bar so XOS won't block touches.",
                    color = tokens.secondaryText,
                    fontSize = 11.5.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (audit.hasOverlayPermission) "Enable Overlay Handles" else "Grant Overlay First",
                        color = tokens.primaryText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Switch(
                        checked = prefs.overlayEnabled && audit.hasOverlayPermission,
                        onCheckedChange = { wantOn ->
                            if (wantOn && !audit.hasOverlayPermission) {
                                onOpenOverlay()
                            } else {
                                onOverlayEnabledChange(wantOn)
                            }
                        }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Show Subtle Handle Pills", color = tokens.primaryText, fontSize = 13.sp)
                    Switch(checked = prefs.overlayShowHints, onCheckedChange = onOverlayShowHintsChange)
                }
                Text(
                    text = "Handle Width: ${prefs.overlayHandleWidthDp} dp",
                    color = tokens.primaryText,
                    fontSize = 12.sp
                )
                Slider(
                    value = prefs.overlayHandleWidthDp.toFloat(),
                    onValueChange = { onOverlayWidthChange(it.toInt()) },
                    valueRange = 60f..180f,
                    colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = tokens.accent)
                )
                Text(
                    text = "Handle Height: ${prefs.overlayHandleHeightDp} dp",
                    color = tokens.primaryText,
                    fontSize = 12.sp
                )
                Slider(
                    value = prefs.overlayHandleHeightDp.toFloat(),
                    onValueChange = { onOverlayHeightChange(it.toInt()) },
                    valueRange = 14f..48f,
                    colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = tokens.accent)
                )
                Text(
                    text = "Top Offset (below status bar): ${prefs.overlayTopOffsetDp} dp",
                    color = tokens.primaryText,
                    fontSize = 12.sp
                )
                Slider(
                    value = prefs.overlayTopOffsetDp.toFloat(),
                    onValueChange = { onOverlayTopOffsetChange(it.toInt()) },
                    valueRange = 0f..96f,
                    colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = tokens.accent)
                )
            }
        }

        Text("Permissions", color = tokens.primaryText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        GlassPermissionCard(
            title = "Notification & Media Access",
            reason = "Required for Notification Center posters, quick reply, app opening, and Poweramp/Visha artwork.",
            granted = audit.hasNotificationAccess,
            onGrantClick = onOpenNotifAccess
        )
        GlassPermissionCard(
            title = "Modify System Settings",
            reason = "Required for direct Brightness, Auto-Brightness, and Auto-Rotate toggles.",
            granted = audit.hasWriteSettings,
            onGrantClick = onOpenWriteSettings
        )
        GlassPermissionCard(
            title = "Do Not Disturb Access",
            reason = "Required for direct 1-tap Do Not Disturb toggle.",
            granted = audit.hasDndAccess,
            onGrantClick = onOpenDndAccess
        )
        GlassPermissionCard(
            title = "Display Over Other Apps",
            reason = "Optional for floating overlay triggers.",
            granted = audit.hasOverlayPermission,
            onGrantClick = onOpenOverlay
        )

        GlassCard(cornerRadius = 24.dp, contentPadding = 14.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Device Audit • ${audit.manufacturer} ${audit.model}",
                    color = tokens.primaryText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Android ${audit.androidRelease} (API ${audit.apiLevel}) • RAM ${"%.1f".format(audit.totalRamGb)} GB",
                    color = tokens.secondaryText,
                    fontSize = 11.sp
                )
                Text(
                    text = "Flash: ${if (audit.hasFlash) "Yes" else "No"} • NFC: ${if (audit.hasNfc) "Yes" else "No"} • Gyro: ${if (audit.hasGyro) "Yes" else "No"} • Light: ${if (audit.hasLightSensor) "Yes" else "No"}",
                    color = tokens.secondaryText,
                    fontSize = 11.sp
                )
                audit.matrix.forEach { item ->
                    Column(modifier = Modifier.padding(top = 4.dp)) {
                        Text(
                            text = "${item.feature} — ${item.status} (${item.tier.badge})",
                            color = tokens.primaryText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = item.note,
                            color = tokens.secondaryText,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(18.dp))
    }
}
