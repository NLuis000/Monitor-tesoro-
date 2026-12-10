package com.example.tesoromonitor

import android.accessibilityservice.AccessibilityService
import android.app.NotificationChannel
import android.app.NotificationManager
import android.graphics.Rect
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.app.NotificationCompat
import java.util.Locale

/** Notification-only detector. It never clicks, navigates, refreshes, or logs out. */
class OrdinariaAccessibilityService : AccessibilityService() {
    private val handler = Handler(Looper.getMainLooper())
    private var targetAlerted = false
    private var contextStartedAt = 0L
    private var reminderSent = false
    private val resetAlert = Runnable { targetAlerted = false }
    private val fiveMinuteReminder = Runnable {
        val currentRoot = rootInActiveWindow
        val stillInIntervention = currentRoot?.let {
            try { (containsPhrase(it, "cerrar sesión") || containsPhrase(it, "operaciones de intervención")) } finally { it.recycle() }
        } ?: false
        if (stillInIntervention && !reminderSent) {
            reminderSent = true
            notifyUser("Revisión de sesión", "Han pasado cinco minutos desde que se detectó Intervención. Revisa la sesión y ciérrala manualmente si corresponde.")
        } else if (!stillInIntervention) {
            contextStartedAt = 0L
            reminderSent = false
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel(CHANNEL, "Alertas de Tesoro Monitor", NotificationManager.IMPORTANCE_HIGH)
            channel.enableVibration(true)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.packageName?.toString() != "com.android.chrome") return
        val root = rootInActiveWindow ?: return
        try {
            val inIntervention = containsPhrase(root, "operaciones de intervención")
            val loggedIn = containsPhrase(root, "cerrar sesión") || inIntervention
            if (loggedIn && contextStartedAt == 0L) {
                contextStartedAt = System.currentTimeMillis()
                reminderSent = false
                handler.removeCallbacks(fiveMinuteReminder)
                handler.postDelayed(fiveMinuteReminder, FIVE_MINUTES)
            }
            if (!loggedIn && contextStartedAt != 0L &&
                System.currentTimeMillis() - contextStartedAt > CONTEXT_GRACE) {
                contextStartedAt = 0L
                reminderSent = false
                handler.removeCallbacks(fiveMinuteReminder)
            }

            val found = inIntervention && hasLargePlusOrdinaria(root)
            if (found) {
                handler.removeCallbacks(resetAlert)
                if (!targetAlerted) {
                    targetAlerted = true
                    notifyUser("¡Botón Ordinaria detectado!", "Se encontró un control grande Ordinaria con indicador + accesible en Operaciones de Intervención. Verifica la página y continúa manualmente.")
                }
            } else if (targetAlerted) {
                handler.removeCallbacks(resetAlert)
                handler.postDelayed(resetAlert, ALERT_RESET_DELAY)
            }
        } finally {
            root.recycle()
        }
    }

    private fun hasLargePlusOrdinaria(root: AccessibilityNodeInfo): Boolean {
        val minWidth = (140 * resources.displayMetrics.density).toInt()
        val minHeight = (36 * resources.displayMetrics.density).toInt()
        fun visit(node: AccessibilityNodeInfo): Boolean {
            val label = node.text?.toString().orEmpty()
            val description = node.contentDescription?.toString().orEmpty()
            if (label.contains("ordinaria", true) || description.contains("ordinaria", true)) {
                var candidate: AccessibilityNodeInfo? = node
                repeat(5) {
                    val current = candidate ?: return@repeat
                    val bounds = Rect()
                    current.getBoundsInScreen(bounds)
                    val isButton = current.isClickable || current.className?.toString()?.contains("Button", true) == true
                    if (isButton && bounds.width() >= minWidth && bounds.height() >= minHeight && hasPlusMarker(current)) return true
                    candidate = current.parent
                }
            }
            for (i in 0 until node.childCount) {
                val child = node.getChild(i) ?: continue
                val found = visit(child)
                child.recycle()
                if (found) return true
            }
            return false
        }
        return visit(root)
    }

    private fun hasPlusMarker(node: AccessibilityNodeInfo): Boolean {
        val label = node.text?.toString()?.trim().orEmpty()
        val description = node.contentDescription?.toString()?.lowercase(Locale.ROOT).orEmpty()
        if (label == "+" || label == "＋" || description.contains("plus") ||
            description.contains("agregar") || description.contains("añadir") ||
            description.contains("adicionar")) return true
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val found = hasPlusMarker(child)
            child.recycle()
            if (found) return true
        }
        return false
    }

    private fun containsPhrase(node: AccessibilityNodeInfo, phrase: String): Boolean {
        if (node.text?.toString()?.contains(phrase, true) == true ||
            node.contentDescription?.toString()?.contains(phrase, true) == true) return true
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val found = containsPhrase(child, phrase)
            child.recycle()
            if (found) return true
        }
        return false
    }

    private fun notifyUser(title: String, message: String) {
        val notification = NotificationCompat.Builder(this, CHANNEL)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title).setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH).setAutoCancel(true).build()
        getSystemService(NotificationManager::class.java)
            .notify(if (title.startsWith("¡")) 1001 else 1002, notification)
    }

    override fun onInterrupt() { handler.removeCallbacks(resetAlert) }
    override fun onDestroy() { handler.removeCallbacksAndMessages(null); super.onDestroy() }

    companion object {
        private const val CHANNEL = "tesoro_monitor"
        private const val FIVE_MINUTES = 5 * 60 * 1000L
        private const val CONTEXT_GRACE = 15 * 1000L
        private const val ALERT_RESET_DELAY = 10 * 1000L
    }
}
