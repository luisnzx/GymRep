# Data safety — GymTracker (Play Console)

## Resumen
GymTracker recopila datos de cuenta y de entrenamiento para funcionar y, opcionalmente, sincronizar con Google. No muestra anuncios y no vende datos.

## Datos recopilados
- **Información de la cuenta:** nombre y correo electrónico (provienen de la cuenta de Google o del registro con correo).
- **Contenido del usuario:** rutinas, ejercicios, series, repeticiones, peso, duración y notas de entrenamiento.
- **Ajustes:** objetivo, experiencia, días/semana, duración de sesión, apariencia.

## Propósito
- Account management: crear y gestionar la cuenta.
- App functionality: registrar y consultar entrenamientos.
- Sync: sincronizar opcionalmente con Firebase/Firestore cuando el usuario inicia sesión con Google.

## Recopilación
- **Recopilación de datos:** sí (cuenta y contenido del usuario).
- **Sincronización:** sí, opcional, con Google/Firestore.
- **Compartir datos con terceros:** no con anunciantes; Firebase/Google actúa como proveedor de infraestructura.
- **Cifrado en tránsito:** sí (HTTPS/TLS).
- **Solicitar borrado:** sí, desde Perfil → Eliminar cuenta.
- **Revisión de datos por el usuario:** sí, dentro de la app (ver/editar entrenamientos y plan).
- **Elección de seguridad:** cuenta de Google / contraseña y bloqueo del dispositivo.

## Eliminación
- Los datos locales se eliminan al desinstalar la app o al borrar los datos de la app.
- La eliminación de cuenta desde la app borra los datos locales y los datos sincronizados de Firestore; si el usuario lo autoriza, también elimina el usuario de Firebase Authentication.
- El usuario puede contactar por GitHub para solicitar la eliminación de sus datos.

## Children
La app no está dirigida a menores de 13 años y no recopila deliberadamente datos de menores.

## Notas para el formulario
- No se recopilan ubicación, contactos, fotos, micrófono (el audio de voz se procesa localmente y no se envía) ni anuncios.
- El micrófono se usa solo cuando el usuario activa el modo de voz y el audio se procesa en el dispositivo.