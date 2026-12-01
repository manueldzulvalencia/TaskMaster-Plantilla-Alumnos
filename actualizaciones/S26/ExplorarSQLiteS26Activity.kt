package com.itcancun.mjdzul.taskmaster

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.HorizontalScrollView
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

/** S26: explorador de solo lectura, visualmente coherente con S24 y el color S20. */
class ExplorarSQLiteS26Activity : AppCompatActivity() {
    private lateinit var cuerpo: LinearLayout
    private lateinit var helper: BaseDatosS24Helper
    private var tablaActual: String? = null
    private var mostrarJoin = false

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

    /** INNER JOIN real: reconoce la clave foránea de S23 sin nombres de tabla fijos. */
    private fun vistaJoin(relacion: RelacionS24, primary: Int, secondary: Int): LinearLayout {
        val panel = card()
        panel.addView(txt("Registros relacionados · INNER JOIN", 17f, EstiloS24.texto, true))
        panel.addView(txt("Relaciona ${nombre(relacion.padre)} con ${nombre(relacion.hija)} usando " +
            "${relacion.hija}.${relacion.columnaHija} = ${relacion.padre}.${relacion.columnaPadre}.",
            12f, secondary).apply { setPadding(0, dp(6), 0, dp(10)) })

        val parentCols = helper.columnas(relacion.padre)
        val childCols = helper.columnas(relacion.hija)
        val allCols = parentCols.map { Triple(relacion.padre, "p", it) } +
            childCols.map { Triple(relacion.hija, "h", it) }
        val p = helper.seguro(relacion.padre)
        val h = helper.seguro(relacion.hija)
        val pk = helper.seguro(relacion.columnaPadre)
        val fk = helper.seguro(relacion.columnaHija)
        val fromClause = "FROM \"$p\" AS p INNER JOIN \"$h\" AS h " +
            "ON p.\"$pk\" = h.\"$fk\""
        val db = helper.readableDatabase
        val count = db.rawQuery("SELECT COUNT(*) $fromClause", null).use { cursor ->
            if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
        panel.addView(txt("$count relaciones encontradas · Solo lectura", 12f, primary, true).apply {
            setPadding(0, 0, 0, dp(10))
        })
        if (allCols.isEmpty()) return panel

        val widths = allCols.map { dp(if (it.third.pk) 118 else 178) }
        val totalWidth = widths.sum()
        val grid = col()
        val heading = row().apply {
            background = EstiloS24.forma(this@ExplorarSQLiteS26Activity, primary, 10)
        }
        for ((i, meta) in allCols.withIndex()) {
            val (tabla, _, column) = meta
            val role = when {
                column.pk -> " · PK"
                tabla == relacion.hija && column.nombre == relacion.columnaHija -> " · FK"
                else -> ""
            }
            heading.addView(txt("${nombre(tabla)}\n${column.nombre}$role", 12f,
                EstiloS24.contraste(primary), true).apply {
                setPadding(dp(10), dp(10), dp(8), dp(10))
            }, LinearLayout.LayoutParams(widths[i], -2))
        }
        grid.addView(heading, LinearLayout.LayoutParams(totalWidth, -2))
        if (count == 0) {
            grid.addView(txt("Sin coincidencias entre las tablas. Registra datos vinculados desde el CRUD.",
                13f, secondary).apply { setPadding(dp(12), dp(16), dp(12), dp(16)) },
                LinearLayout.LayoutParams(totalWidth, -2))
        } else {
            val fields = allCols.map { (tabla, alias, col) ->
                "$alias.\"${helper.seguro(col.nombre)}\""
            }.joinToString(", ")
            val sql = "SELECT $fields $fromClause ORDER BY p.\"$pk\", h.\"${helper.seguro(childCols.first { it.pk }.nombre)}\" LIMIT 40"
            db.rawQuery(sql, null).use { cursor ->
                var index = 0
                while (cursor.moveToNext()) {
                    val recordRow = row().apply {
                        gravity = Gravity.TOP
                        setBackgroundColor(if (index % 2 == 0) Color.WHITE else Color.rgb(245, 247, 252))
                    }
                    for (i in allCols.indices) {
                        val value = if (cursor.isNull(i)) "—" else cursor.getString(i)
                        recordRow.addView(txt(value, 13f, EstiloS24.texto, allCols[i].third.pk).apply {
                            setPadding(dp(10), dp(12), dp(8), dp(12))
                        }, LinearLayout.LayoutParams(widths[i], -2))
                    }
                    grid.addView(recordRow, LinearLayout.LayoutParams(totalWidth, -2))
                    grid.addView(divider(), LinearLayout.LayoutParams(totalWidth, dp(1)))
                    index++
                }
            }
        }
        panel.addView(HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = true
            addView(grid, android.widget.FrameLayout.LayoutParams(totalWidth, -2))
        }, LinearLayout.LayoutParams(-1, -2))
        if (count > 40) panel.addView(txt("Mostrando las primeras 40 de $count relaciones.",
            12f, secondary).apply { setPadding(0, dp(10), 0, 0) })
        panel.addView(txt("PK: clave primaria · FK: clave foránea · Desliza horizontalmente.",
            11f, secondary).apply { setPadding(0, dp(10), 0, 0) })
        return panel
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

            // Selector compacto: las dos tablas del alumno y la relación INNER JOIN.
            val selected = tablaActual?.takeIf { it in tablas } ?: relation.padre
            val selector = card()
            selector.addView(txt("Seleccionar vista", 17f, EstiloS24.texto, true))
            selector.addView(txt("Consulta una tabla o sus registros relacionados.", 12f, secondary).apply {
                setPadding(0, dp(4), 0, dp(12))
            })
            val opciones = tablas.map { nombre(it) } + "Relación entre tablas (INNER JOIN)"
            val spinner = Spinner(this).apply {
                background = EstiloS24.forma(this@ExplorarSQLiteS26Activity,
                    EstiloS24.suave(primary), 12, primary)
                minimumHeight = dp(50)
                contentDescription = "Seleccionar tabla o relación INNER JOIN"
                adapter = ArrayAdapter(this@ExplorarSQLiteS26Activity,
                    android.R.layout.simple_spinner_item, opciones).also {
                    it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                }
                setSelection(if (mostrarJoin) tablas.size else tablas.indexOf(selected), false)
                onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onNothingSelected(parent: AdapterView<*>?) = Unit
                    override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                        val joinElegido = position == tablas.size
                        val tablaElegida = if (joinElegido) selected else tablas[position]
                        if (mostrarJoin != joinElegido || (!joinElegido && tablaActual != tablaElegida)) {
                            mostrarJoin = joinElegido
                            tablaActual = tablaElegida
                            mostrar()
                        }
                    }
                }
            }
            selector.addView(spinner, LinearLayout.LayoutParams(-1, dp(52)))
            addCard(selector)

            if (mostrarJoin) {
                addCard(vistaJoin(relation, primary, secondary))
                cuerpo.addView(txt("SQLite · taskmaster_s24.db · Consulta de solo lectura", 11f, secondary).apply {
                    gravity = Gravity.CENTER
                    setPadding(0, dp(4), 0, dp(4))
                })
                return
            }

            // Tabla relacional: encabezados y registros alineados, solo lectura.
            // Los nombres y tipos proceden de PRAGMA table_info, sin asumir un esquema fijo.
            val records = helper.registros(selected)
            val columns = helper.columnas(selected)
            val detail = card()
            val titleRow = row()
            titleRow.addView(txt("Tabla: $selected", 18f, EstiloS24.texto, true),
                LinearLayout.LayoutParams(0, -2, 1f))
            titleRow.addView(txt("${records.size} filas", 12f, primary, true))
            detail.addView(titleRow)
            detail.addView(txt("Desliza horizontalmente para ver todas las columnas.", 12f, secondary).apply {
                setPadding(0, dp(6), 0, dp(12))
            })

            if (columns.isEmpty()) {
                detail.addView(txt("No se encontraron columnas para esta tabla.", 14f, secondary))
            } else {
                val table = col()
                val colWidths = columns.map { column ->
                    when {
                        column.pk -> dp(76)
                        column.nombre.equals(relation.columnaHija, ignoreCase = true) && selected == relation.hija -> dp(155)
                        column.nombre.length > 14 -> dp(190)
                        else -> dp(155)
                    }
                }
                val tableWidth = colWidths.sum()
                val heading = row().apply {
                    background = EstiloS24.forma(this@ExplorarSQLiteS26Activity, primary, 10)
                }
                for ((index, column) in columns.withIndex()) {
                    val marker = when {
                        column.pk -> "  PK"
                        selected == relation.hija && column.nombre == relation.columnaHija -> "  FK"
                        else -> ""
                    }
                    heading.addView(txt(column.nombre + marker, 12f,
                        EstiloS24.contraste(primary), true).apply {
                        gravity = Gravity.CENTER_VERTICAL
                        setPadding(dp(12), dp(12), dp(8), dp(12))
                    }, LinearLayout.LayoutParams(colWidths[index], -2))
                }
                table.addView(heading, LinearLayout.LayoutParams(tableWidth, -2))

                if (records.isEmpty()) {
                    table.addView(txt("Sin registros. Añade información desde el CRUD.", 13f, secondary).apply {
                        setPadding(dp(12), dp(16), dp(12), dp(16))
                    }, LinearLayout.LayoutParams(tableWidth, -2))
                } else {
                    for ((rowIndex, record) in records.take(40).withIndex()) {
                        val recordRow = row().apply {
                            setBackgroundColor(if (rowIndex % 2 == 0) Color.WHITE else Color.rgb(245, 247, 252))
                            gravity = Gravity.TOP
                            minimumHeight = dp(46)
                        }
                        for ((colIndex, column) in columns.withIndex()) {
                            val value = record[column.nombre]?.toString() ?: "—"
                            recordRow.addView(txt(value, 13f, EstiloS24.texto, column.pk).apply {
                                setPadding(dp(12), dp(12), dp(8), dp(12))
                            }, LinearLayout.LayoutParams(colWidths[colIndex], -2))
                        }
                        table.addView(recordRow, LinearLayout.LayoutParams(tableWidth, -2))
                        table.addView(divider(), LinearLayout.LayoutParams(tableWidth, dp(1)))
                    }
                    if (records.size > 40) table.addView(txt(
                        "Mostrando 40 de ${records.size} registros.", 12f, secondary).apply {
                        setPadding(dp(12), dp(10), dp(12), dp(10))
                    }, LinearLayout.LayoutParams(tableWidth, -2))
                }
                val horizontal = HorizontalScrollView(this).apply {
                    isHorizontalScrollBarEnabled = true
                    isFillViewport = false
                    addView(table, android.widget.FrameLayout.LayoutParams(tableWidth, -2))
                }
                detail.addView(horizontal, LinearLayout.LayoutParams(-1, -2))
                detail.addView(txt("PK: clave primaria  ·  FK: clave foránea", 11f, secondary).apply {
                    setPadding(0, dp(12), 0, 0)
                })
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
