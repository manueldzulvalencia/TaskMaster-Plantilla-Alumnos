# S28 — 4.2 Consumo de WebServices
Requiere S27 consolidada. Agrega WebServices al menú Más opciones, sin cambiar la barra inferior. Utiliza Kotlin, HTTP GET y JSONObject sin dependencias nuevas. Conserva nombre, ícono, color (EstiloS24.primario), SQL, SQLite y demás pantallas. No guarda tareas externas.

Desde la raíz del repositorio:

```bash
python3 actualizaciones/S28/aplicar_s28.py --probar
python3 actualizaciones/S28/aplicar_s28.py
./gradlew assembleDebug --no-configuration-cache --no-daemon -Dorg.gradle.java.home=/usr/lib/jvm/msopenjdk-current
mkdir -p versiones
cp app/build/outputs/apk/debug/app-debug.apk versiones/TaskMaster-S28.apk
```

El instalador verifica los puntos de inserción y guarda respaldos de archivos modificados en respaldos/S28_*. No sobrescribe una Activity S28 modificada. Ejecutarlo nuevamente no duplica entradas. --probar no escribe archivos.

Comprobar en Android: menú Más opciones > WebServices; ID 1 (pendiente), ID 4 (completada), ID 9999 (404 esperado), sin Internet (error); conservar registros anteriores instalando como actualización con la misma firma y applicationId, sin desinstalar ni borrar datos. Capturar una consulta exitosa y una fallida para la bitácora.

El ZIP S27 de referencia contiene instaladores y recursos, no el proyecto Android completo. La compilación y ejecución Android deben verificarse en la plantilla real antes de publicar a alumnos.
