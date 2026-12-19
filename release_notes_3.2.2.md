# GymTracker 3.2.2

Versión code 32 / name 3.2.2. Package `com.luisnzx.gymtracker`. Target/compile SDK 36, min SDK 26. Build release firmado con la upload key.

## Cambios

- Imágenes de ejercicios unificadas: 30 imágenes de Pexels (29 fotos; gemelos y gemelos sentado comparten una foto), todas procesadas a 900 × 900 px con fondo blanco y un tratamiento de color coherente.
- Todas las imágenes de ejercicio tienen la misma proporción y encuadre, para que las tarjetas de la lista y el detalle se vean uniformes en Google Play y en el teléfono.
- Atribuciones y licencias actualizadas: `IMAGE_ATTRIBUTIONS.md`, `licenses.html` y `privacy.html` ahora documentan la Pexels License y las 30 imágenes concretas.
- Versión subida a 3.2.2 (code 32).

## Artefactos

- APK: `apk/GymTracker-3.2.2.apk` (99,894,029 bytes)
- AAB: `apk/GymTracker-3.2.2.aab` (72,375,119 bytes)

## Verificado

- Build release 3.2.2 compilado con `bundleRelease assembleRelease`.
- APK verificado con `apksigner`: es válido y usa el upload key.
- APK instalado y arrancado en el emulador Android 37; versionCode 32 / versionName 3.2.2.
- El AAB contiene las 30 imágenes nuevas en `base/res/drawable/`.

## Notas

- 3.2.2 comparte package y firma con 3.2.1, así que actualiza en sitio; no hace falta desinstalar.
- Esta versión no cambia la autenticación ni el consentimiento de salud; si «Continuar con Google» falla, repite la prueba con la última versión.
- La carga en Google Play Console y el despliegue de las reglas en producción requieren las cuentas/credenciales correspondientes.