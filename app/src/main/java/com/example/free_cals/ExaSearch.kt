package com.example.free_cals

import android.widget.TextView
import android.widget.ScrollView
import androidx.activity.ComponentActivity
import org.json.JSONObject
import java.net.URL
import java.util.Properties
import javax.net.ssl.HttpsURLConnection

fun ComponentActivity.exaScreen() {

    val output = TextView(this)
    output.textSize = 18f
    output.setPadding(40, 300, 40, 40)
    output.text = "Searching..."

    val scroll = ScrollView(this)
    scroll.addView(output)
    setContentView(scroll)

    Thread {
        val start = System.nanoTime()

        val result = try {

            val secrets =  Properties().apply {
                assets.open("secrets.properties").use { load(it) }
            }

            val apiKey = secrets.getProperty("EXA_API_KEY")
                ?: error("EXA_API_KEY not found")

            val prompt = "Find the macronutrients of a McDonalds Junior Chicken. Return the response as follows: \n" +
                    "            1. Calories: ___\n" +
                    "            2. Protein: ___ \n" +
                    "            3. Carbs: ___ \n" +
                    "            4. Fats: ___"

            val body = JSONObject()
                .put("query", prompt)
                .put("type", "lite")
                .put("numResults", 1)
                .put("contents", JSONObject().put("text", true))

            val connection = URL("https://api.exa.ai/search")
                .openConnection() as HttpsURLConnection

            try {
                connection.requestMethod = "POST"
                connection.setRequestProperty("x-api-key", apiKey)
                connection.setRequestProperty(
                    "Content-Type", "application/json"
                )
                connection.connectTimeout = 15000
                connection.readTimeout = 30000
                connection.doOutput = true

                connection.outputStream.use {
                    it.write(body.toString().toByteArray())
                }

                val response = if (connection.responseCode in 200..299) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }.bufferedReader().use { it.readText() }

                JSONObject(response).toString(2)

            } finally {
                connection.disconnect()
            }

        } catch (e: Exception) {
            e.toString()
        }

        val ms = (System.nanoTime() - start) / 1_000_000.0

        runOnUiThread {
            output.text = "Time: $ms ms\n\n$result"
        }

    }.start()
}