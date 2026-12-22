package com.liquidglass.controlcenter.system

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.liquidglass.controlcenter.data.NotificationGroupCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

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
    val actionLabels: List<String>
)

object NotificationRepository {
    private val _notifications = MutableStateFlow<List<LiveNotificationItem>>(emptyList())
    val notifications: StateFlow<List<LiveNotificationItem>> = _notifications.asStateFlow()

    @Volatile
    var listenerRef: LiquidNotificationListener? = null

    fun update(items: List<LiveNotificationItem>) {
        _notifications.value = items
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

    fun triggerAction(key: String, actionIndex: Int) {
        listenerRef?.triggerActionSafe(key, actionIndex)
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

    fun cancelNotificationSafe(key: String) {
        try {
            cancelNotification(key)
        } catch (_: Throwable) {
            // ignore
        }
    }

    fun triggerActionSafe(key: String, actionIndex: Int) {
        try {
            val sbn = activeNotifications?.firstOrNull { it.key == key } ?: return
            val actions = sbn.notification.actions ?: return
            if (actionIndex in actions.indices) {
                actions[actionIndex].actionIntent?.send()
            }
        } catch (_: Throwable) {
            // ignore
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

                val cat = classify(sbn.packageName, notif.category)
                val actionLabels = notif.actions?.mapNotNull { it.title?.toString() }.orEmpty()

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
                    actionLabels = actionLabels
                )
            }?.sortedByDescending { it.timestamp }.orEmpty()
        } catch (_: Throwable) {
            emptyList()
        }
        NotificationRepository.update(list)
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
                pkg.contains("audioplayer") ->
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
