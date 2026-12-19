# GymTracker 3.5.0 — mejor progreso

## Cambios

- **Progreso por ejercicio con ventana de tiempo**: chips para ver Todo, 7 días o 30 días.
  El gráfico, los resúmenes y las estadísticas usan siempre el mismo periodo.
- **Toque para inspeccionar**: toca cualquier punto del gráfico para ver fecha, mejor peso,
  volumen de ese día y el 1RM estimado (Fórmula de Epley).
- **Estados explícitos**: un solo registro se dibuja como un punto (sin línea) y dice
  "Único registro en este periodo"; sin datos en el periodo muestra un mensaje propio.
- **Resumen de mejora**: "+X kg desde <fecha>" o "Y kg menos que en <fecha>", calculado sobre
  los puntos visibles.
- **1RM por punto**: cada punto del gráfico guarda la estimación de 1 repetición del mejor set
  de ese día, y se muestra al inspeccionar.
- **Gráfico de volumen semanal**: misma altura y colores, ahora con la semana actual destacada
  y el resumen de 8 semanas intacto.

## Sin cambios

- 63 ejercicios y sus imágenes; firma y flujo de Google/Firestore.
- El modelo de datos no cambia: todo se calcula sobre las series ya guardadas.

## Notas

- El 1RM es una estimación a partir de una serie, no una prueba máxima.
- El toque requiere al menos dos puntos; con uno solo no hay gesto.
