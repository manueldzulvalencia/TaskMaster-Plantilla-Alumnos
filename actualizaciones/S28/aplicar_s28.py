#!/usr/bin/env python3
"""S28: añade consulta HTTP GET sin modificar SQLite ni la navegación inferior."""
import argparse
import shutil
import sys
import re
import xml.etree.ElementTree as ET
from datetime import datetime
from pathlib import Path

HERE = Path(__file__).resolve().parent
ROOT = HERE.parent.parent
MAIN = ROOT / 'app/src/main'
PKG = MAIN / 'java/com/itcancun/mjdzul/taskmaster'
UI = PKG / 'TaskMasterS20.kt'
MANIFEST = MAIN / 'AndroidManifest.xml'
ACTIVITY = PKG / 'WebServiceS28Activity.kt'
NS = '{http://schemas.android.com/apk/res/android}'
MARK = '// S28-WEBSERVICES'
ANCHOR = '        opcion("Centro multimedia", "♫") { host.startActivity(Intent(host, MultimediaS22Activity::class.java)) }'
ENTRY = '        opcion("WebServices", "↗") { host.startActivity(Intent(host, WebServiceS28Activity::class.java)) } '+MARK
NAME = 'com.itcancun.mjdzul.taskmaster.WebServiceS28Activity'


def plan():
    for file in (UI, MANIFEST, PKG/'S27Animaciones.kt', PKG/'EstiloS24.kt', PKG/'ExplorarSQLiteS26Activity.kt'):
        if not file.is_file():
            raise ValueError(f'Falta {file.relative_to(ROOT)}. Instala S27 consolidada primero.')
    ui = UI.read_text(encoding='utf8')
    if '// S27-NAVEGACION-CONSOLIDADA' not in ui:
        raise ValueError('No se encontró la navegación consolidada S27.')
    if MARK not in ui:
        if ui.count(ANCHOR) != 1 or 'WebServiceS28Activity' in ui:
            raise ValueError('Menú S27 incompatible; no se realizaron cambios.')
        ui = ui.replace(ANCHOR, ANCHOR+'\n'+ENTRY, 1)
    elif ui.count(ENTRY) != 1:
        raise ValueError('Entrada S28 modificada; revisar antes de continuar.')
    manifest = MANIFEST.read_text(encoding='utf8')
    tree = ET.fromstring(manifest)
    if tree.tag != 'manifest' or tree.find('application') is None:
        raise ValueError('Manifiesto incompatible.')
    if not any(p.get(NS+'name') == 'android.permission.INTERNET' for p in tree.findall('uses-permission')):
        matches = list(re.finditer(r'<application(?=\s|>)', manifest))
        if len(matches) != 1: raise ValueError('No se encontró una inserción segura del permiso.')
        pos = matches[0].start()
        manifest = manifest[:pos]+'<uses-permission android:name="android.permission.INTERNET" />\n    '+manifest[pos:]
    found = [a for a in tree.find('application').findall('activity') if a.get(NS+'name') in (NAME, '.WebServiceS28Activity', 'WebServiceS28Activity')]
    if not found:
        if manifest.count('</application>') != 1: raise ValueError('No se encontró cierre único de application.')
        manifest = manifest.replace('</application>', f'    <activity android:name="{NAME}" android:exported="false" />\n    </application>', 1)
    elif len(found) != 1 or found[0].get(NS+'exported') != 'false':
        raise ValueError('Declaración previa de Activity S28 incompatible.')
    ET.fromstring(manifest)
    source = (HERE/'recursos/WebServiceS28Activity.kt').read_bytes()
    if ACTIVITY.exists() and ACTIVITY.read_bytes() != source:
        raise ValueError('La Activity S28 existente fue modificada; no se sobrescribe.')
    return {UI:ui.encode('utf8'), MANIFEST:manifest.encode('utf8'), ACTIVITY:source}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--probar', action='store_true', help='Validar sin escribir archivos')
    args = parser.parse_args()
    try:
        changes = {p:d for p,d in plan().items() if not p.exists() or p.read_bytes()!=d}
        if args.probar:
            print('OK S28: requisitos detectados. Archivos a actualizar:', len(changes)); return
        if changes:
            backup = ROOT/'respaldos'/('S28_'+datetime.now().strftime('%Y%m%d_%H%M%S_%f'))
            originals = {p:p.read_bytes() if p.exists() else None for p in changes}
            for p, original in originals.items():
                if original is not None:
                    dst = backup/p.relative_to(ROOT); dst.parent.mkdir(parents=True, exist_ok=True); shutil.copy2(p,dst)
            try:
                for p,d in changes.items(): p.write_bytes(d)
            except OSError:
                for p,original in originals.items():
                    if original is None: p.unlink(missing_ok=True)
                    else: p.write_bytes(original)
                raise
        print(f'S28 aplicada: {len(changes)} archivos nuevos/actualizados.')
        print('Abre Más opciones > WebServices. SQLite y personalización sin cambios.')
    except (ValueError, OSError, ET.ParseError) as exc:
        print('ERROR S28:', exc, file=sys.stderr); sys.exit(1)

if __name__ == '__main__': main()
