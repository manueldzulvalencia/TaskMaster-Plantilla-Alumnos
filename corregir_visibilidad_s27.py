#!/usr/bin/env python3
"""S27: hace perceptibles las animaciones existentes sin cambiar rutas, SQL ni identidad S20."""
from pathlib import Path
import sys

root = Path('app/src/main')
base = root/'java/com/itcancun/mjdzul/taskmaster'
files = {
    base/'S27Animaciones.kt': [('.setDuration(220L)', '.setDuration(700L)'), ('.setStartDelay(100L).setDuration(230L)', '.setStartDelay(650L).setDuration(500L)')],
    base/'ExplorarSQLiteS26Activity.kt': [('animate().scaleX(1f).setDuration(650L)', 'animate().scaleX(1f).setDuration(1100L)')],
}
for name in ('s27_entrar.xml','s27_salir.xml','s27_volver_entrar.xml','s27_volver_salir.xml'):
    files[root/'res/anim'/name] = [('android:duration="220"','android:duration="500"'), ('12%p','22%p'), ('-6%p','-12%p')]

updates = {}
for file, replacements in files.items():
    if not file.is_file():
        sys.exit(f'No se cambió nada: falta {file}. Instala S27 primero.')
    orig = file.read_text(encoding='utf-8')
    text = orig
    for old, new in replacements:
        if old in text:
            text = text.replace(old, new)
        elif new not in text:
            sys.exit(f'No se cambió nada: no se reconoció {old!r} en {file}.')
    updates[file] = text
for file, content in updates.items():
    if file.read_text(encoding='utf-8') != content:
        file.write_text(content, encoding='utf-8')
print('S27: animaciones más visibles. No se alteraron rutas, SQL ni personalización S20/S25.')
