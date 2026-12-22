package com.liquidglass.controlcenter.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.liquidglass.controlcenter.data.BackgroundPhotoManager
import com.liquidglass.controlcenter.data.ControlId
import com.liquidglass.controlcenter.data.LiquidGlassPreferences
import com.liquidglass.controlcenter.data.PreferencesManager
import com.liquidglass.controlcenter.system.MediaSessionHub
import com.liquidglass.controlcenter.system.OverlayTriggerService
import com.liquidglass.controlcenter.system.NotificationRepository
import com.liquidglass.controlcenter.system.SystemAudit
import com.liquidglass.controlcenter.system.SystemControllers
import com.liquidglass.controlcenter.ui.components.GlassBackdropLayer
import com.liquidglass.controlcenter.ui.components.GlassCard
import com.liquidglass.controlcenter.ui.theme.LocalGlassTokens
import com.liquidglass.controlcenter.ui.theme.buildGlassTokens
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class RootTab(val label: String) {
    CONTROL("Controls"),
    NOTIFICATIONS("Alerts"),
    TILES("Tiles"),
    SETTINGS("Glass")
}

@Composable
fun LiquidGlassRoot(
    requestedTabKey: String? = null,
    onRequestedTabConsumed: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    val prefsManager = remember { PreferencesManager(context) }
    val controllers = remember { SystemControllers(context) }

    val prefs by prefsManager.preferencesFlow.collectAsState(initial = LiquidGlassPreferences())
    val notifications by NotificationRepository.notifications.collectAsState()
    val media by MediaSessionHub.mediaState.collectAsState()

    var activeTab by remember { mutableStateOf(RootTab.CONTROL) }
    var snapshot by remember { mutableStateOf(controllers.readSnapshot()) }
    var audit by remember { mutableStateOf(SystemAudit.runAudit(context)) }
    var blurredPhoto by remember { mutableStateOf<Bitmap?>(null) }
    var previewPhoto by remember { mutableStateOf<Bitmap?>(null) }
    var popupControl by remember { mutableStateOf<ControlId?>(null) }

    LaunchedEffect(requestedTabKey) {
        when (requestedTabKey) {
            OverlayTriggerService.TAB_NOTIFICATIONS -> {
                activeTab = RootTab.NOTIFICATIONS
                onRequestedTabConsumed()
            }
            OverlayTriggerService.TAB_CONTROLS -> {
                activeTab = RootTab.CONTROL
                onRequestedTabConsumed()
            }
        }
    }

    LaunchedEffect(
        prefs.overlayEnabled,
        prefs.overlayShowHints,
        prefs.overlayHandleWidthDp,
        prefs.overlayHandleHeightDp,
        prefs.overlayTopOffsetDp,
        audit.hasOverlayPermission
    ) {
        if (prefs.overlayEnabled && audit.hasOverlayPermission) {
            OverlayTriggerService.startOrUpdate(
                context,
                prefs.overlayShowHints,
                prefs.overlayHandleWidthDp,
                prefs.overlayHandleHeightDp,
                prefs.overlayTopOffsetDp
            )
        } else {
            OverlayTriggerService.stop(context)
        }
    }

    LaunchedEffect(prefs.customPhotoPath) {
        previewPhoto = BackgroundPhotoManager.loadPreviewBitmap(prefs.customPhotoPath)
    }

    LaunchedEffect(prefs.customPhotoPath, (prefs.customPhotoBlurRadius / 4f).toInt()) {
        blurredPhoto = BackgroundPhotoManager.loadBlurredBitmap(
            prefs.customPhotoPath,
            prefs.customPhotoBlurRadius.toInt()
        )
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                snapshot = controllers.readSnapshot()
                audit = SystemAudit.runAudit(context)
                MediaSessionHub.refresh(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(2500)
            snapshot = controllers.readSnapshot()
            MediaSessionHub.refresh(context)
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val savedPath = BackgroundPhotoManager.importPhoto(context, uri)
                if (savedPath != null) {
                    prefsManager.setCustomPhotoPath(savedPath)
                }
            }
        }
    }

    val tokens = buildGlassTokens(prefs)
    val liveBlurDp = (prefs.customPhotoBlurRadius / 64f) * 18f

    CompositionLocalProvider(LocalGlassTokens provides tokens) {
        Box(modifier = Modifier.fillMaxSize()) {
            GlassBackdropLayer(blurredPhoto = blurredPhoto, liveBlurDp = liveBlurDp)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Liquid Glass",
                            color = tokens.primaryText,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${audit.manufacturer} ${audit.model} • Android ${audit.androidRelease}",
                            color = tokens.secondaryText,
                            fontSize = 11.sp
                        )
                    }
                    if (notifications.isNotEmpty() && activeTab != RootTab.NOTIFICATIONS) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(tokens.accent.copy(alpha = 0.88f))
                                .clickable { activeTab = RootTab.NOTIFICATIONS }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "${notifications.size} alerts",
                                color = Color(0xFF04101B),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (activeTab) {
                        RootTab.CONTROL -> ControlCenterScreen(
                            prefs = prefs,
                            snapshot = snapshot,
                            media = media,
                            onTriggerControl = { id ->
                                controllers.triggerControl(id)
                                snapshot = controllers.readSnapshot()
                            },
                            onLongPressControl = { id ->
                                popupControl = id
                            },
                            onBrightnessChange = { pct ->
                                controllers.setBrightnessPercent(pct)
                                snapshot = controllers.readSnapshot()
                            },
                            onVolumeChange = { stream, pct ->
                                controllers.setStreamPercent(stream, pct)
                                snapshot = controllers.readSnapshot()
                            },
                            onMediaPlayPause = { MediaSessionHub.togglePlayPause(context) },
                            onMediaPrev = { MediaSessionHub.skipPrevious(context) },
                            onMediaNext = { MediaSessionHub.skipNext(context) },
                            onMediaSeek = { pos -> MediaSessionHub.seekTo(context, pos) },
                            onMediaOpen = { MediaSessionHub.openActiveApp(context) }
                        )
                        RootTab.NOTIFICATIONS -> NotificationCenterScreen(
                            hasAccess = audit.hasNotificationAccess,
                            notifications = notifications,
                            onRequestAccess = { controllers.openNotificationListenerSettings() }
                        )
                        RootTab.TILES -> TileEditorScreen(
                            prefs = prefs,
                            onToggleFavorite = { tileName ->
                                scope.launch {
                                    val current = prefs.favoriteTileIds.toMutableList()
                                    if (current.contains(tileName)) current.remove(tileName)
                                    else current.add(tileName)
                                    prefsManager.setFavoriteTiles(current)
                                }
                            },
                            onResetLayout = {
                                scope.launch { prefsManager.resetTileLayout() }
                            }
                        )
                        RootTab.SETTINGS -> SettingsAndAuditScreen(
                            prefs = prefs,
                            previewPhoto = previewPhoto,
                            audit = audit,
                            onPickPhoto = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            onClearPhoto = {
                                scope.launch {
                                    BackgroundPhotoManager.clearPhoto(context)
                                    prefsManager.setCustomPhotoPath(null)
                                }
                            },
                            onBlurChange = { scope.launch { prefsManager.setBlurRadius(it) } },
                            onOpacityChange = { scope.launch { prefsManager.setGlassOpacity(it) } },
                            onBrightnessChange = { scope.launch { prefsManager.setGlassBrightness(it) } },
                            onAccentChange = { scope.launch { prefsManager.setAccentPreset(it) } },
                            onThemeModeChange = { scope.launch { prefsManager.setThemeMode(it) } },
                            onAnimationIntensityChange = { scope.launch { prefsManager.setAnimationIntensity(it) } },
                            onSmartSuggestionsChange = { scope.launch { prefsManager.setSmartSuggestions(it) } },
                            onOverlayEnabledChange = { scope.launch { prefsManager.setOverlayEnabled(it) } },
                            onOverlayShowHintsChange = { scope.launch { prefsManager.setOverlayShowHints(it) } },
                            onOverlayWidthChange = { scope.launch { prefsManager.setOverlayHandleWidth(it) } },
                            onOverlayHeightChange = { scope.launch { prefsManager.setOverlayHandleHeight(it) } },
                            onOverlayTopOffsetChange = { scope.launch { prefsManager.setOverlayTopOffset(it) } },
                            onOpenNotifAccess = { controllers.openNotificationListenerSettings() },
                            onOpenWriteSettings = { controllers.openWriteSettingsPermission() },
                            onOpenDndAccess = { controllers.openDndPermission() },
                            onOpenOverlay = { controllers.openOverlayPermission() }
                        )
                    }
                }

                // Bottom Liquid Glass pill navigation bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .clip(CircleShape)
                        .background(tokens.glassElevatedFill)
                        .border(1.dp, tokens.glassBorderTop.copy(alpha = 0.55f), CircleShape)
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    RootTab.entries.forEach { tab ->
                        val selected = tab == activeTab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(if (selected) tokens.accent.copy(alpha = 0.90f) else Color.Transparent)
                                .clickable { activeTab = tab }
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tab.label,
                                color = if (selected) Color(0xFF04101B) else tokens.primaryText,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // Floating Liquid Glass Quick Popup on Tile Long-Press
            popupControl?.let { ctrl ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.45f))
                        .clickable { popupControl = null },
                    contentAlignment = Alignment.Center
                ) {
                    GlassCard(
                        cornerRadius = 28.dp,
                        elevated = true,
                        contentPadding = 20.dp,
                        modifier = Modifier
                            .fillMaxWidth(0.84f)
                            .clickable(enabled = false) { }
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(tokens.accent.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = iconForControl(ctrl),
                                    contentDescription = ctrl.title,
                                    tint = tokens.accent,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Text(
                                text = ctrl.title,
                                color = tokens.primaryText,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${ctrl.category.label} • ${ctrl.tier.badge}",
                                color = tokens.secondaryText,
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(tokens.accent.copy(alpha = 0.90f))
                                        .clickable {
                                            controllers.triggerControl(ctrl)
                                            snapshot = controllers.readSnapshot()
                                            popupControl = null
                                        }
                                        .padding(vertical = 11.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Open Panel / Toggle",
                                        color = Color(0xFF04101B),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(tokens.inactiveTileFill)
                                        .clickable { popupControl = null }
                                        .padding(horizontal = 14.dp, vertical = 11.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Close",
                                        color = tokens.primaryText,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
