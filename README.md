# GymTracker

App de gimnasio para Android. Versión actual: **3.1.0** (Firebase Auth, sincronización opcional con Firestore, onboarding de primer uso para adaptar la app a tu objetivo y tu rutina, registro por voz en español con Vosk offline con corrección de micrófono, vídeo de ejercicio en overlay, gráficos de progreso y eliminación de cuenta desde la app).

## Instalación

1. APK actual **3.1.0** (firmado con la upload key) desde la release [v3.1.0](https://github.com/luisnzx/GymRep/releases/tag/v3.1.0): `GymTracker-3.1.0.apk`. Copia local: `apk/GymTracker-3.1.0.apk`. Para Play, el formato es el AAB `GymTracker-3.1.0.aab` (mismo release).
2. En Android, permite instalar apps de orígenes desconocidos para la app que estés usando.
3. Abre el APK y espera a que termine la instalación.

**Cambio de package importante:** 3.1.0 usa `com.luisnzx.gymtracker` porque `com.example.*` está restringido en Google Play. 3.0.0 y anteriores usan `com.example.gymtracker`, así que 3.1.0 no actualiza en sitio: hay que desinstalar la anterior e instalar 3.1.0. Las cuentas de correo locales perderán sus entrenamientos; las cuentas de Google pueden recuperar el perfil/series por sincronización si el proyecto Firebase sigue configurado. El primer inicio de 3.1.0 pedirá el onboarding de nuevo.

Nota: para el botón de Google hace falta una cuenta Google configurada en el dispositivo. El email/contraseña sigue funcionando sin ella.

SHA-256 del APK 3.1.0 (actual):

```text
1f311cba0afeababddcef5cecd57ba3ce2c1da999ddfba1e6daaab92e26d109d
```

SHA-256 del AAB 3.1.0 (Play):

```text
f245b48851528c8d02cd48d69e524fe9732cc752d7b4aa7f6bb2d67003cb9ccc
```

APK 3.0.0 (debug, anterior): `apk/GymTracker-3.0.0.apk`

```text
f7aca9ce2482ed0e8a1f5a4697afd033223c1a9be36f61bba2357885683908b5
```

APK 2.9.2: `apk/GymTracker-2.9.2.apk`

```text
801638a115320a0501962c4bfca17c742fe6a78be489e4ddfde03f7fb09c9b3b
```

```text
30214d5ca3ded3aa77553eafaba09c9b5420726242ed6dc7680225ef13ddc4c0
```

APK 2.7.1 con campos independientes por serie: `apk/GymTracker-2.7.1-slots.apk`

```text
69af06b596a76002de1c43fdba745414a3dc84ab4f0a01ae27f9bb7b11ca6ef0
```

APK 2.6.0 con sincronización y gráficos: `apk/GymTracker-2.6.0-sync.apk`

```text
1dfd41d27d05570322d9e80264844b9779054b8a5bce87b3b7915d2cb903d56d
```

APK 2.5.2: `apk/GymTracker-2.5.2-buildfix.apk`

```text
6564124d7a6f5c1d5eefe3ae7c960e8c6dcd1abd811c9102dab3e3fbf2e6ccb5
```

El APK 2.9.x pesa unos 107 MB porque incluye el modelo de voz en español (~38 MB) para el reconocimiento offline.

El APK 3.1.0 está firmado con una **upload key** generada para Play (`gymtracker-upload.jks`, fuera del repo). El APK 3.0.0 y anteriores son builds **debug** (keystore de debug), pensadas para uso personal y para que amigos las instalen directamente. Si el teléfono bloquea la instalación por firma porque ya había una versión anterior con otra firma, desinstala esa versión y vuelve a instalar; eso borrará los datos locales de la app en el teléfono.

Guarda `gymtracker-upload.jks` y su contraseña fuera del repo y haz copia de seguridad: si la pierdes, no podrás publicar actualizaciones con el mismo package en Play sin recuperar la key o usar Play App Signing.

## Publicación en Google Play

Preparado para Play, pero **no subido todavía** (falta cuenta de desarrollador de Play y carga manual/automatizada):

- AAB de firma de upload: `apk/GymTracker-3.1.0.aab` (72,074,698 bytes), versionCode 29, targetSdk 36.
- APK directo: `apk/GymTracker-3.1.0.apk`, con la misma firma.
- Package: `com.luisnzx.gymtracker` (obligatorio; `com.example` está restringido).
- Subir el AAB en Play Console > producción/nueva app, completar ficha, contenido, seguridad de datos, política de privacidad y tarjeta de prueba si aplica.
- Política de privacidad pública: `privacy.html` en este repo. URL provisional para el formulario: `https://raw.githubusercontent.com/luisnzx/GymRep/main/privacy.html` (activa GitHub Pages en Settings > Pages si quieres una URL más limpia).
- Datos/seguridad: `play/data_safety.md`. Ficha y texto: `play/listing.md`.
- Necesitas cuenta de desarrollador de Google Play (arancel único) y decidir si usas Play App Signing. Si lo usas, la upload key sigue siendo la que firma el AAB que subes; Play firma el APK de entrega con su clave.
- Capturas de pantalla: mínimo 2 (idealmente 2-8) de Inicio, Onboarding y Perfil. El emulador está limitado; captura en un dispositivo real antes de enviar.
- Antes de producción, prueba la primera instalación en un dispositivo físico con cuenta Google y otra con correo, y el flujo de eliminación de cuenta.

Nota: el cambio de package implica reinstalación y pérdida de datos locales de cuentas de correo en 3.0.0. Si necesitas actualización sin pérdida, hay que elegir un package antes de la primera publicación y migrar 3.0.0; no se puede cambiar de package dentro de Play.

## Compilación y problemas conocidos

- `./gradlew clean build` compila debug y release, pasa lint y genera los APKs en `app/build/outputs/apk/`.
- Si Android Studio o una sincronización falla con `Task 'prepareKotlinBuildScriptModel' not found`, abre la carpeta raíz del proyecto (la que contiene `settings.gradle.kts`), no la subcarpeta `app/`, y usa **Sync Project with Gradle Files**. El build también registra esa tarea como compatibilidad (KTIJ-35330).
- Si Android Studio falla en `:app:compileDebugJavaWithJavac` / `JdkImageTransform` con `jlink.exe` y `ModuleTarget is malformed: platformString missing delimiter: android`, es que usa JBR 21 y AGP 8.2 no lo soporta. `gradle.properties` fuerza JDK 17; si tu Android Studio sigue fallando, ajusta la ruta o cambia **Settings > Build, Execution, Deployment > Build Tools > Gradle > Gradle JDK** a un JDK 17. Luego **Sync Project with Gradle Files** y **Build > Clean Project**.
- Las advertencias de Room sobre columnas no usadas y `exportSchema` no son errores; el build completó. Si quieres un log más limpio, anota los DAO con `@RewriteQueriesToDropUnusedColumns` y pon `exportSchema = false` en `@Database`.
- Los iconos de ejercicios son JPG. Si los renombras a `.png` sin convertirlos, AAPT falla al compilar la release; se resolvió renombrando los archivos y manteniendo los mismos nombres de recurso.

## Firebase Auth (Google)

El botón de Google usa Credential Manager + Firebase Auth. El build lee `app/google-services.json` y mete el cliente OAuth tipo web (`client_type: 3`) en `BuildConfig.DEFAULT_WEB_CLIENT_ID`; no hay que editar strings a mano. Desde 3.1.0 el package de la app es `com.luisnzx.gymtracker`; el JSON incluye ese cliente (y el antiguo `com.example.gymtracker` para compatibilidad).

Estado:
- Google: configurado con el cliente OAuth tipo web del JSON actual. 2.5.1 ya no muestra error de web client; en el emulador no hay cuenta Google, así que aparece "No credentials available". Con una cuenta Google en el dispositivo debe completarse el flujo, pero no lo he probado con una cuenta real.
- Email/contraseña: sigue siendo local para no romper cuentas existentes.
- Firestore/sincronización: incluida para cuentas de Google (ver más abajo). Las cuentas de correo siguen siendo locales.

SHA de la upload key usada en 3.1.0: SHA-256 `e80be8f7b96f64d8a0bf06efc99976d59062be4ac4391198034b833d2e0b8e21` / SHA-1 `2c381d3cc383e50c6199cdaf41c18e447f91ac2a`. Antes de probar Google en un build release, registra ese SHA en Firebase > Project settings > tu app Android (o crea un cliente Android nuevo). Si usas Play App Signing, registra también el SHA del certificado de app signing que te muestre Play: es distinto del de la upload key. Sin el SHA correcto, Google Sign-In puede fallar con `DEVELOPER_ERROR`/`CONTAINS_INVALID_APK` aunque el correo/contraseña funcione. No se ha probado con una cuenta Google real.

El JSON actual ya incluye un cliente OAuth tipo web y el build lo usa. Si regeneras el JSON, repite estos pasos:
1. Project settings > tu app Android > add fingerprint. Añade el SHA-1/256; obténlos con `.\\gradlew.bat signingReport` desde la raíz del proyecto.
2. Project settings > tu app Android > descargar `google-services.json` y reemplazar `app/google-services.json`. El JSON debe incluir un `oauth_client` con `client_type: 3` y el package `com.luisnzx.gymtracker`.
3. Sync Project with Gradle Files y rebuild. El build tomará el web client ID automáticamente.

Notas:
- `google-services.json` está versionado en el repo (no es un secreto; contiene el API key y clientes OAuth). No lo publiques en issues públicos con credenciales reales; si regeneras el JSON, revisa que el package `com.luisnzx.gymtracker` y los SHA estén correctos.
- Se usó Firebase BoM 32.7.0 para compatibilidad con Kotlin 1.9.21. BoM 34.12.0 trae Firebase Auth 24.0.1 compilado con metadata Kotlin 2.1 y falla con este proyecto; si quieres 34.x, sube Kotlin y el Compose compiler a 2.x juntos.

## Sincronización con Firestore (solo cuentas de Google)

La app 2.7.0 puede sincronizar las series y el perfil con Firestore cuando el usuario inició sesión con Google. Las cuentas de correo/contraseña siguen siendo locales.

Para usarla:

1. En el proyecto Firebase `gymrep-1be83`, abre **Firestore Database** y crea la base de datos (modo nativo) si aún no existe.
2. Despliega `firestore.rules` (Firebase Console > Firestore > Reglas, o `firebase deploy --only firestore`). Sin reglas, la app mostrará un error de permiso al sincronizar.
3. Cierra sesión y vuelve a entrar con Google, o pulsa **Sincronizar ahora** en Perfil.

Qué se sincroniza:

- **Series**: un documento por serie en `users/{uid}/sets`, usando el `syncId` de la app como id del documento. Si un ejercicio no existe en el dispositivo, se crea por nombre. Incluye `repsPerSetCsv` cuando hay repeticiones distintas por serie.
- **Perfil**: nombre, correo, peso, altura, edad, objetivo y uso de rondas, con `updatedAt`.
- La primera sincronización descarga todo; después es incremental con 24 h de solape y deduplicación por `syncId`.
- Las series son append-only: no se sincronizan ediciones ni borrados (la app no permite editar o borrar series).

Limitaciones:

- Solo cuentas de Google (Firebase Auth). Correo/contraseña es local.
- El perfil es last-write-wins por `updatedAt`. Si editas el perfil en un dispositivo, guarda los cambios antes de sincronizar.
- Si Firestore no está creado o las reglas no permiten el acceso, la sincronización falla y el error se muestra en Perfil. Los datos locales no se pierden.

## Onboarding y plan personalizado (3.0.0)

Al crear una cuenta nueva (email o Google) la app abre un formulario de tres pasos antes de mostrar el entrenamiento:

1. **Objetivo**: ganar músculo, perder grasa, mantener o resistencia.
2. **Experiencia**: principiante, intermedio o avanzado (0-6 meses, 6 meses-2 años, 2+ años).
3. **Ritmo**: días por semana (2-6) y duración por sesión (30/45/60/90 min).

Las respuestas se guardan en la base de datos local y, con cuenta de Google, también se sincronizan con Firestore. En **Perfil > TU PLAN > Editar** se pueden cambiar después; la pantalla de inicio muestra el plan activo (días, duración, objetivo, división y una nota de foco). Los usuarios existentes migran con `onboardingCompleted = true` y no vuelven a responder el formulario, pero pueden editar su plan.

## Registro por voz y vídeo de ejercicio

**Registro por voz (2.9.x).** Se puede registrar una serie hablando en español en lugar de escribirla: el micrófono usa Vosk (`vosk-model-small-es-0.42`) empaquetado en la app, así que funciona sin conexión. Al pulsar el micrófono suena una pista de 8 s de silencio y empieza a escuchar; el texto reconocido se interpreta como peso, repeticiones y número de series y se carga en el formulario para que lo revises antes de guardar.

- Necesita el permiso de micrófono; la primera vez la app lo pedirá.
- El modelo ocupa ~38 MB y explica por qué el APK pesa ~107 MB.
- En 2.9.2 la captura usa `AudioSource.MIC` y muestra un nivel de audio; las versiones anteriores usaban `VOICE_RECOGNITION`, que en algunos móviles devolvía silencio.
- Es un reconocedor pequeño y offline: entiende bien frases cortas con peso y repeticiones claras, pero revisa lo que ha entendido antes de guardar.

**Vídeo de ejercicio (2.9.x).** Cada ejercicio abre un overlay con un GIF de la técnica (62 de 63 ejercicios; le falta "Cruce de poleas"). Se reproduce en pantalla sin salir de la app.

## Qué incluye

- **Onboarding de primer uso**: tres preguntas (objetivo, experiencia, días/duración) que ajustan la tarjeta de plan, el texto de la rutina rápida y la sincronización del perfil.
- **Vídeo de ejercicio**: overlay GIF de técnica para 62 de 63 ejercicios.
- **Sincronización opcional con Firebase Firestore**: para cuentas de Google, envía y descarga series y perfil (requiere Firestore y reglas).
- **Gráficos de progreso**: volumen de las últimas 8 semanas y evolución del mejor peso por ejercicio.
- Tema oscuro por defecto y modo claro opcional desde Perfil.
- Tipografías y colores de la interfaz actual: Anton, Manrope y JetBrains Mono; paleta Ink/Ocre/Lima/Hueso.
- **Repeticiones por serie**: al registrar, cada serie tiene su propio campo ("Serie 1", "Serie 2"...). Cambia "Series" y se ajustan los campos; al añadir series se rellenan con 10. El volumen, el ranking y el progreso suman las repeticiones reales de cada serie.
- Registro de series con peso, repeticiones y series.
- **Cuentas**: registro e inicio de sesión con correo y contraseña, o con Google vía Firebase Auth/Credential Manager. El perfil guarda nombre, peso, altura y objetivo, y permite cerrar sesión.
- **Copia de seguridad**: la base de datos y las preferencias quedan incluidas en la copia de seguridad de Android. Con la copia activada y cuenta de Google, el sistema puede restaurar tus entrenamientos y rangos al reinstalar.
- **Rango por máquina**: al registrar una serie ves tu posición en ese ejercicio dentro del grupo seleccionado, con los RP de la semana y tu peso máximo.
- Registro en vivo: la posición se actualiza mientras cambias peso/repeticiones/series, antes de guardar.
- Rutinas, progreso y una pestaña Ranked con ligas/escuadras por códigos.
- El cálculo de RP es `peso × suma de repeticiones de las series` de la semana (si todas las series tienen el mismo número de repeticiones, equivale a `peso × repeticiones × series`), igual que el ranking general.

Los amigos comparten su código semanal y tú lo agregas al grupo. El ranking es local, por semana y por grupo; con cuenta de Google existe sincronización opcional con Firestore, y las cuentas de correo quedan locales. Si no hay grupo o nadie más tiene ese ejercicio, la app no inventa una posición: te lo indica.

## Compilar desde cero

Requisitos:

- JDK 17.
- Android SDK con `compileSdk 36` y `targetSdk 36`.
- Gradle 8.14.3 (incluido el wrapper).

Crear `local.properties` en la raíz del proyecto con la ruta del Android SDK, por ejemplo:

```properties
sdk.dir=C\\:\\Users\\<tu-usuario>\\AppData\\Local\\Android\\Sdk
```

Luego:

```bash
./gradlew assembleDebug
```

El APK queda en:

```text
app/build/outputs/apk/debug/app-debug.apk
```

El wrapper ya está configurado. Si usas Android Studio, basta con abrir la carpeta del proyecto y hacer Sync.

## Estructura

- `app/src/main_minimal/java/`: source set de Java que compila la app.
- `app/src/main/res/` y `app/src/main/AndroidManifest.xml`: recursos y manifiesto.
- `app/src/main/java/`: código heredado que no usa el source set actual; lo dejo para historial.
- `archive_legacy_sources/`: código antiguo para referencia.
- `apk/`: APK de distribución actual.
- `gradlew`, `gradlew.bat` y `gradle/wrapper/`: build reproducible.

## Flujo para una nueva versión

1. Cambias el código y subes `versionCode`/`versionName` en `app/build.gradle.kts`.
2. Compilas:

   ```bash
   ./gradlew assembleDebug
   ```

3. Copias el APK a `apk/` con un nombre claro, por ejemplo `GymTracker-2.3.0.apk`.
4. Haces commit y tag:

   ```bash
   git add .
   git commit -m "GymTracker 2.3.0: ..."
   git tag -a v2.3.0 -m "GymTracker 2.3.0"
   git push origin main --tags
   ```

5. Publicas la release con el APK adjunto desde GitHub, o usas `gh release create`.
