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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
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
import com.liquidglass.controlcenter.data.LiquidGlassPreferences
import com.liquidglass.controlcenter.data.PreferencesManager
import com.liquidglass.controlcenter.system.MediaSessionHub
import com.liquidglass.controlcenter.system.NotificationRepository
import com.liquidglass.controlcenter.system.SystemAudit
import com.liquidglass.controlcenter.system.SystemControllers
import com.liquidglass.controlcenter.ui.components.GlassBackdropLayer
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
fun LiquidGlassRoot() {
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

    // Recompute blurred custom photo backdrop whenever photo path or blur radius changes
    LaunchedEffect(prefs.customPhotoPath, prefs.customPhotoBlurRadius.toInt()) {
        blurredPhoto = BackgroundPhotoManager.loadBlurredBitmap(
            prefs.customPhotoPath,
            prefs.customPhotoBlurRadius.toInt()
        )
    }

    // Refresh system state on resume and gently every 4 seconds while visible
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
            delay(4000)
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

    CompositionLocalProvider(LocalGlassTokens provides tokens) {
        Box(modifier = Modifier.fillMaxSize()) {
            GlassBackdropLayer(blurredPhoto = blurredPhoto)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                // Header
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
                                .background(tokens.accent.copy(alpha = 0.85f))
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

                // Active screen content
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
        }
    }
}
