# S27 — Navegación consolidada + animaciones Android

**Temas:** 3.6 Gráficos y animación; 4.1 Herramientas del Framework.

**Requisitos:** S24 unificada y S26 con `ExplorarSQLiteS26Activity.kt`, Spinner e INNER JOIN. Debe estar presente el ícono S25 y `tm20_identidad.xml` con el color de S20.

## Instalar (una sola actualización)

1. Copia la carpeta `actualizaciones/S27` en el repositorio del alumno o recíbela mediante la plantilla pública.
2. Desde la raíz del repositorio:

```bash
python3 actualizaciones/S27/aplicar_s27.py
./gradlew assembleDebug --no-configuration-cache --no-daemon -Dorg.gradle.java.home=/usr/lib/jvm/msopenjdk-current
mkdir -p versiones
cp app/build/outputs/apk/debug/app-debug.apk versiones/TaskMaster-S27.apk
```

## Qué cambia

- Barra inferior: **Inicio · Tareas · Registros · Reportes**.
- **Tareas:** lista y botón interno «+ Nueva tarea», con regreso al listado. No se pierde el formulario.
- **Registros:** abre `MisDatosS24Activity` y sus dos CRUD con nombres procedentes del SQL S23.
- **Reportes:** abre directamente `ExplorarSQLiteS26Activity` y conserva Spinner, barras e INNER JOIN.
- Menú «☰» para funciones complementarias: Nueva tarea, Ver JSON, Exportar datos y Centro multimedia.
- Inicio animado con el símbolo del ícono S25 y fondo según color S20; transiciones entre Activities; barras animadas en el explorador.

## Mantiene

Nombre y color S20, ícono S25, SQL y registros SQLite, tareas JSON, CRUD, Spinner e INNER JOIN, multimedia y exportación. **No se crea una versión S26.5 independiente.**

La instalación es repetible sin duplicar modificaciones. Ante código fuente incompatible, se detiene antes de escribir. Guarda copias de los archivos modificados en `respaldos/S27_*`.

## Comprobación imprescindible en Android

Abrir la app (ícono inicial), navegar por cuatro apartados, crear/ver una tarea, abrir las dos entidades de Registros, consultar tablas y JOIN desde Reportes y observar la animación del gráfico. Verificar color S20. **No se ha afirmado compilación ni prueba en emulador como realizadas.**
