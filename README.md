# GymTracker

App de gimnasio para Android. Versión actual: **2.4.0**.

## Instalación

1. Descarga el APK desde la última release (**v2.4.0**) o desde [`apk/GymTracker-2.4.0-google-backup.apk`](apk/GymTracker-2.4.0-google-backup.apk).
2. En Android, permite instalar apps de orígenes desconocidos para la app que estés usando.
3. Abre el APK y espera a que termine la instalación.

SHA-256 del APK actual:

```text
13720b4ca8a8ff8af167d444701964521405acdf48e4dae0e727fa7104f8f0f2
```

El APK es una build **debug** (con el keystore de debug). Está pensada para uso personal y para que tus amigos la instalen directamente. Si el teléfono bloquea la instalación por firma porque ya había una versión anterior, desinstala esa versión y vuelve a instalar; eso borrará los datos locales de la app en el teléfono.

## Qué incluye

- Tema oscuro por defecto y modo claro opcional desde Perfil.
- Tipografías y colores de la interfaz actual: Anton, Manrope y JetBrains Mono; paleta Ink/Ocre/Lima/Hueso.
- Registro de series con peso, repeticiones y series.
- **Cuentas**: registro e inicio de sesión con correo y contraseña, o con la cuenta de Google del dispositivo. El perfil guarda nombre, peso, altura y objetivo, y permite cerrar sesión.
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
