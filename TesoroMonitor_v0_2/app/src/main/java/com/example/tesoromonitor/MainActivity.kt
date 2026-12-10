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
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 10)
        }
        val title = TextView(this).apply {
            text = "Tesoro Monitor"
            textSize = 26f
            gravity = Gravity.CENTER
        }
        val info = TextView(this).apply {
            text = """
                Detector específico para Chrome.

                Busca únicamente un elemento accesible «Ordinaria» que sea grande, interactivo y que esté asociado al texto «Operaciones de Intervención» y a un indicador +.

                Las etiquetas pequeñas de la tabla se ignoran. Si Chrome no expone el icono o el contexto en Accesibilidad, el detector puede no reconocer el botón; está configurado para evitar falsas alertas.

                Envía una alerta cuando lo identifica y un recordatorio cada cinco minutos desde que activas el servicio.

                No actualiza páginas, no navega por el portal, no inicia ni cierra sesiones, no introduce credenciales y no realiza operaciones bancarias. Debes actualizar Intervención y gestionar la sesión manualmente.

                Habilita el servicio en Ajustes > Accesibilidad y mantén Chrome abierto en la página. El permiso de accesibilidad es sensible; desactívalo cuando no lo uses.
            """.trimIndent()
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
            addView(title)
            addView(info)
            addView(button)
        })
    }
}
