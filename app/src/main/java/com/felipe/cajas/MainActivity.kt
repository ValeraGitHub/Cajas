package com.felipe.cajas


import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.TextView
import com.google.gson.Gson
import okhttp3.OkHttpClient
import okhttp3.Request

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val url = "https://www.dropbox.com/scl/fi/qvttyzoaskg9wv0s8sm4q/reporte_x_2026-06-16.json?rlkey=bqkq5rxnf642af6m6t9ecmg37&st=92y7r8kg&dl=1"

        val header = findViewById<TextView>(R.id.txtHeader)
        val txtFecha = findViewById<TextView>(R.id.txtFecha)
        val total = findViewById<TextView>(R.id.txtTotal)
        val txtTransacciones = findViewById<TextView>(R.id.txtTransacciones)
        val txtEfectivo = findViewById<TextView>(R.id.txtEfectivo)
        val txtTarjeta = findViewById<TextView>(R.id.txtTarjeta)
        val txtZelle = findViewById<TextView>(R.id.txtZelle)
        val txtAdvertencia = findViewById<TextView>(R.id.txtAdvertencia)

        header.text = "Reporte X"

        Thread {
            try {
                println("DEBUG: Iniciando descarga desde: $url")

                val client = OkHttpClient()
                val request = Request.Builder().url(url).build()
                val response = client.newCall(request).execute()

                println("DEBUG: Código HTTP = ${response.code}")

                val body = response.body
                if (body == null) {
                    println("DEBUG: BODY ES NULL")
                    runOnUiThread { total.text = "Body nulo" }
                    return@Thread
                }

                val json = body.string()
                println("DEBUG: RESPUESTA DEL SERVIDOR:\n$json")

                if (json.isBlank()) {
                    println("DEBUG: JSON VACÍO")
                    runOnUiThread { total.text = "JSON vacío" }
                    return@Thread
                }

                val gson = Gson()
                val data = gson.fromJson(json, Map::class.java)

                println("DEBUG: MAPA PARSEADO = $data")

                val fecha = data["fecha"]?.toString() ?: "--"
                val advertencia = data["advertencia"]?.toString() ?: ""
                val transacciones = data["transacciones"]?.toString()?.toDoubleOrNull()?.toInt() ?: 0
                val totalVentas = data["total_ventas"]?.toString()?.toDoubleOrNull() ?: 0.0
                val efectivo = data["efectivo"]?.toString()?.toDoubleOrNull() ?: 0.0
                val tarjeta = data["tarjeta"]?.toString()?.toDoubleOrNull() ?: 0.0
                val zelle = data["zelle"]?.toString()?.toDoubleOrNull() ?: 0.0

                println("DEBUG: Fecha=$fecha Total=$totalVentas Efectivo=$efectivo Tarjeta=$tarjeta Zelle=$zelle")

                runOnUiThread {
                    txtFecha.text = "Fecha: $fecha"
                    total.text = "Total: $${"%.2f".format(totalVentas)}"
                    txtTransacciones.text = "Transacciones: $transacciones"
                    txtEfectivo.text = "Efectivo: $${"%.2f".format(efectivo)}"
                    txtTarjeta.text = "Tarjeta: $${"%.2f".format(tarjeta)}"
                    txtZelle.text = "Zelle: $${"%.2f".format(zelle)}"

                    if (advertencia.isNotEmpty()) {
                        txtAdvertencia.visibility = View.VISIBLE
                        txtAdvertencia.text = advertencia
                    } else {
                        txtAdvertencia.visibility = View.GONE
                    }
                }

            } catch (e: Exception) {
                println("DEBUG: EXCEPCIÓN = ${e.message}")
                e.printStackTrace()
                runOnUiThread {
                    total.text = "Error cargando datos"
                }
            }
        }.start()
    }
}
