# Data safety — GymTracker (Play Console)

## Resumen
GymTracker recopila datos de cuenta y de entrenamiento para funcionar y, opcionalmente, sincronizar con Google. No muestra anuncios, no vende datos y no usa analítica ni crash reporting de terceros.

## Datos recopilados
- **Información de la cuenta:** nombre y correo electrónico (provienen de la cuenta de Google o del registro con correo).
- **Contenido del usuario:** rutinas, ejercicios, series, repeticiones, peso, duración y notas de entrenamiento.
- **Ajustes:** objetivo, experiencia, días/semana, duración de sesión, apariencia.
- **Información de salud:** peso, altura y edad (datos de salud/fitness). Se usan para configurar el plan, registrar y analizar entrenamientos y, solo con consentimiento explícito, sincronizarlos. No se usan para publicidad ni se comparten con anunciantes.

## Propósito
- Account management: crear y gestionar la cuenta.
- App functionality: registrar y consultar entrenamientos.
- Sync: sincronizar opcionalmente con Firebase/Firestore cuando el usuario inicia sesión con Google.

## Recopilación
- **Recopilación de datos:** sí (cuenta y contenido del usuario).
- **Sincronización:** sí, opcional, con Google/Firestore.
- **Compartir datos con terceros:** no con anunciantes; Firebase/Google actúa como proveedor de infraestructura.
- **Cifrado en tránsito:** sí (HTTPS/TLS).
- **Solicitar borrado:** sí, dentro de la app (Perfil → Eliminar cuenta) y desde la web (https://luisnzx.github.io/GymTracker/delete-account.html).
- **Revisión de datos por el usuario:** sí, dentro de la app (ver/editar entrenamientos y plan).
- **Elección de seguridad:** cuenta de Google / contraseña y bloqueo del dispositivo.
- **Copia de seguridad:** desactivada en la app (allowBackup=false), para no copiar datos locales a la nube de Google.

## Eliminación
- Dentro de la app: Perfil → Eliminar cuenta. Se borran los datos locales, los de Firestore y, si el usuario usa Google, se intenta cerrar la cuenta de Firebase Authentication.
- Desde la web: https://luisnzx.github.io/GymTracker/delete-account.html. Permite solicitar la baja sin tener la app instalada; el desarrollador la gestiona y la confirma en el issue.
- Las cuentas locales con correo no tienen copia en Firebase; los datos están en el teléfono. Desinstalar la app los elimina del almacén de la app.
- El registro de la solicitud web puede permanecer en GitHub mientras se gestiona o se exija por ley; no incluye copias de entrenamientos.

## Children
La app está dirigida a personas de 16 años o más. No recopila deliberadamente datos de salud de menores de 16 años: bloquea el guardado de edad, peso o altura si se indica una edad inferior a 16, el backend rechaza las escrituras de perfil con edad menor de 16 y la app purga esos datos de salud si una cuenta menor aparece con ellos.

## Consentimiento y retirada
- La app pide consentimiento explícito antes de guardar peso, altura o edad y registra la fecha.
- El usuario puede retirar el consentimiento en Perfil → Privacidad y consentimiento → Retirar consentimiento. La app borra esos datos del teléfono y de Firebase y deja de sincronizarlos, sin eliminar la cuenta ni las series.
- Sin consentimiento no se guardan ni se sincronizan peso, altura o edad. La sincronización y el modo de voz son opcionales y requieren acción afirmativa.

## Notas para el formulario
- No se recopilan ubicación, contactos, fotos, archivos del usuario ni datos de pago.
- El micrófono se usa solo cuando el usuario activa el modo de voz; el audio se procesa en el dispositivo y no se envía ni se graba. Por tanto, no se declara como dato recopilado; la permiso es de funcionamiento.
- No se usan anuncios, SDK de anuncios, analítica ni crash reporting.
- Firebase Authentication y Firebase Firestore son servicios de Google para autenticación y almacenamiento; sus políticas pueden aplicarse a la infraestructura.
- Las reglas de Firestore limitan el acceso a `users/{uid}` y `users/{uid}/sets/{setId}` al usuario autenticado propietario. No hay colección raíz pública.

## Permisos
- `INTERNET`: Firebase y carga de vídeos/enlaces.
- `RECORD_AUDIO`: modo de voz, solo mientras el usuario lo activa.
- Se eliminó `GET_ACCOUNTS`; la app no lee cuentas del dispositivo.