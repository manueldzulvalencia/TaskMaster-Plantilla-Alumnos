package com.itcancun.mjdzul.taskmaster

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

/** S26: explorador de solo lectura, visualmente coherente con S24 y el color S20. */
class ExplorarSQLiteS26Activity : AppCompatActivity() {
    private lateinit var cuerpo: LinearLayout
    private lateinit var helper: BaseDatosS24Helper
    private var tablaActual: String? = null

    private fun dp(n: Int): Int = (resources.displayMetrics.density * n).toInt()
    private fun nombre(t: String) = t.replace('_', ' ').replaceFirstChar { it.uppercase() }
    private fun txt(s: String, size: Float = 14f, color: Int = EstiloS24.texto, bold: Boolean = false): TextView =
        TextView(this).apply {
            text = s
            textSize = size
            setTextColor(color)
            includeFontPadding = true
            if (bold) setTypeface(null, Typeface.BOLD)
        }
    private fun col(): LinearLayout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    private fun row(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    private fun card(padding: Int = 16): LinearLayout = col().apply {
        background = EstiloS24.forma(this@ExplorarSQLiteS26Activity, Color.WHITE, 17)
        setPadding(dp(padding), dp(padding), dp(padding), dp(padding))
        elevation = dp(2).toFloat()
    }
    private fun addCard(view: View) {
        cuerpo.addView(view, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(14) })
    }
    private fun divider(): View = View(this).apply { setBackgroundColor(Color.rgb(231, 236, 245)) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        helper = BaseDatosS24Helper(this)
        val primary = EstiloS24.primario(this)
        val onPrimary = EstiloS24.contraste(primary)
        val root = col().apply { setBackgroundColor(EstiloS24.fondo) }
        val header = row().apply {
            setBackgroundColor(primary)
            setPadding(dp(10), dp(12), dp(16), dp(14))
        }
        header.addView(txt("‹", 34f, onPrimary, true).apply {
            gravity = Gravity.CENTER
            contentDescription = "Volver a Mis datos"
            setOnClickListener { finish() }
        }, LinearLayout.LayoutParams(dp(48), dp(50)))
        val headerText = col().apply {
            addView(txt(getString(R.string.tm20_nombre_app), 12f, onPrimary))
            addView(txt("Explorar SQLite", 22f, onPrimary, true))
        }
        header.addView(headerText)
        root.addView(header)
        cuerpo = col().apply { setPadding(dp(16), dp(18), dp(16), dp(22)) }
        root.addView(ScrollView(this).apply {
            isFillViewport = true
            addView(cuerpo)
        }, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
    }

    override fun onResume() {
        super.onResume()
        mostrar()
    }

    private fun mostrar() {
        cuerpo.removeAllViews()
        val primary = EstiloS24.primario(this)
        val secondary = EstiloS24.secundario
        try {
            val relation = helper.relacion()
            val tablas = listOf(relation.padre, relation.hija)
            val database = helper.readableDatabase
            val totals = tablas.associateWith { tabla ->
                database.rawQuery("SELECT COUNT(*) FROM \"${helper.seguro(tabla)}\"", null).use { cursor ->
                    if (cursor.moveToFirst()) cursor.getInt(0) else 0
                }
            }
            val total = totals.values.sum()
            cuerpo.addView(txt("Tus datos, de un vistazo", 19f, EstiloS24.texto, true))
            cuerpo.addView(txt("Consulta la información guardada sin modificarla.", 13f, secondary).apply {
                setPadding(0, dp(4), 0, dp(16))
            })

            // Resumen: dos tarjetas con cantidades y barras, sin gráficos ficticios.
            val overview = card()
            val overviewTitle = row()
            overviewTitle.addView(txt("Resumen de la base", 17f, EstiloS24.texto, true),
                LinearLayout.LayoutParams(0, -2, 1f))
            overviewTitle.addView(txt("$total en total", 12f, primary, true))
            overview.addView(overviewTitle)
            val max = (totals.values.maxOrNull() ?: 0).coerceAtLeast(1)
            for (t in tablas) {
                val line = row().apply { setPadding(0, dp(14), 0, dp(5)) }
                line.addView(txt(nombre(t), 13f, EstiloS24.texto, true), LinearLayout.LayoutParams(0, -2, 1f))
                line.addView(txt("${totals[t] ?: 0} registros", 12f, secondary))
                overview.addView(line)
                val track = row().apply {
                    minimumHeight = dp(10)
                    background = EstiloS24.forma(this@ExplorarSQLiteS26Activity, EstiloS24.suave(primary), 6)
                }
                val value = totals[t] ?: 0
                if (value > 0) track.addView(View(this).apply {
                    background = EstiloS24.forma(this@ExplorarSQLiteS26Activity, primary, 6)
                }, LinearLayout.LayoutParams(0, dp(10), value.toFloat()))
                track.addView(View(this), LinearLayout.LayoutParams(0, dp(10), (max - value).toFloat()))
                overview.addView(track, LinearLayout.LayoutParams(-1, dp(10)))
            }
            addCard(overview)

            // Selector de tablas: controles de aspecto táctil y estado seleccionado.
            val selected = tablaActual?.takeIf { it in tablas } ?: relation.padre
            val selector = card()
            selector.addView(txt("Selecciona una tabla", 17f, EstiloS24.texto, true))
            selector.addView(txt("Elige cuál deseas consultar.", 12f, secondary).apply {
                setPadding(0, dp(4), 0, dp(12))
            })
            for (t in tablas) {
                val active = t == selected
                val item = row().apply {
                    background = EstiloS24.forma(this@ExplorarSQLiteS26Activity,
                        if (active) EstiloS24.suave(primary) else Color.rgb(247, 249, 252), 12,
                        if (active) primary else Color.rgb(227, 233, 241))
                    setPadding(dp(13), dp(13), dp(12), dp(13))
                    isClickable = true
                    isFocusable = true
                    contentDescription = "Consultar tabla ${nombre(t)}"
                    setOnClickListener { tablaActual = t; mostrar() }
                }
                val label = col()
                label.addView(txt(nombre(t), 15f, EstiloS24.texto, true))
                label.addView(txt("${totals[t] ?: 0} registros", 12f, secondary))
                item.addView(label, LinearLayout.LayoutParams(0, -2, 1f))
                item.addView(txt(if (active) "✓" else "›", 22f, primary, true))
                selector.addView(item, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) })
            }
            addCard(selector)

            // Registros: tarjetas independientes con nombres de columna y valores legibles.
            val records = helper.registros(selected)
            val columns = helper.columnas(selected)
            val detail = card()
            val header = row()
            header.addView(txt(nombre(selected), 19f, EstiloS24.texto, true),
                LinearLayout.LayoutParams(0, -2, 1f))
            header.addView(txt("${records.size} registros", 12f, primary, true))
            detail.addView(header)
            detail.addView(txt("${columns.size} campos · Solo lectura", 12f, secondary).apply {
                setPadding(0, dp(5), 0, dp(14))
            })
            if (records.isEmpty()) {
                val empty = txt("Todavía no hay registros en esta tabla. Agrega uno desde su CRUD.", 14f, secondary)
                empty.setPadding(dp(12), dp(14), dp(12), dp(14))
                empty.background = EstiloS24.forma(this, EstiloS24.fondo, 12)
                detail.addView(empty)
            } else {
                for ((index, record) in records.take(40).withIndex()) {
                    val item = col().apply {
                        background = EstiloS24.forma(this@ExplorarSQLiteS26Activity,
                            Color.rgb(247, 249, 253), 12, Color.rgb(231, 236, 245))
                        setPadding(dp(13), dp(12), dp(13), dp(12))
                    }
                    item.addView(txt("REGISTRO ${index + 1}", 11f, primary, true).apply {
                        letterSpacing = 0.07f
                        setPadding(0, 0, 0, dp(8))
                    })
                    for ((i, column) in columns.withIndex()) {
                        val field = row().apply { setPadding(0, dp(4), 0, dp(4)) }
                        field.addView(txt(nombre(column.nombre), 12f, secondary),
                            LinearLayout.LayoutParams(dp(104), -2))
                        field.addView(txt(record[column.nombre]?.toString() ?: "—", 14f,
                            EstiloS24.texto, i == 0), LinearLayout.LayoutParams(0, -2, 1f))
                        item.addView(field)
                    }
                    detail.addView(item, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(9) })
                }
                if (records.size > 40) detail.addView(txt(
                    "Se muestran 40 de ${records.size} registros.", 12f, secondary))
            }
            addCard(detail)
            cuerpo.addView(txt("SQLite · taskmaster_s24.db · Consulta de solo lectura", 11f, secondary).apply {
                gravity = Gravity.CENTER
                setPadding(0, dp(4), 0, dp(4))
            })
        } catch (e: Exception) {
            val problem = card()
            problem.addView(txt("No fue posible consultar SQLite", 17f, EstiloS24.texto, true))
            problem.addView(txt(e.message ?: "Error desconocido", 13f, secondary))
            addCard(problem)
        }
    }
}
