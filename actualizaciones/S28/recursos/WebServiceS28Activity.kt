package com.itcancun.mjdzul.taskmaster

import android.app.Activity
import android.os.Bundle
import android.content.res.ColorStateList
import android.graphics.Color
import android.text.InputType
import android.view.View
import android.widget.*
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.io.IOException
import java.net.SocketTimeoutException

class WebServiceS28Activity : Activity() {
    private var solicitud: Thread? = null
    private fun dp(n: Int) = (n * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val primary = EstiloS24.primario(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(32), dp(20), dp(24))
            setBackgroundColor(Color.WHITE)
        }
        val scroll = ScrollView(this).apply { addView(content) }
        setContentView(scroll)
        fun texto(value: String, size: Float): TextView = TextView(this).apply {
            text = value; textSize = size; setTextColor(Color.rgb(30, 41, 59))
            setPadding(0, dp(8), 0, dp(8))
            content.addView(this)
        }
        fun boton(value: String): Button = Button(this).apply {
            text = value
            backgroundTintList = ColorStateList.valueOf(primary)
            val luminance = (299 * Color.red(primary) + 587 * Color.green(primary) + 114 * Color.blue(primary)) / 1000
            setTextColor(if (luminance > 150) Color.BLACK else Color.WHITE)
            content.addView(this)
        }
        boton("‹ Volver").setOnClickListener { finish() }
        texto("WebServices · S28", 24f).setTypeface(null, android.graphics.Typeface.BOLD)
        texto("Tareas externas · JSONPlaceholder", 17f)
        texto("Introduce el ID de una tarea para consultar información de Internet.", 15f)
        val input = EditText(this).apply {
            hint = "ID de la tarea"; inputType = InputType.TYPE_CLASS_NUMBER
            setSingleLine(true); setText("1"); setTextColor(Color.BLACK); setHintTextColor(Color.DKGRAY)
            content.addView(this)
        }
        val consultar = boton("Consultar tarea")
        val progreso = ProgressBar(this).apply { visibility = View.GONE; content.addView(this) }
        val resultado = texto("Sin consulta", 17f)
        texto("Fuente: https://jsonplaceholder.typicode.com/todos/", 13f)
        consultar.setOnClickListener {
            val id = input.text.toString().trim().toIntOrNull()
            if (id == null || id <= 0) {
                resultado.text = "Ingresa un ID entero positivo."
                Toast.makeText(this, "ID inválido", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            consultar.isEnabled = false; progreso.visibility = View.VISIBLE
            resultado.text = "Consultando..."
            solicitud = Thread {
                var conexion: HttpURLConnection? = null
                var exitoso = false
                val mensaje = try {
                    val http = URL("https://jsonplaceholder.typicode.com/todos/$id").openConnection() as HttpURLConnection
                    conexion = http
                    http.requestMethod = "GET"
                    http.connectTimeout = 10000; http.readTimeout = 10000
                    http.setRequestProperty("Accept", "application/json")
                    val codigo = http.responseCode
                    if (codigo == 404) "HTTP 404 · Tarea no encontrada."
                    else if (codigo != 200) "HTTP $codigo · No se pudo consultar la tarea."
                    else {
                        val json = JSONObject(http.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() })
                        val estado = if (json.getBoolean("completed")) "Completada" else "Pendiente"
                        val detalle = "HTTP 200 · Consulta exitosa\n\nID: ${json.getInt("id")}\nUsuario: ${json.getInt("userId")}\nTarea: ${json.getString("title")}\nEstado: $estado"
                        exitoso = true
                        detalle
                    }
                } catch (e: SocketTimeoutException) {
                    "Tiempo de espera agotado. Intenta nuevamente."
                } catch (e: IOException) {
                    "Error de conexión. Verifica tu acceso a Internet."
                } catch (e: Exception) {
                    "No se pudo interpretar la respuesta del servicio."
                } finally { conexion?.disconnect() }
                runOnUiThread {
                    if (!isFinishing && !isDestroyed) {
                        resultado.text = mensaje
                        progreso.visibility = View.GONE; consultar.isEnabled = true
                        Toast.makeText(this, if (exitoso) "Consulta exitosa" else "Consulta fallida", Toast.LENGTH_SHORT).show()
                    }
                }
            }.also { it.start() }
        }
    }
    override fun onDestroy() { solicitud?.interrupt(); super.onDestroy() }
}
