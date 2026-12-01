#!/usr/bin/env python3
"""S26: instala el icono personal del alumno y el explorador SQLite en S24 unificada.

Uso: python3 actualizaciones/S26/aplicar_s26.py --probar
     python3 actualizaciones/S26/aplicar_s26.py
"""
import argparse
import re
import shutil
import struct
import sys
import xml.etree.ElementTree as ET
from datetime import datetime
from pathlib import Path

HERE = Path(__file__).resolve().parent
ROOT = HERE.parent.parent
MAIN = ROOT / 'app/src/main'
PKG = MAIN / 'java/com/itcancun/mjdzul/taskmaster'
ICON = ROOT / 'personalizacion/icono_app.png'
TARGET_ICON = MAIN / 'res/drawable-nodpi/s26_icon_symbol.png'
EXPLORER = PKG / 'ExplorarSQLiteS26Activity.kt'
MANIFEST = MAIN / 'AndroidManifest.xml'
HUB = PKG / 'MisDatosS24Activity.kt'
ADAPTIVE_DIR = MAIN / 'res/mipmap-anydpi-v26'
FOREGROUND = MAIN / 'res/drawable/s26_icon_foreground.xml'
BACKGROUND = MAIN / 'res/values/s26_icon_background.xml'
LAUNCHER = ADAPTIVE_DIR / 'ic_launcher.xml'
ROUND = ADAPTIVE_DIR / 'ic_launcher_round.xml'
MARK = 'S26-EXPLORADOR-SQLITE'


def png_validado():
    if not ICON.is_file():
        raise ValueError('Falta personalizacion/icono_app.png; sube tu propio PNG de S25.')
    data = ICON.read_bytes()
    if len(data) < 45 or data[:8] != b'\x89PNG\r\n\x1a\n' or data[12:16] != b'IHDR':
        raise ValueError('El archivo debe ser PNG real, no WebP ni JPG renombrado.')
    w, h, depth, color = struct.unpack('>IIBB', data[16:26])
    if w != h or w < 256 or w > 4096 or color not in (4, 6):
        raise ValueError('Usa PNG cuadrado transparente, de 256 a 4096 px, con canal alfa.')
    if depth != 8:
        raise ValueError('Se necesita un PNG de 8 bits por canal.')
    if b'IEND' not in data[-24:]:
        raise ValueError('PNG incompleto o corrupto.')
    return data, w


def preparar():
    data, size = png_validado()
    needed = [HUB, MANIFEST, PKG / 'BaseDatosS24Helper.kt', PKG / 'EstiloS24.kt',
              HERE / 'ExplorarSQLiteS26Activity.kt', MAIN / 'res/values/tm20_identidad.xml']
    for f in needed:
        if not f.is_file():
            raise ValueError('No se encontró ' + str(f.relative_to(ROOT)) + '. Aplica primero la S24 unificada.')
    hub = HUB.read_text(encoding='utf8')
    if 'class MisDatosS24Activity' not in hub:
        raise ValueError('Falta el centro Mis datos de la S24 unificada.')
    if MARK not in hub:
        anchor = '            val info = tarjeta()'
        if anchor not in hub: raise ValueError('El menú Mis datos fue modificado; no puedo añadir el acceso automáticamente.')
        insertion = '''            // S26-EXPLORADOR-SQLITE
            val explora = tarjeta()
            explora.addView(texto("Explorar SQLite", 20f, EstiloS24.texto, true))
            explora.addView(texto("Consulta registros y cantidades sin modificarlos.", 14f, EstiloS24.secundario))
            explora.addView(texto("Ver registros  ›", 14f, primary, true))
            explora.isClickable = true
            explora.isFocusable = true
            explora.setOnClickListener { startActivity(Intent(this, ExplorarSQLiteS26Activity::class.java)) }
            content.addView(explora, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(16) })
'''
        hub = hub.replace(anchor, insertion + anchor, 1)
    manifest = MANIFEST.read_text(encoding='utf8')
    if '.ExplorarSQLiteS26Activity' not in manifest:
        manifest = manifest.replace('</application>',
            '    <activity android:name=".ExplorarSQLiteS26Activity" android:exported="false" />\n    </application>', 1)
    ET.fromstring(manifest)
    res = MAIN / 'res/values/tm20_identidad.xml'
    element = ET.parse(res).getroot()
    candidates = [e.text.strip() for e in element if e.attrib.get('name') == 'tm20_color' and e.text]
    if len(candidates) != 1 or not re.fullmatch(r'#[0-9A-Fa-f]{6}', candidates[0]):
        raise ValueError('Color S20 no válido: revisa tm20_color.')
    color = candidates[0]
    bg = f'''<?xml version="1.0" encoding="utf-8"?>
<resources><color name="s26_icon_color">{color}</color></resources>
'''
    # La capa foreground mantiene el símbolo en la zona segura de 66/108 dp.
    fg = '''<?xml version="1.0" encoding="utf-8"?>
<inset xmlns:android="http://schemas.android.com/apk/res/android"
    android:drawable="@drawable/s26_icon_symbol"
    android:insetLeft="21dp" android:insetTop="21dp"
    android:insetRight="21dp" android:insetBottom="21dp" />
'''
    icon_xml = '''<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@color/s26_icon_color" />
    <foreground android:drawable="@drawable/s26_icon_foreground" />
</adaptive-icon>
'''
    return {TARGET_ICON:data, EXPLORER:(HERE/'ExplorarSQLiteS26Activity.kt').read_bytes(),
            HUB:hub.encode('utf8'), MANIFEST:manifest.encode('utf8'),
            BACKGROUND:bg.encode('utf8'), FOREGROUND:fg.encode('utf8'),
            LAUNCHER:icon_xml.encode('utf8'), ROUND:icon_xml.encode('utf8')}, size, color


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--probar', action='store_true')
    args = p.parse_args()
    try:
        files, size, color = preparar()
        if args.probar:
            print(f'OK S26: PNG {size}x{size}, color {color}, S24 detectada. Sin cambios.')
            return
        changes = {path:contents for path,contents in files.items()
                   if not path.is_file() or path.read_bytes() != contents}
        if changes:
            backup = ROOT / 'respaldos' / ('S26_' + datetime.now().strftime('%Y%m%d_%H%M%S_%f'))
            for path, contents in changes.items():
                if path.exists():
                    target=backup / path.relative_to(ROOT)
                    target.parent.mkdir(parents=True,exist_ok=True)
                    shutil.copy2(path,target)
                path.parent.mkdir(parents=True,exist_ok=True)
                path.write_bytes(contents)
        print(f'S26 aplicada: {len(changes)} archivos nuevos/actualizados.')
        print('Ícono personal y explorador preparados. Compila el APK para verificar en Android.')
    except (ValueError, OSError, ET.ParseError) as exc:
        print('ERROR S26:', exc, file=sys.stderr)
        sys.exit(1)


if __name__ == '__main__': main()
