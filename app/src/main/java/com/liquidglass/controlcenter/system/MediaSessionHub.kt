package com.liquidglass.controlcenter.system

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.net.Uri
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ActiveMediaInfo(
    val packageName: String,
    val appName: String,
    val title: String,
    val artist: String,
    val album: String,
    val isPlaying: Boolean,
    val positionMs: Long,
    val durationMs: Long,
    val artwork: Bitmap?
)

object MediaSessionHub {
    private val _mediaState = MutableStateFlow<ActiveMediaInfo?>(null)
    val mediaState: StateFlow<ActiveMediaInfo?> = _mediaState.asStateFlow()

    @Volatile
    private var activeController: MediaController? = null

    fun refresh(context: Context) {
        try {
            val msm = context.getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager
            val component = ComponentName(context, LiquidNotificationListener::class.java)
            val controllers = msm.getActiveSessions(component)
            if (controllers.isEmpty()) {
                activeController = null
                _mediaState.value = null
                return
            }

            val chosen = controllers.firstOrNull {
                it.playbackState?.state == PlaybackState.STATE_PLAYING
            } ?: controllers.firstOrNull {
                it.packageName == ThirdPartyIntegrations.PKG_POWERAMP
            } ?: controllers.first()

            activeController = chosen
            val meta = chosen.metadata
            val pb = chosen.playbackState
            val pm = context.packageManager
            val appName = try {
                pm.getApplicationLabel(pm.getApplicationInfo(chosen.packageName, 0)).toString()
            } catch (_: Throwable) {
                chosen.packageName
            }

            val art = resolveArtwork(context, chosen.packageName, meta)

            _mediaState.value = ActiveMediaInfo(
                packageName = chosen.packageName,
                appName = appName,
                title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE) ?: "Ready to play",
                artist = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST)
                    ?: meta?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
                    ?: appName,
                album = meta?.getString(MediaMetadata.METADATA_KEY_ALBUM).orEmpty(),
                isPlaying = pb?.state == PlaybackState.STATE_PLAYING,
                positionMs = pb?.position ?: 0L,
                durationMs = meta?.getLong(MediaMetadata.METADATA_KEY_DURATION) ?: 0L,
                artwork = art
            )
        } catch (_: SecurityException) {
            activeController = null
            _mediaState.value = null
        } catch (_: Throwable) {
            // keep safe
        }
    }

    /** Multi-source poster artwork resolver for Poweramp, Visha Player, Spotify, YT Music */
    private fun resolveArtwork(context: Context, packageName: String, meta: MediaMetadata?): Bitmap? {
        if (meta != null) {
            meta.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)?.let { return it }
            meta.getBitmap(MediaMetadata.METADATA_KEY_ART)?.let { return it }
            meta.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON)?.let { return it }

            val uriKeys = listOf(
                MediaMetadata.METADATA_KEY_ALBUM_ART_URI,
                MediaMetadata.METADATA_KEY_ART_URI,
                MediaMetadata.METADATA_KEY_DISPLAY_ICON_URI
            )
            for (k in uriKeys) {
                val uriStr = meta.getString(k)
                if (!uriStr.isNullOrBlank()) {
                    loadBitmapFromUri(context, uriStr)?.let { return it }
                }
            }
        }
        // Fallback: grab the poster/largeIcon straight from the player's media notification!
        return NotificationRepository.findMediaArtworkForPackage(packageName)
    }

    private fun loadBitmapFromUri(context: Context, uriStr: String): Bitmap? {
        return try {
            val uri = Uri.parse(uriStr)
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            }
        } catch (_: Throwable) {
            null
        }
    }

    fun togglePlayPause(context: Context) {
        val ctrl = activeController ?: return
        val state = ctrl.playbackState?.state
        if (state == PlaybackState.STATE_PLAYING) ctrl.transportControls.pause()
        else ctrl.transportControls.play()
        refresh(context)
    }

    fun skipNext(context: Context) {
        activeController?.transportControls?.skipToNext()
        refresh(context)
    }

    fun skipPrevious(context: Context) {
        activeController?.transportControls?.skipToPrevious()
        refresh(context)
    }

    fun seekTo(context: Context, positionMs: Long) {
        activeController?.transportControls?.seekTo(positionMs)
        refresh(context)
    }

    fun openActiveApp(context: Context) {
        val pkg = activeController?.packageName ?: ThirdPartyIntegrations.PKG_POWERAMP
        ThirdPartyIntegrations.launchPackage(context, pkg)
    }
}
