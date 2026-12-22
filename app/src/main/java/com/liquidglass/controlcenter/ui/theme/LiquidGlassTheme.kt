package com.liquidglass.controlcenter.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.liquidglass.controlcenter.data.LiquidGlassPreferences
import com.liquidglass.controlcenter.data.ThemeMode

@Immutable
data class GlassTokens(
    val isDark: Boolean,
    val accent: Color,
    val surfaceAlpha: Float,
    val brightnessBoost: Float,
    val primaryText: Color,
    val secondaryText: Color,
    val glassFill: Color,
    val glassElevatedFill: Color,
    val glassBorderTop: Color,
    val glassBorderBottom: Color,
    val inactiveTileFill: Color,
    val backdropScrim: Color,
    val animationIntensity: Float
)

val LocalGlassTokens = staticCompositionLocalOf {
    GlassTokens(
        isDark = true,
        accent = Color(0xFF38BDF8),
        surfaceAlpha = 0.20f,
        brightnessBoost = 0.14f,
        primaryText = Color.White,
        secondaryText = Color(0xCCFFFFFF),
        glassFill = Color.White.copy(alpha = 0.18f),
        glassElevatedFill = Color.White.copy(alpha = 0.26f),
        glassBorderTop = Color.White.copy(alpha = 0.42f),
        glassBorderBottom = Color.White.copy(alpha = 0.10f),
        inactiveTileFill = Color.Black.copy(alpha = 0.22f),
        backdropScrim = Color.Black.copy(alpha = 0.34f),
        animationIntensity = 1f
    )
}

@Composable
fun buildGlassTokens(prefs: LiquidGlassPreferences): GlassTokens {
    val isDark = prefs.themeMode == ThemeMode.DARK
    val accent = Color(prefs.accentPreset.hex)
    val baseFill = if (isDark) {
        Color.White.copy(alpha = (prefs.glassOpacity * 0.72f + prefs.glassBrightness * 0.35f).coerceIn(0.08f, 0.48f))
    } else {
        Color.White.copy(alpha = (0.42f + prefs.glassOpacity * 0.5f).coerceIn(0.35f, 0.78f))
    }
    val elevatedFill = if (isDark) {
        Color.White.copy(alpha = (prefs.glassOpacity * 0.95f + prefs.glassBrightness * 0.45f).coerceIn(0.14f, 0.58f))
    } else {
        Color.White.copy(alpha = (0.58f + prefs.glassOpacity * 0.45f).coerceIn(0.50f, 0.88f))
    }

    return GlassTokens(
        isDark = isDark,
        accent = accent,
        surfaceAlpha = prefs.glassOpacity,
        brightnessBoost = prefs.glassBrightness,
        primaryText = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A),
        secondaryText = if (isDark) Color(0xCCE2E8F0) else Color(0xCC334155),
        glassFill = baseFill,
        glassElevatedFill = elevatedFill,
        glassBorderTop = if (isDark) Color.White.copy(alpha = 0.46f) else Color.White.copy(alpha = 0.85f),
        glassBorderBottom = if (isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.12f),
        inactiveTileFill = if (isDark) Color(0xFF0B1220).copy(alpha = 0.34f) else Color.White.copy(alpha = 0.38f),
        backdropScrim = if (isDark) Color(0xFF020617).copy(alpha = 0.34f) else Color(0xFFF8FAFC).copy(alpha = 0.24f),
        animationIntensity = prefs.animationIntensity
    )
}
