package com.itcancun.mjdzul.taskmaster

import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject

class AcercaS29Activity : AppCompatActivity() {
    private fun dp(n: Int) = (n * resources.displayMetrics.density).toInt()
    private fun col() = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    private fun label(value: String, size: Float, color: Int, bold: Boolean = false) = TextView(this).apply {
        text = value; textSize = size; setTextColor(color)
        if (bold) setTypeface(null, Typeface.BOLD)
        setPadding(0, dp(3), 0, dp(3))
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val info = JSONObject(assets.open("s29_acerca.json").bufferedReader().use { it.readText() })
        val primary = EstiloS24.primario(this)
        val contrast = EstiloS24.contraste(primary)
        val root = col().apply { setBackgroundColor(EstiloS24.fondo) }
        val header = label("‹   Acerca de la aplicación", 21f, contrast, true).apply {
            setBackgroundColor(primary); setPadding(dp(16), dp(18), dp(16), dp(18)); setOnClickListener { finish() }
            contentDescription = "Regresar"
        }
        root.addView(header)
        val body = col().apply { setPadding(dp(16), dp(16), dp(16), dp(24)) }
        root.addView(ScrollView(this).apply { addView(body) }, LinearLayout.LayoutParams(-1, 0, 1f))
        fun card(title: String): LinearLayout {
            val c = col().apply { background = EstiloS24.forma(this@AcercaS29Activity, Color.WHITE, 16); setPadding(dp(16),dp(14),dp(16),dp(14)) }
            body.addView(c, LinearLayout.LayoutParams(-1,-2).apply { bottomMargin = dp(12) })
            if (title.isNotEmpty()) c.addView(label(title, 18f, primary, true))
            return c
        }
        fun field(c: LinearLayout, name: String, value: String) {
            c.addView(label(name, 12f, EstiloS24.secundario, true))
            c.addView(label(value, 16f, EstiloS24.texto).apply { setPadding(0,0,0,dp(10)) })
        }
        val identity = card("").apply { gravity = Gravity.CENTER_HORIZONTAL }
        identity.addView(ImageView(this).apply { setImageDrawable(applicationInfo.loadIcon(packageManager)); contentDescription = "Icono de la aplicación" }, LinearLayout.LayoutParams(dp(76),dp(76)))
        identity.addView(label(getString(R.string.tm20_nombre_app), 25f, EstiloS24.texto, true))
        identity.addView(label("Versión del producto: " + info.getString("version"), 15f, primary, true))
        identity.addView(label(info.getString("descripcion"), 16f, EstiloS24.secundario).apply { gravity = Gravity.CENTER })
        val product = card("Información del producto")
        field(product, "Giro", info.getString("giro"))
        field(product, "Problemática", info.getString("problematica"))
        field(product, "Público objetivo", info.getString("publico"))
        val developer = card("Información del desarrollador")
        field(developer, "Nombre completo", info.getString("alumno"))
        field(developer, "Unidad a la que pertenece", info.getString("unidad"))
        field(developer, "Institución", "Instituto Tecnológico de Cancún")
        val tech = card("Información técnica")
        field(tech, "Tecnologías", "Android · Kotlin · XML · SQLite · WebServices")
        body.addView(label("DAMN Studio · Proyecto integrador 2026", 12f, EstiloS24.secundario).apply { gravity = Gravity.CENTER })
        setContentView(root)
    }
}
