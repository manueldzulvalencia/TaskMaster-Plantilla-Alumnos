#!/usr/bin/env python3
import argparse, json, sys, shutil, re
from pathlib import Path
from datetime import datetime
import xml.etree.ElementTree as ET
HERE=Path(__file__).resolve().parent
ROOT=HERE.parent.parent
MAIN=ROOT/'app/src/main'
PKG=MAIN/'java/com/itcancun/mjdzul/taskmaster'
UI=PKG/'TaskMasterS20.kt'
MAN=MAIN/'AndroidManifest.xml'
ACT=PKG/'AcercaS29Activity.kt'
DATA=MAIN/'assets/s29_acerca.json'
IDENT=MAIN/'res/values/tm20_identidad.xml'
NAME='com.itcancun.mjdzul.taskmaster.AcercaS29Activity'
NS='{http://schemas.android.com/apk/res/android}'
ENTRY='        opcion("Acerca de", "ⓘ") { host.startActivity(Intent(host, AcercaS29Activity::class.java)) } // S29-ACERCA'

def plan():
    for p in (UI, MAN, IDENT, PKG/'EstiloS24.kt', PKG/'WebServiceS28Activity.kt'):
        if not p.is_file(): raise ValueError(f'Falta {p.relative_to(ROOT)}. Requiere S28.')
    ui=UI.read_text(encoding='utf-8')
    anchors=[line for line in ui.splitlines() if '// S28-WEBSERVICES' in line and 'WebServiceS28Activity::class.java' in line]
    if len(anchors)!=1: raise ValueError('Menú S28 incompatible.')
    if '// S29-ACERCA' not in ui:
        if 'AcercaS29Activity' in ui: raise ValueError('Entrada Acerca de previa incompatible.')
        ui=ui.replace(anchors[0],anchors[0]+'\n'+ENTRY,1)
    elif ui.count(ENTRY)!=1: raise ValueError('Entrada S29 modificada.')
    man=MAN.read_text(encoding='utf-8'); tree=ET.fromstring(man); app=tree.find('application')
    if app is None: raise ValueError('Manifiesto incompatible.')
    found=[a for a in app.findall('activity') if a.get(NS+'name') in (NAME,'.AcercaS29Activity','AcercaS29Activity')]
    if not found:
        if man.count('</application>')!=1: raise ValueError('Cierre de application incompatible.')
        man=man.replace('</application>',f'    <activity android:name="{NAME}" android:exported="false" />\n    </application>',1)
    elif len(found)!=1 or found[0].get(NS+'exported')!='false': raise ValueError('Activity previa incompatible.')
    ET.fromstring(man)
    source=(HERE/'recursos/AcercaS29Activity.kt').read_bytes()
    if ACT.exists() and ACT.read_bytes()!=source: raise ValueError('Activity S29 modificada; no se sobrescribe.')
    identity={s.get('name'):s.text or '' for s in ET.parse(IDENT).getroot().findall('string')}
    return {UI:ui.encode(),MAN:man.encode(),ACT:source},identity

def ask(label, default=''):
    while True:
        val=input(label+(f' [{default}]' if default else '')+': ').strip() or default
        if val and len(val)<=400: return val
        print('Escribe un valor no vacío de hasta 400 caracteres.')

def main():
    parser=argparse.ArgumentParser(); parser.add_argument('--probar',action='store_true'); args=parser.parse_args()
    changes,identity=plan()
    if args.probar: print('OK S29: S28 compatible. No se modificaron archivos.'); return
    old=json.loads(DATA.read_text(encoding='utf-8')) if DATA.exists() else {}
    print('S29 — Acerca de | '+identity.get('tm20_nombre_app',''))
    defaults={'version':'1.0.0','giro':identity.get('tm20_giro',''),'publico':identity.get('tm20_publico','')}
    fields=[('version','Versión del producto'),('descripcion','Descripción'),('giro','Giro'),('problematica','Problemática que resuelve'),('publico','Público objetivo'),('alumno','Nombre completo del alumno'),('unidad','Unidad a la que pertenece')]
    data={key:ask(title,old.get(key,defaults.get(key,''))) for key,title in fields}
    changes[DATA]=(json.dumps(data,ensure_ascii=False,indent=2)+'\n').encode()
    changes={p:d for p,d in changes.items() if not p.exists() or p.read_bytes()!=d}
    originals={p:p.read_bytes() if p.exists() else None for p in changes}
    backup=ROOT/'respaldos'/('S29_'+datetime.now().strftime('%Y%m%d_%H%M%S_%f'))
    for p,original in originals.items():
        if original is not None:
            dst=backup/p.relative_to(ROOT); dst.parent.mkdir(parents=True,exist_ok=True); shutil.copy2(p,dst)
    try:
        for p,d in changes.items(): p.parent.mkdir(parents=True,exist_ok=True); p.write_bytes(d)
    except OSError:
        for p,original in originals.items():
            if original is None: p.unlink(missing_ok=True)
            else: p.write_bytes(original)
        raise
    print('OK S29: abre Más opciones > Acerca de. Datos SQLite intactos.')
if __name__=='__main__':
    try: main()
    except (ValueError,OSError,ET.ParseError,EOFError,KeyboardInterrupt) as e:
        print('ERROR S29:',e,file=sys.stderr); sys.exit(1)
