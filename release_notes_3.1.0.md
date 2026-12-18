# GymTracker 3.1.0

Fecha: 18 de diciembre de 2026

## Cambios

- Eliminación de cuenta desde Perfil: borra los datos locales, las series y el perfil de Firestore; con Google también intenta borrar el usuario de Firebase Authentication. Incluye diálogo de confirmación.
- Migración y sincronización de los campos de onboarding (`experienceLevel`, `daysPerWeek`, `sessionMinutes`).
- compileSdk/targetSdk 36 y AGP 8.9.2 para cumplir con la política de target SDK actual.
- Cambio de package a `com.luisnzx.gymtracker` porque `com.example.*` está restringido en Google Play.
- Firma de release con upload key; AAB para Play y APK para instalación directa.
- Documentación de ficha, seguridad de datos y política de privacidad.

## Advertencias

- 3.1.0 es otro package: no actualiza 3.0.0. Hay que desinstalar 3.0.0 e instalar 3.1.0. Las cuentas de correo locales pierden sus entrenamientos; las cuentas de Google dependen de la sincronización/Firestore.
- El flujo de Google Sign-In y el comportamiento en un dispositivo físico no están verificados en este entorno; se probó email/contraseña y onboarding en el emulador.
- No se ha subido todavía a Google Play: falta cuenta de desarrollador, cargar el AAB, completar ficha/seguridad de datos y política de privacidad.

## Artefactos

- APK: `apk/GymTracker-3.1.0.apk` (99,554,913 bytes), SHA-256 `1f311cba0afeababddcef5cecd57ba3ce2c1da999ddfba1e6daaab92e26d109d`.
- AAB: `apk/GymTracker-3.1.0.aab` (72,074,698 bytes), SHA-256 `f245b48851528c8d02cd48d69e524fe9732cc752d7b4aa7f6bb2d67003cb9ccc`.
- Keystore de upload: `C:/Users/alexn/gymtracker-upload.jks` (fuera del repo); contraseñas en `C:/Users/alexn/gymtracker-upload.properties`. Hacer copia de seguridad.