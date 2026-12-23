# GymTracker

<p align="center">
  <img src="docs/media/icon.png" alt="Icono de GymTracker" width="160">
</p>

<h1 align="center">GymTracker</h1>

<p align="center">App para Android para anotar tus series y ver cómo avanza tu progreso. Los datos se guardan en el teléfono.</p>

<p align="center">
  <a href="https://github.com/luisnzx/GymTracker/releases"><img src="https://img.shields.io/github/v/release/luisnzx/GymTracker?include_prereleases&label=versi%C3%B3n&color=0D0D0F" alt="Versión"></a>
  <a href="https://github.com/luisnzx/GymTracker/releases"><img src="https://img.shields.io/badge/Android-8.0%2B%20API%2026--36-0D0D0F" alt="Android 8.0 o superior"></a>
  <a href="https://github.com/luisnzx/GymTracker"><img src="https://img.shields.io/badge/Kotlin-1.9.24-0D0D0F" alt="Kotlin 1.9.24"></a>
  <a href="https://github.com/luisnzx/GymTracker"><img src="https://img.shields.io/badge/Compose-Material%203-0D0D0F" alt="Jetpack Compose con Material 3"></a>
</p>

<p align="center">
  <a href="https://github.com/luisnzx/GymTracker/releases/download/latest-beta/GymTracker-latest.apk"><img src="https://img.shields.io/badge/Descargar_%C3%BAltimo_APK-C8F135?style=for-the-badge&labelColor=0D0D0F&textColor=0D0D0F" alt="Descargar el último APK"></a>
</p>

<p align="center">
  <a href="https://github.com/luisnzx/GymTracker/releases">Releases</a>
  ·
  <a href="https://luisnzx.github.io/GymTracker/privacy.html">Privacidad</a>
  ·
  <a href="https://luisnzx.github.io/GymTracker/terms.html">Términos</a>
  ·
  <a href="https://luisnzx.github.io/GymTracker/delete-account.html">Eliminar cuenta</a>
  ·
  <a href="https://luisnzx.github.io/GymTracker/licenses.html">Licencias</a>
</p>

<p align="center">
  <img src="docs/media/demo.gif" alt="Demostración de GymTracker" width="360">
</p>

<p align="center">
  <img src="docs/media/home.png" width="18%" alt="Pantalla de inicio">
  <img src="docs/media/workout.png" width="18%" alt="Sesión de entrenamiento">
  <img src="docs/media/progress.png" width="18%" alt="Progreso">
  <img src="docs/media/layouts.png" width="18%" alt="Diseño y estructura">
</p>

<!-- detail.png no se incluye: no se capturó una hoja de detalle de ejercicio -->

## Qué hace

- Anotas series con peso, repeticiones y número de series. La app calcula el volumen y lo muestra en Progreso.
- Al crear tu plan te pregunta por objetivo, experiencia y cuántos días entrena. Después puedes cambiarlo desde Perfil.
- Progreso incluye volumen semanal, récords personales, series efectivas, medidas corporales y una comparación con el período anterior.
- Puedes importar y exportar CSV para mover tus datos fuera de la app o traerlos de otro sitio.
- Hay un widget de Inicio para ver el volumen de la semana sin abrir la app.
- Puedes registrar una serie hablando. La app usa el reconocimiento de voz del sistema (SpeechRecognizer) y no incluye un modelo de voz propio.
- Health Connect se usa solo para leer pasos y todo ocurre en el teléfono.
- Hay cuatro estructuras: Clásico, Editorial, Compacto y Enfoque. Cambian cómo se ve una sesión y algunos detalles se ajustan a mano.
- Cinco temas, cada uno con versión clara y oscura.
- La notificación de descanso empieza cuando terminas una serie.
- La app está en español e inglés.
- Las series viven en una base Room local. El sincronizado con Firebase es opcional: si no inicias sesión, la app funciona igual.

## Instalar en Android

<p align="center">
  <img src="docs/media/download-qr.png" alt="Código QR para descargar el APK de GymTracker" width="240">
</p>

1. Abre el enlace de descarga en el teléfono y deja que termine.
2. Si Android pide permiso para instalar apps de orígenes desconocidos, actívalo para la app que estás usando, el navegador o el gestor de archivos. Es un permiso del sistema, no de GymTracker.
3. Abre el archivo. Play Protect puede avisar que el archivo no viene de Play Store; si confías en la fuente, permite la instalación.
4. Si instalas una versión firmada sobre una de depuración, o al revés, desinstala la primera antes. Son firmas distintas y Android no las actualiza una sobre otra.
5. Esto es una beta: puede tener fallos y el archivo se reemplaza en cada publicación.

Cuando salga una versión estable, el enlace será `https://github.com/luisnzx/GymTracker/releases/latest/download/GymTracker-latest.apk`. Mientras tanto, usa la URL de `latest-beta`.

## Cómo está hecha

- Kotlin y Jetpack Compose con Material 3.
- Room guarda las series en el teléfono. Firebase Auth y Firestore son opcionales y solo se usan si inicias sesión.
- La app funciona sin conexión y puedes entrenar con datos locales aunque no sincronices nada.

## Tus datos

- Peso, altura y edad son datos de salud. La app pide permiso para guardarlos. Si lo quitas, borra esos datos y deja tu cuenta y tus series.
- Con correo y contraseña los datos se guardan en el teléfono. Con Google también puedes sincronizar entrenamientos.
- No hay anuncios ni analítica y la app no vende datos.
- Si desinstallas la app, los datos locales que no estuvieran sincronizados se pierden.
- Puedes eliminar tu cuenta y tus datos desde la app o en la web.
- Es para personas de 16 años o más.

## Si algo falla

Si "Continuar con Google" no funciona, prueba la última versión y otra cuenta. Si sigue igual, abre un issue con el teléfono, la versión de Android y qué hiciste. No pongas ahí datos personales o de salud. Si el APK no se instala o la app no abre, comprueba que es la última versión y que el teléfono tiene Android 8.0 o más. Cuantos más detalles, antes se puede arreglar.

## Licencia

El repositorio no incluye un archivo LICENSE para el código de la app. Las licencias de las librerías de terceros están en [licenses.html](https://luisnzx.github.io/GymTracker/licenses.html).