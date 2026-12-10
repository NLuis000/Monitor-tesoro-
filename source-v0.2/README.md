# Tesoro Monitor 0.2

Versión de supervisión y avisos para Android. No automatiza la navegación ni interactúa con controles del portal.

## Detección del botón
La alerta requiere conjuntamente:
- El contexto textual «Operaciones de Intervención».
- Un elemento «Ordinaria» dentro de un contenedor interactivo de tamaño mínimo.
- Un marcador + dentro del subárbol accesible del contenedor (texto + o descripción accesible equivalente).

Las etiquetas pequeñas que no cumplan esos criterios se ignoran. La accesibilidad no siempre expone el color o los iconos gráficos. Si el portal no expone el + como texto o descripción, esta versión no alertará. No usa OCR y debe probarse en el portal real.

## Aviso de cinco minutos
Al detectar el contexto «Operaciones de Intervención» en Chrome, inicia un contador local. A los cinco minutos envía un aviso para revisar la sesión y cerrarla manualmente si corresponde.

## Límites
No recarga la página, no abre menús, no pulsa botones, no inicia ni cierra sesión, no introduce credenciales y no realiza operaciones bancarias. Las acciones dentro del portal quedan bajo control del usuario.

El permiso de Accesibilidad permite leer contenido visible de Chrome. Habilítalo solo si confías en el código y desactívalo cuando no necesites la supervisión.
