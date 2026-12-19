# GymTracker 3.7.0

## Home / sesión

- Nueva tarjeta "Sesión de hoy" en Inicio: abre directamente una rutina de 3 ejercicios (Press de banca, Jalón al pecho, Press de hombros) en lugar de abrir un ejercicio suelto.
- Panel de hoy y esta semana con series y volumen registrado.
- Tarjeta "Última sesión" con fecha, volumen, series y mejor serie.
- El resumen final de una rutina muestra volumen total, series, ejercicios, mejor serie y los ejercicios con nuevo récord. El desglose suma correctamente las series de cada ejercicio.

## Correcciones

- El temporizador de descanso ya no crashea en Android 14+ al arrancar el servicio en primer plano: se declara el tipo `specialUse` y se pasa la categoría correcta a `startForeground`.
- Se mantienen el registro por voz, los cálculos de discos/calentamiento, la posición en Ranked y la sincronización.

## Notas

- Versión 3.7.0 (versionCode 39), compilada en modo debug para pruebas en emulador.
- Build firmado en debug. Para Play se necesita el build firmado con la clave de publicación.
