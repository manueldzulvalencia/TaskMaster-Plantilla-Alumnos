#!/usr/bin/env python3
"""S27: integra presentación inicial, transiciones y animación del explorador S26.

Se ejecuta desde la raíz del repositorio:
    python3 actualizaciones/S27/aplicar_s27.py
"""
import argparse
import shutil
import sys
import xml.etree.ElementTree as ET
from datetime import datetime
from pathlib import Path
from navegacion_s27 import ui as plan_ui, hub as plan_hub

HERE = Path(__file__).resolve().parent
ROOT = HERE.parent.parent
MAIN = ROOT / 'app/src/main'
PKG = MAIN / 'java/com/itcancun/mjdzul/taskmaster'
THEMES = MAIN / 'res/values/themes.xml'
EXPLORER = PKG / 'ExplorarSQLiteS26Activity.kt'
UI = PKG / 'TaskMasterS20.kt'
HUB = PKG / 'MisDatosS24Activity.kt'
ACTIVITY = PKG / 'MainActivity.kt'
HELPER = PKG / 'S27Animaciones.kt'
STYLE = MAIN / 'res/values/s27_activity_animations.xml'
MARK_MAIN = '// S27-INICIO-ANIMADO'
MARK_CHART = '// S27-GRAFICO-ANIMADO'
MARK_THEME = '<item name="android:windowAnimationStyle">@style/S27.ActivityTransitions</item>'


def plan():
    prerequisites = [THEMES, EXPLORER, ACTIVITY, UI, HUB, PKG/'EstiloS24.kt',
                     MAIN/'res/drawable-nodpi/s26_icon_symbol.png',
                     MAIN/'res/values/tm20_identidad.xml']
    for file in prerequisites:
        if not file.is_file():
            raise ValueError(f'Falta {file.relative_to(ROOT)}. Instala S26 antes de S27.')

    main = ACTIVITY.read_text(encoding='utf8')
    if MARK_MAIN not in main:
        anchor = 'setContentView(R.layout.activity_main)'
        if main.count(anchor) != 1:
            raise ValueError('MainActivity.kt cambió: no se encontró la inserción segura del inicio animado.')
        main = main.replace(anchor, anchor+'\n        '+MARK_MAIN+'\n        S27Animaciones.mostrarInicio(this)', 1)

    explorer = EXPLORER.read_text(encoding='utf8')
    if MARK_CHART not in explorer:
        anchor = '''if (value > 0) track.addView(View(this).apply {
                    background = EstiloS24.forma(this@ExplorarSQLiteS26Activity, primary, 6)
                }, LinearLayout.LayoutParams(0, dp(10), value.toFloat()))'''
        replacement = '''if (value > 0) track.addView(View(this).apply {
                    background = EstiloS24.forma(this@ExplorarSQLiteS26Activity, primary, 6)
                    // S27-GRAFICO-ANIMADO: el dato no cambia, solo la escala visual.
                    if (android.animation.ValueAnimator.areAnimatorsEnabled()) {
                        scaleX = 0f
                        post {
                            pivotX = 0f
                            animate().scaleX(1f).setDuration(650L).start()
                        }
                    }
                }, LinearLayout.LayoutParams(0, dp(10), value.toFloat()))'''
        if explorer.count(anchor) != 1 or 'class ExplorarSQLiteS26Activity' not in explorer:
            raise ValueError('Explorador S26 diferente del paquete aprobado: se detuvo para no sobrescribir cambios.')
        explorer = explorer.replace(anchor, replacement, 1)

    themes = THEMES.read_text(encoding='utf8')
    if MARK_THEME not in themes:
        if '<style name="Base.Theme.TaskMaster"' not in themes:
            raise ValueError('No se encontró Base.Theme.TaskMaster: no se modifica el tema actual.')
        head = '<style name="Base.Theme.TaskMaster" parent="Theme.Material3.DayNight.NoActionBar">'
        if themes.count(head) != 1:
            raise ValueError('El tema base ha cambiado: no se modificó.')
        themes = themes.replace(head, head+'\n        '+MARK_THEME, 1)

    user_interface = plan_ui(UI.read_text(encoding='utf8'))
    hub_screen = plan_hub(HUB.read_text(encoding='utf8'))
    outputs = {ACTIVITY:main.encode(), EXPLORER:explorer.encode(), THEMES:themes.encode(),
               UI:user_interface.encode(), HUB:hub_screen.encode(),
               HELPER:(HERE/'anim/S27Animaciones.kt').read_bytes(),
               STYLE:(HERE/'anim/s27_activity_animations.xml').read_bytes()}
    for name in ('s27_entrar.xml','s27_salir.xml','s27_volver_entrar.xml','s27_volver_salir.xml'):
        outputs[MAIN/'res/anim'/name] = (HERE/'anim'/name).read_bytes()
    for path, data in outputs.items():
        if path.suffix == '.xml': ET.fromstring(data)
    return outputs


def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--probar', action='store_true', help='Validación ligera sin cambios')
    args=parser.parse_args()
    try:
        outputs=plan()
        changes={p:data for p,data in outputs.items() if not p.is_file() or p.read_bytes()!=data}
        if args.probar:
            print('OK S27: requisitos detectados. Archivos a actualizar:',len(changes))
            return
        if changes:
            backup=ROOT/'respaldos'/('S27_'+datetime.now().strftime('%Y%m%d_%H%M%S_%f'))
            for file,data in changes.items():
                if file.exists():
                    target=backup/file.relative_to(ROOT)
                    target.parent.mkdir(parents=True,exist_ok=True)
                    shutil.copy2(file,target)
                file.parent.mkdir(parents=True,exist_ok=True)
                file.write_bytes(data)
        print(f'S27 aplicada: {len(changes)} archivos nuevos/actualizados.')
        print('Navegación: Inicio, Tareas, Registros, Reportes; menú secundario Más opciones.')
        print('Sin cambios en SQL, datos SQLite, ícono S25 ni color S20.')
        print('Compila el APK y comprueba los tres efectos en Android.')
    except (ValueError, OSError, ET.ParseError) as exc:
        print('ERROR S27:',exc,file=sys.stderr)
        sys.exit(1)

if __name__=='__main__': main()
