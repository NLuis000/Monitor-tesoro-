# Tesoro Monitor — Android 0.2

Detector de solo lectura para Android. Supervisa el árbol de accesibilidad de Chrome y busca un elemento accesible cuyo texto sea exactamente **Ordinaria**, con dimensiones mínimas de botón, un ancestro interactivo y un contenedor que exponga tanto «Operaciones de Intervención» como un indicador de suma (+, «más», «agregar» o «añadir»).

Las etiquetas pequeñas de la tabla deberían quedar excluidas por el tamaño mínimo y la exigencia de contexto e indicador. La detección depende de lo que Chrome exponga en Accesibilidad. Si el icono + o el texto de contexto no aparecen en el árbol, el detector puede no generar alerta; esta versión prioriza evitar falsas alertas.

## Comportamiento
- Solo observa Chrome; no realiza acciones sobre la página.
- Envía una notificación cuando identifica el elemento que cumple todos los criterios.
- Requiere tres comprobaciones consecutivas sin coincidencia para volver a habilitar una alerta posterior.
- Envía un recordatorio cada cinco minutos desde que se activa el servicio. No puede inferir con fiabilidad el inicio de sesión del portal desde un árbol de accesibilidad genérico.

## Límites de seguridad
No actualiza páginas, no abre menús, no navega por el portal, no inicia ni cierra sesiones, no introduce credenciales, no pulsa botones y no realiza operaciones bancarias. El usuario debe actualizar «Intervención» y gestionar su sesión manualmente.

El permiso de Accesibilidad es sensible. Revisa el código, habilítalo solo cuando lo necesites y desactívalo al terminar.

## Compilar
Abre esta carpeta en Android Studio, sincroniza Gradle y usa **Build > Build Bundle(s) / APK(s) > Build APK(s)**. También se puede usar el flujo de GitHub Actions incluido en el repositorio.
