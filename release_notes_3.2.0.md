# GymTracker 3.2.0

Versión code 30 / name 3.2.0. Package `com.luisnzx.gymtracker`. Target/compile SDK 36, min SDK 26. Build release firmado con la upload key.

## Cambios

- Consentimiento explícito de datos de salud (`healthConsentAt`) y retirada con borrado de peso, altura y edad en el teléfono y en Firebase, sin borrar la cuenta ni las series.
- Reglas Firestore separadas para create/update: la creación exige 16+; la salud exige consentimiento; las cuentas <16 solo permiten limpieza o subida a 16+; se bloquean campos extra, `role` y tipos inválidos.
- `SyncManager` purga datos <16 al sincronizar y al abrir el perfil; la app bloquea el guardado de edad <16.
- `privacy.html`, `terms.html`, `delete-account.html`, `licenses.html`, `play/listing.md` y `play/data_safety.md` actualizados a 16+ y al nuevo consentimiento.
- Build release 3.2.0 con APK/AAB firmados con la upload key.

## Artefactos

- APK: `apk/GymTracker-3.2.0.apk` (99,571,225 bytes)
  - SHA-256: `7e3d87a81a447abeb49b9c2d1c1a74e272ab21810c68cd4aec360f3010dd6849`
- AAB: `apk/GymTracker-3.2.0.aab` (72,091,470 bytes)
  - SHA-256: `eb861bee87efb6393a5ff5861283cfa4ee3131930a2d6bb4f67baa4d0730e1de`

## Verificado en emulador Android 37

- Instalación y arranque de 3.2.0 (package `com.luisnzx.gymtracker`, versionCode 30, versionName 3.2.0).
- Creación de cuenta correo/contraseña y onboarding de 3 pasos.
- Consentimiento explícito: aceptando se guardan peso, altura y edad y se registra la fecha de consentimiento.
- Retirar consentimiento: borra peso, altura y edad del teléfono y muestra el mensaje correspondiente; no borra cuenta ni objetivo.
- Edad 15 con peso/altura: la app muestra "La app es para personas de 16 años o más. No se guardan datos de salud." y no guarda los datos, aunque se haya aceptado el consentimiento.

## Notas

- 3.2.0 comparte package y firma con 3.1.0, así que actualiza en sitio sobre 3.1.0.
- APK verificado con `apksigner`: certificado SHA-256 `e80be8f7b96f64d8a0bf06efc99976d59062be4ac4391198034b833d2e0b8e21` (la upload key), firmante `CN=GymTracker, OU=Personal, O=luisnzx, L=Madrid, C=ES`.
- Google Sign-In y el flujo en un dispositivo físico no están probados con cuenta real; el emulador no tiene cuenta Google configurada.
- La carga en Google Play Console y el despliegue de las reglas en producción requieren las cuentas/credenciales correspondientes.
