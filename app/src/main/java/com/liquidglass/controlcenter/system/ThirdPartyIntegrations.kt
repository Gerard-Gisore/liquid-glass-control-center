package com.liquidglass.controlcenter.system

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri

object ThirdPartyIntegrations {
    const val PKG_PROTON_VPN = "ch.protonvpn.android"
    const val PKG_POWERAMP = "com.maxmpz.audioplayer"
    const val PKG_SPOTIFY = "com.spotify.music"
    const val PKG_YT_MUSIC = "com.google.android.apps.youtube.music"
    const val PKG_TELEGRAM = "org.telegram.messenger"
    const val PKG_WHATSAPP = "com.whatsapp"
    const val PKG_GOOGLE_SEARCH = "com.google.android.googlequicksearchbox"
    const val PKG_TRANSLATE = "com.google.android.apps.translate"
    const val PKG_WALLET = "com.google.android.apps.walletnfcrel"
    const val PKG_HOME = "com.google.android.apps.chromecast.app"
    const val PKG_MAPS = "com.google.android.apps.maps"
    const val PKG_CALENDAR = "com.google.android.calendar"
    const val PKG_PHOTOS = "com.google.android.apps.photos"
    const val PKG_DRIVE = "com.google.android.apps.docs"
    const val PKG_LENS = "com.google.ar.lens"
    const val PKG_KEEP = "com.google.android.keep"
    const val PKG_SMART_PANEL = "com.transsion.smartpanel"

    fun isInstalled(context: Context, packageName: String): Boolean {
        return try {
            context.packageManager.getPackageInfo(packageName, 0)
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }
    }

    fun launchPackage(context: Context, packageName: String): Boolean {
        return try {
            val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        } catch (_: Throwable) {
            false
        }
    }

    fun launchOrFallback(context: Context, packageName: String, fallbackSettingsAction: String) {
        if (!launchPackage(context, packageName)) {
            try {
                context.startActivity(
                    Intent(fallbackSettingsAction).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            } catch (_: Throwable) {
                // ignore
            }
        }
    }

    fun launchGoogleMusicSearch(context: Context) {
        val candidates = listOf(
            Intent("com.google.android.googlequicksearchbox.MUSIC_SEARCH"),
            Intent("android.intent.action.VOICE_COMMAND"),
            Intent("com.google.android.music.ACTION_SEARCH_SOUND")
        )
        for (i in candidates) {
            try {
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(i)
                return
            } catch (_: Throwable) {
                // try next
            }
        }
        launchPackage(context, PKG_GOOGLE_SEARCH)
    }

    fun launchQrScanner(context: Context) {
        if (launchPackage(context, PKG_LENS)) return
        try {
            val lensUri = Intent(Intent.ACTION_VIEW, Uri.parse("googleapp://lens")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(lensUri)
            return
        } catch (_: Throwable) {
            // fallback
        }
        try {
            context.startActivity(
                Intent("android.media.action.STILL_IMAGE_CAMERA")
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } catch (_: Throwable) {
            launchPackage(context, PKG_GOOGLE_SEARCH)
        }
    }

    fun launchTranslator(context: Context) {
        if (launchPackage(context, PKG_TRANSLATE)) return
        try {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse("https://translate.google.com"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } catch (_: Throwable) {
            // ignore
        }
    }
}
