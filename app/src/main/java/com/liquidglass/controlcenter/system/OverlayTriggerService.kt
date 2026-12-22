package com.liquidglass.controlcenter.system

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import com.liquidglass.controlcenter.MainActivity
import kotlin.math.abs

/**
 * Lightweight, Android 14-compliant overlay trigger service.
 * Places two slim pull-down handles along the top-left (Notifications) and
 * top-right (Control Center) edges—leaving the center Dynamic Bar untouched.
 * Swiping down opens Liquid Glass straight to the requested panel over any app.
 */
class OverlayTriggerService : Service() {

    private var windowManager: WindowManager? = null
    private var leftHandle: View? = null
    private var rightHandle: View? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            removeHandles()
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }

        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }

        val showHints = intent?.getBooleanExtra(EXTRA_SHOW_HINTS, true) ?: true
        val widthDp = intent?.getIntExtra(EXTRA_WIDTH_DP, 110) ?: 110
        val heightDp = intent?.getIntExtra(EXTRA_HEIGHT_DP, 26) ?: 26

        startAsForeground()
        attachHandles(showHints, widthDp, heightDp)
        return START_STICKY
    }

    override fun onDestroy() {
        removeHandles()
        super.onDestroy()
    }

    private fun startAsForeground() {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "liquid_glass_overlay"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(
                channelId,
                "Swipe-Down Overlay",
                NotificationManager.IMPORTANCE_MIN
            ).apply {
                description = "Keeps top-left & top-right Liquid Glass swipe handles active"
                setShowBadge(false)
            }
            nm.createNotificationChannel(ch)
        }

        val stopIntent = Intent(this, OverlayTriggerService::class.java).apply { action = ACTION_STOP }
        val stopPi = PendingIntent.getService(
            this, 10, stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val openIntent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        val openPi = PendingIntent.getActivity(
            this, 11, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, channelId)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }

        val notif = builder
            .setContentTitle("Liquid Glass Overlay Active")
            .setContentText("Swipe down top-left for Alerts • top-right for Controls")
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setContentIntent(openPi)
            .setOngoing(true)
            .addAction(
                Notification.Action.Builder(
                    null,
                    "Stop",
                    stopPi
                ).build()
            )
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(NOTIF_ID, notif, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(NOTIF_ID, notif)
        }
    }

    private fun attachHandles(showHints: Boolean, widthDp: Int, heightDp: Int) {
        removeHandles()
        val wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        windowManager = wm

        leftHandle = createHandleView(showHints, targetTab = TAB_NOTIFICATIONS)
        rightHandle = createHandleView(showHints, targetTab = TAB_CONTROLS)

        val wPx = dpToPx(widthDp)
        val hPx = dpToPx(heightDp)

        val leftParams = buildParams(Gravity.TOP or Gravity.START, wPx, hPx)
        val rightParams = buildParams(Gravity.TOP or Gravity.END, wPx, hPx)

        try {
            wm.addView(leftHandle, leftParams)
            wm.addView(rightHandle, rightParams)
        } catch (_: Throwable) {
            removeHandles()
        }
    }

    private fun removeHandles() {
        val wm = windowManager ?: return
        leftHandle?.let { try { wm.removeView(it) } catch (_: Throwable) {} }
        rightHandle?.let { try { wm.removeView(it) } catch (_: Throwable) {} }
        leftHandle = null
        rightHandle = null
    }

    private fun buildParams(gravity: Int, wPx: Int, hPx: Int): WindowManager.LayoutParams {
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }
        return WindowManager.LayoutParams(
            wPx,
            hPx,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            this.gravity = gravity
            x = 0
            y = 0
        }
    }

    private fun createHandleView(showHint: Boolean, targetTab: String): View {
        val view = View(this)
        if (showHint) {
            val pill = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dpToPx(6).toFloat()
                setColor(
                    if (targetTab == TAB_CONTROLS) Color.argb(95, 56, 189, 248)
                    else Color.argb(95, 255, 255, 255)
                )
            }
            view.background = pill
            view.alpha = 0.55f
        } else {
            view.setBackgroundColor(Color.TRANSPARENT)
        }

        var downY = 0f
        var downX = 0f
        var triggered = false
        val threshold = dpToPx(24).toFloat()

        view.setOnTouchListener { _, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    downX = event.rawX
                    downY = event.rawY
                    triggered = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dy = event.rawY - downY
                    val dx = abs(event.rawX - downX)
                    if (!triggered && dy > threshold && dy > dx) {
                        triggered = true
                        launchPanel(targetTab)
                    }
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    triggered = false
                    true
                }
                else -> false
            }
        }
        return view
    }

    private fun launchPanel(targetTab: String) {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra(EXTRA_OPEN_TAB, targetTab)
        }
        startActivity(intent)
    }

    private fun dpToPx(dp: Int): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp.toFloat(), resources.displayMetrics).toInt()

    companion object {
        const val ACTION_STOP = "com.liquidglass.controlcenter.action.STOP_OVERLAY"
        const val EXTRA_SHOW_HINTS = "extra_show_hints"
        const val EXTRA_WIDTH_DP = "extra_width_dp"
        const val EXTRA_HEIGHT_DP = "extra_height_dp"
        const val EXTRA_OPEN_TAB = "extra_open_tab"
        const val TAB_CONTROLS = "controls"
        const val TAB_NOTIFICATIONS = "notifications"
        private const val NOTIF_ID = 7401

        fun startOrUpdate(context: Context, showHints: Boolean, widthDp: Int, heightDp: Int) {
            val intent = Intent(context, OverlayTriggerService::class.java).apply {
                putExtra(EXTRA_SHOW_HINTS, showHints)
                putExtra(EXTRA_WIDTH_DP, widthDp)
                putExtra(EXTRA_HEIGHT_DP, heightDp)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, OverlayTriggerService::class.java))
        }
    }
}
