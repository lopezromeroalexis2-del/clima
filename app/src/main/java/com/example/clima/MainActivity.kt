package com.example.clima

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import okhttp3.*
import org.json.JSONObject
import java.io.IOException

class MainActivity : AppCompatActivity() {

    private val apiKey = "31b495a52aabdb39313f7022f3074bd9"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val spinner = findViewById<Spinner>(R.id.spinnerEstados)
        val btn = findViewById<Button>(R.id.btnBuscar)
        val txt = findViewById<TextView>(R.id.txtClima)

        val estados = arrayOf(
            "Aguascalientes","Baja California","Baja California Sur",
            "Campeche","Chiapas","Chihuahua","Ciudad de México",
            "Coahuila","Colima","Durango","Estado de México",
            "Guanajuato","Guerrero","Hidalgo","Jalisco","Michoacán",
            "Morelos","Nayarit","Nuevo León","Oaxaca","Puebla",
            "Querétaro","Quintana Roo","San Luis Potosí","Sinaloa",
            "Sonora","Tabasco","Tamaulipas","Tlaxcala","Veracruz",
            "Yucatán","Zacatecas"
        )

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, estados)
        spinner.adapter = adapter

        btn.setOnClickListener {
            val estado = spinner.selectedItem.toString()
            obtenerClima(estado, txt)
        }
    }

    private fun obtenerClima(ciudad: String, txt: TextView) {
        val client = OkHttpClient()

        val url = "https://api.openweathermap.org/data/2.5/weather?q=$ciudad,mx&appid=$apiKey&units=metric&lang=es"

        val request = Request.Builder().url(url).build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    txt.text = "Error al obtener datos 😢"
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val json = JSONObject(response.body!!.string())

                val temp = json.getJSONObject("main").getDouble("temp")
                val desc = json.getJSONArray("weather")
                    .getJSONObject(0)
                    .getString("description")

                runOnUiThread {
                    txt.text = "🌡️ $temp °C\n☁️ $desc"
                }
            }
        })
    }
}