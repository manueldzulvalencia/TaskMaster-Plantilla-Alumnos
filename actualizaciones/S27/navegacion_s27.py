"""Ajustes mínimos de navegación S27 sobre TaskMaster S24/S26."""

def cambiar(text, old, new, part):
    if text.count(old) != 1:
        raise ValueError('S27: navegación distinta en '+part+'; se detuvo sin sobrescribir cambios.')
    return text.replace(old, new, 1)


def ui(text):
    if '// S27-NAVEGACION-CONSOLIDADA' in text:
        return text
    if '// S24-NAVEGACION-UNIFICADA' not in text:
        raise ValueError('S27 requiere navegación S24 unificada.')
    text=cambiar(text,
      'listOf("⌂" to "Inicio", "☷" to "Mis tareas", "+" to "Nueva tarea", "▤" to "Mis datos")',
      'listOf("⌂" to "Inicio", "☷" to "Mis tareas", "▤" to "Registros", "▥" to "Reportes")', 'barra inferior')
    text=cambiar(text,
      'else if (destino == "Nueva tarea") "Nueva" else if (destino == "Mis datos") "Datos" else destino',
      'else if (destino == "Mis tareas") "Tareas" else destino', 'etiquetas')
    text=cambiar(text,
      '''        } else if (destino == "Mis datos") {
            host.startActivity(Intent(host, MisDatosS24Activity::class.java))
        } else {''',
      '''        } else if (destino == "Registros" || destino == "Mis datos") {
            host.startActivity(Intent(host, MisDatosS24Activity::class.java))
        } else if (destino == "Reportes") {
            host.startActivity(Intent(host, ExplorarSQLiteS26Activity::class.java))
        } else {''', 'destinos')
    menu_start=text.index('        seccion("ORGANIZACIÓN")',text.index('    private fun mostrarMenu()'))
    menu_end=text.index('        raiz.addView(contenedor, FrameLayout.LayoutParams(-1, -1))',menu_start)
    text=text[:menu_start]+'''        // S27-NAVEGACION-CONSOLIDADA: sin duplicar la barra de navegación.
        seccion("MÁS OPCIONES")
        opcion("Nueva tarea", "+") { navegar("Nueva tarea") }
        opcion("Ver JSON", "{}") { mostrarJson() }
        opcion("Exportar datos", "⇩") { host.startActivity(Intent(host, ExportarS21Activity::class.java)) }
        opcion("Centro multimedia", "♫") { host.startActivity(Intent(host, MultimediaS22Activity::class.java)) }
'''+text[menu_end:]
    text=cambiar(text,
      'cuerpo.append(button("▤  Mis datos · SQLite", { navegar("Mis datos") }))',
      'cuerpo.append(button("▤  Administrar registros", { navegar("Registros") }))', 'inicio')
    text=cambiar(text,
      '''    private fun listado() {
        cuerpo.append(text("Mis tareas", 24f, azulOscuro, true)); gap(cuerpo)''',
      '''    private fun listado() {
        cuerpo.append(text("Mis tareas", 24f, azulOscuro, true)); gap(cuerpo)
        cuerpo.append(button("+ Nueva tarea", { navegar("Nueva tarea") })); gap(cuerpo, 14)''', 'crear tarea desde listado')
    text=cambiar(text,
      '''    private fun nueva() {
        cuerpo.append(text("Nueva tarea", 24f, azulOscuro, true)); gap(cuerpo)''',
      '''    private fun nueva() {
        cuerpo.append(text("Nueva tarea", 24f, azulOscuro, true)); gap(cuerpo)
        cuerpo.append(button("‹ Volver a tareas", { navegar("Mis tareas") }, false)); gap(cuerpo, 12)''', 'volver de formulario')
    return text


def hub(text):
    if '// S27-HUB-REGISTROS' in text:
        return text
    text=cambiar(text,'titles.addView(texto("Mis datos", 23f, contrast, true))',
       'titles.addView(texto("Registros", 23f, contrast, true)) // S27-HUB-REGISTROS','cabecera registros')
    text=cambiar(text,
      'content.addView(texto("Administra la información de tu aplicación", 16f, EstiloS24.texto, true))',
      'content.addView(texto("Administra tus registros", 16f, EstiloS24.texto, true))', 'introducción registros')
    begin=text.find('            // S26-EXPLORADOR-SQLITE')
    if begin >= 0:
        end=text.find('            val info = tarjeta()',begin)
        if end<0: raise ValueError('S27: centro SQLite S26 no reconocido')
        text=text[:begin]+text[end:]
    return text
