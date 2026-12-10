package com.example.tesoromonitor

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 10)
        }
        val title = TextView(this).apply { text = "Tesoro Monitor 0.2"; textSize = 26f; gravity = Gravity.CENTER }
        val info = TextView(this).apply {
            text = "Supervisa Chrome y avisa cuando encuentra un control grande Ordinaria con un indicador + accesible, dentro del contexto Operaciones de Intervención.\n\nTambién avisa después de cinco minutos de detectar ese apartado.\n\nEsta versión solo envía avisos: no actualiza páginas, no abre menús, no pulsa controles, no cierra sesiones ni realiza operaciones bancarias. Mantén Chrome en la página que deseas supervisar."
            textSize = 16f
            setPadding(24, 24, 24, 24)
        }
        val button = Button(this).apply {
            text = "Configurar detector"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(20, 32, 20, 20)
            addView(title); addView(info); addView(button)
        })
    }
}
