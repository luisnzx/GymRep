# GymTracker 3.6.0

## Salud y pasos

- Integración con Health Connect para leer pasos de los últimos 7 días. Si Health Connect no está disponible o no hay permiso, la app muestra ese estado en lugar de ceros.
- Estimador de gasto con Mifflin-St Jeor: peso, altura, edad (16+), sexo y nivel de actividad. Muestra IMC, gasto estimado, objetivo y rango de proteína.
- Los valores se presentan como estimaciones con una nota de que no son consejo médico.
- Consenso explícito para datos de salud (art. 9.2.a RGPD). Retirar el consentimiento borra peso, altura, edad, sexo y actividad del teléfono y no los vuelve a subir a Firebase.
- Regla de 16+ aplicada al guardar, al restaurar y al sincronizar.
- Tarjeta "Salud y pasos" en el perfil con el estimador y los pasos del día/7 días cuando hay permiso.

## Copia completa JSON

- Nueva opción "Exportar JSON" / "Importar JSON" junto a CSV.
- El JSON incluye perfil, ejercicios y series de entrenamiento.
- Los datos de salud solo se incluyen si hay consentimiento; al importar no se re-consente automáticamente. Si la cuenta actual no tiene consentimiento, la salud se omite y se avisa.
- El CSV sigue disponible para compatibilidad.

## Sesión y mensajes

- Al guardar una serie se muestra volumen y series completadas.
- Al guardar el perfil se informa si subiste, bajaste o mantuviste peso frente al último registro.

## Notas

- Versión 3.6.0 (versionCode 38), compilada en modo debug para pruebas en emulador.
- Health Connect requiere un proveedor compatible en el dispositivo; el emulador de pruebas no tiene datos de pasos, así que el flujo real de lectura no se pudo validar allí.
- Build firmado en debug. Para Play se necesita el build firmado con la clave de publicación.
