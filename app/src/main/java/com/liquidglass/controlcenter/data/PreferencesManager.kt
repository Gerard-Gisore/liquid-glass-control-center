package com.liquidglass.controlcenter.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "liquid_glass_prefs")

class PreferencesManager(private val context: Context) {

    private object Keys {
        val CUSTOM_PHOTO_PATH = stringPreferencesKey("custom_photo_path")
        val PHOTO_BLUR_RADIUS = floatPreferencesKey("photo_blur_radius")
        val GLASS_OPACITY = floatPreferencesKey("glass_opacity")
        val GLASS_BRIGHTNESS = floatPreferencesKey("glass_brightness")
        val ACCENT_PRESET = stringPreferencesKey("accent_preset")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ANIMATION_INTENSITY = floatPreferencesKey("animation_intensity")
        val SMART_SUGGESTIONS = booleanPreferencesKey("smart_suggestions")
        val FAVORITE_TILES = stringPreferencesKey("favorite_tiles_csv")
        val HIDDEN_TILES = stringSetPreferencesKey("hidden_tiles")
        val OVERLAY_ENABLED = booleanPreferencesKey("overlay_enabled")
        val OVERLAY_SHOW_HINTS = booleanPreferencesKey("overlay_show_hints")
        val OVERLAY_HANDLE_WIDTH = floatPreferencesKey("overlay_handle_width")
        val OVERLAY_HANDLE_HEIGHT = floatPreferencesKey("overlay_handle_height")
        val OVERLAY_TOP_OFFSET = floatPreferencesKey("overlay_top_offset")
    }

    val preferencesFlow: Flow<LiquidGlassPreferences> = context.dataStore.data.map { prefs ->
        val defaultFavs = LiquidGlassPreferences().favoriteTileIds
        val savedCsv = prefs[Keys.FAVORITE_TILES]
        val favList = if (savedCsv.isNullOrBlank()) {
            defaultFavs
        } else {
            savedCsv.split(",").filter { it.isNotBlank() }
        }
        val accentName = prefs[Keys.ACCENT_PRESET]
        val accent = GlassAccentPreset.entries.firstOrNull { it.name == accentName }
            ?: GlassAccentPreset.ICE_BLUE
        val themeName = prefs[Keys.THEME_MODE]
        val theme = ThemeMode.entries.firstOrNull { it.name == themeName }
            ?: ThemeMode.DARK

        LiquidGlassPreferences(
            customPhotoPath = prefs[Keys.CUSTOM_PHOTO_PATH]?.takeIf { it.isNotBlank() },
            customPhotoBlurRadius = prefs[Keys.PHOTO_BLUR_RADIUS] ?: 28f,
            glassOpacity = prefs[Keys.GLASS_OPACITY] ?: 0.22f,
            glassBrightness = prefs[Keys.GLASS_BRIGHTNESS] ?: 0.14f,
            accentPreset = accent,
            themeMode = theme,
            animationIntensity = prefs[Keys.ANIMATION_INTENSITY] ?: 1.0f,
            smartSuggestionsEnabled = prefs[Keys.SMART_SUGGESTIONS] ?: true,
            favoriteTileIds = favList,
            hiddenTileIds = prefs[Keys.HIDDEN_TILES] ?: emptySet(),
            overlayEnabled = prefs[Keys.OVERLAY_ENABLED] ?: false,
            overlayShowHints = prefs[Keys.OVERLAY_SHOW_HINTS] ?: true,
            overlayHandleWidthDp = (prefs[Keys.OVERLAY_HANDLE_WIDTH] ?: 110f).toInt(),
            overlayHandleHeightDp = (prefs[Keys.OVERLAY_HANDLE_HEIGHT] ?: 28f).toInt(),
            overlayTopOffsetDp = (prefs[Keys.OVERLAY_TOP_OFFSET] ?: 34f).toInt()
        )
    }

    suspend fun setCustomPhotoPath(path: String?) {
        context.dataStore.edit {
            if (path == null) it.remove(Keys.CUSTOM_PHOTO_PATH)
            else it[Keys.CUSTOM_PHOTO_PATH] = path
        }
    }

    suspend fun setBlurRadius(radius: Float) {
        context.dataStore.edit { it[Keys.PHOTO_BLUR_RADIUS] = radius.coerceIn(0f, 64f) }
    }

    suspend fun setGlassOpacity(opacity: Float) {
        context.dataStore.edit { it[Keys.GLASS_OPACITY] = opacity.coerceIn(0.08f, 0.55f) }
    }

    suspend fun setGlassBrightness(brightness: Float) {
        context.dataStore.edit { it[Keys.GLASS_BRIGHTNESS] = brightness.coerceIn(0.02f, 0.40f) }
    }

    suspend fun setAccentPreset(preset: GlassAccentPreset) {
        context.dataStore.edit { it[Keys.ACCENT_PRESET] = preset.name }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setAnimationIntensity(intensity: Float) {
        context.dataStore.edit { it[Keys.ANIMATION_INTENSITY] = intensity.coerceIn(0f, 1.5f) }
    }

    suspend fun setSmartSuggestions(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SMART_SUGGESTIONS] = enabled }
    }

    suspend fun setFavoriteTiles(ids: List<String>) {
        context.dataStore.edit { it[Keys.FAVORITE_TILES] = ids.joinToString(",") }
    }

    suspend fun setOverlayEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.OVERLAY_ENABLED] = enabled }
    }

    suspend fun setOverlayShowHints(show: Boolean) {
        context.dataStore.edit { it[Keys.OVERLAY_SHOW_HINTS] = show }
    }

    suspend fun setOverlayHandleWidth(dp: Int) {
        context.dataStore.edit { it[Keys.OVERLAY_HANDLE_WIDTH] = dp.coerceIn(60, 180).toFloat() }
    }

    suspend fun setOverlayHandleHeight(dp: Int) {
        context.dataStore.edit { it[Keys.OVERLAY_HANDLE_HEIGHT] = dp.coerceIn(14, 48).toFloat() }
    }

    suspend fun setOverlayTopOffset(dp: Int) {
        context.dataStore.edit { it[Keys.OVERLAY_TOP_OFFSET] = dp.coerceIn(0, 96).toFloat() }
    }

    suspend fun resetTileLayout() {
        context.dataStore.edit {
            it.remove(Keys.FAVORITE_TILES)
            it.remove(Keys.HIDDEN_TILES)
        }
    }
}
