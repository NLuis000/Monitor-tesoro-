package com.example.tesoromonitor

import android.accessibilityservice.AccessibilityService
import android.app.NotificationChannel
import android.app.NotificationManager
import android.graphics.Rect
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.app.NotificationCompat
import java.util.Locale

/** Read-only monitor. It never clicks, refreshes, navigates, signs in, or signs out. */
class OrdinariaAccessibilityService : AccessibilityService() {
    private val handler = Handler(Looper.getMainLooper())
    private var alerted = false
    private var consecutiveMisses = 0
    private var lastScanAt = 0L

    private val reminder = object : Runnable {
        override fun run() {
            notifyUser(
                "Recordatorio de supervisión",
                "Han pasado cinco minutos desde que activaste el detector. Revisa manualmente tu sesión y el apartado Intervención."
            )
            handler.postDelayed(this, REMINDER_INTERVAL_MS)
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel(CHANNEL_ID, "Alertas de Tesoro Monitor", NotificationManager.IMPORTANCE_HIGH)
                .apply { enableVibration(true) }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
        handler.removeCallbacks(reminder)
        handler.postDelayed(reminder, REMINDER_INTERVAL_MS)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.packageName?.toString() != CHROME_PACKAGE) return
        val now = SystemClock.elapsedRealtime()
        if (now - lastScanAt < SCAN_THROTTLE_MS) return
        lastScanAt = now

        val root = rootInActiveWindow ?: return
        val found = try { containsSpecificLargeButton(root) } finally { root.recycle() }
        if (found) {
            consecutiveMisses = 0
            if (!alerted) {
                alerted = true
                notifyUser(
                    "¡Botón Ordinaria detectado!",
                    "Se encontró un botón grande «Ordinaria» con indicador + y contexto «Operaciones de Intervención». Verifica la página y continúa manualmente."
                )
            }
        } else {
            consecutiveMisses++
            if (consecutiveMisses >= MISSES_TO_REARM) {
                alerted = false
                consecutiveMisses = 0
            }
        }
    }

    private fun containsSpecificLargeButton(root: AccessibilityNodeInfo): Boolean {
        val density = resources.displayMetrics.density
        val minWidthPx = (MIN_BUTTON_WIDTH_DP * density).toInt()
        val minHeightPx = (MIN_BUTTON_HEIGHT_DP * density).toInt()

        fun visit(node: AccessibilityNodeInfo): Boolean {
            val label = node.text?.toString()?.trim()
                ?: node.contentDescription?.toString()?.trim().orEmpty()
            if (label.equals("Ordinaria", ignoreCase = true)) {
                val bounds = Rect()
                node.getBoundsInScreen(bounds)
                if (bounds.width() >= minWidthPx && bounds.height() >= minHeightPx &&
                    hasClickableAncestor(node) && hasRequiredContextAndPlus(node)
                ) return true
            }
            for (index in 0 until node.childCount) {
                val child = node.getChild(index) ?: continue
                val match = try { visit(child) } finally { child.recycle() }
                if (match) return true
            }
            return false
        }
        return visit(root)
    }

    private fun hasClickableAncestor(candidate: AccessibilityNodeInfo): Boolean {
        var current: AccessibilityNodeInfo? = AccessibilityNodeInfo.obtain(candidate)
        repeat(MAX_ANCESTOR_LEVELS) {
            val node = current ?: return false
            if (node.isClickable) {
                node.recycle()
                return true
            }
            val parent = node.parent
            node.recycle()
            current = parent
        }
        current?.recycle()
        return false
    }

    /** The same nearby accessibility container must expose context and a plus/add marker. */
    private fun hasRequiredContextAndPlus(candidate: AccessibilityNodeInfo): Boolean {
        var current: AccessibilityNodeInfo? = AccessibilityNodeInfo.obtain(candidate)
        repeat(MAX_ANCESTOR_LEVELS) {
            val ancestor = current ?: return false
            val labels = StringBuilder()
            collectVisibleLabels(ancestor, labels)
            val combined = labels.toString().lowercase(Locale.ROOT)
            val hasContext = combined.contains("operaciones de intervención") ||
                combined.contains("operaciones de intervencion")
            val hasPlus = combined.contains("+") || combined.contains("más") ||
                combined.contains("mas") || combined.contains("agregar") ||
                combined.contains("añadir") || combined.contains("anadir")
            val parent = ancestor.parent
            ancestor.recycle()
            if (hasContext && hasPlus) {
                parent?.recycle()
                return true
            }
            current = parent
        }
        current?.recycle()
        return false
    }

    private fun collectVisibleLabels(node: AccessibilityNodeInfo, output: StringBuilder) {
        node.text?.let { output.append(it).append(' ') }
        node.contentDescription?.let { output.append(it).append(' ') }
        for (index in 0 until node.childCount) {
            val child = node.getChild(index) ?: continue
            try { collectVisibleLabels(child, output) } finally { child.recycle() }
        }
    }

    private fun notifyUser(title: String, message: String) {
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        getSystemService(NotificationManager::class.java)
            .notify(if (title.startsWith("¡")) TARGET_NOTIFICATION_ID else REMINDER_NOTIFICATION_ID, notification)
    }

    override fun onInterrupt() { handler.removeCallbacks(reminder) }
    override fun onDestroy() {
        handler.removeCallbacks(reminder)
        super.onDestroy()
    }

    companion object {
        private const val CHANNEL_ID = "tesoro_monitor"
        private const val CHROME_PACKAGE = "com.android.chrome"
        private const val TARGET_NOTIFICATION_ID = 1001
        private const val REMINDER_NOTIFICATION_ID = 1002
        private const val REMINDER_INTERVAL_MS = 5 * 60 * 1000L
        private const val SCAN_THROTTLE_MS = 800L
        private const val MISSES_TO_REARM = 3
        private const val MAX_ANCESTOR_LEVELS = 5
        private const val MIN_BUTTON_WIDTH_DP = 120
        private const val MIN_BUTTON_HEIGHT_DP = 44
    }
}
