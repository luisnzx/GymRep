# GymTracker — ficha de Play Store

## Nombre de la app
GymTracker

## Descripción corta (máx. 80 caracteres)
Entrena, registra series y ves tu progreso con tu plan personalizado.

## Descripción completa
GymTracker es tu registro de entrenamientos simple y rápido para el gimnasio. Crea tu cuenta, responde unas preguntas sobre tu objetivo, experiencia y ritmo, y la app se adapta con un plan y una rutina inicial.

### Qué incluye
- Onboarding de 3 pasos: objetivo, experiencia y días/semana.
- Registro rápido de ejercicios, series, repeticiones y peso.
- Rutinas de torso/pierna/full body y progreso por objetivo.
- Modo de voz en español para registrar series con el micrófono (offline).
- Vídeos de ejercicio con explicación y técnica.
- Historial y progreso de tus entrenamientos.
- Sincronización opcional con Google/Firestore.
- Tema claro y oscuro.
- Eliminación de cuenta desde la app, con borrado de datos locales y sincronizados.

### Cómo funciona
1. Crea una cuenta con correo o Google.
2. Responde el onboarding: qué quieres lograr, tu experiencia y cuántos días entrenas.
3. Empieza a registrar tus series. La app suguiere foco, volumen y rutina según tu plan.
4. Revisa tu progreso y ajusta el plan cuando quieras desde Perfil → TU PLAN.

### Qué hay nuevo en 3.2.2
- Imágenes de ejercicios unificadas: 30 imágenes de Pexels (29 fotos; gemelos y gemelos sentado comparten una foto), todas en 900 × 900 px con fondo blanco y un tratamiento de color coherente, para que cada tarjeta se vea igual.
- Atribuciones y licencias de imágenes actualizadas en `IMAGE_ATTRIBUTIONS.md`, `licenses.html` y `privacy.html`.
- Versión 3.2.2 (code 32).

### Qué hay nuevo en 3.2.1
- Consentimiento explícito de datos de salud y retirada con borrado de peso, altura y edad, sin borrar cuenta ni series.
- Reglas Firestore que exigen 16+ para crear perfil y consentimiento para salud; cuentas <16 solo se limpian o suben a 16+.
- Bloqueo de edad <16 y purga automática en la app.
- Páginas legales y de licencias actualizadas.
- Corrección de Google Sign-In: app de Firebase para `com.luisnzx.gymtracker`, SHA y `google-services.json` actualizados.

### Privacidad y cuenta
Los datos se guardan en el teléfono y, si usas Google, se sincronizan en Firebase. La copia de seguridad de Android está desactivada. Puedes eliminar tu cuenta y tus datos desde Perfil → Eliminar cuenta o desde la web, sin tener la app instalada: https://luisnzx.github.io/GymTracker/delete-account.html. La política completa está en https://luisnzx.github.io/GymTracker/privacy.html. La app pide consentimiento explícito antes de guardar peso, altura o edad y lo registra; puedes retirarlo cuando quieras y la app borra esos datos. Si indicas una edad menor de 16, no se guardan datos de salud. La app no muestra anuncios, no usa analítica y no vende datos.

### Requisitos
- Android 8.0 (API 26) o superior.
- Para el modo de voz se necesita micrófono.
- Para sincronización con Google se necesita cuenta de Google y conexión a internet.

### Notas
- GymTracker no está afiliado a Google, Firebase ni a ningún gimnasio.
- Los vídeos de ejercicio se incorporan con licencia CC BY 4.0 (kiebak3r/exercise-tutorials).
- Esta es una app independiente de uso personal.

## Palabras clave
entrenamiento, gimnasio, registro, series, rutina, fuerza, hipertrofia, pesas, progreso, voz

## Categoría
Fitness

## Etiquetas
entrenamiento, gimnasio, rutina, fuerza, progreso

## Contenido y puntaje
- Contenido: app de fitness y productividad; sin contenido adulto.
- Puntaje: Everyone (sin violencias, lenguajeaje ni sexualidad explícita).
- Público: 16 años o más.
- La app pide consentimiento explícito antes de guardar peso, altura o edad (datos de salud) y permite retirarlo en Perfil → Privacidad y consentimiento. Sin consentimiento no se guardan ni se sincronizan esos datos.
- Atribuciones y licencias: https://luisnzx.github.io/GymTracker/licenses.html

## Anuncios
No.

## Datos y seguridad
- Recopila: cuenta (correo/nombre) y datos de entrenamiento.
- Sincroniza: opcional con Google/Firestore.
- Eliminación: dentro de la app (Perfil → Eliminar cuenta) y desde la web (https://luisnzx.github.io/GymTracker/delete-account.html).
- Seguridad: TLS, Firebase Auth, almacenamiento local, sandbox Android, copia de seguridad desactivada.
- No se comparten datos con anunciantes; no hay analítica ni crash reporting.
- Permisos: Internet y micrófono (solo para voz activa). No se piden contactos ni ubicación.
- Reglas de Firestore: cada usuario solo accede a su perfil y a sus series.

## Capturas necesarias
- Inicio con tarjeta TU PLAN y CTA.
- Onboarding paso 1 (objetivo).
- Registro de una serie.
- Perfil con TU PLAN y Eliminar cuenta.

## Ficha técnica
- Package: com.luisnzx.gymtracker
- Version code: 32
- Version name: 3.2.2
- Target SDK: 36
- Min SDK: 26
- Formato: Android App Bundle (.aab), firmado con upload key
- Tamaño AAB: 72,375,119 bytes
- APK directo: 99,894,029 bytes