package com.liquidglass.controlcenter.ui.components

import android.graphics.Bitmap
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.liquidglass.controlcenter.system.ActiveMediaInfo
import com.liquidglass.controlcenter.ui.theme.LocalGlassTokens

@Composable
fun GlassBackdropLayer(
    blurredPhoto: Bitmap?,
    liveBlurDp: Float = 0f,
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current
    Box(modifier = modifier.fillMaxSize()) {
        if (blurredPhoto != null) {
            val imgMod = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && liveBlurDp > 0.5f) {
                Modifier.fillMaxSize().blur(liveBlurDp.dp)
            } else {
                Modifier.fillMaxSize()
            }
            Image(
                bitmap = blurredPhoto.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = imgMod
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                tokens.backdropScrim.copy(alpha = tokens.backdropScrim.alpha * 1.15f),
                                tokens.backdropScrim.copy(alpha = tokens.backdropScrim.alpha * 0.72f),
                                tokens.backdropScrim.copy(alpha = tokens.backdropScrim.alpha * 1.25f)
                            )
                        )
                    )
            )
        } else {
            val colors = if (tokens.isDark) {
                listOf(Color(0xFF07111F), Color(0xFF0F2744), Color(0xFF172554), Color(0xFF090D16))
            } else {
                listOf(Color(0xFFDCEBFF), Color(0xFFEAF3FF), Color(0xFFCDE4FF), Color(0xFFEFF6FF))
            }
            Box(modifier = Modifier.fillMaxSize().background(Brush.linearGradient(colors)))
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                tokens.accent.copy(alpha = if (tokens.isDark) 0.28f else 0.22f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 26.dp,
    elevated: Boolean = false,
    contentPadding: Dp = 14.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val tokens = LocalGlassTokens.current
    val shape = RoundedCornerShape(cornerRadius)
    val baseFill = if (elevated) tokens.glassElevatedFill else tokens.glassFill

    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        baseFill.copy(alpha = (baseFill.alpha + 0.06f).coerceAtMost(0.92f)),
                        baseFill
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(tokens.glassBorderTop, tokens.glassBorderBottom)
                ),
                shape = shape
            )
            .padding(contentPadding),
        content = content
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GlassTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    active: Boolean,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    badge: String? = null
) {
    val tokens = LocalGlassTokens.current
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && tokens.animationIntensity > 0f) 0.95f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 480f),
        label = "tileScale"
    )
    val bgColor by animateColorAsState(
        targetValue = if (active) tokens.accent.copy(alpha = 0.88f) else tokens.inactiveTileFill,
        label = "tileBg"
    )
    val iconTint by animateColorAsState(
        targetValue = if (active) Color(0xFF04101B) else tokens.primaryText,
        label = "tileIcon"
    )
    val shape = RoundedCornerShape(22.dp)

    Box(
        modifier = modifier
            .scale(scale)
            .clip(shape)
            .background(bgColor)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        if (active) Color.White.copy(alpha = 0.65f) else tokens.glassBorderTop.copy(alpha = 0.65f),
                        tokens.glassBorderBottom
                    )
                ),
                shape = shape
            )
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = {
                    if (onLongClick != null) {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onLongClick()
                    }
                }
            )
            .padding(horizontal = 10.dp, vertical = 11.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(
                        if (active) Color.White.copy(alpha = 0.28f)
                        else Color.White.copy(alpha = if (tokens.isDark) 0.14f else 0.45f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(19.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = if (active) Color(0xFF04101B) else tokens.primaryText,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = badge ?: subtitle,
                    color = if (active) Color(0xCC04101B) else tokens.secondaryText,
                    fontSize = 10.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun GlassSlider(
    label: String,
    valuePercent: Int,
    icon: ImageVector,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current
    GlassCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        contentPadding = 12.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tokens.accent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = label,
                    color = tokens.primaryText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "$valuePercent%",
                    color = tokens.secondaryText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Slider(
                value = valuePercent.toFloat(),
                onValueChange = { onValueChange(it.toInt()) },
                valueRange = 0f..100f,
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = tokens.accent,
                    inactiveTrackColor = tokens.primaryText.copy(alpha = 0.20f)
                ),
                modifier = Modifier.height(28.dp)
            )
        }
    }
}

@Composable
fun GlassBatteryIndicator(
    percent: Int,
    isCharging: Boolean,
    tempC: Float,
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(CircleShape)
            .background(tokens.glassFill)
            .border(1.dp, tokens.glassBorderTop.copy(alpha = 0.45f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Icon(
            imageVector = if (isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
            contentDescription = "Battery",
            tint = if (isCharging) Color(0xFF34D399) else tokens.primaryText,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "$percent% • ${"%.1f".format(tempC)}°C",
            color = tokens.primaryText,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun GlassStatusIndicator(
    label: String,
    active: Boolean,
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(CircleShape)
            .background(if (active) tokens.accent.copy(alpha = 0.25f) else tokens.glassFill)
            .border(
                1.dp,
                if (active) tokens.accent.copy(alpha = 0.7f) else tokens.glassBorderTop.copy(alpha = 0.35f),
                CircleShape
            )
            .padding(horizontal = 9.dp, vertical = 5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(if (active) Color(0xFF34D399) else tokens.secondaryText.copy(alpha = 0.5f))
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            color = tokens.primaryText,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun GlassMediaPlayer(
    media: ActiveMediaInfo?,
    onPlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Long) -> Unit,
    onOpenApp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current
    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onOpenApp() },
        cornerRadius = 26.dp,
        elevated = true,
        contentPadding = 14.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(tokens.accent.copy(alpha = 0.22f))
                        .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (media?.artwork != null) {
                        Image(
                            bitmap = media.artwork.asImageBitmap(),
                            contentDescription = "Album artwork",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Album,
                            contentDescription = "No artwork",
                            tint = tokens.primaryText,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = media?.title ?: "No active media session",
                        color = tokens.primaryText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (media != null) "${media.artist} • ${media.appName}"
                        else "Tap to open Poweramp or start playback",
                        color = tokens.secondaryText,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (media != null && media.durationMs > 0L) {
                Spacer(modifier = Modifier.height(6.dp))
                val progress = (media.positionMs.toFloat() / media.durationMs.toFloat()).coerceIn(0f, 1f)
                Slider(
                    value = progress,
                    onValueChange = { frac -> onSeek((frac * media.durationMs).toLong()) },
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = tokens.accent,
                        inactiveTrackColor = tokens.primaryText.copy(alpha = 0.22f)
                    ),
                    modifier = Modifier.height(22.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(formatMs(media.positionMs), color = tokens.secondaryText, fontSize = 10.sp)
                    Text(formatMs(media.durationMs), color = tokens.secondaryText, fontSize = 10.sp)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(onClick = onPrevious, enabled = media != null) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = "Previous",
                        tint = if (media != null) tokens.primaryText else tokens.secondaryText.copy(alpha = 0.4f)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(tokens.accent.copy(alpha = if (media != null) 0.92f else 0.35f))
                        .clickable { if (media != null) onPlayPause() else onOpenApp() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (media?.isPlaying == true) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = "Play/Pause",
                        tint = Color(0xFF04101B)
                    )
                }
                IconButton(onClick = onNext, enabled = media != null) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Next",
                        tint = if (media != null) tokens.primaryText else tokens.secondaryText.copy(alpha = 0.4f)
                    )
                }
            }
        }
    }
}

private fun formatMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val m = totalSec / 60L
    val s = totalSec % 60L
    return "%d:%02d".format(m, s)
}

@Composable
fun GlassPermissionCard(
    title: String,
    reason: String,
    granted: Boolean,
    onGrantClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current
    GlassCard(modifier = modifier.fillMaxWidth(), cornerRadius = 20.dp, contentPadding = 12.dp) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = tokens.primaryText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = reason,
                    color = tokens.secondaryText,
                    fontSize = 11.sp
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (granted) Color(0xFF10B981).copy(alpha = 0.25f) else tokens.accent.copy(alpha = 0.88f))
                    .clickable(enabled = !granted) { onGrantClick() }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = if (granted) "Granted" else "Enable",
                    color = if (granted) Color(0xFF6EE7B7) else Color(0xFF04101B),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
