# GymTracker 3.4.0 — training tools

## Nuevas funciones

- **Descanso en segundo plano**: al guardar una serie arranca un temporizador de descanso que
  sigue corriendo con la app cerrado, con notificación y cuenta atrás visible. Se puede omitir
  desde la notificación o desde la propia diálogo. Duración por defecto: 90 s.
- **Última sesión completa**: al abrir un ejercicio se precargan el peso, el número de series y las
  repeticiones de la última vez, no solo el peso.
- **Herramientas de serie** en la diálogo del ejercicio: cálculo de discos por lado (barra de 20 kg),
  rampa de calentamiento 40/60/80 % y sugerencia de subir peso cuando llegas al tope de reps.
- **Copia de seguridad CSV**: exportar todas las series a un archivo (botón "Exportar CSV") y
  restaurar una copia ("Importar CSV"), ignorando duplicados exactos. Está en Perfil.

## Sin cambios

- 63 ejercicios, una imagen cada uno, formato 900 x 900 con 30 px de fondo blanco.
- Firma, tamaños y flujo de Google/Firestore sin cambios.

## Notas

- El temporizador usa un servicio en primer plano; si el sistema mata el servicio, la cuenta
  atrás puede detenerse. No afecta al registro de series.
- La importación espera el CSV exportado por esta misma versión (encabezado y comillas correctas).
