# GymTracker

App de gimnasio para Android. Versión actual: **2.5.2** (Firebase Auth).

## Instalación

1. APK desde la release **v2.5.2** o desde [`apk/GymTracker-2.5.2-buildfix.apk`](apk/GymTracker-2.5.2-buildfix.apk).
2. En Android, permite instalar apps de orígenes desconocidos para la app que estés usando.
3. Abre el APK y espera a que termine la instalación.

Nota: para el botón de Google hace falta una cuenta Google configurada en el dispositivo. El email/contraseña sigue funcionando sin ella.

SHA-256 del APK actual:

```text
6564124d7a6f5c1d5eefe3ae7c960e8c6dcd1abd811c9102dab3e3fbf2e6ccb5
```

El APK es una build **debug** (con el keystore de debug). Está pensada para uso personal y para que tus amigos la instalen directamente. Si el teléfono bloquea la instalación por firma porque ya había una versión anterior, desinstala esa versión y vuelve a instalar; eso borrará los datos locales de la app en el teléfono.

## Compilación y problemas conocidos

- `./gradlew clean build` compila debug y release, pasa lint y genera los APKs en `app/build/outputs/apk/`.
- Si Android Studio o una sincronización falla con `Task 'prepareKotlinBuildScriptModel' not found`, abre la carpeta raíz del proyecto (la que contiene `settings.gradle.kts`), no la subcarpeta `app/`, y usa **Sync Project with Gradle Files**. El build también registra esa tarea como compatibilidad (KTIJ-35330).
- Si Android Studio falla en `:app:compileDebugJavaWithJavac` / `JdkImageTransform` con `jlink.exe` y `ModuleTarget is malformed: platformString missing delimiter: android`, es que usa JBR 21 y AGP 8.2 no lo soporta. `gradle.properties` fuerza JDK 17; si tu Android Studio sigue fallando, ajusta la ruta o cambia **Settings > Build, Execution, Deployment > Build Tools > Gradle > Gradle JDK** a un JDK 17. Luego **Sync Project with Gradle Files** y **Build > Clean Project**.
- Las advertencias de Room sobre columnas no usadas y `exportSchema` no son errores; el build completó. Si quieres un log más limpio, anota los DAO con `@RewriteQueriesToDropUnusedColumns` y pon `exportSchema = false` en `@Database`.
- Los iconos de ejercicios son JPG. Si los renombras a `.png` sin convertirlos, AAPT falla al compilar la release; se resolvió renombrando los archivos y manteniendo los mismos nombres de recurso.

## Firebase Auth (Google)

El botón de Google usa Credential Manager + Firebase Auth. El build lee `app/google-services.json` y mete el cliente OAuth tipo web (`client_type: 3`) en `BuildConfig.DEFAULT_WEB_CLIENT_ID`; no hay que editar strings a mano. Desde 2.5.1 elige el cliente del package `com.example.gymtracker`, no el primero del JSON, para que funcione aunque el archivo incluya varias apps.

Estado:
- Google: configurado con el cliente OAuth tipo web del JSON actual. 2.5.1 ya no muestra error de web client; en el emulador no hay cuenta Google, así que aparece "No credentials available". Con una cuenta Google en el dispositivo debe completarse el flujo, pero no lo he probado con una cuenta real.
- Email/contraseña: sigue siendo local para no romper cuentas existentes.
- Firestore/sincronización: no incluido; los datos quedan en la base local y en la copia de seguridad de Android.

El JSON actual ya incluye un cliente OAuth tipo web y el build lo usa. Si regeneras el JSON, repite estos pasos:
1. Project settings > tu app Android > add fingerprint. Añade el SHA-1/256; obténlos con `.\gradlew.bat signingReport` desde la raíz del proyecto.
2. Project settings > tu app Android > descargar `google-services.json` y reemplazar `app/google-services.json`. El JSON debe incluir un `oauth_client` con `client_type: 3` y el package `com.example.gymtracker`.
3. Sync Project with Gradle Files y rebuild. El build tomará el web client ID automáticamente.

Notas:
- `google-services.json` está en `.gitignore`; no lo subas al repo público.
- Se usó Firebase BoM 32.7.0 para compatibilidad con Kotlin 1.9.21. BoM 34.12.0 trae Firebase Auth 24.0.1 compilado con metadata Kotlin 2.1 y falla con este proyecto; si quieres 34.x, sube Kotlin y el Compose compiler a 2.x juntos.

## Qué incluye

- Tema oscuro por defecto y modo claro opcional desde Perfil.
- Tipografías y colores de la interfaz actual: Anton, Manrope y JetBrains Mono; paleta Ink/Ocre/Lima/Hueso.
- Registro de series con peso, repeticiones y series.
- **Cuentas**: registro e inicio de sesión con correo y contraseña, o con Google vía Firebase Auth/Credential Manager. El perfil guarda nombre, peso, altura y objetivo, y permite cerrar sesión.
- **Copia de seguridad**: la base de datos y las preferencias quedan incluidas en la copia de seguridad de Android. Con la copia activada y cuenta de Google, el sistema puede restaurar tus entrenamientos y rangos al reinstalar.
- **Rango por máquina**: al registrar una serie ves tu posición en ese ejercicio dentro del grupo seleccionado, con los RP de la semana y tu peso máximo.
- Registro en vivo: la posición se actualiza mientras cambias peso/repeticiones/series, antes de guardar.
- Rutinas, progreso y una pestaña Ranked con ligas/escuadras por códigos.
- El cálculo de RP es `peso × repeticiones × series` de la semana, igual que el ranking general.

Los amigos comparten su código semanal y tú lo agregas al grupo. El ranking es local, por semana y por grupo; los datos de la cuenta quedan guardados en el teléfono y no hay sincronización automática entre dispositivos. Si no hay grupo o nadie más tiene ese ejercicio, la app no inventa una posición: te lo indica.

## Compilar desde cero

Requisitos:

- JDK 17.
- Android SDK con `compileSdk 34`.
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
