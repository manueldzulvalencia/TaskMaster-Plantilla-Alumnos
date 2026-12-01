package com.itcancun.mjdzul.taskmaster

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

/** Visor de solo lectura de la MISMA base de datos usada por los CRUD de S24. */
class ExplorarSQLiteS26Activity : AppCompatActivity() {
    private lateinit var cuerpo: LinearLayout
    private lateinit var helper: BaseDatosS24Helper
    private var tablaActual: String? = null
    private fun dp(n: Int) = (resources.displayMetrics.density * n).toInt()
    private fun etiqueta(s: String, tam: Float = 15f, color: Int = EstiloS24.texto, negrita: Boolean = false) =
        TextView(this).apply {
            text = s; textSize = tam; setTextColor(color)
            if (negrita) setTypeface(null, Typeface.BOLD)
        }
    private fun bloque(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = EstiloS24.forma(this@ExplorarSQLiteS26Activity, Color.WHITE, 16,
            EstiloS24.suave(EstiloS24.primario(this@ExplorarSQLiteS26Activity)))
        setPadding(dp(15), dp(15), dp(15), dp(15))
        elevation = dp(2).toFloat()
    }
    private fun agregar(b: LinearLayout) {
        cuerpo.addView(b, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(14) })
    }
    private fun nombre(tabla: String) = tabla.replace('_', ' ').replaceFirstChar { it.uppercase() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        helper = BaseDatosS24Helper(this)
        val color = EstiloS24.primario(this)
        val raiz = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(EstiloS24.fondo)
        }
        val cabecera = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(color)
            setPadding(dp(12), dp(12), dp(12), dp(12))
        }
        cabecera.addView(etiqueta("‹", 34f, EstiloS24.contraste(color), true).apply {
            gravity = Gravity.CENTER
            contentDescription = "Volver a Mis datos"
            setOnClickListener { finish() }
        }, LinearLayout.LayoutParams(dp(45), dp(48)))
        val titles = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        titles.addView(etiqueta(getString(R.string.tm20_nombre_app), 12f, EstiloS24.contraste(color)))
        titles.addView(etiqueta("Explorar SQLite", 22f, EstiloS24.contraste(color), true))
        cabecera.addView(titles)
        raiz.addView(cabecera)
        cuerpo = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(18), dp(16), dp(20))
        }
        val scroller = ScrollView(this)
        scroller.addView(cuerpo)
        raiz.addView(scroller, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(raiz)
    }

    override fun onResume() {
        super.onResume()
        mostrar()
    }

    private fun mostrar() {
        cuerpo.removeAllViews()
        val primario = EstiloS24.primario(this)
        try {
            val relacion = helper.relacion()
            val tablas = listOf(relacion.padre, relacion.hija)
            val cantidades = tablas.associateWith { t ->
                helper.readableDatabase.rawQuery("SELECT COUNT(*) FROM \"${helper.seguro(t)}\"", null).use { c ->
                    if (c.moveToFirst()) c.getInt(0) else 0
                }
            }
            cuerpo.addView(etiqueta("Tus registros, sin modificarlos", 16f, EstiloS24.texto, true).apply {
                setPadding(0, 0, 0, dp(12))
            })
            val resumen = bloque()
            resumen.addView(etiqueta("Registros por tabla", 18f, EstiloS24.texto, true))
            val maximo = (cantidades.values.maxOrNull() ?: 0).coerceAtLeast(1)
            for (tabla in tablas) {
                val fila = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
                    setPadding(0, dp(12), 0, 0)
                }
                fila.addView(etiqueta(nombre(tabla), 13f).apply { maxLines = 2 },
                    LinearLayout.LayoutParams(dp(110), -2))
                val carril = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    setBackgroundColor(EstiloS24.suave(primario))
                    minimumHeight = dp(17)
                }
                val n = cantidades[tabla] ?: 0
                if (n > 0) {
                    carril.addView(LinearLayout(this).apply { setBackgroundColor(primario) },
                        LinearLayout.LayoutParams(0, dp(17), n.toFloat()))
                }
                carril.addView(LinearLayout(this),
                    LinearLayout.LayoutParams(0, dp(17), (maximo - n).coerceAtLeast(0).toFloat()))
                fila.addView(carril, LinearLayout.LayoutParams(0, dp(17), 1f))
                fila.addView(etiqueta("  $n", 14f, primario, true))
                resumen.addView(fila)
            }
            agregar(resumen)
            val selector = bloque()
            selector.addView(etiqueta("Selecciona una tabla", 17f, EstiloS24.texto, true))
            for (t in tablas) {
                val fila = etiqueta("${nombre(t)}   (${cantidades[t] ?: 0} registros)   ›", 15f, primario, true).apply {
                    setPadding(0, dp(14), 0, dp(8))
                    setOnClickListener { tablaActual = t; mostrar() }
                    isClickable = true; isFocusable = true
                }
                selector.addView(fila)
            }
            agregar(selector)
            val seleccionada = tablaActual?.takeIf { it in tablas } ?: relacion.padre
            val registros = helper.registros(seleccionada)
            val columnas = helper.columnas(seleccionada)
            val detalle = bloque()
            detalle.addView(etiqueta(nombre(seleccionada), 19f, EstiloS24.texto, true))
            detalle.addView(etiqueta(columnas.joinToString(" · ") { it.nombre + ": " + it.tipo },
                12f, EstiloS24.secundario).apply { setPadding(0, dp(8), 0, dp(8)) })
            if (registros.isEmpty()) {
                detalle.addView(etiqueta("Sin registros. Abre el CRUD de esta tabla para añadir uno.", 14f))
            } else {
                for (registro in registros.take(40)) {
                    val texto = columnas.joinToString("\n") { col ->
                        "${col.nombre}: ${registro[col.nombre] ?: "NULL"}"
                    }
                    detalle.addView(etiqueta(texto, 14f).apply {
                        setPadding(dp(10), dp(10), dp(10), dp(10))
                        background = EstiloS24.forma(this@ExplorarSQLiteS26Activity,
                            EstiloS24.fondo, 10)
                    }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(9) })
                }
                if (registros.size > 40) detalle.addView(etiqueta(
                    "Se muestran los primeros 40 de ${registros.size} registros.", 12f, EstiloS24.secundario))
            }
            agregar(detalle)
            cuerpo.addView(etiqueta("Solo lectura · Base: taskmaster_s24.db", 12f, EstiloS24.secundario))
        } catch (e: Exception) {
            cuerpo.addView(etiqueta("No fue posible consultar SQLite: ${e.message ?: "Error desconocido"}", 15f))
        }
    }
}
