# S26 — Ícono personal + explorador de SQLite

**Requisito:** haber aplicado **S24 unificada** (centro «Mis datos» y CRUD funcional).

## Preparación individual

1. Elige y personaliza un ícono en la S25.
2. Descárgalo como **PNG cuadrado con transparencia**, idealmente 512 × 512 píxeles.
3. Súbelo **a tu propio repositorio**, con el nombre exacto `personalizacion/icono_app.png`. No subas el PNG de otro alumno a la plantilla.
4. Conserva el crédito y vínculo del autor original de Flaticon según la licencia correspondiente.

## Comandos en Codespaces

```bash
git fetch plantilla main
git restore --source=plantilla/main -- actualizaciones/S26/
python3 actualizaciones/S26/aplicar_s26.py --probar
python3 actualizaciones/S26/aplicar_s26.py
./gradlew assembleDebug --no-configuration-cache --no-daemon -Dorg.gradle.java.home=/usr/lib/jvm/msopenjdk-current
```

Prueba el icono en el lanzador y la pantalla **Mis datos → Explorar SQLite**. El explorador lee `taskmaster_s24.db`, la misma base usada por los CRUD de S24; no crea una base nueva ni borra registros. Los nombres de tablas y campos proceden del SQL del alumno. El gráfico muestra el conteo por tabla.

Si necesitas el APK para instalarlo, cópialo temporalmente a `versiones/`, **sin hacer `git add` del APK**; conserva el código en Git y publica binarios finales por Releases cuando corresponda.

## Nota técnica

El proyecto tiene `minSdk 26`, de modo que se usan recursos adaptativos en `mipmap-anydpi-v26`. El ícono es el PNG personal como primer plano y el color principal de S20 como fondo; Android aplica la máscara final. El instalador se puede volver a ejecutar sin duplicar entradas. Requiere que el PNG sea realmente PNG con canal alfa, no WebP renombrado.
