# GymTracker 3.2.1

Versión code 31 / name 3.2.1. Package `com.luisnzx.gymtracker`. Target/compile SDK 36, min SDK 26. Build release firmado con la upload key.

## Corrección

- Se creó la app Android de Firebase para `com.luisnzx.gymtracker`; el `google-services.json` anterior apuntaba al app antiguo `com.example.gymtracker`.
- Se añadieron los SHA-1/SHA-256 de subida (y de debug) a la nueva app de Firebase.
- Se actualizó `app/google-services.json` con la nueva app y sus clientes OAuth.
- Versión subida a 3.2.1 (code 31).

## Artefactos

- APK: `apk/GymTracker-3.2.1.apk` (99,571,225 bytes)
- AAB: `apk/GymTracker-3.2.1.aab` (72,091,108 bytes)

## Notas de instalación

- 3.2.1 comparte package y firma con 3.2.0, así que actualiza en sitio; no hace falta desinstalar.
- Si el teléfono tenía una build debug, su firma no coincide; desinstala esa build debug e instala 3.2.1 (se pierden los datos locales de esa instalación).
- Prueba «Continuar con Google» con una cuenta Google real. El emulador de pruebas no tiene cuenta Google, por eso no se pudo completar el login completo ahí.