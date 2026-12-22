package com.liquidglass.controlcenter.system

import android.app.ActivityOptions
import android.app.Notification
import android.app.PendingIntent
import android.app.RemoteInput
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.Bundle
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.liquidglass.controlcenter.data.NotificationGroupCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class NotificationActionItem(
    val index: Int,
    val label: String,
    val hasRemoteInput: Boolean,
    val remoteInputPlaceholder: String? = null
)

data class LiveNotificationItem(
    val key: String,
    val packageName: String,
    val appName: String,
    val title: String,
    val text: String,
    val timestamp: Long,
    val clearable: Boolean,
    val ongoing: Boolean,
    val groupCategory: NotificationGroupCategory,
    val actions: List<NotificationActionItem>,
    val appIcon: Bitmap? = null,
    val largeIcon: Bitmap? = null,
    val bigPicture: Bitmap? = null
)

object NotificationRepository {
    private val _notifications = MutableStateFlow<List<LiveNotificationItem>>(emptyList())
    val notifications: StateFlow<List<LiveNotificationItem>> = _notifications.asStateFlow()

    @Volatile
    var listenerRef: LiquidNotificationListener? = null

    fun update(items: List<LiveNotificationItem>) {
        _notifications.value = items
    }

    fun openNotification(context: Context, key: String, fallbackPackage: String) {
        val opened = listenerRef?.openContentIntentSafe(key) == true
        if (!opened) {
            ThirdPartyIntegrations.launchPackage(context, fallbackPackage)
        }
    }

    fun dismiss(key: String) {
        listenerRef?.cancelNotificationSafe(key)
    }

    fun dismissCategory(category: NotificationGroupCategory) {
        val keys = _notifications.value
            .filter { it.groupCategory == category && it.clearable }
            .map { it.key }
        keys.forEach { listenerRef?.cancelNotificationSafe(it) }
    }

    fun triggerAction(key: String, actionIndex: Int): Boolean {
        return listenerRef?.triggerActionSafe(key, actionIndex) == true
    }

    fun sendQuickReply(context: Context, key: String, actionIndex: Int, replyText: String): Boolean {
        return listenerRef?.sendQuickReplySafe(context, key, actionIndex, replyText) == true
    }

    /** Fallback artwork lookup for media players (e.g., Visha Player, Poweramp) */
    fun findMediaArtworkForPackage(packageName: String): Bitmap? {
        return _notifications.value
            .firstOrNull { it.packageName == packageName && (it.bigPicture != null || it.largeIcon != null) }
            ?.let { it.bigPicture ?: it.largeIcon }
            ?: _notifications.value
                .firstOrNull { it.groupCategory == NotificationGroupCategory.MEDIA && (it.bigPicture != null || it.largeIcon != null) }
                ?.let { it.bigPicture ?: it.largeIcon }
    }
}

class LiquidNotificationListener : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        NotificationRepository.listenerRef = this
        publishCurrent()
        MediaSessionHub.refresh(this)
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        NotificationRepository.listenerRef = null
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        publishCurrent()
        MediaSessionHub.refresh(this)
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        publishCurrent()
        MediaSessionHub.refresh(this)
    }

    fun openContentIntentSafe(key: String): Boolean {
        val sbn = activeNotifications?.firstOrNull { it.key == key } ?: return false
        val pi = sbn.notification.contentIntent ?: return false
        return sendPendingIntent(pi)
    }

    fun cancelNotificationSafe(key: String) {
        try {
            cancelNotification(key)
        } catch (_: Throwable) {
            // ignore
        }
    }

    fun triggerActionSafe(key: String, actionIndex: Int): Boolean {
        val sbn = activeNotifications?.firstOrNull { it.key == key } ?: return false
        val actions = sbn.notification.actions ?: return false
        if (actionIndex !in actions.indices) return false
        val pi = actions[actionIndex].actionIntent ?: return false
        return sendPendingIntent(pi)
    }

    fun sendQuickReplySafe(context: Context, key: String, actionIndex: Int, replyText: String): Boolean {
        return try {
            val sbn = activeNotifications?.firstOrNull { it.key == key } ?: return false
            val action = sbn.notification.actions?.getOrNull(actionIndex) ?: return false
            val remoteInputs = action.remoteInputs ?: return false
            val fillInIntent = Intent()
            val bundle = Bundle()
            for (ri in remoteInputs) {
                bundle.putCharSequence(ri.resultKey, replyText)
            }
            RemoteInput.addResultsToIntent(remoteInputs, fillInIntent, bundle)
            val pi = action.actionIntent ?: return false
            pi.send(context, 0, fillInIntent)
            true
        } catch (_: Throwable) {
            false
        }
    }

    private fun sendPendingIntent(pi: PendingIntent): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                val opts = ActivityOptions.makeBasic()
                opts.pendingIntentBackgroundActivityStartMode =
                    ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED
                pi.send(this, 0, null, null, null, null, opts.toBundle())
            } else {
                pi.send()
            }
            true
        } catch (_: Throwable) {
            try {
                pi.send()
                true
            } catch (_: Throwable) {
                false
            }
        }
    }

    private fun publishCurrent() {
        val pm = packageManager
        val list = try {
            activeNotifications?.mapNotNull { sbn ->
                val notif = sbn.notification ?: return@mapNotNull null
                val extras = notif.extras ?: return@mapNotNull null
                val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
                val text = (extras.getCharSequence(Notification.EXTRA_BIG_TEXT)
                    ?: extras.getCharSequence(Notification.EXTRA_TEXT))?.toString()?.trim().orEmpty()
                if (title.isEmpty() && text.isEmpty()) return@mapNotNull null

                val appLabel = try {
                    pm.getApplicationLabel(pm.getApplicationInfo(sbn.packageName, 0)).toString()
                } catch (_: Throwable) {
                    sbn.packageName
                }

                val appIcon = try {
                    drawableToBitmap(pm.getApplicationIcon(sbn.packageName), 96)
                } catch (_: Throwable) {
                    null
                }

                val largeIcon = extractLargeIcon(notif, extras)
                val bigPicture = extractBigPicture(extras)

                val cat = classify(sbn.packageName, notif.category)
                val actionItems = notif.actions?.mapIndexedNotNull { idx, act ->
                    val label = act.title?.toString()?.trim().orEmpty()
                    if (label.isEmpty()) return@mapIndexedNotNull null
                    val ris = act.remoteInputs
                    val hasReply = !ris.isNullOrEmpty()
                    val placeholder = ris?.firstOrNull()?.label?.toString()
                    NotificationActionItem(
                        index = idx,
                        label = label,
                        hasRemoteInput = hasReply,
                        remoteInputPlaceholder = placeholder
                    )
                }.orEmpty()

                LiveNotificationItem(
                    key = sbn.key,
                    packageName = sbn.packageName,
                    appName = appLabel,
                    title = title.ifEmpty { appLabel },
                    text = text,
                    timestamp = sbn.postTime,
                    clearable = sbn.isClearable,
                    ongoing = sbn.isOngoing,
                    groupCategory = cat,
                    actions = actionItems,
                    appIcon = appIcon,
                    largeIcon = largeIcon,
                    bigPicture = bigPicture
                )
            }?.sortedByDescending { it.timestamp }.orEmpty()
        } catch (_: Throwable) {
            emptyList()
        }
        NotificationRepository.update(list)
    }

    @Suppress("DEPRECATION")
    private fun extractLargeIcon(notif: Notification, extras: Bundle): Bitmap? {
        return try {
            val icon = notif.getLargeIcon()
            if (icon != null) {
                drawableToBitmap(icon.loadDrawable(this), 160)?.let { return it }
            }
            (extras.getParcelable(Notification.EXTRA_LARGE_ICON_BIG) as? Bitmap)?.let { return it }
            (extras.getParcelable(Notification.EXTRA_LARGE_ICON) as? Bitmap)
        } catch (_: Throwable) {
            null
        }
    }

    @Suppress("DEPRECATION")
    private fun extractBigPicture(extras: Bundle): Bitmap? {
        return try {
            val bmp = extras.getParcelable(Notification.EXTRA_PICTURE) as? Bitmap
            if (bmp != null) return bmp
            val icon = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                extras.getParcelable(Notification.EXTRA_PICTURE_ICON, android.graphics.drawable.Icon::class.java)
            } else null
            icon?.loadDrawable(this)?.let { drawableToBitmap(it, 512) }
        } catch (_: Throwable) {
            null
        }
    }

    private fun drawableToBitmap(drawable: Drawable?, maxPx: Int): Bitmap? {
        if (drawable == null) return null
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            val b = drawable.bitmap
            if (b.width <= maxPx && b.height <= maxPx) return b
            val scale = maxPx.toFloat() / maxOf(b.width, b.height)
            return Bitmap.createScaledBitmap(
                b,
                (b.width * scale).toInt().coerceAtLeast(1),
                (b.height * scale).toInt().coerceAtLeast(1),
                true
            )
        }
        val w = drawable.intrinsicWidth.takeIf { it > 0 }?.coerceAtMost(maxPx) ?: maxPx
        val h = drawable.intrinsicHeight.takeIf { it > 0 }?.coerceAtMost(maxPx) ?: maxPx
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        drawable.setBounds(0, 0, w, h)
        drawable.draw(canvas)
        return bmp
    }

    private fun classify(pkg: String, androidCat: String?): NotificationGroupCategory {
        return when {
            androidCat == Notification.CATEGORY_TRANSPORT -> NotificationGroupCategory.MEDIA
            pkg.contains("whatsapp") || pkg.contains("telegram") ||
                pkg.contains("messaging") || androidCat == Notification.CATEGORY_MESSAGE ->
                NotificationGroupCategory.CONVERSATIONS
            androidCat == Notification.CATEGORY_SOCIAL || pkg.contains("instagram") ||
                pkg.contains("facebook") || pkg.contains("twitter") ->
                NotificationGroupCategory.SOCIAL
            pkg.contains("music") || pkg.contains("spotify") || pkg.contains("poweramp") ||
                pkg.contains("audioplayer") || pkg.contains("visha") || pkg.contains("video") ->
                NotificationGroupCategory.MEDIA
            pkg.contains("calendar") || pkg.contains("keep") || pkg.contains("gmail") ||
                pkg.contains("docs") ->
                NotificationGroupCategory.PRODUCTIVITY
            pkg == "android" || pkg.contains("systemui") || pkg.contains("settings") ->
                NotificationGroupCategory.SYSTEM
            else -> NotificationGroupCategory.OTHER
        }
    }
}
